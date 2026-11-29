package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// Authentic Samsung One UI 7 / 8 Dark Palette (True OLED Black Canvas + Deep Charcoal 26dp Cards — Calm Galaxy Blue, Zero Green, Zero Glare)
val ObsidianBg = Color(0xFF000000)
val ObsidianSurface = Color(0xFF17181C)
val ObsidianSurfaceVariant = Color(0xFF212329)
val ObsidianSurfaceElevated = Color(0xFF2B2E36)
val ObsidianSurfaceHighest = Color(0xFF363A44)
val ObsidianOutline = Color(0xFF525866)
val ObsidianDivider = Color(0xFF262932)

val EmeraldPrimary = Color(0xFF6BA2F2)
val EmeraldOnPrimary = Color(0xFF081C38)
val EmeraldContainer = Color(0xFF1B2E4B)
val EmeraldOnContainer = Color(0xFFD8E7FC)

val CyberCyan = Color(0xFFA9B4C7)
val CyberCyanOn = Color(0xFF18202D)
val CyberCyanContainer = Color(0xFF262D3A)
val CyberCyanOnContainer = Color(0xFFDCE3F0)

val ShieldAmber = Color(0xFFD4B296)
val ShieldAmberOn = Color(0xFF2F2014)
val ShieldAmberContainer = Color(0xFF423224)
val ShieldAmberOnContainer = Color(0xFFF0DFD0)

val AlertCrimson = Color(0xFFE08B86)
val AlertCrimsonOn = Color(0xFF3A1210)
val AlertCrimsonContainer = Color(0xFF52201E)
val AlertCrimsonOnContainer = Color(0xFFF7D5D3)

val SoftTextPrimary = Color(0xFFF2F4F8)
val SoftTextSecondary = Color(0xFF9EA5B4)

// Authentic Samsung One UI 7 / 8 Light Palette (Soft Mist Canvas #F2F4F8 + Crisp White 26dp Cards — Calm Galaxy Blue, Zero Green, Zero Glare)
val LightBg = Color(0xFFF2F4F8)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFE9EDF3)
val LightSurfaceVariant = Color(0xFFE2E6EE)
val LightSurfaceElevated = Color(0xFFD8DEE8)
val LightSurfaceHighest = Color(0xFFCCD4E0)
val LightOutline = Color(0xFF8E97A8)
val LightOutlineVariant = Color(0xFFE5E9F0)

val LightPrimary = Color(0xFF1A63C9)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDDE9FA)
val LightOnPrimaryContainer = Color(0xFF0C2D5E)

val LightSecondary = Color(0xFF4F5D75)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFE7ECF4)
val LightOnSecondaryContainer = Color(0xFF1C2536)

val LightTertiary = Color(0xFF7B5742)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF2E2D8)
val LightOnTertiaryContainer = Color(0xFF331D12)

val LightError = Color(0xFFC6362F)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF9DDDB)
val LightOnErrorContainer = Color(0xFF45100E)

val LightTextPrimary = Color(0xFF12151A)
val LightTextSecondary = Color(0xFF636B7A)

// One UI Grouped Conversation Card Palette (Pure White / Charcoal grouped rows with subtle unread & selection tints)
val LightConvRowBg = Color(0xFFFFFFFF)
val LightConvRowUnreadBg = Color(0xFFF2F7FE)
val LightConvRowSelectedBg = Color(0xFFDDE9FA)
val LightConvRowAdBg = Color(0xFFFDF3F2)
val LightConvRowBorder = Color(0xFFE6EAF2)

val DarkConvRowBg = Color(0xFF17181C)
val DarkConvRowUnreadBg = Color(0xFF1B2332)
val DarkConvRowSelectedBg = Color(0xFF203352)
val DarkConvRowAdBg = Color(0xFF261A1B)
val DarkConvRowBorder = Color(0xFF262932)

fun conversationRowContainerColor(
    isDark: Boolean,
    isSelected: Boolean,
    hasUnread: Boolean,
    isBlockedAd: Boolean = false
): Color = when {
    isSelected -> if (isDark) DarkConvRowSelectedBg else LightConvRowSelectedBg
    isBlockedAd -> if (isDark) DarkConvRowAdBg else LightConvRowAdBg
    hasUnread -> if (isDark) DarkConvRowUnreadBg else LightConvRowUnreadBg
    else -> if (isDark) DarkConvRowBg else LightConvRowBg
}

fun conversationRowBorderColor(
    isDark: Boolean,
    isSelected: Boolean,
    hasUnread: Boolean,
    isBlockedAd: Boolean = false
): Color = when {
    isSelected -> if (isDark) EmeraldPrimary else LightPrimary
    isBlockedAd -> if (isDark) AlertCrimsonContainer else LightErrorContainer
    hasUnread -> if (isDark) EmeraldContainer else LightPrimaryContainer
    else -> if (isDark) DarkConvRowBorder else LightConvRowBorder
}

// Solid Dim Light overlay base
val DimLightScrimBase = Color(0xFF000000)

fun securityLevelColor(level: Int): Color = when (level) {
    1 -> Color(0xFF636B7A)
    2 -> Color(0xFF3E6399)
    3 -> Color(0xFF1A63C9)
    4 -> Color(0xFF164D9E)
    else -> Color(0xFFC6362F)
}

/**
 * One UI Soft Pastel Tonal Avatar Pair (containerColor to contentColor) — refined, zero green, zero glare.
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFFDDE9FA) to Color(0xFF124285), // One UI Galaxy Blue
        Color(0xFFE5E1F7) to Color(0xFF352873), // One UI Soft Lavender
        Color(0xFFF3E6D8) to Color(0xFF5C3A1B), // One UI Warm Sand
        Color(0xFFF5DFDA) to Color(0xFF6B2D20), // One UI Soft Coral
        Color(0xFFF4DFE8) to Color(0xFF662242), // One UI Rose Mist
        Color(0xFFE2E8F0) to Color(0xFF283548)  // One UI Cool Slate
    )
    val darkPairs = listOf(
        Color(0xFF1E3252) to Color(0xFFBBD6FC), // One UI Dark Blue
        Color(0xFF2C2747) to Color(0xFFD6CFF7), // One UI Dark Lavender
        Color(0xFF3B2F23) to Color(0xFFF0DCC6), // One UI Dark Sand
        Color(0xFF422723) to Color(0xFFF5CFC8), // One UI Dark Coral
        Color(0xFF422634) to Color(0xFFF5CEE0), // One UI Dark Rose
        Color(0xFF272E3B) to Color(0xFFD1DAE8)  // One UI Dark Slate
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
