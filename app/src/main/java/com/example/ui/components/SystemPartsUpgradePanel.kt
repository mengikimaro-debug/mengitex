package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SystemPartId {
    SIM_TELEPHONY,
    SMS_ENGINE,
    CONTACTS_REACTIONS,
    AD_SHIELD_NOTIFS,
    VAULT_CACHE,
    APP_STORAGE_XML,
    RCS_NETWORK,
    OTA_INSTALLER
}

enum class SystemPartUpgradeStage {
    IDLE,
    UPGRADING,
    UPGRADED,
    ATTENTION
}

data class SystemPartState(
    val id: SystemPartId,
    val stage: SystemPartUpgradeStage = SystemPartUpgradeStage.IDLE,
    val detailSw: String = "",
    val detailEn: String = ""
)

data class SystemUpgradeAllState(
    val isRunning: Boolean = false,
    val completedCount: Int = 0,
    val totalParts: Int = SystemPartId.entries.size,
    val lastUpgradedMillis: Long = 0L,
    val parts: List<SystemPartState> = defaultSystemParts()
)

fun defaultSystemParts(): List<SystemPartState> = listOf(
    SystemPartState(
        id = SystemPartId.SIM_TELEPHONY,
        detailSw = "SIM, kengele na background",
        detailEn = "SIMs, alarms & background"
    ),
    SystemPartState(
        id = SystemPartId.SMS_ENGINE,
        detailSw = "Ulandanishi wa SMS & daraja",
        detailEn = "SMS delta sync & bridge"
    ),
    SystemPartState(
        id = SystemPartId.CONTACTS_REACTIONS,
        detailSw = "Anwani, pins & emoji",
        detailEn = "Contacts, pins & emoji"
    ),
    SystemPartState(
        id = SystemPartId.AD_SHIELD_NOTIFS,
        detailSw = "Kinga ya matangazo & arifa",
        detailEn = "Ad-Shield & notif channels"
    ),
    SystemPartState(
        id = SystemPartId.VAULT_CACHE,
        detailSw = "SQLite WAL, AES-256 & Cache",
        detailEn = "SQLite WAL, AES-256 & Cache"
    ),
    SystemPartState(
        id = SystemPartId.APP_STORAGE_XML,
        detailSw = "App Storage & XML Vault",
        detailEn = "App Storage & XML Vault"
    ),
    SystemPartState(
        id = SystemPartId.RCS_NETWORK,
        detailSw = "RCS, 5G/4G & HTTP/2 Turbo",
        detailEn = "RCS, 5G/4G & HTTP/2 Turbo"
    ),
    SystemPartState(
        id = SystemPartId.OTA_INSTALLER,
        detailSw = "Android Auto-OTA Installer",
        detailEn = "Android Auto-OTA Engine"
    )
)

private fun SystemPartId.icon(): ImageVector = when (this) {
    SystemPartId.SIM_TELEPHONY -> Icons.Filled.SimCard
    SystemPartId.SMS_ENGINE -> Icons.Filled.MarkChatRead
    SystemPartId.CONTACTS_REACTIONS -> Icons.Filled.Contacts
    SystemPartId.AD_SHIELD_NOTIFS -> Icons.Filled.NotificationsActive
    SystemPartId.VAULT_CACHE -> Icons.Filled.EnhancedEncryption
    SystemPartId.APP_STORAGE_XML -> Icons.Filled.Storage
    SystemPartId.RCS_NETWORK -> Icons.Filled.Speed
    SystemPartId.OTA_INSTALLER -> Icons.Filled.SystemUpdate
}

private fun SystemPartId.title(isSw: Boolean): String = when (this) {
    SystemPartId.SIM_TELEPHONY -> if (isSw) "SIM & Simu" else "SIM & Telephony"
    SystemPartId.SMS_ENGINE -> if (isSw) "Injini ya SMS" else "SMS Engine"
    SystemPartId.CONTACTS_REACTIONS -> if (isSw) "Anwani & Emoji" else "Contacts & Emoji"
    SystemPartId.AD_SHIELD_NOTIFS -> if (isSw) "Kinga & Arifa" else "Ad-Shield & Alerts"
    SystemPartId.VAULT_CACHE -> if (isSw) "Vault & Cache" else "Vault & Cache"
    SystemPartId.APP_STORAGE_XML -> if (isSw) "App Storage & XML" else "App Storage & XML"
    SystemPartId.RCS_NETWORK -> if (isSw) "RCS & HTTP/2" else "RCS & HTTP/2"
    SystemPartId.OTA_INSTALLER -> if (isSw) "OTA Auto-Install" else "OTA Auto-Install"
}

/**
 * Interactive 8-Part App & System Upgrade Matrix for the Upgrade Hub screen.
 * Displays live telemetry + per-part progress across all 8 core MengiTex subsystems and allows
 * either a 1-tap full app/system upgrade or tapping any individual part to refresh/upgrade it.
 */
