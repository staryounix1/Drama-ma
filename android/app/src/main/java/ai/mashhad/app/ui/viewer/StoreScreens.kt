package ai.mashhad.app.ui.viewer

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.data.Episode
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.SiteData
import ai.mashhad.app.data.UserStore
import ai.mashhad.app.data.episodes
import ai.mashhad.app.data.formatClock
import ai.mashhad.app.data.formatPrice
import ai.mashhad.app.ui.CoinPill
import ai.mashhad.app.ui.FilterChip
import ai.mashhad.app.ui.GhostButton
import ai.mashhad.app.ui.GlassCard
import ai.mashhad.app.ui.GoldButton
import ai.mashhad.app.ui.Poster
import ai.mashhad.app.ui.PrimaryButton
import ai.mashhad.app.ui.SectionHead
import ai.mashhad.app.ui.theme.Cairo
import ai.mashhad.app.ui.theme.Fg
import ai.mashhad.app.ui.theme.Gold
import ai.mashhad.app.ui.theme.Heading
import ai.mashhad.app.ui.theme.Ink
import ai.mashhad.app.ui.theme.Line
import ai.mashhad.app.ui.theme.Muted
import ai.mashhad.app.ui.theme.Rose
import ai.mashhad.app.ui.theme.RoseSoft
import ai.mashhad.app.ui.theme.Surface1
import ai.mashhad.app.ui.theme.Surface2

@Composable
private fun BackBar(title: String, subtitle: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Surface2)
                .border(1.dp, Line, CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        trailing()
    }
}

