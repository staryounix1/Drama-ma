package ai.mashhad.app.admin

import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import ai.mashhad.app.data.AdminSnapshot
import ai.mashhad.app.data.Announcement
import ai.mashhad.app.data.App
import ai.mashhad.app.data.EpisodeVideo
import ai.mashhad.app.data.R2Upload
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.SiteData
import ai.mashhad.app.data.SubtitleCue
import ai.mashhad.app.data.UserStore
import ai.mashhad.app.data.VideoProbe
import ai.mashhad.app.data.episodes
import ai.mashhad.app.data.formatViews
import ai.mashhad.app.data.probeVideo
import ai.mashhad.app.ui.GhostButton
import ai.mashhad.app.ui.GlassCard
import ai.mashhad.app.ui.GoldButton
import ai.mashhad.app.ui.PrimaryButton
import ai.mashhad.app.ui.theme.Cairo
import ai.mashhad.app.ui.theme.Danger
import ai.mashhad.app.ui.theme.Fg
import ai.mashhad.app.ui.theme.Gold
import ai.mashhad.app.ui.theme.Green
import ai.mashhad.app.ui.theme.Heading
import ai.mashhad.app.ui.theme.Ink
import ai.mashhad.app.ui.theme.Line
import ai.mashhad.app.ui.theme.Muted
import ai.mashhad.app.ui.theme.Rose
import ai.mashhad.app.ui.theme.RoseSoft
import ai.mashhad.app.ui.theme.Surface1
import ai.mashhad.app.ui.theme.Surface2
import ai.mashhad.app.ui.theme.Violet
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

private val adminTabs = listOf("الاستوديو", "رفع حلقة", "الحلقات", "الإشعارات")

@Composable
fun AdminRoot(
    site: SiteData,
    onBack: () -> Unit,
    onSiteChanged: () -> Unit,
    isAdmin: Boolean = false,
) {
    if (!isAdmin) {
        AdminDenied(onBack)
        return
    }
    var authed by remember { mutableStateOf(App.session.signedIn) }
    var snapshot by remember { mutableStateOf<AdminSnapshot?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var tab by rememberSaveable { mutableStateOf(0) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editorSeedId by rememberSaveable { mutableStateOf<String?>(null) }
    var manageSeriesId by rememberSaveable { mutableStateOf<String?>(null) }
    var uploadSeriesId by rememberSaveable { mutableStateOf<String?>(null) }
    var replaceTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var editEpisodeTarget by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val scope = rememberCoroutineScope()

    fun reload() {
        scope.launch {
            loading = true
            runCatching { App.session.snapshot() }
                .onSuccess {
                    snapshot = it
                    authed = true
                    error = null
                }
                .onFailure {
                    if (it is ai.mashhad.app.data.Unauthorized) authed = false else error = it.message
                }
            loading = false
        }
    }

    fun send(payload: JsonObject, message: String, followUp: JsonObject? = null) {
        scope.launch {
            loading = true
            runCatching {
                App.session.action(payload)
                if (followUp != null) App.session.action(followUp)
            }
                .onSuccess {
                    notice = message
                    onSiteChanged()
                    runCatching { App.session.snapshot() }.onSuccess { snapshot = it }
                }
                .onFailure {
                    if (it is ai.mashhad.app.data.Unauthorized) authed = false
                    error = it.message ?: "فشل الحفظ"
                }
            loading = false
        }
    }

    androidx.compose.runtime.LaunchedEffect(authed) {
        if (authed && snapshot == null && !loading) reload()
    }

    if (!authed) {
        AdminLogin(onBack = { onBack() }) {
            authed = true
            reload()
        }
        return
    }

    val current = snapshot?.site ?: site

    Column(Modifier.fillMaxSize().background(Ink).statusBarsPadding()) {
        AdminHeader(
            onChangeCount = snapshot?.changes ?: 0,
            draft = snapshot?.draft == true,
            loading = loading,
            onBack = onBack,
            onRefresh = { reload() },
            onPublish = {
                send(buildJsonObject { put("action", "publish") }, "تم نشر كل التغييرات في التطبيق")
            },
            onDiscard = {
                send(buildJsonObject { put("action", "discard") }, "تم تجاهل المسودة والعودة للمنشور")
            },
        )
        if (error != null) {
            Box(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF33131A))
                    .padding(10.dp),
            ) {
                Text(error.orEmpty(), color = Color(0xFFFF9AA8), style = MaterialTheme.typography.bodySmall)
            }
        }
        if (notice != null) {
            Box(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0E2A1E))
                    .clickable { notice = null }
                    .padding(10.dp),
            ) {
                Text("$notice ✓", color = Color(0xFF7CF0C0), style = MaterialTheme.typography.bodySmall)
            }
        }
        Box(Modifier.weight(1f)) {
            val replace = replaceTarget
            val replaceOwner = replace?.let { p -> current.series.firstOrNull { it.id == p.first } }
            val editEpi = editEpisodeTarget
            val editOwner = editEpi?.let { p -> current.series.firstOrNull { it.id == p.first } }
            val manageSeries = manageSeriesId?.let { id -> current.series.firstOrNull { it.id == id } }
            if (editEpi != null && editOwner != null) {
                AdminEpisodeEdit(
                    series = editOwner,
                    episode = editOwner.videos.firstOrNull { it.n == editEpi.second }
                        ?: EpisodeVideo(n = editEpi.second),
                    onClose = { editEpisodeTarget = null },
                    onSave = { updated ->
                        send(
                            buildJsonObject {
                                put("action", "saveEpisode")
                                put("seriesId", editOwner.id)
                                put("episode", episodeJson(updated))
                            },
                            "حُفظت الحلقة ${updated.n}",
                        )
                        editEpisodeTarget = null
                    },
                )
            } else if (replace != null && replaceOwner != null) {
                AdminEpisodeReplace(
                    series = replaceOwner,
                    episode = replaceOwner.videos.firstOrNull { it.n == replace.second }
                        ?: EpisodeVideo(n = replace.second),
                    onClose = { replaceTarget = null },
                    onSubmit = { updated, publish ->
                        send(
                            buildJsonObject {
                                put("action", "saveEpisode")
                                put("seriesId", replaceOwner.id)
                                put("episode", episodeJson(updated))
                            },
                            "استُبدل فيديو الحلقة ${updated.n}",
                            followUp = if (publish) {
                                buildJsonObject {
                                    put("action", "publishEpisode")
                                    put("seriesId", replaceOwner.id)
                                    put("n", updated.n)
                                }
                            } else {
                                null
                            },
                        )
                        replaceTarget = null
                    },
                )
            } else if (manageSeries != null) {
                AdminSeriesManage(
                    series = manageSeries,
                    featuredId = site.settings.featuredId,
                    onClose = { manageSeriesId = null },
                    onPin = { id ->
                        send(
                            buildJsonObject {
                                put("action", "saveSettings")
                                putJsonObject("settings") { put("featuredId", id ?: "") }
                            },
                            if (id == null) "أُزيل المسلسل من البانر الرئيسي" else "ثُبّت المسلسل في البانر الرئيسي",
                        )
                    },
                    onSave = { series, publishNow ->
                        send(
                            buildJsonObject {
                                put("action", "saveSeries")
                                put("series", Json.encodeToJsonElement(Series.serializer(), series))
                            },
                            if (publishNow) "حُفظ المسلسل ونُشر" else "حُفظ المسلسل كمسودة",
                            followUp = if (publishNow) buildJsonObject { put("action", "publish") } else null,
                        )
                    },
                    onSaveEpisode = { id, episode ->
                        send(
                            buildJsonObject {
                                put("action", "saveEpisode")
                                put("seriesId", id)
                                put("episode", episodeJson(episode))
                            },
                            "حُفظت الحلقة ${episode.n}",
                        )
                    },
                    onDeleteEpisode = { id, n ->
                        send(
                            buildJsonObject {
                                put("action", "deleteEpisode")
                                put("seriesId", id)
                                put("n", n)
                            },
                            "حُذفت الحلقة $n",
                        )
                    },
                    onPublishEpisode = { id, n ->
                        send(
                            buildJsonObject {
                                put("action", "publishEpisode")
                                put("seriesId", id)
                                put("n", n)
                            },
                            "نُشرت الحلقة $n",
                        )
                    },
                    onGoUpload = {
                        uploadSeriesId = manageSeries.id
                        manageSeriesId = null
                        tab = 1
                    },
                    onReplaceVideo = { n -> replaceTarget = manageSeries.id to n },
                    onEditEpisode = { n -> editEpisodeTarget = manageSeries.id to n },
                )
            } else if (editorOpen) {
                AdminSeriesEditor(
                    site = current,
                    seed = editorSeedId?.let { id -> current.series.firstOrNull { it.id == id } },
                    onClose = { editorOpen = false },
                    onSaveIdentity = { series ->
                        send(
                            buildJsonObject {
                                put("action", "saveSeries")
                                put("series", Json.encodeToJsonElement(Series.serializer(), series))
                            },
                            "حُفظت هوية المسلسل",
                        )
                    },
                    onSaveEpisode = { id, episode ->
                        send(
                            buildJsonObject {
                                put("action", "saveEpisode")
                                put("seriesId", id)
                                put("episode", episodeJson(episode))
                            },
                            "حُفظت الحلقة ${episode.n}",
                        )
                    },
                    onDeleteEpisode = { id, n ->
                        send(
                            buildJsonObject {
                                put("action", "deleteEpisode")
                                put("seriesId", id)
                                put("n", n)
                            },
                            "حُذفت الحلقة $n",
                        )
                    },
                    onCommit = { series, publishAt, announce, feature ->
                        editorOpen = false
                        scope.launch {
                            loading = true
                            runCatching {
                                App.session.action(
                                    buildJsonObject {
                                        put("action", "saveSeries")
                                        put("series", Json.encodeToJsonElement(Series.serializer(), series))
                                    },
                                )
                                series.videos.forEach { video ->
                                    if (publishAt == null) {
                                        App.session.action(
                                            buildJsonObject {
                                                put("action", "publishEpisode")
                                                put("seriesId", series.id)
                                                put("n", video.n)
                                            },
                                        )
                                    } else {
                                        App.session.action(
                                            buildJsonObject {
                                                put("action", "saveEpisode")
                                                put("seriesId", series.id)
                                                put("episode", episodeJson(video.copy(draft = false, publishAt = publishAt)))
                                            },
                                        )
                                    }
                                }
                                if (feature) {
                                    App.session.action(
                                        buildJsonObject {
                                            put("action", "saveSettings")
                                            putJsonObject("settings") { put("featuredId", series.id) }
                                        },
                                    )
                                }
                                if (announce) {
                                    App.session.action(
                                        buildJsonObject {
                                            put("action", "saveAnnouncement")
                                            putJsonObject("announcement") {
                                                put("title", "🎬 ${series.title}")
                                                put("body", series.tagline.ifBlank { "ابدأ المشاهدة الآن" })
                                                put("seriesId", series.id)
                                                put("episode", 1)
                                                put("channel", "push")
                                                put("vipOnly", false)
                                                put("active", true)
                                            }
                                        },
                                    )
                                    App.session.action(buildJsonObject { put("action", "launchAnnouncement") })
                                }
                                App.session.action(buildJsonObject { put("action", "publish") })
                            }
                                .onSuccess {
                                    notice = if (publishAt == null) "نُشر المسلسل" else "جُدول النشر"
                                    onSiteChanged()
                                    runCatching { App.session.snapshot() }.onSuccess { snapshot = it }
                                }
                                .onFailure {
                                    if (it is ai.mashhad.app.data.Unauthorized) authed = false
                                    error = it.message ?: "فشل الاعتماد"
                                }
                            loading = false
                        }
                    },
                )
            } else when (tab) {
                0 -> StudioHome(
                    site = current,
                    changes = snapshot?.changes ?: 0,
                    draft = snapshot?.draft == true,
                    onGoUpload = { uploadSeriesId = null; tab = 1 },
                    onGoEpisodes = { tab = 2 },
                    onGoNotifications = { tab = 3 },
                    onNewSeries = {
                        editorSeedId = null
                        editorOpen = true
                    },
                    onEditSeries = { id ->
                        manageSeriesId = id
                        editorOpen = false
                    },
                    onTogglePublish = { id ->
                        send(buildJsonObject { put("action", "togglePublish"); put("id", id) }, "تم تبديل حالة النشر")
                    },
                    onRefresh = { reload() },
                    onPublish = {
                        send(buildJsonObject { put("action", "publish") }, "تم نشر كل التغييرات في التطبيق")
                    },
                    onDiscard = {
                        send(buildJsonObject { put("action", "discard") }, "تم تجاهل المسودة والعودة للمنشور")
                    },
                )
                1 -> AdminUpload(
                    site = current,
                    initialSeriesId = uploadSeriesId,
                    onSave = { seriesId, episode, message ->
                        send(
                            buildJsonObject {
                                put("action", "saveEpisode")
                                put("seriesId", seriesId)
                                putJsonObject("episode") {
                                    put("n", episode.n)
                                    put("src", episode.src)
                                    episode.title?.let { put("title", it) }
                                    episode.hook?.let { put("hook", it) }
                                    episode.poster?.let { put("poster", it) }
                                    episode.duration?.let { put("duration", it) }
                                    episode.publishAt?.let { put("publishAt", it) }
                                    if (episode.vipAccess) put("vipAccess", true)
                                    if (episode.draft) put("draft", true)
                                }
                                put("publishNow", !episode.draft)
                            },
                            message,
                        )
                    },
                    onClose = { tab = 2 },
                )
                2 -> AdminEpisodes(
                    site = current,
                    onPublishEpisode = { seriesId, n ->
                        send(
                            buildJsonObject {
                                put("action", "publishEpisode")
                                put("seriesId", seriesId)
                                put("n", n)
                            },
                            "نُشرت الحلقة $n",
                        )
                    },
                    onDeleteEpisode = { seriesId, n ->
                        send(
                            buildJsonObject {
                                put("action", "deleteEpisode")
                                put("seriesId", seriesId)
                                put("n", n)
                            },
                            "حُذفت الحلقة $n",
                        )
                    },
                    onGoUpload = { tab = 1 },
                )
                else -> AdminNotifications(
                    site = current,
                    onSave = { announcement, launch ->
                        send(
                            buildJsonObject {
                                put("action", "saveAnnouncement")
                                putJsonObject("announcement") {
                                    put("title", announcement.title)
                                    put("body", announcement.body)
                                    put("seriesId", announcement.seriesId)
                                    put("episode", announcement.episode)
                                    put("channel", announcement.channel)
                                    put("vipOnly", announcement.vipOnly)
                                    put("active", announcement.active)
                                }
                            },
                            if (launch) "تم إرسال الإشعار وإطلاقه" else "حُفظ الإشعار في المسودة",
                            followUp = if (launch) buildJsonObject { put("action", "launchAnnouncement") } else null,
                        )
                    },
                )
            }
        }
        AdminTabs(tab) { tab = it }
    }
}

@Composable
private fun AdminHeader(
    onChangeCount: Int,
    draft: Boolean,
    loading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onPublish: () -> Unit,
    onDiscard: () -> Unit,
) {
    Column(
        Modifier
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Surface2)
                    .border(1.dp, Line, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp)) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("استوديو الإدارة", style = MaterialTheme.typography.headlineSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Green))
                    Spacer(Modifier.width(5.dp))
                    Text("البث متصل · أنت مدير", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (loading) {
                Text("…", color = RoseSoft, fontSize = 18.sp)
            } else {
                Icon(
                    Icons.Filled.Refresh, "تحديث", tint = Muted,
                    modifier = Modifier.size(22.dp).clickable(onClick = onRefresh),
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (draft) Color(0xFF2A230A) else Surface1)
                .border(1.dp, if (draft) Gold.copy(alpha = 0.4f) else Line, RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (draft) "تغييرات غير منشورة ($onChangeCount)" else "لا تغييرات غير منشورة",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (draft) Gold else Fg,
                )
                Text("حتى تنشر، الزوار يرون النسخة الحالية", style = MaterialTheme.typography.labelSmall)
            }
            if (draft) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Surface2)
                            .clickable(onClick = onDiscard)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) { Text("تجاهل", style = MaterialTheme.typography.labelMedium) }
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Gold)
                            .clickable(onClick = onPublish)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) { Text("نشر", style = MaterialTheme.typography.labelMedium, color = Color(0xFF2A1B00), fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun AdminTabs(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Surface1)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 7.dp),
    ) {
        adminTabs.forEachIndexed { index, label ->
            Column(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (selected == index) Rose.copy(alpha = 0.16f) else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    label,
                    fontSize = 11.sp,
                    fontFamily = Cairo,
                    fontWeight = if (selected == index) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected == index) RoseSoft else Muted,
                )
            }
        }
    }
}

@Composable
private fun AdminDenied(onBack: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Ink, Color(0xFF150B16))))
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface2),
                contentAlignment = Alignment.Center,
            ) {
                Text("🔒", fontSize = 26.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text("لوحة التحكم للمشرفين فقط", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "هذا الحساب لا يملك دور المشرف. سجّل الدخول بحساب إداري معتمد لفتح اللوحة.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            Spacer(Modifier.height(20.dp))
            GhostButton("رجوع", Modifier.fillMaxWidth(), onClick = onBack)
        }
    }
}

