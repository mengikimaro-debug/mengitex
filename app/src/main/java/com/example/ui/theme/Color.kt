package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.abs

// ============================================================================
// ANDROID VISION — Material 3 Expressive Unlimited (100% Matte, Zero Glare)
// Calm natural stone/alabaster light surfaces + muted Nordic slate-blue accent
// & soft matte charcoal dark mode. Zero neon, zero gloss, zero shiny gradients.
// ============================================================================

val SilkPearlBg = Color(0xFFF1F2F4)           // Clean matte alabaster-mist canvas (luminance ~0.89)
val SilkPorcelainCard = Color(0xFFFAFBFD)     // Crisp matte paper tonal card (clear lift over canvas)
val SilkCloudWell = Color(0xFFE6E8EC)         // Matte slate-pebble recessed tray
val SilkCloudBorder = Color(0xFFD5D9E0)       // Crisp matte hairline divider
val SilkEmerald = Color(0xFF2F5275)           // Deep matte Pixel Nordic Slate-Blue primary (zero glare)
val SilkEmeraldDeep = Color(0xFF24415E)       // Deeper matte slate-blue
val SilkEmeraldSoft = Color(0xFFDCE6F2)       // Soft matte mist-blue container
val SilkEmeraldUnread = Color(0xFFEAF0F7)     // Distinct matte unread tint
val SilkChampagne = Color(0xFF7A593E)         // Matte warm clay / terracotta tertiary
val SilkInk = Color(0xFF14171C)               // Deep crisp matte graphite primary ink
val SilkSlateMuted = Color(0xFF4F5662)        // High-contrast matte ash secondary text
val SilkAmbientShadow = Color(0x00000000)     // Zero shadow glow (flat matte M3 tonal depth)
val SilkEmeraldGlow = Color(0x00000000)       // Zero colored glow

// Matte Charcoal Dark Mode Tokens (Android 16/17 Pixel Dark)
val ObsidianBg = Color(0xFF121315)
val ObsidianSurface = Color(0xFF1B1D20)
val ObsidianSurfaceVariant = Color(0xFF24272B)
val ObsidianSurfaceElevated = Color(0xFF2D3136)
val ObsidianSurfaceHighest = Color(0xFF363B42)
val ObsidianOutline = Color(0xFF4A5058)
val ObsidianDivider = Color(0xFF262A2F)

// Matte Neutral Backdrop Tokens (zero neon/aurora shine)
val AuroraBaseTop = ObsidianBg
val AuroraBaseMid = ObsidianBg
val AuroraBaseBottom = ObsidianBg
val AuroraTealCore = SilkEmerald
val AuroraTealBright = Color(0xFF9EB8D4)
val AuroraTealMid = SilkEmeraldDeep
val AuroraDeepBlue = Color(0xFF1A222B)
val AuroraVeilDark = ObsidianBg
val AuroraRimSheen = Color(0xFF5E6873)
val AuroraBottomLift = ObsidianSurface

// Compatibility aliases mapped strictly to the Matte Android Vision palette
val AtelierPaperBg = SilkPearlBg
val AtelierPaperCard = SilkPorcelainCard
val AtelierPaperSand = SilkCloudWell
val AtelierPaperSandDeep = Color(0xFFE2E2DC)
val AtelierInk = SilkInk
val AtelierInkSoft = Color(0xFF2B2D30)
val AtelierGraphite = SilkSlateMuted
val AtelierVermilion = SilkEmerald
val AtelierVermilionDeep = SilkEmeraldDeep
val AtelierVermilionTint = SilkEmeraldUnread
val AtelierAcidLime = Color(0xFF9EB8D4)
val AtelierAcidLimeInk = Color(0xFF132333)
val AtelierOchre = SilkChampagne

