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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.data.AdminSnapshot
import ai.mashhad.app.data.Announcement
import ai.mashhad.app.data.App
import ai.mashhad.app.data.EpisodeVideo
import ai.mashhad.app.data.R2Upload
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.SiteData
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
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
            when (tab) {
                0 -> StudioHome(
                    site = current,
                    changes = snapshot?.changes ?: 0,
                    draft = snapshot?.draft == true,
                    onGoUpload = { tab = 1 },
                    onGoEpisodes = { tab = 2 },
                    onGoNotifications = { tab = 3 },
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
    onSave: (String, EpisodeVideo, String) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var seriesId by rememberSaveable { mutableStateOf(site.series.firstOrNull()?.id ?: "") }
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

@Composable
private fun StudioHome(
    site: SiteData,
    changes: Int,
    draft: Boolean,
    onGoUpload: () -> Unit,
    onGoEpisodes: () -> Unit,
    onGoNotifications: () -> Unit,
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
                    .clickable(onClick = onGoUpload)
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
                        "إضافة حلقة / فيلم عمودي جديد",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = Cairo,
                        color = Heading,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "ارفع الفيديو والغلاف، وحدد المسلسل والحلقة والجدولة",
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
                        onOpen = onGoEpisodes,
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