@Composable
private fun AdminLogin(onBack: () -> Unit, onSuccess: () -> Unit) {
    val creating = !App.session.hasPassword
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Ink, Color(0xFF150B16))))
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Rose, Violet))),
                contentAlignment = Alignment.Center,
            ) {
                Text("م", fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 30.sp, color = Color.White)
            }
            Spacer(Modifier.height(16.dp))
            Text("لوحة تحكم مشهد", style = MaterialTheme.typography.headlineMedium)
            Text(
                if (creating) "أنشئ كلمة مرور الإدارة لهذا الجهاز" else "ادخل بكلمة مرور الإدارة",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(22.dp))
            AdminField(
                label = "كلمة المرور",
                value = password,
                onChange = { password = it },
                password = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (creating) {
                Spacer(Modifier.height(10.dp))
                AdminField(
                    label = "تأكيد كلمة المرور",
                    value = confirm,
                    onChange = { confirm = it },
                    password = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error.orEmpty(), color = Color(0xFFFF9AA8), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton(
                when {
                    busy -> "جارٍ التنفيذ…"
                    creating -> "إنشاء ودخول"
                    else -> "دخول"
                },
                Modifier.fillMaxWidth(),
                enabled = !busy && password.isNotEmpty(),
            ) {
                busy = true
                scope.launch {
                    val message = if (creating) {
                        App.session.setupAdmin(password, confirm)
                    } else {
                        App.session.login(password)
                    }
                    if (message == null) onSuccess() else error = message
                    busy = false
                }
            }
            Spacer(Modifier.height(10.dp))
            GhostButton("رجوع", Modifier.fillMaxWidth(), onClick = onBack)
            Spacer(Modifier.height(18.dp))
            Text(
                "تُحفظ الإدارة والمحتوى على هذا الجهاز فقط، بلا خادم خارجي",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
        }
    }
}

@Composable
private fun AdminField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    password: Boolean = false,
    numeric: Boolean = false,
    minLines: Int = 1,
    placeholder: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        placeholder = placeholder?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
        singleLine = minLines == 1,
        minLines = minLines,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text,
            imeAction = if (minLines == 1) ImeAction.Next else ImeAction.Default,
        ),
        textStyle = MaterialTheme.typography.bodyMedium,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Rose,
            unfocusedBorderColor = Line,
            focusedContainerColor = Surface1,
            unfocusedContainerColor = Surface1,
            focusedTextColor = Fg,
            unfocusedTextColor = Fg,
            cursorColor = Rose,
            focusedLabelColor = RoseSoft,
            unfocusedLabelColor = Muted,
        ),
        modifier = modifier,
    )
}

