package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// Authentic Samsung One UI 7 / 8 Surfaces & Accents
val ObsidianBg = Color(0xFF000000)
val ObsidianSurface = Color(0xFF15171B)
val ObsidianSurfaceVariant = Color(0xFF1F2228)
val ObsidianSurfaceElevated = Color(0xFF282C34)
val ObsidianSurfaceHighest = Color(0xFF343942)
val ObsidianOutline = Color(0xFF4F5663)
val ObsidianDivider = Color(0xFF242830)

val EmeraldPrimary = Color(0xFF6B93C9)
val EmeraldOnPrimary = Color(0xFF0A1B33)
val EmeraldContainer = Color(0xFF182C4A)
val EmeraldOnContainer = Color(0xFFDCE6F5)

val CyberCyan = Color(0xFF64748B)
val CyberCyanOn = Color(0xFF0F172A)
val CyberCyanContainer = Color(0xFF1F2633)
val CyberCyanOnContainer = Color(0xFFE2E8F0)

val ShieldAmber = Color(0xFFB38F6B)
val ShieldAmberOn = Color(0xFF261A0E)
val ShieldAmberContainer = Color(0xFF36281A)
val ShieldAmberOnContainer = Color(0xFFEFE5DA)

val AlertCrimson = Color(0xFFC26464)
val AlertCrimsonOn = Color(0xFF2B0D0D)
val AlertCrimsonContainer = Color(0xFF401B1D)
val AlertCrimsonOnContainer = Color(0xFFF2DADB)

val SoftTextPrimary = Color(0xFFECEEF2)
val SoftTextSecondary = Color(0xFF969CA8)

val LightBg = Color(0xFFEFF2F7)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFE5EAF2)
val LightSurfaceVariant = Color(0xFFD9E1ED)
val LightSurfaceElevated = Color(0xFFCFD9E8)
val LightSurfaceHighest = Color(0xFFC4D0E2)
val LightOutline = Color(0xFF758296)
val LightOutlineVariant = Color(0xFFE1E6EE)

val LightPrimary = Color(0xFF1D4B8F)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDCE6F5)
val LightOnPrimaryContainer = Color(0xFF0D254A)

val LightSecondary = Color(0xFF4A5D78)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFE4EAF3)
val LightOnSecondaryContainer = Color(0xFF19283D)

val LightTertiary = Color(0xFF7C5836)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFEFE5DA)
val LightOnTertiaryContainer = Color(0xFF332010)

val LightError = Color(0xFF9E3434)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF3E0E0)
val LightOnErrorContainer = Color(0xFF421212)

val LightTextPrimary = Color(0xFF14171D)
val LightTextSecondary = Color(0xFF5A6372)

// Solid Dim Light overlay base
val DimLightScrimBase = Color(0xFF000000)

