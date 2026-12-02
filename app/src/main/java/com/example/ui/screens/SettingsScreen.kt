package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.QuickSmsPopActivity
import com.example.data.DatabaseEngineUiStats
import com.example.security.AppThemeMode
import com.example.security.LauncherIconMode
import com.example.security.SecuritySettings
import com.example.service.BackgroundEngineStatus
import com.example.service.DetectedSimCard
import com.example.service.GithubReleaseInfo
import com.example.service.GithubUpdateChannel
import com.example.service.MengiCallBridge
import com.example.system.DevicePerformanceEngine
import com.example.system.DevicePerformanceProfile
import com.example.ui.components.MengiStandardEasing
import com.example.ui.components.OneUi85SubScreenHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.SystemUpgradeAllState
import com.example.ui.components.mengiExpandEnter
import com.example.ui.components.mengiExpandExit
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.roundToInt

/**
 * Organized Matte Android Vision Settings Hub with crisp typography and clean category grouping.
 */
@Composable
fun SettingsScreen(
    settings: SecuritySettings,
    detectedSims: List<DetectedSimCard>,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAutoBlockAdsChange: (Boolean) -> Unit = {},
    onAutoSweepAdsNow: () -> Unit = {},
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    onDimLightChange: (Boolean) -> Unit,
    onDimLightLevelChange: (Float) -> Unit = {},
    onChatSizeScaleChange: (Float) -> Unit = {},
    onOpenIconStealthDialog: () -> Unit,
    onSelectSim: (Int) -> Unit,
    onRefreshSims: () -> Unit,
    onOpenSecurityCenter: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenUpgradeCenter: () -> Unit = {},
    onGithubRepoChange: (String) -> Unit = {},
    onGithubChannelChange: (GithubUpdateChannel) -> Unit = {},
    onGithubAutoCheckChange: (Boolean) -> Unit = {},
    onGithubCacheRelease: (GithubReleaseInfo) -> Unit = {},
    onUpgradeAllSystems: (((String) -> Unit) -> Unit)? = null,
    systemUpgradeState: SystemUpgradeAllState = SystemUpgradeAllState(),
    deviceProfile: DevicePerformanceProfile = DevicePerformanceEngine.currentOrDefault(),
    dbEngineStats: DatabaseEngineUiStats = DatabaseEngineUiStats(),
    backgroundStatus: BackgroundEngineStatus = BackgroundEngineStatus(),
    isOptimizingDatabase: Boolean = false,
    onOptimizeDatabaseNow: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onMengiCallBridgeChange: (Boolean) -> Unit = {},
    onPreferredDialerPackageChange: (String) -> Unit = {},
    onQuickSmsPopOnDialChange: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val successAccent = MaterialTheme.colorScheme.primary

    var appearanceExpanded by remember { mutableStateOf(true) }
    var languageExpanded by remember { mutableStateOf(false) }
    var mengiCallExpanded by remember { mutableStateOf(true) }
    var adBlockerExpanded by remember { mutableStateOf(!settings.autoBlockAdsEnabled) }
    var stealthIconExpanded by remember { mutableStateOf(false) }
    var simSecurityExpanded by remember { mutableStateOf(false) }
    var backupExpanded by remember { mutableStateOf(false) }
    var engineDbExpanded by remember { mutableStateOf(false) }

    val isSwLang = settings.language == AppLanguage.SW
    val dimPercent = (settings.dimLightLevel * 100f).roundToInt()
    val appearanceBadge = buildString {
        append(
            when (settings.themeMode) {
                AppThemeMode.SYSTEM -> if (isSwLang) "Mfumo" else "System"
                AppThemeMode.LIGHT -> if (isSwLang) "Mwanga" else "Light"
                AppThemeMode.DARK -> s.settingsModeDarkShort
            }
        )
        if (settings.dimLightEnabled) {
            append(if (isSwLang) " • $dimPercent%" else " • $dimPercent%")
        }
    }
    val stealthModeBadge = when (settings.launcherIconMode) {
        LauncherIconMode.VISIBLE -> s.iconVisibleLabel
        LauncherIconMode.DISGUISE_CALC -> s.iconDisguiseLabel
        LauncherIconMode.HIDDEN -> s.iconHiddenLabel
    }
    val simBadge = if (detectedSims.isEmpty()) {
        s.drawerSimAuto
    } else {
        detectedSims.first().displayName
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OneUi85SubScreenHeader(
            title = s.settingsTitle,
            subtitle = null,
            backIcon = Icons.AutoMirrored.Filled.ArrowBack,
            backContentDescription = s.cdBack,
            backTestTag = "settings_back_button",
            onBack = onBack
        )

        val isDarkScreen = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val overviewCardBg = if (isDarkScreen) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
        val overviewBorder = if (isDarkScreen) MaterialTheme.colorScheme.outline.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outlineVariant

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Compact Matte Summary Strip (Version, Theme & Shield Status)
            item(key = "settings_overview_banner") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = overviewCardBg,
                    border = BorderStroke(0.95.dp, overviewBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "MengiTex • ${settings.language.displayName}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$appearanceBadge • ${if (settings.autoBlockAdsEnabled) s.settingsActiveShort else s.settingsOffShort}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // ── CATEGORY 1: DISPLAY & LANGUAGE ──────────────────────────────────────────────
            item(key = "settings_cat_display") {
                SettingsCategoryHeader(
                    text = if (isSwLang) "Mwonekano & Lugha" else "Display & Language"
                )
            }

            // 1. Appearance, Theme, Dim Light & Text Size
            item(key = "settings_appearance_card") {
                StaggeredEntrance(index = 0) {
                    SettingsSectionCard(
                        icon = Icons.Filled.BrightnessLow,
                        title = s.settingsAppearanceCard,
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = appearanceExpanded,
                        onToggleExpand = { appearanceExpanded = !appearanceExpanded },
                        statusBadge = appearanceBadge,
                        statusBadgeColor = MaterialTheme.colorScheme.primary,
                        headerTestTag = "settings_appearance_header"
                    ) {
                        // Color Theme Selector (Sleek Matte Segmented Bar)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = when (settings.themeMode) {
                                        AppThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                                        AppThemeMode.LIGHT -> Icons.Filled.BrightnessHigh
                                        AppThemeMode.DARK -> Icons.Filled.DarkMode
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isSwLang) "Mandhari" else "Theme",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            val themeOptions = listOf(
                                Triple(
                                    AppThemeMode.SYSTEM,
                                    if (isSwLang) "Mfumo" else "System",
                                    "settings_theme_system"
                                ),
                                Triple(
                                    AppThemeMode.LIGHT,
                                    if (isSwLang) "Mwanga" else "Light",
                                    "settings_theme_light"
                                ),
                                Triple(
                                    AppThemeMode.DARK,
                                    if (isSwLang) "Giza" else "Dark",
                                    "settings_theme_dark"
                                )
                            )
                            val isDarkThemeNow = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val wellBg = if (isDarkThemeNow) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
                            val wellBorder = if (isDarkThemeNow) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(wellBg)
                                    .border(
                                        width = 0.85.dp,
                                        color = wellBorder,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                themeOptions.forEach { (mode, label, tag) ->
                                    val selected = settings.themeMode == mode
                                    val pillBg by animateColorAsState(
                                        targetValue = if (selected) {
                                            if (isDarkThemeNow) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                                        } else {
                                            Color.Transparent
                                        },
                                        animationSpec = tween(180, easing = MengiStandardEasing),
                                        label = "theme_pill_bg_${mode.name}"
                                    )
                                    val pillFg by animateColorAsState(
                                        targetValue = if (selected) {
                                            if (isDarkThemeNow) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f)
                                        },
                                        animationSpec = tween(180, easing = MengiStandardEasing),
                                        label = "theme_pill_fg_${mode.name}"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(pillBg)
                                            .then(
                                                if (selected && isDarkThemeNow) {
                                                    Modifier.border(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { onThemeModeChange(mode) }
                                            .testTag(tag),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 14.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = pillFg,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        )

                        // Dim Light Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BrightnessLow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = s.settingsDimLightTitle,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Switch(
                                checked = settings.dimLightEnabled,
                                onCheckedChange = onDimLightChange,
                                modifier = Modifier.testTag("settings_dim_light_switch")
                            )
                        }

                        AnimatedVisibility(
                            visible = settings.dimLightEnabled,
                            enter = mengiExpandEnter(),
                            exit = mengiExpandExit()
                        ) {
                            val isDarkDim = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val dimWellBg = if (isDarkDim) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
                            val dimWellBorder = if (isDarkDim) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(dimWellBg)
                                    .border(0.9.dp, dimWellBorder, RoundedCornerShape(18.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = s.settingsDimLightLevel(dimPercent),
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.5.sp,
                                        lineHeight = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "$dimPercent%",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(0.20f to "20%", 0.35f to "35%", 0.55f to "55%").forEach { (preset, label) ->
                                        val selected = kotlin.math.abs(settings.dimLightLevel - preset) < 0.04f
                                        Surface(
                                            onClick = { onDimLightLevelChange(preset) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) {
                                                if (isDarkDim) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                                            } else {
                                                if (isDarkDim) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
                                            },
                                            border = if (selected) {
                                                BorderStroke(0.85.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                            } else {
                                                BorderStroke(0.85.dp, dimWellBorder)
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp)
                                                .testTag("settings_dim_preset_${label.dropLast(1)}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = label,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                                    color = if (selected) {
                                                        if (isDarkDim) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.BrightnessHigh,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Slider(
                                        value = settings.dimLightLevel.coerceIn(0.15f, 0.60f),
                                        onValueChange = onDimLightLevelChange,
                                        valueRange = 0.15f..0.60f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_dim_light_slider")
                                    )
                                    Icon(
                                        Icons.Filled.BrightnessLow,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 14.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                        )

                        // Text Size ("Ukubwa wa Maandishi")
                        val chatScale = settings.chatSizeScale.coerceIn(0.75f, 1.45f)
                        val chatSizePercent = (chatScale * 100f).roundToInt()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_chat_size_section"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FormatSize,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isSwLang) "Ukubwa wa Maandishi ($chatSizePercent%)" else "Text Size ($chatSizePercent%)",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    onClick = { onChatSizeScaleChange(1.0f) },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.testTag("settings_chat_size_reset_button")
                                ) {
                                    Text(
                                        text = "100%",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            // Live preview bubble container matching the matte Android Vision chat theme
                            val isDarkPreview = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val previewCanvasBg = if (isDarkPreview) {
                                MaterialTheme.colorScheme.background
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            val previewIncomingBg = if (isDarkPreview) {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            }
                            val previewIncomingBorder = if (isDarkPreview) {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                            val previewIncomingFg = MaterialTheme.colorScheme.onSurface
                            val previewOutgoingBg = if (isDarkPreview) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                            val previewOutgoingFg = if (isDarkPreview) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimary
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(previewCanvasBg)
                                    .border(0.9.dp, previewIncomingBorder, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Incoming sample bubble
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = (18f * chatScale).coerceIn(14f, 24f).dp,
                                        topEnd = (18f * chatScale).coerceIn(14f, 24f).dp,
                                        bottomEnd = (18f * chatScale).coerceIn(14f, 24f).dp,
                                        bottomStart = 6.dp
                                    ),
                                    color = previewIncomingBg,
                                    border = BorderStroke(0.9.dp, previewIncomingBorder),
                                    tonalElevation = 0.dp
                                ) {
                                    Text(
                                        text = if (isSwLang) "Habari! Ukubwa wa ujumbe utaonekana hivi." else "Hi! Your chat bubbles will look like this.",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = (15.0f * chatScale).sp,
                                        lineHeight = (21.0f * chatScale).sp,
                                        color = previewIncomingFg,
                                        modifier = Modifier.padding(
                                            horizontal = (13f * chatScale).coerceIn(10f, 18f).dp,
                                            vertical = (9f * chatScale).coerceIn(6f, 12f).dp
                                        )
                                    )
                                }

                                // Outgoing sample bubble
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = (18f * chatScale).coerceIn(14f, 24f).dp,
                                            topEnd = (18f * chatScale).coerceIn(14f, 24f).dp,
                                            bottomStart = (18f * chatScale).coerceIn(14f, 24f).dp,
                                            bottomEnd = 6.dp
                                        ),
                                        color = previewOutgoingBg,
                                        border = if (isDarkPreview) {
                                            BorderStroke(0.85.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                                        } else null
                                    ) {
                                        Text(
                                            text = if (isSwLang) "Sawa, inaonekana vizuri!" else "Looks great!",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = (15.0f * chatScale).sp,
                                            lineHeight = (21.0f * chatScale).sp,
                                            color = previewOutgoingFg,
                                            modifier = Modifier.padding(
                                                horizontal = (13f * chatScale).coerceIn(10f, 18f).dp,
                                                vertical = (9f * chatScale).coerceIn(6f, 12f).dp
                                            )
                                        )
                                    }
                                }

                                // Slider + Minus / Plus controls
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            onChatSizeScaleChange((chatScale - 0.05f).coerceIn(0.75f, 1.45f))
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("settings_chat_size_decrease_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Remove,
                                                contentDescription = if (isSwLang) "Punguza ukubwa wa chat" else "Decrease chat size",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Slider(
                                        value = chatScale,
                                        onValueChange = { onChatSizeScaleChange(it.coerceIn(0.75f, 1.45f)) },
                                        valueRange = 0.75f..1.45f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MaterialTheme.colorScheme.primary,
                                            activeTrackColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_chat_size_slider")
                                    )

                                    Surface(
                                        onClick = {
                                            onChatSizeScaleChange((chatScale + 0.05f).coerceIn(0.75f, 1.45f))
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("settings_chat_size_increase_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = if (isSwLang) "Ongeza ukubwa wa chat" else "Increase chat size",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Language Switcher
            item(key = "settings_language_card") {
                StaggeredEntrance(index = 1) {
                    SettingsSectionCard(
                        icon = Icons.Filled.Language,
                        title = s.settingsLanguageCard,
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = languageExpanded,
                        onToggleExpand = { languageExpanded = !languageExpanded },
                        statusBadge = settings.language.displayName,
                        statusBadgeColor = MaterialTheme.colorScheme.primary,
                        headerTestTag = "settings_language_header"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val isDarkLang = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            AppLanguage.entries.forEach { lang ->
                                val selected = settings.language == lang
                                Surface(
                                    onClick = { onLanguageChange(lang) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        if (isDarkLang) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
                                    } else {
                                        if (isDarkLang) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = if (selected) {
                                        BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                    } else {
                                        BorderStroke(0.85.dp, if (isDarkLang) MaterialTheme.colorScheme.outline.copy(alpha = 0.38f) else MaterialTheme.colorScheme.outlineVariant)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("settings_lang_${lang.code}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        val langFg = if (selected) {
                                            if (isDarkLang) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = langFg,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = if (lang == AppLanguage.SW) "Kiswahili" else "English",
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = langFg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2b. MengiCall & Phone Dial Quick Pop Bridge
            item(key = "settings_mengicall_bridge_card") {
                StaggeredEntrance(index = 2) {
                    val discovery = remember(
                        settings.mengiCallBridgeEnabled,
                        settings.preferredDialerPackage
                    ) {
                        MengiCallBridge.discoverDialers(
                            context = context,
                            bridgeEnabledOverride = settings.mengiCallBridgeEnabled,
                            preferredPackageOverride = settings.preferredDialerPackage
                        )
                    }
                    val isDarkCall = MaterialTheme.colorScheme.background.luminance() < 0.5f
                    val callWellBg = if (isDarkCall) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
                    val callWellBorder = if (isDarkCall) MaterialTheme.colorScheme.outline.copy(alpha = 0.36f) else MaterialTheme.colorScheme.outlineVariant
                    val callBadge = when {
                        !settings.mengiCallBridgeEnabled && !settings.quickSmsPopOnDialEnabled -> s.settingsOffShort
                        discovery.mengiCallLabel != null -> "MengiCall"
                        settings.quickSmsPopOnDialEnabled -> if (isSwLang) "Pop ON" else "Pop ON"
                        else -> s.settingsActiveShort
                    }

                    SettingsSectionCard(
                        icon = Icons.Filled.Call,
                        title = if (isSwLang) "MengiCall & Pop ya Simu (Dial)" else "MengiCall & Phone Dial Pop",
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = mengiCallExpanded,
                        onToggleExpand = { mengiCallExpanded = !mengiCallExpanded },
                        statusBadge = callBadge,
                        statusBadgeColor = MaterialTheme.colorScheme.primary,
                        headerTestTag = "settings_mengicall_header"
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // MengiCall Connection Status Banner
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = callWellBg,
                                border = BorderStroke(0.9.dp, callWellBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (discovery.mengiCallLabel != null) {
                                                if (isSwLang) "Imeunganishwa na ${discovery.mengiCallLabel}" else "Connected to ${discovery.mengiCallLabel}"
                                            } else if (discovery.activeTargetLabel != null) {
                                                if (isSwLang) "Programu ya Simu: ${discovery.activeTargetLabel}" else "Active Call App: ${discovery.activeTargetLabel}"
                                            } else {
                                                if (isSwLang) "MengiCall / Programu ya Simu Tayari" else "MengiCall / System Dialer Ready"
                                            },
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isSwLang) {
                                                "Piga simu moja kwa moja kupitia MengiCall na fungua Pop View haraka kutoka Phone Dial."
                                            } else {
                                                "Place calls directly via MengiCall and open an instant Pop View from Phone Dial."
                                            },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.76f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = if (discovery.mengiCallPackage != null) "MENGICALL" else if (isSwLang) "TAYARI" else "READY",
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Toggle 1: Connect Call actions to MengiCall
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isSwLang) "Unganisha Simu na MengiCall" else "Connect Calls with MengiCall",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isSwLang) {
                                            "Kitufe cha Piga Simu kwenye chat na mawasiliano kifungue MengiCall moja kwa moja"
                                        } else {
                                            "Route Call buttons in chats and contacts directly to MengiCall"
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = settings.mengiCallBridgeEnabled,
                                    onCheckedChange = onMengiCallBridgeChange,
                                    modifier = Modifier.testTag("settings_mengicall_bridge_switch")
                                )
                            }

                            // Dialer Target Selector Chips (Auto MengiCall + discovered dialers)
                            if (settings.mengiCallBridgeEnabled && discovery.dialers.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val autoSelected = settings.preferredDialerPackage.isBlank()
                                    FilterChip(
                                        selected = autoSelected,
                                        onClick = { onPreferredDialerPackageChange(MengiCallBridge.MODE_AUTO_MENGICALL) },
                                        label = {
                                            Text(
                                                text = if (isSwLang) "MengiCall (Auto)" else "MengiCall (Auto)",
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                    discovery.dialers.take(2).forEach { dialer ->
                                        val isSel = settings.preferredDialerPackage == dialer.packageName
                                        FilterChip(
                                            selected = isSel,
                                            onClick = { onPreferredDialerPackageChange(dialer.packageName) },
                                            label = {
                                                Text(
                                                    text = dialer.appLabel.take(16),
                                                    fontFamily = OutfitFontFamily,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = callWellBorder.copy(alpha = 0.65f))

                            // Toggle 2: Instant Quick Message Pop View from Phone Dial
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isSwLang) "Pop View ya SMS Kwenye Phone Dial" else "Quick SMS Pop View on Phone Dial",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isSwLang) {
                                            "Mtu akibonyeza Message kwenye Phone Dial au MengiCall, itokee Pop View ya haraka juu ya simu"
                                        } else {
                                            "When opening Message from Phone Dial or MengiCall, show an instant floating Pop View"
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = settings.quickSmsPopOnDialEnabled,
                                    onCheckedChange = onQuickSmsPopOnDialChange,
                                    modifier = Modifier.testTag("settings_quick_sms_pop_on_dial_switch")
                                )
                            }

                            // Action Buttons: Open MengiCall & Preview Quick Pop View
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        MengiCallBridge.openPreferredDialerOrMengiCall(context)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_open_mengicall_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isSwLang) "Fungua MengiCall" else "Open MengiCall",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Button(
                                    onClick = {
                                        val popIntent = Intent(context, QuickSmsPopActivity::class.java).apply {
                                            action = "com.example.ACTION_QUICK_SMS_POP"
                                        }
                                        runCatching { context.startActivity(popIntent) }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_preview_quick_pop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MarkChatUnread,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isSwLang) "Jaribu Pop View" else "Test Pop View",
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── CATEGORY 2: PRIVACY & SECURITY ──────────────────────────────────────────────
            item(key = "settings_cat_security") {
                SettingsCategoryHeader(
                    text = if (isSwLang) "Usalama & Faragha" else "Privacy & Security",
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // 3. Auto SMS Ad Blocker
            item(key = "settings_ad_blocker_card") {
                StaggeredEntrance(index = 2) {
                    SettingsSectionCard(
                        icon = Icons.Filled.Block,
                        title = s.adBlockerCardTitle,
                        accent = if (settings.autoBlockAdsEnabled) successAccent else MaterialTheme.colorScheme.error,
                        expanded = adBlockerExpanded,
                        onToggleExpand = { adBlockerExpanded = !adBlockerExpanded },
                        statusBadge = if (settings.autoBlockAdsEnabled) s.settingsActiveShort else s.settingsOffShort,
                        statusBadgeColor = if (settings.autoBlockAdsEnabled) successAccent else MaterialTheme.colorScheme.error,
                        headerTestTag = "settings_ad_blocker_header"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.adBlockerToggleTitle,
                                fontFamily = OutfitFontFamily,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Switch(
                                checked = settings.autoBlockAdsEnabled,
                                onCheckedChange = onAutoBlockAdsChange,
                                modifier = Modifier.testTag("settings_auto_block_ads_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onAutoSweepAdsNow,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_sweep_ads_button")
                        ) {
                            Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.adBlockerSweepBtn,
                                fontFamily = OutfitFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 4. Stealth App Icon
            item(key = "settings_stealth_card") {
                StaggeredEntrance(index = 3) {
                    SettingsSectionCard(
                        icon = Icons.Filled.VisibilityOff,
                        title = s.settingsStealthIconCard,
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = stealthIconExpanded,
                        onToggleExpand = { stealthIconExpanded = !stealthIconExpanded },
                        statusBadge = stealthModeBadge.take(14),
                        statusBadgeColor = MaterialTheme.colorScheme.primary,
                        headerTestTag = "settings_stealth_header"
                    ) {
                        OutlinedButton(
                            onClick = onOpenIconStealthDialog,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_icon_stealth_button")
                        ) {
                            Icon(Icons.Filled.VisibilityOff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stealthModeBadge,
                                fontFamily = OutfitFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 5. SIM & Security Shield Link
            item(key = "settings_sim_card") {
                StaggeredEntrance(index = 4) {
                    SettingsSectionCard(
                        icon = Icons.Filled.SimCard,
                        title = s.settingsSimPermsCard,
                        accent = MaterialTheme.colorScheme.secondary,
                        expanded = simSecurityExpanded,
                        onToggleExpand = { simSecurityExpanded = !simSecurityExpanded },
                        statusBadge = if (detectedSims.isNotEmpty()) simBadge.take(14) else null,
                        statusBadgeColor = MaterialTheme.colorScheme.secondary,
                        headerTestTag = "settings_sim_header"
                    ) {
                        if (detectedSims.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                detectedSims.forEach { sim ->
                                    val selected = sim.subscriptionId == settings.selectedSimSubId ||
                                        (settings.selectedSimSubId == -1 && sim == detectedSims.first())
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectSim(sim.subscriptionId) },
                                        label = {
                                            Text(
                                                text = sim.displayName,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRefreshSims,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = s.settingsRefreshSim,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = onOpenSecurityCenter,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_open_security_shield_button")
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.securityTitle,
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // ── CATEGORY 3: SYSTEM & DATA ───────────────────────────────────────────────────
            item(key = "settings_cat_system") {
                SettingsCategoryHeader(
                    text = if (isSwLang) "Mfumo & Hifadhi" else "System & Data",
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            // 6. Backup & Restore Center
            item(key = "settings_backup_card") {
                StaggeredEntrance(index = 5) {
                    SettingsSectionCard(
                        icon = Icons.Filled.CloudSync,
                        title = s.settingsBackupCardTitle,
                        accent = MaterialTheme.colorScheme.secondary,
                        expanded = backupExpanded,
                        onToggleExpand = { backupExpanded = !backupExpanded },
                        statusBadge = null,
                        statusBadgeColor = MaterialTheme.colorScheme.secondary,
                        headerTestTag = "settings_backup_header"
                    ) {
                        Button(
                            onClick = onOpenBackupRestore,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_open_backup_restore_button")
                        ) {
                            Icon(Icons.Filled.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.settingsBackupOpenBtn,
                                fontFamily = OutfitFontFamily,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 7. Adaptive Hardware Performance & Internal Database Engine
            item(key = "settings_engine_db_card") {
                StaggeredEntrance(index = 6) {
                    val tierBadge = if (isSwLang) deviceProfile.tier.labelSw else deviceProfile.tier.labelEn
                    val dbSizeLabel = remember(dbEngineStats.dbSizeBytes) {
                        val bytes = dbEngineStats.dbSizeBytes
                        when {
                            bytes >= 1024L * 1024L -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
                            bytes >= 1024L -> "${bytes / 1024L} KB"
                            else -> "$bytes B"
                        }
                    }
                    val systemSyncActive = dbEngineStats.isSmsBridgeActive || dbEngineStats.isContactsBridgeActive

                    SettingsSectionCard(
                        icon = Icons.Filled.Storage,
                        title = if (isSwLang) "Mfumo wa Simu & Database" else "Device Engine & Database",
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = engineDbExpanded,
                        onToggleExpand = { engineDbExpanded = !engineDbExpanded },
                        statusBadge = tierBadge,
                        statusBadgeColor = MaterialTheme.colorScheme.primary,
                        headerTestTag = "settings_engine_db_header"
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val isDarkEngine = MaterialTheme.colorScheme.background.luminance() < 0.5f
                            val engineWellBg = if (isDarkEngine) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow
                            val engineWellBorder = if (isDarkEngine) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant

                            // Hardware Capability Banner
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = engineWellBg,
                                border = BorderStroke(0.9.dp, engineWellBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Speed,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = deviceProfile.deviceModel,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 15.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = tierBadge,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = "RAM ${deviceProfile.availRamGbDisplay} / ${deviceProfile.totalRamGbDisplay} • ${deviceProfile.cpuCores} Cores • ${deviceProfile.androidVersionLabel}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)
                                    )
                                }
                            }

                            // Internal Database & Android System Bridge Metrics Grid
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SettingsMetricTile(
                                    value = "${dbEngineStats.totalMessages}",
                                    label = if (isSwLang) "Jumbe DB" else "DB Messages",
                                    modifier = Modifier.weight(1f)
                                )
                                SettingsMetricTile(
                                    value = "${dbEngineStats.systemContactsCount + dbEngineStats.localContacts}",
                                    label = if (isSwLang) "Mawasiliano" else "Contacts",
                                    modifier = Modifier.weight(1f)
                                )
                                SettingsMetricTile(
                                    value = dbSizeLabel,
                                    label = if (dbEngineStats.integrityOk) {
                                        if (isSwLang) "Afya: Imara" else "Health: OK"
                                    } else {
                                        if (isSwLang) "Kagua DB" else "Check DB"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Android System Live Sync Indicator
                            SettingsStatusRow(
                                icon = Icons.Filled.Memory,
                                title = if (isSwLang) "Usawazishaji (SMS & Contacts)" else "Live Sync (SMS & Contacts)",
                                statusText = if (systemSyncActive) {
                                    if (isSwLang) "IMEUNGANISHWA" else "LIVE"
                                } else {
                                    if (isSwLang) "TAYARI" else "READY"
                                }
                            )

                            // Background Engine Status
                            val bgReady = backgroundStatus.isPeriodicJobScheduled || backgroundStatus.isContentTriggerArmed
                            SettingsStatusRow(
                                icon = Icons.Filled.VerifiedUser,
                                title = if (isSwLang) "Background" else "Background Engine",
                                statusText = if (bgReady) {
                                    if (isSwLang) "IMEWASHWA" else "ACTIVE"
                                } else {
                                    if (isSwLang) "TAYARI" else "READY"
                                }
                            )

                            if (!backgroundStatus.isBatteryUnrestricted) {
                                OutlinedButton(
                                    onClick = onOpenBatterySettings,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_unrestricted_battery_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isSwLang) {
                                            "Ruhusu Background Kamili (Betri)"
                                        } else {
                                            "Allow Unrestricted Background (Battery)"
                                        },
                                        fontFamily = OutfitFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Button(
                                onClick = onOptimizeDatabaseNow,
                                enabled = !isOptimizingDatabase,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_optimize_database_button")
                            ) {
                                if (isOptimizingDatabase) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isOptimizingDatabase) {
                                        if (isSwLang) "Inaboresha Database..." else "Optimizing Database..."
                                    } else {
                                        if (isSwLang) "Boresha Database & Sawazisha" else "Optimize DB & System Sync"
                                    },
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .width(14.dp)
                .height(3.5.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary)
        )
        Text(
            text = text.uppercase(),
            fontFamily = OutfitFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.9.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SettingsMetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.9.dp, if (isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsStatusRow(
    icon: ImageVector,
    title: String,
    statusText: String
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow)
            .border(0.9.dp, if (isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = statusText,
                fontFamily = OutfitFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    accent: Color,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    statusBadge: String? = null,
    statusBadgeColor: Color = accent,
    headerTestTag: String? = null,
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardShape = RoundedCornerShape(24.dp)
    val cardBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
    val defaultBorder = if (isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.40f) else MaterialTheme.colorScheme.outlineVariant
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "settings_card_chevron"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg)
            .border(
                width = if (expanded) 1.25.dp else 0.95.dp,
                color = if (expanded) accent.copy(alpha = 0.55f) else defaultBorder,
                shape = cardShape
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 15.dp)
                    .then(if (headerTestTag != null) Modifier.testTag(headerTestTag) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(0.8.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
                }
                Text(
                    text = title,
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!expanded && !statusBadge.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusBadgeColor.copy(alpha = 0.15f),
                        border = BorderStroke(0.7.dp, statusBadgeColor.copy(alpha = 0.30f))
                    ) {
                        Text(
                            text = statusBadge,
                            fontFamily = OutfitFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusBadgeColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    modifier = Modifier
                        .size(21.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = mengiExpandEnter(),
                exit = mengiExpandExit()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 14.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
                    )
                    content()
                }
            }
        }
    }
}
