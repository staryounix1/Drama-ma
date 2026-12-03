package ai.mashhad.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.data.Series
import ai.mashhad.app.ui.theme.Cairo
import coil.compose.AsyncImage
import ai.mashhad.app.ui.theme.Fg
import ai.mashhad.app.ui.theme.Gold
import ai.mashhad.app.ui.theme.Heading
import ai.mashhad.app.ui.theme.Line
import ai.mashhad.app.ui.theme.Muted
import ai.mashhad.app.ui.theme.Rose
import ai.mashhad.app.ui.theme.RoseSoft
import ai.mashhad.app.ui.theme.Surface1
import ai.mashhad.app.ui.theme.Surface2

data class MoodColors(val from: Color, val via: Color, val to: Color, val glow: Color)

fun moodColors(mood: Int): MoodColors = when (mood) {
    2 -> MoodColors(Color(0xFF081E22), Color(0xFF22B9A6), Color(0xFF06282C), Color(0xFF8FF2E0))
    3 -> MoodColors(Color(0xFF170F2B), Color(0xFF7C4DFF), Color(0xFF0D0920), Color(0xFFC8B6FF))
    4 -> MoodColors(Color(0xFF241604), Color(0xFFFFA62F), Color(0xFF2C1206), Color(0xFFFFD68F))
    5 -> MoodColors(Color(0xFF07172B), Color(0xFF2F7BF6), Color(0xFF061024), Color(0xFF9EC6FF))
    6 -> MoodColors(Color(0xFF22071F), Color(0xFFD946EF), Color(0xFF1A0620), Color(0xFFF3AAFF))
    else -> MoodColors(Color(0xFF2B0D1A), Color(0xFFFF3F6D), Color(0xFF450A20), Color(0xFFFF93B0))
}

fun posterBrush(mood: Int): Brush {
    val c = moodColors(mood)
    return Brush.linearGradient(
        colors = listOf(c.glow.copy(alpha = 0.35f), c.via.copy(alpha = 0.85f), c.from, c.to),
        start = Offset(1000f, 0f),
        end = Offset(0f, 1000f),
    )
}

@Composable
fun Poster(
    series: Series,
    modifier: Modifier = Modifier,
    radius: Int = 20,
    showRank: Int? = null,
    big: Boolean = false,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(radius.dp))
            .background(posterBrush(series.mood))
            .border(1.dp, Line, RoundedCornerShape(radius.dp)),
    ) {
        val cover = series.poster?.takeIf { it.startsWith("http") }
        if (cover != null) {
            AsyncImage(
                model = cover,
                contentDescription = series.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x33000000), Color.Transparent, Color(0xCC08070C)),
                        ),
                    ),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(moodColors(series.mood).via.copy(alpha = 0.30f), Color.Transparent),
                        center = Offset(0.8f * 300, 0.15f * 400),
                        radius = 500f,
                    ),
                ),
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(if (big) 22.dp else 12.dp),
            verticalArrangement = Arrangement.Bottom,
        ) {
            if (big) {
                Text(
                    series.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    maxLines = 3,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                if (series.tagline.isNotBlank()) {
                    Text(
                        series.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                    )
                }
            } else {
                Text(
                    series.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (showRank != null) {
            Text(
                "$showRank",
                fontFamily = Cairo,
                fontWeight = FontWeight.Black,
                fontSize = if (big) 120.sp else 64.sp,
                color = Color.White.copy(alpha = 0.22f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 12.dp, top = 4.dp),
            )
        }
    }
}

@Composable
fun CoinPill(coins: Int, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Row(
        modifier
            .clip(CircleShape)
            .background(Color(0xFF1A1408))
            .border(1.dp, Gold.copy(alpha = 0.35f), CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFFFE08A), Gold, Color(0xFFB47800)))),
            contentAlignment = Alignment.Center,
        ) {
            Text("$", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF3B2500))
        }
        Text(
            "$coins",
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontFamily = Cairo,
            fontSize = 13.sp,
        )
    }
}

@Composable
fun VipChip(active: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (active) Gold.copy(alpha = 0.18f) else Surface2)
            .border(1.dp, Gold.copy(alpha = if (active) 0.6f else 0.3f), CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(Icons.Filled.Bolt, null, tint = Gold, modifier = Modifier.size(14.dp))
        Text("VIP", color = Gold, fontWeight = FontWeight.ExtraBold, fontFamily = Cairo, fontSize = 11.sp)
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (enabled) Brush.horizontalGradient(listOf(Color(0xFFFF6B8B), Rose, Color(0xFFE0355C)))
                else Brush.horizontalGradient(listOf(Surface2, Surface2)),
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (enabled) Color.White else Muted,
            fontWeight = FontWeight.Bold,
            fontFamily = Cairo,
            fontSize = 14.sp,
        )
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Surface2)
            .border(1.dp, Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Fg, fontWeight = FontWeight.SemiBold, fontFamily = Cairo, fontSize = 13.sp)
    }
}

@Composable
fun GoldButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFE08A), Gold)))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = Color(0xFF2A1B00), fontWeight = FontWeight.ExtraBold, fontFamily = Cairo, fontSize = 14.sp)
    }
}

@Composable
fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(if (selected) Rose else Surface2)
            .border(1.dp, if (selected) Rose else Line, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text,
            color = if (selected) Color.White else Muted,
            fontFamily = Cairo,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp,
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Int = 20,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(radius.dp))
            .background(Surface1)
            .border(1.dp, Line, RoundedCornerShape(radius.dp))
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun SectionHead(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 22.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(4.dp, 16.dp).clip(CircleShape).background(Rose))
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            Row(Modifier.clickable(onClick = onAction), verticalAlignment = Alignment.CenterVertically) {
                Text(action, style = MaterialTheme.typography.labelMedium, color = RoseSoft)
                Spacer(Modifier.width(2.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = RoseSoft, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Rose, strokeWidth = 2.dp, modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(14.dp))
            Text("جارٍ تحميل مشهد…", style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("تعذّر الوصول إلى المحتوى", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(6.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Surface2)
                    .border(1.dp, Line, RoundedCornerShape(14.dp))
                    .clickable(onClick = onRetry)
                    .padding(horizontal = 18.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Refresh, null, tint = RoseSoft, modifier = Modifier.size(16.dp))
                Text("إعادة المحاولة", color = Fg, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun StatusDot(color: Color = Color(0xFF34D399)) {
    Box(Modifier.size(7.dp).clip(CircleShape).background(color))
}

@Composable
fun ScreenScaffold(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0810), ai.mashhad.app.ui.theme.Ink, Color(0xFF0A0710)),
                ),
            )
            .windowInsetsPadding(WindowInsets.statusBars),
        content = content,
    )
}