/**
 * Matte Zero-Glow Samsung One UI 5-Level Security Color Palettes:
 * Level 1: Matte Cool Slate
 * Level 2: Matte Pine Sage
 * Level 3: Matte Warm Bronze
 * Level 4: Matte Midnight Navy (Default)
 * Level 5: Matte Stealth Oxblood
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
    lightPrimary = Color(0xFF475569),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFE2E8F0),
    lightOnPrimaryContainer = Color(0xFF1E293B),
    lightSecondary = Color(0xFF5B6778),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE8ECF2),
    lightOnSecondaryContainer = Color(0xFF232C38),
    lightBackground = Color(0xFFF2F4F7),
    lightSurfaceLow = Color(0xFFE7EAEF),
    lightSurfaceVariant = Color(0xFFDDE2E9),
    lightSurfaceElevated = Color(0xFFD2D8E2),
    lightSurfaceHighest = Color(0xFFC7CED9),
    lightOutlineVariant = Color(0xFFE2E6EC),
    lightUnreadRowBg = Color(0xFFF6F8FA),
    lightSelectedRowBg = Color(0xFFE2E8F0),
    darkPrimary = Color(0xFF94A3B8),
    darkOnPrimary = Color(0xFF111824),
    darkPrimaryContainer = Color(0xFF232933),
    darkOnPrimaryContainer = Color(0xFFE2E8F0),
    darkSecondary = Color(0xFFA8B3C2),
    darkOnSecondary = Color(0xFF151C26),
    darkSecondaryContainer = Color(0xFF1E232B),
    darkOnSecondaryContainer = Color(0xFFD9E0E8),
    darkSurfaceLowest = Color(0xFF141619),
    darkSurfaceLow = Color(0xFF1C1F24),
    darkSurfaceElevated = Color(0xFF252930),
    darkSurfaceHighest = Color(0xFF2F343D),
    darkOutlineVariant = Color(0xFF242830),
    darkUnreadRowBg = Color(0xFF1B1E24),
    darkSelectedRowBg = Color(0xFF232933)
)

private val Level2MidnightNavyPalette = SecurityLevelPalette(
    level = 2,
    lightPrimary = Color(0xFF2D6A4F),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFDAE9E1),
    lightOnPrimaryContainer = Color(0xFF123324),
    lightSecondary = Color(0xFF4B6E5D),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE3EEE8),
    lightOnSecondaryContainer = Color(0xFF1A3326),
    lightBackground = Color(0xFFEFF4F1),
    lightSurfaceLow = Color(0xFFE3ECE6),
    lightSurfaceVariant = Color(0xFFD8E4DD),
    lightSurfaceElevated = Color(0xFFCCDBD2),
    lightSurfaceHighest = Color(0xFFC0D1C7),
    lightOutlineVariant = Color(0xFFDEE7E1),
    lightUnreadRowBg = Color(0xFFF5F8F6),
    lightSelectedRowBg = Color(0xFFDAE9E1),
    darkPrimary = Color(0xFF6E9F87),
    darkOnPrimary = Color(0xFF0E2419),
    darkPrimaryContainer = Color(0xFF1A3127),
    darkOnPrimaryContainer = Color(0xFFDAE9E1),
    darkSecondary = Color(0xFF8AB29E),
    darkOnSecondary = Color(0xFF12261C),
    darkSecondaryContainer = Color(0xFF1B2B23),
    darkOnSecondaryContainer = Color(0xFFD5E4DC),
    darkSurfaceLowest = Color(0xFF131815),
    darkSurfaceLow = Color(0xFF1B221E),
    darkSurfaceElevated = Color(0xFF232C27),
    darkSurfaceHighest = Color(0xFF2D3831),
    darkOutlineVariant = Color(0xFF222B26),
    darkUnreadRowBg = Color(0xFF17241D),
    darkSelectedRowBg = Color(0xFF1A3127)
)

private val Level3OffWhitePalette = SecurityLevelPalette(
    level = 3,
    lightPrimary = Color(0xFF7C5836),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFEFE5DA),
    lightOnPrimaryContainer = Color(0xFF332010),
    lightSecondary = Color(0xFF75624F),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFF2EAE1),
    lightOnSecondaryContainer = Color(0xFF332619),
    lightBackground = Color(0xFFF5F2EE),
    lightSurfaceLow = Color(0xFFEBE6DF),
    lightSurfaceVariant = Color(0xFFE2DCD3),
    lightSurfaceElevated = Color(0xFFD8D0C5),
    lightSurfaceHighest = Color(0xFFCEC4B8),
    lightOutlineVariant = Color(0xFFE8E2DA),
    lightUnreadRowBg = Color(0xFFF9F6F2),
    lightSelectedRowBg = Color(0xFFEFE5DA),
    darkPrimary = Color(0xFFB38F6B),
    darkOnPrimary = Color(0xFF261A0E),
    darkPrimaryContainer = Color(0xFF36281A),
    darkOnPrimaryContainer = Color(0xFFEFE5DA),
    darkSecondary = Color(0xFFC2A487),
    darkOnSecondary = Color(0xFF291D12),
    darkSecondaryContainer = Color(0xFF2B221A),
    darkOnSecondaryContainer = Color(0xFFE8DDD1),
    darkSurfaceLowest = Color(0xFF171512),
    darkSurfaceLow = Color(0xFF211D19),
    darkSurfaceElevated = Color(0xFF2B2620),
    darkSurfaceHighest = Color(0xFF363028),
    darkOutlineVariant = Color(0xFF2A2520),
    darkUnreadRowBg = Color(0xFF231C15),
    darkSelectedRowBg = Color(0xFF36281A)
)

private val Level4CarbonObsidianPalette = SecurityLevelPalette(
    level = 4,
    lightPrimary = Color(0xFF1D4B8F),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFDCE6F5),
    lightOnPrimaryContainer = Color(0xFF0D254A),
    lightSecondary = Color(0xFF4A5D78),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE4EAF3),
    lightOnSecondaryContainer = Color(0xFF19283D),
    lightBackground = Color(0xFFEFF2F7),
    lightSurfaceLow = Color(0xFFE5EAF2),
    lightSurfaceVariant = Color(0xFFD9E1ED),
    lightSurfaceElevated = Color(0xFFCFD9E8),
    lightSurfaceHighest = Color(0xFFC4D0E2),
    lightOutlineVariant = Color(0xFFE1E6EE),
    lightUnreadRowBg = Color(0xFFF4F7FC),
    lightSelectedRowBg = Color(0xFFDCE6F5),
    darkPrimary = Color(0xFF6B93C9),
    darkOnPrimary = Color(0xFF0A1B33),
    darkPrimaryContainer = Color(0xFF182C4A),
    darkOnPrimaryContainer = Color(0xFFDCE6F5),
    darkSecondary = Color(0xFF8CA6CC),
    darkOnSecondary = Color(0xFF102038),
    darkSecondaryContainer = Color(0xFF1A2433),
    darkOnSecondaryContainer = Color(0xFFD6DFED),
    darkSurfaceLowest = Color(0xFF13161C),
    darkSurfaceLow = Color(0xFF1B2028),
    darkSurfaceElevated = Color(0xFF242A35),
    darkSurfaceHighest = Color(0xFF2E3644),
    darkOutlineVariant = Color(0xFF232934),
    darkUnreadRowBg = Color(0xFF162235),
    darkSelectedRowBg = Color(0xFF182C4A)
)

private val Level5MidnightSapphirePalette = SecurityLevelPalette(
    level = 5,
    lightPrimary = Color(0xFF7A2836),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFEDE0E3),
    lightOnPrimaryContainer = Color(0xFF380F17),
    lightSecondary = Color(0xFF704850),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFF0E6E8),
    lightOnSecondaryContainer = Color(0xFF331B20),
    lightBackground = Color(0xFFF5F0F1),
    lightSurfaceLow = Color(0xFFEBE4E6),
    lightSurfaceVariant = Color(0xFFE2D8DA),
    lightSurfaceElevated = Color(0xFFD8CCD0),
    lightSurfaceHighest = Color(0xFFCEC0C4),
    lightOutlineVariant = Color(0xFFE8DFE1),
    lightUnreadRowBg = Color(0xFFF9F5F6),
    lightSelectedRowBg = Color(0xFFEDE0E3),
    darkPrimary = Color(0xFFB56C78),
    darkOnPrimary = Color(0xFF290C11),
    darkPrimaryContainer = Color(0xFF3D1B22),
    darkOnPrimaryContainer = Color(0xFFEDE0E3),
    darkSecondary = Color(0xFFC28C95),
    darkOnSecondary = Color(0xFF2B1318),
    darkSecondaryContainer = Color(0xFF2B1C20),
    darkOnSecondaryContainer = Color(0xFFE8D8DC),
    darkSurfaceLowest = Color(0xFF191416),
    darkSurfaceLow = Color(0xFF221B1E),
    darkSurfaceElevated = Color(0xFF2B2226),
    darkSurfaceHighest = Color(0xFF362B30),
    darkOutlineVariant = Color(0xFF2B2125),
    darkUnreadRowBg = Color(0xFF26171B),
    darkSelectedRowBg = Color(0xFF3D1B22)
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
