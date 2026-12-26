package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// SOLID FLAT ZERO-GLARE JET SMOKE BLACK / SMOKED SILVER / CRIMSON SYSTEM
// - Zero Dynamic Theme Colors (static fixed palette everywhere)
// - Zero Transparent / Translucent Backgrounds (100% solid opaque)
// - Signature Jet Smoke Black Dark Mode (#0C0D10) with Stepped Smoked Charcoal Surfaces,
//   Brushed Smoke Silver Primary (#DCE1E9) & Refined Crimson Accent (#E53955)
// - Clean Alabaster-Graphite Light Mode fallback when explicitly chosen in Settings
// ============================================================================

// Light Mode — Clean Alabaster Canvas, Cool Graphite Surfaces, Jet Mamba Ink, Venom Crimson Accent
val MatteLightBg = Color(0xFFF6F7F9)
val MatteLightSurface = Color(0xFFECEEF2)
val MatteLightSurfaceLow = Color(0xFFE3E6EC)
val MatteLightSurfaceContainer = Color(0xFFD9DDE5)
val MatteLightSurfaceHigh = Color(0xFFCFD4DE)
val MatteLightSurfaceHighest = Color(0xFFC2C8D4)
val MatteLightOutline = Color(0xFF5A606E)
val MatteLightOutlineVariant = Color(0xFFD0D5DF)

val MatteLightPrimary = Color(0xFF14161B) // Deep Jet Smoke Primary
val MatteLightOnPrimary = Color(0xFFF8F9FB) // Crisp White on Jet Smoke
val MatteLightPrimaryContainer = Color(0xFFDFE3EB) // Cool Platinum Container
val MatteLightOnPrimaryContainer = Color(0xFF0B0C0F) // Jet Smoke Ink

val MatteLightSecondary = Color(0xFF2B2F38) // Gunmetal Secondary
val MatteLightOnSecondary = Color(0xFFF8F9FB)
val MatteLightSecondaryContainer = Color(0xFFE6E9F0)
val MatteLightOnSecondaryContainer = Color(0xFF0B0C0F)

val MatteLightTertiary = Color(0xFFC21432) // Venom Crimson Accent
val MatteLightOnTertiary = Color(0xFFFFFFFF)
val MatteLightTertiaryContainer = Color(0xFFFBE4E8)
val MatteLightOnTertiaryContainer = Color(0xFF470610)

val MatteLightError = Color(0xFFC21432) // Venom Crimson Alert
val MatteLightOnError = Color(0xFFFFFFFF)
val MatteLightErrorContainer = Color(0xFFFBE4E8)
val MatteLightOnErrorContainer = Color(0xFF470610)

val MatteLightTextPrimary = Color(0xFF0B0C0F) // Pitch Mamba Ink
val MatteLightTextSecondary = Color(0xFF4F5563) // Gunmetal Smoke
val MatteLightUnreadRow = Color(0xFFE2E6EE)
val MatteLightSelectedRow = Color(0xFFD3D8E4)

// Signature Jet Smoke Black Dark Mode — Deep Velvet Smoke Canvas + Stepped Charcoal Surfaces + Smoked Silver & Crimson
val MatteDarkBg = Color(0xFF0C0D10) // Jet Smoke Black Canvas
val MatteDarkSurface = Color(0xFF15171C) // Smoked Charcoal Card Surface
val MatteDarkSurfaceLow = Color(0xFF1C1F26) // Jet Smoke Well
val MatteDarkSurfaceContainer = Color(0xFF22262E) // Smoked Graphite Container
val MatteDarkSurfaceHigh = Color(0xFF2A2F39) // Elevated Smoke Control
val MatteDarkSurfaceHighest = Color(0xFF343A46) // High Contrast Smoke Pill
val MatteDarkOutline = Color(0xFF525967) // Brushed Smoke Edge
val MatteDarkOutlineVariant = Color(0xFF2B303A) // Delicate Smoke Hairline

