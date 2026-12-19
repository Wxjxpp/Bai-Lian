package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Editorial Paper Minimalism tokens aligned with the user's card deck screenshot
val PaperBackground = Color(0xFFF3F6F9)
val PaperBackgroundTint = Color(0xFFE9EFF5)
val CardWhite = Color(0xFFFFFFFF)
val CardSubtleSurface = Color(0xFFF7F9FC)

val ActionBlue = Color(0xFF0084FF)
val ActionBluePressed = Color(0xFF006ED6)
val ActionBlueSoft = Color(0xFFE3F2FF)

val AccentTeal = Color(0xFF008CB3)
val AccentTealSoft = Color(0xFFE0F4F9)
val AccentDeepBlue = Color(0xFF0A56A6)

val InkPrimary = Color(0xFF141A22)
val InkSecondary = Color(0xFF5E6B7A)
val InkTertiary = Color(0xFF8A96A5)
val HairlineDivider = Color(0xFFE3E8EE)

val SuccessGreen = Color(0xFF10B981)
val SuccessGreenSoft = Color(0xFFE6F8F2)
val ErrorRed = Color(0xFFE11D48)
val ErrorRedSoft = Color(0xFFFFEDF1)
val BookmarkGold = Color(0xFFF59E0B)
val BookmarkGoldSoft = Color(0xFFFEF3C7)

/**
 * Safely parses a "#RRGGBB" hex string into a Compose Color, falling back to AccentTeal.
 */
fun parseAccentColor(hex: String): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> AccentTeal
        }
    } catch (_: Exception) {
        AccentTeal
    }
}