@Composable
private fun KpiCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    sub: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp)) }
        Spacer(Modifier.height(10.dp))
        Text(value, fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Fg)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Fg, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(sub, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun AdminDashboard(
    site: SiteData,
    onGoUpload: () -> Unit,
    onGoEpisodes: () -> Unit,
    onGoNotifications: () -> Unit,
    onTogglePublish: (String) -> Unit,
    onMove: (String, String) -> Unit,
    onRefresh: () -> Unit,
) {
    val allVideos = site.series.flatMap { s -> s.videos.map { s to it } }
    val drafts = allVideos.count { it.second.draft }
    val scheduled = allVideos.count { !it.second.publishAt.isNullOrBlank() }
    val published = site.series.count { it.published != false }
    val live = allVideos.count { it.second.draft != true }
    val totalViews = site.series.sumOf { it.views }
    val topSeries = site.series.sortedByDescending { it.views }.take(5)
    val maxTopViews = topSeries.maxOfOrNull { it.views }?.coerceAtLeast(1) ?: 1
    val maxPack = site.packs.maxOfOrNull { it.coins + it.bonus }?.coerceAtLeast(1) ?: 1

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2A1020), Surface1, Color(0xFF141020))))
                    .border(1.dp, Rose.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.16f))
                            .clickable(onClick = onGoNotifications),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Notifications, null, tint = RoseSoft, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("استوديو الإدارة والمراقبة", style = MaterialTheme.typography.titleLarge, color = Heading)
                        Text(
                            "لوحة التحكم التنفيذية لمكتبة مشهد",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Surface2)
                            .clickable(onClick = onRefresh),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Settings, null, tint = Fg, modifier = Modifier.size(18.dp)) }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Green))
                    Spacer(Modifier.width(6.dp))
                    Text("التخزين المحلي متصل", style = MaterialTheme.typography.labelSmall, color = Fg)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.14f))
                            .border(1.dp, Gold.copy(alpha = 0.4f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text("مشرف معتمد", fontSize = 9.sp, fontFamily = Cairo, color = Gold)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    Icons.Filled.Star, "${site.series.size}", "المكتبة", "$published منشور", Heading,
                    Modifier.weight(1f),
                )
                KpiCard(
                    Icons.Filled.Visibility, "$live", "حلقات مباشرة", "${allVideos.size} فيديو", Green,
                    Modifier.weight(1f),
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    Icons.Filled.Edit, "$drafts", "مسودات معلّقة", "$scheduled مجدولة", Gold,
                    Modifier.weight(1f),
                )
                KpiCard(
                    Icons.Filled.Bolt, formatViews(totalViews), "مشاهدة", "إجمالي المكتبة", Violet,
                    Modifier.weight(1f),
                )
            }
        }
        item {
            Text("إجراءات الإشراف", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction("رفع حلقة", Icons.Filled.Upload, Modifier.weight(1f), onGoUpload)
                QuickAction("الحلقات", Icons.Filled.Edit, Modifier.weight(1f), onGoEpisodes)
                QuickAction("إشعار", Icons.Filled.Notifications, Modifier.weight(1f), onGoNotifications)
                QuickAction("تحديث", Icons.Filled.Refresh, Modifier.weight(1f), onRefresh)
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تدفق العملات", style = MaterialTheme.typography.titleMedium, color = Gold)
                    Spacer(Modifier.weight(1f))
                    Text("${site.packs.size} باقة", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
                Spacer(Modifier.height(10.dp))
                if (site.packs.isEmpty()) {
                    Text("لا باقات معرّفة في الكتالوج.", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    site.packs.sortedByDescending { it.coins + it.bonus }.take(4).forEach { pack ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                            Text(
                                "${pack.coins + pack.bonus} عملة",
                                style = MaterialTheme.typography.labelSmall,
                                color = Fg,
                                modifier = Modifier.width(86.dp),
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f)),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(((pack.coins + pack.bonus).toFloat() / maxPack).coerceIn(0.04f, 1f))
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(Brush.horizontalGradient(listOf(Gold, Color(0xFFFFE08A)))),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (pack.price > 0) "${pack.price.toInt()} ج.م" else "مجانية",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${site.plans.size}", style = MaterialTheme.typography.headlineSmall)
                        Text("خطة VIP", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${site.settings.startingCoins}", style = MaterialTheme.typography.headlineSmall)
                        Text("رصيد البداية", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${site.settings.dailyReward}", style = MaterialTheme.typography.headlineSmall)
                        Text("مكافأة الحضور", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("المدفوعات والإيرادات", style = MaterialTheme.typography.titleMedium, color = Fg)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Muted.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("غير متاح", fontSize = 9.sp, fontFamily = Cairo, color = Muted) }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "لا بوابة دفع مدمجة في هذا الإصدار، فلا توجد إيرادات أو مشتركون حقيقيون لعرضهم. الباقات والأسعار تُدار في الكتالوج فقط.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }
        item {
            Text("ترتيب TOP", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                topSeries.forEachIndexed { index, series ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 5.dp),
                    ) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) Gold.copy(alpha = 0.2f) else Surface2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${index + 1}",
                                fontSize = 10.sp,
                                fontFamily = Cairo,
                                color = if (index == 0) Gold else Muted,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            series.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = Fg,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(formatViews(series.views), style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((series.views.toFloat() / maxTopViews).coerceIn(0.04f, 1f))
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(Rose, RoseSoft))),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
        item {
            Text("أداء المسلسلات", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        }
        items(site.series) { series ->
            SeriesRow(
                series = series,
                onTogglePublish = { onTogglePublish(series.id) },
                onMoveUp = { onMove(series.id, "up") },
                onMoveDown = { onMove(series.id, "down") },
            )
        }
        item {
            Text(
                "ملاحظة: التعديلات تُحفظ على هذا الجهاز. اضغط «نشر» لتصبح مرئية في التطبيق، و«تجاهل» للتراجع عن المسودة.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier.padding(vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = RoseSoft, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 10.sp, fontFamily = Cairo, color = Fg, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SeriesRow(series: Series, onTogglePublish: () -> Unit, onMoveUp: () -> Unit, onMoveDown: () -> Unit) {
    val eps = series.videos.size
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(series.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${series.episodeCount} حلقة · $eps فيديو · ${formatViews(series.views)} مشاهدة",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(if (series.published != false) Green.copy(alpha = 0.16f) else Gold.copy(alpha = 0.15f))
                    .clickable(onClick = onTogglePublish)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    if (series.published != false) "منشور" else "مخفي",
                    fontSize = 9.sp,
                    fontFamily = Cairo,
                    color = if (series.published != false) Green else Gold,
                )
            }
            Spacer(Modifier.width(6.dp))
            IconButton(onClick = onMoveUp, modifier = Modifier.size(30.dp)) {
                Text("↑", color = Muted)
            }
            IconButton(onClick = onMoveDown, modifier = Modifier.size(30.dp)) {
                Text("↓", color = Muted)
            }
        }
        Spacer(Modifier.height(8.dp))
        val maxViews = series.views.coerceAtLeast(1)
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth((series.views.toFloat() / maxViews).coerceIn(0.05f, 1f))
                    .height(4.dp)
                    .background(Brush.horizontalGradient(listOf(Rose, RoseSoft))),
            )
        }
    }
}

@Composable
private fun AdminUpload(
    site: SiteData,
    initialSeriesId: String? = null,
    onSave: (String, EpisodeVideo, String) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var seriesId by rememberSaveable {
        mutableStateOf(initialSeriesId ?: site.series.firstOrNull()?.id ?: "")
    }
    var number by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var hook by rememberSaveable { mutableStateOf("") }
    var src by rememberSaveable { mutableStateOf("") }
    var poster by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    var schedule by rememberSaveable { mutableStateOf("") }
    var vip by rememberSaveable { mutableStateOf(false) }
    var publishNow by rememberSaveable { mutableStateOf(false) }
    var picker by remember { mutableStateOf(false) }
    var localName by rememberSaveable { mutableStateOf("") }
    var localSize by rememberSaveable { mutableStateOf(0L) }
    var localSeconds by rememberSaveable { mutableStateOf(0) }
    var copying by remember { mutableStateOf<Float?>(null) }
    var pickError by remember { mutableStateOf<String?>(null) }
    var probe by remember { mutableStateOf<VideoProbe?>(null) }
    var probing by remember { mutableStateOf(false) }
    var forceSave by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf<Float?>(null) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var cancelUpload by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                copying = 0f
                pickError = null
                val previous = src.removePrefix("file://")
                try {
                    val (file, seconds) = copyPickedVideo(context, uri) { p -> copying = p }
                    if (previous.startsWith(context.filesDir.absolutePath)) File(previous).delete()
                    src = "file://${file.absolutePath}"
                    localName = file.name.substringAfter('-')
                    localSize = file.length()
                    localSeconds = seconds
                    probe = null
                    forceSave = false
                    if (seconds > 0) duration = seconds.toString()
                } catch (e: Exception) {
                    pickError = e.message?.takeIf { it.isNotBlank() } ?: "تعذّر نسخ الملف إلى التطبيق"
                }
                copying = null
            }
        }
    }

    val selected = site.series.firstOrNull { it.id == seriesId }
    val suggestions = listOf(
        "سرّ في الطابق الأخير",
        "ليلة واحدة غيّرت كل شيء",
        "الحلقة التي انتظرها الجميع",
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().imePadding(),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("رفع حلقة جديدة", style = MaterialTheme.typography.headlineSmall, color = Heading)
                    Text(
                        "استوديو المبدعين — أضف الحلقة إلى مسلسل قائم",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Surface2)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.Close, "إغلاق", tint = Muted, modifier = Modifier.size(16.dp)) }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ملف الفيديو", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("رفع حقيقي", fontSize = 9.sp, fontFamily = Cairo, color = RoseSoft) }
                }
                Spacer(Modifier.height(10.dp))
                when {
                    copying != null -> {
                        val progress = copying ?: 0f
                        Text(
                            "جارٍ نسخ الملف إلى مجلد التطبيق… ${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = Fg,
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f)),
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(Rose, RoseSoft))),
                            )
                        }
                    }
                    src.startsWith("file://") -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Green.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Filled.Check, null, tint = Green, modifier = Modifier.size(18.dp)) }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    localName.ifBlank { "ملف الفيديو" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Fg,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    buildString {
                                        if (localSize > 0) append("${"%.1f".format(localSize / 1048576f)} م.ب")
                                        if (localSeconds > 0) {
                                            if (isNotEmpty()) append(" · ")
                                            append("%d:%02d".format(localSeconds / 60, localSeconds % 60))
                                        }
                                    }.ifBlank { "ملف محلي جاهز" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GhostButton("استبدال الملف", Modifier.weight(1f)) { filePicker.launch(arrayOf("video/*")) }
                            GhostButton("حذف", Modifier.weight(1f)) {
                                val old = src.removePrefix("file://")
                                if (old.startsWith(context.filesDir.absolutePath)) File(old).delete()
                                src = ""
                                localName = ""
                                localSize = 0L
                                localSeconds = 0
                                probe = null
                                forceSave = false
                            }
                        }
                        if (R2Upload.configured) {
                            Spacer(Modifier.height(10.dp))
                            val progress = uploading
                            if (progress != null) {
                                Text(
                                    "جارٍ الرفع إلى R2… ${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Fg,
                                )
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.1f)),
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(Brush.horizontalGradient(listOf(Rose, RoseSoft))),
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                GhostButton("إلغاء الرفع", Modifier.fillMaxWidth()) { cancelUpload = true }
                            } else {
                                PrimaryButton("رفع إلى R2", Modifier.fillMaxWidth()) {
                                    uploadError = null
                                    cancelUpload = false
                                    uploading = 0f
                                    scope.launch {
                                        val file = File(src.removePrefix("file://"))
                                        try {
                                            val publicUrl = R2Upload.upload(
                                                file = file,
                                                seriesId = seriesId,
                                                episodeNumber = number.toIntOrNull() ?: 1,
                                                onProgress = { p -> uploading = p },
                                                isCancelled = { cancelUpload },
                                            )
                                            src = publicUrl
                                            probe = null
                                            forceSave = false
                                            localName = ""
                                            localSize = 0L
                                            localSeconds = 0
                                            // الرابط العام يكفي للتشغيل: نحرّر مساحة الجهاز.
                                            if (file.absolutePath.startsWith(context.filesDir.absolutePath)) file.delete()
                                            probing = true
                                            probe = probeVideo(publicUrl)
                                            probing = false
                                        } catch (e: Exception) {
                                            uploadError = when {
                                                cancelUpload -> "أُلغي الرفع"
                                                else -> e.message?.takeIf { it.isNotBlank() } ?: "تعذّر الرفع إلى R2"
                                            }
                                        } finally {
                                            uploading = null
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "يُرفع الملف إلى R2 ويصبح رابطًا عامًا يعمل على كل الأجهزة.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Muted,
                                )
                            }
                            if (uploadError != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(uploadError.orEmpty(), color = RoseSoft, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Upload, null, tint = RoseSoft, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("اختر فيديو من جهازك", style = MaterialTheme.typography.titleSmall, color = Fg)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "MP4 أو MKV — يُنسخ الملف إلى التطبيق وتُقرأ مدته تلقائيًا",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                            Spacer(Modifier.height(12.dp))
                            PrimaryButton("اختيار فيديو", Modifier.fillMaxWidth()) {
                                filePicker.launch(arrayOf("video/*"))
                            }
                        }
                    }
                }
                if (pickError != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(pickError.orEmpty(), color = RoseSoft, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (R2Upload.configured) {
                        "الرفع إلى R2 يمنح الحلقة رابطًا عامًا، والنسخة المحلية تبقى بديلًا عند فشل الرفع."
                    } else {
                        "لا يوجد ترميز أو DRM على خادم: الملف يُحفظ داخل التطبيق ويُشغَّل محليًا على هذا الجهاز."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                Text("بيانات الحلقة", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Surface2)
                        .border(1.dp, Line, RoundedCornerShape(14.dp))
                        .clickable { picker = true }
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("المسلسل", style = MaterialTheme.typography.labelSmall)
                            Text(
                                selected?.title ?: "اختر مسلسلًا",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text("تغيير", color = RoseSoft, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminField("رقم الحلقة", number, { number = it.filter(Char::isDigit) }, Modifier.weight(1f), numeric = true)
                    AdminField("المدة (ثانية)", duration, { duration = it.filter(Char::isDigit) }, Modifier.weight(1f), numeric = true)
                }
                Spacer(Modifier.height(8.dp))
                AdminField("رابط الفيديو (MP4/HLS)", src, { src = it.trim(); probe = null; forceSave = false }, Modifier.fillMaxWidth(), placeholder = "asset:///demo/clip-1.mp4 أو https://…/episode.mp4")
                if (src.startsWith("https://")) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GhostButton(if (probing) "جارٍ الفحص…" else "اختبار الرابط", Modifier.weight(1f)) {
                            if (!probing) {
                                scope.launch {
                                    probing = true
                                    probe = probeVideo(src)
                                    probing = false
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            probe?.summary ?: "لازم قبل الحفظ",
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                probe == null -> Muted
                                probe?.isVideoFile == true -> Green
                                else -> RoseSoft
                            },
                            modifier = Modifier.weight(1.4f),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                AdminField("عنوان الحلقة", title, { title = it }, Modifier.fillMaxWidth(), placeholder = "اختياري")
                Spacer(Modifier.height(8.dp))
                AdminField("التشويق (hook)", hook, { hook = it }, Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                AdminField("رابط صورة الغلاف", poster, { poster = it }, Modifier.fillMaxWidth(), placeholder = "اختياري")
            }
        }
        item { Text("التشويق بالذكاء الاصطناعي", style = MaterialTheme.typography.titleMedium) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                suggestions.forEach { s ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Surface1)
                            .border(1.dp, Line, RoundedCornerShape(12.dp))
                            .clickable { hook = s }
                            .padding(8.dp),
                    ) { Text(s, style = MaterialTheme.typography.labelSmall, maxLines = 2) }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("حلقة VIP", style = MaterialTheme.typography.titleMedium, color = Gold)
                        Text("متاحة لأصحاب العضوية فقط", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(
                        checked = vip,
                        onCheckedChange = { vip = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = Gold, checkedThumbColor = Color(0xFF2A1B00)),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("نشر فوري", style = MaterialTheme.typography.titleMedium)
                        Text("أطفئه لحفظها كمسودة أو جدولة", style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(
                        checked = publishNow,
                        onCheckedChange = { on ->
                            publishNow = on
                            if (on) schedule = ""
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = Rose, checkedThumbColor = Color.White),
                    )
                }
                Spacer(Modifier.height(8.dp))
                AdminField(
                    "جدولة النشر (اختياري)",
                    schedule,
                    { schedule = it },
                    Modifier.fillMaxWidth(),
                    placeholder = "2026-12-01T20:00",
                )
            }
        }
        item {
            val ready = seriesId.isNotBlank() && number.isNotBlank() && src.isNotBlank()
            val remote = src.startsWith("https://")
            val checked = probe
            val blocked = remote && (checked == null || (!checked.isVideoFile && !forceSave))
            PrimaryButton(
                "حفظ الحلقة",
                Modifier.fillMaxWidth(),
                enabled = ready && !blocked,
            ) {
                onSave(
                    seriesId,
                    EpisodeVideo(
                        n = number.toIntOrNull() ?: 1,
                        src = src.trim(),
                        title = title.trim().takeIf { it.isNotEmpty() },
                        hook = hook.trim().takeIf { it.isNotEmpty() },
                        poster = poster.trim().takeIf { it.isNotEmpty() },
                        duration = duration.toIntOrNull()?.takeIf { it > 0 },
                        publishAt = schedule.trim().takeIf { it.isNotEmpty() && !publishNow },
                        vipAccess = vip,
                        draft = !publishNow,
                    ),
                    if (publishNow) "حُفظت الحلقة ونُشرت" else "حُفظت الحلقة كمسودة",
                )
            }
            if (remote && checked == null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "اختبر الرابط أولًا: لا يُحفظ رابط لم نتأكد أنه ملف فيديو.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Gold,
                )
            }
            if (remote && checked != null && !checked.isVideoFile && !forceSave) {
                Spacer(Modifier.height(8.dp))
                GhostButton("حفظ رغم أن الرابط ليس ملف فيديو") { forceSave = true }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (publishNow) "ستظهر الحلقة للمشاهدين بعد الحفظ مباشرة."
                else "ستُحفظ كمسودة ولا تظهر للمشاهدين قبل النشر.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
            )
            Spacer(Modifier.height(18.dp))
        }
    }

    if (picker) {
        AlertDialog(
            onDismissRequest = { picker = false },
            containerColor = Surface2,
            title = { Text("اختر المسلسل", color = Heading) },
            text = {
                LazyColumn(Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(site.series) { s ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (s.id == seriesId) Rose.copy(alpha = 0.15f) else Surface1)
                                .clickable {
                                    seriesId = s.id
                                    picker = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(s.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (s.id == seriesId) Icon(Icons.Filled.Check, null, tint = Rose, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picker = false }) { Text("إغلاق", color = Muted) } },
        )
    }
}

@Composable
private fun AdminEpisodes(
    site: SiteData,
    onPublishEpisode: (String, Int) -> Unit,
    onDeleteEpisode: (String, Int) -> Unit,
    onGoUpload: () -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf("الكل") }
    var seriesFilter by rememberSaveable { mutableStateOf("") }
    val rows = site.series.flatMap { s -> s.videos.map { s to it } }
    val filtered = rows.filter { (s, v) ->
        (seriesFilter.isEmpty() || s.id == seriesFilter || s.title == seriesFilter) &&
            when (filter) {
                "مسودات" -> v.draft
                "مجدولة" -> !v.publishAt.isNullOrBlank()
                "منشورة" -> !v.draft && v.publishAt.isNullOrBlank()
                else -> true
            }
    }
    val scheduled = rows.count { !it.second.publishAt.isNullOrBlank() }
    val drafts = rows.count { it.second.draft }
    val publishedCount = rows.count { !it.second.draft && it.second.publishAt.isNullOrBlank() }
    val grouped = filtered
        .sortedByDescending { it.second.publishAt.orEmpty() }
        .groupBy { it.second.publishAt?.take(10)?.takeIf { d -> d.isNotBlank() } ?: "بدون جدولة" }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("استوديو المبدعين • البث والجدولة", fontSize = 9.sp, fontFamily = Cairo, color = RoseSoft) }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.14f))
                            .border(1.dp, Gold.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("إدارة المحتوى", fontSize = 9.sp, fontFamily = Cairo, color = Gold) }
                }
                Spacer(Modifier.height(8.dp))
                Text("الحلقات والجدولة", style = MaterialTheme.typography.headlineSmall, color = Heading)
                Text(
                    "أدر ما يُنشر ومتى — من مكتبتك أو من ملفاتك المحلية.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Rose, Color(0xFFB32748))))
                    .clickable(onClick = onGoUpload)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("رفع حلقة جديدة الآن", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "اختر ملف فيديو من جهازك وسجّل بيانات الحلقة",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                Icon(Icons.Filled.Upload, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(Icons.Filled.Edit, "$drafts", "مسودة", "بانتظار النشر", Gold, Modifier.weight(1f))
                KpiCard(Icons.Filled.Refresh, "$scheduled", "مجدول", "بموعد لاحق", Violet, Modifier.weight(1f))
                KpiCard(Icons.Filled.Visibility, "$publishedCount", "منشور", "ظهر للزوار", Green, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                listOf("الكل", "منشورة", "مجدولة", "مسودات").forEach { f ->
                    Chip(f, filter == f) { filter = f }
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    Chip("كل المسلسلات", seriesFilter.isEmpty()) { seriesFilter = "" }
                }
                items(site.series) { s ->
                    Chip(s.title, seriesFilter == s.id) {
                        seriesFilter = if (seriesFilter == s.id) "" else s.id
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.Edit, null, tint = Muted, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("لا حلقات تطابق هذا الفلتر.", style = MaterialTheme.typography.bodySmall, color = Fg)
                    Text(
                        "غيّر المسلسل أو الحالة، أو ارفع حلقة جديدة.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }
        grouped.forEach { (day, list) ->
            item(key = "day-$day") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (day == "بدون جدولة") Muted else Rose))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (day == "بدون جدولة") "بدون جدولة" else "موعد النشر: $day",
                        style = MaterialTheme.typography.labelMedium,
                        color = Fg,
                    )
                    Spacer(Modifier.weight(1f))
                    Text("${list.size} حلقة", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
            }
            items(list) { (series, video) ->
                AdminEpisodeCard(
                    seriesTitle = series.title,
                    video = video,
                    onPublish = { onPublishEpisode(series.id, video.n) },
                    onDelete = { onDeleteEpisode(series.id, video.n) },
                )
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun AdminEpisodeCard(
    seriesTitle: String,
    video: EpisodeVideo,
    onPublish: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = when {
        video.draft -> "مسودة"
        !video.publishAt.isNullOrBlank() -> "مجدولة"
        else -> "منشورة"
    }
    val tint = when (status) {
        "مسودة" -> Gold
        "مجدولة" -> Violet
        else -> Green
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Surface2),
                contentAlignment = Alignment.Center,
            ) {
                Text("${video.n}", fontFamily = Cairo, fontWeight = FontWeight.Bold, color = Fg)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(seriesTitle, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    video.title ?: "الحلقة ${video.n}",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) { Text(status, fontSize = 9.sp, fontFamily = Cairo, color = tint) }
            if (video.vipAccess) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(14.dp))
            }
        }
        val facts = buildList {
            if (!video.publishAt.isNullOrBlank()) add("موعد النشر: ${video.publishAt}")
            video.duration?.let { add("المدة " + "%d:%02d".format(it / 60, it % 60)) }
            add(if (video.src.startsWith("file://")) "ملف محلي" else "رابط")
        }
        Spacer(Modifier.height(6.dp))
        Text(facts.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = Muted)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (status != "منشورة") {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Rose.copy(alpha = 0.16f))
                        .clickable(onClick = onPublish)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("نشر الآن", style = MaterialTheme.typography.labelMedium, color = RoseSoft) }
            }
            Box(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(Surface2)
                    .clickable(onClick = onDelete)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) { Text("حذف", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFF9AA8)) }
        }
    }
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (selected) Rose else Surface2)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text,
            fontSize = 11.sp,
            fontFamily = Cairo,
            color = if (selected) Color.White else Muted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun AdminNotifications(
    site: SiteData,
    onSave: (Announcement, Boolean) -> Unit,
) {
    var title by rememberSaveable(site.announcement) { mutableStateOf(site.announcement?.title.orEmpty()) }
    var body by rememberSaveable(site.announcement) { mutableStateOf(site.announcement?.body.orEmpty()) }
    var seriesId by rememberSaveable(site.announcement) { mutableStateOf(site.announcement?.seriesId.orEmpty()) }
    var episode by rememberSaveable(site.announcement) { mutableStateOf((site.announcement?.episode ?: 1).toString()) }
    var vipOnly by rememberSaveable(site.announcement) { mutableStateOf(site.announcement?.vipOnly ?: false) }
    var channel by rememberSaveable(site.announcement) { mutableStateOf(site.announcement?.channel ?: "banner") }
    var picker by remember { mutableStateOf(false) }

    val templates = site.templates
    val selectedSeries = site.series.firstOrNull { it.id == seriesId }
    val totalAudience = site.series.sumOf { it.views }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("استوديو المبدعين • الإشعارات", fontSize = 9.sp, fontFamily = Cairo, color = RoseSoft) }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.14f))
                            .border(1.dp, Gold.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("بانر داخلي", fontSize = 9.sp, fontFamily = Cairo, color = Gold) }
                }
                Spacer(Modifier.height(8.dp))
                Text("إشعار الحلقة", style = MaterialTheme.typography.headlineSmall, color = Heading)
                Text(
                    if (selectedSeries != null) {
                        "إشعار فوري للحلقة $episode — ${selectedSeries.title}"
                    } else {
                        "إشعار عام يظهر أعلى الشاشة الرئيسية للمشاهدين"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(Modifier.weight(1f), radius = 16) {
                    Text(formatViews(totalAudience), style = MaterialTheme.typography.headlineSmall, color = Fg)
                    Text("إجمالي الجمهور", style = MaterialTheme.typography.labelSmall, color = Muted)
                    Text("مشاهدات المكتبة", style = MaterialTheme.typography.labelSmall, color = Green)
                }
                GlassCard(Modifier.weight(1f), radius = 16) {
                    Text("—", style = MaterialTheme.typography.headlineSmall, color = Muted)
                    Text("مشتركو VIP", style = MaterialTheme.typography.labelSmall, color = Muted)
                    Text("غير متاح", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
            }
        }
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF1A1024), Color(0xFF0C0912))))
                    .border(1.dp, Line, RoundedCornerShape(24.dp))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.linearGradient(listOf(Rose, Violet))),
                        contentAlignment = Alignment.Center,
                    ) { Text("م", color = Color.White, fontSize = 12.sp, fontFamily = Cairo, fontWeight = FontWeight.Black) }
                    Spacer(Modifier.width(8.dp))
                    Text("مشهد · الآن", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                    Spacer(Modifier.weight(1f))
                    Text("معاينة", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) { Text("أولوية قصوى", fontSize = 8.sp, fontFamily = Cairo, color = RoseSoft) }
                    if (vipOnly) {
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Gold.copy(alpha = 0.22f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) { Text("مشتركو VIP", fontSize = 8.sp, fontFamily = Cairo, color = Gold) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    title.ifBlank { "عنوان الإشعار" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                Text(
                    body.ifBlank { "نص الإشعار يظهر هنا كما سيظهر داخل التطبيق." },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (templates.isNotEmpty()) {
            item {
                Text("اقتراحات جاهزة", style = MaterialTheme.typography.titleMedium)
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    templates.take(3).forEach { t ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Surface1)
                                .border(1.dp, Line, RoundedCornerShape(12.dp))
                                .clickable {
                                    title = t.title
                                    body = t.body
                                }
                                .padding(10.dp),
                        ) {
                            Column {
                                Text(t.title, style = MaterialTheme.typography.titleSmall)
                                Text(t.body, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                Text("محتوى الإشعار", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                AdminField("العنوان", title, { title = it }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                AdminField("النص", body, { body = it }, Modifier.fillMaxWidth(), minLines = 3)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Surface2)
                            .border(1.dp, Line, RoundedCornerShape(14.dp))
                            .clickable { picker = true }
                            .padding(12.dp),
                    ) {
                        Text("المسلسل (اختياري)", style = MaterialTheme.typography.labelSmall)
                        Text(
                            selectedSeries?.title ?: "بدون ربط",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selectedSeries == null) Muted else Fg,
                        )
                    }
                    AdminField("الحلقة", episode, { episode = it.filter(Char::isDigit) }, Modifier.weight(0.5f), numeric = true)
                }
                Spacer(Modifier.height(10.dp))
                Text("الجمهور", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Chip("كل المستخدمين", !vipOnly) { vipOnly = false }
                    Chip("مشتركو VIP", vipOnly) { vipOnly = true }
                }
                Spacer(Modifier.height(10.dp))
                Text("القناة", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Chip("شريط داخل التطبيق", channel == "banner") { channel = "banner" }
                    Chip("شريط متحرك", channel == "ticker") { channel = "ticker" }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "يظهر الإشعار داخل التطبيق فقط (شريط أعلى الرئيسية). لا توجد إشعارات نظام أو دفع خارجي في هذا الإصدار.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostButton("حفظ كمسودة", Modifier.weight(1f)) {
                    onSave(
                        Announcement(
                            title = title.trim(),
                            body = body.trim(),
                            seriesId = seriesId,
                            episode = episode.toIntOrNull() ?: 1,
                            channel = channel,
                            vipOnly = vipOnly,
                            active = false,
                        ),
                        false,
                    )
                }
                PrimaryButton(
                    "إطلاق الآن",
                    Modifier.weight(1f),
                    enabled = title.isNotBlank() && body.isNotBlank(),
                ) {
                    onSave(
                        Announcement(
                            title = title.trim(),
                            body = body.trim(),
                            seriesId = seriesId,
                            episode = episode.toIntOrNull() ?: 1,
                            channel = channel,
                            vipOnly = vipOnly,
                            active = true,
                        ),
                        true,
                    )
                }
            }
        }
        item {
            val live = site.announcement
            if (live != null && live.active) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF2A230A))
                        .padding(12.dp),
                ) {
                    Column {
                        Text("إشعار نشط الآن", color = Gold, style = MaterialTheme.typography.labelMedium)
                        Text(live.title, style = MaterialTheme.typography.titleSmall)
                        Text(live.body, style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }

    if (picker) {
        AlertDialog(
            onDismissRequest = { picker = false },
            containerColor = Surface2,
            title = { Text("اربط الإشعار بمسلسل", color = Heading) },
            text = {
                LazyColumn(Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (seriesId.isEmpty()) Rose.copy(alpha = 0.15f) else Surface1)
                                .clickable {
                                    seriesId = ""
                                    picker = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("بدون ربط", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (seriesId.isEmpty()) Icon(Icons.Filled.Check, null, tint = Rose, modifier = Modifier.size(16.dp))
                        }
                    }
                    items(site.series) { s ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (s.id == seriesId) Rose.copy(alpha = 0.15f) else Surface1)
                                .clickable {
                                    seriesId = s.id
                                    picker = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(s.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            if (s.id == seriesId) Icon(Icons.Filled.Check, null, tint = Rose, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { picker = false }) { Text("إغلاق", color = Muted) } },
        )
    }
}


/** ينسخ الفيديو المختار من منتقي النظام إلى مجلد التطبيق ويقرأ مدته. */
private suspend fun copyPickedVideo(
    context: android.content.Context,
    uri: Uri,
    onProgress: (Float) -> Unit,
): Pair<File, Int> = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    var displayName = "clip.mp4"
    var totalSize = -1L
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0) cursor.getString(nameIndex)?.let { if (it.isNotBlank()) displayName = it }
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) totalSize = cursor.getLong(sizeIndex)
        }
    }
    val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
    val safeName = displayName.replace(Regex("[^A-Za-z0-9._\\-]"), "_").takeLast(80)
    val dest = File(mediaDir, "${System.currentTimeMillis()}-$safeName")
    val input = resolver.openInputStream(uri) ?: throw java.io.IOException("تعذّر فتح الملف المختار")
    input.use { source ->
        dest.outputStream().use { target ->
            val buffer = ByteArray(256 * 1024)
            var copied = 0L
            while (true) {
                val read = source.read(buffer)
                if (read <= 0) break
                target.write(buffer, 0, read)
                copied += read
                if (totalSize > 0) onProgress((copied.toFloat() / totalSize).coerceIn(0f, 1f))
            }
        }
    }
    if (dest.length() <= 0L) {
        dest.delete()
        throw java.io.IOException("الملف المختار فارغ")
    }
    onProgress(1f)
    val seconds = runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val millis = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            (millis / 1000L).toInt()
        } finally {
            retriever.release()
        }
    }.getOrDefault(0)
    dest to seconds
}

