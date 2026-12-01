package ai.mashhad.app.admin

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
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
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.SiteData
import ai.mashhad.app.data.UserStore
import ai.mashhad.app.data.episodes
import ai.mashhad.app.data.formatViews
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
import kotlinx.coroutines.launch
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
) {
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
                0 -> AdminDashboard(
                    site = current,
                    onGoUpload = { tab = 1 },
                    onGoEpisodes = { tab = 2 },
                    onGoNotifications = { tab = 3 },
                    onTogglePublish = { id ->
                        send(buildJsonObject { put("action", "togglePublish"); put("id", id) }, "تم تبديل حالة النشر")
                    },
                    onMove = { id, dir ->
                        send(
                            buildJsonObject {
                                put("action", "moveSeries")
                                put("id", id)
                                put("direction", dir)
                            },
                            "تم تغيير الترتيب",
                        )
                    },
                    onRefresh = { reload() },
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
private fun KpiCard(value: String, label: String, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Text(value, fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = tint)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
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

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("${site.series.size}", "مسلسل", Heading, Modifier.weight(1f))
                KpiCard("$published", "منشور", Green, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("$drafts", "حلقة مسودة", Gold, Modifier.weight(1f))
                KpiCard("$scheduled", "حلقة مجدولة", Violet, Modifier.weight(1f))
            }
        }
        item {
            Text("إجراءات سريعة", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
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
                    Text("العملات و VIP", style = MaterialTheme.typography.titleMedium, color = Gold)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${site.packs.size}", style = MaterialTheme.typography.headlineSmall)
                        Text("باقة عملات", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${site.plans.size}", style = MaterialTheme.typography.headlineSmall)
                        Text("خطة VIP", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${site.settings.startingCoins}", style = MaterialTheme.typography.headlineSmall)
                        Text("رصيد البداية", style = MaterialTheme.typography.labelSmall)
                    }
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
) {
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
            GlassCard(Modifier.fillMaxWidth(), radius = 20) {
                Text("الحلقة الجديدة", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "أضف الحلقة إلى مسلسل قائم، وستظهر وفق الجدولة التي تحددها.",
                    style = MaterialTheme.typography.bodySmall,
                )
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
                AdminField("رابط الفيديو (MP4/HLS)", src, { src = it }, Modifier.fillMaxWidth(), placeholder = "asset:///demo/clip-1.mp4 أو https://…/episode.mp4")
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
            PrimaryButton(
                "حفظ الحلقة",
                Modifier.fillMaxWidth(),
                enabled = seriesId.isNotBlank() && number.isNotBlank() && src.isNotBlank(),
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
) {
    var filter by rememberSaveable { mutableStateOf("الكل") }
    var seriesFilter by rememberSaveable { mutableStateOf("") }
    val rows = site.series.flatMap { s -> s.videos.map { s to it } }
    val filtered = rows.filter { (_, v) ->
        (seriesFilter.isEmpty() || true) &&
            when (filter) {
                "مسودات" -> v.draft
                "مجدولة" -> !v.publishAt.isNullOrBlank()
                "منشورة" -> !v.draft && v.publishAt.isNullOrBlank()
                else -> true
            }
    }
    val scheduled = rows.count { !it.second.publishAt.isNullOrBlank() }
    val drafts = rows.count { it.second.draft }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("${rows.size}", "فيديو", Heading, Modifier.weight(1f))
                KpiCard("$drafts", "مسودة", Gold, Modifier.weight(1f))
                KpiCard("$scheduled", "مجدول", Violet, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                listOf("الكل", "منشورة", "مجدولة", "مسودات").forEach { f ->
                    Chip(f, filter == f) { filter = f }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Text("لا حلقات في هذا التصنيف.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 20.dp))
            }
        }
        items(filtered) { (series, video) ->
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
                        Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                if (!video.publishAt.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text("موعد النشر: ${video.publishAt}", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (status != "منشورة") {
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(Rose.copy(alpha = 0.16f))
                                .clickable { onPublishEpisode(series.id, video.n) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text("نشر الآن", style = MaterialTheme.typography.labelMedium, color = RoseSoft) }
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(Surface2)
                            .clickable { onDeleteEpisode(series.id, video.n) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("حذف", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFF9AA8)) }
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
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

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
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
                    Text("معاينة", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    title.ifBlank { "عنوان الإشعار" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
                Text(
                    body.ifBlank { "نص الإشعار يظهر هنا كما سيظهر على شاشة القفل." },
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
