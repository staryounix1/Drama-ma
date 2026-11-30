package ai.mashhad.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import ai.mashhad.app.data.App
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import java.io.IOException

/**
 * مشغّل الحلقات الأصلي: ExoPlayer مع تخزين مؤقت على القرص، ضبط المخزن المؤقت
 * للبث السلس، وإعادة محاولة تلقائية عند انقطاع الشبكة.
 */
class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var banner: TextView
    private var attempts = 0
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var seriesId = ""
    private var episodeNumber = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        App.init(this)
        val url = intent.getStringExtra(EXTRA_URL).orEmpty()
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val episode = intent.getIntExtra(EXTRA_EPISODE, 1)
        seriesId = intent.getStringExtra(EXTRA_SERIES).orEmpty()
        episodeNumber = episode
        window.setTitle("$title • الحلقة $episode")

        playerView = PlayerView(this).apply {
            setBackgroundColor(Color.BLACK)
            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            keepScreenOn = true
            setShowSubtitleButton(false)
        }
        banner = TextView(this).apply {
            text = "توقف الاتصال — سيُستأنف التشغيل تلقائيًا"
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#F5C451"))
            textSize = 12f
            gravity = android.view.Gravity.CENTER
            setPadding(24, 18, 24, 18)
            visibility = View.GONE
        }

        val root = android.widget.FrameLayout(this)
        root.addView(
            playerView,
            android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            ),
        )
        root.addView(
            banner,
            android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.TOP,
            ),
        )
        setContentView(root)

        playerView.setControllerVisibilityListener(PlayerView.ControllerVisibilityListener { v ->
            if (v == View.VISIBLE) banner.visibility = View.GONE
        })

        val player = buildPlayer()
        this.player = player
        playerView.player = player
        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                if (isNetworkError(error) && attempts < MAX_ATTEMPTS) {
                    scheduleRetry()
                } else {
                    banner.text = "تعذّر تشغيل الفيديو — راجع الرابط أو جرّب لاحقًا"
                    banner.visibility = View.VISIBLE
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    attempts = 0
                    banner.visibility = View.GONE
                }
            }
        })

        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.playWhenReady = true
        playerView.setKeepScreenOn(true)
        watchConnectivity()
    }

    private fun buildPlayer(): ExoPlayer {
        val cache = PlayerCache.get(this)

        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("MashhadApp/1.0")
            .setConnectTimeoutMs(8_000)
            .setReadTimeoutMs(12_000)
            .setAllowCrossProtocolRedirects(true)

        val cacheFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(httpFactory)
            .setCacheWriteDataSinkFactory(null)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val upstream = DefaultDataSource.Factory(this, cacheFactory)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                MIN_BUFFER_MS,
                MAX_BUFFER_MS,
                BUFFER_FOR_PLAYBACK_MS,
                BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            )
            .setBackBuffer(30_000, true)
            .build()

        return ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(DefaultMediaSourceFactory(upstream))
            .setSeekBackIncrementMs(5_000)
            .setSeekForwardIncrementMs(10_000)
            .build()
    }

    private fun isNetworkError(error: PlaybackException): Boolean =
        error.cause is IOException ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED

    private fun scheduleRetry() {
        attempts++
        banner.text = "ضعف في الشبكة — إعادة المحاولة ($attempts/$MAX_ATTEMPTS)"
        banner.visibility = View.VISIBLE
        val delay = 1_000L * (1 shl (attempts - 1))
        banner.postDelayed({ player?.prepare() }, delay)
    }

    private fun watchConnectivity() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) = runOnUiThread {
                banner.text = "لا يوجد اتصال — سيستأنف التشغيل عند عودة الشبكة"
                banner.visibility = View.VISIBLE
            }

            override fun onAvailable(network: Network) = runOnUiThread {
                banner.visibility = View.GONE
                attempts = 0
                player?.prepare()
                player?.play()
            }
        }
        networkCallback = callback
        runCatching { cm.registerDefaultNetworkCallback(callback) }
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.apply {
                hide(WindowInsets.Type.systemBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
    }

    override fun onStart() {
        super.onStart()
        hideSystemBars()
        player?.playWhenReady = true
    }

    override fun onStop() {
        saveProgress()
        super.onStop()
        player?.pause()
    }

    private fun saveProgress() {
        val p = player ?: return
        if (seriesId.isBlank()) return
        val duration = p.duration
        if (duration <= 0) return
        val progress = (p.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
        App.store.recordWatch(seriesId, episodeNumber, progress)
    }

    override fun onDestroy() {
        networkCallback?.let { callback ->
            getSystemService(ConnectivityManager::class.java)?.unregisterNetworkCallback(callback)
        }
        playerView.player = null
        player?.release()
        player = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URL = "url"
        const val EXTRA_TITLE = "title"
        const val EXTRA_EPISODE = "episode"
        const val EXTRA_SERIES = "series"

        private const val MIN_BUFFER_MS = 30_000
        private const val MAX_BUFFER_MS = 60_000
        private const val BUFFER_FOR_PLAYBACK_MS = 1_500
        private const val BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 3_000
        private const val MAX_ATTEMPTS = 3
    }
}