private data class PickedVideoMeta(
    val file: File,
    val displayName: String,
    val size: Long,
    val seconds: Int,
    val height: Int,
)

private suspend fun pickVideoFile(context: android.content.Context, uri: Uri): PickedVideoMeta = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    var displayName = "clip.mp4"
    var totalSize = -1L
    resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0) cursor.getString(nameIndex)?.let { if (it.isNotBlank()) displayName = it }
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) totalSize = cursor.getLong(sizeIndex)
        }
    }
    val limit = 8L * 1024 * 1024 * 1024
    if (totalSize > limit) throw java.io.IOException("$displayName أكبر من 8 جيجابايت")
    val mediaDir = File(context.filesDir, "media").apply { mkdirs() }
    val safeName = displayName.replace(Regex("[^A-Za-z0-9._\\-]"), "_").takeLast(80)
    val dest = File(mediaDir, "${System.currentTimeMillis()}-$safeName")
    val input = resolver.openInputStream(uri) ?: throw java.io.IOException("تعذّر فتح الملف المختار")
    input.use { source ->
        dest.outputStream().use { target ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val read = source.read(buffer)
                if (read <= 0) break
                target.write(buffer, 0, read)
            }
        }
    }
    if (dest.length() <= 0L) {
        dest.delete()
        throw java.io.IOException("الملف المختار فارغ")
    }
    var seconds = 0
    var height = 0
    runCatching {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            seconds = (retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L).div(1000L).toInt()
            height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
        } finally {
            retriever.release()
        }
    }
    PickedVideoMeta(dest, displayName, dest.length(), seconds, height)
}

private val seriesGenreOptions = listOf("رومانسي", "دراما", "أكشن", "غموض", "انتقام", "كوميدي", "خيال", "تاريخي")
private val seriesStatusOptions = listOf("يُعرض", "مكتمل", "قادم")

@Composable
private fun AdminSeriesEditor(
    site: SiteData,
    seed: Series?,
    onClose: () -> Unit,
    onSaveIdentity: (Series) -> Unit,
    onSaveEpisode: (String, EpisodeVideo) -> Unit,
    onDeleteEpisode: (String, Int) -> Unit,
    onCommit: (Series, String?, Boolean, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val key = seed?.id ?: "new"
    var step by rememberSaveable(key) { mutableStateOf(0) }
    var title by rememberSaveable(key) { mutableStateOf(seed?.title.orEmpty()) }
    var tagline by rememberSaveable(key) { mutableStateOf(seed?.tagline.orEmpty()) }
    var synopsis by rememberSaveable(key) { mutableStateOf(seed?.synopsis.orEmpty()) }
    var poster by rememberSaveable(key) { mutableStateOf(seed?.poster.orEmpty()) }
    var status by rememberSaveable(key) { mutableStateOf(seed?.status?.takeIf { it.isNotBlank() } ?: "يُعرض") }
    var freeEpisodes by rememberSaveable(key) { mutableStateOf(seed?.freeEpisodes ?: site.settings.freeEpisodesDefault) }
    var unlockCost by rememberSaveable(key) { mutableStateOf(seed?.unlockCost ?: site.settings.unlockCostDefault) }
    var published by rememberSaveable(key) { mutableStateOf(seed?.published != false) }
    var genres by remember(key) { mutableStateOf(seed?.genres.orEmpty()) }
    var showPosterField by remember { mutableStateOf(poster.isNotBlank()) }
    var workingId by rememberSaveable(key) { mutableStateOf(seed?.id) }
    var subtitles by rememberSaveable(key) { mutableStateOf(seed?.aiSubtitles ?: false) }
    var normalize by rememberSaveable(key) { mutableStateOf(seed?.audioNormalize ?: false) }
    var queue by remember { mutableStateOf(listOf<QueueEntry>()) }
    var uploading by remember { mutableStateOf(false) }
    var copyProgress by remember { mutableStateOf<Float?>(null) }
    var pickError by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<Int?>(null) }
    var scheduleMode by rememberSaveable(key) { mutableStateOf(false) }
    var dayOffset by rememberSaveable(key) { mutableStateOf(0) }
    var hour by rememberSaveable(key) { mutableStateOf(20) }
    var announce by rememberSaveable(key) { mutableStateOf(true) }
    var feature by rememberSaveable(key) { mutableStateOf(site.settings.featuredId == seed?.id) }
    var commitNotice by remember { mutableStateOf<String?>(null) }

    val posterClean = poster.trim()
    val posterOk = posterClean.isEmpty() || posterClean.startsWith("https://") || posterClean.startsWith("http://")
    val canSave = title.trim().length >= 2 && posterOk
    val liveSeries = site.series.firstOrNull { it.id == workingId }
        ?: site.series.firstOrNull { title.trim().isNotBlank() && it.title.trim() == title.trim() }
    val episodes = (liveSeries?.videos ?: seed?.videos).orEmpty().sortedBy { it.n }
    var editTitles by remember(episodes) { mutableStateOf(emptyMap<Int, String>()) }
    val totalEpisodes = maxOf(seed?.episodeCount ?: 0, episodes.size, queue.maxOfOrNull { it.n } ?: 0)
    val busy = uploading || queue.any { it.status == "queued" || it.status == "uploading" }
    val canCommit = workingId != null && !busy &&
        episodes.all { it.src.startsWith("https://") && (it.duration ?: 0) > 0 } &&
        (posterClean.isEmpty() || posterClean.startsWith("https://") || posterClean.startsWith("http://")) &&
        title.trim().isNotEmpty() &&
        (episodes.isEmpty() || freeEpisodes <= maxOf(episodes.size, 1))

    fun buildSeries(idOverride: String? = workingId): Series {
        val base = seed ?: Series()
        return base.copy(
            id = idOverride ?: base.id,
            title = title.trim(),
            tagline = tagline.trim(),
            synopsis = synopsis.trim(),
            genres = genres,
            status = status,
            freeEpisodes = freeEpisodes,
            unlockCost = unlockCost,
            published = published,
            episodeCount = totalEpisodes,
            poster = posterClean.takeIf { it.isNotEmpty() },
            aiSubtitles = subtitles,
            audioNormalize = normalize,
            videos = if (episodes.isNotEmpty()) episodes else base.videos,
        )
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val picked = uris.orEmpty()
        if (picked.isEmpty()) return@rememberLauncherForActivityResult
        if (workingId == null) {
            pickError = "احفظ الهوية أولًا لبدء رفع الحلقات"
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            copyProgress = 0f
            pickError = null
            val added = mutableListOf<QueueEntry>()
            val baseN = maxOf(totalEpisodes, episodes.maxOfOrNull { it.n } ?: 0, queue.maxOfOrNull { it.n } ?: 0)
            picked.forEachIndexed { index, uri ->
                try {
                    val video = pickVideoFile(context, uri)
                    val n = baseN + index + 1
                    added += QueueEntry(
                        n = n,
                        file = video.file,
                        displayName = video.displayName,
                        size = video.size,
                        seconds = video.seconds,
                        height = video.height,
                        title = "الحلقة $n",
                    )
                } catch (e: Exception) {
                    pickError = e.message ?: "تعذّر فتح الملف المختار"
                }
                copyProgress = (index + 1).toFloat() / picked.size
            }
            queue = queue + added
            copyProgress = null
        }
    }

    suspend fun uploadOne(entry: QueueEntry) {
        val id = liveSeries?.id ?: workingId ?: return
        if (workingId != id) workingId = id
        queue = queue.map { if (it.n == entry.n) it.copy(status = "uploading", progress = 0f, error = null) else it }
        try {
            val url = R2Upload.upload(
                entry.file,
                id,
                entry.n,
                onProgress = { p -> queue = queue.map { if (it.n == entry.n) it.copy(progress = p) else it } },
                isCancelled = { queue.firstOrNull { it.n == entry.n }?.status == "cancelled" },
            )
            queue = queue.map { if (it.n == entry.n) it.copy(status = "done", progress = 1f, url = url) else it }
            onSaveEpisode(
                id,
                EpisodeVideo(
                    n = entry.n,
                    src = url,
                    title = entry.title.trim().takeIf { it.isNotEmpty() },
                    hook = entry.hook.trim().takeIf { it.isNotEmpty() },
                    duration = entry.seconds.takeIf { it > 0 },
                    height = entry.height.takeIf { it > 0 },
                    draft = true,
                ),
            )
        } catch (e: Exception) {
            queue = queue.map { if (it.n == entry.n) it.copy(status = "error", error = e.message ?: "فشل الرفع") else it }
        }
    }

    fun startUploads(targets: List<QueueEntry>) {
        if (workingId == null) {
            pickError = "احفظ الهوية أولًا لبدء رفع الحلقات"
            return
        }
        scope.launch {
            uploading = true
            targets.filter { it.status != "done" }.chunked(2).forEach { chunk ->
                chunk.map { async { uploadOne(it) } }.awaitAll()
            }
            uploading = false
        }
    }

    fun saveIdentity(goNext: Boolean) {
        val series = buildSeries()
        onSaveIdentity(series)
        workingId = workingId ?: seriesSlug(series.title)
        if (goNext) step = 1
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { if (step > 0) step -= 1 else onClose() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    if (seed == null) "إضافة مسلسل" else "تعديل المسلسل",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = Cairo,
                    color = Heading,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(if (i <= step) Rose else Surface2),
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            StudioTag("${step + 1} / 3", Rose)
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("الهوية", "الحلقات", "النشر").forEachIndexed { index, label ->
                        val stepEnabled = index == 0 || (canSave && workingId != null)
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (index == step) Rose.copy(alpha = 0.18f) else Surface1)
                                .border(
                                    1.dp,
                                    if (index == step) Rose.copy(alpha = 0.55f) else Line.copy(alpha = 0.6f),
                                    RoundedCornerShape(10.dp),
                                )
                                .clickable(enabled = stepEnabled) {
                                    if (index == 0) step = 0 else { saveIdentity(goNext = false); step = index }
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${index + 1}. $label",
                                fontSize = 9.sp,
                                fontFamily = Cairo,
                                color = if (index == step) RoseSoft else Muted,
                                fontWeight = if (index == step) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }

            if (step == 0) {

            item {
                GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(3.dp).height(16.dp).clip(CircleShape).background(Rose))
                        Spacer(Modifier.width(7.dp))
                        Text("غلاف العمل", style = MaterialTheme.typography.titleMedium, color = Heading)
                        Spacer(Modifier.weight(1f))
                        StudioTag("9:16", RoseSoft)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row {
                        Box(
                            Modifier
                                .width(104.dp)
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(Rose.copy(alpha = 0.5f), Violet.copy(alpha = 0.42f)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (posterOk && posterClean.isNotEmpty()) {
                                AsyncImage(
                                    model = posterClean,
                                    contentDescription = "غلاف المسلسل",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Star, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text("9:16", fontSize = 10.sp, fontFamily = Cairo, color = Color.White.copy(alpha = 0.85f))
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "غلاف عمودي يظهر في الصفحة الرئيسية وقوائم المشاهدة. أدخل رابط الصورة أو استبدله متى شئت.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                            Spacer(Modifier.height(8.dp))
                            StudioMiniButton(
                                if (showPosterField) "إخفاء حقل الرابط" else "تغيير البوستر",
                                Surface2,
                                Fg,
                                Modifier.fillMaxWidth(),
                            ) { showPosterField = !showPosterField }
                            if (posterClean.isNotEmpty() && posterOk) {
                                Spacer(Modifier.height(6.dp))
                                StudioMiniButton("إزالة الغلاف", Color.White.copy(alpha = 0.06f), Muted, Modifier.fillMaxWidth()) {
                                    poster = ""
                                }
                            }
                        }
                    }
                    if (showPosterField) {
                        Spacer(Modifier.height(10.dp))
                        AdminField("رابط الغلاف (https)", poster, { poster = it }, placeholder = "https://…/cover.jpg")
                    }
                    if (!posterOk) {
                        Spacer(Modifier.height(6.dp))
                        Text("الرابط يجب أن يبدأ بـ http أو https", fontSize = 9.sp, fontFamily = Cairo, color = Danger)
                    }
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(3.dp).height(16.dp).clip(CircleShape).background(Gold))
                        Spacer(Modifier.width(7.dp))
                        Text("الهوية والنص", style = MaterialTheme.typography.titleMedium, color = Heading)
                    }
                    Spacer(Modifier.height(10.dp))
                    AdminField("اسم المسلسل", title, { title = it }, placeholder = "مثال: عقد آخر الليل")
                    Spacer(Modifier.height(8.dp))
                    AdminField("السطر الترويجي", tagline, { tagline = it }, placeholder = "سطر قصير يظهر أسفل العنوان")
                    Spacer(Modifier.height(8.dp))
                    AdminField("الملخص", synopsis, { synopsis = it }, minLines = 4, placeholder = "ملخص القصة…")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "المعرّف يُشتق تلقائيًا من العنوان عند أول حفظ، ولا يتغيّر بعدها.",
                        fontSize = 9.sp,
                        fontFamily = Cairo,
                        color = Muted,
                    )
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                    Text("التصنيفات", style = MaterialTheme.typography.titleMedium, color = Heading)
                    Spacer(Modifier.height(8.dp))
                    seriesGenreOptions.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                            row.forEach { genre ->
                                Chip(genre, genre in genres) {
                                    genres = if (genre in genres) genres - genre else genres + genre
                                }
                            }
                        }
                    }
                    if (genres.isEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("اختر تصنيفًا واحدًا على الأقل ليظهر العمل في التصفح.", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                    }
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                    Text("حالة العمل", style = MaterialTheme.typography.titleMedium, color = Heading)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        seriesStatusOptions.forEach { option ->
                            Chip(option, status == option) { status = option }
                        }
                    }
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                    Text("قواعد الفتح", style = MaterialTheme.typography.titleMedium, color = Heading)
                    Spacer(Modifier.height(10.dp))
                    EditorCounter("حلقات مجانية", freeEpisodes, 0, { freeEpisodes = it })
                    Spacer(Modifier.height(8.dp))
                    EditorCounter("سعر فتح الحلقة (عملات)", unlockCost, 0, { unlockCost = it })
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "الحلقات: ${episodes.size} مرفوعة من $totalEpisodes مخططة — تُدار في خطوة الحلقات.",
                        fontSize = 9.sp,
                        fontFamily = Cairo,
                        color = Muted,
                    )
                }
            }

            item {
                GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("جاهز للعرض", style = MaterialTheme.typography.titleMedium, color = Heading)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                if (published) "سيظهر المسلسل بعد ضغط «نشر» في المرحلة الثالثة." else "يُحفظ كمسودة مخفية عن الجمهور.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Switch(
                            checked = published,
                            onCheckedChange = { published = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Rose, uncheckedTrackColor = Surface2),
                        )
                    }
                }
            }

                item {
                    PrimaryButton(
                        text = if (seed == null) "حفظ الهوية والمتابعة" else "حفظ الهوية",
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canSave,
                        onClick = { saveIdentity(goNext = true) },
                    )
                    if (!canSave) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (title.trim().length < 2) "اكتب اسم المسلسل أولًا (حرفان على الأقل)." else "صحّح رابط الغلاف للمتابعة.",
                            fontSize = 9.sp,
                            fontFamily = Cairo,
                            color = Danger,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            if (step == 1) {
                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .width(54.dp)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Surface2),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (posterOk && posterClean.isNotEmpty()) {
                                    AsyncImage(model = posterClean, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Text("9:16", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title.ifBlank { "بلا عنوان" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo, color = Heading)
                                Spacer(Modifier.height(3.dp))
                                Text(genres.joinToString(" · ").ifBlank { "بلا تصنيف" }, fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                                Spacer(Modifier.height(3.dp))
                                Text("${episodes.size} حلقة مرفوعة · ${status}", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                            }
                            StudioMiniButton("تعديل", Surface2, Fg, Modifier) { step = 0 }
                        }
                    }
                }

                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(3.dp).height(16.dp).clip(CircleShape).background(Rose))
                            Spacer(Modifier.width(7.dp))
                            Text("رفع الحلقات", style = MaterialTheme.typography.titleMedium, color = Heading)
                            Spacer(Modifier.weight(1f))
                            StudioTag("${queue.count { it.status == "done" }} / ${queue.size}", Rose)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "اختر ملفات الحلقات دفعة واحدة (MP4/MKV/WEBM/MOV، حتى 8 جيجابايت للملف). ترقيم الحلقات تلقائي.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(10.dp))
                        if (copyProgress != null) {
                            Text(
                                "جارٍ تجهيز الملفات… ${((copyProgress ?: 0f) * 100).toInt()}%",
                                fontSize = 10.sp,
                                fontFamily = Cairo,
                                color = RoseSoft,
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Surface2)) {
                                Box(Modifier.fillMaxWidth(copyProgress ?: 0f).height(4.dp).clip(CircleShape).background(Rose))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GhostButton("اختيار ملفات الحلقات", Modifier.weight(1f)) { picker.launch(arrayOf("video/*")) }
                            if (queue.any { it.status != "done" }) {
                                PrimaryButton(
                                    "رفع الكل",
                                    Modifier.weight(1f),
                                    enabled = !busy && workingId != null,
                                    onClick = { startUploads(queue) },
                                )
                            }
                        }
                        pickError?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, fontSize = 9.sp, fontFamily = Cairo, color = Danger)
                        }
                    }
                }

                if (queue.isNotEmpty()) {
                    item {
                        GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                            Text("طابور الرفع", style = MaterialTheme.typography.titleMedium, color = Heading)
                            Spacer(Modifier.height(8.dp))
                            queue.forEach { entry ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(26.dp).clip(CircleShape).background(Surface2),
                                        contentAlignment = Alignment.Center,
                                    ) { Text("${entry.n}", fontSize = 10.sp, fontFamily = Cairo, color = Fg) }
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "${entry.displayName} · ${formatFileSize(entry.size)} · ${formatClock(entry.seconds)}",
                                            fontSize = 9.sp,
                                            fontFamily = Cairo,
                                            color = Muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        when (entry.status) {
                                            "uploading" -> {
                                                Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(Surface2)) {
                                                    Box(Modifier.fillMaxWidth(entry.progress).height(3.dp).clip(CircleShape).background(Rose))
                                                }
                                                Spacer(Modifier.height(2.dp))
                                                Text("جارٍ الرفع ${(entry.progress * 100).toInt()}%", fontSize = 8.sp, fontFamily = Cairo, color = RoseSoft)
                                            }
                                            "done" -> Text("تم الرفع ونُشر كمسودة", fontSize = 8.sp, fontFamily = Cairo, color = Green)
                                            "error" -> Text(entry.error ?: "فشل الرفع", fontSize = 8.sp, fontFamily = Cairo, color = Danger)
                                            "cancelled" -> Text("أُلغي", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                                            else -> Text("بانتظار الرفع", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    if (entry.status == "error" || entry.status == "cancelled" || entry.status == "queued") {
                                        StudioMiniButton("↑", Surface2, Fg, Modifier) {
                                            uploadOneRetry(scope, entry, ::uploadOne)
                                        }
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    StudioMiniButton("×", Color.White.copy(alpha = 0.06f), Muted, Modifier) {
                                        if (entry.status == "done") {
                                            (liveSeries?.id ?: workingId)?.let { onDeleteEpisode(it, entry.n) }
                                        }
                                        queue = queue.filterNot { it.n == entry.n }
                                        entry.file.delete()
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }

                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Text("إعدادات الصوت والترجمة", style = MaterialTheme.typography.titleMedium, color = Heading)
                        Spacer(Modifier.height(3.dp))
                        Text("تُحفظ كإعداد على المسلسل، وتُطبَّق عند تجهيز الحلقات لاحقًا.", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ترجمة AI للحلقات", fontSize = 11.sp, fontFamily = Cairo, color = Fg, modifier = Modifier.weight(1f))
                            Switch(checked = subtitles, onCheckedChange = { subtitles = it }, colors = SwitchDefaults.colors(checkedTrackColor = Rose, uncheckedTrackColor = Surface2))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("موازنة الصوت -14 LUFS", fontSize = 11.sp, fontFamily = Cairo, color = Fg, modifier = Modifier.weight(1f))
                            Switch(checked = normalize, onCheckedChange = { normalize = it }, colors = SwitchDefaults.colors(checkedTrackColor = Rose, uncheckedTrackColor = Surface2))
                        }
                    }
                }

                if (episodes.isNotEmpty()) {
                    item {
                        GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                            Text("الحلقات المرفوعة", style = MaterialTheme.typography.titleMedium, color = Heading)
                            Spacer(Modifier.height(8.dp))
                            episodes.forEach { episode ->
                                val local = editTitles[episode.n] ?: episode.title ?: "الحلقة ${episode.n}"
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(26.dp).clip(CircleShape).background(Surface2),
                                        contentAlignment = Alignment.Center,
                                    ) { Text("${episode.n}", fontSize = 10.sp, fontFamily = Cairo, color = Fg) }
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        OutlinedTextField(
                                            value = local,
                                            onValueChange = { editTitles = editTitles + (episode.n to it) },
                                            singleLine = true,
                                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, fontFamily = Cairo, color = Fg),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            buildString {
                                                append(formatClock(episode.duration ?: 0))
                                                if (episode.n <= freeEpisodes) append(" · مجانية")
                                                if (episode.vipAccess) append(" · VIP")
                                                if ((episode.height ?: 0) >= 2160) append(" · 4K")
                                                if (episode.draft) append(" · مسودة")
                                            },
                                            fontSize = 8.sp,
                                            fontFamily = Cairo,
                                            color = Muted,
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    if (local != (episode.title ?: "الحلقة ${episode.n}")) {
                                        StudioMiniButton("حفظ", Surface2, Fg, Modifier) {
                                            (liveSeries?.id ?: workingId)?.let { id ->
                                                onSaveEpisode(id, episode.copy(title = local.trim().takeIf { it.isNotEmpty() }))
                                            }
                                        }
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    StudioMiniButton("حذف", Color.White.copy(alpha = 0.06f), Muted, Modifier) { deleteTarget = episode.n }
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GhostButton("السابق", Modifier.weight(1f)) { step = 0 }
                        PrimaryButton(
                            "التالي: النشر",
                            Modifier.weight(1f),
                            enabled = !busy,
                            onClick = { saveIdentity(goNext = false); step = 2 },
                        )
                    }
                }
            }

            if (step == 2) {
                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .width(48.dp)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Surface2),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (posterOk && posterClean.isNotEmpty()) {
                                    AsyncImage(model = posterClean, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Text("9:16", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(title.ifBlank { "بلا عنوان" }, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo, color = Heading)
                                Spacer(Modifier.height(3.dp))
                                Text("${episodes.size} حلقة · ${freeEpisodes} مجانية · ${unlockCost} عملة لفتح الحلقة", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                                Spacer(Modifier.height(3.dp))
                                Text("المعرّف: ${workingId ?: "—"}", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            }
                        }
                    }
                }

                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Text("فحص الجاهزية", style = MaterialTheme.typography.titleMedium, color = Heading)
                        Spacer(Modifier.height(8.dp))
                        AuditRow("الغلاف مضبوط", posterClean.startsWith("https://") || posterClean.startsWith("http://"))
                        AuditRow("العنوان والسطر الترويجي موجودان", title.trim().isNotEmpty() && tagline.trim().isNotEmpty())
                        AuditRow("كل الحلقات مرفوعة مع مدة", episodes.isNotEmpty() && episodes.all { it.src.startsWith("https://") && (it.duration ?: 0) > 0 })
                        AuditRow("قواعد الفتح محددة", freeEpisodes <= maxOf(episodes.size, 1))
                        AuditRow("لا يوجد رفع جارٍ", !busy)
                    }
                }

                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Text("موعد النشر", style = MaterialTheme.typography.titleMedium, color = Heading)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Chip("نشر فوري الآن", !scheduleMode) { scheduleMode = false }
                            Chip("جدولة النشر", scheduleMode) { scheduleMode = true }
                        }
                        if (scheduleMode) {
                            Spacer(Modifier.height(10.dp))
                            Text("اليوم (بتوقيت مكة)", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("اليوم", "غدًا", "بعد يومين", "بعد 3 أيام", "بعد 4 أيام").forEachIndexed { offset, label ->
                                    Chip(label, dayOffset == offset) { dayOffset = offset }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("الساعة", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (18..23).forEach { h ->
                                    Chip(if (h == 23) "23:00" else "$h:00", hour == h) { hour = h }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("الموعد: ${seriesScheduleIso(dayOffset, hour)}", fontSize = 9.sp, fontFamily = Cairo, color = RoseSoft)
                        }
                    }
                }

                item {
                    GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                        Text("الترويج", style = MaterialTheme.typography.titleMedium, color = Heading)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("إشعار ترويجي للمشتركين", fontSize = 11.sp, fontFamily = Cairo, color = Fg)
                                Text("يُنشئ إعلانًا بعنوان المسلسل وينشره فورًا.", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            }
                            Switch(checked = announce, onCheckedChange = { announce = it }, colors = SwitchDefaults.colors(checkedTrackColor = Rose, uncheckedTrackColor = Surface2))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("تثبيت في البانر الرئيسي", fontSize = 11.sp, fontFamily = Cairo, color = Fg)
                                Text("يبقى مثبتًا حتى تغيّره.", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            }
                            Switch(checked = feature, onCheckedChange = { feature = it }, colors = SwitchDefaults.colors(checkedTrackColor = Rose, uncheckedTrackColor = Surface2))
                        }
                    }
                }

                item {
                    PrimaryButton(
                        text = if (scheduleMode) "اعتماد وجدولة النشر" else "اعتماد ونشر الآن",
                        modifier = Modifier.fillMaxWidth(),
                        enabled = canCommit,
                        onClick = {
                            onCommit(
                                buildSeries(workingId).copy(published = true),
                                if (scheduleMode) seriesScheduleIso(dayOffset, hour) else null,
                                announce,
                                feature,
                            )
                            commitNotice = "تم الاعتماد"
                            onClose()
                        },
                    )
                    if (!canCommit) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            when {
                                workingId == null -> "احفظ الهوية أولًا."
                                busy -> "انتظر انتهاء الرفع الجاري."
                                episodes.isEmpty() -> "أضف حلقة واحدة على الأقل."
                                else -> "أكمل الفحص أعلاه قبل الاعتماد."
                            },
                            fontSize = 9.sp,
                            fontFamily = Cairo,
                            color = Danger,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    GhostButton("رجوع للحلقات", Modifier.fillMaxWidth()) { step = 1 }
                }
            }
        }
    }

    deleteTarget?.let { n ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف الحلقة $n؟", color = Heading) },
            text = { Text("سيُحذف رابط الحلقة من المسلسل نهائيًا.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    (liveSeries?.id ?: workingId)?.let { onDeleteEpisode(it, n) }
                    queue = queue.filterNot { it.n == n }
                    deleteTarget = null
                }) { Text("حذف", color = Danger) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("إلغاء", color = Muted) }
            },
        )
    }
}

