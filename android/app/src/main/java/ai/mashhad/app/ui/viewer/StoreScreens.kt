package ai.mashhad.app.ui.viewer

import android.content.Intent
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.data.CoinPack
import ai.mashhad.app.data.Episode
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.SiteData
import ai.mashhad.app.data.UserStore
import ai.mashhad.app.data.VipPlan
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Heading)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        trailing()
    }
}

/* -------------------------------------------------------------- المتجر */

@Composable
fun RechargeScreen(store: UserStore, site: SiteData, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings = site.settings
    val plans = site.plans
    val featured = plans.firstOrNull { it.best } ?: plans.firstOrNull()
    val others = plans.filter { it.id != featured?.id }
    val packs = site.packs
    var buyPack by remember { mutableStateOf<CoinPack?>(null) }
    var buyPlan by remember { mutableStateOf<VipPlan?>(null) }
    val vipDaysLeft = ((store.vipUntil - System.currentTimeMillis()) / 86_400_000L).toInt()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 30.dp),
    ) {
        item { BackBar("المتجر", "رصيدك وعضويتك في مكان واحد", onBack) { CoinPill(store.coins) } }

        item {
            Box(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3A2410), Color(0xFF1C1220))))
                    .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(54.dp).clip(CircleShape).background(Gold.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("◉", color = Gold, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("رصيدك الحالي", color = Color(0xFFE9D6A2), fontSize = 11.sp, fontFamily = Cairo)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "${store.coins}",
                                color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black, fontFamily = Cairo,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("عملة", color = Color(0xFFE9D6A2), fontSize = 11.sp, fontFamily = Cairo)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(if (store.vipActive) Gold.copy(alpha = 0.2f) else Surface2)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Bolt, null, tint = if (store.vipActive) Gold else Muted, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (store.vipActive) "VIP مفعّل" else "زائر",
                                color = if (store.vipActive) Gold else Muted, fontSize = 10.sp,
                                fontWeight = FontWeight.Bold, fontFamily = Cairo,
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            if (store.vipActive) "باقي $vipDaysLeft يوم" else "بلا عضوية",
                            color = Color(0xFFE9D6A2), fontSize = 10.sp, fontFamily = Cairo,
                        )
                    }
                }
            }
        }

        item {
            Row(
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Rose.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) { Text("🎁", fontSize = 16.sp) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("مكافأة الحضور اليومية", color = Fg, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Cairo)
                    Text(
                        "+${settings.dailyReward} عملة مرة كل يوم",
                        color = Muted, fontSize = 11.sp, fontFamily = Cairo,
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (store.canClaimDaily()) {
                    GoldButton("استلم", Modifier.width(92.dp), onClick = { store.claimDaily(settings.dailyReward) })
                } else {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Surface2)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                    ) {
                        Text("تم اليوم ✓", color = Muted, fontSize = 11.sp, fontFamily = Cairo)
                    }
                }
            }
        }

        if (settings.vipEnabled && featured != null) {
            item {
                Box(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF4A3208), Color(0xFF2A1E07))))
                        .border(1.dp, Gold.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                        .padding(18.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("عضوية VIP", color = Gold, fontWeight = FontWeight.Black, fontSize = 18.sp, fontFamily = Cairo)
                            Spacer(Modifier.width(8.dp))
                            Box(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Gold.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text("الأفضل قيمة", color = Gold, fontSize = 9.sp, fontFamily = Cairo)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        listOf("فتح كل الحلقات فورًا", "بلا انتظار ولا أقفال", "تصفح سريع بلا إعلانات").forEach { line ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                Icon(Icons.Filled.CheckCircle, null, tint = Gold, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(line, color = Color(0xFFF0E2BE), fontSize = 11.sp, fontFamily = Cairo)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${featured.label} · ${featured.days} يوم", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = Cairo)
                                Text(formatPrice(featured.price), color = Gold, fontWeight = FontWeight.Black, fontSize = 18.sp, fontFamily = Cairo)
                            }
                            Spacer(Modifier.width(10.dp))
                            GoldButton(
                                if (store.vipActive) "مدّد العضوية" else "فعّل VIP",
                                Modifier.width(130.dp),
                            ) { buyPlan = featured }
                        }
                    }
                }
            }
        }

        if (others.isNotEmpty()) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    others.forEach { plan ->
                        Row(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Surface1)
                                .border(1.dp, Line, RoundedCornerShape(18.dp))
                                .clickable { buyPlan = plan }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(plan.label, color = Fg, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = Cairo)
                                Text("${plan.days} يوم", color = Muted, fontSize = 10.sp, fontFamily = Cairo)
                            }
                            Text(formatPrice(plan.price), color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = Cairo)
                        }
                    }
                }
            }
        }

        if (settings.rechargeEnabled && packs.isNotEmpty()) {
            item { SectionHead("باقات العملات") }
            items(packs.chunked(2)) { row ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { pack ->
                        val popular = pack.bonus == packs.maxOf { it.bonus } && pack.bonus > 0
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (popular) Color(0xFF2A1E07) else Surface1)
                                .border(1.dp, if (popular) Gold.copy(alpha = 0.5f) else Line, RoundedCornerShape(20.dp))
                                .clickable { buyPack = pack }
                                .padding(14.dp),
                        ) {
                            Column {
                                Text("${pack.coins}", color = if (popular) Gold else Fg, fontSize = 22.sp, fontWeight = FontWeight.Black, fontFamily = Cairo)
                                Text("عملة", color = Muted, fontSize = 10.sp, fontFamily = Cairo)
                                if (pack.bonus > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("+${pack.bonus} هدية", color = RoseSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(formatPrice(pack.price), color = Fg, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
                            }
                            if (popular) {
                                Box(
                                    Modifier
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(Gold)
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text("الأكثر طلبًا", color = Color(0xFF2A1E07), fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = Cairo)
                                }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item { SectionHead("طرق أخرى") }
        item {
            Row(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .clickable {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "جرّب مشهد دراما — مسلسلات قصيرة في جيبك")
                        }
                        context.startActivity(Intent.createChooser(send, "ادعُ صديقًا"))
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("👥", fontSize = 16.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("ادعُ صديقًا إلى مشهد", color = Fg, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Cairo)
                    Text("شارك التطبيق عبر أي تطبيق على جهازك", color = Muted, fontSize = 11.sp, fontFamily = Cairo)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Muted)
            }
        }
        item {
            Row(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface1.copy(alpha = 0.6f))
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("📺", fontSize = 16.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("إعلانات مكافأة", color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Cairo)
                    Text("غير مفعّلة — تحتاج مزوّد إعلانات (AdMob) ولم يُضف بعد", color = Muted, fontSize = 10.sp, fontFamily = Cairo)
                }
            }
        }

        item {
            Column(Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("مدى", "Visa", "STC Pay").forEach { m ->
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Surface1)
                                .border(1.dp, Line, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(m, color = Muted, fontSize = 10.sp, fontFamily = Cairo)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "المدفوعات غير مفعّلة في هذا الإصدار: الشراء هنا شحن تجريبي على هذا الجهاز فقط.",
                    color = Muted, fontSize = 10.sp, lineHeight = 16.sp, fontFamily = Cairo,
                )
            }
        }
    }

    buyPack?.let { pack ->
        AlertDialog(
            onDismissRequest = { buyPack = null },
            title = { Text("${pack.coins} عملة", color = Heading, fontFamily = Cairo) },
            text = {
                Text(
                    "${formatPrice(pack.price)} — شحن تجريبي يضيف ${pack.coins + pack.bonus} عملة إلى رصيدك على هذا الجهاز.",
                    color = Muted, fontFamily = Cairo, fontSize = 12.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.addCoins(pack.coins + pack.bonus)
                    buyPack = null
                }) { Text("أضف الرصيد", color = Rose) }
            },
            dismissButton = { TextButton(onClick = { buyPack = null }) { Text("إلغاء", color = Muted) } },
        )
    }

    buyPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { buyPlan = null },
            title = { Text("عضوية VIP · ${plan.days} يوم", color = Heading, fontFamily = Cairo) },
            text = {
                Text(
                    "تفعيل تجريبي على هذا الجهاز. المدفوعات غير مفعّلة بعد.",
                    color = Muted, fontFamily = Cairo, fontSize = 12.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.activateVip(plan.days)
                    buyPlan = null
                }) { Text("فعّل الآن", color = Gold) }
            },
            dismissButton = { TextButton(onClick = { buyPlan = null }) { Text("إلغاء", color = Muted) } },
        )
    }
}

