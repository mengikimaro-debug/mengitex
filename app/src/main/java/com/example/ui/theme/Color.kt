package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// Authentic Samsung One UI 7 / 8 Pure Neutral Surfaces (Crisp Masculine Minimalism)
val ObsidianBg = Color(0xFF000000)
val ObsidianSurface = Color(0xFF15171B)
val ObsidianSurfaceVariant = Color(0xFF1F2228)
val ObsidianSurfaceElevated = Color(0xFF282C34)
val ObsidianSurfaceHighest = Color(0xFF343942)
val ObsidianOutline = Color(0xFF4F5663)
val ObsidianDivider = Color(0xFF242830)

val EmeraldPrimary = Color(0xFF5A93DB)
val EmeraldOnPrimary = Color(0xFF071933)
val EmeraldContainer = Color(0xFF152B4A)
val EmeraldOnContainer = Color(0xFFD6E6FA)

val CyberCyan = Color(0xFF94A3B8)
val CyberCyanOn = Color(0xFF0F172A)
val CyberCyanContainer = Color(0xFF222730)
val CyberCyanOnContainer = Color(0xFFE2E8F0)

val ShieldAmber = Color(0xFFDF8B49)
val ShieldAmberOn = Color(0xFF2B1203)
val ShieldAmberContainer = Color(0xFF422510)
val ShieldAmberOnContainer = Color(0xFFFADEC8)

val AlertCrimson = Color(0xFFE55353)
val AlertCrimsonOn = Color(0xFF2B0606)
val AlertCrimsonContainer = Color(0xFF471416)
val AlertCrimsonOnContainer = Color(0xFFFCDADA)

val SoftTextPrimary = Color(0xFFF3F4F6)
val SoftTextSecondary = Color(0xFF9CA3AF)

val LightBg = Color(0xFFF0F2F5)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFE6E9EE)
val LightSurfaceVariant = Color(0xFFDDE2E8)
val LightSurfaceElevated = Color(0xFFD3D9E2)
val LightSurfaceHighest = Color(0xFFC7CFD9)
val LightOutline = Color(0xFF7D8696)
val LightOutlineVariant = Color(0xFFE2E6EC)

val LightPrimary = Color(0xFF121417)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE2E5EA)
val LightOnPrimaryContainer = Color(0xFF121417)

val LightSecondary = Color(0xFF475569)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFE5E9F0)
val LightOnSecondaryContainer = Color(0xFF1E293B)

val LightTertiary = Color(0xFF8C4312)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFF5E2D3)
val LightOnTertiaryContainer = Color(0xFF3D1A05)

val LightError = Color(0xFF991B1B)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF8DADA)
val LightOnErrorContainer = Color(0xFF4C0B0B)

val LightTextPrimary = Color(0xFF111317)
val LightTextSecondary = Color(0xFF5A6373)

// Solid Dim Light overlay base
val DimLightScrimBase = Color(0xFF000000)

/**
 * Masculine, bold, executive 5-Level Security Color Palettes:
 * Level 1: Pure Neutral Gray
 * Level 2: Deep Midnight Navy
 * Level 3: Clean Off-White
 * Level 4: Stealth Carbon Obsidian (Default)
 * Level 5: Armored Midnight Sapphire
 */
data class SecurityLevelPalette(
    val level: Int,
    // Light Mode tokens
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val lightOnSecondary: Color,
    val lightSecondaryContainer: Color,
    val lightOnSecondaryContainer: Color,
    val lightBackground: Color,
    val lightSurfaceLow: Color,
    val lightSurfaceVariant: Color,
    val lightSurfaceElevated: Color,
    val lightSurfaceHighest: Color,
    val lightOutlineVariant: Color,
    val lightUnreadRowBg: Color,
    val lightSelectedRowBg: Color,
    // Dark Mode tokens
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val darkOnSecondary: Color,
    val darkSecondaryContainer: Color,
    val darkOnSecondaryContainer: Color,
    val darkSurfaceLowest: Color,
    val darkSurfaceLow: Color,
    val darkSurfaceElevated: Color,
    val darkSurfaceHighest: Color,
    val darkOutlineVariant: Color,
    val darkUnreadRowBg: Color,
    val darkSelectedRowBg: Color
)