@Composable
fun RechargeScreen(store: UserStore, site: SiteData, onBack: () -> Unit) {
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    val packs = site.packs
    val plans = site.plans

    LazyColumn(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 30.dp),
    ) {
        item {
            BackBar("متجر العملات", "رصيدك واشتراكك في مكان واحد", onBack) {
                CoinPill(store.coins)
            }
        }
        item {
            Box(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3A2A08), Surface1)))
                    .border(1.dp, Gold.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
            ) {
                Column {
                    Text("رصيدك الحالي", style = MaterialTheme.typography.bodySmall, color = Muted)
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFFFE08A), Gold))),
                            contentAlignment = Alignment.Center,
                        ) { Text("$", color = Color(0xFF3B2500), fontWeight = FontWeight.Black, fontSize = 15.sp) }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${store.coins}",
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Black,
                            fontSize = 34.sp,
                            color = Gold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("عملة", style = MaterialTheme.typography.bodySmall)
                    }
                    if (store.vipActive) {
                        Spacer(Modifier.height(8.dp))
                        Text("عضوية VIP مفعّلة ✓", color = Gold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        if (message != null) {
            item {
                Box(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0E2A1E))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(message.orEmpty(), color = Color(0xFF7CF0C0), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { SectionHead("باقات العملات") }
        if (site.settings.rechargeEnabled && packs.isNotEmpty()) {
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.height(((packs.size + 1) / 2 * 118).dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(packs) { pack ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Surface1)
                                .border(1.dp, Line, RoundedCornerShape(18.dp))
                                .clickable { pending = "coins:${pack.id}" }
                                .padding(14.dp),
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${pack.coins}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Gold,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("عملة", style = MaterialTheme.typography.bodySmall)
                                }
                                if (pack.bonus > 0) {
                                    Text(
                                        "+${pack.bonus} هدية",
                                        color = Color(0xFF7CF0C0),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(formatPrice(pack.price), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    "الشحن متوقف حاليًا.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
        item {
            GhostButton(
                "شاهد إعلانًا واحصل على ${site.settings.adReward} عملة",
                Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 10.dp)
                    .fillMaxWidth(),
            ) {
                store.addCoins(site.settings.adReward)
                message = "أُضيفت ${site.settings.adReward} عملة إلى رصيدك"
            }
        }
        if (site.settings.vipEnabled && plans.isNotEmpty()) {
            item { SectionHead("عضوية VIP") }
            items(plans) { plan ->
                Box(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (plan.best) Brush.horizontalGradient(listOf(Color(0xFF3A2A08), Surface1)) else Brush.linearGradient(listOf(Surface1, Surface1)),
                        )
                        .border(1.dp, Gold.copy(alpha = if (plan.best) 0.5f else 0.18f), RoundedCornerShape(20.dp))
                        .clickable { pending = "vip:${plan.id}" }
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Gold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(20.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(plan.label, style = MaterialTheme.typography.titleMedium)
                                if (plan.best) {
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        Modifier
                                            .clip(CircleShape)
                                            .background(Gold)
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                    ) {
                                        Text("الأفضل", color = Color(0xFF2A1B00), fontSize = 9.sp, fontFamily = Cairo, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(plan.note, style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        Text(formatPrice(plan.price), color = Gold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        item {
            Text(
                "المدفوعات غير مفعّلة بعد — هذه باقات تجريبية داخل التطبيق. سيُضاف مزوّد دفع قبل الإطلاق العام.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }

    val p = pending
    if (p != null) {
        val isCoins = p.startsWith("coins:")
        val id = p.substringAfter(':')
        val pack = packs.firstOrNull { it.id == id }
        val plan = plans.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { pending = null },
            containerColor = Surface2,
            title = { Text(if (isCoins) "تأكيد الشحن" else "تأكيد الاشتراك", color = Heading) },
            text = {
                Text(
                    if (isCoins && pack != null) {
                        "ستُضاف ${pack.coins + pack.bonus} عملة إلى رصيدك مقابل ${formatPrice(pack.price)}.\n\nهذه بيئة تجريبية بلا مزوّد دفع، لذا تُضاف العملات مباشرة."
                    } else if (plan != null) {
                        "ستُفعّل عضوية VIP لمدة ${plan.days} يومًا مقابل ${formatPrice(plan.price)}.\n\nهذه بيئة تجريبية بلا مزوّد دفع."
                    } else {
                        "عنصر غير متوفر"
                    },
                    color = Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (isCoins && pack != null) {
                        store.addCoins(pack.coins + pack.bonus)
                        message = "أُضيفت ${pack.coins + pack.bonus} عملة إلى رصيدك"
                    } else if (plan != null) {
                        store.activateVip(plan.days)
                        message = "تم تفعيل VIP لمدة ${plan.label}"
                    }
                    pending = null
                }) { Text("تأكيد", color = RoseSoft, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text("إلغاء", color = Muted) }
            },
        )
    }
}

@Composable
fun PaywallScreen(
    series: Series,
    episode: Episode,
    store: UserStore,
    onBack: () -> Unit,
    onUnlocked: () -> Unit,
    onVip: () -> Unit,
) {
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val nextEps = series.episodes().filter { it.n != episode.n }.take(6)

    Box(Modifier.fillMaxSize().statusBarsPadding()) {
        Poster(series, Modifier.fillMaxSize(), radius = 0)
        Box(Modifier.fillMaxSize().background(Ink.copy(alpha = 0.72f)))
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Surface2.copy(alpha = 0.7f))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Fg, modifier = Modifier.size(18.dp)) }
                Spacer(Modifier.weight(1f))
                Text("الحلقة ${episode.n}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                CoinPill(store.coins)
            }
            Spacer(Modifier.height(26.dp))
            Box(
                Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Lock, null, tint = Gold, modifier = Modifier.size(36.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                series.title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                episode.title,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.weight(1f))
            GlassCard(Modifier.fillMaxWidth(), radius = 24) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, null, tint = RoseSoft, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("المدة ${formatClock(episode.duration)}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.weight(1f))
                    Text("الحلقة ${episode.n} من ${series.episodeCount}", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (episode.locked) "هذه الحلقة مقفلة" else "الحلقة جاهزة للمشاهدة",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "افتحها مقابل ${episode.cost} عملة، أو فعّل VIP لمشاهدة كل الحلقات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error.orEmpty(), color = Color(0xFFFF8A8A), style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton("افتح بـ ${episode.cost} عملة", Modifier.fillMaxWidth()) {
                    if (store.unlockEpisode("${series.id}:${episode.n}", episode.cost)) {
                        error = null
                        onUnlocked()
                    } else {
                        error = "رصيدك ${store.coins} عملة — تحتاج ${episode.cost}. اشحن رصيدك أولًا."
                    }
                }
                Spacer(Modifier.height(8.dp))
                GoldButton("أو فعّل VIP بلا حدود", Modifier.fillMaxWidth(), onClick = onVip)
                Spacer(Modifier.height(8.dp))
                GhostButton("لاحقًا", Modifier.fillMaxWidth(), onClick = onBack)
            }
            Spacer(Modifier.height(16.dp))
            if (nextEps.isNotEmpty()) {
                Text("حلقات قادمة", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(nextEps) { ep ->
                        Column(
                            Modifier
                                .width(96.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Surface1.copy(alpha = 0.9f))
                                .border(1.dp, Line, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                        ) {
                            Text("الحلقة ${ep.n}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (ep.locked) "${ep.cost} عملة" else "مجانًا",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ep.locked) Gold else Color(0xFF7CF0C0),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
fun AccountScreen(
    store: UserStore,
    site: SiteData,
    onLibrary: () -> Unit,
    onRecharge: () -> Unit,
    onAdmin: () -> Unit,
) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 30.dp),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("حسابي", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                CoinPill(store.coins, onClick = onRecharge)
            }
        }
        item {
            GlassCard(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                radius = 24,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Rose, Color(0xFF7C4DFF)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "م",
                            color = Color.White,
                            fontFamily = Cairo,
                            fontWeight = FontWeight.Black,
                            fontSize = 26.sp,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ضيف مشهد", style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.width(5.dp))
                            Icon(Icons.Filled.CheckCircle, null, tint = Rose, modifier = Modifier.size(14.dp))
                        }
                        Text(
                            if (store.vipActive) "عضوية VIP مفعّلة" else "حساب محلي على هذا الجهاز",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (store.vipActive) Gold else Muted,
                        )
                    }
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(if (store.vipActive) Gold.copy(alpha = 0.2f) else Surface2)
                            .clickable(onClick = onRecharge)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            if (store.vipActive) "VIP" else "ترقية",
                            color = if (store.vipActive) Gold else RoseSoft,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Stat(store.coins.toString(), "عملة", Modifier.weight(1f)) { onRecharge() }
                    Stat(store.history.size.toString(), "مشاهدة", Modifier.weight(1f)) {}
                    Stat(store.favorites.size.toString(), "مفضلة", Modifier.weight(1f)) { onLibrary() }
                    Stat(site.series.size.toString(), "مسلسل", Modifier.weight(1f)) {}
                }
            }
        }
        item {
            Row(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF3A2A08), Surface2)))
                        .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onRecharge)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("بطاقة VIP", style = MaterialTheme.typography.titleSmall, color = Gold)
                        Text("كل الحلقات بلا قيود", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        item { SectionHead("أقسامي") }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuRow("مكتبتي الدرامية", "المفضلة وسجل المشاهدة") { onLibrary() }
                MenuRow("متجر العملات والعضوية", "الرصيد، الباقات، VIP") { onRecharge() }
                MenuRow("لوحة التحكم", "لإدارة المحتوى والحلقات") { onAdmin() }
            }
        }
        item {
            Spacer(Modifier.height(22.dp))
            Text(
                "مشهد · إصدار ${ai.mashhad.app.BuildConfig.VERSION_NAME}\nالبيانات محفوظة على هذا الجهاز، وليست حسابًا سحابيًا.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Surface2)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Heading)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun MenuRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Muted)
    }
}

@Composable
fun LibraryScreen(
    site: SiteData,
    store: UserStore,
    onOpen: (String) -> Unit,
    onPlay: (Series, Episode) -> Unit,
    onExplore: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val favs = site.series.filter { it.id in store.favorites }
    val history = store.continueWatching().mapNotNull { h ->
        site.series.firstOrNull { it.id == h.id }?.let { it to h }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("مكتبتي الدرامية", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "لحظاتك الرومانسية والمشوقة محفوظة هنا",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Row(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip("متابعاتي (${favs.size})", selected = tab == 0) { tab = 0 }
            FilterChip("سجل المشاهدة (${history.size})", selected = tab == 1) { tab = 1 }
        }
        Spacer(Modifier.height(12.dp))
        when {
            tab == 0 && favs.isEmpty() -> EmptyLibrary("لا مسلسلات في مفضلتك بعد", "أضف مسلسلًا من صفحته ليظهر هنا", onExplore)
            tab == 1 && history.isEmpty() -> EmptyLibrary("لم تشاهد شيئًا بعد", "ابدأ من الرئيسية أو استكشف الجديد", onExplore)
            tab == 0 -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(favs) { s ->
                    Column(Modifier.clickable { onOpen(s.id) }) {
                        Poster(s, Modifier.height(210.dp).fillMaxWidth(), radius = 18)
                        Spacer(Modifier.height(5.dp))
                        Text(s.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${s.episodeCount} حلقة", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(history) { (series, entry) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Line, RoundedCornerShape(16.dp))
                            .clickable {
                                series.episodes().firstOrNull { it.n == entry.ep }?.let { onPlay(series, it) }
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Poster(series, Modifier.size(58.dp, 78.dp), radius = 10)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(series.title, style = MaterialTheme.typography.titleMedium)
                            Text("الحلقة ${entry.ep}", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f)),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(entry.progress.coerceIn(0.03f, 1f))
                                        .height(3.dp)
                                        .background(Brush.horizontalGradient(listOf(Rose, RoseSoft))),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.PlayArrow, null, tint = RoseSoft, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibrary(title: String, body: String, onExplore: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Filled.Star, null, tint = Gold.copy(alpha = 0.7f), modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = Muted)
        Spacer(Modifier.height(16.dp))
        PrimaryButton("استكشف المسلسلات", Modifier.width(200.dp), onClick = onExplore)
    }
}