/* ------------------------------------------------------------- الحاجز */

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
        Box(Modifier.fillMaxSize().background(Ink.copy(alpha = 0.78f)))
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Ink.copy(alpha = 0.9f)))),
        )
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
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
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text("الحلقة ${episode.n} من ${series.episodeCount}", color = Color.White, fontSize = 10.sp, fontFamily = Cairo)
                }
                Spacer(Modifier.width(8.dp))
                CoinPill(store.coins)
            }
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Gold.copy(alpha = 0.35f), CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Lock, null, tint = Gold, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(
                series.title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontFamily = Cairo,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "الحلقة ${episode.n}: ${episode.title}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                fontFamily = Cairo,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            if (series.tagline.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    series.tagline,
                    color = Muted,
                    fontSize = 11.sp,
                    fontFamily = Cairo,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            Spacer(Modifier.weight(1f))
            GlassCard(Modifier.fillMaxWidth(), radius = 24) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.PlayArrow, null, tint = RoseSoft, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("المدة ${formatClock(episode.duration)}", style = MaterialTheme.typography.bodySmall, fontFamily = Cairo)
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Surface2)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text("${store.coins} عملة", color = Gold, fontSize = 10.sp, fontFamily = Cairo)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (episode.locked) "تابع بقية القصة الآن" else "الحلقة جاهزة للمشاهدة",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = Cairo,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "افتحها مقابل ${episode.cost} عملة، أو فعّل VIP لمشاهدة كل الحلقات بلا أقفال.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    fontFamily = Cairo,
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error.orEmpty(), color = Color(0xFFFF8A8A), style = MaterialTheme.typography.bodySmall, fontFamily = Cairo)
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
            Spacer(Modifier.height(14.dp))
            if (nextEps.isNotEmpty()) {
                Text("حلقات أخرى", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.8f), fontFamily = Cairo)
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
                            Text("الحلقة ${ep.n}", style = MaterialTheme.typography.titleSmall, fontFamily = Cairo)
                            Text(
                                if (ep.locked) "${ep.cost} عملة" else "مجانًا",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ep.locked) Gold else Color(0xFF7CF0C0),
                                fontFamily = Cairo,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

