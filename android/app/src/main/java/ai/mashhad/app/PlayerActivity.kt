package ai.mashhad.app

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.Uri
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import ai.mashhad.app.data.App
import ai.mashhad.app.data.formatClock
import ai.mashhad.app.ui.CoinPill
import ai.mashhad.app.ui.theme.Cairo
import ai.mashhad.app.ui.theme.Fg
import ai.mashhad.app.ui.theme.Gold
import ai.mashhad.app.ui.theme.Heading
import ai.mashhad.app.ui.theme.Ink
import ai.mashhad.app.ui.theme.Line
import ai.mashhad.app.ui.theme.MashhadTheme
import ai.mashhad.app.ui.theme.Muted
import ai.mashhad.app.ui.theme.Rose
import ai.mashhad.app.ui.theme.Surface2
import kotlinx.coroutines.delay
import java.io.IOException

/**
 * مشغّل الحلقات الأصلي: ExoPlayer مع تخزين مؤقت على القرص، ضبط المخزن المؤقت
 * للبث السلس، إعادة محاولة تلقائية عند انقطاع الشبكة، وواجهة تحكم فوق الفيديو.
 */
class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null
    private var attempts = 0
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var seriesId = ""
    private var episodeNumber = 1
    private var title = ""
    private var seriesTitle = ""
    private var genre = ""
    private var nextUrl: String? = null
    private var nextNumber = 0
    private var nextTitle = ""
    private var errorText by mutableStateOf("")
    private var noNetwork by mutableStateOf(false)
    private var mediaUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        App.init(this)
        val url = intent.getStringExtra(EXTRA_URL).orEmpty()
        mediaUrl = url
        title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val episode = intent.getIntExtra(EXTRA_EPISODE, 1)
        seriesId = intent.getStringExtra(EXTRA_SERIES).orEmpty()
        seriesTitle = intent.getStringExtra(EXTRA_SERIES_TITLE).orEmpty()
        genre = intent.getStringExtra(EXTRA_GENRE).orEmpty()
        nextUrl = intent.getStringExtra(EXTRA_NEXT_URL)
        nextNumber = intent.getIntExtra(EXTRA_NEXT_NUMBER, 0)
        nextTitle = intent.getStringExtra(EXTRA_NEXT_TITLE).orEmpty()
        episodeNumber = episode
        window.setTitle("$title • الحلقة $episode")

        val exo = buildPlayer()
        player = exo
        exo.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                if (isNetworkError(error) && attempts < MAX_ATTEMPTS) {
                    scheduleRetry()
                } else {
                    errorText = describeError(error)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    attempts = 0
                    errorText = ""
                }
            }
        })
        exo.setMediaItem(MediaItem.fromUri(url))
        exo.prepare()
        exo.playWhenReady = true
        watchConnectivity()

        setContent {
            MashhadTheme {
                PlayerScreen(
                    player = exo,
                    seriesTitle = seriesTitle,
                    episodeTitle = title,
                    episodeNumber = episodeNumber,
                    seriesId = seriesId,
                    genre = genre,
                    hasNext = !nextUrl.isNullOrBlank() && nextNumber > 0,
                    nextNumber = nextNumber,
                    nextTitle = nextTitle,
                    errorText = errorText,
                    noNetwork = noNetwork,
                    onBack = { finish() },
                    onNext = { playNextEpisode() },
                    attachView = { playerView = it },
                )
            }
        }
        hideSystemBars()
    }

    private fun playNextEpisode() {
        val url = nextUrl ?: return
        startActivity(
            Intent(this, PlayerActivity::class.java)
                .putExtra(EXTRA_URL, url)
                .putExtra(EXTRA_TITLE, nextTitle)
                .putExtra(EXTRA_EPISODE, nextNumber)
                .putExtra(EXTRA_SERIES, seriesId)
                .putExtra(EXTRA_SERIES_TITLE, seriesTitle)
                .putExtra(EXTRA_GENRE, genre),
        )
        finish()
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

    private fun isNetworkError(error: PlaybackException): Boolean {
        if (findHttpError(error) != null) return false
        return error.cause is IOException ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
            error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
    }

    private fun findHttpError(error: PlaybackException): HttpDataSource.InvalidResponseCodeException? {
        var cause: Throwable? = error
        var depth = 0
        while (cause != null && depth < 6) {
            (cause as? HttpDataSource.InvalidResponseCodeException)?.let { return it }
            cause = cause.cause
            depth++
        }
        return null
    }

    /** رسالة خطأ مفهومة بدل النص العام: تعرف حالة HTTP ونوع الصيغة لا غير. */
    private fun describeError(error: PlaybackException): String {
        findHttpError(error)?.let { http ->
            return when (http.responseCode) {
                401, 403 -> "الرابط محمي أو محجوب (${http.responseCode}) — تحقّق من صلاحيته أو ارفع الملف داخل التطبيق"
                404, 410 -> "الملف غير موجود (${http.responseCode}) — تحقّق من رابط الحلقة"
                in 500..599 -> "خادم الفيديو لا يستجيب (${http.responseCode}) — جرّب لاحقًا"
                else -> "الخادم رفض الطلب (${http.responseCode}) — تحقّق من الرابط"
            }
        }
        return when (error.errorCode) {
            PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                "ملف الفيديو غير موجود على هذا الجهاز — أعد رفع الحلقة"
            PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED ->
                "التطبيق لا يسمح بروابط غير مشفّرة (http://) — استخدم https://"
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                "انتهت مهلة الاتصال بخادم الفيديو — جرّب لاحقًا"
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
            ->
                "الرابط يفتح صفحة ويب أو صيغة غير مدعومة — استخدم رابط MP4 مباشر أو ارفع الملف داخل التطبيق"
            PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
            ->
                "صيغة الفيديو غير مدعومة — استخدم MP4 (H.264) أو HLS"
            else -> "تعذّر تشغيل الفيديو${hostSuffix()} — تحقّق من الرابط أو جرّب لاحقًا"
        }
    }

    private fun hostSuffix(): String {
        val host = runCatching { Uri.parse(mediaUrl).host }.getOrNull()
        return if (host.isNullOrBlank()) "" else " (المضيف: $host)"
    }

    private fun scheduleRetry() {
        attempts++
        errorText = "ضعف في الشبكة — إعادة المحاولة ($attempts/$MAX_ATTEMPTS)"
        val delayMs = 1_000L * (1 shl (attempts - 1))
        window.decorView.postDelayed({ player?.prepare() }, delayMs)
    }

    private fun watchConnectivity() {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onLost(network: Network) {
                runOnUiThread { noNetwork = true }
            }

            override fun onAvailable(network: Network) {
                runOnUiThread {
                    noNetwork = false
                    attempts = 0
                    player?.prepare()
                    player?.play()
                }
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
        playerView?.player = null
        player?.release()
        player = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URL = "url"
        const val EXTRA_TITLE = "title"
        const val EXTRA_EPISODE = "episode"
        const val EXTRA_SERIES = "series"
        const val EXTRA_SERIES_TITLE = "series_title"
        const val EXTRA_GENRE = "genre"
        const val EXTRA_NEXT_URL = "next_url"
        const val EXTRA_NEXT_NUMBER = "next_number"
        const val EXTRA_NEXT_TITLE = "next_title"

        private const val MIN_BUFFER_MS = 30_000
        private const val MAX_BUFFER_MS = 60_000
        private const val BUFFER_FOR_PLAYBACK_MS = 1_500
        private const val BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 3_000
        private const val MAX_ATTEMPTS = 3
    }
}

@Composable
private fun PlayerScreen(
    player: ExoPlayer,
    seriesTitle: String,
    episodeTitle: String,
    episodeNumber: Int,
    seriesId: String,
    genre: String,
    hasNext: Boolean,
    nextNumber: Int,
    nextTitle: String,
    errorText: String,
    noNetwork: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    attachView: (PlayerView) -> Unit,
) {
    val context = LocalContext.current
    val store = App.store
    var playing by remember { mutableStateOf(player.isPlaying) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var buffered by remember { mutableLongStateOf(0L) }
    var ended by remember { mutableStateOf(false) }
    var controls by remember { mutableStateOf(true) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var scrubbing by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var favorite by remember { mutableStateOf(seriesId.isNotBlank() && seriesId in store.favorites) }
    var autoNext by remember { mutableStateOf(store.autoNext) }
    var toast by remember { mutableStateOf<String?>(null) }

    fun poke() {
        lastTouch = System.currentTimeMillis()
        controls = true
    }

    LaunchedEffect(Unit) {
        while (true) {
            playing = player.isPlaying
            if (!scrubbing) position = player.currentPosition
            duration = maxOf(player.duration, 0L)
            buffered = maxOf(player.bufferedPosition, 0L)
            ended = player.playbackState == Player.STATE_ENDED
            delay(400)
        }
    }
    LaunchedEffect(controls, lastTouch) {
        if (controls) {
            delay(4_000)
            if (System.currentTimeMillis() - lastTouch >= 3_500) controls = false
        }
    }
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(900)
            toast = null
        }
    }
    LaunchedEffect(ended) {
        if (ended && autoNext && hasNext) onNext()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Ink)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { poke() },
                    onDoubleTap = { offset ->
                        poke()
                        if (offset.x < size.width / 3f) {
                            player.seekTo(maxOf(0L, player.currentPosition - 10_000))
                            toast = "−10 ثوانٍ"
                        } else if (offset.x > size.width * 2f / 3f) {
                            player.seekTo(player.currentPosition + 10_000)
                            toast = "+10 ثوانٍ"
                        } else if (player.isPlaying) player.pause() else player.play()
                    },
                )
            },
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    setBackgroundColor(AndroidColor.BLACK)
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    keepScreenOn = true
                    this.player = player
                    attachView(this)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (toast != null) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(toast.orEmpty(), color = Color.White, fontFamily = Cairo, fontSize = 13.sp)
            }
        }

        if (noNetwork || errorText.isNotBlank()) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 60.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF5C451))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Text(
                    if (noNetwork) "لا يوجد اتصال — سيستأنف التشغيل عند عودة الشبكة" else errorText,
                    color = Color.Black, fontFamily = Cairo, fontSize = 11.sp,
                )
            }
        }

        if (controls) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x99000000), Color.Transparent, Color(0xCC000000)))))
            Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 14.dp)) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconCircle(Icons.AutoMirrored.Filled.ArrowBack, onClick = onBack)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Rose.copy(alpha = 0.85f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    if (seriesTitle.isNotBlank()) seriesTitle else "حلقة",
                                    color = Color.White, fontSize = 9.sp, fontFamily = Cairo, maxLines = 1,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "الحلقة $episodeNumber",
                                color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo,
                            )
                        }
                        if (genre.isNotBlank()) {
                            Text(genre, color = Color.White.copy(alpha = 0.66f), fontSize = 10.sp, fontFamily = Cairo)
                        }
                    }
                    CoinPill(store.coins)
                    Spacer(Modifier.width(6.dp))
                    IconCircle(Icons.Filled.Share) {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${seriesTitle.ifBlank { "مشهد دراما" }} — الحلقة $episodeNumber على مشهد دراما",
                            )
                        }
                        context.startActivity(Intent.createChooser(send, "شارك الحلقة"))
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconCircle(
                        if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        size = 62,
                    ) {
                        poke()
                        if (player.isPlaying) player.pause() else player.play()
                    }
                }
                Spacer(Modifier.weight(1f))

                Text(
                    episodeTitle,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = Cairo,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf(0.5f, 1f, 1.25f, 1.5f).forEach { s ->
                        Box(
                            Modifier
                                .padding(end = 6.dp)
                                .clip(CircleShape)
                                .background(if (speed == s) Rose else Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    poke()
                                    speed = s
                                    player.setPlaybackSpeed(s)
                                }
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text("${s}x", color = Color.White, fontSize = 9.sp, fontFamily = Cairo)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(if (autoNext) Rose.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f))
                            .clickable {
                                autoNext = !autoNext
                                store.setAutoNextEnabled(autoNext)
                                poke()
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            if (autoNext) "تلقائي: يعمل" else "تلقائي: متوقف",
                            color = Color.White, fontSize = 9.sp, fontFamily = Cairo,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    IconCircle(
                        if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        size = 36,
                    ) {
                        if (seriesId.isNotBlank()) {
                            store.toggleFavorite(seriesId)
                            favorite = seriesId in store.favorites
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))

                Slider(
                    value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                    onValueChange = {
                        scrubbing = true
                        position = (it * duration).toLong()
                    },
                    onValueChangeFinished = {
                        player.seekTo(position)
                        scrubbing = false
                        poke()
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Rose,
                        activeTrackColor = Rose,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                    ),
                )
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    Text(formatClock((position / 1000).toInt()), color = Color.White, fontSize = 10.sp, fontFamily = Cairo)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (buffered > position) "المخزّن ${formatClock((buffered / 1000).toInt())}" else "",
                        color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp, fontFamily = Cairo,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(formatClock((duration / 1000).toInt()), color = Color.White, fontSize = 10.sp, fontFamily = Cairo)
                }
                Spacer(Modifier.height(8.dp))
                if (hasNext) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable {
                                poke()
                                onNext()
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Gold, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "التالي: الحلقة $nextNumber" + if (nextTitle.isNotBlank()) " — $nextTitle" else "",
                            color = Color.White, fontSize = 11.sp, fontFamily = Cairo,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun IconCircle(icon: androidx.compose.ui.graphics.vector.ImageVector, size: Int = 38, onClick: () -> Unit) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Line.copy(alpha = 0.5f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size((size * 0.45f).dp))
    }
}
