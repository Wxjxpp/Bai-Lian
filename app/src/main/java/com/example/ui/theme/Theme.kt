package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BailianLightColorScheme = lightColorScheme(
    primary = ActionBlue,
    onPrimary = Color.White,
    primaryContainer = ActionBlueSoft,
    onPrimaryContainer = ActionBluePressed,
    secondary = AccentTeal,
    onSecondary = Color.White,
    secondaryContainer = AccentTealSoft,
    onSecondaryContainer = AccentTeal,
    tertiary = AccentDeepBlue,
    onTertiary = Color.White,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = CardSubtleSurface,
    onSurfaceVariant = InkSecondary,
    inverseSurface = Color(0xFF1E2631),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFF7CC0FF),
    outline = HairlineDivider,
    outlineVariant = PaperBackgroundTint,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRed
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BailianTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BailianLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
