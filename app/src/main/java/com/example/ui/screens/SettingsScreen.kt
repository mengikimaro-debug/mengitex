package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.matteSwitchColors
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
import com.example.service.RcsChatEngine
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
 * Organized Solid Matte Settings Hub with crisp typography and clean category grouping.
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
    onAlwaysAwakeEngineChange: (Boolean) -> Unit = {},
    onMengiCallBridgeChange: (Boolean) -> Unit = {},
    onPreferredDialerPackageChange: (String) -> Unit = {},
    onQuickSmsPopOnDialChange: (Boolean) -> Unit = {},
    onRcsChatEnabledChange: (Boolean) -> Unit = {},
    onDeliveryReportsChange: (Boolean) -> Unit = {},
    onRcsReadReceiptsChange: (Boolean) -> Unit = {},
    onRcsTypingIndicatorsChange: (Boolean) -> Unit = {},
    onRcsAutoFallbackSmsChange: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val successAccent = MaterialTheme.colorScheme.primary

    var appearanceExpanded by remember { mutableStateOf(true) }
    var languageExpanded by remember { mutableStateOf(false) }
    var mengiCallExpanded by remember { mutableStateOf(true) }
    var rcsDeliveryExpanded by remember { mutableStateOf(true) }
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
            append(" • $dimPercent%")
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

        val overviewCardBg = MaterialTheme.colorScheme.surfaceContainerLowest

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
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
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
                        val wellBg = MaterialTheme.colorScheme.surfaceContainer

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
                                    text = if (isSwLang) "Mfumo / Mwanga / Giza" else "System / Light / Dark",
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(wellBg)
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                themeOptions.forEach { (mode, label, tag) ->
                                    val selected = settings.themeMode == mode
                                    val pillBg = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        wellBg
                                    }
                                    val pillFg = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(pillBg)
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
                            color = MaterialTheme.colorScheme.outlineVariant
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
                                colors = matteSwitchColors(),
                                modifier = Modifier.testTag("settings_dim_light_switch")
                            )
                        }

                        AnimatedVisibility(
                            visible = settings.dimLightEnabled,
                            enter = mengiExpandEnter(),
                            exit = mengiExpandExit()
                        ) {
                            val dimWellBg = MaterialTheme.colorScheme.surfaceContainer
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(dimWellBg)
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
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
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
                                                        MaterialTheme.colorScheme.onPrimary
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
                            color = MaterialTheme.colorScheme.outlineVariant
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

                            // Live preview bubble container using pure solid matte blocks
                            val previewCanvasBg = MaterialTheme.colorScheme.surfaceContainer
                            val previewIncomingBg = MaterialTheme.colorScheme.surfaceContainerHigh
                            val previewIncomingFg = MaterialTheme.colorScheme.onSurface
                            val previewOutgoingBg = MaterialTheme.colorScheme.primary
                            val previewOutgoingFg = MaterialTheme.colorScheme.onPrimary
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(previewCanvasBg)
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
                                        color = previewOutgoingBg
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
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                            AppLanguage.entries.forEach { lang ->
                                val selected = settings.language == lang
                                Surface(
                                    onClick = { onLanguageChange(lang) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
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
                                            MaterialTheme.colorScheme.onPrimary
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

            // 2b. MengiCall & Phone Dial Pop (Auto with Android System)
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
                    val callBadge = if (settings.mengiCallBridgeEnabled) "Auto" else s.settingsOffShort

                    SettingsSectionCard(
                        icon = Icons.Filled.Call,
                        title = "MengiCall & Pop View",
                        accent = MaterialTheme.colorScheme.primary,
                        expanded = mengiCallExpanded,
                        onToggleExpand = { mengiCallExpanded = !mengiCallExpanded },
                        statusBadge = callBadge,
                        statusBadgeColor = MaterialTheme.colorScheme.primary,
                        headerTestTag = "settings_mengicall_header"
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSwLang) "MengiCall (Auto)" else "MengiCall (Auto)",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = settings.mengiCallBridgeEnabled,
                                    onCheckedChange = onMengiCallBridgeChange,
                                    colors = matteSwitchColors(),
                                    modifier = Modifier.testTag("settings_mengicall_bridge_switch")
                                )
                            }

                            if (settings.mengiCallBridgeEnabled && discovery.dialers.size > 1) {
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
                                                text = "Auto",
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        border = null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            labelColor = MaterialTheme.colorScheme.onSurface,
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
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
                                            border = null,
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                labelColor = MaterialTheme.colorScheme.onSurface,
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                            }

                            FilledTonalButton(
                                onClick = { MengiCallBridge.openPreferredDialerOrMengiCall(context) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 46.dp)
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
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // 2c. Auto Android System RCS Chat & Delivery Ticks (✓✓)
            item(key = "settings_rcs_delivery_card") {
                StaggeredEntrance(index = 2) {
                    val rcsWellBg = MaterialTheme.colorScheme.surfaceContainer
                    val rcsBadge = if (settings.rcsChatEnabled) "Auto" else s.settingsOffShort

                    SettingsSectionCard(
                        icon = Icons.Filled.DoneAll,
                        title = if (isSwLang) "RCS Chat & Tiki (✓✓)" else "RCS Chat & Ticks (✓✓)",
                        accent = if (settings.rcsChatEnabled || settings.deliveryReportsEnabled) successAccent else MaterialTheme.colorScheme.outline,
                        expanded = rcsDeliveryExpanded,
                        onToggleExpand = { rcsDeliveryExpanded = !rcsDeliveryExpanded },
                        statusBadge = rcsBadge,
                        statusBadgeColor = if (settings.rcsChatEnabled) successAccent else MaterialTheme.colorScheme.outline,
                        headerTestTag = "settings_rcs_delivery_header"
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(rcsWellBg)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSwLang) "RCS Chat (Auto)" else "RCS Chat (Auto)",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = settings.rcsChatEnabled,
                                    onCheckedChange = onRcsChatEnabledChange,
                                    colors = matteSwitchColors(),
                                    modifier = Modifier.testTag("settings_rcs_chat_switch")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(rcsWellBg)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSwLang) "Tiki za Kufika (✓✓)" else "Delivery Ticks (✓✓)",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = settings.deliveryReportsEnabled,
                                    onCheckedChange = onDeliveryReportsChange,
                                    colors = matteSwitchColors(),
                                    modifier = Modifier.testTag("settings_delivery_reports_switch")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(rcsWellBg)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSwLang) "Uthibitisho wa Kusomwa" else "Read Receipts",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = settings.rcsReadReceiptsEnabled,
                                    onCheckedChange = onRcsReadReceiptsChange,
                                    colors = matteSwitchColors(),
                                    modifier = Modifier.testTag("settings_rcs_read_receipts_switch")
                                )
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
                                colors = matteSwitchColors(),
                                modifier = Modifier.testTag("settings_auto_block_ads_switch")
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FilledTonalButton(
                            onClick = onAutoSweepAdsNow,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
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
                        FilledTonalButton(
                            onClick = onOpenIconStealthDialog,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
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
                                        border = null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            labelColor = MaterialTheme.colorScheme.onSurface,
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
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
                            FilledTonalButton(
                                onClick = onRefreshSims,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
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
                            val engineWellBg = MaterialTheme.colorScheme.surfaceContainer

                            // Hardware Capability Banner
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = engineWellBg,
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

                            // Background & Always-Awake 24/7 Engine Status
                            val bgReady = backgroundStatus.isAlwaysAwakeServiceRunning ||
                                backgroundStatus.isPeriodicJobScheduled ||
                                backgroundStatus.isContentTriggerArmed
                            SettingsStatusRow(
                                icon = Icons.Filled.VerifiedUser,
                                title = if (isSwLang) "Background & Ulinzi" else "Background Engine",
                                statusText = when {
                                    backgroundStatus.isAlwaysAwakeServiceRunning ->
                                        if (isSwLang) "MACHO 24/7" else "AWAKE 24/7"
                                    bgReady -> if (isSwLang) "IMEWASHWA" else "ACTIVE"
                                    else -> if (isSwLang) "TAYARI" else "READY"
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSwLang) {
                                        "Fanya Kazi Macho Muda Wote (24/7)"
                                    } else {
                                        "Always-Awake 24/7 Engine"
                                    },
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = settings.alwaysAwakeEngineEnabled,
                                    onCheckedChange = onAlwaysAwakeEngineChange,
                                    colors = matteSwitchColors(),
                                    modifier = Modifier.testTag("settings_always_awake_switch")
                                )
                            }

                            if (!backgroundStatus.isBatteryUnrestricted) {
                                FilledTonalButton(
                                    onClick = onOpenBatterySettings,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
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
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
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
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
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
            color = MaterialTheme.colorScheme.primary
        ) {
            Text(
                text = statusText,
                fontFamily = OutfitFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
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
    val cardShape = RoundedCornerShape(24.dp)
    val cardBg = MaterialTheme.colorScheme.surfaceContainerLowest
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
                        .background(
                            if (expanded) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (expanded) MaterialTheme.colorScheme.onPrimaryContainer else accent,
                        modifier = Modifier.size(21.dp)
                    )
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
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    content()
                }
            }
        }
    }
}
