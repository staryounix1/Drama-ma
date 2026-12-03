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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import ai.mashhad.app.data.formatClock
import ai.mashhad.app.data.formatViews
import ai.mashhad.app.ui.CoinPill
import ai.mashhad.app.ui.GhostButton
import ai.mashhad.app.ui.GoldButton
import ai.mashhad.app.ui.Poster
import ai.mashhad.app.ui.PrimaryButton
import ai.mashhad.app.ui.SectionHead
import ai.mashhad.app.ui.VipChip
import ai.mashhad.app.ui.posterBrush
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
import coil.compose.AsyncImage
import java.util.Locale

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
private fun CircleIcon(icon: ImageVector, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Surface2)
            .border(1.dp, Line, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = Fg, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun MetaPill(icon: ImageVector?, text: String, tint: Color = Color.White) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = tint, modifier = Modifier.size(12.dp))
        Text(text, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo)
    }
}

@Composable
private fun GenrePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (selected) Rose else Surface1)
            .border(1.dp, if (selected) Rose else Color.White.copy(alpha = 0.08f), CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            color = if (selected) Color.White else Muted,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontFamily = Cairo,
        )
    }
}

/* ---------------------------------------------------------------- الرئيسية */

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
    val featured = site.series.firstOrNull { it.id == site.settings.featuredId }
        ?: site.series.maxByOrNull { it.views }
    val resume = featured?.let { store.lastWatched(it.id) }
    val continueList = store.continueWatching().mapNotNull { entry ->
        site.series.firstOrNull { it.id == entry.id }?.let { it to entry }
    }
    val lastEntry = featured?.episodes()?.firstOrNull { it.n == (resume?.ep ?: 1) }
    val genres = site.series.flatMap { it.genres }.distinct().take(8)
    var genre by rememberSaveable { mutableStateOf("") }
    val byGenre = if (genre.isBlank()) site.series else site.series.filter { genre in it.genres }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item { BrandHeader(store.coins, store.vipActive, onRecharge, Modifier.statusBarsPadding()) }
        site.announcement
            ?.takeIf { it.active && it.title.isNotBlank() && (!it.vipOnly || store.vipActive) }
            ?.let { announcement ->
                item {
                    AnnouncementBanner(
                        announcement = announcement,
                        onClick = {
                            val target = site.series.firstOrNull { it.id == announcement.seriesId }
                            if (target != null) onOpenSeries(target.id)
                        },
                    )
                }
            }
        if (genres.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { GenrePill("الكل", genre.isBlank()) { genre = "" } }
                    items(genres) { g -> GenrePill(g, genre == g) { genre = if (genre == g) "" else g } }
                }
            }
        }
        if (featured != null) {
            item {
                Box(Modifier.padding(16.dp)) {
                    Hero(
                        series = featured,
                        resume = resume,
                        onWatch = { onPlay(featured, lastEntry ?: featured.episodes().first()) },
                        onFavorite = { store.toggleFavorite(featured.id) },
                        isFavorite = featured.id in store.favorites,
                    )
                }
            }
        }
        if (continueList.isNotEmpty()) {
            item { SectionHead("متابعة المشاهدة") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(continueList) { (series, entry) ->
                        Column(
                            Modifier
                                .width(154.dp)
                                .clickable { onOpenSeries(series.id) },
                        ) {
                            Box(Modifier.height(92.dp).fillMaxWidth()) {
                                Poster(series, Modifier.fillMaxSize(), radius = 16)
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                                            ),
                                        ),
                                )
                                Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(8.dp)) {
                                    Text(
                                        "الحلقة ${entry.ep} · ${series.episodeCount}",
                                        color = Color.White, fontSize = 9.sp, fontFamily = Cairo,
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.25f)),
                                    ) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(entry.progress.coerceIn(0.03f, 1f))
                                                .height(3.dp)
                                                .clip(CircleShape)
                                                .background(Brush.horizontalGradient(listOf(Rose, Gold))),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "شوهد ${(entry.progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall, color = Muted,
                            )
                        }
                    }
                }
            }
        }
        item { SectionHead("الأكثر مشاهدة", action = "الكل", onAction = onExplore) }
        item {
            val hot = byGenre.filter { it.hot }.ifEmpty { byGenre }.take(10)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(hot) { series ->
                    Column(Modifier.width(118.dp).clickable { onOpenSeries(series.id) }) {
                        Box {
                            Poster(series, Modifier.height(164.dp).fillMaxWidth(), radius = 16)
                            Row(
                                Modifier.align(Alignment.TopStart).padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (series.hot) MetaPill(Icons.Filled.Whatshot, "ساخن", Gold)
                                if (series.isNew) MetaPill(null, "جديد")
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${series.episodeCount} حلقة · ${series.year}",
                            fontSize = 10.sp, color = Muted, fontFamily = Cairo,
                        )
                    }
                }
            }
        }
        item { SectionHead("جديد هذا الأسبوع") }
        items(byGenre.take(10).chunked(2)) { row ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { series ->
                    Column(Modifier.weight(1f).clickable { onOpenSeries(series.id) }) {
                        Box {
                            Poster(series, Modifier.aspectRatio(0.72f).fillMaxWidth(), radius = 18)
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Rose.copy(alpha = 0.9f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(series.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            listOfNotNull(series.genres.firstOrNull(), "${series.episodeCount} حلقة").joinToString(" · "),
                            fontSize = 10.sp, color = Muted, fontFamily = Cairo,
                        )
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item {
            Box(
                Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF2A1E07), Color(0xFF3B2A0C))))
                    .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("افتح كل الحلقات بلا انتظار", color = Gold, fontWeight = FontWeight.Black, fontFamily = Cairo, fontSize = 15.sp)
                        Text(
                            "VIP يفتح المكتبة كاملة ويسبق المواعيد",
                            color = Color(0xFFE9D6A2), fontSize = 11.sp, fontFamily = Cairo,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    GoldButton(if (store.vipActive) "VIP مفعّل" else "اشترك", Modifier.width(104.dp), onRecharge)
                }
            }
        }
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
    val eps = series.episodes()
    val nextEp = eps.firstOrNull { it.n == (resume?.ep ?: 1) } ?: eps.firstOrNull()
    Box(
        Modifier
            .fillMaxWidth()
            .height(430.dp)
            .clip(RoundedCornerShape(26.dp)),
    ) {
        Box(Modifier.fillMaxSize().background(posterBrush(series.mood)))
        series.poster?.takeIf { it.startsWith("http") }?.let { cover ->
            AsyncImage(
                model = cover,
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(120f, 90f),
                        radius = 620f,
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xCC08070C), Color.Transparent, Color(0x9908070C), Color(0xFF08070C)),
                    ),
                ),
        )
        Row(
            Modifier.align(Alignment.TopStart).padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetaPill(Icons.Filled.Star, String.format(Locale.US, "%.1f", series.rating), Gold)
            MetaPill(null, "الأكثر مشاهدة")
            if (series.year > 0) MetaPill(null, "${series.year}")
        }
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            if (series.genres.isNotEmpty()) {
                Text(
                    series.genres.joinToString(" · "),
                    color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo,
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                series.title,
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Black,
                fontFamily = Cairo,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (series.tagline.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    series.tagline,
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                    fontFamily = Cairo,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PrimaryButton(
                    text = if (resume != null) "أكمل الحلقة ${resume.ep}" else "شاهد الحلقة 1",
                    modifier = Modifier.weight(1f),
                    onClick = onWatch,
                )
                Spacer(Modifier.width(8.dp))
                CircleIcon(
                    icon = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    onClick = onFavorite,
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((resume?.progress ?: 0f).coerceIn(0f, 1f))
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(Rose),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    if (nextEp != null) "${series.episodeCount} حلقة · ${formatClock(nextEp.duration)}" else "${series.episodeCount} حلقة",
                    color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, fontFamily = Cairo,
                )
            }
        }
    }
}

