package com.jonathan.quizjaringan

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Semua warna dan bentuk dasar aplikasi dikumpulkan di sini.
internal object AppStyle {
    val ink = Color(0xFF172C38)
    val header = Color(0xFF173544)
    val primary = Color(0xFF245264)
    val background = Color(0xFFF3F5F5)
    val surface = Color(0xFFFFFFFF)
    val selected = Color(0xFFE1EFEC)
    val muted = Color(0xFF657A80)
    val accent = Color(0xFFAED8CA)
    val pale = Color(0xFFD7E9E3)
    val success = Color(0xFF237153)
    val error = Color(0xFFAE4B3C)
    val cardShape = RoundedCornerShape(16.dp)
    val heroShape = RoundedCornerShape(20.dp)
}

private val colors = lightColorScheme(
    primary = AppStyle.primary, onPrimary = Color.White,
    secondary = AppStyle.success, background = AppStyle.background,
    onBackground = AppStyle.ink, surface = AppStyle.surface,
    onSurface = AppStyle.ink, error = AppStyle.error
)
private val shapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(10.dp),
    medium = AppStyle.cardShape, large = AppStyle.heroShape,
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
internal fun QuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, shapes = shapes, typography = Typography(), content = content)
}
