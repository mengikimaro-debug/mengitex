package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// SOLID FLAT ZERO-GLARE WHITE MILK / JET BLACK / CHERRY RED COLOR SYSTEM
// - Zero Dynamic Theme Colors (static fixed palette everywhere)
// - Zero Transparent / Translucent Backgrounds (100% solid opaque)
// - Warm Creamy White Milk Light Mode (#FAF7F2) with Espresso-Jet Ink & Cherry Red Accent
// - True Jet Black Dark Mode with Smoke Grey Primary & Surfaces, Cherry Red Accent
// ============================================================================

// Light Mode — Creamy White Milk (#FAF7F2) Canvas, Warm Oat Surfaces, Espresso-Jet Ink, Cherry Red Accent
val MatteLightBg = Color(0xFFFAF7F2)
val MatteLightSurface = Color(0xFFF3EEE6)
val MatteLightSurfaceLow = Color(0xFFECE6DC)
val MatteLightSurfaceContainer = Color(0xFFE4DDD1)
val MatteLightSurfaceHigh = Color(0xFFDAD1C3)
val MatteLightSurfaceHighest = Color(0xFFCFC4B4)
val MatteLightOutline = Color(0xFF6B6359)
val MatteLightOutlineVariant = Color(0xFFDDD5C9)

val MatteLightPrimary = Color(0xFF47423C) // Warm Espresso-Taupe Primary
val MatteLightOnPrimary = Color(0xFFFCFBF8) // Soft Milk-White on Primary
val MatteLightPrimaryContainer = Color(0xFFE8E1D6) // Warm Oat Milk Container
val MatteLightOnPrimaryContainer = Color(0xFF141210) // Deep Espresso-Jet Ink

val MatteLightSecondary = Color(0xFF2B2723) // Warm Charcoal Secondary
val MatteLightOnSecondary = Color(0xFFFCFBF8)
val MatteLightSecondaryContainer = Color(0xFFEEE8DF)
val MatteLightOnSecondaryContainer = Color(0xFF141210)

val MatteLightTertiary = Color(0xFFB8162C) // Cherry Red Accent
val MatteLightOnTertiary = Color(0xFFFCFBF8)
val MatteLightTertiaryContainer = Color(0xFFFAE6E8)
val MatteLightOnTertiaryContainer = Color(0xFF470610)

val MatteLightError = Color(0xFFB8162C) // Cherry Red Alert
val MatteLightOnError = Color(0xFFFCFBF8)
val MatteLightErrorContainer = Color(0xFFFAE6E8)
val MatteLightOnErrorContainer = Color(0xFF470610)

val MatteLightTextPrimary = Color(0xFF141210) // Deep Espresso-Jet Ink
val MatteLightTextSecondary = Color(0xFF5A534B) // Warm Taupe-Smoke
val MatteLightUnreadRow = Color(0xFFEFE7DB)
val MatteLightSelectedRow = Color(0xFFE0D6C7)

// Dark Matte — True Jet Black Canvas + Smoke Grey Primary & Surfaces + Cherry Red Accent
val MatteDarkBg = Color(0xFF050507) // Jet Black Canvas
val MatteDarkSurface = Color(0xFF191B20) // Smoke Grey Card Surface
val MatteDarkSurfaceLow = Color(0xFF202329) // Smoke Grey Well
val MatteDarkSurfaceContainer = Color(0xFF262A31) // Smoke Grey Container
val MatteDarkSurfaceHigh = Color(0xFF30353E) // Smoke Grey Elevated Control
val MatteDarkSurfaceHighest = Color(0xFF3C424D) // Smoke Grey High Contrast Surface
val MatteDarkOutline = Color(0xFF5D6472) // Smoke Grey Border
val MatteDarkOutlineVariant = Color(0xFF2E333C) // Smoke Grey Hairline

val MatteDarkPrimary = Color(0xFF9BA3B0) // Smoke Grey Primary
val MatteDarkOnPrimary = Color(0xFF0A0B0E) // Jet Black Ink on Smoke Grey
val MatteDarkPrimaryContainer = Color(0xFF323742) // Deep Smoke Grey Container
val MatteDarkOnPrimaryContainer = Color(0xFFF3F4F6)

val MatteDarkSecondary = Color(0xFF7D8593) // Mid Smoke Grey
val MatteDarkOnSecondary = Color(0xFF0A0B0E)
val MatteDarkSecondaryContainer = Color(0xFF282C34)
val MatteDarkOnSecondaryContainer = Color(0xFFE2E5EB)

val MatteDarkTertiary = Color(0xFFDE243C) // Cherry Red Accent
val MatteDarkOnTertiary = Color(0xFFFFFFFF)
val MatteDarkTertiaryContainer = Color(0xFF3D1018)
val MatteDarkOnTertiaryContainer = Color(0xFFFFE6EA)

val MatteDarkError = Color(0xFFFF6B78) // Cherry-Rose Alert
val MatteDarkOnError = Color(0xFF26060A)
val MatteDarkErrorContainer = Color(0xFF3A1218)
val MatteDarkOnErrorContainer = Color(0xFFFFDAD8)

val MatteDarkTextPrimary = Color(0xFFF3F4F6)
val MatteDarkTextSecondary = Color(0xFF9EA5B0) // Smoke Grey Text
val MatteDarkUnreadRow = Color(0xFF242830)
val MatteDarkSelectedRow = Color(0xFF323742)

// Solid Matte Delivered / RCS Accents (Warm Taupe / Smoke Grey, zero glare)
val MatteDeliveredAccentLight = Color(0xFF47423C)
val MatteDeliveredAccentOnPrimary = Color(0xFFE8E1D6)
val MatteDeliveredAccentDark = Color(0xFFC5CBD4)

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
 * Harmonious Matte White Milk, Warm Taupe, Jet Black & Cherry Red Avatar Pairs (zero glare).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFF221F1C) to Color(0xFFFAF7F2), // Espresso Jet + White Milk
        Color(0xFFE8E1D6) to Color(0xFF141210), // Warm Oat Milk + Deep Ink
        Color(0xFFFAE6E8) to Color(0xFF8C1022), // Soft Cherry Cream + Deep Cherry
        Color(0xFF47423C) to Color(0xFFFCFBF8), // Warm Taupe + Milk White
        Color(0xFFB8162C) to Color(0xFFFCFBF8), // Cherry Red + Milk White
        Color(0xFFDAD1C3) to Color(0xFF141210), // Almond Milk + Deep Ink
        Color(0xFFF3D9DC) to Color(0xFF6B0B19), // Rose Milk + Dark Cherry
        Color(0xFF332E29) to Color(0xFFF3EEE6)  // Roast Mocha + Cream Milk
    )
    val darkPairs = listOf(
        Color(0xFF282C34) to Color(0xFFF3F4F6), // Smoke Grey + Crisp White
        Color(0xFF42101A) to Color(0xFFFFD6DC), // Deep Cherry Velvet + Cherry Rose
        Color(0xFF1B1D22) to Color(0xFFD5D9E0), // Dark Jet-Smoke + Silver Smoke
        Color(0xFF5A1623) to Color(0xFFFFE6EA), // Cherry Wine + Rose White
        Color(0xFF333842) to Color(0xFFE6E9EE), // Slate Smoke + Pale Smoke
        Color(0xFF701423) to Color(0xFFFFFFFF), // Rich Cherry Red + Crisp White
        Color(0xFF22252B) to Color(0xFFB8BFC9), // Obsidian Smoke + Mist Grey
        Color(0xFF382026) to Color(0xFFF7CCD3)  // Smoked Burgundy + Soft Cherry
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
