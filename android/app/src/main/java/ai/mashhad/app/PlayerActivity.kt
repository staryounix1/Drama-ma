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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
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
import ai.mashhad.app.data.Episode
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.episodes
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
import ai.mashhad.app.ui.theme.RoseSoft
import ai.mashhad.app.ui.theme.Surface1
import ai.mashhad.app.ui.theme.Surface2
import ai.mashhad.app.ui.theme.Violet
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale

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
    private var totalEpisodes = 0
    private var tags: List<String> = emptyList()
    private var description = ""
    private var vipEpisode = false
    private var nextPublishAt: String? = null
    private var series: Series? = null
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
        totalEpisodes = intent.getIntExtra(EXTRA_TOTAL, 0)
        tags = intent.getStringArrayListExtra(EXTRA_TAGS).orEmpty()
        description = intent.getStringExtra(EXTRA_DESC).orEmpty()
        vipEpisode = intent.getBooleanExtra(EXTRA_VIP, false)
        nextPublishAt = intent.getStringExtra(EXTRA_NEXT_AT)
        series = App.site.loadLocal()?.series?.firstOrNull { it.id == seriesId }
        if (totalEpisodes <= 0) totalEpisodes = series?.episodes()?.size ?: 0
        if (tags.isEmpty()) tags = series?.tags.orEmpty().ifEmpty { series?.genres.orEmpty() }
        if (description.isBlank()) description = series?.synopsis.orEmpty()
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
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MashhadTheme {
                    PlayerScreen(
                        player = exo,
                        seriesTitle = seriesTitle,
                        episodeTitle = title,
                        episodeNumber = episodeNumber,
                        seriesId = seriesId,
                        genre = genre,
                        totalEpisodes = totalEpisodes,
                        tags = tags,
                        description = description,
                        vipEpisode = vipEpisode,
                        nextPublishAt = nextPublishAt,
                        series = series,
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
                .putExtra(EXTRA_GENRE, genre)
                .putExtra(EXTRA_TOTAL, totalEpisodes)
                .putStringArrayListExtra(EXTRA_TAGS, ArrayList(tags))
                .putExtra(EXTRA_DESC, description)
                .putExtra(EXTRA_VIP, series?.episodes()?.firstOrNull { it.n == nextNumber }?.vip == true)
                .putExtra(
                    EXTRA_NEXT_AT,
                    series?.videos?.firstOrNull { it.n == nextNumber + 1 }?.publishAt,
                ),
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
        const val EXTRA_TOTAL = "total"
        const val EXTRA_TAGS = "tags"
        const val EXTRA_DESC = "desc"
        const val EXTRA_VIP = "vip"
        const val EXTRA_NEXT_AT = "next_at"

        private const val MIN_BUFFER_MS = 30_000
        private const val MAX_BUFFER_MS = 60_000
        private const val BUFFER_FOR_PLAYBACK_MS = 1_500
        private const val BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 3_000
        private const val MAX_ATTEMPTS = 3
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerScreen(
    player: ExoPlayer,
    seriesTitle: String,
    episodeTitle: String,
    episodeNumber: Int,
    seriesId: String,
    genre: String,
    totalEpisodes: Int,
    tags: List<String>,
    description: String,
    vipEpisode: Boolean,
    nextPublishAt: String?,
    series: Series?,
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
    val scope = rememberCoroutineScope()
    var playing by remember { mutableStateOf(player.isPlaying) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var buffered by remember { mutableLongStateOf(0L) }
    var ended by remember { mutableStateOf(false) }
    var controls by remember { mutableStateOf(true) }
    var lastTouch by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var scrubbing by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var muted by remember { mutableStateOf(player.volume <= 0f) }
    var favorite by remember { mutableStateOf(seriesId.isNotBlank() && seriesId in store.favorites) }
    var autoNext by remember {
        mutableStateOf(
            store.autoNext &&
                (series?.videos?.firstOrNull { it.n == episodeNumber }?.autoNext ?: true),
        )
    }
    var toast by remember { mutableStateOf<String?>(null) }
    var showEpisodes by remember { mutableStateOf(false) }
    var countdownHidden by remember { mutableStateOf(false) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var playBadge by remember { mutableStateOf<Boolean?>(null) }
    var endLeft by remember { mutableIntStateOf(5) }
    val heartAnim = remember { Animatable(0f) }

    fun poke() {
        lastTouch = System.currentTimeMillis()
        controls = true
    }

    fun burstHearts() {
        scope.launch {
            heartAnim.snapTo(0f)
            heartAnim.animateTo(1f, tween(700))
            heartAnim.snapTo(0f)
        }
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
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000)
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
    LaunchedEffect(playBadge) {
        if (playBadge != null) {
            delay(650)
            playBadge = null
        }
    }
    LaunchedEffect(ended) {
        if (ended) controls = true
    }

    val nextAtMs = remember(nextPublishAt) { parsePublishAt(nextPublishAt) }
    val secondsLeft = nextAtMs?.let { ((it - nowMs) / 1000).coerceAtLeast(0) } ?: 0
    val showCountdown = !countdownHidden && nextAtMs != null && secondsLeft > 0
    val episodes = remember(series) { series?.episodes().orEmpty() }
    val shareText = "${seriesTitle.ifBlank { "مشهد دراما" }} — الحلقة $episodeNumber على مشهد دراما"

    fun share() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(send, "شارك الحلقة"))
    }

    fun toggleFavorite() {
        if (seriesId.isBlank()) return
        store.toggleFavorite(seriesId)
        favorite = seriesId in store.favorites
    }

    fun openEpisode(ep: Episode) {
        val s = series ?: return
        if (ep.vip && !store.vipActive) {
            toast = "حلقة VIP — تتطلب اشتراك VIP"
            return
        }
        if (ep.locked && !store.isUnlocked(seriesId, ep.n) && !store.unlockEpisode("$seriesId:${ep.n}", ep.cost)) {
            toast = "رصيد غير كافٍ لفتح الحلقة"
            return
        }
        showEpisodes = false
        playEpisode(context, s, ep)
        (context as? android.app.Activity)?.finish()
    }

    val nextEp = remember(series, nextNumber) { series?.episodes()?.firstOrNull { it.n == nextNumber } }
    val prevEp = remember(series, episodeNumber) { series?.episodes()?.firstOrNull { it.n == episodeNumber - 1 } }
    val nextVideo = remember(series, nextNumber) { series?.videos?.firstOrNull { it.n == nextNumber } }
    val nextUnlocked = nextEp != null && (!nextEp.locked || store.isUnlocked(seriesId, nextEp.n))

    fun goNext() {
        val ep = nextEp
        if (ep != null) openEpisode(ep) else onNext()
    }

    LaunchedEffect(ended, autoNext) {
        if (!ended) return@LaunchedEffect
        controls = true
        endLeft = 5
        if (!autoNext || !hasNext) return@LaunchedEffect
        while (endLeft > 0) {
            delay(1_000)
            endLeft -= 1
        }
        goNext()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Ink)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        poke()
                        val wasPlaying = player.isPlaying
                        if (wasPlaying) player.pause() else player.play()
                        playBadge = !wasPlaying
                    },
                    onDoubleTap = {
                        poke()
                        toggleFavorite()
                        burstHearts()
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
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent, Color(0xE6000000)))))
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp),
            ) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.18f))
                            .border(1.dp, Rose.copy(alpha = 0.45f), CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, null,
                            tint = RoseSoft, modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "الحلقة $episodeNumber",
                            color = Color.White, fontSize = 15.sp,
                            fontWeight = FontWeight.Black, fontFamily = Cairo, maxLines = 1,
                        )
                        Text(
                            if (episodeTitle.isNotBlank()) episodeTitle else seriesTitle,
                            color = Color.White.copy(alpha = 0.62f), fontSize = 9.sp, fontFamily = Cairo,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (vipEpisode || store.vipActive) {
                        VipTag()
                        Spacer(Modifier.width(5.dp))
                    }
                    CoinPill(store.coins)
                    Spacer(Modifier.width(6.dp))
                    IconCircle(Icons.Filled.Share, size = 34) { share() }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.85f))
                            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    }
                }

                if (showCountdown) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF2A1018))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(Rose))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "الحلقة ${episodeNumber + 1} مضافة خلال $secondsLeft ثانية",
                                color = RoseSoft, fontSize = 10.sp, fontFamily = Cairo,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "· تخطي",
                                color = Color.White, fontSize = 10.sp, fontFamily = Cairo,
                                modifier = Modifier.clickable {
                                    countdownHidden = true
                                    poke()
                                },
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Rose, Violet)))
                                .border(2.dp, Gold.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                seriesTitle.firstOrNull()?.toString() ?: "م",
                                color = Color.White, fontSize = 16.sp,
                                fontWeight = FontWeight.Black, fontFamily = Cairo,
                            )
                        }
                        RailAction(
                            if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            active = favorite,
                        ) {
                            poke()
                            toggleFavorite()
                        }
                        if (episodes.isNotEmpty()) {
                            RailAction(Icons.AutoMirrored.Filled.PlaylistPlay, label = "الحلقات") {
                                poke()
                                showEpisodes = true
                            }
                        }
                        RailAction(Icons.Filled.Share) {
                            poke()
                            share()
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                if (tags.isNotEmpty()) {
                    Text(
                        tags.take(3).joinToString("   ") { "#$it" },
                        color = Color.White.copy(alpha = 0.92f), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, fontFamily = Cairo,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (vipEpisode) {
                        VipTag()
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        if (episodeTitle.isNotBlank()) episodeTitle else "الحلقة $episodeNumber",
                        color = Color.White, fontSize = 19.sp,
                        fontWeight = FontWeight.Black, fontFamily = Cairo,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
                if (description.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        description,
                        color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, fontFamily = Cairo,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(String.format(Locale.US, "%.1fx", speed), active = speed != 1f) {
                        poke()
                        speed = when (speed) {
                            1f -> 1.25f
                            1.25f -> 1.5f
                            1.5f -> 0.5f
                            0.5f -> 0.75f
                            else -> 1f
                        }
                        player.setPlaybackSpeed(speed)
                    }
                    Spacer(Modifier.width(6.dp))
                    Pill(if (autoNext) "تلقائي: يعمل" else "تلقائي: متوقف", active = autoNext) {
                        autoNext = !autoNext
                        store.setAutoNextEnabled(autoNext)
                        poke()
                    }
                    Spacer(Modifier.weight(1f))
                    IconCircle(
                        if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        size = 34,
                    ) {
                        poke()
                        muted = !muted
                        player.volume = if (muted) 0f else 1f
                    }
                }
                Spacer(Modifier.height(6.dp))

                SeekBar(
                    fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                    bufferedFraction = if (duration > 0) (buffered.toFloat() / duration).coerceIn(0f, 1f) else 0f,
                    onPreview = { f ->
                        scrubbing = true
                        position = (f * duration).toLong()
                        poke()
                    },
                    onCommit = {
                        player.seekTo(position)
                        scrubbing = false
                        poke()
                    },
                )
                Row(Modifier.fillMaxWidth()) {
                    Text(formatClock((position / 1000).toInt()), color = Color.White, fontSize = 10.sp, fontFamily = Cairo)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "الحلقة $episodeNumber" + if (totalEpisodes > 0) " من $totalEpisodes" else "",
                        color = Color.White.copy(alpha = 0.66f), fontSize = 9.sp, fontFamily = Cairo,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(formatClock((duration / 1000).toInt()), color = Color.White, fontSize = 10.sp, fontFamily = Cairo)
                }
                if (hasNext) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                poke()
                                onNext()
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "اسحب للأعلى للحلقة التالية",
                            color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, fontFamily = Cairo,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Filled.KeyboardArrowUp, null,
                            tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }

        if (ended) {
            Box(Modifier.fillMaxSize().padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                EndCard(
                    episodeNumber = episodeNumber,
                    episodeTitle = episodeTitle,
                    autoNext = autoNext,
                    seconds = endLeft,
                    hasNext = hasNext && nextEp != null,
                    nextEp = nextEp,
                    nextHook = nextVideo?.hook,
                    nextPoster = nextVideo?.poster,
                    nextUnlocked = nextUnlocked,
                    prevEp = prevEp,
                    totalEpisodes = totalEpisodes,
                    onReplay = {
                        player.seekTo(0)
                        player.play()
                        poke()
                    },
                    onNext = { goNext() },
                    onPrev = { prevEp?.let { openEpisode(it) } },
                    onEpisodes = {
                        showEpisodes = true
                        poke()
                    },
                    onToggleAuto = {
                        autoNext = !autoNext
                        store.setAutoNextEnabled(autoNext)
                    },
                )
            }
        }

        if (playBadge != null) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (playBadge == true) Icons.Filled.Pause else Icons.Filled.PlayArrow, null,
                    tint = Color.White, modifier = Modifier.size(30.dp),
                )
            }
        }

        if (heartAnim.value > 0f && favorite) {
            Box(Modifier.align(Alignment.Center)) {
                repeat(3) { i ->
                    Icon(
                        Icons.Filled.Favorite, null, tint = Rose,
                        modifier = Modifier
                            .size((26 + i * 10).dp)
                            .graphicsLayer {
                                val t = heartAnim.value
                                translationY = -120.dp.toPx() * t
                                translationX = (i - 1) * 26.dp.toPx() * t
                                alpha = (1f - t).coerceIn(0f, 1f)
                                scaleX = 0.7f + 0.4f * t
                                scaleY = 0.7f + 0.4f * t
                            },
                    )
                }
            }
        }

        if (showEpisodes && series != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showEpisodes = false },
                sheetState = sheetState,
                containerColor = Surface2,
                contentColor = Fg,
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 20.dp),
                ) {
                    Text(
                        "الحلقات" + if (totalEpisodes > 0) " · $totalEpisodes" else "",
                        color = Heading, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = Cairo,
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                        items(episodes, key = { it.n }) { ep ->
                            EpisodeRow(
                                episode = ep,
                                current = ep.n == episodeNumber,
                                unlocked = !ep.locked || store.isUnlocked(seriesId, ep.n),
                                onClick = { openEpisode(ep) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VipTag() {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Gold)
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text("VIP", color = Ink, fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = Cairo)
    }
}

@Composable
private fun Pill(text: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (active) Rose else Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, color = Color.White, fontSize = 9.sp, fontFamily = Cairo)
    }
}

@Composable
private fun RailAction(
    icon: ImageVector,
    active: Boolean = false,
    label: String? = null,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.38f))
                .border(1.dp, if (active) Rose.copy(alpha = 0.7f) else Line.copy(alpha = 0.45f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = if (active) Rose else Color.White, modifier = Modifier.size(19.dp))
        }
        if (label != null) {
            Spacer(Modifier.height(2.dp))
            Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 8.sp, fontFamily = Cairo)
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: Episode,
    current: Boolean,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (current) Rose.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (current) Rose else Surface1),
            contentAlignment = Alignment.Center,
        ) {
            Text("${episode.n}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                episode.title,
                color = if (current) Heading else Fg, fontSize = 12.sp, fontFamily = Cairo,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatClock(episode.duration), color = Muted, fontSize = 9.sp, fontFamily = Cairo)
                if (episode.vip) {
                    Spacer(Modifier.width(6.dp))
                    VipTag()
                }
            }
        }
        if (!unlocked) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, null, tint = Gold, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(3.dp))
                Text("${episode.cost}", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
            }
        }
    }
}

