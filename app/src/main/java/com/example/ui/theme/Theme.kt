package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val BailianFallbackLightColorScheme = lightColorScheme(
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
    tertiaryContainer = GeminiVioletSoft,
    onTertiaryContainer = ActionBluePressed,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = CardSubtleSurface,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF3F5FA),
    surfaceContainer = Color(0xFFECEFF7),
    surfaceContainerHigh = Color(0xFFE5E9F3),
    inverseSurface = Color(0xFF1B212E),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFFA8C7FF),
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
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        dynamicLightColorScheme(context)
    } else {
        BailianFallbackLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