/* ------------------------------------------------------- تفاصيل المسلسل */

@Composable
fun SeriesScreen(
    series: Series,
    store: UserStore,
    onBack: () -> Unit,
    onPlay: (Episode) -> Unit,
    onVip: () -> Unit,
    onRecharge: () -> Unit,
    allSeries: List<Series> = emptyList(),
    onOpenSeries: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val eps = series.episodes()
    val resume = store.lastWatched(series.id)
    val favorite = series.id in store.favorites
    var batch by rememberSaveable { mutableStateOf(0) }
    val batchSize = 10
    val batches = if (eps.isEmpty()) 1 else (eps.size + batchSize - 1) / batchSize
    val shown = eps.drop(batch * batchSize).take(batchSize)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleIcon(Icons.AutoMirrored.Filled.ArrowBack, onBack)
                Spacer(Modifier.width(10.dp))
                Text(
                    "تفاصيل المسلسل",
                    color = Heading, fontWeight = FontWeight.Bold,
                    fontSize = 17.sp, fontFamily = Cairo,
                )
                Spacer(Modifier.weight(1f))
                CoinPill(store.coins, onClick = onRecharge)
            }
        }
        item {
            Box(
                Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(360.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                Box(Modifier.fillMaxSize().background(posterBrush(series.mood)))
        series.poster?.takeIf { it.startsWith("http") }?.let { cover ->
            AsyncImage(
                model = cover,
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x6608070C), Color.Transparent, Color(0x9908070C), Color(0xFF08070C)),
                            ),
                        ),
                )
                Row(
                    Modifier.align(Alignment.TopStart).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MetaPill(Icons.Filled.Star, String.format(Locale.US, "%.1f", series.rating), Gold)
                    if (series.hot) MetaPill(Icons.Filled.Whatshot, "الأكثر مشاهدة", Gold)
                    if (series.status.isNotBlank()) MetaPill(null, series.status)
                }
                Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp)) {
                    Text(
                        series.title,
                        color = Color.White, fontSize = 27.sp, lineHeight = 33.sp,
                        fontWeight = FontWeight.Black, fontFamily = Cairo, maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        listOfNotNull(
                            series.year.takeIf { it > 0 }?.toString(),
                            series.genres.firstOrNull(),
                            "${series.episodeCount} حلقة",
                            "${formatViews(series.views)} مشاهدة",
                        ).joinToString(" · "),
                        color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp, fontFamily = Cairo,
                    )
                }
            }
        }
        if (series.genres.isNotEmpty()) {
            item {
                LazyRow(
                    Modifier.padding(top = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(series.genres) { g -> GenrePill(g, false) {} }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PrimaryButton(
                    text = if (resume != null) "أكمل الحلقة ${resume.ep}" else "ابدأ المشاهدة",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val target = eps.firstOrNull { it.n == (resume?.ep ?: 1) } ?: eps.firstOrNull()
                        if (target != null) onPlay(target)
                    },
                )
                Spacer(Modifier.width(8.dp))
                CircleIcon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                ) { store.toggleFavorite(series.id) }
                Spacer(Modifier.width(8.dp))
                CircleIcon(Icons.Filled.Share) {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${series.title} — على مشهد دراما")
                    }
                    context.startActivity(Intent.createChooser(send, "مشاركة المسلسل"))
                }
            }
        }
        if (series.synopsis.isNotBlank()) {
            item {
                Column(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Surface1)
                        .border(1.dp, Line, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                ) {
                    Text("القصة", color = Heading, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = Cairo)
                    Spacer(Modifier.height(6.dp))
                    Text(series.synopsis, color = Muted, fontSize = 12.sp, lineHeight = 20.sp, fontFamily = Cairo)
                }
            }
        }
        if (series.cast.isNotEmpty()) {
            item {
                Column(Modifier.padding(16.dp)) {
                    Text("طاقم التمثيل", color = Heading, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = Cairo)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(series.cast) { name ->
                            Row(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Surface2)
                                    .border(1.dp, Line, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier.size(20.dp).clip(CircleShape).background(Rose.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(name.take(1), color = Rose, fontSize = 10.sp, fontFamily = Cairo)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(name, color = Fg, fontSize = 11.sp, fontFamily = Cairo)
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("قائمة الحلقات", color = Heading, fontWeight = FontWeight.Bold, fontSize = 17.sp, fontFamily = Cairo)
                Spacer(Modifier.weight(1f))
                Text("${eps.size} حلقة", color = Muted, fontSize = 11.sp, fontFamily = Cairo)
            }
        }
        if (batches > 1) {
            item {
                LazyRow(
                    Modifier.padding(top = 8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items((0 until batches).toList()) { b ->
                        val first = b * batchSize + 1
                        val last = minOf(eps.size, (b + 1) * batchSize)
                        GenrePill("$first–$last", batch == b) { batch = b }
                    }
                }
            }
        }
        if (shown.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("لا توجد حلقات منشورة بعد", color = Muted, fontFamily = Cairo, fontSize = 12.sp)
                }
            }
        }
        items(shown.chunked(2)) { row ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { ep ->
                    val unlocked = store.vipActive || store.isUnlocked(series.id, ep.n) || !ep.locked
                    EpisodeCard(
                        series = series,
                        ep = ep,
                        unlocked = unlocked,
                        modifier = Modifier.weight(1f),
                        onClick = { onPlay(ep) },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        val lockedLeft = eps.count { it.locked && !store.isUnlocked(series.id, it.n) }
        if (lockedLeft > 0 && !store.vipActive) {
            item {
                Row(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2A1E07), Color(0xFF3B2A0C))))
                        .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("باقي $lockedLeft حلقة مقفلة", color = Gold, fontWeight = FontWeight.Black, fontSize = 14.sp, fontFamily = Cairo)
                        Text(
                            "افتحها كلها بـVIP أو بعملاتك (${lockedLeft * series.unlockCost} عملة)",
                            color = Color(0xFFE9D6A2), fontSize = 11.sp, fontFamily = Cairo,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    GoldButton("افتح الآن", Modifier.width(100.dp), onVip)
                }
            }
        }
        val genreOf = series.genres.firstOrNull()
        val similar = if (genreOf == null) emptyList() else allSeries.filter {
            it.id != series.id && genreOf in it.genres
        }
        if (similar.isNotEmpty()) {
            item { SimilarRail(similar.take(8), onOpenSeries) }
        }
    }
}

@Composable
private fun SimilarRail(items: List<Series>, onClick: (String) -> Unit) {
    Column(Modifier.padding(top = 16.dp)) {
        Text(
            "مسلسلات مشابهة",
            color = Heading, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            fontFamily = Cairo, modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(items) { s ->
                Column(Modifier.width(104.dp).clickable { onClick(s.id) }) {
                    Poster(s, Modifier.height(146.dp).fillMaxWidth(), radius = 14)
                    Spacer(Modifier.height(4.dp))
                    Text(s.title, color = Fg, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontFamily = Cairo)
                }
            }
        }
    }
}

@Composable
private fun EpisodeCard(
    series: Series,
    ep: Episode,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(14.dp))
            .background(Surface2)
            .border(1.dp, Line, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxSize().background(posterBrush(series.mood + ep.n)))
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))),
                ),
        )
        Box(Modifier.align(Alignment.TopStart).padding(6.dp)) { MetaPill(null, "${ep.n}") }
        Column(Modifier.align(Alignment.BottomStart).padding(7.dp)) {
            Text(
                ep.title,
                color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                fontFamily = Cairo, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                formatClock(ep.duration),
                color = Color.White.copy(alpha = 0.75f), fontSize = 9.sp, fontFamily = Cairo,
            )
        }
        if (!unlocked) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Lock, null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.height(3.dp))
                    Text("${ep.cost} عملة", color = Gold, fontSize = 9.sp, fontFamily = Cairo)
                }
            }
        } else if (ep.vip) {
            Box(Modifier.align(Alignment.TopEnd).padding(6.dp)) { MetaPill(Icons.Filled.Bolt, "VIP", Gold) }
        }
    }
}