@Composable
private fun AdminSeriesManage(
    series: Series,
    featuredId: String?,
    onClose: () -> Unit,
    onSave: (Series, Boolean) -> Unit,
    onPin: (String?) -> Unit,
    onSaveEpisode: (String, EpisodeVideo) -> Unit,
    onDeleteEpisode: (String, Int) -> Unit,
    onPublishEpisode: (String, Int) -> Unit,
    onReplaceVideo: (Int) -> Unit,
    onEditEpisode: (Int) -> Unit,
    onGoUpload: () -> Unit,
) {
    val videos = remember(series.videos) { series.videos.sortedBy { it.n } }
    val poster = series.poster?.takeIf { it.startsWith("http") }
    var tab by rememberSaveable(series.id) { mutableStateOf(0) }
    var title by rememberSaveable(series.id) { mutableStateOf(series.title) }
    var tagline by rememberSaveable(series.id) { mutableStateOf(series.tagline) }
    var synopsis by rememberSaveable(series.id) { mutableStateOf(series.synopsis) }
    var castText by rememberSaveable(series.id) { mutableStateOf(series.cast.joinToString("، ")) }
    var genres by remember(series.id) { mutableStateOf(series.genres) }
    var newGenre by remember { mutableStateOf("") }
    var freeEpisodes by rememberSaveable(series.id) { mutableStateOf(series.freeEpisodes) }
    var unlockCost by rememberSaveable(series.id) { mutableStateOf(series.unlockCost) }
    var subtitles by rememberSaveable(series.id) { mutableStateOf(series.aiSubtitles) }
    var normalize by rememberSaveable(series.id) { mutableStateOf(series.audioNormalize) }
    var visibility by rememberSaveable(series.id) {
        mutableStateOf(
            when {
                series.status.contains("VIP") -> "vip"
                series.published == false -> if (series.status.contains("أرشيف")) "archived" else "paused"
                else -> "active"
            },
        )
    }
    var deleteTarget by remember { mutableStateOf<EpisodeVideo?>(null) }

    val shown = visibility == "active" || visibility == "vip"
    val liveCount = videos.count { !it.draft && it.publishAt == null }
    val draftCount = videos.count { it.draft }

    fun buildSeries(): Series {
        val statusText = when (visibility) {
            "active" -> "يُعرض"
            "vip" -> "حصري VIP"
            "archived" -> "مؤرشف"
            else -> "موقوف"
        }
        return series.copy(
            title = title.trim().ifBlank { series.title },
            tagline = tagline.trim(),
            synopsis = synopsis.trim(),
            genres = genres,
            cast = castText.split("،", ",").map { it.trim() }.filter { it.isNotBlank() },
            freeEpisodes = freeEpisodes.coerceIn(0, videos.size),
            unlockCost = unlockCost.coerceAtLeast(1),
            aiSubtitles = subtitles,
            audioNormalize = normalize,
            status = statusText,
            published = shown,
            episodeCount = maxOf(series.episodeCount, videos.size),
        )
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 8.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "إدارة المسلسل",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = Cairo,
                    color = Heading,
                )
                Text("عمليات الاستوديو · تعديل ونشر", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
            }
            Box(
                Modifier.size(30.dp).clip(CircleShape).background(Rose.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    title.trim().take(1).ifBlank { "م" },
                    fontSize = 12.sp,
                    fontFamily = Cairo,
                    color = Rose,
                    fontWeight = FontWeight.Black,
                )
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, null, tint = Muted, modifier = Modifier.size(16.dp))
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background((if (shown) Green else Rose).copy(alpha = 0.10f))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Warning,
                null,
                tint = if (shown) Green else Rose,
                modifier = Modifier.size(13.dp),
            )
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (shown) "المسلسل منشور الآن" else "المسلسل غير منشور",
                    fontSize = 10.sp,
                    fontFamily = Cairo,
                    fontWeight = FontWeight.Bold,
                    color = if (shown) Green else Rose,
                )
                Text(
                    if (shown) "التعديلات تُحفظ كمسودة حتى تنشرها" else "يظهر لك فقط حتى تنشره",
                    fontSize = 8.sp,
                    fontFamily = Cairo,
                    color = Muted,
                )
            }
        }

        Box(Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 158.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        Row {
                            Box(
                                Modifier
                                    .width(88.dp)
                                    .aspectRatio(9f / 14f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Surface2),
                            ) {
                                if (poster != null) {
                                    AsyncImage(
                                        model = poster,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        Icons.Filled.Star,
                                        null,
                                        tint = Muted.copy(alpha = 0.5f),
                                        modifier = Modifier.size(20.dp).align(Alignment.Center),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StudioTag(
                                        if (shown) "● معروض" else "● مسودة",
                                        if (shown) Green else Gold,
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        series.id.take(12).uppercase(),
                                        fontSize = 8.sp,
                                        fontFamily = Cairo,
                                        color = Muted,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    title.ifBlank { series.title },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = Cairo,
                                    color = Heading,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "الموسم الأول" + if (genres.isNotEmpty()) " • " + genres.take(2).joinToString(" • ") else "",
                                    fontSize = 9.sp,
                                    fontFamily = Cairo,
                                    color = Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StudioTag("الغلاف العمودي 9:16", Violet)
                                    if (visibility == "vip") StudioTag("حصري VIP", Gold)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioStatBox(videos.size.toString(), "الحلقة", Modifier.weight(1f))
                            StudioStatBox(formatViews(series.views), "المشاهدات", Modifier.weight(1f))
                            StudioStatBox(liveCount.toString(), "مباشرة", Modifier.weight(1f))
                            StudioStatBox(draftCount.toString(), "مسودات", Modifier.weight(1f))
                        }
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Visibility, null, tint = Rose, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "حالة العرض والظهور",
                                fontSize = 11.sp,
                                fontFamily = Cairo,
                                color = Heading,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("خيار واحد نشط في كل وقت", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ManageVisibilityPill(
                                "نشط ومعروض",
                                "متاح في التطبيق",
                                visibility == "active",
                                Green,
                                Modifier.weight(1f),
                            ) { visibility = "active" }
                            ManageVisibilityPill(
                                "موقوف مؤقتًا",
                                "مخفي عن الجمهور",
                                visibility == "paused",
                                Rose,
                                Modifier.weight(1f),
                            ) { visibility = "paused" }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ManageVisibilityPill(
                                "حصري VIP",
                                "لمشتركي VIP فقط",
                                visibility == "vip",
                                Gold,
                                Modifier.weight(1f),
                            ) { visibility = "vip" }
                            ManageVisibilityPill(
                                "مؤرشف بالأرشيف",
                                "محفوظ بلا عرض",
                                visibility == "archived",
                                Muted,
                                Modifier.weight(1f),
                            ) { visibility = "archived" }
                        }
                    }
                }

                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf("البيانات الأساسية", "الحلقات (${videos.size})", "التسعير والقفل").forEachIndexed { i, label ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (tab == i) Rose.copy(alpha = 0.18f) else Color.Transparent)
                                    .clickable { tab = i }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    label,
                                    fontSize = 9.sp,
                                    fontFamily = Cairo,
                                    color = if (tab == i) Rose else Muted,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                if (tab == 0) {
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Surface1)
                                .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                        ) {
                            SectionHeading(Icons.Filled.Edit, "بيانات وهوية العمل", Rose)
                            Spacer(Modifier.height(10.dp))
                            AdminField("اسم المسلسل", title, { title = it }, Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AdminField(
                                    "سطر الوصف التسويقي",
                                    tagline,
                                    { tagline = it.take(140) },
                                    Modifier.weight(1f),
                                    placeholder = "سطر قصير يظهر تحت الغلاف",
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("${tagline.length} / 140", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            }
                            Spacer(Modifier.height(8.dp))
                            AdminField(
                                "الملخص",
                                synopsis,
                                { synopsis = it.take(320) },
                                Modifier.fillMaxWidth(),
                                minLines = 4,
                                placeholder = "ملخص يجذب المشاهد في 3 أسطر",
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("التصنيفات", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                genres.chunked(3).forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        row.forEach { g ->
                                            Box(
                                                Modifier
                                                    .clip(CircleShape)
                                                    .background(Rose.copy(alpha = 0.16f))
                                                    .border(1.dp, Rose.copy(alpha = 0.4f), CircleShape)
                                                    .clickable { genres = genres - g }
                                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                            ) {
                                                Text("$g  ×", fontSize = 9.sp, fontFamily = Cairo, color = RoseSoft)
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AdminField(
                                    "إضافة تصنيف",
                                    newGenre,
                                    { newGenre = it },
                                    Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(6.dp))
                                StudioMiniButton(
                                    "إضافة",
                                    Rose,
                                    Color.White,
                                    Modifier,
                                ) {
                                    val g = newGenre.trim()
                                    if (g.isNotBlank() && !genres.contains(g)) genres = genres + g
                                    newGenre = ""
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            AdminField(
                                "الأبطال الرئيسيون (افصل بفاصلة)",
                                castText,
                                { castText = it },
                                Modifier.fillMaxWidth(),
                                placeholder = "مثال: أحمد، سارة",
                            )
                        }
                    }
                }

                if (tab == 1) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "إدارة حلقات المسلسل",
                                    fontSize = 11.sp,
                                    fontFamily = Cairo,
                                    color = Heading,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "${videos.size} حلقة · $draftCount مسودة · $liveCount مباشرة",
                                    fontSize = 8.sp,
                                    fontFamily = Cairo,
                                    color = Muted,
                                )
                            }
                            StudioMiniButton("+ إضافة حلقة", Rose, Color.White, Modifier, onGoUpload)
                        }
                    }
                    items(videos, key = { it.n }) { v ->
                        val locked = v.n > freeEpisodes
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Surface1)
                                .border(1.dp, Line.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .width(46.dp)
                                    .aspectRatio(9f / 14f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Surface2),
                            ) {
                                val epPoster = (v.poster ?: poster)?.takeIf { it.startsWith("http") }
                                if (epPoster != null) {
                                    AsyncImage(
                                        model = epPoster,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Text(
                                        v.n.toString(),
                                        fontSize = 13.sp,
                                        fontFamily = Cairo,
                                        fontWeight = FontWeight.Black,
                                        color = Muted,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "الحلقة ${v.n}" + (v.title?.let { " · $it" } ?: ""),
                                    fontSize = 10.sp,
                                    fontFamily = Cairo,
                                    color = Fg,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    formatClock(v.duration ?: 0) + " · " + if (locked) "مقفلة · $unlockCost عملة" else "مجانية",
                                    fontSize = 8.sp,
                                    fontFamily = Cairo,
                                    color = Muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(5.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (locked) StudioTag("مقفلة", Gold)
                                    if (v.vipAccess) StudioTag("VIP", Violet)
                                    if ((v.height ?: 0) >= 2160) StudioTag("4K", Green)
                                    if (v.draft) StudioTag("مسودة", Gold)
                                    if (v.publishAt != null) StudioTag("مجدول", Violet)
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row {
                                    StudioMiniButton("تعديل", Surface2, Fg, Modifier) {
                                        onEditEpisode(v.n)
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    StudioMiniButton("استبدال", Violet.copy(alpha = 0.2f), Violet, Modifier) {
                                        onReplaceVideo(v.n)
                                    }
                                }
                                if (v.draft) {
                                    Spacer(Modifier.height(4.dp))
                                    StudioMiniButton("نشر", Green.copy(alpha = 0.2f), Green, Modifier) {
                                        onPublishEpisode(series.id, v.n)
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                StudioMiniButton("حذف", Danger.copy(alpha = 0.14f), Danger, Modifier) {
                                    deleteTarget = v
                                }
                            }
                        }
                    }
                    if (videos.isEmpty()) {
                        item {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Surface1)
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("لا حلقات مرفوعة بعد", fontSize = 10.sp, fontFamily = Cairo, color = Muted)
                            }
                        }
                    }
                }

                if (tab == 2) {
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Surface1)
                                .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                        ) {
                            SectionHeading(Icons.Filled.AttachMoney, "التسعير والقفل", Gold)
                            Spacer(Modifier.height(10.dp))
                            EditorCounter(
                                "الحلقات المجانية",
                                value = freeEpisodes,
                                min = 0,
                                onChange = { freeEpisodes = it.coerceIn(0, videos.size) },
                            )
                            Spacer(Modifier.height(10.dp))
                            EditorCounter(
                                "سعر فتح الحلقة (عملة)",
                                value = unlockCost,
                                min = 1,
                                onChange = { unlockCost = it },
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "السعر يطبّق على كل حلقة بعد الحلقات المجانية.",
                                fontSize = 8.sp,
                                fontFamily = Cairo,
                                color = Muted,
                            )
                        }
                    }
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Surface1)
                                .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                        ) {
                            SectionHeading(Icons.Filled.Settings, "خيارات العرض", Violet)
                            Spacer(Modifier.height(10.dp))
                            ManageToggleRow("ترجمة AI تلقائية", "تُضاف عند توفرها للحلقة", subtitles) { subtitles = it }
                            Spacer(Modifier.height(8.dp))
                            ManageToggleRow("موازنة الصوت", "تطبيع مستوى الصوت بين الحلقات", normalize) { normalize = it }
                        }
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        SectionHeading(Icons.Filled.Check, "الحماية والحقوق الرقمية", Green)
                        Spacer(Modifier.height(8.dp))
                        val httpsOk = videos.isNotEmpty() && videos.all { it.src.startsWith("https") }
                        val hd4k = videos.count { (it.height ?: 0) >= 2160 }
                        AuditRow("كل روابط الفيديو عبر HTTPS", httpsOk)
                        AuditRow("حلقات 4K ($hd4k)", hd4k > 0)
                        AuditRow("حلقات مقفلة (${videos.count { it.n > freeEpisodes }})", true)
                        AuditRow("حلقات بدون اسم (${
                            videos.count { it.title.isNullOrBlank() }
                        })", videos.none { it.title.isNullOrBlank() })
                    }
                }
            }

            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Ink.copy(alpha = 0.97f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "تثبيت في البانر الرئيسي",
                        Modifier.weight(1f),
                        fontSize = 12.sp,
                        fontFamily = Cairo,
                        color = Fg,
                    )
                    Switch(
                        checked = featuredId == series.id,
                        onCheckedChange = { on -> onPin(if (on) series.id else null) },
                        colors = SwitchDefaults.colors(checkedTrackColor = Rose, uncheckedTrackColor = Surface2),
                    )
                }
                Spacer(Modifier.height(8.dp))
                PrimaryButton("حفظ وتحديث التغييرات فورًا", Modifier.fillMaxWidth()) {
                    onSave(buildSeries(), true)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GhostButton("حفظ كمسودة", Modifier.weight(1f)) {
                        onSave(buildSeries(), false)
                    }
                    GhostButton(if (shown) "إيقاف العرض" else "إظهار العرض", Modifier.weight(1f)) {
                        if (shown) {
                            visibility = "paused"
                            onSave(buildSeries().copy(published = false, status = "موقوف"), false)
                        } else {
                            visibility = "active"
                            onSave(buildSeries().copy(published = true, status = "يُعرض"), false)
                        }
                    }
                }
            }
        }
    }

    val removing = deleteTarget
    if (removing != null) {
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف الحلقة ${removing.n}؟", style = MaterialTheme.typography.titleMedium) },
            text = { Text("سيُحذف سجل الحلقة من المسلسل. لا يمكن التراجع.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteEpisode(series.id, removing.n)
                    deleteTarget = null
                }) { Text("حذف", color = Danger) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("إلغاء", color = Muted) }
            },
        )
    }
}

