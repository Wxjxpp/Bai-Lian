package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Restrained Android 17 / Gemini-inspired palette (muted slate-cobalt & soft parchment)
val PaperBackground = Color(0xFFF3F4F8)
val PaperBackgroundTint = Color(0xFFE7E9F2)
val CardWhite = Color(0xFFFFFFFF)
val CardSubtleSurface = Color(0xFFF6F7FB)

val ActionBlue = Color(0xFF475891)
val ActionBluePressed = Color(0xFF354476)
val ActionBlueSoft = Color(0xFFE9ECF7)

val AccentTeal = Color(0xFF3C6E71)
val AccentTealSoft = Color(0xFFE4EFF0)
val AccentDeepBlue = Color(0xFF5D5C8D)

val GeminiIndigo = Color(0xFF4E5E99)
val GeminiVioletSoft = Color(0xFFEDEAF6)

val InkPrimary = Color(0xFF171A23)
val InkSecondary = Color(0xFF5A6274)
val InkTertiary = Color(0xFF8C94A6)
val HairlineDivider = Color(0xFFE2E5EE)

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