@Composable
fun EpisodeGrid(eps: List<Episode>, unlockedCheck: (Int) -> Boolean, onPlay: (Episode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        eps.forEach { ep ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
                    .clickable { onPlay(ep) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Surface2),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (unlockedCheck(ep.n)) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                        null, tint = if (unlockedCheck(ep.n)) Fg else Gold,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(ep.title, color = Fg, fontSize = 12.sp, fontFamily = Cairo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(formatClock(ep.duration), color = Muted, fontSize = 10.sp, fontFamily = Cairo)
                }
            }
        }
    }
}

/* ------------------------------------------------------------- الاستكشاف */

@Composable
fun ExploreScreen(
    series: List<Series>,
    onOpen: (String) -> Unit,
    onSearch: () -> Unit,
    coin: Int,
    vip: Boolean,
    onRecharge: () -> Unit,
) {
    var genre by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf("الأكثر مشاهدة") }
    var visible by rememberSaveable { mutableIntStateOf(8) }
    val genres = series.flatMap { it.genres }.groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }.map { it.key }
    val byGenre = if (genre.isBlank()) series else series.filter { genre in it.genres }
    val sorted = when (sort) {
        "الأحدث" -> byGenre.sortedByDescending { it.year }
        "الأعلى تقييمًا" -> byGenre.sortedByDescending { it.rating }
        else -> byGenre.sortedByDescending { it.views }
    }
    val shown = sorted.take(visible)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("استكشاف", color = Heading, fontWeight = FontWeight.Black, fontSize = 22.sp, fontFamily = Cairo)
                Spacer(Modifier.weight(1f))
                CoinPill(coin, onClick = onRecharge)
            }
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Surface2)
                        .border(1.dp, Line, CircleShape)
                        .clickable(onClick = onSearch)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Search, null, tint = Muted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("ابحث عن مسلسل أو بطل…", color = Muted, fontSize = 12.sp, fontFamily = Cairo)
                    }
                }
                Spacer(Modifier.width(8.dp))
                CircleIcon(Icons.Filled.Bolt, onSearch)
            }
        }
        if (genres.isNotEmpty()) {
            item {
                LazyRow(
                    Modifier.padding(top = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { GenrePill("الكل", genre.isBlank()) { genre = "" } }
                    items(genres) { g -> GenrePill(g, genre == g) { genre = if (genre == g) "" else g } }
                }
            }
        }
        item {
            Column(Modifier.padding(top = 18.dp)) {
                Text(
                    "مجموعات مخصصة لك",
                    color = Heading, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                    fontFamily = Cairo, modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(genres.take(4)) { g ->
                        val list = series.filter { g in it.genres }.take(6)
                        var index by remember(g) { mutableIntStateOf(0) }
                        Column(Modifier.width(230.dp)) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(132.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { list.getOrNull(index)?.let { onOpen(it.id) } },
                            ) {
                                list.getOrNull(index)?.let { Poster(it, Modifier.fillMaxSize(), radius = 18) }
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xE608070C), Color.Transparent),
                                            ),
                                        ),
                                )
                                Column(Modifier.align(Alignment.BottomStart).padding(12.dp).fillMaxWidth()) {
                                    Text("أفضل $g", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, fontFamily = Cairo)
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        list.forEachIndexed { i, _ ->
                                            Box(
                                                Modifier
                                                    .size(width = 14.dp, height = 3.dp)
                                                    .clip(CircleShape)
                                                    .background(if (i == index) Rose else Color.White.copy(alpha = 0.35f))
                                                    .clickable { index = i },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("الأكثر مشاهدة", "الأحدث", "الأعلى تقييمًا").forEach { s ->
                    GenrePill(s, sort == s) { sort = s }
                }
            }
        }
        items(shown.chunked(2)) { row ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { s ->
                    Column(Modifier.weight(1f).clickable { onOpen(s.id) }) {
                        Box {
                            Poster(s, Modifier.aspectRatio(0.72f).fillMaxWidth(), radius = 18)
                            Row(
                                Modifier.align(Alignment.TopStart).padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (s.hot) MetaPill(Icons.Filled.Whatshot, "ساخن", Gold)
                                if (s.isNew) MetaPill(null, "جديد")
                            }
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(s.title, color = Fg, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = Cairo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = Gold, modifier = Modifier.size(10.dp))
                            Spacer(Modifier.width(2.dp))
                            Text(
                                String.format(Locale.US, "%.1f · %d حلقة", s.rating, s.episodeCount),
                                color = Muted, fontSize = 10.sp, fontFamily = Cairo,
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (shown.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("لا مسلسلات في هذا التصنيف", color = Muted, fontFamily = Cairo, fontSize = 12.sp)
                }
            }
        }
        if (sorted.size > shown.size) {
            item {
                Box(Modifier.fillMaxWidth().padding(16.dp)) {
                    GhostButton("عرض المزيد (${sorted.size - shown.size})", Modifier.fillMaxWidth()) {
                        visible += 8
                    }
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
            .clip(CircleShape)
            .background(Surface2)
            .border(1.dp, Line, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, tint = Muted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text("ابحث عن مسلسل أو بطل…", color = Muted, fontSize = 12.sp, fontFamily = Cairo)
    }
}

/* ---------------------------------------------------------------- البحث */

@Composable
fun SearchScreen(
    series: List<Series>,
    onOpen: (String) -> Unit,
    onBack: () -> Unit,
    showBack: Boolean = true,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    var genre by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf("") }
    val focus = LocalFocusManager.current

    val tags = series.flatMap { it.tags }.groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }.map { it.key }.take(8)
    val genres = series.flatMap { it.genres }.groupingBy { it }.eachCount()
        .entries.sortedByDescending { it.value }.map { it.key }.take(8)
    val q = query.trim()
    val results = series.filter { s ->
        (genre.isBlank() || genre in s.genres) &&
            (tag.isBlank() || tag in s.tags) &&
            (q.isBlank() || listOf(s.title, s.tagline, s.synopsis).any { it.contains(q, true) } ||
                s.genres.any { it.contains(q, true) } || s.cast.any { it.contains(q, true) } ||
                s.tags.any { it.contains(q, true) })
    }
    val cast = series.flatMap { it.cast }.distinct().take(8)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showBack) {
                    CircleIcon(Icons.AutoMirrored.Filled.ArrowBack) {
                        focus.clearFocus()
                        onBack()
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Text("بحث", color = Heading, fontWeight = FontWeight.Black, fontSize = 20.sp, fontFamily = Cairo)
            }
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface2)
                        .border(1.dp, if (filtersOpen) Rose else Line, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Search, null, tint = Muted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) {
                            if (query.isBlank()) {
                                Text("ابحث باسم المسلسل أو البطل أو وسم…", color = Muted, fontSize = 12.sp, fontFamily = Cairo)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Fg, fontFamily = Cairo),
                                cursorBrush = SolidColor(Rose),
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
                Spacer(Modifier.width(8.dp))
                CircleIcon(Icons.Filled.Bolt) { filtersOpen = !filtersOpen }
            }
        }
        if (filtersOpen) {
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    if (tags.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            tags.take(5).forEach { t -> GenrePill(t, tag == t) { tag = if (tag == t) "" else t } }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (genres.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            genres.take(5).forEach { g -> GenrePill(g, genre == g) { genre = if (genre == g) "" else g } }
                        }
                    }
                }
            }
        }
        if (q.isBlank() && tag.isBlank() && genre.isBlank()) {
            if (tags.isNotEmpty()) {
                item { SectionHead("الوسوم الرائجة الآن") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(tags) { t -> GenrePill("#$t", false) { tag = t } }
                    }
                }
            }
            if (genres.isNotEmpty()) {
                item { SectionHead("بماذا تشعرين اليوم؟") }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(genres) { g -> GenrePill(g, false) { genre = g } }
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("المسلسلات المطابقة", color = Heading, fontWeight = FontWeight.Bold, fontSize = 15.sp, fontFamily = Cairo)
                Spacer(Modifier.weight(1f))
                Text("${results.size}", color = Muted, fontSize = 11.sp, fontFamily = Cairo)
            }
        }
        if (results.isEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Filled.Search, null, tint = Muted, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("لا نتائج مطابقة", color = Fg, fontFamily = Cairo, fontSize = 13.sp)
                    Text("جرّب كلمة أخرى أو أزل الفلاتر", color = Muted, fontFamily = Cairo, fontSize = 11.sp)
                }
            }
        }
        items(results) { s ->
            Row(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Surface1)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .clickable { onOpen(s.id) }
                    .padding(10.dp),
            ) {
                Poster(s, Modifier.width(72.dp).height(100.dp), radius = 12)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.title, color = Fg, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = Cairo, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, null, tint = Gold, modifier = Modifier.size(10.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(
                            String.format(Locale.US, "%.1f · %d · %d حلقة", s.rating, s.year, s.episodeCount),
                            color = Muted, fontSize = 10.sp, fontFamily = Cairo,
                        )
                    }
                    if (s.synopsis.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            s.synopsis, color = Muted, fontSize = 10.sp, lineHeight = 15.sp,
                            fontFamily = Cairo, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (s.tags.take(2) + s.genres.take(1)).forEach { t ->
                            Box(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Surface2)
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Text(t, color = Muted, fontSize = 9.sp, fontFamily = Cairo)
                            }
                        }
                    }
                }
            }
        }
        if (cast.isNotEmpty()) {
            item {
                Column(Modifier.padding(top = 14.dp)) {
                    Text(
                        "أبطالك وصنّاع الدراما",
                        color = Heading, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        fontFamily = Cairo, modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(cast) { name ->
                            Row(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Surface2)
                                    .border(1.dp, Line, CircleShape)
                                    .clickable { query = name }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier.size(20.dp).clip(CircleShape).background(Rose.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(name.take(1), color = Rose, fontSize = 10.sp, fontFamily = Cairo)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(name, color = Fg, fontSize = 11.sp, fontFamily = Cairo)
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------ إشعار الزائر */

@Composable
private fun AnnouncementBanner(announcement: ai.mashhad.app.data.Announcement, onClick: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Rose.copy(alpha = 0.22f), Surface1)))
            .border(1.dp, Rose.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Rose.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.Notifications,
                null,
                tint = RoseSoft,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    announcement.title,
                    color = Fg,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (announcement.seriesId.isNotBlank() && announcement.episode > 0) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Rose.copy(alpha = 0.18f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            "الحلقة ${announcement.episode}",
                            fontSize = 8.sp,
                            fontFamily = Cairo,
                            color = RoseSoft,
                        )
                    }
                }
                if (announcement.vipOnly) {
                    Spacer(Modifier.width(4.dp))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.18f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text("VIP", fontSize = 8.sp, fontFamily = Cairo, color = Gold)
                    }
                }
            }
            if (announcement.body.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    announcement.body,
                    color = Muted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