@Composable
private fun SectionHeading(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(22.dp).clip(RoundedCornerShape(7.dp)).background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(13.dp))
        }
        Spacer(Modifier.width(7.dp))
        Text(text, fontSize = 11.sp, fontFamily = Cairo, color = Heading, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ManageVisibilityPill(
    label: String,
    hint: String,
    active: Boolean,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) color.copy(alpha = 0.18f) else Surface2)
            .border(1.dp, if (active) color.copy(alpha = 0.6f) else Line, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(14.dp).clip(CircleShape).background(if (active) color else Surface1),
            contentAlignment = Alignment.Center,
        ) {
            if (active) Icon(Icons.Filled.Check, null, tint = Ink, modifier = Modifier.size(9.dp))
        }
        Spacer(Modifier.width(6.dp))
        Column {
            Text(
                label,
                fontSize = 9.sp,
                fontFamily = Cairo,
                color = if (active) color else Fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                hint,
                fontSize = 7.sp,
                fontFamily = Cairo,
                color = Muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ManageToggleRow(
    label: String,
    hint: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 10.sp, fontFamily = Cairo, color = Fg, fontWeight = FontWeight.Bold)
            Text(hint, fontSize = 8.sp, fontFamily = Cairo, color = Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Rose,
                uncheckedThumbColor = Muted,
                uncheckedTrackColor = Surface2,
            ),
        )
    }
}

@Composable
private fun AdminEpisodeReplace(
    series: Series,
    episode: EpisodeVideo,
    onClose: () -> Unit,
    onSubmit: (EpisodeVideo, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentName = remember(episode.src) { fileNameOf(episode.src) }

    var localFile by remember { mutableStateOf<File?>(null) }
    var localName by remember { mutableStateOf("") }
    var localSize by remember { mutableStateOf(0L) }
    var localSeconds by remember { mutableStateOf(episode.duration ?: 0) }
    var localHeight by remember { mutableStateOf<Int?>(null) }
    var copying by remember { mutableStateOf<Float?>(null) }
    var uploading by remember { mutableStateOf<Float?>(null) }
    var cancelUpload by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    var keepHook by rememberSaveable(episode.n) { mutableStateOf(true) }
    var keepTitle by rememberSaveable(episode.n) { mutableStateOf(true) }
    var updateQuality by rememberSaveable(episode.n) { mutableStateOf(true) }
    var publishNow by rememberSaveable(episode.n) { mutableStateOf(episode.draft) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                uploadError = null
                copying = 0f
                try {
                    val (file, seconds) = copyPickedVideo(context, uri) { p -> copying = p }
                    localFile = file
                    localName = file.name
                    localSize = file.length()
                    localSeconds = seconds
                    localHeight = readVideoHeight(file)
                } catch (e: Exception) {
                    uploadError = e.message ?: "تعذّر نسخ الملف المختار"
                }
                copying = null
            }
        }
    }

    val checks = listOf(
        "امتداد فيديو مدعوم" to listOf("mp4", "mov", "mkv", "webm")
            .any { localName.lowercase().endsWith(".$it") },
        "أبعاد عمودية مناسبة (9:16)" to ((localHeight ?: 0) >= 1000),
        "المدة مطابقة تقريبًا للأصل" to (
            episode.duration == null || localSeconds == 0 ||
                kotlin.math.abs(localSeconds - (episode.duration ?: 0)) <= 10
            ),
    )
    val match = if (localFile == null) 0 else checks.count { it.second } * 100 / checks.size
    val busy = copying != null || uploading != null

    fun submit() {
        val file = localFile ?: return
        uploadError = null
        cancelUpload = false
        scope.launch {
            var finalSrc = "file://${file.absolutePath}"
            if (R2Upload.configured) {
                uploading = 0f
                try {
                    finalSrc = R2Upload.upload(
                        file = file,
                        seriesId = series.id,
                        episodeNumber = episode.n,
                        onProgress = { p -> uploading = p },
                        isCancelled = { cancelUpload },
                    )
                } catch (e: Exception) {
                    uploadError = if (cancelUpload) "أُلغي الرفع" else (e.message ?: "تعذّر رفع الفيديو")
                    uploading = null
                    return@launch
                }
                uploading = null
                if (file.absolutePath.startsWith(context.filesDir.absolutePath)) file.delete()
            }
            val updated = episode.copy(
                src = finalSrc,
                duration = if (localSeconds > 0) localSeconds else episode.duration,
                height = if (updateQuality) localHeight ?: episode.height else episode.height,
                hook = if (keepHook) episode.hook else null,
                title = if (keepTitle) episode.title else null,
            )
            onSubmit(updated, publishNow && episode.draft)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("عمليات الاستوديو", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                Text(
                    "Upload Episode Modal",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = Cairo,
                    color = Heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(Rose.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    series.title.take(1).ifBlank { "م" },
                    fontSize = 11.sp,
                    fontFamily = Cairo,
                    color = Rose,
                    fontWeight = FontWeight.Black,
                )
            }
            Spacer(Modifier.width(2.dp))
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, null, tint = Muted, modifier = Modifier.size(16.dp))
            }
        }

        Box(Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 150.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StudioTag("● البيانات محفوظة ولن تُفقد", Green)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    episode.title?.let { "الحلقة ${episode.n} — $it" } ?: "الحلقة ${episode.n}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = Cairo,
                                    color = Heading,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    series.title + if (series.genres.isNotEmpty()) " · " + series.genres.take(2).joinToString(" · ") else "",
                                    fontSize = 9.sp,
                                    fontFamily = Cairo,
                                    color = Muted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier
                                    .width(64.dp)
                                    .aspectRatio(9f / 13f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Surface2),
                            ) {
                                val art = (episode.poster ?: series.poster)?.takeIf { it.startsWith("http") }
                                if (art != null) {
                                    AsyncImage(
                                        model = art,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Box(
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Ink.copy(alpha = 0.75f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        formatClock(episode.duration ?: 0),
                                        fontSize = 7.sp,
                                        fontFamily = Cairo,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StudioStatBox(formatClock(episode.duration ?: 0), "المدة", Modifier.weight(1f))
                            StudioStatBox(
                                episode.height?.let { "${it}p" } ?: "—",
                                "الجودة",
                                Modifier.weight(1f),
                            )
                            StudioStatBox(if (episode.draft) "مسودة" else "منشورة", "الحالة", Modifier.weight(1f))
                            StudioStatBox(
                                if (episode.n > series.freeEpisodes) "مقفلة" else "مجانية",
                                "القفل",
                                Modifier.weight(1f),
                            )
                        }
                    }
                }

                item {
                    Text(
                        "مقارنة ملف الفيديو",
                        fontSize = 11.sp,
                        fontFamily = Cairo,
                        color = Heading,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                }

                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Surface2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Muted, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                currentName,
                                fontSize = 9.sp,
                                fontFamily = Cairo,
                                color = Fg,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                listOfNotNull(
                                    episode.height?.let { "${it}p" },
                                    "01:28".let { formatClock(episode.duration ?: 0) },
                                    if (episode.src.startsWith("https")) "HTTPS" else "ملف محلي",
                                ).joinToString(" · "),
                                fontSize = 8.sp,
                                fontFamily = Cairo,
                                color = Muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        StudioTag("الحالي", Muted)
                        Spacer(Modifier.width(6.dp))
                        StudioTag(if (episode.src.startsWith("https")) "رابط آمن" else "بدون سحابة", if (episode.src.startsWith("https")) Green else Gold)
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Rose.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "الملف البديل المرفوع",
                                    fontSize = 10.sp,
                                    fontFamily = Cairo,
                                    color = Heading,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "9:16 · MP4, MOV, MKV حتى 8 جيجابايت",
                                    fontSize = 8.sp,
                                    fontFamily = Cairo,
                                    color = Muted,
                                )
                            }
                            StudioMiniButton(
                                if (localFile == null) "اختيار ملف" else "تغيير الملف",
                                Surface2,
                                Fg,
                                Modifier,
                            ) { filePicker.launch(arrayOf("video/*")) }
                        }
                        Spacer(Modifier.height(10.dp))

                        if (localFile == null) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Surface2)
                                    .border(1.dp, Line, RoundedCornerShape(12.dp))
                                    .clickable { filePicker.launch(arrayOf("video/*")) }
                                    .padding(vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.Upload, null, tint = Rose, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (copying != null) "جارٍ نسخ الملف…" else "لم يُختر ملف بعد — اضغط للاختيار",
                                    fontSize = 9.sp,
                                    fontFamily = Cairo,
                                    color = if (copying != null) Rose else Muted,
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        localName,
                                        fontSize = 9.sp,
                                        fontFamily = Cairo,
                                        color = Fg,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        listOfNotNull(
                                            localHeight?.let { "${it}p" },
                                            formatClock(localSeconds),
                                            formatSize(localSize),
                                        ).joinToString(" · "),
                                        fontSize = 8.sp,
                                        fontFamily = Cairo,
                                        color = Muted,
                                    )
                                }
                                Box(
                                    Modifier.size(42.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (copying != null || uploading != null) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(38.dp),
                                            color = Gold,
                                            strokeWidth = 3.dp,
                                        )
                                        Text(
                                            "${(((uploading ?: copying ?: 0f)) * 100).toInt()}%",
                                            fontSize = 8.sp,
                                            fontFamily = Cairo,
                                            color = Gold,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    } else {
                                        Box(
                                            Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .border(3.dp, if (match == 100) Green else Gold, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                "$match%",
                                                fontSize = 9.sp,
                                                fontFamily = Cairo,
                                                color = if (match == 100) Green else Gold,
                                                fontWeight = FontWeight.Black,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            checks.forEach { (label, ok) ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (ok) Icons.Filled.Check else Icons.Filled.Close,
                                        null,
                                        tint = if (ok) Green else Danger,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(label, fontSize = 8.sp, fontFamily = Cairo, color = if (ok) Muted else Danger)
                                }
                            }
                            if (uploading != null) {
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Surface2)) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(uploading ?: 0f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(Gold),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "جارٍ رفع الملف إلى R2…",
                                        fontSize = 8.sp,
                                        fontFamily = Cairo,
                                        color = Muted,
                                        modifier = Modifier.weight(1f),
                                    )
                                    StudioMiniButton("إلغاء", Danger.copy(alpha = 0.14f), Danger, Modifier) {
                                        cancelUpload = true
                                    }
                                }
                            }
                        }

                        val err = uploadError
                        if (err != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(err, fontSize = 8.sp, fontFamily = Cairo, color = Danger)
                        }
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        SectionHeading(Icons.Filled.Settings, "خيارات المزامنة والحفاظ على الإعدادات", Rose)
                        Spacer(Modifier.height(10.dp))
                        ManageToggleRow(
                            "الاحتفاظ بعنوان الحلقة الحالي",
                            episode.title ?: "لا يوجد عنوان محفوظ",
                            keepTitle,
                        ) { keepTitle = it }
                        Spacer(Modifier.height(8.dp))
                        ManageToggleRow(
                            "الاحتفاظ بعلامة نقطة التشويق",
                            episode.hook ?: "لا توجد نقطة تشويق محفوظة",
                            keepHook,
                        ) { keepHook = it }
                        Spacer(Modifier.height(8.dp))
                        ManageToggleRow(
                            "تحديث الجودة والأبعاد من الملف الجديد",
                            localHeight?.let { "سيُحفظ الارتفاع ${it}p" } ?: "يُقرأ من الفيديو البديل",
                            updateQuality,
                        ) { updateQuality = it }
                        if (episode.draft) {
                            Spacer(Modifier.height(8.dp))
                            ManageToggleRow(
                                "نشر الحلقة فور الاستبدال",
                                "الحلقة مسودة الآن وستظهر للجمهور",
                                publishNow,
                            ) { publishNow = it }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "الحلقات والتعليقات المرتبطة بالحلقة تبقى كما هي.",
                            fontSize = 8.sp,
                            fontFamily = Cairo,
                            color = Muted,
                        )
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                    ) {
                        SectionHeading(Icons.Filled.Check, "الحماية والحقوق الرقمية", Green)
                        Spacer(Modifier.height(8.dp))
                        AuditRow("الفيديو الحالي عبر HTTPS", episode.src.startsWith("https"))
                        AuditRow("الملف البديل جاهز للرفع", localFile != null)
                        AuditRow("المدة مطابقة للأصل", match == 100 || localFile == null)
                    }
                }
            }

            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Ink.copy(alpha = 0.97f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                PrimaryButton(
                    if (uploading != null) "جارٍ الرفع…" else "استبدال الفيديو وتحديث البث فورًا",
                    Modifier.fillMaxWidth(),
                    enabled = localFile != null && !busy,
                ) { submit() }
                Spacer(Modifier.height(8.dp))
                GhostButton("إلغاء والعودة للحلقة", Modifier.fillMaxWidth(), onClose)
            }
        }
    }
}