/* -------------------------------------------------------------- حسابي */

@Composable
fun AccountScreen(
    store: UserStore,
    site: SiteData,
    onLibrary: () -> Unit,
    onRecharge: () -> Unit,
    onAdmin: () -> Unit,
    isAdmin: Boolean = false,
    accountEmail: String? = null,
    cloudCoins: Int? = null,
    bonusGranted: Int? = null,
    profileIssue: String? = null,
    onSignIn: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onRetryProfile: () -> Unit = {},
) {
    var confirmClear by remember { mutableStateOf(false) }
    val watched = store.history.size
    val opened = store.unlocked.size
    val level = 1 + (watched + store.favorites.size + opened) / 5
    val levelProgress = ((watched + store.favorites.size + opened) % 5) / 5f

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
            Row(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2A1330), Color(0xFF170F1E))))
                    .border(1.dp, Line, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Rose, Color(0xFF7C4DFF))))
                        .border(2.dp, Gold.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("م", color = Color.White, fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 26.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("ضيف مشهد", style = MaterialTheme.typography.headlineSmall, color = Heading)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Filled.CheckCircle, null, tint = Rose, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        "مستوى $level · حساب محلي على هذا الجهاز",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Surface2),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(levelProgress.coerceIn(0.05f, 1f))
                                .height(4.dp)
                                .background(Brush.horizontalGradient(listOf(Rose, Gold))),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${5 - ((watched + store.favorites.size + opened) % 5)} نشاط للمستوى ${level + 1}",
                        color = Muted, fontSize = 9.sp, fontFamily = Cairo,
                    )
                }
                Spacer(Modifier.width(8.dp))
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
        }
        item {
            Row(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Stat("$watched", "مشاهدة", Modifier.weight(1f)) { onLibrary() }
                Stat("${store.favorites.size}", "مفضلة", Modifier.weight(1f)) { onLibrary() }
                Stat("$opened", "حلقة مفتوحة", Modifier.weight(1f)) { onLibrary() }
            }
        }
        item { SectionHead("المحفظة") }
        item {
            Box(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3A2410), Color(0xFF1C1220))))
                    .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                    .padding(16.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("الرصيد المتاح", color = Color(0xFFE9D6A2), fontSize = 11.sp, fontFamily = Cairo)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("${store.coins}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black, fontFamily = Cairo)
                                Spacer(Modifier.width(4.dp))
                                Text("عملة", color = Color(0xFFE9D6A2), fontSize = 11.sp, fontFamily = Cairo)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                if (store.vipActive) "VIP مفعّل" else "بلا عضوية",
                                color = if (store.vipActive) Gold else Muted,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo,
                            )
                            Text(
                                if (store.vipActive)
                                    "باقي ${((store.vipUntil - System.currentTimeMillis()) / 86_400_000L).toInt()} يوم"
                                else "افتح كل الحلقات",
                                color = Muted, fontSize = 10.sp, fontFamily = Cairo,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GoldButton("اشحن الرصيد", Modifier.fillMaxWidth(), onClick = onRecharge)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WalletFact(if (store.canClaimDaily()) "متاحة" else "تم اليوم", "مكافأة الحضور", Modifier.weight(1f))
                        WalletFact("$opened", "حلقات مفتوحة دائمًا", Modifier.weight(1f))
                        WalletFact("${store.favorites.size}", "في المفضلة", Modifier.weight(1f))
                    }
                }
            }
        }
        item { SectionHead("التفضيلات") }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface1)
                        .border(1.dp, Line, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("التشغيل التلقائي للحلقة التالية", style = MaterialTheme.typography.titleSmall)
                        Text("ينتقل تلقائيًا عند نهاية كل حلقة", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    Switch(
                        checked = store.autoNext,
                        onCheckedChange = { store.setAutoNextEnabled(it) },
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface1)
                        .border(1.dp, Line, RoundedCornerShape(16.dp))
                        .clickable { confirmClear = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("مسح سجل المشاهدة", style = MaterialTheme.typography.titleSmall)
                        Text("يبقى الرصيد والحلقات المفتوحة كما هي", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Muted)
                }
            }
        }
        item { SectionHead("الحساب والخدمات") }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MenuRow("مكتبتي الدرامية", "المفضلة وسجل المشاهدة") { onLibrary() }
                MenuRow("متجر العملات والعضوية", "الرصيد، الباقات، VIP") { onRecharge() }
                if (isAdmin) {
                    MenuRow("لوحة التحكم", "لإدارة المحتوى والحلقات") { onAdmin() }
                }

                if (accountEmail != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Rose.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Rose.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Check, null, tint = RoseSoft, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("الحساب السحابي", style = MaterialTheme.typography.titleSmall, color = Heading)
                            Text(accountEmail, style = MaterialTheme.typography.labelSmall, color = Fg)
                            Text(
                                when {
                                    cloudCoins != null -> "رصيد الحساب على الخادم: $cloudCoins عملة"
                                    profileIssue != null -> profileIssue
                                    else -> "جارٍ قراءة بيانات الحساب…"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cloudCoins != null) Muted else RoseSoft,
                            )
                            if (cloudCoins == null) {
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier
                                        .clip(CircleShape)
                                        .background(Surface2)
                                        .clickable(onClick = onRetryProfile)
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) { Text("إعادة المحاولة", color = RoseSoft, fontSize = 10.sp, fontFamily = Cairo) }
                            }
                            if (bonusGranted != null) {
                                Text(
                                    "مُنحت مكافأة الترحيب: $bonusGranted عملة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Gold,
                                )
                            }
                        }
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Surface2)
                                .clickable(onClick = onSignOut)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) { Text("خروج", color = RoseSoft, fontSize = 10.sp, fontFamily = Cairo) }
                    }
                    Text(
                        "رصيد الجهاز ومحفظة الحساب السحابي منفصلان حاليًا؛ الحلقات المفتوحة والمفضلة تبقى على هذا الجهاز.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                } else {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1.copy(alpha = 0.55f))
                            .border(1.dp, Line, RoundedCornerShape(16.dp))
                            .clickable(onClick = onSignIn)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("تسجيل الدخول السحابي", style = MaterialTheme.typography.titleSmall, color = Fg)
                            Text(
                                "لمتابعة تقدمك على كل أجهزتك",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Rose.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) { Text("دخول", color = RoseSoft, fontSize = 9.sp, fontFamily = Cairo) }
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Muted)
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(18.dp))
            Text(
                "مشهد · إصدار ${ai.mashhad.app.BuildConfig.VERSION_NAME}\n${site.series.size} مسلسل في الكتالوج · الحلقات المفتوحة والمفضلة تُحفظ على هذا الجهاز فقط.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("مسح سجل المشاهدة؟", color = Heading, fontFamily = Cairo) },
            text = {
                Text(
                    "سيُحذف سجل المشاهدة والتقدّم المحفوظ لمتابعة الحلقات. المفضلة والحلقات المفتوحة لا تتأثر.",
                    color = Muted, fontFamily = Cairo, fontSize = 12.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    store.clearHistory()
                    confirmClear = false
                }) { Text("امسح", color = Rose) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("إلغاء", color = Muted) }
            },
        )
    }
}