val AuraAquaPrimary = SilkEmerald
val AuraAquaDeep = SilkEmeraldDeep
val AuraAquaOnPrimary = Color(0xFFFFFFFF)
val AuraAquaContainer = Color(0xFF2A3B4D)
val AuraAquaOnContainer = Color(0xFFDCE8F5)
val AuraCoralAccent = SilkChampagne
val AuraMintOnline = Color(0xFF5C8A6E)        // Calm matte sage status dot (zero neon)
val AuraGlassSurface = ObsidianSurface
val AuraGlassSurfaceRaised = ObsidianSurfaceVariant
val AuraGlassBevelTop = Color(0x00000000)
val AuraGlassBevelBottom = Color(0x00000000)

val EmeraldPrimary = SilkEmerald
val EmeraldOnPrimary = Color(0xFFFFFFFF)
val EmeraldContainer = Color(0xFF2A3B4D)
val EmeraldOnContainer = Color(0xFFDCE8F5)

val CyberCyan = Color(0xFF9EB8D4)
val CyberCyanOn = Color(0xFF132333)
val CyberCyanContainer = Color(0xFF2A3B4D)
val CyberCyanOnContainer = Color(0xFFDCE8F5)

val ShieldAmber = Color(0xFFC2A385)           // Matte sandstone clay (dark mode tertiary)
val ShieldAmberOn = Color(0xFF2E1F12)
val ShieldAmberContainer = Color(0xFF3E3024)
val ShieldAmberOnContainer = Color(0xFFEFE4DA)

val AlertCrimson = Color(0xFFD48987)          // Matte dusty coral-red (dark mode error, zero glare)
val AlertCrimsonOn = Color(0xFF3D1313)
val AlertCrimsonContainer = Color(0xFF4A2525)
val AlertCrimsonOnContainer = Color(0xFFF5DADA)

val SoftTextPrimary = Color(0xFFE6E7E9)       // Soft matte chalk (never blinding pure white)
val SoftTextSecondary = Color(0xFF9CA1A8)

// Matte Alabaster Light Surfaces (distinct tonal steps, luminance > 0.85, zero gloss)
val LightBg = SilkPearlBg
val LightSurface = SilkPorcelainCard
val LightSurfaceLowest = SilkPorcelainCard
val LightSurfaceLow = SilkCloudWell
val LightSurfaceVariant = Color(0xFFDFE2E8)
val LightSurfaceElevated = Color(0xFFD6DAE1)
val LightSurfaceHighest = Color(0xFFCBCFD8)
val LightOutline = Color(0xFF9EA5B0)
val LightOutlineVariant = SilkCloudBorder

val LightPrimary = SilkEmerald
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = SilkEmeraldSoft
val LightOnPrimaryContainer = Color(0xFF13263A)

val LightSecondary = Color(0xFF56616B)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFE5E8EB)
val LightOnSecondaryContainer = Color(0xFF212A31)

val LightTertiary = SilkChampagne
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFEFE4DA)
val LightOnTertiaryContainer = Color(0xFF382515)

val LightError = Color(0xFFA94442)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFF3DFDF)
val LightOnErrorContainer = Color(0xFF451414)

val LightTextPrimary = SilkInk
val LightTextSecondary = SilkSlateMuted

val DimLightScrimBase = Color(0xFF000000)

// Chat Screen Matte Tokens
val ChatDarkCanvasBg = ObsidianBg
val ChatDarkIncomingBubble = Color(0xFF22252A)
val ChatDarkOutgoingBubble = Color(0xFF364B63)
val ChatOutgoingGradStart = SilkEmerald
val ChatOutgoingGradEnd = SilkEmerald

/**
 * Android Vision Matte 5-Level Security Palettes (100% calm matte earth & slate tones):
 * Level 1: Matte Stone Graphite
 * Level 2: Matte Botanical Sage
 * Level 3: Matte Warm Ochre-Clay
 * Level 4: Matte Pixel Slate-Blue (#3B5978 — Default)
 * Level 5: Matte Dusty Plum
 */