private fun fileNameOf(url: String): String {
    val tail = Uri.parse(url).lastPathSegment?.takeIf { it.isNotBlank() }
        ?: url.substringAfterLast('/').takeIf { it.isNotBlank() }
        ?: "فيديو الحلقة"
    return Uri.decode(tail)
}

private fun formatSize(bytes: Long): String = when {
    bytes >= 1_073_741_824L -> String.format(java.util.Locale.US, "%.1fGB", bytes / 1_073_741_824.0)
    bytes >= 1_048_576L -> String.format(java.util.Locale.US, "%.1fMB", bytes / 1_048_576.0)
    bytes >= 1024L -> "${bytes / 1024}KB"
    else -> "${bytes}B"
}

private fun readVideoHeight(file: File): Int? = runCatching {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(file.absolutePath)
        val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
        val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
        val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
        if (w == null || h == null) null else if (rotation == 90 || rotation == 270) w else h
    } finally {
        retriever.release()
    }
}.getOrNull()

@Composable
private fun AdminEpisodeEdit(
    series: Series,
    episode: EpisodeVideo,
    onClose: () -> Unit,
    onSave: (EpisodeVideo) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val knownDuration = episode.duration ?: 0

    var hookAt by rememberSaveable(episode.n) {
        mutableIntStateOf(episode.hookAt ?: (knownDuration * 4 / 5))
    }
    var cues by remember(episode.n) { mutableStateOf(episode.subtitles.sortedBy { it.start }) }
    var autoNextEp by rememberSaveable(episode.n) { mutableStateOf(episode.autoNext) }
    var note by remember { mutableStateOf<String?>(null) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var total by remember { mutableLongStateOf(knownDuration.toLong() * 1000) }
    var frame by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var editCue by remember { mutableStateOf<Int?>(null) }
    var editText by remember { mutableStateOf("") }
    var episodeTitle by rememberSaveable(episode.n) { mutableStateOf(episode.title ?: "") }
    var titleDialog by remember { mutableStateOf(false) }
    var titleDraft by remember { mutableStateOf("") }

    val src = episode.src.takeIf { it.isNotBlank() && it.startsWith("http") }
    val player = remember(src, episode.n) {
        src?.let {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(it))
                prepare()
            }
        }
    }
    DisposableEffect(player) {
        onDispose { player?.release() }
    }
    LaunchedEffect(player) {
        if (player == null) return@LaunchedEffect
        while (true) {
            position = player.currentPosition
            if (player.duration > 0) total = player.duration
            playing = player.isPlaying
            kotlinx.coroutines.delay(250)
        }
    }
    LaunchedEffect(src, episode.n) {
        if (src == null) return@LaunchedEffect
        frame = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(src, emptyMap<String, String>())
                    retriever.getFrameAtTime(
                        (episode.hookAt ?: 0) * 1_000_000L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    )
                } finally {
                    retriever.release()
                }
            }.getOrNull()
        }
    }

    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                }
                val parsed = text?.let { parseSubtitleCues(it) }.orEmpty()
                if (parsed.isEmpty()) {
                    note = "تعذّر قراءة الملف — استخدم SRT أو VTT"
                } else {
                    cues = parsed
                    note = "أُضيفت ${parsed.size} ترجمة من الملف"
                }
            }
        }
    }

    val totalSec = (total / 1000.0).takeIf { it > 0 } ?: knownDuration.toDouble()
    val hookPct = if (totalSec > 0) (hookAt * 100 / totalSec).toInt().coerceIn(0, 100) else 0

    fun seekTo(seconds: Int) {
        val ms = (seconds.coerceAtLeast(0) * 1000L)
        player?.seekTo(ms.coerceAtMost(if (total > 0) total else ms))
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("عمليات الاستوديو", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                Text(
                    "Upload Episode Modal",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = Cairo,
                    color = Heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(Rose.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    series.title.take(1).ifBlank { "م" },
                    fontSize = 11.sp,
                    fontFamily = Cairo,
                    color = Rose,
                    fontWeight = FontWeight.Black,
                )
            }
            Spacer(Modifier.width(2.dp))
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, null, tint = Muted, modifier = Modifier.size(16.dp))
            }
        }

        Box(Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 150.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Surface2)
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Timer, null, tint = Muted, modifier = Modifier.size(9.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(formatClock((total / 1000).toInt()), fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Text("معاينة الحلقة", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                episodeTitle.ifBlank { "الحلقة ${episode.n}" }.let {
                                    if (episodeTitle.isBlank()) it else "الحلقة ${episode.n}: $it"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = Cairo,
                                color = Heading,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f, fill = false),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                Icons.Filled.Edit,
                                null,
                                tint = Muted,
                                modifier = Modifier
                                    .size(12.dp)
                                    .clickable {
                                        titleDraft = episodeTitle
                                        titleDialog = true
                                    },
                            )
                        }
                        Spacer(Modifier.height(10.dp))

                        Box(
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(9f / 14f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Ink)
                                .clickable {
                                    val p = player ?: return@clickable
                                    if (p.isPlaying) p.pause() else p.play()
                                },
                        ) {
                            val still = frame
                            val art = (episode.poster ?: series.poster)?.takeIf { it.startsWith("http") }
                            if (player != null) {
                                AndroidView(
                                    factory = { ctx ->
                                        PlayerView(ctx).apply {
                                            useController = false
                                            this.player = player
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else if (still != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = still.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else if (art != null) {
                                AsyncImage(
                                    model = art,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(Ink.copy(alpha = 0.7f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Rose))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "${formatClock((position / 1000).toInt())} / ${formatClock((total / 1000).toInt())}",
                                        fontSize = 8.sp,
                                        fontFamily = Cairo,
                                        color = Color.White,
                                    )
                                }
                            }

                            Box(
                                Modifier
                                    .align(Alignment.Center)
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Ink.copy(alpha = 0.55f))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }

                            episode.hook?.takeIf { it.isNotBlank() }?.let { hookText ->
                                Box(
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Ink.copy(alpha = 0.85f)),
                                            ),
                                        )
                                        .padding(horizontal = 10.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        hookText,
                                        fontSize = 10.sp,
                                        fontFamily = Cairo,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "نقطة التشويق: ${formatClock(hookAt)}",
                                fontSize = 9.sp,
                                fontFamily = Cairo,
                                color = Gold,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.weight(1f))
                            Text("الشريط الزمني للحلقة", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                        }
                        Spacer(Modifier.height(2.dp))
                        Slider(
                            value = if (total > 0) (position.toFloat() / total).coerceIn(0f, 1f) else 0f,
                            onValueChange = { v ->
                                val target = (v * total).toLong()
                                player?.seekTo(target)
                                position = target
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Gold,
                                activeTrackColor = Rose,
                                inactiveTrackColor = Surface2,
                            ),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatClock((total / 1000).toInt()), fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            Text(formatClock((total / 2000).toInt()), fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            Text("00:00", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                        }
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Gold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(14.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "تحديد نقطة التشويق",
                                    fontSize = 11.sp,
                                    fontFamily = Cairo,
                                    color = Heading,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text("Cliffhanger Marker", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            }
                            StudioTag("$hookPct% من الحلقة", Gold)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StudioMiniButton("‎−10ث", Surface2, Fg, Modifier) {
                                hookAt = (hookAt - 10).coerceAtLeast(0)
                                seekTo(hookAt)
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                formatClock(hookAt),
                                fontSize = 24.sp,
                                fontFamily = Cairo,
                                color = Gold,
                                fontWeight = FontWeight.Black,
                            )
                            Spacer(Modifier.weight(1f))
                            StudioMiniButton("+10ث", Surface2, Fg, Modifier) {
                                hookAt = (hookAt + 10).coerceAtMost((total / 1000).toInt().coerceAtLeast(0))
                                seekTo(hookAt)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Gold)
                                .clickable {
                                    hookAt = (position / 1000).toInt()
                                    if (total == 0L) total = knownDuration * 1000L
                                }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "تعيين عند الموضع الحالي",
                                fontSize = 11.sp,
                                fontFamily = Cairo,
                                color = Ink,
                                fontWeight = FontWeight.Black,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        ManageToggleRow(
                            "إظهار تلقائي للانتقال للحلقة التالية",
                            "يظهر للمشاهد عدّاد الانتقال بعد نقطة التشويق",
                            autoNextEp,
                        ) { autoNextEp = it }
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "إدارة وتحرير الترجمة العربية",
                                    fontSize = 11.sp,
                                    fontFamily = Cairo,
                                    color = Heading,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text("Subtitles Editor · ${cues.size} سطر", fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                            }
                            Box(
                                Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Violet.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Edit, null, tint = Violet, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Violet.copy(alpha = 0.16f))
                                    .border(1.dp, Violet.copy(alpha = 0.4f), RoundedCornerShape(11.dp))
                                    .clickable { subtitlePicker.launch(arrayOf("text/*", "application/x-subrip")) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "رفع ملف (SRT / VTT)",
                                    fontSize = 9.sp,
                                    fontFamily = Cairo,
                                    color = Violet,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Surface2)
                                    .clickable {
                                        note = "التوليد الآلي يحتاج خدمة ترجمة لم تُربط بعد — ارفع ملف SRT/VTT الآن"
                                    }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "توليد تلقائي (AI Sync)",
                                    fontSize = 9.sp,
                                    fontFamily = Cairo,
                                    color = Muted,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                        val hint = note
                        if (hint != null) {
                            Spacer(Modifier.height(8.dp))
                            Text(hint, fontSize = 8.sp, fontFamily = Cairo, color = Muted)
                        }
                        Spacer(Modifier.height(10.dp))

                        if (cues.isEmpty()) {
                            Text(
                                "لا ترجمة محفوظة لهذه الحلقة بعد.",
                                fontSize = 9.sp,
                                fontFamily = Cairo,
                                color = Muted,
                            )
                        } else {
                            cues.take(60).forEachIndexed { index, cue ->
                                val isHook = hookAt.toDouble() >= cue.start && hookAt.toDouble() <= cue.end
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isHook) Rose.copy(alpha = 0.14f) else Surface2)
                                        .border(
                                            1.dp,
                                            if (isHook) Rose.copy(alpha = 0.45f) else Line,
                                            RoundedCornerShape(12.dp),
                                        )
                                        .clickable {
                                            editCue = index
                                            editText = cue.text
                                        }
                                        .padding(9.dp),
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "${formatStamp(cue.start)} - ${formatStamp(cue.end)}",
                                                fontSize = 8.sp,
                                                fontFamily = Cairo,
                                                color = Muted,
                                            )
                                            if (isHook) {
                                                Spacer(Modifier.width(6.dp))
                                                StudioTag("نقطة التشويق", Rose)
                                            }
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            cue.text,
                                            fontSize = 9.sp,
                                            fontFamily = Cairo,
                                            color = Fg,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = { cues = cues.filterIndexed { i, _ -> i != index } },
                                    ) {
                                        Icon(Icons.Filled.Close, null, tint = Muted, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StudioMiniButton("إزاحة ‎−0.5s", Surface2, Fg, Modifier.weight(1f)) {
                                cues = cues.map { it.copy(start = (it.start - 0.5).coerceAtLeast(0.0), end = (it.end - 0.5).coerceAtLeast(0.1)) }.sortedBy { it.start }
                            }
                            StudioMiniButton("إزاحة ‎+0.5s", Surface2, Fg, Modifier.weight(1f)) {
                                cues = cues.map { it.copy(start = it.start + 0.5, end = it.end + 0.5) }.sortedBy { it.start }
                            }
                            StudioMiniButton("+ سطر", Rose.copy(alpha = 0.18f), RoseSoft, Modifier) {
                                val at = (position / 1000).toInt().toDouble()
                                cues = (cues + SubtitleCue(at, at + 2.0, "")).sortedBy { it.start }
                                editCue = cues.indexOfLast { it.start == at }
                                editText = ""
                            }
                        }
                    }
                }

                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Line.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                    ) {
                        SectionHeading(Icons.Filled.Check, "الحماية والحقوق الرقمية", Green)
                        Spacer(Modifier.height(8.dp))
                        AuditRow("الفيديو عبر HTTPS", episode.src.startsWith("https"))
                        AuditRow("نقطة التشويق داخل مدة الحلقة", totalSec <= 0 || hookAt <= totalSec)
                        AuditRow("ترجمة عربية محفوظة (${cues.size})", cues.isNotEmpty())
                    }
                }
            }

            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Ink.copy(alpha = 0.97f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                PrimaryButton("حفظ وموازنة الترجمة ونقطة التشويق", Modifier.fillMaxWidth()) {
                    onSave(
                        episode.copy(
                            title = episodeTitle.trim().ifBlank { null },
                            hookAt = hookAt,
                            autoNext = autoNextEp,
                            subtitles = cues.filter { it.text.isNotBlank() }.sortedBy { it.start },
                        ),
                    )
                }
                Spacer(Modifier.height(8.dp))
                GhostButton("إلغاء والعودة", Modifier.fillMaxWidth(), onClose)
            }
        }
    }

    val cueIndex = editCue
    if (cueIndex != null && cueIndex in cues.indices) {
        AlertDialog(
            onDismissRequest = { editCue = null },
            title = { Text("تعديل الترجمة", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column {
                    Text(
                        "${formatStamp(cues[cueIndex].start)} - ${formatStamp(cues[cueIndex].end)}",
                        fontSize = 10.sp,
                        fontFamily = Cairo,
                        color = Muted,
                    )
                    Spacer(Modifier.height(6.dp))
                    AdminField("النص", editText, { editText = it }, Modifier.fillMaxWidth(), minLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val text = editText.trim()
                    cues = if (text.isBlank()) {
                        cues.filterIndexed { i, _ -> i != cueIndex }
                    } else {
                        cues.mapIndexed { i, c -> if (i == cueIndex) c.copy(text = text) else c }
                    }
                    editCue = null
                }) { Text("حفظ", color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { editCue = null }) { Text("إلغاء", color = Muted) }
            },
        )
    }

    if (titleDialog) {
        AlertDialog(
            onDismissRequest = { titleDialog = false },
            title = { Text("عنوان الحلقة ${episode.n}", style = MaterialTheme.typography.titleMedium) },
            text = { AdminField("العنوان", titleDraft, { titleDraft = it }, Modifier.fillMaxWidth()) },
            confirmButton = {
                TextButton(onClick = {
                    episodeTitle = titleDraft.trim()
                    titleDialog = false
                }) { Text("حفظ", color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { titleDialog = false }) { Text("إلغاء", color = Muted) }
            },
        )
    }
}

private fun formatStamp(seconds: Double): String {
    val total = seconds.coerceAtLeast(0.0)
    val mins = (total / 60).toInt()
    val secs = total - mins * 60
    return String.format(java.util.Locale.US, "%02d:%05.2f", mins, secs)
}

private fun parseSubtitleCues(raw: String): List<SubtitleCue> {
    val text = raw.replace("\r\n", "\n").replace("\r", "\n").trim()
    if (text.isEmpty()) return emptyList()
    val out = mutableListOf<SubtitleCue>()
    text.split(Regex("\n[ \t]*\n")).forEach { block ->
        val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val timeIndex = lines.indexOfFirst { it.contains("-->") }
        if (timeIndex < 0) return@forEach
        val bounds = lines[timeIndex].split("-->")
        if (bounds.size != 2) return@forEach
        val start = stampToSeconds(bounds[0]) ?: return@forEach
        val end = stampToSeconds(bounds[1]) ?: return@forEach
        val body = lines.drop(timeIndex + 1).joinToString(" ").trim()
        if (body.isBlank() || end <= start) return@forEach
        out.add(SubtitleCue(start, end, body))
    }
    return out.sortedBy { it.start }
}

private fun stampToSeconds(raw: String): Double? {
    val cleaned = raw.trim().substringBefore(' ').replace(',', '.')
    val parts = cleaned.split(':')
    if (parts.size < 2) return null
    val secParts = parts.last().split('.')
    val secs = secParts[0].toIntOrNull() ?: return null
    val millis = (secParts.getOrNull(1) ?: "0").padEnd(3, '0').take(3).toIntOrNull() ?: 0
    val mins = parts[parts.size - 2].toIntOrNull() ?: return null
    val hours = if (parts.size >= 3) parts[parts.size - 3].toIntOrNull() ?: 0 else 0
    return hours * 3600.0 + mins * 60.0 + secs + millis / 1000.0
}

@Composable
private fun AuditRow(label: String, ok: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(if (ok) "✓" else "×", fontSize = 12.sp, color = if (ok) Green else Danger)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 10.sp, fontFamily = Cairo, color = if (ok) Fg else Muted)
    }
}