@Composable
private fun SeekBar(
    fraction: Float,
    bufferedFraction: Float,
    onPreview: (Float) -> Unit,
    onCommit: () -> Unit,
) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun fractionAt(x: Float) = (x / size.width.toFloat()).coerceIn(0f, 1f)
                    onPreview(fractionAt(down.position.x))
                    var event = awaitPointerEvent()
                    while (event.changes.any { it.pressed }) {
                        event.changes.firstOrNull()?.let {
                            if (it.pressed) {
                                onPreview(fractionAt(it.position.x))
                                it.consume()
                            }
                        }
                        event = awaitPointerEvent()
                    }
                    onCommit()
                }
            },
    ) {
        val cy = size.height / 2f
        val track = 4.dp.toPx()
        val radius = CornerRadius(track / 2f, track / 2f)
        val top = cy - track / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(0f, top),
            size = Size(size.width, track),
            cornerRadius = radius,
        )
        if (bufferedFraction > 0f) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.38f),
                topLeft = Offset(0f, top),
                size = Size(size.width * bufferedFraction, track),
                cornerRadius = radius,
            )
        }
        if (fraction > 0f) {
            drawRoundRect(
                color = Rose,
                topLeft = Offset(0f, top),
                size = Size(size.width * fraction, track),
                cornerRadius = radius,
            )
        }
        drawCircle(
            color = Color.White,
            radius = 5.dp.toPx(),
            center = Offset(size.width * fraction, cy),
        )
    }
}

