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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.data.Episode
import ai.mashhad.app.data.HistoryEntry
import ai.mashhad.app.data.Series
import ai.mashhad.app.data.SiteData
import ai.mashhad.app.data.UserStore
import ai.mashhad.app.data.episodes
import ai.mashhad.app.data.formatViews
import ai.mashhad.app.ui.CoinPill
import ai.mashhad.app.ui.FilterChip
import ai.mashhad.app.ui.GhostButton
import ai.mashhad.app.ui.GoldButton
import ai.mashhad.app.ui.Poster
import ai.mashhad.app.ui.PrimaryButton
import ai.mashhad.app.ui.SectionHead
import ai.mashhad.app.ui.VipChip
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
fun BrandHeader(
    coin: Int,
    vip: Boolean,
    onRecharge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Rose, Color(0xFF8E1B3E)))),
            contentAlignment = Alignment.Center,
        ) {
            Text("م", fontFamily = Cairo, fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Heading, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)) {
                        append("مشهد")
                    }
                    withStyle(SpanStyle(color = Rose, fontWeight = FontWeight.Black, fontSize = 11.sp)) {
                        append(" دراما")
                    }
                },
                fontFamily = Cairo,
            )
            Text("دراما قصيرة في جيبك", fontSize = 9.sp, color = Muted, fontFamily = Cairo)
        }
        Spacer(Modifier.weight(1f))
        CoinPill(coin, onClick = onRecharge)
        Spacer(Modifier.width(6.dp))
        VipChip(active = vip, onClick = onRecharge)
    }
}

