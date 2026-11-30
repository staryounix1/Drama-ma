package ai.mashhad.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.mashhad.app.R

val Ink = Color(0xFF08070C)
val Surface1 = Color(0xFF0E0C14)
val Surface2 = Color(0xFF141020)
val Rose = Color(0xFFFF4F75)
val RoseSoft = Color(0xFFFFB2BB)
val Gold = Color(0xFFFBBF24)
val Heading = Color(0xFFFFD9E2)
val Fg = Color(0xFFF6F0F4)
val Muted = Color(0xFFC4B5D0)
val Line = Color(0x24FFFFFF)
val Violet = Color(0xFF7C4DFF)
val Green = Color(0xFF34D399)
val Danger = Color(0xFFFF6B6B)

val Cairo = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold),
    Font(R.font.cairo_extrabold, FontWeight.ExtraBold),
    Font(R.font.cairo_black, FontWeight.Black),
)

private val mashhadTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Black, fontSize = 40.sp, lineHeight = 46.sp, color = Heading),
    displayMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp, color = Heading),
    headlineLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 32.sp, color = Heading),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, color = Heading),
    headlineSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp, color = Heading),
    titleLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 23.sp, color = Fg),
    titleMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp, color = Fg),
    titleSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, color = Fg),
    bodyLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 23.sp, color = Fg),
    bodyMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 20.sp, color = Fg),
    bodySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp, color = Muted),
    labelLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp, color = Fg),
    labelMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, color = Muted),
    labelSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 13.sp, color = Muted),
)

private val mashhadShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

private val mashhadColors = darkColorScheme(
    primary = Rose,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0D28),
    onPrimaryContainer = RoseSoft,
    secondary = Gold,
    onSecondary = Color(0xFF201503),
    tertiary = Violet,
    background = Ink,
    onBackground = Fg,
    surface = Surface1,
    onSurface = Fg,
    surfaceVariant = Surface2,
    onSurfaceVariant = Muted,
    outline = Line,
    outlineVariant = Line,
    error = Danger,
)

@Composable
fun MashhadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = mashhadColors,
        typography = mashhadTypography,
        shapes = mashhadShapes,
        content = content,
    )
}
