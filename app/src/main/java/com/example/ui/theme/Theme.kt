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
    inverseSurface = Color(0xFF1F2330),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFFB7C4F4),
    outline = HairlineDivider,
    outlineVariant = PaperBackgroundTint,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedSoft,
    onErrorContainer = ErrorRed
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(14.dp),
    small = RoundedCornerShape(20.dp),
    medium = RoundedCornerShape(28.dp),
    large = RoundedCornerShape(36.dp),
    extraLarge = RoundedCornerShape(44.dp)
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