@Composable
private fun Hero(
    series: Series,
    resume: HistoryEntry?,
    onWatch: () -> Unit,
    onFavorite: () -> Unit,
    isFavorite: Boolean,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(430.dp)
            .clip(RoundedCornerShape(26.dp)),
    ) {
        Poster(series, Modifier.fillMaxSize(), radius = 26, big = true)
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        0.72f to Ink.copy(alpha = 0.75f),
                        1f to Ink,
                    ),
                ),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Star, null, tint = Gold, modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        String.format("%.1f", series.rating),
                        color = Color.White, fontSize = 10.sp, fontFamily = Cairo, fontWeight = FontWeight.Bold,
                    )
                }
                if (series.hot) {
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(Rose)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Whatshot, null, tint = Color.White, modifier = Modifier.size(11.dp))
                        Text("الأكثر مشاهدة", color = Color.White, fontSize = 10.sp, fontFamily = Cairo, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                series.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 2,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(
                    text = if (resume != null) "أكمل الحلقة ${resume.ep}" else "شاهد الآن",
                    modifier = Modifier.weight(1f),
                    onClick = onWatch,
                )
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface2.copy(alpha = 0.9f))
                        .border(1.dp, Line, RoundedCornerShape(16.dp))
                        .clickable(onClick = onFavorite),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (isFavorite) "♥" else "♡",
                        color = if (isFavorite) Rose else Fg,
                        fontSize = 20.sp,
                    )
                }
            }
            if (resume != null) {
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(resume.progress.coerceIn(0.02f, 1f))
                            .height(2.dp)
                            .background(Brush.horizontalGradient(listOf(Rose, RoseSoft))),
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    site: SiteData,
    store: UserStore,
    onOpenSeries: (String) -> Unit,
    onPlay: (Series, Episode) -> Unit,
    onExplore: () -> Unit,
    onRecharge: () -> Unit,
    onSearch: () -> Unit,
) {
    val featured = site.series.firstOrNull { it.id == site.settings.featuredId } ?: site.series.firstOrNull()
    val resume = featured?.let { store.lastWatched(it.id) }
    val lastEntry = featured?.episodes()?.firstOrNull { it.n == (resume?.ep ?: 1) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item { BrandHeader(store.coins, store.vipActive, onRecharge, Modifier.statusBarsPadding()) }
        if (site.settings.announcement.isNotBlank()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Rose.copy(alpha = 0.13f))
                        .border(1.dp, Rose.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(site.settings.announcement, color = RoseSoft, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        val liveAnnouncement = site.announcement?.takeIf { it.active && it.title.isNotBlank() }
        if (liveAnnouncement != null) {
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Rose.copy(alpha = 0.13f))
                        .border(1.dp, Rose.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(liveAnnouncement.title, color = RoseSoft, style = MaterialTheme.typography.titleSmall)
                    if (liveAnnouncement.body.isNotBlank()) {
                        Text(liveAnnouncement.body, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (featured != null && lastEntry != null) {
            item {
                Hero(
                    series = featured,
                    resume = resume,
                    onWatch = { onPlay(featured, lastEntry) },
                    isFavorite = featured.id in store.favorites,
                    onFavorite = { store.toggleFavorite(featured.id) },
                )
            }
        }

        val continueList = store.continueWatching().mapNotNull { h ->
            site.series.firstOrNull { it.id == h.id }?.let { it to h }
        }
        if (continueList.isNotEmpty()) {
            item { SectionHead("متابعة المشاهدة", "كل المسلسلات") { onExplore() } }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(continueList) { (series, entry) ->
                        Column(
                            Modifier
                                .width(168.dp)
                                .clickable { onOpenSeries(series.id) },
                        ) {
                            Box(Modifier.height(96.dp).fillMaxWidth()) {
                                Poster(series, Modifier.fillMaxSize(), radius = 14)
                                Box(
                                    Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        "الحلقة ${entry.ep}",
                                        color = Color.White, fontSize = 9.sp, fontFamily = Cairo,
                                    )
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        val hot = site.series.filter { it.hot }.ifEmpty { site.series }.take(10)
        item { SectionHead("الأكثر مشاهدة", "استكشف المزيد") { onExplore() } }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(hot.size) { index ->
                    val series = hot[index]
                    Column(
                        Modifier
                            .width(132.dp)
                            .clickable { onOpenSeries(series.id) },
                    ) {
                        Poster(series, Modifier.height(186.dp).fillMaxWidth(), radius = 16, showRank = index + 1)
                        Spacer(Modifier.height(6.dp))
                        Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${series.episodeCount} حلقة · ${formatViews(series.views)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        item { SectionHead("جديد هذا الأسبوع") }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(site.series.take(10)) { series ->
                    Column(
                        Modifier
                            .width(120.dp)
                            .clickable { onOpenSeries(series.id) },
                    ) {
                        Poster(series, Modifier.height(168.dp).fillMaxWidth(), radius = 16)
                        Spacer(Modifier.height(6.dp))
                        Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF3A0D28), Surface1)))
                    .border(1.dp, Gold.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onRecharge)
                    .padding(16.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("افتح كل الحلقات ببطاقة VIP", style = MaterialTheme.typography.titleMedium, color = Gold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "حصريًا: حلقات كاملة قبل الجميع، بلا إعلانات، وبلا انتظار.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
            }
        }
    }
}

@Composable
fun SeriesScreen(
    series: Series,
    store: UserStore,
    onBack: () -> Unit,
    onPlay: (Episode) -> Unit,
    onVip: () -> Unit,
    onRecharge: () -> Unit,
) {
    val eps = series.episodes()
    var expanded by rememberSaveable { mutableStateOf(false) }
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
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleIcon(Icons.AutoMirrored.Filled.ArrowBack) { onBack() }
                Spacer(Modifier.weight(1f))
                CoinPill(store.coins, onClick = onRecharge)
                Spacer(Modifier.width(8.dp))
                CircleIcon(Icons.Filled.Share) {}
            }
        }
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(340.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                Poster(series, Modifier.fillMaxSize(), radius = 24, big = true)
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(0.4f to Color.Transparent, 1f to Ink.copy(alpha = 0.9f)),
                        ),
                )
            }
        }
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(series.title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.weight(1f))
                    if (series.isNew) {
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Rose)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) { Text("جديد", color = Color.White, fontSize = 10.sp, fontFamily = Cairo, fontWeight = FontWeight.Bold) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = Gold, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(String.format("%.1f", series.rating), style = MaterialTheme.typography.bodyMedium, color = Fg)
                        Text(" (${formatViews(series.views)})", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("${series.episodeCount} حلقة", style = MaterialTheme.typography.bodySmall)
                    Text("${series.year}", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    series.genres.take(3).forEach { FilterChip(it, selected = false) {} }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    series.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                    maxLines = if (expanded) 20 else 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (series.synopsis.length > 90) {
                    Text(
                        if (expanded) "أقل" else "المزيد",
                        color = RoseSoft,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable { expanded = !expanded },
                    )
                }
                if (series.cast.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "البطولة: ${series.cast.joinToString("، ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = if (store.lastWatched(series.id) == null) "ابدأ المشاهدة" else "أكمل الحلقة ${store.lastWatched(series.id)?.ep}",
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val n = store.lastWatched(series.id)?.ep ?: 1
                    eps.firstOrNull { it.n == n }?.let(onPlay)
                }
                Spacer(Modifier.height(18.dp))
                Text("الحلقات (${series.episodeCount})", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(10.dp))
                EpisodeGrid(
                    eps = eps,
                    unlockedCheck = { n -> n <= series.freeEpisodes || store.isUnlocked(series.id, n) || store.vipActive },
                    onPlay = onPlay,
                )
                Spacer(Modifier.height(20.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF2A1E07), Surface1)))
                        .border(1.dp, Gold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(16.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("بطاقة VIP الذهبية", style = MaterialTheme.typography.titleMedium, color = Gold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "افتح ${series.episodeCount} حلقة كاملة، مشاهدة بلا قيود، وتحميل للمشاهدة دون اتصال.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Spacer(Modifier.height(12.dp))
                        GoldButton("اعرض الخطط", Modifier.fillMaxWidth(), onClick = onVip)
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Surface2)
            .border(1.dp, Line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = Fg, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun EpisodeGrid(eps: List<Episode>, unlockedCheck: (Int) -> Boolean, onPlay: (Episode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        eps.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { ep ->
                    val open = unlockedCheck(ep.n)
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (open) Surface1 else Color(0xFF1A1208))
                            .border(
                                1.dp,
                                if (open) Line else Gold.copy(alpha = 0.25f),
                                RoundedCornerShape(12.dp),
                            )
                            .clickable { onPlay(ep) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (open) {
                                Text("${ep.n}", color = Fg, fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${ep.duration}ث", color = Muted, fontFamily = Cairo, fontSize = 9.sp)
                            } else {
                                Icon(Icons.Filled.Lock, null, tint = Gold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.height(3.dp))
                                Text("${ep.cost}", color = Gold, fontFamily = Cairo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun ExploreScreen(
    series: List<Series>,
    onOpen: (String) -> Unit,
    onSearch: () -> Unit,
    coin: Int,
    vip: Boolean,
    onRecharge: () -> Unit,
) {
    val genres = remember(series) { listOf("الكل") + series.flatMap { it.genres }.distinct().take(8) }
    var genre by rememberSaveable { mutableStateOf("الكل") }
    val filtered = remember(genre) {
        if (genre == "الكل") series else series.filter { genre in it.genres }
    }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        BrandHeader(coin, vip, onRecharge)
        SearchBarPlaceholder(onSearch)
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(genres) { g ->
                FilterChip(g, selected = g == genre) { genre = g }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(filtered) { s ->
                Column(Modifier.clickable { onOpen(s.id) }) {
                    Poster(s, Modifier.height(210.dp).fillMaxWidth(), radius = 18)
                    Spacer(Modifier.height(6.dp))
                    Text(s.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${s.genres.firstOrNull() ?: "دراما"} · ${s.episodeCount} حلقة",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBarPlaceholder(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, tint = Muted, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("ابحث عن مسلسل، ممثل، أو نوع درامي…", color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SearchScreen(
    series: List<Series>,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val results = remember(query, series) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else series.filter { s ->
            s.title.contains(q, true) || s.tagline.contains(q, true) || s.synopsis.contains(q, true) ||
                s.genres.any { it.contains(q, true) } || s.cast.any { it.contains(q, true) } ||
                s.tags.any { it.contains(q, true) }
        }
    }
    val tags = listOf("زواج", "انتقام", "رومانسي", "خيانة", "سري", "حب", "عائلة", "ملكي")

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(Icons.AutoMirrored.Filled.ArrowBack) {
                focus.clearFocus()
                onBack()
            }
            Spacer(Modifier.width(8.dp))
            Row(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Surface1)
                    .border(1.dp, Rose.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Search, null, tint = Rose, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("ابحث…", color = Muted, style = MaterialTheme.typography.bodyMedium)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Fg, fontFamily = Cairo),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Filled.Close, null, tint = Muted,
                        modifier = Modifier.size(16.dp).clickable { query = "" },
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (query.isEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Whatshot, null, tint = Rose, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("الوسوم الرائجة الآن", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.take(4).forEach { t -> FilterChip(t, selected = false) { query = t } }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                tags.drop(4).forEach { t -> FilterChip(t, selected = false) { query = t } }
            }
            Spacer(Modifier.height(20.dp))
            SectionHead("مقترح لك")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(series.take(6)) { s ->
                    Column(Modifier.width(110.dp).clickable { onOpen(s.id) }) {
                        Poster(s, Modifier.height(150.dp).fillMaxWidth(), radius = 14)
                        Spacer(Modifier.height(4.dp))
                        Text(s.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        } else {
            Text(
                "نتائج البحث (${results.size})",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(10.dp))
            if (results.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("لا نتائج مطابقة", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    Text("جرّب كلمة أخرى أو تصفّح الوسوم", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(results) { s ->
                        Column(Modifier.clickable { onOpen(s.id) }) {
                            Poster(s, Modifier.height(200.dp).fillMaxWidth(), radius = 18)
                            Spacer(Modifier.height(5.dp))
                            Text(s.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${s.episodeCount} حلقة", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