data class SecurityLevelPalette(
    val level: Int,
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
    lightPrimary = Color(0xFF545B64),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFE3E6EA),
    lightOnPrimaryContainer = Color(0xFF1F2429),
    lightSecondary = Color(0xFF666C73),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = SilkCloudWell,
    lightOnSecondaryContainer = Color(0xFF282C30),
    lightBackground = SilkPearlBg,
    lightSurfaceLow = SilkCloudWell,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = SilkCloudBorder,
    lightUnreadRowBg = Color(0xFFEEEEEC),
    lightSelectedRowBg = Color(0xFFE3E6EA),
    darkPrimary = Color(0xFFA9B1BA),
    darkOnPrimary = Color(0xFF1A1E22),
    darkPrimaryContainer = Color(0xFF2E3338),
    darkOnPrimaryContainer = Color(0xFFE3E7EB),
    darkSecondary = Color(0xFFB5BCC4),
    darkOnSecondary = Color(0xFF1E2226),
    darkSecondaryContainer = Color(0xFF262A2E),
    darkOnSecondaryContainer = Color(0xFFDFE3E8),
    darkSurfaceLowest = Color(0xFF1A1C1F),
    darkSurfaceLow = Color(0xFF212428),
    darkSurfaceElevated = Color(0xFF2A2D32),
    darkSurfaceHighest = Color(0xFF33373D),
    darkOutlineVariant = Color(0xFF2E3238),
    darkUnreadRowBg = Color(0xFF23272C),
    darkSelectedRowBg = Color(0xFF2E343B)
)

private val Level2MidnightNavyPalette = SecurityLevelPalette(
    level = 2,
    lightPrimary = Color(0xFF4A6659),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFDDE8E2),
    lightOnPrimaryContainer = Color(0xFF172B22),
    lightSecondary = Color(0xFF5B6D64),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = SilkCloudWell,
    lightOnSecondaryContainer = Color(0xFF212E28),
    lightBackground = SilkPearlBg,
    lightSurfaceLow = SilkCloudWell,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = SilkCloudBorder,
    lightUnreadRowBg = Color(0xFFECF2EF),
    lightSelectedRowBg = Color(0xFFDDE8E2),
    darkPrimary = Color(0xFF9EBBA9),
    darkOnPrimary = Color(0xFF14241B),
    darkPrimaryContainer = Color(0xFF283B31),
    darkOnPrimaryContainer = Color(0xFFDCECE2),
    darkSecondary = Color(0xFFADC4B7),
    darkOnSecondary = Color(0xFF18261E),
    darkSecondaryContainer = Color(0xFF232E28),
    darkOnSecondaryContainer = Color(0xFFD9E6DE),
    darkSurfaceLowest = Color(0xFF1A1D1B),
    darkSurfaceLow = Color(0xFF212523),
    darkSurfaceElevated = Color(0xFF2A2F2C),
    darkSurfaceHighest = Color(0xFF333936),
    darkOutlineVariant = Color(0xFF2D3330),
    darkUnreadRowBg = Color(0xFF212B25),
    darkSelectedRowBg = Color(0xFF2B3B32)
)

private val Level3OffWhitePalette = SecurityLevelPalette(
    level = 3,
    lightPrimary = Color(0xFF7D6347),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFEDE2D6),
    lightOnPrimaryContainer = Color(0xFF302213),
    lightSecondary = Color(0xFF736454),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = SilkCloudWell,
    lightOnSecondaryContainer = Color(0xFF2E261E),
    lightBackground = SilkPearlBg,
    lightSurfaceLow = SilkCloudWell,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = SilkCloudBorder,
    lightUnreadRowBg = Color(0xFFF4EFE8),
    lightSelectedRowBg = Color(0xFFEDE2D6),
    darkPrimary = Color(0xFFCBB295),
    darkOnPrimary = Color(0xFF2A1E11),
    darkPrimaryContainer = Color(0xFF3D3124),
    darkOnPrimaryContainer = Color(0xFFF0E4D5),
    darkSecondary = Color(0xFFCFC0AE),
    darkOnSecondary = Color(0xFF2B2218),
    darkSecondaryContainer = Color(0xFF2E2720),
    darkOnSecondaryContainer = Color(0xFFEBE0D4),
    darkSurfaceLowest = Color(0xFF1C1B19),
    darkSurfaceLow = Color(0xFF242220),
    darkSurfaceElevated = Color(0xFF2E2B28),
    darkSurfaceHighest = Color(0xFF383430),
    darkOutlineVariant = Color(0xFF332F2B),
    darkUnreadRowBg = Color(0xFF292520),
    darkSelectedRowBg = Color(0xFF383026)
)

