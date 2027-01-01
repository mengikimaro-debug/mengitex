package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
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
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.MengiLuxuryDecelerate
import com.example.ui.components.OneUi85SubScreenHeader
import com.example.ui.components.SettingsActionRow
import com.example.ui.components.SettingsCategoryHeader
import com.example.ui.components.SettingsExpandableRow
import com.example.ui.components.SettingsGroupCard
import com.example.ui.components.SettingsIconBadge
import com.example.ui.components.SettingsRowDivider
import com.example.ui.components.SettingsToggleRow
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.SystemUpgradeAllState
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.mengiExpandEnter
import com.example.ui.components.mengiExpandExit
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Clean, organized solid matte Settings hub with grouped category cards,
 * direct one-tap options, clear subtitles, and accessible 48.dp touch targets.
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
    val isSwLang = settings.language == AppLanguage.SW

    var textSizeExpanded by remember { mutableStateOf(false) }
    var rcsExpanded by remember { mutableStateOf(false) }

    val dimPercent = (settings.dimLightLevel * 100f).roundToInt()
    val chatScale = settings.chatSizeScale.coerceIn(0.75f, 1.45f)
    val chatSizePercent = (chatScale * 100f).roundToInt()

    val stealthModeBadge = when (settings.launcherIconMode) {
        LauncherIconMode.VISIBLE -> s.iconVisibleLabel
        LauncherIconMode.DISGUISE_CALC -> s.iconDisguiseLabel
        LauncherIconMode.HIDDEN -> s.iconHiddenLabel
    }

    val rcsBadge = if (settings.rcsChatEnabled) {
        if (isSwLang) "Imewashwa" else "On"
    } else {
        s.settingsOffShort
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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // ── 1. DISPLAY & LANGUAGE ───────────────────────────────────────────
                item(key = "settings_cat_display") {
                    SettingsCategoryHeader(
                        text = if (isSwLang) "Mwonekano & Lugha" else "Display & Language"
                    )
                }

                item(key = "settings_display_group") {
                    StaggeredEntrance(index = 0) {
                        SettingsGroupCard {
                            // Theme selector (System / Jet Smoke / Jet Black)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SettingsIconBadge(
                                        icon = when (settings.themeMode) {
                                            AppThemeMode.SYSTEM -> Icons.Filled.BrightnessAuto
                                            AppThemeMode.LIGHT -> Icons.Filled.BrightnessHigh
                                            AppThemeMode.DARK -> Icons.Filled.DarkMode
                                        },
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = if (isSwLang) "Mandhari ya App" else "App Theme",
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 15.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = when (settings.themeMode) {
                                                AppThemeMode.SYSTEM -> if (isSwLang) "Inafuata mfumo wa simu" else "Follows device setting"
                                                AppThemeMode.LIGHT -> "Jet Smoke"
                                                AppThemeMode.DARK -> "Jet Black"
                                            },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                val themeOptions = listOf(
                                    Triple(AppThemeMode.SYSTEM, if (isSwLang) "Mfumo" else "System", "settings_theme_system"),
                                    Triple(AppThemeMode.LIGHT, "Jet Smoke", "settings_theme_light"),
                                    Triple(AppThemeMode.DARK, "Jet Black", "settings_theme_dark")
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(0.85.dp, luxuryVerticalRimBrush(), RoundedCornerShape(16.dp))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    themeOptions.forEach { (mode, label, tag) ->
                                        val selected = settings.themeMode == mode
                                        val tabBg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerLow,
                                            animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                                            label = "theme_tab_bg_$tag"
                                        )
                                        val tabFg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                                            label = "theme_tab_fg_$tag"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(tabBg)
                                                .premiumBounceClickable(pressedScale = 0.96f) {
                                                    onThemeModeChange(mode)
                                                }
                                                .testTag(tag),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 12.5.sp,
                                                lineHeight = 15.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = tabFg,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsRowDivider()

                            // Dim Light toggle + expandable intensity controls
                            SettingsToggleRow(
                                icon = Icons.Filled.BrightnessLow,
                                title = s.settingsDimLightTitle,
                                subtitle = if (settings.dimLightEnabled) {
                                    if (isSwLang) "Kiwango cha giza: $dimPercent%" else "Dim intensity: $dimPercent%"
                                } else {
                                    if (isSwLang) "Punguza mwanga usiku" else "Softer matte contrast at night"
                                },
                                checked = settings.dimLightEnabled,
                                onCheckedChange = onDimLightChange,
                                switchTestTag = "settings_dim_light_switch"
                            )

                            AnimatedVisibility(
                                visible = settings.dimLightEnabled,
                                enter = mengiExpandEnter(),
                                exit = mengiExpandExit()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(0.8.dp, luxuryVerticalRimBrush(), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(0.20f to "20%", 0.35f to "35%", 0.55f to "55%").forEach { (preset, label) ->
                                            val selected = abs(settings.dimLightLevel - preset) < 0.04f
                                            Surface(
                                                onClick = { onDimLightLevelChange(preset) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                                },
                                                border = BorderStroke(0.85.dp, luxuryVerticalRimBrush(highlighted = selected)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .heightIn(min = 40.dp)
                                                    .testTag("settings_dim_preset_${label.dropLast(1)}")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = label,
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontSize = 12.5.sp,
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

                            SettingsRowDivider()

                            // Collapsible Text Size row with live bubble preview
                            SettingsExpandableRow(
                                icon = Icons.Filled.FormatSize,
                                title = if (isSwLang) "Ukubwa wa Maandishi" else "Text Size",
                                subtitle = if (isSwLang) "Badili ukubwa wa ujumbe kwenye chat" else "Adjust message bubble text scale",
                                badgeText = "$chatSizePercent%",
                                expanded = textSizeExpanded,
                                onToggleExpand = { textSizeExpanded = !textSizeExpanded },
                                headerTestTag = "settings_chat_size_section"
                            )

                            AnimatedVisibility(
                                visible = textSizeExpanded,
                                enter = mengiExpandEnter(),
                                exit = mengiExpandExit()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(0.8.dp, luxuryVerticalRimBrush(), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(
                                            topStart = (16f * chatScale).coerceIn(12f, 22f).dp,
                                            topEnd = (16f * chatScale).coerceIn(12f, 22f).dp,
                                            bottomEnd = (16f * chatScale).coerceIn(12f, 22f).dp,
                                            bottomStart = 6.dp
                                        ),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = if (isSwLang) "Habari! Ujumbe utaonekana hivi." else "Hi! Messages look like this.",
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = (14.5f * chatScale).sp,
                                            lineHeight = (20f * chatScale).sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(
                                                topStart = (16f * chatScale).coerceIn(12f, 22f).dp,
                                                topEnd = (16f * chatScale).coerceIn(12f, 22f).dp,
                                                bottomStart = (16f * chatScale).coerceIn(12f, 22f).dp,
                                                bottomEnd = 6.dp
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = if (isSwLang) "Sawa, safi sana!" else "Looks crisp!",
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = (14.5f * chatScale).sp,
                                                lineHeight = (20f * chatScale).sp,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = { onChatSizeScaleChange((chatScale - 0.05f).coerceIn(0.75f, 1.45f)) },
                                            modifier = Modifier.testTag("settings_chat_size_decrease_button")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Remove,
                                                    contentDescription = if (isSwLang) "Punguza maandishi" else "Decrease text size",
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
                                        IconButton(
                                            onClick = { onChatSizeScaleChange((chatScale + 0.05f).coerceIn(0.75f, 1.45f)) },
                                            modifier = Modifier.testTag("settings_chat_size_increase_button")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Add,
                                                    contentDescription = if (isSwLang) "Ongeza maandishi" else "Increase text size",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Surface(
                                            onClick = { onChatSizeScaleChange(1.0f) },
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            border = BorderStroke(0.85.dp, luxuryVerticalRimBrush(highlighted = true)),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("settings_chat_size_reset_button")
                                        ) {
                                            Text(
                                                text = if (isSwLang) "Rejesha 100%" else "Reset 100%",
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsRowDivider()

                            // Direct inline Language Switcher
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SettingsIconBadge(
                                        icon = Icons.Filled.Language,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = s.settingsLanguageCard,
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = settings.language.displayName,
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(0.85.dp, luxuryVerticalRimBrush(), RoundedCornerShape(16.dp))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppLanguage.entries.forEach { lang ->
                                        val selected = settings.language == lang
                                        val langBg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainerLow,
                                            animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                                            label = "lang_tab_bg_${lang.code}"
                                        )
                                        val langFg by animateColorAsState(
                                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                                            label = "lang_tab_fg_${lang.code}"
                                        )
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(langBg)
                                                .premiumBounceClickable(pressedScale = 0.96f) {
                                                    onLanguageChange(lang)
                                                }
                                                .testTag("settings_lang_${lang.code}"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = langFg,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = if (lang == AppLanguage.SW) "Kiswahili" else "English",
                                                fontFamily = OutfitFontFamily,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = langFg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── 2. CALLS & MESSAGING ────────────────────────────────────────────
                item(key = "settings_cat_comms") {
                    SettingsCategoryHeader(
                        text = if (isSwLang) "Simu & Ujumbe" else "Calls & Messaging"
                    )
                }

                item(key = "settings_comms_group") {
                    StaggeredEntrance(index = 1) {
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

                        SettingsGroupCard {
                            // MengiCall Auto toggle
                            SettingsToggleRow(
                                icon = Icons.Filled.Call,
                                title = "MengiCall (Auto)",
                                subtitle = if (isSwLang) "Unganisha simu na programu ya kupigia" else "Bridge calls with your dialer app",
                                checked = settings.mengiCallBridgeEnabled,
                                onCheckedChange = onMengiCallBridgeChange,
                                switchTestTag = "settings_mengicall_bridge_switch"
                            )

                            AnimatedVisibility(
                                visible = settings.mengiCallBridgeEnabled,
                                enter = mengiExpandEnter(),
                                exit = mengiExpandExit()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (discovery.dialers.size > 1) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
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
                                                border = BorderStroke(
                                                    0.85.dp,
                                                    if (autoSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                ),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            )
                                            discovery.dialers.take(3).forEach { dialer ->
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
                                                    border = BorderStroke(
                                                        0.85.dp,
                                                        if (isSel) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                    ),
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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

                            SettingsRowDivider()

                            // Quick SMS Pop on Dial (now cleanly exposed)
                            SettingsToggleRow(
                                icon = Icons.Filled.Sms,
                                title = if (isSwLang) "Dirisha la SMS unapopiga" else "Quick SMS Pop on Dial",
                                subtitle = if (isSwLang) "Onyesha SMS ya haraka wakati wa kupiga simu" else "Offer a quick text popup when placing calls",
                                checked = settings.quickSmsPopOnDialEnabled,
                                onCheckedChange = onQuickSmsPopOnDialChange,
                                switchTestTag = "settings_quick_sms_pop_switch"
                            )

                            SettingsRowDivider()

                            // Collapsible RCS & Delivery Ticks group with all 5 real options
                            SettingsExpandableRow(
                                icon = Icons.Filled.DoneAll,
                                title = if (isSwLang) "RCS Chat & Tiki (✓✓)" else "RCS Chat & Ticks (✓✓)",
                                subtitle = if (isSwLang) "Tiki za kufika, kusomwa na RCS" else "Delivery ticks, read receipts & RCS",
                                badgeText = rcsBadge,
                                expanded = rcsExpanded,
                                onToggleExpand = { rcsExpanded = !rcsExpanded },
                                headerTestTag = "settings_rcs_delivery_header"
                            )

                            AnimatedVisibility(
                                visible = rcsExpanded,
                                enter = mengiExpandEnter(),
                                exit = mengiExpandExit()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(0.8.dp, luxuryVerticalRimBrush(), RoundedCornerShape(16.dp))
                                ) {
                                    SettingsToggleRow(
                                        icon = Icons.AutoMirrored.Filled.Chat,
                                        title = if (isSwLang) "RCS Chat (Auto)" else "RCS Chat (Auto)",
                                        subtitle = if (isSwLang) "Inatumia intaneti inapopatikana" else "Use internet chat when available",
                                        checked = settings.rcsChatEnabled,
                                        onCheckedChange = onRcsChatEnabledChange,
                                        switchTestTag = "settings_rcs_chat_switch"
                                    )
                                    SettingsRowDivider(startIndent = 64.dp, endIndent = 14.dp)
                                    SettingsToggleRow(
                                        icon = Icons.Filled.DoneAll,
                                        title = if (isSwLang) "Tiki za Kufika (✓✓)" else "Delivery Ticks (✓✓)",
                                        subtitle = if (isSwLang) "Thibitisha SMS imefika kwa mpokeaji" else "Confirm when messages are delivered",
                                        checked = settings.deliveryReportsEnabled,
                                        onCheckedChange = onDeliveryReportsChange,
                                        switchTestTag = "settings_delivery_reports_switch"
                                    )
                                    SettingsRowDivider(startIndent = 64.dp, endIndent = 14.dp)
                                    SettingsToggleRow(
                                        icon = Icons.Filled.MarkChatRead,
                                        title = if (isSwLang) "Uthibitisho wa Kusomwa" else "Read Receipts",
                                        subtitle = if (isSwLang) "Onyesha ujumbe ukishasomwa" else "Show when messages are read",
                                        checked = settings.rcsReadReceiptsEnabled,
                                        onCheckedChange = onRcsReadReceiptsChange,
                                        switchTestTag = "settings_rcs_read_receipts_switch"
                                    )
                                    SettingsRowDivider(startIndent = 64.dp, endIndent = 14.dp)
                                    SettingsToggleRow(
                                        icon = Icons.Filled.Keyboard,
                                        title = if (isSwLang) "Kiashiria cha Kuandika" else "Typing Indicators",
                                        subtitle = if (isSwLang) "Onyesha mtu anapoandika jibu" else "Show when the other person is typing",
                                        checked = settings.rcsTypingIndicatorsEnabled,
                                        onCheckedChange = onRcsTypingIndicatorsChange,
                                        switchTestTag = "settings_rcs_typing_switch"
                                    )
                                    SettingsRowDivider(startIndent = 64.dp, endIndent = 14.dp)
                                    SettingsToggleRow(
                                        icon = Icons.Filled.Sms,
                                        title = if (isSwLang) "Rudi SMS Kiotomatiki" else "Auto Fallback to SMS",
                                        subtitle = if (isSwLang) "Tuma SMS ya kawaida mtandao ukikosekana" else "Send standard SMS if RCS is offline",
                                        checked = settings.rcsAutoFallbackSms,
                                        onCheckedChange = onRcsAutoFallbackSmsChange,
                                        switchTestTag = "settings_rcs_fallback_switch"
                                    )
                                }
                            }

                            SettingsRowDivider()

                            // SIM Card selector directly visible inside the group
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                    .testTag("settings_sim_header"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    SettingsIconBadge(
                                        icon = Icons.Filled.SimCard,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (isSwLang) "Kadi ya SIM ya Kutuma" else "Sending SIM Card",
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (detectedSims.isEmpty()) {
                                                s.drawerSimAuto
                                            } else {
                                                detectedSims.firstOrNull { it.subscriptionId == settings.selectedSimSubId }?.displayName
                                                    ?: detectedSims.first().displayName
                                            },
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = onRefreshSims,
                                        modifier = Modifier.testTag("settings_refresh_sim_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = s.settingsRefreshSim,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                if (detectedSims.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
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
                                                border = BorderStroke(
                                                    0.85.dp,
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                                ),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── 3. PRIVACY & SECURITY ───────────────────────────────────────────
                item(key = "settings_cat_security") {
                    SettingsCategoryHeader(
                        text = if (isSwLang) "Usalama & Faragha" else "Privacy & Security"
                    )
                }

                item(key = "settings_security_group") {
                    StaggeredEntrance(index = 2) {
                        SettingsGroupCard {
                            SettingsToggleRow(
                                icon = Icons.Filled.Block,
                                title = s.adBlockerCardTitle,
                                subtitle = s.adBlockerToggleTitle,
                                checked = settings.autoBlockAdsEnabled,
                                onCheckedChange = onAutoBlockAdsChange,
                                switchTestTag = "settings_auto_block_ads_switch",
                                iconTint = if (settings.autoBlockAdsEnabled) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                iconContainerColor = if (settings.autoBlockAdsEnabled) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                }
                            )

                            SettingsRowDivider()

                            SettingsActionRow(
                                icon = Icons.Filled.CleaningServices,
                                title = s.adBlockerSweepBtn,
                                subtitle = if (isSwLang) "Chuja na safisha matangazo yaliyopo" else "Scan and clean existing spam ads",
                                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                testTag = "settings_sweep_ads_button",
                                onClick = onAutoSweepAdsNow
                            )

                            SettingsRowDivider()

                            SettingsActionRow(
                                icon = Icons.Filled.VisibilityOff,
                                title = s.settingsStealthIconCard,
                                subtitle = if (isSwLang) "Badili au ficha aikoni ya app" else "Disguise or hide launcher icon",
                                badgeText = stealthModeBadge.take(14),
                                testTag = "settings_icon_stealth_button",
                                onClick = onOpenIconStealthDialog
                            )

                            SettingsRowDivider()

                            SettingsActionRow(
                                icon = Icons.Filled.Shield,
                                title = s.securityTitle,
                                subtitle = if (isSwLang) "PIN, biometri na ulinzi wa data" else "PIN, biometrics and data shield",
                                testTag = "settings_open_security_shield_button",
                                onClick = onOpenSecurityCenter
                            )
                        }
                    }
                }

                // ── 4. SYSTEM & DATA ────────────────────────────────────────────────
                item(key = "settings_cat_system") {
                    SettingsCategoryHeader(
                        text = if (isSwLang) "Mfumo & Hifadhi" else "System & Data"
                    )
                }

                item(key = "settings_system_group") {
                    StaggeredEntrance(index = 3) {
                        SettingsGroupCard {
                            SettingsActionRow(
                                icon = Icons.Filled.CloudSync,
                                title = s.settingsBackupCardTitle,
                                subtitle = s.settingsBackupOpenBtn,
                                testTag = "settings_open_backup_restore_button",
                                onClick = onOpenBackupRestore
                            )

                            SettingsRowDivider()

                            SettingsToggleRow(
                                icon = Icons.Filled.VerifiedUser,
                                title = if (isSwLang) "Macho Muda Wote" else "Always-Awake",
                                subtitle = if (isSwLang) "Inazuia app kulala (hutumia betri zaidi)" else "Keeps engine awake (uses more battery)",
                                checked = settings.alwaysAwakeEngineEnabled,
                                onCheckedChange = onAlwaysAwakeEngineChange,
                                switchTestTag = "settings_always_awake_switch"
                            )

                            if (!backgroundStatus.isBatteryUnrestricted) {
                                SettingsRowDivider()
                                SettingsActionRow(
                                    icon = Icons.Filled.VerifiedUser,
                                    title = if (isSwLang) "Ruhusu Betri" else "Unrestricted Battery",
                                    subtitle = if (isSwLang) "Epuka simu kufunga SMS nyuma" else "Prevent system from killing SMS sync",
                                    iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    testTag = "settings_unrestricted_battery_button",
                                    onClick = onOpenBatterySettings
                                )
                            }

                            SettingsRowDivider()

                            SettingsActionRow(
                                icon = Icons.Filled.Sync,
                                title = if (isOptimizingDatabase) {
                                    if (isSwLang) "Inaboresha..." else "Optimizing..."
                                } else {
                                    if (isSwLang) "Boresha & Sawazisha" else "Optimize & Sync"
                                },
                                subtitle = if (isSwLang) "Safisha hifadhi na sawazisha SMS" else "Compact storage and sync SMS",
                                enabled = !isOptimizingDatabase,
                                showChevron = !isOptimizingDatabase,
                                testTag = "settings_optimize_database_button",
                                trailingContent = if (isOptimizingDatabase) {
                                    {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else null,
                                onClick = onOptimizeDatabaseNow
                            )
                        }
                    }
                }
            }
        }
    }
}
