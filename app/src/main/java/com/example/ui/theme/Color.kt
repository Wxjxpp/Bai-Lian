package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Restrained cobalt fallback palette (#003B76) when Monet dynamic color is unavailable
val PaperBackground = Color(0xFFF3F5FA)
val PaperBackgroundTint = Color(0xFFE4E9F3)
val CardWhite = Color(0xFFFFFFFF)
val CardSubtleSurface = Color(0xFFF5F7FC)

val ActionBlue = Color(0xFF003B76)
val ActionBluePressed = Color(0xFF00244D)
val ActionBlueSoft = Color(0xFFD6E3FF)

val AccentTeal = Color(0xFF2D6570)
val AccentTealSoft = Color(0xFFD9EEF2)
val AccentDeepBlue = Color(0xFF2F4E7E)

val GeminiIndigo = Color(0xFF003B76)
val GeminiVioletSoft = Color(0xFFE1EAFF)

val InkPrimary = Color(0xFF141821)
val InkSecondary = Color(0xFF565F73)
val InkTertiary = Color(0xFF8892A6)
val HairlineDivider = Color(0xFFE0E5F0)

val SuccessGreen = Color(0xFF218C62)
val SuccessGreenSoft = Color(0xFFE5F4EC)
val ErrorRed = Color(0xFFC93B54)
val ErrorRedSoft = Color(0xFFFCEBEE)
val BookmarkGold = Color(0xFFC98722)
val BookmarkGoldSoft = Color(0xFFFDF3DF)

/**
 * Safely parses a "#RRGGBB" hex string into a Compose Color, falling back to ActionBlue.
 */
fun parseAccentColor(hex: String): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> ActionBlue
        }
    } catch (_: Exception) {
        ActionBlue
    }
}