private val Level4CarbonObsidianPalette = SecurityLevelPalette(
    level = 4,
    lightPrimary = SilkEmerald,
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = SilkEmeraldSoft,
    lightOnPrimaryContainer = Color(0xFF16293D),
    lightSecondary = Color(0xFF56616B),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = Color(0xFFE5E8EB),
    lightOnSecondaryContainer = Color(0xFF212A31),
    lightBackground = SilkPearlBg,
    lightSurfaceLow = SilkCloudWell,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = SilkCloudBorder,
    lightUnreadRowBg = SilkEmeraldUnread,
    lightSelectedRowBg = SilkEmeraldSoft,
    darkPrimary = Color(0xFF9EB8D4),
    darkOnPrimary = Color(0xFF132333),
    darkPrimaryContainer = Color(0xFF2A3B4D),
    darkOnPrimaryContainer = Color(0xFFDCE8F5),
    darkSecondary = Color(0xFFB0BCC8),
    darkOnSecondary = Color(0xFF1B242C),
    darkSecondaryContainer = Color(0xFF252C33),
    darkOnSecondaryContainer = Color(0xFFDCE3EA),
    darkSurfaceLowest = Color(0xFF1B1D20),
    darkSurfaceLow = Color(0xFF22252A),
    darkSurfaceElevated = Color(0xFF2C3036),
    darkSurfaceHighest = Color(0xFF353A42),
    darkOutlineVariant = Color(0xFF2F343B),
    darkUnreadRowBg = Color(0xFF222A33),
    darkSelectedRowBg = Color(0xFF2B3948)
)

private val Level5MidnightSapphirePalette = SecurityLevelPalette(
    level = 5,
    lightPrimary = Color(0xFF6D4C5D),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFECE0E6),
    lightOnPrimaryContainer = Color(0xFF2F1924),
    lightSecondary = Color(0xFF6B5A63),
    lightOnSecondary = Color(0xFFFFFFFF),
    lightSecondaryContainer = SilkCloudWell,
    lightOnSecondaryContainer = Color(0xFF2C2227),
    lightBackground = SilkPearlBg,
    lightSurfaceLow = SilkCloudWell,
    lightSurfaceVariant = LightSurfaceVariant,
    lightSurfaceElevated = LightSurfaceElevated,
    lightSurfaceHighest = LightSurfaceHighest,
    lightOutlineVariant = SilkCloudBorder,
    lightUnreadRowBg = Color(0xFFF3ECEF),
    lightSelectedRowBg = Color(0xFFECE0E6),
    darkPrimary = Color(0xFFC7A3B5),
    darkOnPrimary = Color(0xFF2C1722),
    darkPrimaryContainer = Color(0xFF3D2A34),
    darkOnPrimaryContainer = Color(0xFFF0DFE7),
    darkSecondary = Color(0xFFCBB6C0),
    darkOnSecondary = Color(0xFF2A1E24),
    darkSecondaryContainer = Color(0xFF2E2429),
    darkOnSecondaryContainer = Color(0xFFEBDDE4),
    darkSurfaceLowest = Color(0xFF1C1A1C),
    darkSurfaceLow = Color(0xFF242124),
    darkSurfaceElevated = Color(0xFF2E2A2E),
    darkSurfaceHighest = Color(0xFF383338),
    darkOutlineVariant = Color(0xFF332E33),
    darkUnreadRowBg = Color(0xFF2A2226),
    darkSelectedRowBg = Color(0xFF3A2C34)
)

