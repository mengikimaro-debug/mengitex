package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// SOLID FLAT ZERO-GLARE BLACK MAMBA / PLATINUM FANG / VENOM CRIMSON SYSTEM
// - Zero Dynamic Theme Colors (static fixed palette everywhere)
// - Zero Transparent / Translucent Backgrounds (100% solid opaque)
// - Signature Black Mamba Dark Mode (#040406) with Stepped Mamba-Scale Surfaces,
//   Brushed Platinum Fang Primary (#D6DBE4) & Venom Cherry-Crimson Accent (#E51A3C)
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

val MatteLightPrimary = Color(0xFF14161B) // Deep Black Mamba Primary
val MatteLightOnPrimary = Color(0xFFF8F9FB) // Crisp White on Black Mamba
val MatteLightPrimaryContainer = Color(0xFFDFE3EB) // Cool Platinum Container
val MatteLightOnPrimaryContainer = Color(0xFF0B0C0F) // Pitch Mamba Ink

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

// Signature Black Mamba Dark Mode — Pitch Obsidian Canvas + Stepped Mamba Scale Surfaces + Platinum Fang & Venom Crimson
val MatteDarkBg = Color(0xFF040406) // Black Mamba Pitch Obsidian Canvas
val MatteDarkSurface = Color(0xFF0F1014) // Mamba Scale Card Surface
val MatteDarkSurfaceLow = Color(0xFF15171C) // Mamba Obsidian Well
val MatteDarkSurfaceContainer = Color(0xFF1B1E24) // Mamba Graphite Container
val MatteDarkSurfaceHigh = Color(0xFF232730) // Elevated Mamba Control
val MatteDarkSurfaceHighest = Color(0xFF2C313C) // High Contrast Mamba Pill
val MatteDarkOutline = Color(0xFF4A505E) // Steely Mamba Fang Edge
val MatteDarkOutlineVariant = Color(0xFF22252D) // Subtle Scale Hairline

val MatteDarkPrimary = Color(0xFFD6DBE4) // Brushed Platinum Mamba Fang Primary
val MatteDarkOnPrimary = Color(0xFF040406) // Pitch Black Mamba Ink on Platinum
val MatteDarkPrimaryContainer = Color(0xFF1E222B) // Smoked Obsidian Outgoing & Active Pill
val MatteDarkOnPrimaryContainer = Color(0xFFF4F6FA) // Pure Ivory-Silver Ink

val MatteDarkSecondary = Color(0xFF8F98A8) // Gunmetal Mamba Silver
val MatteDarkOnSecondary = Color(0xFF040406)
val MatteDarkSecondaryContainer = Color(0xFF181B22)
val MatteDarkOnSecondaryContainer = Color(0xFFDDE2EB)

val MatteDarkTertiary = Color(0xFFE51A3C) // Venom Cherry-Crimson Strike
val MatteDarkOnTertiary = Color(0xFFFFFFFF)
val MatteDarkTertiaryContainer = Color(0xFF330A13)
val MatteDarkOnTertiaryContainer = Color(0xFFFFE2E7)

val MatteDarkError = Color(0xFFFF4D6A) // Venom Rose-Crimson Alert
val MatteDarkOnError = Color(0xFF1E0409)
val MatteDarkErrorContainer = Color(0xFF330B14)
val MatteDarkOnErrorContainer = Color(0xFFFFD6DD)

val MatteDarkTextPrimary = Color(0xFFF5F7FA) // Razor-Crisp Cool White
val MatteDarkTextSecondary = Color(0xFF8D95A5) // Mamba Pewter Secondary
val MatteDarkUnreadRow = Color(0xFF161920) // Distinct Raised Obsidian Unread Row
val MatteDarkSelectedRow = Color(0xFF242936) // Crisp Gunmetal Selected Row

// Solid Matte Delivered / RCS Accents (Black Mamba Graphite / Brushed Silver)
val MatteDeliveredAccentLight = Color(0xFF14161B)
val MatteDeliveredAccentOnPrimary = Color(0xFFE6E9F0)
val MatteDeliveredAccentDark = Color(0xFFC8D0DC)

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
 * Harmonious Black Mamba, Gunmetal Titanium & Venom Crimson Avatar Pairs (zero glare).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFF14161B) to Color(0xFFF6F7F9), // Black Mamba + Alabaster
        Color(0xFFDFE3EB) to Color(0xFF0B0C0F), // Platinum Mist + Pitch Ink
        Color(0xFFFBE4E8) to Color(0xFF8C1022), // Soft Crimson + Deep Venom
        Color(0xFF2B2F38) to Color(0xFFF8F9FB), // Gunmetal + Crisp White
        Color(0xFFC21432) to Color(0xFFFFFFFF), // Venom Crimson + White
        Color(0xFFCFD4DE) to Color(0xFF0B0C0F), // Silver Scale + Pitch Ink
        Color(0xFF22252D) to Color(0xFFE3E6EC), // Smoked Slate + Cool Mist
        Color(0xFF4A121D) to Color(0xFFFBE4E8)  // Deep Garnet + Rose White
    )
    val darkPairs = listOf(
        Color(0xFF1C1F27) to Color(0xFFF5F7FA), // Mamba Obsidian + Pure Silver
        Color(0xFF360B15) to Color(0xFFFFD6DF), // Venom Shadow + Crimson Rose
        Color(0xFF13151B) to Color(0xFFD6DBE4), // Pitch Scale + Brushed Platinum
        Color(0xFF4D101E) to Color(0xFFFFE6EC), // Mamba Blood + Ivory Rose
        Color(0xFF262A34) to Color(0xFFE8ECF4), // Gunmetal Fang + Crisp White
        Color(0xFF661224) to Color(0xFFFFFFFF), // Rich Venom Crimson + White
        Color(0xFF181B22) to Color(0xFFB5BDCB), // Stealth Carbon + Pewter Silver
        Color(0xFF2E1820) to Color(0xFFF8CCD5)  // Smoked Crimson + Soft Rose
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
