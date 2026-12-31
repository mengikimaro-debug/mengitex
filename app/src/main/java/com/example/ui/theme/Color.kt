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

// Light Mode — Calm Cool Mist Canvas, Pure White Cards, Matte Jet Dark Blue Primary
val MatteLightBg = Color(0xFFF4F6F9)
val MatteLightSurface = Color(0xFFFFFFFF)
val MatteLightSurfaceLow = Color(0xFFEBEEF3)
val MatteLightSurfaceContainer = Color(0xFFE2E6EE)
val MatteLightSurfaceHigh = Color(0xFFD6DCE6)
val MatteLightSurfaceHighest = Color(0xFFC8D0DC)
val MatteLightOutline = Color(0xFF566376)
val MatteLightOutlineVariant = Color(0xFFD8DFE9)

val MatteLightPrimary = Color(0xFF1B2E46) // Calm Matte Jet Dark Blue
val MatteLightOnPrimary = Color(0xFFF5F7FA) // Soft Off-White on Jet Dark Blue
val MatteLightPrimaryContainer = Color(0xFFDCE3EC) // Muted Mist-Navy Container
val MatteLightOnPrimaryContainer = Color(0xFF111E2E) // Deep Jet Navy Ink

val MatteLightSecondary = Color(0xFF334963) // Muted Steel Slate-Blue
val MatteLightOnSecondary = Color(0xFFF5F7FA)
val MatteLightSecondaryContainer = Color(0xFFE3E8EF) // Soft Cool Slate Container
val MatteLightOnSecondaryContainer = Color(0xFF142130)

val MatteLightTertiary = Color(0xFF8A384A) // Understated Muted Burgundy-Rose
val MatteLightOnTertiary = Color(0xFFFFFFFF)
val MatteLightTertiaryContainer = Color(0xFFF2E3E7)
val MatteLightOnTertiaryContainer = Color(0xFF3D141D)

val MatteLightError = Color(0xFF912F40) // Calm Deep Crimson Alert
val MatteLightOnError = Color(0xFFFFFFFF)
val MatteLightErrorContainer = Color(0xFFF3E2E5)
val MatteLightOnErrorContainer = Color(0xFF40101A)

val MatteLightTextPrimary = Color(0xFF101824) // Deep Jet Navy Ink
val MatteLightTextSecondary = Color(0xFF4A5568) // Balanced Cool Slate
val MatteLightUnreadRow = Color(0xFFE8EDF4) // Subtle Jet-Mist Unread Row
val MatteLightSelectedRow = Color(0xFFD4DDE9) // Calm Selected Navy-Mist Row

// Signature Jet Dark Blue Dark Mode — Deep Obsidian Canvas + Matte Velvet Navy Surfaces + Calm Steel-Blue
val MatteDarkBg = Color(0xFF0C0D10) // Deep Obsidian Canvas
val MatteDarkSurface = Color(0xFF12161E) // Matte Jet Dark Blue Surface
val MatteDarkSurfaceLow = Color(0xFF171C26) // Quiet Deep Navy Well
val MatteDarkSurfaceContainer = Color(0xFF1C2330) // Matte Midnight Container
val MatteDarkSurfaceHigh = Color(0xFF232B3B) // Soft Elevated Navy Control
val MatteDarkSurfaceHighest = Color(0xFF2B3548) // Calm Active Pill
val MatteDarkOutline = Color(0xFF3E4B63) // Muted Steel-Navy Edge
val MatteDarkOutlineVariant = Color(0xFF1F2735) // Whisper Midnight Hairline

val MatteDarkPrimary = Color(0xFF6E89AA) // Calm Matte Steel-Blue (Zero Glow)
val MatteDarkOnPrimary = Color(0xFF0A1018) // Deep Jet Ink on Steel-Blue
val MatteDarkPrimaryContainer = Color(0xFF162436) // Deep Jet Dark Blue Outgoing & Active Pill
val MatteDarkOnPrimaryContainer = Color(0xFFD6DFEB) // Calm Soft Mist Ink

val MatteDarkSecondary = Color(0xFF5D768E) // Muted Slate Blue-Grey Secondary
val MatteDarkOnSecondary = Color(0xFFF0F4F8)
val MatteDarkSecondaryContainer = Color(0xFF151E2A) // Deep Calm Slate Container
val MatteDarkOnSecondaryContainer = Color(0xFFC5D0DE)

val MatteDarkTertiary = Color(0xFFA85566) // Muted Dusty Burgundy-Rose Accent
val MatteDarkOnTertiary = Color(0xFFFBF5F6)
val MatteDarkTertiaryContainer = Color(0xFF2B181E)
val MatteDarkOnTertiaryContainer = Color(0xFFE6CCD2)

val MatteDarkError = Color(0xFFB85463) // Calm Muted Crimson Alert
val MatteDarkOnError = Color(0xFFFAF3F4)
val MatteDarkErrorContainer = Color(0xFF2E161C)
val MatteDarkOnErrorContainer = Color(0xFFECD0D5)

val MatteDarkTextPrimary = Color(0xFFE8EDF3) // Calm Soft Off-White (Zero Glare)
val MatteDarkTextSecondary = Color(0xFF8A97A9) // Cool Muted Steel-Grey Secondary
val MatteDarkUnreadRow = Color(0xFF151E2C) // Deep Matte Jet-Blue Unread Row
val MatteDarkSelectedRow = Color(0xFF1E2B40) // Clear Matte Jet-Blue Selected Row

// Solid Matte Delivered / RCS Accents (Matte Jet Dark Blue / Calm Steel-Blue)
val MatteDeliveredAccentLight = Color(0xFF1B2E46)
val MatteDeliveredAccentOnPrimary = Color(0xFFDCE3EC)
val MatteDeliveredAccentDark = Color(0xFF6E89AA)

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
        Color(0xFF1B2E46) to Color(0xFFF2F5F9), // Jet Dark Blue + Mist White
        Color(0xFFDCE3EC) to Color(0xFF142235), // Soft Navy Mist + Deep Ink
        Color(0xFF2C3E50) to Color(0xFFF1F4F8), // Matte Steel Navy + Off-White
        Color(0xFFE4E9F0) to Color(0xFF1E2B3B), // Cool Slate + Jet Navy
        Color(0xFF3A4B60) to Color(0xFFF4F6F9), // Dusty Denim + Crisp Mist
        Color(0xFFF0E1E5) to Color(0xFF5C2230), // Muted Rose Mist + Deep Burgundy
        Color(0xFF233245) to Color(0xFFE8EDF3), // Midnight Blue + Soft White
        Color(0xFFD8E0E9) to Color(0xFF192738)  // Brushed Mist + Jet Dark Blue
    )
    val darkPairs = listOf(
        Color(0xFF162436) to Color(0xFFC8D6E6), // Deep Jet Blue + Soft Mist
        Color(0xFF1C2B3D) to Color(0xFFD2DCE8), // Velvet Navy + Calm Silver-Blue
        Color(0xFF212B3A) to Color(0xFFBAC7D8), // Matte Slate + Cool Pewter
        Color(0xFF2D1E26) to Color(0xFFDFC4CB), // Muted Plum-Smoke + Soft Rose
        Color(0xFF192635) to Color(0xFFAEC0D6), // Stealth Jet Blue + Steel Mist
        Color(0xFF243447) to Color(0xFFDDE5EF), // Calm Denim + Soft White
        Color(0xFF1B2330) to Color(0xFFB5C2D2), // Quiet Midnight + Brushed Slate
        Color(0xFF2E222A) to Color(0xFFD8C2CB)  // Smoked Burgundy + Pale Mauve
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