private val Level1PureGrayPalette = SecurityLevelPalette(
    level = 1,
    lightPrimary = Color(0xFF52565E),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFE3E5E8),
    lightOnPrimaryContainer = Color(0xFF1F2228),
    lightSecondary = Color(0xFF666B73),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFEBEDF0),
    lightOnSecondaryContainer = Color(0xFF262A30),
    lightBackground = Color(0xFFECEEF1),
    lightSurfaceLow = Color(0xFFE3E5E9),
    lightSurfaceVariant = Color(0xFFDADCE0),
    lightSurfaceElevated = Color(0xFFD0D3D8),
    lightSurfaceHighest = Color(0xFFC5C9CF),
    lightOutlineVariant = Color(0xFFE0E2E6),
    lightUnreadRowBg = Color(0xFFF3F4F6),
    lightSelectedRowBg = Color(0xFFE3E5E8),
    darkPrimary = Color(0xFF9AA0A6),
    darkOnPrimary = Color(0xFF16181C),
    darkPrimaryContainer = Color(0xFF2A2D32),
    darkOnPrimaryContainer = Color(0xFFE4E6EA),
    darkSecondary = Color(0xFF8B9098),
    darkOnSecondary = Color(0xFF16181C),
    darkSecondaryContainer = Color(0xFF212428),
    darkOnSecondaryContainer = Color(0xFFDADDE2),
    darkSurfaceLowest = ObsidianSurface,
    darkSurfaceLow = ObsidianSurfaceVariant,
    darkSurfaceElevated = ObsidianSurfaceElevated,
    darkSurfaceHighest = ObsidianSurfaceHighest,
    darkOutlineVariant = ObsidianDivider,
    darkUnreadRowBg = Color(0xFF1F2227),
    darkSelectedRowBg = Color(0xFF2A2D32)
)

private val Level2MidnightNavyPalette = SecurityLevelPalette(
    level = 2,
    lightPrimary = Color(0xFF0F3566),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFD6E3F5),
    lightOnPrimaryContainer = Color(0xFF081E3D),
    lightSecondary = Color(0xFF3A4F6B),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE4EBF4),
    lightOnSecondaryContainer = Color(0xFF15253B),
    lightBackground = LightBg,
    lightSurfaceLow = LightSurfaceLow,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = LightOutlineVariant,
    lightUnreadRowBg = Color(0xFFEEF4FC),
    lightSelectedRowBg = Color(0xFFD6E3F5),
    darkPrimary = Color(0xFF5A93DB),
    darkOnPrimary = Color(0xFF071933),
    darkPrimaryContainer = Color(0xFF152B4A),
    darkOnPrimaryContainer = Color(0xFFD6E6FA),
    darkSecondary = Color(0xFF89A4C7),
    darkOnSecondary = Color(0xFF0E1D30),
    darkSecondaryContainer = Color(0xFF1A2434),
    darkOnSecondaryContainer = Color(0xFFD6E1F0),
    darkSurfaceLowest = ObsidianSurface,
    darkSurfaceLow = ObsidianSurfaceVariant,
    darkSurfaceElevated = ObsidianSurfaceElevated,
    darkSurfaceHighest = ObsidianSurfaceHighest,
    darkOutlineVariant = ObsidianDivider,
    darkUnreadRowBg = Color(0xFF132238),
    darkSelectedRowBg = Color(0xFF152B4A)
)