@Composable
fun SystemPartsUpgradePanel(
    state: SystemUpgradeAllState,
    isSw: Boolean,
    isBusyExternal: Boolean,
    onUpgradeAllParts: () -> Unit,
    onUpgradeSinglePart: (SystemPartId) -> Unit,
    systemTelemetryBadges: List<Pair<String, String>> = emptyList(),
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer = MaterialTheme.colorScheme.onTertiaryContainer

    val upgradedCount = state.parts.count { it.stage == SystemPartUpgradeStage.UPGRADED }
    val allUpgraded = upgradedCount == state.totalParts && !state.isRunning && state.lastUpgradedMillis > 0L
    val progressFrac = if (state.totalParts > 0) {
        (state.completedCount.toFloat() / state.totalParts.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = if (state.isRunning) progressFrac.coerceAtLeast(0.12f) else if (allUpgraded) 1f else progressFrac,
        animationSpec = spring(
            dampingRatio = 0.84f,
            stiffness = Spring.StiffnessLow
        ),
        label = "system_parts_progress"
    )
    val lastSyncLabel = remember(state.lastUpgradedMillis, state.totalParts, isSw) {
        if (state.lastUpgradedMillis <= 0L) {
            if (isSw) "Sehemu ${state.totalParts} tayari" else "${state.totalParts} subsystems ready"
        } else {
            val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val timeStr = fmt.format(Date(state.lastUpgradedMillis))
            if (isSw) "Imesasishwa $timeStr" else "Upgraded at $timeStr"
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("system_parts_upgrade_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isSw) "Maboresho ya Sehemu Zote (${state.totalParts}/${state.totalParts})" else "All System Parts Upgrade (${state.totalParts}/${state.totalParts})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (state.isRunning) {
                            if (isSw) "Inaboresha sehemu ${state.completedCount}/${state.totalParts}..." else "Upgrading part ${state.completedCount}/${state.totalParts}..."
                        } else {
                            lastSyncLabel
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (allUpgraded) primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = "$upgradedCount/${state.totalParts}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (allUpgraded) onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (allUpgraded) primaryColor else MaterialTheme.colorScheme.tertiary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round
            )

            if (systemTelemetryBadges.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    systemTelemetryBadges.take(3).forEach { (label, value) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 2-Column 8-Part Matrix
            val partRows = remember(state.parts) { state.parts.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                partRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { part ->
                            SystemPartTile(
                                part = part,
                                isSw = isSw,
                                enabled = !state.isRunning && !isBusyExternal,
                                onClick = { onUpgradeSinglePart(part.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Primary 1-Tap Upgrade All Parts Pill Action
            val ctaEnabled = !state.isRunning && !isBusyExternal
            val ctaBg by animateColorAsState(
                targetValue = if (allUpgraded) primaryContainer else primaryColor,
                animationSpec = tween(260, easing = MengiEmphasizedDecelerate),
                label = "system_parts_cta_bg"
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = ctaBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .premiumBounceClickable(enabled = ctaEnabled, pressedScale = 0.975f, onClick = onUpgradeAllParts)
                    .testTag("system_parts_upgrade_all_cta")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(17.dp),
                            strokeWidth = 2.2.dp,
                            color = onPrimaryColor
                        )
                    } else {
                        Icon(
                            imageVector = if (allUpgraded) Icons.Filled.Verified else Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = if (allUpgraded) onPrimaryContainer else onPrimaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            state.isRunning -> if (isSw) "Inaboresha Sehemu Zote (${state.completedCount}/${state.totalParts})..." else "Upgrading All Parts (${state.completedCount}/${state.totalParts})..."
                            allUpgraded -> if (isSw) "Sehemu Zote ${state.totalParts} Zimeboreshwa • Rudia" else "All ${state.totalParts} Parts Upgraded • Run Again"
                            else -> if (isSw) "Boresha Sehemu Zote ${state.totalParts} Sasa" else "Upgrade All ${state.totalParts} System Parts Now"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (allUpgraded) onPrimaryContainer else onPrimaryColor
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemPartTile(
    part: SystemPartState,
    isSw: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetTileBg = when (part.stage) {
        SystemPartUpgradeStage.UPGRADED -> MaterialTheme.colorScheme.primaryContainer
        SystemPartUpgradeStage.UPGRADING -> MaterialTheme.colorScheme.tertiaryContainer
        SystemPartUpgradeStage.ATTENTION -> MaterialTheme.colorScheme.secondaryContainer
        SystemPartUpgradeStage.IDLE -> MaterialTheme.colorScheme.surfaceContainer
    }
    val targetContentTint = when (part.stage) {
        SystemPartUpgradeStage.UPGRADED -> MaterialTheme.colorScheme.onPrimaryContainer
        SystemPartUpgradeStage.UPGRADING -> MaterialTheme.colorScheme.onTertiaryContainer
        SystemPartUpgradeStage.ATTENTION -> MaterialTheme.colorScheme.onSecondaryContainer
        SystemPartUpgradeStage.IDLE -> MaterialTheme.colorScheme.onSurface
    }
    val tileBg by animateColorAsState(
        targetValue = targetTileBg,
        animationSpec = tween(240, easing = MengiEmphasizedDecelerate),
        label = "system_part_bg_${part.id.name}"
    )
    val contentTint by animateColorAsState(
        targetValue = targetContentTint,
        animationSpec = tween(220, easing = MengiEmphasizedDecelerate),
        label = "system_part_tint_${part.id.name}"
    )
    val tilePopScale by animateFloatAsState(
        targetValue = when (part.stage) {
            SystemPartUpgradeStage.UPGRADING -> 1.02f
            else -> 1f
        },
        animationSpec = MengiMotion.spatialBouncy(),
        label = "system_part_pop_${part.id.name}"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = tileBg,
        modifier = modifier
            .heightIn(min = 66.dp)
            .graphicsLayer {
                scaleX = tilePopScale
                scaleY = tilePopScale
            }
            .clip(RoundedCornerShape(16.dp))
            .premiumBounceClickable(enabled = enabled, pressedScale = 0.965f, onClick = onClick)
            .testTag("system_part_tile_${part.id.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = part.id.icon(),
                    contentDescription = part.id.title(isSw),
                    tint = if (part.stage == SystemPartUpgradeStage.IDLE) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        contentTint
                    },
                    modifier = Modifier.size(18.dp)
                )
                AnimatedContent(
                    targetState = part.stage,
                    transitionSpec = {
                        (scaleIn(initialScale = 0.72f, animationSpec = MengiMotion.spatialBouncy()) + fadeIn(tween(150))) togetherWith
                            (scaleOut(targetScale = 0.75f, animationSpec = tween(120)) + fadeOut(tween(100)))
                    },
                    label = "system_part_stage_icon_${part.id.name}"
                ) { stage ->
                    when (stage) {
                        SystemPartUpgradeStage.UPGRADING -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = contentTint
                            )
                        }
                        SystemPartUpgradeStage.UPGRADED -> {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = contentTint,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        SystemPartUpgradeStage.ATTENTION -> {
                            Icon(
                                imageVector = Icons.Filled.PriorityHigh,
                                contentDescription = null,
                                tint = contentTint,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        SystemPartUpgradeStage.IDLE -> {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                    }
                }
            }
            Text(
                text = part.id.title(isSw),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val detail = if (isSw) part.detailSw else part.detailEn
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact 8-segment status strip embedded in Settings -> GithubUpdateSection so users
 * can monitor and trigger a full 8-part app & system upgrade directly from Settings.
 */
@Composable
fun CompactSystemPartsStrip(
    state: SystemUpgradeAllState,
    isSw: Boolean,
    enabled: Boolean,
    onUpgradeAllParts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val upgradedCount = state.parts.count { it.stage == SystemPartUpgradeStage.UPGRADED }
    val allDone = upgradedCount == state.totalParts && !state.isRunning && state.lastUpgradedMillis > 0L

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (allDone) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .premiumBounceClickable(enabled = enabled && !state.isRunning, pressedScale = 0.975f, onClick = onUpgradeAllParts)
            .testTag("settings_github_upgrade_all_systems_button")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = primaryColor
                        )
                    } else {
                        Icon(
                            imageVector = if (allDone) Icons.Filled.Verified else Icons.Filled.SystemUpdate,
                            contentDescription = null,
                            tint = if (allDone) MaterialTheme.colorScheme.onPrimaryContainer else primaryColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Text(
                        text = when {
                            state.isRunning -> if (isSw) "Inaboresha Sehemu Zote (${state.completedCount}/${state.totalParts})..." else "Upgrading All Parts (${state.completedCount}/${state.totalParts})..."
                            allDone -> if (isSw) "Sehemu Zote ${state.totalParts} Zimeboreshwa" else "All ${state.totalParts} System Parts Upgraded"
                            else -> if (isSw) "Boresha Sehemu Zote ${state.totalParts} (Upgrade All)" else "Upgrade All ${state.totalParts} System Parts"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (allDone) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$upgradedCount/${state.totalParts}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (allDone) MaterialTheme.colorScheme.onPrimaryContainer else primaryColor
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.parts.forEach { part ->
                    val segColor by animateColorAsState(
                        targetValue = when (part.stage) {
                            SystemPartUpgradeStage.UPGRADED -> primaryColor
                            SystemPartUpgradeStage.UPGRADING -> MaterialTheme.colorScheme.tertiary
                            SystemPartUpgradeStage.ATTENTION -> MaterialTheme.colorScheme.secondary
                            SystemPartUpgradeStage.IDLE -> MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        animationSpec = tween(220, easing = MengiEmphasizedDecelerate),
                        label = "compact_part_seg_${part.id.name}"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(segColor)
                    )
                }
            }
        }
    }
}