@Composable
private fun WalletFact(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(value, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
        Text(label, color = Muted, fontSize = 8.sp, fontFamily = Cairo)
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
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val favs = site.series.filter { it.id in store.favorites }
    val history = store.continueWatching().mapNotNull { h ->
        site.series.firstOrNull { it.id == h.id }?.let { it to h }
    }
    val opened = store.unlocked.mapNotNull { key ->
        val parts = key.split(":")
        if (parts.size != 2) return@mapNotNull null
        val n = parts[1].toIntOrNull() ?: return@mapNotNull null
        val s = site.series.firstOrNull { it.id == parts[0] } ?: return@mapNotNull null
        val ep = s.episodes().firstOrNull { it.n == n } ?: return@mapNotNull null
        s to ep
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(
            Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2A1330), Color(0xFF140E19))))
                .border(1.dp, Line, RoundedCornerShape(24.dp))
                .padding(16.dp),
        ) {
            Text("مكتبتي الدرامية", style = MaterialTheme.typography.headlineLarge, color = Heading)
            Text(
                "تابعي من حيث توقفتِ، واحفظي ما تحبين",
                style = MaterialTheme.typography.bodySmall, color = Muted,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(10.dp),
                ) {
                    Text("${history.size} مسلسل", color = Fg, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Cairo)
                    Text("قيد المتابعة النشطة", color = Muted, fontSize = 9.sp, fontFamily = Cairo)
                }
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Gold.copy(alpha = 0.12f))
                        .padding(10.dp),
                ) {
                    Text("${opened.size} حلقة", color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Cairo)
                    Text("مفتوحة بملكيتك دائمًا", color = Muted, fontSize = 9.sp, fontFamily = Cairo)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { FilterChip("تابع المشاهدة (${history.size})", selected = tab == 0) { tab = 0 } }
            item { FilterChip("المفضلة (${favs.size})", selected = tab == 1) { tab = 1 } }
            item { FilterChip("الحلقات المفتوحة (${opened.size})", selected = tab == 2) { tab = 2 } }
        }
        Spacer(Modifier.height(10.dp))

        when {
            tab == 0 && history.isEmpty() ->
                EmptyLibrary("لم تشاهد شيئًا بعد", "ابدأ من الرئيسية أو استكشف الجديد", onExplore)

            tab == 1 && favs.isEmpty() ->
                EmptyLibrary("لا مسلسلات في مفضلتك بعد", "أضف مسلسلًا من صفحته ليظهر هنا", onExplore)

            tab == 2 && opened.isEmpty() ->
                EmptyLibrary("لا حلقات مفتوحة بعد", "الحلقات التي تفتحها بالعملات تبقى لك هنا", onExplore)

            tab == 1 -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(favs) { s ->
                    Column(Modifier.clickable { onOpen(s.id) }) {
                        Poster(s, Modifier.height(150.dp).fillMaxWidth(), radius = 14)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            s.title, style = MaterialTheme.typography.titleSmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Text("${s.episodeCount} حلقة", color = Muted, fontSize = 9.sp, fontFamily = Cairo)
                    }
                }
            }

            tab == 2 -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF3A2A08), Color(0xFF221708))))
                            .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Gold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("الحلقات المفتوحة ملكك دائمًا", color = Gold, fontWeight = FontWeight.Black, fontSize = 13.sp, fontFamily = Cairo)
                            Text("أعيدي مشاهدتها في أي وقت بلا خصم عملات", color = Muted, fontSize = 10.sp, fontFamily = Cairo)
                        }
                    }
                }
                items(opened) { (s, ep) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Surface1)
                            .border(1.dp, Line, RoundedCornerShape(16.dp))
                            .clickable { onPlay(s, ep) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Poster(s, Modifier.size(52.dp, 70.dp), radius = 10)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("الحلقة ${ep.n}: ${ep.title}", color = Muted, fontSize = 10.sp, fontFamily = Cairo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Filled.PlayArrow, null, tint = Gold, modifier = Modifier.size(22.dp))
                    }
                }
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text("أكملي من حيث وقفتِ", style = MaterialTheme.typography.titleMedium, color = Heading)
                }
                items(history) { (series, entry) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Surface1)
                            .border(1.dp, Line, RoundedCornerShape(18.dp))
                            .clickable { onOpen(series.id) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Poster(series, Modifier.size(66.dp, 92.dp), radius = 12)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(series.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "الحلقة ${entry.ep} من ${series.episodeCount} · شوهد ${(entry.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall, color = Muted,
                            )
                            Spacer(Modifier.height(6.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f)),
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(entry.progress.coerceIn(0.03f, 1f))
                                        .height(4.dp)
                                        .background(Brush.horizontalGradient(listOf(Rose, Gold))),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Rose.copy(alpha = 0.9f))
                                .clickable {
                                    series.episodes().firstOrNull { it.n == entry.ep }?.let { onPlay(series, it) }
                                }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            Text("أكملي", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
                        }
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
        Text(title, style = MaterialTheme.typography.headlineSmall, color = Heading)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = Muted)
        Spacer(Modifier.height(16.dp))
        PrimaryButton("استكشف المسلسلات", Modifier.width(200.dp), onClick = onExplore)
    }
}

