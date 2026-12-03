package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// SOLID FLAT ZERO-GLARE MATTE COLOR SYSTEM
// - Zero Dynamic Theme Colors (static fixed palette everywhere)
// - Zero Transparent / Translucent Backgrounds (100% solid opaque)
// - Zero Glare / Shine (muted ash-stone light & flat charcoal dark, no white/neon)
// ============================================================================

// Light Matte — Cool Mist Ocean-Stone & Deep Ocean Teal + Pine Sage (zero glare, clean colorful separation)
val MatteLightBg = Color(0xFFAEB8BD)
val MatteLightSurface = Color(0xFFC9D1D4)
val MatteLightSurfaceLow = Color(0xFFBCC5CA)
val MatteLightSurfaceContainer = Color(0xFFA3AEB4)
val MatteLightSurfaceHigh = Color(0xFF96A2A8)
val MatteLightSurfaceHighest = Color(0xFF88959C)
val MatteLightOutline = Color(0xFF5A666D)
val MatteLightOutlineVariant = Color(0xFF8D999F)

val MatteLightPrimary = Color(0xFF175566)
val MatteLightOnPrimary = Color(0xFFD5E1E4)
val MatteLightPrimaryContainer = Color(0xFF99BDC7)
val MatteLightOnPrimaryContainer = Color(0xFF0A2830)

val MatteLightSecondary = Color(0xFF285847)
val MatteLightOnSecondary = Color(0xFFD5E2DC)
val MatteLightSecondaryContainer = Color(0xFFA0C2B5)
val MatteLightOnSecondaryContainer = Color(0xFF0C261D)

val MatteLightTertiary = Color(0xFF7D4B2D)
val MatteLightOnTertiary = Color(0xFFE3D8D1)
val MatteLightTertiaryContainer = Color(0xFFCDB3A3)
val MatteLightOnTertiaryContainer = Color(0xFF2E1709)

val MatteLightError = Color(0xFF8C3234)
val MatteLightOnError = Color(0xFFE6D7D7)
val MatteLightErrorContainer = Color(0xFFCFA8A9)
val MatteLightOnErrorContainer = Color(0xFF380E10)

val MatteLightTextPrimary = Color(0xFF10171C)
val MatteLightTextSecondary = Color(0xFF38454D)
val MatteLightUnreadRow = Color(0xFFB3CBD1)
val MatteLightSelectedRow = Color(0xFF98BBC4)

// Dark Matte — Strict Two-Tone Palette: Deep Dark App Background + Neutral Gray Front Surfaces (zero glare)
val MatteDarkBg = Color(0xFF0A0B0D)
val MatteDarkSurface = Color(0xFF383B40)
val MatteDarkSurfaceLow = Color(0xFF383B40)
val MatteDarkSurfaceContainer = Color(0xFF42464C)
val MatteDarkSurfaceHigh = Color(0xFF4B5057)
val MatteDarkSurfaceHighest = Color(0xFF555B63)
val MatteDarkOutline = Color(0xFF6B717A)
val MatteDarkOutlineVariant = Color(0xFF4A4E55)

val MatteDarkPrimary = Color(0xFFC2C7CE)
val MatteDarkOnPrimary = Color(0xFF121417)
val MatteDarkPrimaryContainer = Color(0xFF4B5057)
val MatteDarkOnPrimaryContainer = Color(0xFFE6E9EE)

val MatteDarkSecondary = Color(0xFFA9AFB8)
val MatteDarkOnSecondary = Color(0xFF141619)
val MatteDarkSecondaryContainer = Color(0xFF42464C)
val MatteDarkOnSecondaryContainer = Color(0xFFE2E5EA)

val MatteDarkTertiary = Color(0xFFB4BAC2)
val MatteDarkOnTertiary = Color(0xFF141619)
val MatteDarkTertiaryContainer = Color(0xFF454950)
val MatteDarkOnTertiaryContainer = Color(0xFFE4E7EC)

val MatteDarkError = Color(0xFFD08A8A)
val MatteDarkOnError = Color(0xFF261010)
val MatteDarkErrorContainer = Color(0xFF484C53)
val MatteDarkOnErrorContainer = Color(0xFFEAECEF)

val MatteDarkTextPrimary = Color(0xFFE4E7EC)
val MatteDarkTextSecondary = Color(0xFFB4BAC3)
val MatteDarkUnreadRow = Color(0xFF44484F)
val MatteDarkSelectedRow = Color(0xFF525760)

// Solid Matte Delivered / RCS Accents (zero bright neon/white)
val MatteDeliveredAccentLight = Color(0xFF245946)
val MatteDeliveredAccentOnPrimary = Color(0xFFAED4C2)
val MatteDeliveredAccentDark = Color(0xFFD0D5DC)

// ============================================================================
// SOLID MATTE COMPATIBILITY TOKENS (mapped directly to fixed matte scheme)
// ============================================================================

val SilkPearlBg = MatteLightBg
val SilkPorcelainCard = MatteLightSurface
val SilkCloudWell = MatteLightSurfaceLow
val SilkCloudBorder = MatteLightOutlineVariant
val SilkEmerald = MatteLightPrimary
val SilkEmeraldDeep = Color(0xFF134451)
val SilkEmeraldSoft = MatteLightPrimaryContainer
val SilkEmeraldUnread = MatteLightUnreadRow
val SilkChampagne = MatteLightTertiary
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
val AtelierOchre = MatteLightTertiary

val AuraAquaPrimary = MatteLightPrimary
val AuraAquaDeep = SilkEmeraldDeep
val AuraAquaOnPrimary = MatteLightOnPrimary
val AuraAquaContainer = MatteDarkPrimaryContainer
val AuraAquaOnContainer = MatteDarkOnPrimaryContainer
val AuraCoralAccent = MatteLightTertiary
val AuraMintOnline = Color(0xFF4F8871)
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

val ShieldAmber = MatteDarkTertiary
val ShieldAmberOn = MatteDarkOnTertiary
val ShieldAmberContainer = MatteDarkTertiaryContainer
val ShieldAmberOnContainer = MatteDarkOnTertiaryContainer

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
 * Harmonious Matte Avatar Pairs (rich muted ocean, sage, terracotta, plum, cobalt & olive tones — zero glare).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFFB5CBD2) to Color(0xFF10303B), // Matte Ocean Slate
        Color(0xFFB7CEBE) to Color(0xFF133322), // Matte Forest Sage
        Color(0xFFD6BFB0) to Color(0xFF382012), // Matte Terracotta Clay
        Color(0xFFCBBCC9) to Color(0xFF331D30), // Matte Dusty Plum
        Color(0xFFB1CDCE) to Color(0xFF103133), // Matte Seafoam Teal
        Color(0xFFBEC2D4) to Color(0xFF1B213B), // Matte Slate Indigo
        Color(0xFFC8C9B0) to Color(0xFF2B2C13), // Matte Moss Olive
        Color(0xFFD2C0BA) to Color(0xFF351F19)  // Matte Warm Rose-Clay
    )
    val darkPairs = listOf(
        Color(0xFF4A4E55) to Color(0xFFE4E7EC),
        Color(0xFF4F535A) to Color(0xFFE4E7EC),
        Color(0xFF464A50) to Color(0xFFE4E7EC),
        Color(0xFF535860) to Color(0xFFE4E7EC)
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
