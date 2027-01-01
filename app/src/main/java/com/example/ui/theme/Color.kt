package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// SOLID FLAT MATTE JET DARK BLUE PALETTE (ZERO GLARE, ZERO NEON)
// - Zero Dynamic Theme Colors (static fixed palette everywhere)
// - Zero Transparent / Translucent Backgrounds (100% solid opaque)
// - Signature Obsidian & Jet Dark Blue Dark Mode (#0C0D10 canvas, #12161E velvet navy surfaces,
//   Calm Matte Steel-Blue Primary #6E89AA, Deep Jet Dark Blue Container #162436)
// - Clean Calm Mist & Deep Jet Dark Blue Light Mode (#1B2E46)
// ============================================================================

// Light Mode — Soft Jet Smoke Off-White Canvas, Calm Smoke Surfaces, Deep Jet Smoke Ink
val MatteLightBg = Color(0xFFF5F5F6)
val MatteLightSurface = Color(0xFFECECEE)
val MatteLightSurfaceLow = Color(0xFFE3E4E7)
val MatteLightSurfaceContainer = Color(0xFFDADBDF)
val MatteLightSurfaceHigh = Color(0xFFD0D2D7)
val MatteLightSurfaceHighest = Color(0xFFC4C6CC)
val MatteLightOutline = Color(0xFF5D6068)
val MatteLightOutlineVariant = Color(0xFFD1D3D8)

val MatteLightPrimary = Color(0xFF1F2227) // Matte Jet Smoke Primary
val MatteLightOnPrimary = Color(0xFFF5F5F6) // Soft Off-White on Jet Smoke
val MatteLightPrimaryContainer = Color(0xFFE0E2E6) // Smoke Mist Container
val MatteLightOnPrimaryContainer = Color(0xFF14161A) // Deep Jet Smoke Ink

val MatteLightSecondary = Color(0xFF3E424A) // Gunmetal Smoke Secondary
val MatteLightOnSecondary = Color(0xFFF5F5F6)
val MatteLightSecondaryContainer = Color(0xFFE5E6EA) // Soft Smoke Container
val MatteLightOnSecondaryContainer = Color(0xFF1A1C21)

val MatteLightTertiary = Color(0xFF6B3E47) // Muted Smoke-Garnet Accent
val MatteLightOnTertiary = Color(0xFFFFFFFF)
val MatteLightTertiaryContainer = Color(0xFFECE1E3)
val MatteLightOnTertiaryContainer = Color(0xFF2E171C)

val MatteLightError = Color(0xFF8C2D3B) // Calm Muted Crimson Alert
val MatteLightOnError = Color(0xFFFFFFFF)
val MatteLightErrorContainer = Color(0xFFF0E1E4)
val MatteLightOnErrorContainer = Color(0xFF3B1218)

val MatteLightTextPrimary = Color(0xFF15171B) // Deep Jet Smoke Ink
val MatteLightTextSecondary = Color(0xFF4F535C) // Calm Smoke Grey
val MatteLightUnreadRow = Color(0xFFE2E4E9) // Soft Smoke Unread Row
val MatteLightSelectedRow = Color(0xFFD2D5DC) // Crisp Selected Smoke Row

// Calm Matte Grey-White Chat Chrome & Canvas (Light Mode)
val MatteLightGreyWhiteCanvas = Color(0xFFF2F3F5) // Soft Grey-White Chat Background
val MatteLightGreyWhiteBar = Color(0xFFE9EBEE) // Crisp Matte Grey-White Top Bar & Composer Dock
val MatteLightGreyWhiteInput = Color(0xFFFAFBFD) // Elevated Soft Grey-White Input Pill & Incoming Bubble

// Signature Jet Black Dark Mode — Pure Jet Black Canvas + Neutral Gray Options + Blue White Selected Accents
val MatteDarkBg = Color(0xFF0A0A0B) // Pure Matte Jet Black Canvas
val MatteDarkSurface = Color(0xFF141416) // Soft Jet Black Surface
val MatteDarkSurfaceLow = Color(0xFF1C1C1F) // Neutral Dark Gray Option Well
val MatteDarkSurfaceContainer = Color(0xFF232327) // Matte Gray Container
val MatteDarkSurfaceHigh = Color(0xFF2C2C31) // Elevated Gray Control / Unselected Option
val MatteDarkSurfaceHighest = Color(0xFF36363C) // Crisp Gray Highlight
val MatteDarkOutline = Color(0xFF52525B) // Clean Neutral Gray Edge
val MatteDarkOutlineVariant = Color(0xFF2B2B30) // Subtle Matte Gray Hairline

