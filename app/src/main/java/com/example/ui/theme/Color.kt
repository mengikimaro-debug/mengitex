package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// SOLID FLAT ZERO-GLARE MATTE BLUE-GRAY COLOR SYSTEM
// - Zero Dynamic Theme Colors (static fixed palette everywhere)
// - Zero Transparent / Translucent Backgrounds (100% solid opaque)
// - Zero Glare / Shine (matte steel blue-gray light & obsidian blue-gray dark)
// ============================================================================

// Light Mode — Pure White (#FFFFFF) Canvas, Crisp Cool-White Surfaces & High-Contrast Fonts
val MatteLightBg = Color(0xFFFFFFFF)
val MatteLightSurface = Color(0xFFF5F7FA)
val MatteLightSurfaceLow = Color(0xFFEEF2F6)
val MatteLightSurfaceContainer = Color(0xFFE5EBF2)
val MatteLightSurfaceHigh = Color(0xFFD9E2EC)
val MatteLightSurfaceHighest = Color(0xFFCCD7E4)
val MatteLightOutline = Color(0xFF4B5C70)
val MatteLightOutlineVariant = Color(0xFFC8D3DF)

val MatteLightPrimary = Color(0xFF27496D)
val MatteLightOnPrimary = Color(0xFFFFFFFF)
val MatteLightPrimaryContainer = Color(0xFFD6E4F2)
val MatteLightOnPrimaryContainer = Color(0xFF0C2238)

val MatteLightSecondary = Color(0xFF475B70)
val MatteLightOnSecondary = Color(0xFFFFFFFF)
val MatteLightSecondaryContainer = Color(0xFFE1E8F0)
val MatteLightOnSecondaryContainer = Color(0xFF15222E)

val MatteLightTertiary = Color(0xFF6E4E37)
val MatteLightOnTertiary = Color(0xFFFFFFFF)
val MatteLightTertiaryContainer = Color(0xFFF3E4D8)
val MatteLightOnTertiaryContainer = Color(0xFF29180C)

val MatteLightError = Color(0xFFB3261E)
val MatteLightOnError = Color(0xFFFFFFFF)
val MatteLightErrorContainer = Color(0xFFF9DEDC)
val MatteLightOnErrorContainer = Color(0xFF410E0B)

val MatteLightTextPrimary = Color(0xFF0B1219)
val MatteLightTextSecondary = Color(0xFF364557)
val MatteLightUnreadRow = Color(0xFFE8F1FA)
val MatteLightSelectedRow = Color(0xFFD1E2F2)

// Dark Matte — Deep Dark App Background + Matte Blue-Gray Front Surfaces & Steel Accents
val MatteDarkBg = Color(0xFF0A0B0D)
val MatteDarkSurface = Color(0xFF363C44)
val MatteDarkSurfaceLow = Color(0xFF363C44)
val MatteDarkSurfaceContainer = Color(0xFF404750)
val MatteDarkSurfaceHigh = Color(0xFF4A525C)
val MatteDarkSurfaceHighest = Color(0xFF555E6A)
val MatteDarkOutline = Color(0xFF6C7684)
val MatteDarkOutlineVariant = Color(0xFF49515C)

val MatteDarkPrimary = Color(0xFF90A8BE)
val MatteDarkOnPrimary = Color(0xFF111B24)
val MatteDarkPrimaryContainer = Color(0xFF2E3F4F)
val MatteDarkOnPrimaryContainer = Color(0xFFDDE6EF)

val MatteDarkSecondary = Color(0xFFA7B5C4)
val MatteDarkOnSecondary = Color(0xFF1A222B)
val MatteDarkSecondaryContainer = Color(0xFF3D4854)
val MatteDarkOnSecondaryContainer = Color(0xFFE3EAF0)

val MatteDarkTertiary = Color(0xFFC4B6A6)
val MatteDarkOnTertiary = Color(0xFF262018)
val MatteDarkTertiaryContainer = Color(0xFF4C4339)
val MatteDarkOnTertiaryContainer = Color(0xFFEDE6DE)

val MatteDarkError = Color(0xFFDD8C91)
val MatteDarkOnError = Color(0xFF2D0D10)
val MatteDarkErrorContainer = Color(0xFF5C3236)
val MatteDarkOnErrorContainer = Color(0xFFF2DADC)

val MatteDarkTextPrimary = Color(0xFFE4E8EC)
val MatteDarkTextSecondary = Color(0xFFB4BDC7)
val MatteDarkUnreadRow = Color(0xFF34414F)
val MatteDarkSelectedRow = Color(0xFF3A4D61)

// Solid Matte Delivered / RCS Accents (Blue-Gray, zero glare)
val MatteDeliveredAccentLight = Color(0xFF3E5366)
val MatteDeliveredAccentOnPrimary = Color(0xFFB8CADB)
val MatteDeliveredAccentDark = Color(0xFF90A8BE)

