package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.DatabaseEngineUiStats
import com.example.security.AppStorageVaultSummary
import com.example.security.SecuritySettings
import com.example.service.GithubDownloadProgress
import com.example.service.GithubReleaseInfo
import com.example.service.GithubSelfInstallOutcome
import com.example.service.GithubSelfInstallProgress
import com.example.service.GithubUpdateChannel
import com.example.service.GithubUpdateCheckResult
import com.example.service.GithubUpdateChecker
import com.example.service.PackageInstallSessionEvent
import com.example.system.DevicePerformanceEngine
import com.example.system.DevicePerformanceProfile
import com.example.ui.components.LuxuryPopCardSurface
import com.example.ui.components.MengiLuxuryDecelerate
import com.example.ui.components.OneUi85SubScreenHeader
import com.example.ui.components.SystemPartId
import com.example.ui.components.SystemUpgradeAllState
import com.example.ui.components.UpgradeOrbitalCore
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.matteSwitchColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-Screen Software Update Hub — Jet Smoke Black minimalist style.
 * Crisp hairline borders, live auto-update readiness, automatic in-place OTA triggers & numbered 4-stage pipeline.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpgradeScreen(
    settings: SecuritySettings,
    onBack: () -> Unit,
    onUpdateRepoChange: (String) -> Unit,
    onUpdateChannelChange: (GithubUpdateChannel) -> Unit,
    onAutoCheckChange: (Boolean) -> Unit,
    onCacheLatestRelease: (GithubReleaseInfo) -> Unit,
    onUpgradeAllSystems: (((String) -> Unit) -> Unit)? = null,
    systemUpgradeState: SystemUpgradeAllState = SystemUpgradeAllState(),
    onUpgradeSinglePart: (SystemPartId) -> Unit = {},
    deviceProfile: DevicePerformanceProfile = DevicePerformanceEngine.currentOrDefault(),
    dbEngineStats: DatabaseEngineUiStats = DatabaseEngineUiStats(),
    appStorageSummary: AppStorageVaultSummary = AppStorageVaultSummary()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    val isSw = settings.language == AppLanguage.SW

    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val onSecondaryContainer = MaterialTheme.colorScheme.onSecondaryContainer
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val onTertiaryColor = MaterialTheme.colorScheme.onTertiary
    val tertiaryContainer = MaterialTheme.colorScheme.tertiaryContainer
    val onTertiaryContainer = MaterialTheme.colorScheme.onTertiaryContainer
    val errorContainer = MaterialTheme.colorScheme.errorContainer
    val onErrorContainer = MaterialTheme.colorScheme.onErrorContainer

    var installedVersion by remember(context) {
        mutableStateOf(GithubUpdateChecker.getInstalledAppVersionName(context))
    }
    val installedApkSize = remember(context) {
        GithubUpdateChecker.getInstalledApkSize(context)
    }
    var verifiedShaHex by remember(context) {
        mutableStateOf(GithubUpdateChecker.getSelfInstalledSha256(context).take(8).uppercase())
    }

    var isChecking by remember { mutableStateOf(false) }
    var checkResult by remember { mutableStateOf<GithubUpdateCheckResult?>(null) }
    var showEditRepoDialog by remember { mutableStateOf(false) }
    var repoDraft by remember(settings.githubUpdateRepo) {
        mutableStateOf(settings.githubUpdateRepo)
    }
    var tokenDraft by remember {
        mutableStateOf(GithubUpdateChecker.getSavedGithubToken(context))
    }

    var isDownloadingApk by remember { mutableStateOf(false) }
    var isSelfInstalling by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf<GithubDownloadProgress?>(null) }
    var selfInstallProgress by remember { mutableStateOf<GithubSelfInstallProgress?>(null) }
    var downloadedApkFile by remember { mutableStateOf<File?>(null) }
    var pendingInstallApkFile by remember { mutableStateOf<File?>(null) }
    var awaitingInstallPermission by remember { mutableStateOf(false) }
    var stagedInstallTag by remember { mutableStateOf<String?>(null) }
    var selfInstallCompletedTag by remember { mutableStateOf<String?>(null) }
    var actionFeedback by remember { mutableStateOf<String?>(null) }
    var signatureConflictApk by remember { mutableStateOf<File?>(null) }
    var signatureConflictDetail by remember { mutableStateOf<String?>(null) }
    var isUpgradingAllSystems by remember { mutableStateOf(false) }
    var allSystemsUpgradedDone by remember { mutableStateOf(false) }
    var canAutoInstall by remember(context) {
        mutableStateOf(GithubUpdateChecker.canRequestPackageInstalls(context))
    }
    var checkJob by remember { mutableStateOf<Job?>(null) }

    val isAllSystemsBusy = isUpgradingAllSystems || systemUpgradeState.isRunning
    val lifecycleOwner = LocalLifecycleOwner.current

    val launchStagedInstallNow: (File, String?) -> Unit = { stagedFile, versionTag ->
        if (!isSelfInstalling) {
            val cleanTag = versionTag?.removePrefix("v")?.removePrefix("V").orEmpty().ifBlank { "latest" }
            isSelfInstalling = true
            selfInstallCompletedTag = null
            signatureConflictApk = null
            signatureConflictDetail = null
            selfInstallProgress = GithubSelfInstallProgress(
                stageIndex = 3,
                stageSw = "Hatua 3/4: Kuandaa kisakinishi cha moja kwa moja cha Android...",
                stageEn = "Stage 3/4: Preparing direct Android PackageInstaller session...",
                percent = 80,
                sha256Short = verifiedShaHex
            )
            scope.launch {
                val commitTs = System.currentTimeMillis()
                val sessionRes = withContext(Dispatchers.IO) {
                    GithubUpdateChecker.installApkViaPackageInstallerSession(context, stagedFile, cleanTag)
                }
                if (sessionRes.isSuccess) {
                    val sessionId = sessionRes.getOrThrow()
                    GithubUpdateChecker.resetSessionCoordination(sessionId)
                    var receivedCallback = false
                    for (attempt in 0 until 35) {
                        if (GithubUpdateChecker.hasReceivedCallbackForSession(sessionId, commitTs)) {
                            receivedCallback = true
                            break
                        }
                        delay(100L)
                    }
                    if (!receivedCallback && GithubUpdateChecker.tryClaimSessionFallback(sessionId)) {
                        runCatching { GithubUpdateChecker.launchSystemApkInstaller(context, stagedFile) }
                    }
                    isSelfInstalling = false
                    stagedInstallTag = cleanTag
                    selfInstallProgress = GithubSelfInstallProgress(
                        stageIndex = 4,
                        stageSw = "Hatua 4/4: Kisakinishi cha Android kimeanzishwa — thibitisha kuboresha ✓",
                        stageEn = "Stage 4/4: Android installer started — confirm upgrade ✓",
                        percent = 100,
                        sha256Short = verifiedShaHex
                    )
                    actionFeedback = if (isSw) {
                        "Kisakinishi cha moja kwa moja kimeanzishwa (${stagedFile.name}) — thibitisha kuboresha."
                    } else {
                        "Direct in-app installer started (${stagedFile.name}) — confirm to upgrade."
                    }
                } else {
                    val launchRes = GithubUpdateChecker.launchSystemApkInstaller(context, stagedFile)
                    isSelfInstalling = false
                    if (launchRes.isSuccess) {
                        stagedInstallTag = cleanTag
                        actionFeedback = if (isSw) {
                            "Kisakinishi cha Android kimefunguliwa — thibitisha kuboresha (${stagedFile.name})."
                        } else {
                            "Android Package Installer opened — tap Install to apply (${stagedFile.name})."
                        }
                    } else {
                        val err = launchRes.exceptionOrNull()?.localizedMessage ?: "Error"
                        actionFeedback = if (isSw) "Imeshindwa kufungua kisakinishi: $err" else "Could not open installer: $err"
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        GithubUpdateChecker.installSessionEvents.collect { event ->
            when (event) {
                is PackageInstallSessionEvent.PendingUserAction -> {
                    if (GithubUpdateChecker.tryClaimSessionUiAction(event.sessionId)) {
                        runCatching {
                            event.confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            context.startActivity(event.confirmIntent)
                        }.onFailure {
                            if (GithubUpdateChecker.tryClaimSessionFallback(event.sessionId)) {
                                pendingInstallApkFile?.takeIf { it.exists() }?.let { fallbackFile ->
                                    GithubUpdateChecker.launchSystemApkInstaller(context, fallbackFile)
                                }
                            }
                        }
                    }
                }
                is PackageInstallSessionEvent.Success -> {
                    isSelfInstalling = false
                    selfInstallCompletedTag = event.versionTag.ifBlank { stagedInstallTag ?: "latest" }
                    stagedInstallTag = null
                    pendingInstallApkFile = null
                    signatureConflictApk = null
                    signatureConflictDetail = null
                    installedVersion = GithubUpdateChecker.getInstalledAppVersionName(context)
                    actionFeedback = if (isSw) {
                        "MengiTex imeboreshwa moja kwa moja!"
                    } else {
                        "MengiTex updated directly in-place!"
                    }
                }
                is PackageInstallSessionEvent.FailureConflict -> {
                    isSelfInstalling = false
                    selfInstallCompletedTag = null
                    signatureConflictApk = pendingInstallApkFile ?: downloadedApkFile
                    signatureConflictDetail = if (isSw) {
                        "Toleo lililopo kwenye simu lina saini tofauti ya awali kuliko faili hili jipya. Hifadhi APK hii kisha ondoa toleo la zamani mara moja tu; matoleo yote yajayo yatasakinishwa moja kwa moja."
                    } else {
                        "The existing app on your device was signed with a different older key. Save this APK and uninstall the old version once; all future updates will install directly over the app."
                    }
                    actionFeedback = null
                }
                is PackageInstallSessionEvent.FailureAborted -> {
                    isSelfInstalling = false
                    selfInstallCompletedTag = null
                    actionFeedback = if (isSw) {
                        "Usakinishaji ulisitishwa na mtumiaji."
                    } else {
                        "Installation was cancelled."
                    }
                }
                is PackageInstallSessionEvent.FailureError -> {
                    isSelfInstalling = false
                    selfInstallCompletedTag = null
                    actionFeedback = if (event.fallbackLaunched) {
                        if (isSw) {
                            "Kisakinishi cha Android kimefunguliwa — thibitisha kuboresha."
                        } else {
                            "Android Package Installer opened — tap Install to apply."
                        }
                    } else {
                        if (isSw) {
                            "Hitilafu ya kusakinisha: ${event.message.ifBlank { "Jaribu tena" }}"
                        } else {
                            "Install failed: ${event.message.ifBlank { "Please retry" }}"
                        }
                    }
                }
            }
        }
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val granted = GithubUpdateChecker.canRequestPackageInstalls(context)
        canAutoInstall = granted
        val staged = pendingInstallApkFile
        if (granted && staged != null && staged.exists()) {
            awaitingInstallPermission = false
            launchStagedInstallNow(staged, stagedInstallTag)
        } else if (!granted) {
            awaitingInstallPermission = false
            actionFeedback = if (isSw) {
                "Ruhusa ya 'Sakinisha programu zisizojulikana' inahitajika ili kuendelea."
            } else {
                "Allow 'Install unknown apps' permission in Settings to install the update."
            }
        } else {
            actionFeedback = if (isSw) {
                "Ruhusa imewashwa — sasa MengiTex itasakinisha maboresho kiotomatiki!"
            } else {
                "Auto-install permission enabled — MengiTex will now update automatically!"
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        GithubUpdateChecker.registerInstallCollector()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                installedVersion = GithubUpdateChecker.getInstalledAppVersionName(context)
                val granted = GithubUpdateChecker.canRequestPackageInstalls(context)
                canAutoInstall = granted
                val staged = pendingInstallApkFile
                if (awaitingInstallPermission &&
                    staged != null &&
                    staged.exists() &&
                    granted
                ) {
                    awaitingInstallPermission = false
                    launchStagedInstallNow(staged, stagedInstallTag)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            GithubUpdateChecker.unregisterInstallCollector()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val saveApkLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")
    ) { uri: Uri? ->
        val file = signatureConflictApk ?: pendingInstallApkFile ?: downloadedApkFile
        if (uri != null && file != null && file.exists()) {
            scope.launch {
                val res = GithubUpdateChecker.saveApkToSafUri(context, file, uri)
                if (res.isSuccess) {
                    val sizeStr = GithubUpdateChecker.formatByteSize(res.getOrDefault(0L))
                    actionFeedback = if (isSw) {
                        "Faili (${file.name} • $sizeStr) limehifadhiwa kwenye simu."
                    } else {
                        "APK (${file.name} • $sizeStr) saved to your device."
                    }
                } else {
                    val err = res.exceptionOrNull()?.localizedMessage ?: "Error"
                    actionFeedback = if (isSw) "Imeshindwa kuhifadhi: $err" else "Save failed: $err"
                }
            }
        }
    }

    val runLiveCheck: (String, GithubUpdateChannel, ((GithubUpdateCheckResult.Success) -> Unit)?) -> Unit =
        { targetRepo, targetChannel, onSuccessCallback ->
            checkJob?.cancel()
            isChecking = true
            if (onSuccessCallback == null) {
                actionFeedback = null
            }
            checkJob = scope.launch {
                val res = GithubUpdateChecker.checkLatestRelease(
                    context = context,
                    rawRepoInput = targetRepo,
                    channel = targetChannel
                )
                checkResult = res
                installedVersion = GithubUpdateChecker.getInstalledAppVersionName(context)
                isChecking = false
                if (res is GithubUpdateCheckResult.Success) {
                    onCacheLatestRelease(res.latestRelease)
                    onSuccessCallback?.invoke(res)
                }
            }
        }

    LaunchedEffect(systemUpgradeState.isRunning) {
        if (!systemUpgradeState.isRunning && isUpgradingAllSystems) {
            isUpgradingAllSystems = false
        }
    }

    LaunchedEffect(Unit) {
        if (checkResult == null) {
            runLiveCheck(settings.githubUpdateRepo, settings.githubUpdateChannel, null)
        }
    }

    val openExternalUrl: (String) -> Unit = { url ->
        val safeUrl = url.trim()
        if (safeUrl.startsWith("https://", ignoreCase = true) || safeUrl.startsWith("http://", ignoreCase = true)) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    val defaultFallbackRelease = remember(installedVersion, installedApkSize, settings.githubUpdateRepo) {
        val cleanVer = installedVersion.substringBefore('+').removePrefix("v").removePrefix("V")
        GithubReleaseInfo(
            tagName = "v$cleanVer",
            releaseName = "MengiTex v$cleanVer",
            bodyNotes = "",
            htmlUrl = GithubUpdateChecker.buildRepoReleasesWebUrl(settings.githubUpdateRepo),
            publishedAt = "v$cleanVer",
            isPrerelease = false,
            apkAssetUrl = null,
            apkAssetName = "MengiTex-v$cleanVer.apk",
            apkSizeBytes = installedApkSize
        )
    }

    val cachedRelease: GithubReleaseInfo? = if (
        settings.githubCachedLatestTag.isNotBlank() &&
        !GithubUpdateChecker.isRemoteVersionNewer(settings.githubCachedLatestTag, installedVersion)
    ) {
        GithubReleaseInfo(
            tagName = settings.githubCachedLatestTag,
            releaseName = settings.githubCachedReleaseName.ifBlank { "MengiTex ${settings.githubCachedLatestTag}" },
            bodyNotes = settings.githubCachedReleaseNotes,
            htmlUrl = settings.githubCachedReleaseUrl.ifBlank {
                GithubUpdateChecker.buildRepoReleasesWebUrl(settings.githubUpdateRepo)
            },
            publishedAt = settings.githubCachedPublishedAt,
            isPrerelease = settings.githubUpdateChannel == GithubUpdateChannel.PRE_RELEASE,
            apkAssetUrl = settings.githubCachedApkUrl.takeIf {
                it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true)
            },
            apkAssetName = settings.githubCachedApkName.takeIf { it.isNotBlank() }
                ?: defaultFallbackRelease.apkAssetName,
            apkSizeBytes = if (settings.githubCachedApkSizeBytes > 0L) {
                settings.githubCachedApkSizeBytes
            } else {
                0L
            }
        )
    } else null

    val activeRelease: GithubReleaseInfo = when (val res = checkResult) {
        is GithubUpdateCheckResult.Success -> {
            val live = res.latestRelease
            if (cachedRelease != null &&
                GithubUpdateChecker.isRemoteVersionNewer(live.tagName, cachedRelease.tagName)
            ) {
                cachedRelease
            } else {
                live
            }
        }
        else -> cachedRelease ?: defaultFallbackRelease
    }

    val hasApkAsset = !activeRelease.apkAssetUrl.isNullOrBlank() &&
        (activeRelease.apkAssetUrl!!.startsWith("https://", ignoreCase = true) ||
            activeRelease.apkAssetUrl!!.startsWith("http://", ignoreCase = true))

    val isNewerAvailable = remember(installedVersion, activeRelease.tagName) {
        GithubUpdateChecker.isRemoteVersionNewer(installedVersion, activeRelease.tagName)
    }

    val executeSelfInstallNow: (GithubReleaseInfo, File) -> Unit = { targetRelease, file ->
        if (!isSelfInstalling) {
            isSelfInstalling = true
            selfInstallCompletedTag = null
            signatureConflictApk = null
            signatureConflictDetail = null
            scope.launch {
                val installRes = GithubUpdateChecker.runInAppSelfInstaller(
                    context = context,
                    release = targetRelease,
                    downloadedFile = file
                ) { stageProg ->
                    selfInstallProgress = stageProg
                    if (stageProg.sha256Short.isNotBlank()) {
                        verifiedShaHex = stageProg.sha256Short.uppercase()
                    }
                }
                isSelfInstalling = false
                if (installRes.isSuccess) {
                    when (val outcome = installRes.getOrThrow()) {
                        is GithubSelfInstallOutcome.DirectPackageInstallerStarted -> {
                            pendingInstallApkFile = outcome.stagedApk
                            downloadedApkFile = outcome.stagedApk
                            stagedInstallTag = outcome.versionTag
                            verifiedShaHex = outcome.sha256Short.take(8).uppercase()
                            val sizeLabel = GithubUpdateChecker.formatByteSize(outcome.stagedApk.length())
                            actionFeedback = if (isSw) {
                                "Kisakinishi cha moja kwa moja kimeanzishwa (v${outcome.versionTag} • $sizeLabel) — thibitisha kuboresha."
                            } else {
                                "Direct updater started (v${outcome.versionTag} • $sizeLabel) — confirm to update."
                            }
                        }
                        is GithubSelfInstallOutcome.LaunchedSystemInstaller -> {
                            pendingInstallApkFile = outcome.stagedApk
                            downloadedApkFile = outcome.stagedApk
                            stagedInstallTag = outcome.versionTag
                            verifiedShaHex = outcome.sha256Short.take(8).uppercase()
                            val sizeLabel = GithubUpdateChecker.formatByteSize(outcome.stagedApk.length())
                            actionFeedback = if (isSw) {
                                "Kisakinishi cha Android kimefunguliwa (v${outcome.versionTag} • $sizeLabel). Bonyeza 'Install' kuthibitisha."
                            } else {
                                "Android Installer opened (v${outcome.versionTag} • $sizeLabel). Tap Install to confirm."
                            }
                        }
                        is GithubSelfInstallOutcome.NeedsInstallPermission -> {
                            pendingInstallApkFile = outcome.stagedApk
                            downloadedApkFile = outcome.stagedApk
                            stagedInstallTag = outcome.versionTag
                            verifiedShaHex = outcome.sha256Short.take(8).uppercase()
                            awaitingInstallPermission = true
                            actionFeedback = if (isSw) {
                                "Washa ruhusa ya 'Sakinisha programu zisizojulikana' kisha rudi — APK itaendelea kusakinishwa."
                            } else {
                                "Enable 'Allow from this source' in Settings — installation will resume automatically."
                            }
                            runCatching {
                                unknownSourcesLauncher.launch(
                                    GithubUpdateChecker.createUnknownSourcesSettingsIntent(context)
                                )
                            }.onFailure {
                                awaitingInstallPermission = false
                            }
                        }
                        is GithubSelfInstallOutcome.SignatureConflict -> {
                            pendingInstallApkFile = outcome.stagedApk
                            downloadedApkFile = outcome.stagedApk
                            stagedInstallTag = outcome.versionTag
                            verifiedShaHex = outcome.sha256Short.take(8).uppercase()
                            signatureConflictApk = outcome.stagedApk
                            val keyPairInfo = if (outcome.installedCertShort.isNotBlank() && outcome.archiveCertShort.isNotBlank()) {
                                " (${outcome.installedCertShort} ≠ ${outcome.archiveCertShort})"
                            } else ""
                            signatureConflictDetail = if (isSw) {
                                "Toleo lililopo kwenye simu lina saini ya awali tofauti$keyPairInfo. Hifadhi APK hii kisha ondoa toleo la zamani mara moja tu; matoleo yote yajayo yatasakinishwa moja kwa moja."
                            } else {
                                "The currently installed app has a different older signing key$keyPairInfo. Save this APK and uninstall the old build once; every future version will update directly in-app."
                            }
                            actionFeedback = null
                        }
                    }
                } else {
                    val err = installRes.exceptionOrNull()?.localizedMessage ?: "Error"
                    actionFeedback = if (isSw) "Hitilafu ya kusakinisha: $err" else "Install error: $err"
                }
            }
        }
    }

    fun startDownloadAndInstall(targetRelease: GithubReleaseInfo) {
        if (!isDownloadingApk && !isSelfInstalling) {
            val targetUrl = targetRelease.apkAssetUrl.orEmpty()
            val staged = pendingInstallApkFile
            val activeStagedTag = stagedInstallTag
            if (staged != null && staged.exists() && activeStagedTag != null &&
                targetRelease.tagName.removePrefix("v").removePrefix("V")
                    .equals(activeStagedTag.removePrefix("v").removePrefix("V"), ignoreCase = true)
            ) {
                executeSelfInstallNow(targetRelease, staged)
            } else if (!targetUrl.startsWith("https://", ignoreCase = true) &&
                !targetUrl.startsWith("http://", ignoreCase = true)
            ) {
                isUpgradingAllSystems = true
                actionFeedback = if (isSw) {
                    "Inaboresha mifumo yote ya ndani na kukagua APK mpya..."
                } else {
                    "Upgrading all internal systems & probing for APK..."
                }
                if (onUpgradeAllSystems != null) {
                    onUpgradeAllSystems.invoke { msg ->
                        isUpgradingAllSystems = false
                        allSystemsUpgradedDone = true
                        actionFeedback = msg
                        runLiveCheck(settings.githubUpdateRepo, settings.githubUpdateChannel) { res ->
                            val apk = res.latestRelease.apkAssetUrl.orEmpty()
                            if (res.isNewerAvailable &&
                                (apk.startsWith("https://", ignoreCase = true) || apk.startsWith("http://", ignoreCase = true))
                            ) {
                                startDownloadAndInstall(res.latestRelease)
                            }
                        }
                    }
                } else {
                    isUpgradingAllSystems = false
                    allSystemsUpgradedDone = true
                    runLiveCheck(settings.githubUpdateRepo, settings.githubUpdateChannel) { res ->
                        val apk = res.latestRelease.apkAssetUrl.orEmpty()
                        if (res.isNewerAvailable &&
                            (apk.startsWith("https://", ignoreCase = true) || apk.startsWith("http://", ignoreCase = true))
                        ) {
                            startDownloadAndInstall(res.latestRelease)
                        }
                    }
                }
            } else {
                GithubUpdateChecker.markAutoTriggeredForTag(targetRelease.tagName)
                isDownloadingApk = true
                selfInstallProgress = null
                stagedInstallTag = null
                selfInstallCompletedTag = null
                signatureConflictApk = null
                signatureConflictDetail = null
                actionFeedback = null
                downloadProgress = GithubDownloadProgress(
                    bytesDownloaded = 0L,
                    totalBytes = targetRelease.apkSizeBytes.coerceAtLeast(1L),
                    percent = 3,
                    speedBytesPerSec = 0L,
                    activeStreams = 6,
                    streamProgresses = List(6) { 0.08f }
                )
                scope.launch {
                    val res = GithubUpdateChecker.downloadReleaseApkInApp(
                        context = context,
                        release = targetRelease
                    ) { prog ->
                        downloadProgress = prog
                    }
                    isDownloadingApk = false
                    if (res.isSuccess) {
                        val file = res.getOrThrow()
                        downloadedApkFile = file
                        executeSelfInstallNow(targetRelease, file)
                    } else {
                        val err = res.exceptionOrNull()?.localizedMessage ?: "Error"
                        actionFeedback = if (isSw) "Imeshindwa kupakua: $err" else "Download failed: $err"
                    }
                }
            }
        }
    }

    LaunchedEffect(checkResult, canAutoInstall, settings.githubAutoCheckUpdates) {
        val res = checkResult as? GithubUpdateCheckResult.Success ?: return@LaunchedEffect
        val rel = res.latestRelease
        val apkUrl = rel.apkAssetUrl.orEmpty()
        val hasValidApk = apkUrl.startsWith("https://", ignoreCase = true) ||
            apkUrl.startsWith("http://", ignoreCase = true)
        if (settings.githubAutoCheckUpdates &&
            res.isNewerAvailable &&
            hasValidApk &&
            canAutoInstall &&
            !isDownloadingApk &&
            !isSelfInstalling &&
            !GithubUpdateChecker.isAutoUpdateActive() &&
            !GithubUpdateChecker.hasAutoTriggeredForTag(rel.tagName)
        ) {
            GithubUpdateChecker.markAutoTriggeredForTag(rel.tagName)
            actionFeedback = if (isSw) {
                "Toleo jipya ${rel.tagName} limepatikana — linapakuliwa na kusakinishwa kiotomatiki..."
            } else {
                "New version ${rel.tagName} found — downloading and installing automatically..."
            }
            startDownloadAndInstall(rel)
        }
    }

    val lastCheckedLabel = remember(settings.githubLastCheckedMillis, isSw) {
        if (settings.githubLastCheckedMillis <= 0L) {
            if (isSw) "Tayari" else "Ready"
        } else {
            val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
            fmt.format(Date(settings.githubLastCheckedMillis))
        }
    }

    val ctaBusy = isDownloadingApk || isSelfInstalling
    val rawProgressFrac = when {
        isSelfInstalling -> (selfInstallProgress?.percent ?: 0) / 100f
        isDownloadingApk -> (downloadProgress?.percent ?: 0) / 100f
        selfInstallCompletedTag != null -> 1f
        stagedInstallTag != null && pendingInstallApkFile?.exists() == true -> 0.85f
        else -> 0f
    }.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgressFrac,
        animationSpec = tween(220, easing = com.example.ui.components.MengiStandardEasing),
        label = "upgrade_hub_progress"
    )

    val refreshRotation = if (isChecking) {
        val transition = rememberInfiniteTransition(label = "upgrade_hub_spin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "upgrade_hub_spin_angle"
        )
        angle
    } else {
        0f
    }

    val cleanInstalled = installedVersion.substringBefore('+').removePrefix("v").removePrefix("V")
    val cleanRemote = activeRelease.tagName.removePrefix("v").removePrefix("V")
    val sizeStr = GithubUpdateChecker.formatByteSize(activeRelease.apkSizeBytes)
    val recentHistory = (checkResult as? GithubUpdateCheckResult.Success)?.recentReleases.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        OneUi85SubScreenHeader(
            title = s.upgradeScreenTitle,
            subtitle = null,
            backIcon = Icons.AutoMirrored.Filled.ArrowBack,
            backContentDescription = s.cdBack,
            backTestTag = "upgrade_back_button",
            onBack = onBack,
            trailingContent = {
                IconButton(
                    onClick = {
                        runLiveCheck(settings.githubUpdateRepo, settings.githubUpdateChannel, null)
                    },
                    enabled = !isChecking && !ctaBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("upgrade_screen_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = if (isSw) "Kagua sasa" else "Check now",
                        tint = primaryColor,
                        modifier = Modifier
                            .size(22.dp)
                            .then(if (isChecking) Modifier.rotate(refreshRotation) else Modifier)
                    )
                }
            }
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Clean Flagship Software Update Hero (Pixel / iOS minimalist style)
                item {
                    val accent = if (isNewerAvailable) tertiaryColor else primaryColor
                    val onAccent = if (isNewerAvailable) onTertiaryColor else onPrimaryColor
                    val accentSoft = if (isNewerAvailable) tertiaryContainer else primaryContainer
                    val autoArmed = settings.githubAutoCheckUpdates && canAutoInstall

                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.05.dp,
                            luxuryVerticalRimBrush(highlighted = isNewerAvailable, accent = accent)
                        ),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upgrade_screen_hero_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Centered sculpted squircle emblem
                            UpgradeOrbitalCore(
                                accentColor = accent,
                                isUpdateAvailable = isNewerAvailable,
                                isBusy = isChecking || ctaBusy,
                                isCompleted = selfInstallCompletedTag != null,
                                progressFraction = animatedProgress,
                                diameter = 78.dp,
                                showTicks = false,
                                showPercentText = true
                            )

                            // Clean centered title & calm single-line status
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "MengiTex $cleanRemote",
                                    fontSize = 28.sp,
                                    lineHeight = 32.sp,
                                    letterSpacing = (-0.5).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val statusSubtitle = when {
                                    isSelfInstalling -> if (isSw) selfInstallProgress?.stageSw.orEmpty() else selfInstallProgress?.stageEn.orEmpty()
                                    isDownloadingApk -> {
                                        val sp = GithubUpdateChecker.formatByteSize(downloadProgress?.speedBytesPerSec ?: 0L)
                                        val pct = downloadProgress?.percent ?: 0
                                        if (isSw) {
                                            if (sp.isNotBlank()) "Inapakua $pct% • $sp/s" else "Inapakua $pct%"
                                        } else {
                                            if (sp.isNotBlank()) "Downloading $pct% • $sp/s" else "Downloading $pct%"
                                        }
                                    }
                                    isChecking -> if (isSw) "Inakagua toleo jipya..." else "Checking for updates..."
                                    selfInstallCompletedTag != null -> if (isSw) "Programu imeboreshwa kikamilifu" else "MengiTex is now up to date"
                                    isNewerAvailable -> if (isSw) "Toleo jipya linapatikana ($cleanInstalled → $cleanRemote)" else "A new version is available ($cleanInstalled → $cleanRemote)"
                                    else -> if (isSw) "Uko kwenye toleo jipya zaidi" else "Your app is up to date"
                                }
                                Text(
                                    text = statusSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            AnimatedVisibility(
                                visible = isDownloadingApk || isSelfInstalling,
                                enter = com.example.ui.components.mengiExpandEnter(),
                                exit = com.example.ui.components.mengiExpandExit()
                            ) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    strokeCap = StrokeCap.Round
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            val ctaText = when {
                                isSelfInstalling -> if (isSw) {
                                    "Inasakinisha ${selfInstallProgress?.percent ?: 0}%..."
                                } else {
                                    "Installing ${selfInstallProgress?.percent ?: 0}%..."
                                }
                                isDownloadingApk -> if (isSw) {
                                    "Inapakua ${downloadProgress?.percent ?: 0}%..."
                                } else {
                                    "Downloading ${downloadProgress?.percent ?: 0}%..."
                                }
                                isAllSystemsBusy -> if (isSw) {
                                    "Inaboresha mfumo..."
                                } else {
                                    "Updating system..."
                                }
                                pendingInstallApkFile?.exists() == true -> if (isSw) "Sakinisha sasa" else "Install now"
                                !hasApkAsset -> if (isSw) "Kagua & boresha mfumo" else "Check & optimize"
                                isNewerAvailable -> if (isSw) "Pakua na usakinishe" else "Download and install"
                                else -> if (isSw) "Sakinisha tena" else "Reinstall"
                            }

                            Button(
                                onClick = { startDownloadAndInstall(activeRelease) },
                                enabled = !ctaBusy && !isAllSystemsBusy,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = onAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("upgrade_screen_primary_cta_button")
                            ) {
                                if (ctaBusy || isAllSystemsBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.4.dp,
                                        color = onAccent
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = ctaText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Only show error/conflict banners when actually needed
                if (!signatureConflictDetail.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = onErrorContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = signatureConflictDetail.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val conflictFile = signatureConflictApk
                                    if (conflictFile != null && conflictFile.exists()) {
                                        Button(
                                            onClick = { saveApkLauncher.launch(conflictFile.name) },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = if (isSw) "Hifadhi APK" else "Save APK",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(
                                                    GithubUpdateChecker.createAppDetailsSettingsIntent(context)
                                                )
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (isSw) "Ondoa ya Zamani" else "App Info",
                                            color = onErrorContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!actionFeedback.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (selfInstallCompletedTag != null) Icons.Filled.CheckCircle else Icons.Filled.DownloadDone,
                                    contentDescription = null,
                                    tint = onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = actionFeedback.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = onSecondaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                val checkErrorMsg = when (val res = checkResult) {
                    is GithubUpdateCheckResult.Error -> if (isSw) res.messageSw else res.messageEn
                    is GithubUpdateCheckResult.Success -> if (isSw) res.statusNoticeSw else res.statusNoticeEn
                    is GithubUpdateCheckResult.NoReleasesFound -> if (isSw) {
                        "Hakuna toleo rasmi lililochapishwa bado kwenye ${res.repoSlug}."
                    } else {
                        "No published releases found yet on ${res.repoSlug}."
                    }
                    else -> null
                }
                if (!checkErrorMsg.isNullOrBlank()) {
                    item {
                        val isErr = checkResult is GithubUpdateCheckResult.Error
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isErr) errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (isErr) onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = checkErrorMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isErr) onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isErr && !isChecking) {
                                    TextButton(
                                        onClick = {
                                            runLiveCheck(settings.githubUpdateRepo, settings.githubUpdateChannel, null)
                                        }
                                    ) {
                                        Text(
                                            text = if (isSw) "Jaribu" else "Retry",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Essentials-only settings card (Auto-update, Channel, Source)
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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
                                        text = if (isSw) "Sasisha kiotomatiki" else "Auto-update",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when {
                                            settings.githubAutoCheckUpdates && !canAutoInstall ->
                                                if (isSw) "Ruhusa inahitajika kusakinisha" else "Install permission needed"
                                            settings.githubAutoCheckUpdates ->
                                                if (isSw) "Inakagua na kusakinisha yenyewe" else "Downloads & installs automatically"
                                            else ->
                                                if (isSw) "Zimwa" else "Off"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (settings.githubAutoCheckUpdates && !canAutoInstall) {
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                unknownSourcesLauncher.launch(
                                                    GithubUpdateChecker.createUnknownSourcesSettingsIntent(context)
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("upgrade_enable_auto_install_button")
                                    ) {
                                        Text(
                                            text = if (isSw) "Ruhusu" else "Allow",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.githubAutoCheckUpdates,
                                    onCheckedChange = onAutoCheckChange,
                                    colors = matteSwitchColors(),
                                    modifier = Modifier.testTag("upgrade_hub_auto_check_switch")
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSw) "Mkondo" else "Channel",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, luxuryVerticalRimBrush())
                                ) {
                                    Row(
                                        modifier = Modifier.padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        val channels = listOf(
                                            GithubUpdateChannel.STABLE to (if (isSw) "Rasmi" else "Stable"),
                                            GithubUpdateChannel.PRE_RELEASE to "Beta"
                                        )
                                        channels.forEach { (ch, label) ->
                                            val selected = settings.githubUpdateChannel == ch
                                            val bg by animateColorAsState(
                                                targetValue = if (selected) primaryContainer else Color.Transparent,
                                                animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                                                label = "upgrade_channel_bg_${ch.name}"
                                            )
                                            val fg by animateColorAsState(
                                                targetValue = if (selected) onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                animationSpec = tween(130, easing = MengiLuxuryDecelerate),
                                                label = "upgrade_channel_fg_${ch.name}"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .heightIn(min = 34.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(bg)
                                                    .premiumBounceClickable(pressedScale = 0.94f) {
                                                        onUpdateChannelChange(ch)
                                                        runLiveCheck(settings.githubUpdateRepo, ch, null)
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                                    .testTag("upgrade_hub_channel_${ch.name.lowercase()}"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = fg,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .premiumBounceClickable(pressedScale = 0.985f) {
                                        repoDraft = settings.githubUpdateRepo
                                        tokenDraft = GithubUpdateChecker.getSavedGithubToken(context)
                                        showEditRepoDialog = true
                                    }
                                    .padding(vertical = 6.dp)
                                    .testTag("upgrade_screen_source_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isSw) "Chanzo" else "Source",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = settings.githubUpdateRepo.substringAfter('/').ifBlank { settings.githubUpdateRepo },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 6. Release Notes / What's New
                if (activeRelease.bodyNotes.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = primaryContainer,
                                        border = BorderStroke(0.8.dp, luxuryVerticalRimBrush(highlighted = true)),
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = onPrimaryContainer,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isSw) "Yaliyomo Kwenye Toleo • ${activeRelease.releaseName}" else "What's New • ${activeRelease.releaseName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                val lines = activeRelease.bodyNotes
                                    .lines()
                                    .map { it.trim().removePrefix("•").removePrefix("-").trim() }
                                    .filter { it.isNotBlank() }
                                lines.forEach { bullet ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 6.dp)
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(primaryColor)
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

            }
        }
    }

    if (showEditRepoDialog) {
        Dialog(
            onDismissRequest = { showEditRepoDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LuxuryPopCardSurface(
                shape = RoundedCornerShape(28.dp),
                highlighted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(0.9.dp, luxuryVerticalRimBrush(highlighted = true)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isSw) "Chanzo cha Maboresho" else "Upgrade Source",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (isSw) {
                            "Weka hazina ya GitHub (mmiliki/hazina), kiungo cha GitHub, au kiungo cha moja kwa moja cha APK:"
                        } else {
                            "Enter a GitHub repository (owner/repo), GitHub URL, or direct APK download URL:"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = repoDraft,
                        onValueChange = { repoDraft = it },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        label = {
                            Text(if (isSw) "Mmiliki/Hazina au Kiungo" else "Owner/Repo or APK URL")
                        },
                        placeholder = {
                            Text(GithubUpdateChecker.DEFAULT_GITHUB_REPO)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tokenDraft,
                        onValueChange = { tokenDraft = it },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        label = {
                            Text(if (isSw) "Ufunguo wa Siri (Hiari)" else "Access Token (Optional)")
                        },
                        placeholder = { Text("ghp_...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { repoDraft = GithubUpdateChecker.DEFAULT_GITHUB_REPO }) {
                            Text(if (isSw) "Rudisha Asili" else "Reset Default")
                        }
                        if (tokenDraft.isNotBlank()) {
                            TextButton(onClick = { tokenDraft = "" }) {
                                Text(if (isSw) "Futa Ufunguo" else "Clear Token")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showEditRepoDialog = false }) {
                            Text(if (isSw) "Ghairi" else "Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val normalized = GithubUpdateChecker.normalizeRepoSlug(repoDraft)
                                    .ifBlank { GithubUpdateChecker.DEFAULT_GITHUB_REPO }
                                GithubUpdateChecker.saveGithubToken(context, tokenDraft)
                                onUpdateRepoChange(normalized)
                                showEditRepoDialog = false
                                runLiveCheck(normalized, settings.githubUpdateChannel, null)
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(if (isSw) "Hifadhi na Kagua" else "Save & Check")
                        }
                    }
                }
            }
        }
    }
}