private fun uploadOneRetry(scope: kotlinx.coroutines.CoroutineScope, entry: QueueEntry, upload: suspend (QueueEntry) -> Unit) {
    scope.launch { upload(entry) }
}

private fun episodeJson(episode: EpisodeVideo): JsonObject = buildJsonObject {
    put("n", episode.n)
    put("src", episode.src)
    episode.title?.let { put("title", it) }
    episode.duration?.let { put("duration", it) }
    episode.hook?.let { put("hook", it) }
    episode.poster?.let { put("poster", it) }
    episode.height?.let { put("height", it) }
    episode.publishAt?.let { put("publishAt", it) }
    put("vipAccess", episode.vipAccess)
    put("draft", episode.draft)
    episode.hookAt?.let { put("hookAt", it) }
    put("autoNext", episode.autoNext)
    if (episode.subtitles.isNotEmpty()) {
        put(
            "subtitles",
            buildJsonArray {
                episode.subtitles.forEach { cue ->
                    add(
                        buildJsonObject {
                            put("start", cue.start)
                            put("end", cue.end)
                            put("text", cue.text)
                        },
                    )
                }
            },
        )
    }
}

private fun seriesSlug(title: String): String =
    title.trim().lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06FF]+"), "-").trim('-')

private fun seriesScheduleIso(dayOffset: Int, hour: Int): String {
    val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Asia/Riyadh"))
    calendar.add(java.util.Calendar.DAY_OF_YEAR, dayOffset)
    val year = calendar.get(java.util.Calendar.YEAR)
    val month = calendar.get(java.util.Calendar.MONTH) + 1
    val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)
    return String.format(java.util.Locale.US, "%04d-%02d-%02dT%02d:00:00+03:00", year, month, day, hour)
}

private fun formatClock(seconds: Int): String {
    if (seconds <= 0) return "--:--"
    val minutes = seconds / 60
    val rest = seconds % 60
    return "%02d:%02d".format(minutes, rest)
}

private fun formatFileSize(bytes: Long): String = when {
    bytes >= 1_000_000_000L -> String.format(java.util.Locale.US, "%.1f GB", bytes / 1_000_000_000.0)
    bytes >= 1_000_000L -> String.format(java.util.Locale.US, "%.0f MB", bytes / 1_000_000.0)
    else -> String.format(java.util.Locale.US, "%.0f KB", bytes / 1_000.0)
}

private data class QueueEntry(
    val n: Int,
    val file: java.io.File,
    val displayName: String,
    val size: Long,
    val seconds: Int,
    val height: Int,
    val title: String,
    val hook: String = "",
    val progress: Float = 0f,
    val status: String = "queued",
    val error: String? = null,
    val url: String? = null,
)

@Composable
private fun EditorCounter(label: String, value: Int, min: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 11.sp, fontFamily = Cairo, color = Muted, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Surface2)
                .clickable { onChange((value - 1).coerceAtLeast(min)) },
            contentAlignment = Alignment.Center,
        ) { Text("−", color = Fg, fontSize = 15.sp) }
        Text(
            "$value",
            fontSize = 13.sp,
            fontFamily = Cairo,
            color = Heading,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(44.dp),
        )
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Surface2)
                .clickable { onChange(value + 1) },
            contentAlignment = Alignment.Center,
        ) { Text("+", color = Fg, fontSize = 15.sp) }
    }
}

@Composable
private fun StudioHome(
    site: SiteData,
    changes: Int,
    draft: Boolean,
    onGoUpload: () -> Unit,
    onGoEpisodes: () -> Unit,
    onGoNotifications: () -> Unit,
    onNewSeries: () -> Unit,
    onEditSeries: (String) -> Unit,
    onTogglePublish: (String) -> Unit,
    onRefresh: () -> Unit,
    onPublish: () -> Unit,
    onDiscard: () -> Unit,
) {
    val allVideos = site.series.flatMap { it.videos }
    val live = allVideos.count { it.draft != true }
    val drafts = allVideos.count { it.draft == true }
    val scheduled = allVideos.count { !it.publishAt.isNullOrBlank() }
    val totalViews = site.series.sumOf { it.views }
    val published = site.series.count { it.published != false }
    val topSeries = site.series.sortedByDescending { it.views }.take(2)
    val maxPack = site.packs.maxOfOrNull { it.coins + it.bonus }?.coerceAtLeast(1) ?: 1
    val pending = changes > 0 || draft

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Green))
                    Spacer(Modifier.width(7.dp))
                    Text("البث المباشر متصل", fontSize = 11.sp, fontFamily = Cairo, color = Fg)
                    Spacer(Modifier.weight(1f))
                    StudioTag("PRO", Gold)
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    "${site.series.size} مسلسل · $live حلقة مباشرة · ${formatViews(totalViews)} مشاهدة",
                    fontSize = 10.sp,
                    fontFamily = Cairo,
                    color = Muted,
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (pending) Brush.linearGradient(listOf(Color(0xFF3A2A08), Color(0xFF1A1408)))
                        else Brush.linearGradient(listOf(Color(0xFF0F2A1C), Color(0xFF0D1712))),
                    )
                    .border(1.dp, (if (pending) Gold else Green).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background((if (pending) Gold else Green).copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (pending) Icons.Filled.Warning else Icons.Filled.Check,
                            null,
                            tint = if (pending) Gold else Green,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (pending) "لم يتم تحديث قاعدة البيانات مؤخراً" else "كل شيء منشور ومتزامن",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Cairo,
                            color = Color.White,
                        )
                        Text(
                            if (pending) "$changes تغيير في المسودة · الزوار يرون النسخة المنشورة"
                            else "لا توجد تغييرات معلّقة الآن",
                            fontSize = 10.sp,
                            fontFamily = Cairo,
                            color = Color.White.copy(alpha = 0.66f),
                        )
                    }
                    if (pending) StudioTag("$changes", Danger)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pending) {
                        StudioMiniButton(
                            "نشر التعديلات الحية",
                            Rose,
                            Color.White,
                            Modifier.weight(1.4f),
                            onPublish,
                        )
                        StudioMiniButton("تحديث", Gold.copy(alpha = 0.16f), Gold, Modifier.weight(1f), onRefresh)
                        StudioMiniButton("تجاهل", Color.White.copy(alpha = 0.10f), Fg, Modifier.weight(1f), onDiscard)
                    } else {
                        StudioMiniButton("تحديث البيانات", Gold.copy(alpha = 0.16f), Gold, Modifier.weight(1f), onRefresh)
                        StudioMiniButton("رفع حلقة جديدة", Rose, Color.White, Modifier.weight(1.4f), onGoUpload)
                    }
                }
            }
        }

        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF1C0E18))
                    .border(1.dp, Rose.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onNewSeries)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudioTag("جديد", Rose)
                        Spacer(Modifier.width(6.dp))
                        Text("محتوى حصري", fontSize = 9.sp, fontFamily = Cairo, color = RoseSoft)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "إضافة / تعديل مسلسل",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = Cairo,
                        color = Heading,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "الغلاف العمودي، التصنيف، الحلقات المجانية والسعر والنشر",
                        fontSize = 10.sp,
                        fontFamily = Cairo,
                        color = Muted,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(Rose, RoseSoft))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Add, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }

        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("إجراءات الإشراف السريعة", style = MaterialTheme.typography.titleMedium, color = Heading)
                    Spacer(Modifier.weight(1f))
                    Text("4 وظائف", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioShortcut(Icons.Filled.Upload, "رفع حلقة", "9:16 UHD", Rose, Modifier.weight(1f), onGoUpload)
                    StudioShortcut(Icons.Filled.Edit, "الحلقات", "إدارة وفهرسة", Fg, Modifier.weight(1f), onGoEpisodes)
                    StudioShortcut(Icons.Filled.Schedule, "الجدولة", "$scheduled مجدولة", Gold, Modifier.weight(1f), onGoEpisodes)
                    StudioShortcut(Icons.Filled.Notifications, "إشعار عام", "Push Alert", Violet, Modifier.weight(1f), onGoNotifications)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioMetricCard(
                    Modifier.weight(1f),
                    Icons.Filled.Bolt,
                    Violet,
                    "إجمالي المشاهدات",
                    formatViews(totalViews),
                    "من كل الحلقات",
                    fraction = if (allVideos.isNotEmpty()) live.toFloat() / allVideos.size else 0f,
                    barCaption = "$live من ${allVideos.size} حلقة مباشرة",
                )
                StudioMetricCard(
                    Modifier.weight(1f),
                    Icons.Filled.Edit,
                    Gold,
                    "المسودات والجدولة",
                    "$drafts",
                    "مسودات معلّقة",
                    fraction = if (allVideos.isNotEmpty()) scheduled.toFloat() / allVideos.size else 0f,
                    barCaption = "$scheduled مجدولة للنشر",
                )
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(3.dp).height(16.dp).clip(CircleShape).background(Rose))
                    Spacer(Modifier.width(7.dp))
                    Text("إدارة وتعديل المسلسلات", style = MaterialTheme.typography.titleMedium, color = Heading)
                    Spacer(Modifier.weight(1f))
                    StudioTag("${site.series.size}", Rose)
                    Spacer(Modifier.width(4.dp))
                    Text("عمل", fontSize = 9.sp, fontFamily = Cairo, color = Muted)
                }
                Spacer(Modifier.height(10.dp))
                topSeries.forEach { series ->
                    StudioSeriesCard(
                        series = series,
                        costDefault = site.settings.unlockCostDefault,
                        onOpen = { onEditSeries(series.id) },
                        onToggle = { onTogglePublish(series.id) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
                StudioMiniButton(
                    "استعراض وتحرير باقي المسلسلات (${site.series.size} عمل)",
                    Surface2,
                    Fg,
                    Modifier.fillMaxWidth(),
                    onGoEpisodes,
                )
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("تدفق العملات وباقات الشحن", style = MaterialTheme.typography.titleMedium, color = Heading)
                        Text(
                            "${site.packs.size} باقة · ${site.plans.size} خطة VIP",
                            fontSize = 9.sp,
                            fontFamily = Cairo,
                            color = Muted,
                        )
                    }
                    StudioTag("نشط", Green)
                }
                Spacer(Modifier.height(10.dp))
                if (site.packs.isEmpty()) {
                    Text("لا توجد باقات شحن في الكتالوج.", fontSize = 10.sp, fontFamily = Cairo, color = Muted)
                }
                site.packs.forEach { pack ->
                    val total = pack.coins + pack.bonus
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (pack.bonus > 0) "$total عملة" else "${pack.coins} عملة",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Cairo,
                            color = Fg,
                        )
                        if (pack.bonus > 0) {
                            Spacer(Modifier.width(5.dp))
                            Text("+${pack.bonus}", fontSize = 9.sp, fontFamily = Cairo, color = Green)
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            "${pack.price} ج.م",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = Cairo,
                            color = Gold,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth((total.toFloat() / maxPack).coerceIn(0.05f, 1f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(Gold, Rose))),
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioStatBox("${site.plans.size}", "خطط VIP", Modifier.weight(1f))
                    StudioStatBox("${site.settings.startingCoins}", "رصيد البداية", Modifier.weight(1f))
                    StudioStatBox("${site.settings.dailyReward}", "مكافأة الحضور", Modifier.weight(1f))
                }
            }
        }

        item {
            GlassCard(Modifier.fillMaxWidth(), radius = 18) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Violet.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.AttachMoney, null, tint = Violet, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("المدفوعات والاشتراكات اليومية", style = MaterialTheme.typography.titleMedium, color = Heading)
                    Spacer(Modifier.weight(1f))
                    StudioTag("غير متاح", Green)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "لا بوابة دفع مدمجة في هذا الإصدار، فلا توجد إيرادات أو مشتركون حقيقيون لعرضهم. الباقات والأسعار تُدار في الكتالوج فقط.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }

        item {
            Text(
                "ملاحظة: التعديلات تُحفظ على هذا الجهاز. اضغط «نشر» لتصبح مرئية في التطبيق، و«تجاهل» للتراجع عن المسودة.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier.padding(vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun StudioTag(text: String, color: Color) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.38f), CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    ) {
        Text(text, fontSize = 8.sp, fontFamily = Cairo, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StudioMiniButton(
    text: String,
    background: Color,
    content: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            fontSize = 9.sp,
            fontFamily = Cairo,
            color = content,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StudioShortcut(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Surface1)
            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(title, fontSize = 9.sp, fontFamily = Cairo, color = Fg, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(
            subtitle,
            fontSize = 7.sp,
            fontFamily = Cairo,
            color = Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StudioMetricCard(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    label: String,
    value: String,
    caption: String,
    fraction: Float,
    barCaption: String,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Surface1)
            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 9.sp, fontFamily = Cairo, color = Muted, maxLines = 1)
            Spacer(Modifier.weight(1f))
            Icon(icon, null, tint = color, modifier = Modifier.size(13.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = Cairo, color = Heading)
        Text(caption, fontSize = 8.sp, fontFamily = Cairo, color = Muted)
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.5f)))),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            barCaption,
            fontSize = 8.sp,
            fontFamily = Cairo,
            color = Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StudioSeriesCard(
    series: Series,
    costDefault: Int,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val eps = series.episodes()
    val live = eps.count { it.locked }
    val cost = eps.firstOrNull()?.cost ?: costDefault
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface1)
            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(52.dp)
                    .height(66.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(Rose.copy(alpha = 0.55f), Violet.copy(alpha = 0.45f)))),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    series.title.firstOrNull()?.toString() ?: "م",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = Cairo,
                    color = Color.White,
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${eps.size} ح", fontSize = 8.sp, fontFamily = Cairo, color = Color.White)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        series.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Cairo,
                        color = Heading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(6.dp))
                    if (series.published != false) {
                        StudioTag("نشط الآن", Green)
                    } else {
                        StudioTag("مخفي", Gold)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    "سعر الحلقة: $cost عملة · ${formatViews(series.views)} مشاهدة",
                    fontSize = 9.sp,
                    fontFamily = Cairo,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "$live حلقة مقفلة · ${eps.size - live} مفتوحة",
                    fontSize = 9.sp,
                    fontFamily = Cairo,
                    color = Muted,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StudioMiniButton("الحلقات", Rose.copy(alpha = 0.16f), RoseSoft, Modifier.weight(1f), onOpen)
                    StudioMiniButton(
                        if (series.published != false) "إيقاف" else "تشغيل",
                        Color.White.copy(alpha = 0.08f),
                        Fg,
                        Modifier.weight(1f),
                        onToggle,
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Surface1)
            .border(1.dp, Line.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = Cairo, color = Gold)
        Text(
            label,
            fontSize = 8.sp,
            fontFamily = Cairo,
            color = Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