// ============================================================================
// SOLID MATTE COMPATIBILITY TOKENS (mapped directly to fixed matte Blue-Gray scheme)
// ============================================================================

val SilkPearlBg = MatteLightBg
val SilkPorcelainCard = MatteLightSurface
val SilkCloudWell = MatteLightSurfaceLow
val SilkCloudBorder = MatteLightOutlineVariant
val SilkEmerald = MatteLightPrimary
val SilkEmeraldDeep = Color(0xFF2E4050)
val SilkEmeraldSoft = MatteLightPrimaryContainer
val SilkEmeraldUnread = MatteLightUnreadRow
val SilkChampagne = MatteLightSecondary
val SilkInk = MatteLightTextPrimary
val SilkSlateMuted = MatteLightTextSecondary
val SilkAmbientShadow = MatteLightBg
val SilkEmeraldGlow = MatteLightBg

val ObsidianBg = MatteDarkBg
val ObsidianSurface = MatteDarkSurface
val ObsidianSurfaceVariant = MatteDarkSurfaceContainer
val ObsidianSurfaceElevated = MatteDarkSurfaceHigh
val ObsidianSurfaceHighest = MatteDarkSurfaceHighest
val ObsidianOutline = MatteDarkOutline
val ObsidianDivider = MatteDarkOutlineVariant

val AuroraBaseTop = MatteDarkBg
val AuroraBaseMid = MatteDarkBg
val AuroraBaseBottom = MatteDarkBg
val AuroraTealCore = MatteLightPrimary
val AuroraTealBright = MatteDarkPrimary
val AuroraTealMid = SilkEmeraldDeep
val AuroraDeepBlue = MatteDarkSurface
val AuroraVeilDark = MatteDarkBg
val AuroraRimSheen = MatteDarkOutline
val AuroraBottomLift = MatteDarkSurface

val AtelierPaperBg = MatteLightBg
val AtelierPaperCard = MatteLightSurface
val AtelierPaperSand = MatteLightSurfaceLow
val AtelierPaperSandDeep = MatteLightSurfaceContainer
val AtelierInk = MatteLightTextPrimary
val AtelierInkSoft = MatteLightTextPrimary
val AtelierGraphite = MatteLightTextSecondary
val AtelierVermilion = MatteLightPrimary
val AtelierVermilionDeep = SilkEmeraldDeep
val AtelierVermilionTint = MatteLightUnreadRow
val AtelierAcidLime = MatteDarkPrimary
val AtelierAcidLimeInk = MatteDarkOnPrimary
val AtelierOchre = MatteLightSecondary

val AuraAquaPrimary = MatteLightPrimary
val AuraAquaDeep = SilkEmeraldDeep
val AuraAquaOnPrimary = MatteLightOnPrimary
val AuraAquaContainer = MatteDarkPrimaryContainer
val AuraAquaOnContainer = MatteDarkOnPrimaryContainer
val AuraCoralAccent = MatteLightSecondary
val AuraMintOnline = Color(0xFF7D95AB)
val AuraGlassSurface = MatteDarkSurface
val AuraGlassSurfaceRaised = MatteDarkSurfaceLow
val AuraGlassBevelTop = MatteDarkOutlineVariant
val AuraGlassBevelBottom = MatteDarkOutlineVariant

val EmeraldPrimary = MatteLightPrimary
val EmeraldOnPrimary = MatteLightOnPrimary
val EmeraldContainer = MatteDarkPrimaryContainer
val EmeraldOnContainer = MatteDarkOnPrimaryContainer

val CyberCyan = MatteDarkPrimary
val CyberCyanOn = MatteDarkOnPrimary
val CyberCyanContainer = MatteDarkPrimaryContainer
val CyberCyanOnContainer = MatteDarkOnPrimaryContainer

val ShieldAmber = MatteDarkSecondary
val ShieldAmberOn = MatteDarkOnSecondary
val ShieldAmberContainer = MatteDarkSecondaryContainer
val ShieldAmberOnContainer = MatteDarkOnSecondaryContainer

val AlertCrimson = MatteDarkError
val AlertCrimsonOn = MatteDarkOnError
val AlertCrimsonContainer = MatteDarkErrorContainer
val AlertCrimsonOnContainer = MatteDarkOnErrorContainer

val SoftTextPrimary = MatteDarkTextPrimary
val SoftTextSecondary = MatteDarkTextSecondary

val LightBg = MatteLightBg
val LightSurface = MatteLightSurface
val LightSurfaceLowest = MatteLightSurface
val LightSurfaceLow = MatteLightSurfaceLow
val LightSurfaceVariant = MatteLightSurfaceContainer
val LightSurfaceElevated = MatteLightSurfaceHigh
val LightSurfaceHighest = MatteLightSurfaceHighest
val LightOutline = MatteLightOutline
val LightOutlineVariant = MatteLightOutlineVariant