private val Level3OffWhitePalette = SecurityLevelPalette(
    level = 3,
    lightPrimary = Color(0xFF69665E),
    lightOnPrimary = Color(0xFFFAF9F5),
    lightPrimaryContainer = Color(0xFFEFECE4),
    lightOnPrimaryContainer = Color(0xFF1C1B18),
    lightSecondary = Color(0xFF78756D),
    lightOnSecondary = Color(0xFFFAF9F5),
    lightSecondaryContainer = Color(0xFFF3F0E9),
    lightOnSecondaryContainer = Color(0xFF24231F),
    lightBackground = Color(0xFFF6F4EE),
    lightSurfaceLow = Color(0xFFEEEBE3),
    lightSurfaceVariant = Color(0xFFE6E3DA),
    lightSurfaceElevated = Color(0xFFDDD9CF),
    lightSurfaceHighest = Color(0xFFD3CFC4),
    lightOutlineVariant = Color(0xFFE8E4DC),
    lightUnreadRowBg = Color(0xFFF9F7F2),
    lightSelectedRowBg = Color(0xFFEBE7DE),
    darkPrimary = Color(0xFFF4F2EC),
    darkOnPrimary = Color(0xFF161513),
    darkPrimaryContainer = Color(0xFF2E2D29),
    darkOnPrimaryContainer = Color(0xFFF4F2EC),
    darkSecondary = Color(0xFFD4D1C8),
    darkOnSecondary = Color(0xFF1B1A17),
    darkSecondaryContainer = Color(0xFF252420),
    darkOnSecondaryContainer = Color(0xFFECEAE3),
    darkSurfaceLowest = Color(0xFF181816),
    darkSurfaceLow = Color(0xFF22211E),
    darkSurfaceElevated = Color(0xFF2C2B27),
    darkSurfaceHighest = Color(0xFF383632),
    darkOutlineVariant = Color(0xFF2C2B27),
    darkUnreadRowBg = Color(0xFF22211E),
    darkSelectedRowBg = Color(0xFF2E2D29)
)

private val Level4CarbonObsidianPalette = SecurityLevelPalette(
    level = 4,
    lightPrimary = Color(0xFF121417),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFE2E5EA),
    lightOnPrimaryContainer = Color(0xFF121417),
    lightSecondary = Color(0xFF4B5563),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE9ECEF),
    lightOnSecondaryContainer = Color(0xFF1F2937),
    lightBackground = LightBg,
    lightSurfaceLow = LightSurfaceLow,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = LightOutlineVariant,
    lightUnreadRowBg = Color(0xFFF3F4F6),
    lightSelectedRowBg = Color(0xFFE2E5EA),
    darkPrimary = Color(0xFFE5E7EB),
    darkOnPrimary = Color(0xFF111317),
    darkPrimaryContainer = Color(0xFF282B33),
    darkOnPrimaryContainer = Color(0xFFF3F4F6),
    darkSecondary = Color(0xFF9CA3AF),
    darkOnSecondary = Color(0xFF111317),
    darkSecondaryContainer = Color(0xFF21242B),
    darkOnSecondaryContainer = Color(0xFFE5E7EB),
    darkSurfaceLowest = ObsidianSurface,
    darkSurfaceLow = ObsidianSurfaceVariant,
    darkSurfaceElevated = ObsidianSurfaceElevated,
    darkSurfaceHighest = ObsidianSurfaceHighest,
    darkOutlineVariant = ObsidianDivider,
    darkUnreadRowBg = Color(0xFF1E2127),
    darkSelectedRowBg = Color(0xFF282B33)
)

private val Level5MidnightSapphirePalette = SecurityLevelPalette(
    level = 5,
    lightPrimary = Color(0xFF172554),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFD8E0F6),
    lightOnPrimaryContainer = Color(0xFF0C1538),
    lightSecondary = Color(0xFF3B476B),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE5E9F5),
    lightOnSecondaryContainer = Color(0xFF18203B),
    lightBackground = LightBg,
    lightSurfaceLow = LightSurfaceLow,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = LightOutlineVariant,
    lightUnreadRowBg = Color(0xFFEEF2FA),
    lightSelectedRowBg = Color(0xFFD8E0F6),
    darkPrimary = Color(0xFF6B9BF5),
    darkOnPrimary = Color(0xFF08183D),
    darkPrimaryContainer = Color(0xFF192852),
    darkOnPrimaryContainer = Color(0xFFDCE6FC),
    darkSecondary = Color(0xFF93A6CF),
    darkOnSecondary = Color(0xFF121C36),
    darkSecondaryContainer = Color(0xFF1D2438),
    darkOnSecondaryContainer = Color(0xFFD8E0F2),
    darkSurfaceLowest = ObsidianSurface,
    darkSurfaceLow = ObsidianSurfaceVariant,
    darkSurfaceElevated = ObsidianSurfaceElevated,
    darkSurfaceHighest = ObsidianSurfaceHighest,
    darkOutlineVariant = ObsidianDivider,
    darkUnreadRowBg = Color(0xFF15203B),
    darkSelectedRowBg = Color(0xFF192852)
)