private fun parsePublishAt(raw: String?): Long? {
    val stamp = raw?.trim()?.take(16) ?: return null
    if (stamp.length < 16) return null
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).parse(stamp)?.time
    }.getOrNull()
}

@Composable
private fun IconCircle(icon: ImageVector, size: Int = 38, onClick: () -> Unit) {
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

@Composable
private fun EndCard(
    episodeNumber: Int,
    episodeTitle: String,
    autoNext: Boolean,
    seconds: Int,
    hasNext: Boolean,
    nextEp: Episode?,
    nextHook: String?,
    nextPoster: String?,
    nextUnlocked: Boolean,
    prevEp: Episode?,
    totalEpisodes: Int,
    onReplay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onEpisodes: () -> Unit,
    onToggleAuto: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xF2150B21))
            .border(1.dp, Rose.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Rose.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = Rose, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "انتهت الحلقة $episodeNumber",
                    color = Color.White, fontSize = 15.sp,
                    fontWeight = FontWeight.Black, fontFamily = Cairo,
                )
                if (episodeTitle.isNotBlank()) {
                    Text(
                        episodeTitle,
                        color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, fontFamily = Cairo,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (hasNext) {
                CountdownRing(seconds = seconds, active = autoNext, onClick = onToggleAuto)
            }
        }

        if (nextEp != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Surface1.copy(alpha = 0.92f))
                    .padding(8.dp),
            ) {
                Box(
                    Modifier
                        .width(66.dp)
                        .height(88.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(listOf(Rose.copy(alpha = 0.4f), Surface2))),
                ) {
                    if (!nextPoster.isNullOrBlank()) {
                        AsyncImage(
                            model = nextPoster,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Rose),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                    if (nextEp.duration > 0) {
                        Box(
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                formatClock(nextEp.duration),
                                color = Color.White, fontSize = 8.sp, fontFamily = Cairo,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Rose.copy(alpha = 0.28f))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                "الحلقة ${nextEp.n} (التالية)",
                                color = RoseSoft, fontSize = 9.sp, fontFamily = Cairo,
                            )
                        }
                        if (nextEp.vip) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("حصري", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        nextEp.title,
                        color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    val teaser = nextHook?.takeIf { it.isNotBlank() } ?: nextEp.title
                    if (teaser != nextEp.title) {
                        Text(
                            teaser,
                            color = Color.White.copy(alpha = 0.66f), fontSize = 10.sp, fontFamily = Cairo,
                            maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Rose, Color(0xFFFF8AA0), RoseSoft),
                        ),
                    )
                    .clickable(onClick = onNext)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "تشغيل الحلقة ${nextEp.n} الآن",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = Cairo,
                    )
                    Text(
                        if (nextUnlocked) "اضغط للمتابعة" else "تُفتح مقابل ${nextEp.cost} عملة",
                        color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontFamily = Cairo,
                    )
                }
                if (!nextUnlocked) {
                    CoinPill(nextEp.cost)
                    Spacer(Modifier.width(6.dp))
                }
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward, null,
                    tint = Color.White, modifier = Modifier.size(16.dp),
                )
            }
        } else {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Rose)
                    .clickable(onClick = onReplay)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Replay, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "إعادة الحلقة $episodeNumber",
                    color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = Cairo,
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EndAction(Icons.Filled.Replay, "إعادة الحلقة $episodeNumber", Modifier.weight(1f), onReplay)
            if (prevEp != null) {
                EndAction(
                    Icons.Filled.SkipNext,
                    "الحلقة ${prevEp.n} (السابقة)",
                    Modifier.weight(1f),
                    onPrev,
                )
            }
            EndAction(
                Icons.AutoMirrored.Filled.FormatListBulleted,
                if (totalEpisodes > 0) "$totalEpisodes حلقة" else "الحلقات",
                Modifier.weight(1f),
                onEpisodes,
            )
        }
    }
}

@Composable
private fun EndAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Surface2.copy(alpha = 0.75f))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = RoseSoft, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = Color.White.copy(alpha = 0.86f), fontSize = 9.sp, fontFamily = Cairo,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CountdownRing(seconds: Int, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            val radius = (size.minDimension - stroke) / 2f
            val topLeft = Offset(size.width / 2f - radius, size.height / 2f - radius)
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = radius,
                style = Stroke(width = stroke),
            )
            if (active) {
                drawArc(
                    color = Rose,
                    startAngle = -90f,
                    sweepAngle = 360f * (5 - seconds.coerceIn(0, 5)) / 5f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            if (active) "$seconds" else "⏸",
            color = Rose, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo,
        )
    }
}