val MatteDarkPrimary = Color(0xFFDCE1E9) // Brushed Smoked-Silver Primary
val MatteDarkOnPrimary = Color(0xFF0C0D10) // Jet Smoke Ink on Silver
val MatteDarkPrimaryContainer = Color(0xFF252A33) // Smoked Slate Outgoing & Active Pill
val MatteDarkOnPrimaryContainer = Color(0xFFF3F5F8) // Clean Alabaster Ink

val MatteDarkSecondary = Color(0xFF9AA3B2) // Silver Smoke Secondary
val MatteDarkOnSecondary = Color(0xFF0C0D10)
val MatteDarkSecondaryContainer = Color(0xFF1E2128)
val MatteDarkOnSecondaryContainer = Color(0xFFDDE2EB)

val MatteDarkTertiary = Color(0xFFE53955) // Refined Smoky Crimson Accent
val MatteDarkOnTertiary = Color(0xFFFFFFFF)
val MatteDarkTertiaryContainer = Color(0xFF34101A)
val MatteDarkOnTertiaryContainer = Color(0xFFFFE2E7)

val MatteDarkError = Color(0xFFFF5572) // Smoky Rose-Crimson Alert
val MatteDarkOnError = Color(0xFF21050B)
val MatteDarkErrorContainer = Color(0xFF36111B)
val MatteDarkOnErrorContainer = Color(0xFFFFD8DF)

val MatteDarkTextPrimary = Color(0xFFF2F4F7) // Crisp Calm Off-White
val MatteDarkTextSecondary = Color(0xFF97A0AF) // Balanced Smoke Pewter Secondary
val MatteDarkUnreadRow = Color(0xFF1C2028) // Distinct Raised Smoke Unread Row
val MatteDarkSelectedRow = Color(0xFF29303C) // Crisp Smoked-Slate Selected Row

// Solid Matte Delivered / RCS Accents (Jet Smoke Graphite / Brushed Silver)
val MatteDeliveredAccentLight = Color(0xFF14161B)
val MatteDeliveredAccentOnPrimary = Color(0xFFE6E9F0)
val MatteDeliveredAccentDark = Color(0xFFCCD3DF)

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
 * Harmonious Jet Smoke Black, Smoked Slate & Soft Crimson Avatar Pairs (zero glare).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFF14161B) to Color(0xFFF6F7F9), // Jet Smoke + Alabaster
        Color(0xFFDFE3EB) to Color(0xFF0B0C0F), // Platinum Mist + Pitch Ink
        Color(0xFFFBE4E8) to Color(0xFF8C1022), // Soft Crimson + Deep Wine
        Color(0xFF2B2F38) to Color(0xFFF8F9FB), // Gunmetal + Crisp White
        Color(0xFFC21432) to Color(0xFFFFFFFF), // Crimson + White
        Color(0xFFCFD4DE) to Color(0xFF0B0C0F), // Silver Mist + Pitch Ink
        Color(0xFF22252D) to Color(0xFFE3E6EC), // Smoked Slate + Cool Mist
        Color(0xFF4A121D) to Color(0xFFFBE4E8)  // Deep Garnet + Rose White
    )
    val darkPairs = listOf(
        Color(0xFF232730) to Color(0xFFF2F4F7), // Smoked Charcoal + Soft White
        Color(0xFF381620) to Color(0xFFFFD8DF), // Smoky Rose + Blush
        Color(0xFF1B1E25) to Color(0xFFDCE1E9), // Jet Smoke + Smoked Silver
        Color(0xFF451926) to Color(0xFFFFE6EC), // Deep Berry Smoke + Ivory Rose
        Color(0xFF2D333E) to Color(0xFFEAEEF5), // Slate Smoke + Crisp White
        Color(0xFF6B1E30) to Color(0xFFFFFFFF), // Rich Smoky Crimson + White
        Color(0xFF20242C) to Color(0xFFBFC7D4), // Stealth Smoke + Pewter Silver
        Color(0xFF312028) to Color(0xFFF8D0D8)  // Smoked Plum + Soft Rose
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