val MatteDarkPrimary = Color(0xFFD6E7FF) // Crisp Blue White Selected Accent
val MatteDarkOnPrimary = Color(0xFF0A1422) // Deep Jet Ink on Blue White
val MatteDarkPrimaryContainer = Color(0xFF1F2D3F) // Deep Blue-Slate Selected/Outgoing Container
val MatteDarkOnPrimaryContainer = Color(0xFFEAF3FF) // Clean Ice Blue-White Ink

val MatteDarkSecondary = Color(0xFF7B7F88) // Neutral Slate Gray Option Secondary
val MatteDarkOnSecondary = Color(0xFFF4F6F9)
val MatteDarkSecondaryContainer = Color(0xFF25262B) // Neutral Gray Option Container
val MatteDarkOnSecondaryContainer = Color(0xFFE4E6EB)

val MatteDarkTertiary = Color(0xFFA85566) // Muted Dusty Burgundy-Rose Accent
val MatteDarkOnTertiary = Color(0xFFFBF5F6)
val MatteDarkTertiaryContainer = Color(0xFF2B181E)
val MatteDarkOnTertiaryContainer = Color(0xFFE6CCD2)

val MatteDarkError = Color(0xFFB85463) // Calm Muted Crimson Alert
val MatteDarkOnError = Color(0xFFFAF3F4)
val MatteDarkErrorContainer = Color(0xFF2E161C)
val MatteDarkOnErrorContainer = Color(0xFFECD0D5)

val MatteDarkTextPrimary = Color(0xFFF1F3F6) // Crisp Soft White-Gray Text
val MatteDarkTextSecondary = Color(0xFF9B9FA8) // Calm Neutral Gray Option Text
val MatteDarkUnreadRow = Color(0xFF1B1B1F) // Quiet Neutral Gray Unread Row
val MatteDarkSelectedRow = Color(0xFF213044) // Clear Blue-White Tinted Selected Row

// Solid Matte Delivered / RCS Accents (Jet Smoke Light / Blue White Dark)
val MatteDeliveredAccentLight = Color(0xFF1F2227)
val MatteDeliveredAccentOnPrimary = Color(0xFFE0E2E6)
val MatteDeliveredAccentDark = Color(0xFFD6E7FF)

// Neon Cherry Red Smooth Sending Loader Palette
val NeonCherryRed = Color(0xFFFF1744)
val NeonCherryRedGlow = Color(0xFFFF4D6D)
val NeonCherryRedCore = Color(0xFFFF9EB0)
val NeonCherryRedTrack = Color(0x3DFF1744)

// ============================================================================
// SOLID MATTE COMPATIBILITY TOKENS (mapped directly to Jet Black / Smoke Grey / Cherry Red)
// ============================================================================

val SilkPearlBg = MatteLightBg
val SilkPorcelainCard = MatteLightSurface
val SilkCloudWell = MatteLightSurfaceLow
val SilkCloudBorder = MatteLightOutlineVariant
val SilkEmerald = MatteLightPrimary
val SilkEmeraldDeep = Color(0xFF30353E)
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
val AuraMintOnline = Color(0xFF9BA3B0)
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
 * Calm matte Jet Dark Blue, muted steel, slate, and deep burgundy avatar pairs (zero glare).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFF1F2227) to Color(0xFFF5F5F6), // Jet Smoke + Off-White
        Color(0xFFDCDEE3) to Color(0xFF15171B), // Smoke Mist + Deep Ink
        Color(0xFF34373F) to Color(0xFFF4F4F6), // Gunmetal Smoke + Off-White
        Color(0xFFE4E5E9) to Color(0xFF1F2227), // Pale Smoke + Jet Ink
        Color(0xFF4A4E57) to Color(0xFFF5F5F6), // Ash Smoke + Crisp Mist
        Color(0xFFECE1E3) to Color(0xFF522830), // Smoke Rose + Deep Garnet
        Color(0xFF282B32) to Color(0xFFECECEE), // Charcoal Smoke + Soft Off-White
        Color(0xFFD5D7DD) to Color(0xFF1A1C21)  // Silver Smoke + Jet Smoke Ink
    )
    val darkPairs = listOf(
        Color(0xFF26262B) to Color(0xFFE8F1FF), // Charcoal Gray + Blue White
        Color(0xFF1F2D3F) to Color(0xFFDCEBFF), // Deep Blue-Slate + Ice White
        Color(0xFF2E2E34) to Color(0xFFF1F3F6), // Neutral Slate Gray + Soft White
        Color(0xFF222831) to Color(0xFFD6E7FF), // Dark Pewter + Blue White
        Color(0xFF333338) to Color(0xFFEAECEF), // Graphite Gray + Crisp Mist
        Color(0xFF2A2630) to Color(0xFFE2E6F2), // Smoke Slate + Pale Ice
        Color(0xFF1D2430) to Color(0xFFDDEAFF), // Jet Slate + Soft Blue-White
        Color(0xFF292B30) to Color(0xFFD6E2F5)  // Ash Gray + Calm Blue-White
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