fun securityLevelPalette(level: Int): SecurityLevelPalette = when (level.coerceIn(1, 5)) {
    1 -> Level1PureGrayPalette
    2 -> Level2MidnightNavyPalette
    3 -> Level3OffWhitePalette
    4 -> Level4CarbonObsidianPalette
    else -> Level5MidnightSapphirePalette
}

fun securityLevelColor(level: Int, isDark: Boolean = false): Color {
    val palette = securityLevelPalette(level)
    return if (isDark) palette.darkPrimary else palette.lightPrimary
}

// One UI Grouped Conversation Card Palette (dynamically follows active Security Level color)
val LightConvRowBg = Color(0xFFFFFFFF)
val LightConvRowAdBg = Color(0xFFFDF3F2)
val DarkConvRowAdBg = Color(0xFF261A1B)

@Composable
fun conversationRowContainerColor(
    isDark: Boolean,
    isSelected: Boolean,
    hasUnread: Boolean,
    isBlockedAd: Boolean = false,
    securityLevel: Int = LocalSecurityLevel.current
): Color {
    val p = securityLevelPalette(securityLevel)
    return when {
        isSelected -> if (isDark) p.darkSelectedRowBg else p.lightSelectedRowBg
        isBlockedAd -> if (isDark) DarkConvRowAdBg else LightConvRowAdBg
        hasUnread -> if (isDark) p.darkUnreadRowBg else p.lightUnreadRowBg
        else -> if (isDark) p.darkSurfaceLowest else LightConvRowBg
    }
}

@Composable
fun conversationRowBorderColor(
    isDark: Boolean,
    isSelected: Boolean,
    hasUnread: Boolean,
    isBlockedAd: Boolean = false,
    securityLevel: Int = LocalSecurityLevel.current
): Color {
    val p = securityLevelPalette(securityLevel)
    return when {
        isSelected -> if (isDark) p.darkPrimary else p.lightPrimary
        isBlockedAd -> if (isDark) AlertCrimsonContainer else LightErrorContainer
        hasUnread -> if (isDark) p.darkPrimaryContainer else p.lightPrimaryContainer
        else -> if (isDark) p.darkOutlineVariant else p.lightOutlineVariant
    }
}

/**
 * Sharp Masculine Tonal Avatar Pairs (Navy, Gunmetal, Carbon, Submarine Steel, Midnight Sapphire, Slate).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFFD6E3F5) to Color(0xFF0F3566), // Midnight Navy
        Color(0xFFDFE5EC) to Color(0xFF263345), // Gunmetal Steel
        Color(0xFFE4E6EA) to Color(0xFF181B20), // Carbon Graphite
        Color(0xFFD5EAF0) to Color(0xFF134E5E), // Submarine Steel
        Color(0xFFD8E0F6) to Color(0xFF172554), // Midnight Sapphire
        Color(0xFFDCE6EE) to Color(0xFF1B3B54)  // Steel Blue
    )
    val darkPairs = listOf(
        Color(0xFF152B4A) to Color(0xFF9AC2F5), // Dark Navy
        Color(0xFF242E3D) to Color(0xFFCBD5E1), // Dark Gunmetal
        Color(0xFF262930) to Color(0xFFE5E7EB), // Dark Carbon
        Color(0xFF123642) to Color(0xFF8CD4E8), // Dark Submarine Steel
        Color(0xFF192852) to Color(0xFFA2BFF7), // Dark Midnight Sapphire
        Color(0xFF183042) to Color(0xFFA6CBE8)  // Dark Steel Blue
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