fun securityLevelPalette(level: Int): SecurityLevelPalette = when (level.coerceIn(1, 5)) {
    1 -> Level1PureGrayPalette
    2 -> Level2MidnightNavyPalette
    3 -> Level3OffWhitePalette
    5 -> Level5MidnightSapphirePalette
    else -> Level4CarbonObsidianPalette
}

fun securityLevelColor(level: Int, isDark: Boolean = false): Color {
    val palette = securityLevelPalette(level)
    return if (isDark) palette.darkPrimary else palette.lightPrimary
}

// Matte Conversation Row Palette
val LightConvRowBg = SilkPorcelainCard
val LightConvRowAdBg = Color(0xFFF5ECEC)
val DarkConvRowAdBg = Color(0xFF292020)

@Composable
fun conversationRowContainerColor(
    isSelected: Boolean = false,
    isBlockedAd: Boolean = false,
    hasUnread: Boolean = false,
    isDark: Boolean = false,
    securityLevel: Int = 4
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
    isSelected: Boolean = false,
    isBlockedAd: Boolean = false,
    hasUnread: Boolean = false,
    isDark: Boolean = false,
    securityLevel: Int = 4
): Color {
    val p = securityLevelPalette(securityLevel)
    return when {
        isSelected -> if (isDark) p.darkPrimary.copy(alpha = 0.55f) else p.lightPrimary.copy(alpha = 0.45f)
        isBlockedAd -> if (isDark) AlertCrimsonContainer else LightErrorContainer
        hasUnread -> if (isDark) p.darkOutlineVariant else p.lightOutlineVariant
        else -> if (isDark) p.darkOutlineVariant else SilkCloudBorder
    }
}

/**
 * Calm Chalky Matte Avatar Pairs (Android Material 3 Expressive muted tones, zero glare).
 */
fun android17AvatarColors(key: String, isDark: Boolean): Pair<Color, Color> {
    val lightPairs = listOf(
        Color(0xFFDCE4EC) to Color(0xFF2B4359), // Matte Slate
        Color(0xFFDDE6DF) to Color(0xFF2C4A39), // Matte Sage
        Color(0xFFECE2D6) to Color(0xFF5C422B), // Matte Sand Clay
        Color(0xFFE9DFE4) to Color(0xFF573747), // Matte Dusty Mauve
        Color(0xFFDFE6E8) to Color(0xFF2F4B52), // Matte Mist Teal
        Color(0xFFE4E1EB) to Color(0xFF423A5C), // Matte Heather
        Color(0xFFEAE6D9) to Color(0xFF544B2A), // Matte Olive Linen
        Color(0xFFE8E2DF) to Color(0xFF4E3D36)  // Matte Warm Taupe
    )
    val darkPairs = listOf(
        Color(0xFF283440) to Color(0xFFB4C8DB), // Dark Matte Slate
        Color(0xFF26362D) to Color(0xFFACC7B6), // Dark Matte Sage
        Color(0xFF3B3025) to Color(0xFFD4BEA7), // Dark Matte Clay
        Color(0xFF382A31) to Color(0xFFCDB3C0), // Dark Matte Mauve
        Color(0xFF263438) to Color(0xFFAEC7CE), // Dark Matte Teal
        Color(0xFF302C3D) to Color(0xFFC2BADB), // Dark Matte Heather
        Color(0xFF363325) to Color(0xFFCCC4A3), // Dark Matte Linen
        Color(0xFF362E2B) to Color(0xFFCCBDBA)  // Dark Matte Taupe
    )
    val list = if (isDark) darkPairs else lightPairs
    return list[abs(key.hashCode()) % list.size]
}