val LightPrimary = MatteLightPrimary
val LightOnPrimary = MatteLightOnPrimary
val LightPrimaryContainer = MatteLightPrimaryContainer
val LightOnPrimaryContainer = MatteLightOnPrimaryContainer

val LightSecondary = MatteLightSecondary
val LightOnSecondary = MatteLightOnSecondary
val LightSecondaryContainer = MatteLightSecondaryContainer
val LightOnSecondaryContainer = MatteLightOnSecondaryContainer

val LightTertiary = MatteLightTertiary
val LightOnTertiary = MatteLightOnTertiary
val LightTertiaryContainer = MatteLightTertiaryContainer
val LightOnTertiaryContainer = MatteLightOnTertiaryContainer

val LightError = MatteLightError
val LightOnError = MatteLightOnError
val LightErrorContainer = MatteLightErrorContainer
val LightOnErrorContainer = MatteLightOnErrorContainer

val LightTextPrimary = MatteLightTextPrimary
val LightTextSecondary = MatteLightTextSecondary

val DimLightScrimBase = MatteDarkBg

// Chat Screen Solid Matte Tokens
val ChatDarkCanvasBg = MatteDarkBg
val ChatDarkIncomingBubble = MatteDarkSurface
val ChatDarkOutgoingBubble = MatteDarkPrimaryContainer
val ChatOutgoingGradStart = MatteLightPrimary
val ChatOutgoingGradEnd = MatteLightPrimary

// Static single primary color for security level indicators (zero dynamic color shifting)
fun securityLevelColor(level: Int, isDark: Boolean = false): Color =
    if (isDark) MatteDarkPrimary else MatteLightPrimary

// Solid Matte Conversation Row Palette (100% opaque, zero dynamic theme tinting)
val LightConvRowBg = MatteLightSurface
val LightConvRowAdBg = MatteLightErrorContainer
val DarkConvRowAdBg = MatteDarkErrorContainer

@Composable
fun conversationRowContainerColor(
    isSelected: Boolean = false,
    isBlockedAd: Boolean = false,
    hasUnread: Boolean = false,
    isDark: Boolean = false,
    securityLevel: Int = 4
): Color = when {
    isSelected -> if (isDark) MatteDarkSelectedRow else MatteLightSelectedRow
    isBlockedAd -> if (isDark) DarkConvRowAdBg else LightConvRowAdBg
    hasUnread -> if (isDark) MatteDarkUnreadRow else MatteLightUnreadRow
    else -> if (isDark) MatteDarkSurface else MatteLightSurface
}

@Composable
fun conversationRowBorderColor(
    isSelected: Boolean = false,
    isBlockedAd: Boolean = false,
    hasUnread: Boolean = false,
    isDark: Boolean = false,
    securityLevel: Int = 4
): Color = when {
    isSelected -> if (isDark) MatteDarkPrimary else MatteLightPrimary
    isBlockedAd -> if (isDark) MatteDarkError else MatteLightError
    else -> if (isDark) MatteDarkOutlineVariant else MatteLightOutlineVariant
}

/**
 * Harmonious Matte Blue-Gray & Cool Slate Avatar Pairs (zero glare, zero green).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFFD9E6F4) to Color(0xFF10253B), // Crisp Steel Blue
        Color(0xFFE3E8EE) to Color(0xFF18222D), // Crisp Graphite Slate
        Color(0xFFDEE3F3) to Color(0xFF161F3B), // Crisp Storm Indigo-Slate
        Color(0xFFEBE7E0) to Color(0xFF2B251E), // Crisp Warm Stone
        Color(0xFFDCEBF2) to Color(0xFF102A38), // Crisp Ice Pewter
        Color(0xFFEFE3E9) to Color(0xFF381C29), // Crisp Dusty Rose-Slate
        Color(0xFFF0E6DA) to Color(0xFF332314), // Crisp Sand Slate
        Color(0xFFE1E8F0) to Color(0xFF152434)  // Crisp Cool Slate
    )
    val darkPairs = listOf(
        Color(0xFF2D3D4D) to Color(0xFFAEC4DA), // Dark Matte Steel Blue-Gray
        Color(0xFF373F4A) to Color(0xFFC0CAD6), // Dark Matte Graphite Slate
        Color(0xFF32394D) to Color(0xFFB4BFE0), // Dark Matte Storm Slate-Blue
        Color(0xFF423E39) to Color(0xFFD1CAC2), // Dark Matte Warm Stone-Gray
        Color(0xFF2B3E47) to Color(0xFFA9C5D4), // Dark Matte Mist Pewter
        Color(0xFF45363E) to Color(0xFFD6BCC9), // Dark Matte Dusty Slate-Plum
        Color(0xFF453C33) to Color(0xFFD6C6B6), // Dark Matte Driftwood Gray
        Color(0xFF34414D) to Color(0xFFB8C7D6)  // Dark Matte Ash Blue-Gray
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
