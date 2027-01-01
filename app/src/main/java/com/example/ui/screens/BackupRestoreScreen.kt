package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.cloud.CloudBackupRecord
import com.example.cloud.GoogleAuthHelper
import com.example.security.LocalBackupSnapshot
import com.example.security.PortableBackupCrypto
import com.example.ui.components.LuxuryPopCardSurface
import com.example.ui.components.MengiLuxuryAccelerate
import com.example.ui.components.MengiLuxuryDecelerate
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.OutfitFontFamily
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface CloudBackupsUiState {
    data object Loading : CloudBackupsUiState
    data class Success(val items: List<CloudBackupRecord>) : CloudBackupsUiState
    data class Error(val message: String) : CloudBackupsUiState
}

private enum class BackupCreationTarget {
    CLOUD,
    LOCAL_SNAPSHOT,
    EXPORT_FILE,
    SHARE_FILE
}

private data class PendingRestoreRequest(
    val sourceLabel: String,
    val encryptedPayload: String
)

@Composable
fun BackupRestoreScreen(
    localSnapshots: List<LocalBackupSnapshot>,
    appStorageSummary: com.example.security.AppStorageVaultSummary = com.example.security.AppStorageVaultSummary(),
    trashCount: Int,
    hasSmsPermission: Boolean,
    isBusy: Boolean,
    importProgressText: String? = null,
    pendingImportedPayload: String?,
    onClearPendingImportedPayload: () -> Unit,
    observeCloudBackups: (String) -> Flow<List<CloudBackupRecord>>,
    onUploadCloudBackup: (label: String, passphrase: String?) -> Unit,
    onRenameCloudBackup: (backupId: String, newLabel: String) -> Unit,
    onDeleteCloudBackup: (backupId: String) -> Unit,
    onCreateLocalSnapshot: (label: String, passphrase: String?) -> Unit,
    onReadLocalSnapshotPayload: (fileName: String, onReady: (String?) -> Unit) -> Unit,
    onDeleteLocalSnapshot: (fileName: String) -> Unit,
    onExportBackupFileRequested: (passphrase: String?) -> Unit,
    onImportBackupFileRequested: () -> Unit,
    onImportXmlFileRequested: () -> Unit = onImportBackupFileRequested,
    onExportXmlFileRequested: () -> Unit = {},
    onRestoreFromAppStorageXmlVault: () -> Unit = {},
    onShareBackupRequested: (passphrase: String?) -> Unit,
    onRestoreEncryptedPayload: (payload: String, passphrase: String?, replaceExisting: Boolean, sourceLabel: String) -> Unit,
    onImportPhoneSystemSms: () -> Unit,
    onRequestSmsPermission: () -> Unit,
    onOpenTrash: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isSw = s.btnCancel == "Ghairi"

    var selectedTab by remember { mutableIntStateOf(1) } // Default to Device & XML/All Ways for instant 1-tap access
    val firebaseAuth = remember(context) {
        if (com.example.cloud.CloudBackupRepository.ensureFirebaseInitialized(context)) {
            runCatching { Firebase.auth }.getOrNull()
        } else {
            null
        }
    }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(firebaseAuth?.currentUser) }
    var isAuthLoading by remember { mutableStateOf(false) }

    var activeCreationTarget by remember { mutableStateOf<BackupCreationTarget?>(null) }
    var pendingRestore by remember { mutableStateOf<PendingRestoreRequest?>(null) }
    var renamingCloudItem by remember { mutableStateOf<CloudBackupRecord?>(null) }

    DisposableEffect(firebaseAuth) {
        val authInstance = firebaseAuth ?: return@DisposableEffect onDispose {}
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        authInstance.addAuthStateListener(listener)
        onDispose { authInstance.removeAuthStateListener(listener) }
    }

    // Attempt silent auto sign-in once when user opens Backup & Restore
    LaunchedEffect(firebaseAuth) {
        if (firebaseAuth != null && firebaseAuth.currentUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(context)
        }
    }

    // When MainActivity finishes reading a password-protected .mengitex SAF file, open Restore dialog
    LaunchedEffect(pendingImportedPayload) {
        val payload = pendingImportedPayload
        if (!payload.isNullOrBlank()) {
            pendingRestore = PendingRestoreRequest(
                sourceLabel = "File (.mengitex)",
                encryptedPayload = payload
            )
            onClearPendingImportedPayload()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        com.example.ui.components.OneUi85SubScreenHeader(
            title = s.backupCenterTitle,
            subtitle = null,
            backIcon = Icons.AutoMirrored.Filled.ArrowBack,
            backContentDescription = s.cdBack,
            backTestTag = "backup_back_button",
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = isBusy || isAuthLoading || !importProgressText.isNullOrBlank(),
                    enter = com.example.ui.components.mengiExpandEnter(),
                    exit = com.example.ui.components.mengiExpandExit()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        if (!importProgressText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = importProgressText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BackupSegmentPill(
                            label = s.backupTabDevice,
                            icon = Icons.Filled.PhoneAndroid,
                            selected = selectedTab == 1,
                            testTag = "backup_tab_device",
                            onClick = { selectedTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        BackupSegmentPill(
                            label = s.backupTabCloud,
                            icon = Icons.Filled.CloudDone,
                            selected = selectedTab == 0,
                            testTag = "backup_tab_cloud",
                            onClick = { selectedTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val movingToCloud = targetState == 0
                        (slideInHorizontally(
                            animationSpec = tween(160, easing = MengiLuxuryDecelerate),
                            initialOffsetX = { w -> if (movingToCloud) (w * 0.12f).toInt() else -(w * 0.12f).toInt() }
                        ) + fadeIn(tween(130, easing = MengiLuxuryDecelerate))) togetherWith
                            (slideOutHorizontally(
                                animationSpec = tween(130, easing = MengiLuxuryAccelerate),
                                targetOffsetX = { w -> if (movingToCloud) -(w * 0.12f).toInt() else (w * 0.12f).toInt() }
                            ) + fadeOut(tween(100, easing = MengiLuxuryAccelerate))) using SizeTransform(clip = false)
                    },
                    label = "backup_tab_content",
                    modifier = Modifier.weight(1f)
                ) { tab ->
            if (tab == 0) {
                CloudBackupTabContent(
                    currentUser = currentUser,
                    isAuthLoading = isAuthLoading,
                    isBusy = isBusy,
                    observeCloudBackups = observeCloudBackups,
                    onSignInClicked = {
                        scope.launch {
                            isAuthLoading = true
                            val result = GoogleAuthHelper.signInWithGoogle(context)
                            isAuthLoading = false
                            if (result.isFailure) {
                                val ex = result.exceptionOrNull()
                                if (ex !is GetCredentialCancellationException) {
                                    onShowMessage(ex?.message ?: "Google Sign-In failed")
                                }
                            }
                        }
                    },
                    onSignOutClicked = {
                        scope.launch {
                            isAuthLoading = true
                            GoogleAuthHelper.signOut(context)
                            isAuthLoading = false
                        }
                    },
                    onCreateCloudBackup = { activeCreationTarget = BackupCreationTarget.CLOUD },
                    onRestoreCloudBackup = { record ->
                        pendingRestore = PendingRestoreRequest(
                            sourceLabel = "Cloud (${record.label})",
                            encryptedPayload = record.encryptedPayload
                        )
                    },
                    onRenameCloudBackup = { record -> renamingCloudItem = record },
                    onDeleteCloudBackup = { record -> onDeleteCloudBackup(record.id) }
                )
            } else {
                DeviceAllWaysBackupContent(
                    localSnapshots = localSnapshots,
                    appStorageSummary = appStorageSummary,
                    trashCount = trashCount,
                    hasSmsPermission = hasSmsPermission,
                    isBusy = isBusy,
                    isSw = isSw,
                    onImportXmlFile = onImportXmlFileRequested,
                    onExportXmlFile = onExportXmlFileRequested,
                    onRestoreFromAppStorageXmlVault = onRestoreFromAppStorageXmlVault,
                    onExportFile = { activeCreationTarget = BackupCreationTarget.EXPORT_FILE },
                    onImportFile = onImportBackupFileRequested,
                    onShareBackup = { activeCreationTarget = BackupCreationTarget.SHARE_FILE },
                    onCreateLocalSnapshot = { activeCreationTarget = BackupCreationTarget.LOCAL_SNAPSHOT },
                    onRestoreLocalSnapshot = { snap ->
                        onReadLocalSnapshotPayload(snap.fileName) { payload ->
                            if (payload != null) {
                                pendingRestore = PendingRestoreRequest(
                                    sourceLabel = "Snapshot (${snap.label})",
                                    encryptedPayload = payload
                                )
                            } else {
                                onShowMessage("Could not read snapshot.")
                            }
                        }
                    },
                    onDeleteLocalSnapshot = { snap -> onDeleteLocalSnapshot(snap.fileName) },
                    onImportPhoneSystemSms = {
                        if (hasSmsPermission) {
                            onImportPhoneSystemSms()
                        } else {
                            onRequestSmsPermission()
                        }
                    },
                    onOpenTrash = onOpenTrash
                )
            }
        }
            }
        }
    }

    // Dialog 1: Create Backup (Label + Optional Passphrase)
    val creationTarget = activeCreationTarget
    if (creationTarget != null) {
        CreateBackupDialog(
            needsLabel = creationTarget == BackupCreationTarget.CLOUD || creationTarget == BackupCreationTarget.LOCAL_SNAPSHOT,
            onDismiss = { activeCreationTarget = null },
            onConfirm = { label, pass ->
                activeCreationTarget = null
                val cleanPass = pass.trim().ifBlank { null }
                when (creationTarget) {
                    BackupCreationTarget.CLOUD -> onUploadCloudBackup(label, cleanPass)
                    BackupCreationTarget.LOCAL_SNAPSHOT -> onCreateLocalSnapshot(label, cleanPass)
                    BackupCreationTarget.EXPORT_FILE -> onExportBackupFileRequested(cleanPass)
                    BackupCreationTarget.SHARE_FILE -> onShareBackupRequested(cleanPass)
                }
            }
        )
    }

    // Dialog 2: Restore Confirmation (Passphrase if required + Merge/Replace mode)
    val restoreReq = pendingRestore
    if (restoreReq != null) {
        RestoreBackupDialog(
            sourceLabel = restoreReq.sourceLabel,
            requiresPassphrase = PortableBackupCrypto.isPasswordProtected(restoreReq.encryptedPayload),
            onDismiss = { pendingRestore = null },
            onConfirm = { pass, replaceAll ->
                pendingRestore = null
                onRestoreEncryptedPayload(
                    restoreReq.encryptedPayload,
                    pass.trim().ifBlank { null },
                    replaceAll,
                    restoreReq.sourceLabel
                )
            }
        )
    }

    // Dialog 3: Rename Cloud Backup
    val renameTarget = renamingCloudItem
    if (renameTarget != null) {
        RenameBackupDialog(
            currentLabel = renameTarget.label,
            onDismiss = { renamingCloudItem = null },
            onConfirm = { newLabel ->
                renamingCloudItem = null
                onRenameCloudBackup(renameTarget.id, newLabel)
            }
        )
    }
}

@Composable
private fun CloudBackupTabContent(
    currentUser: FirebaseUser?,
    isAuthLoading: Boolean,
    isBusy: Boolean,
    observeCloudBackups: (String) -> Flow<List<CloudBackupRecord>>,
    onSignInClicked: () -> Unit,
    onSignOutClicked: () -> Unit,
    onCreateCloudBackup: () -> Unit,
    onRestoreCloudBackup: (CloudBackupRecord) -> Unit,
    onRenameCloudBackup: (CloudBackupRecord) -> Unit,
    onDeleteCloudBackup: (CloudBackupRecord) -> Unit
) {
    val s = LocalAppStrings.current

    if (currentUser == null) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = true)),
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = s.backupCloudTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (s.backupSignInDesc.isNotBlank()) {
                            Text(
                                text = s.backupSignInDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onSignInClicked,
                            enabled = !isAuthLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("backup_google_sign_in_button")
                        ) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.backupSignInGoogleBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    // Authenticated Cloud Backup UI strictly keyed by currentUser.uid
    key(currentUser.uid) {
        var cloudState by remember { mutableStateOf<CloudBackupsUiState>(CloudBackupsUiState.Loading) }

        LaunchedEffect(currentUser.uid) {
            cloudState = CloudBackupsUiState.Loading
            observeCloudBackups(currentUser.uid)
                .catch { e ->
                    cloudState = CloudBackupsUiState.Error(e.message ?: s.backupCloudError)
                }
                .collect { items ->
                    cloudState = CloudBackupsUiState.Success(items)
                }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Connected Google Account + Backup Now Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = true)),
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    PulsingStatusDot(color = MaterialTheme.colorScheme.primary, size = 7.dp)
                                    Text(
                                        text = currentUser.displayName?.takeIf { it.isNotBlank() } ?: s.backupSignedInAs,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = currentUser.email ?: currentUser.uid.take(12),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FilledTonalButton(
                                onClick = onSignOutClicked,
                                enabled = !isAuthLoading,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("backup_google_sign_out_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(s.backupSignOutBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Button(
                            onClick = onCreateCloudBackup,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_upload_cloud_now_button")
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.backupNowCloudBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            when (val st = cloudState) {
                is CloudBackupsUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = s.backupCloudLoading,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                is CloudBackupsUiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${s.backupCloudError}\n${st.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                is CloudBackupsUiState.Success -> {
                    if (st.items.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                                tonalElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = s.backupCloudEmpty,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(st.items, key = { it.id }) { record ->
                            CloudBackupItemCard(
                                record = record,
                                onRestore = { onRestoreCloudBackup(record) },
                                onRename = { onRenameCloudBackup(record) },
                                onDelete = { onDeleteCloudBackup(record) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceAllWaysBackupContent(
    localSnapshots: List<LocalBackupSnapshot>,
    appStorageSummary: com.example.security.AppStorageVaultSummary = com.example.security.AppStorageVaultSummary(),
    trashCount: Int,
    hasSmsPermission: Boolean,
    isBusy: Boolean,
    isSw: Boolean = true,
    onImportXmlFile: () -> Unit = {},
    onExportXmlFile: () -> Unit = {},
    onRestoreFromAppStorageXmlVault: () -> Unit = {},
    onExportFile: () -> Unit,
    onImportFile: () -> Unit,
    onShareBackup: () -> Unit,
    onCreateLocalSnapshot: () -> Unit,
    onRestoreLocalSnapshot: (LocalBackupSnapshot) -> Unit,
    onDeleteLocalSnapshot: (LocalBackupSnapshot) -> Unit,
    onImportPhoneSystemSms: () -> Unit,
    onOpenTrash: () -> Unit
) {
    val s = LocalAppStrings.current
    val totalMbLabel = remember(appStorageSummary.totalStorageBytes) {
        val bytes = appStorageSummary.totalStorageBytes
        when {
            bytes >= 1024L * 1024L -> String.format(java.util.Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
            bytes >= 1024L -> "${bytes / 1024L} KB"
            else -> "$bytes B"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0A. Dedicated MengiTex App Storage & Uninstall Data Protection
        item {
            BackupMethodCard(
                icon = Icons.Filled.EnhancedEncryption,
                title = if (isSw) "App Storage & Ulinzi wa Uninstall" else "App Storage & Uninstall Protection",
                subtitle = if (isSw) {
                    "Data zote za XML/XLM na SMS huhifadhiwa ndani ya storage ya app ($totalMbLabel • Faili za XML: ${appStorageSummary.xmlArchiveCount}). Wakati wa uninstall, Android itakuuliza ubakize data au ufute pamoja na app."
                } else {
                    "All XML/XLM & SMS records are stored inside MengiTex's private storage ($totalMbLabel • XML archives: ${appStorageSummary.xmlArchiveCount}). On uninstall, Android prompts whether to keep app data or delete app + data."
                },
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = if (isSw) "Ukubwa wa Storage" else "App Storage",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = totalMbLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = if (isSw) "Faili za XML Ndani" else "XML Inside App",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${appStorageSummary.xmlArchiveCount}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                if (appStorageSummary.xmlArchiveCount > 0) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = onRestoreFromAppStorageXmlVault,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backup_verify_app_storage_xml_button")
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSw) "Hakiki / Rejesha XML kutoka App Storage" else "Verify / Restore XML from App Storage",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 0B. XML / XLM Import & Export
        item {
            BackupMethodCard(
                icon = Icons.Filled.Sms,
                title = "XML / XLM",
                subtitle = if (isSw) {
                    "Kila faili la XML/XLM linaloingizwa huhifadhiwa moja kwa moja ndani ya App Storage ya MengiTex."
                } else {
                    "Every imported XML/XLM file is archived directly inside MengiTex App Storage."
                },
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onImportXmlFile,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_import_xml_button")
                    ) {
                        Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSw) "Import XML / XLM" else "Import XML / XLM",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = onExportXmlFile,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_export_xml_button")
                    ) {
                        Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSw) "Export XML / XLM" else "Export XML / XLM",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 1. Encrypted File (.mengitex) Export & Import (Android SAF - Offline)
        item {
            BackupMethodCard(
                icon = Icons.Filled.FolderZip,
                title = s.backupFileTitle,
                subtitle = s.backupFileSub,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportFile,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_export_file_button")
                    ) {
                        Icon(Icons.Filled.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.backupExportFileBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalButton(
                        onClick = onImportFile,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_import_file_button")
                    ) {
                        Icon(Icons.Filled.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.backupImportFileBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // 2. Share / Transfer Backup (Bluetooth, Quick Share, Email)
        item {
            BackupMethodCard(
                icon = Icons.Filled.Share,
                title = s.backupShareTitle,
                subtitle = s.backupShareSub,
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                FilledTonalButton(
                    onClick = onShareBackup,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_share_file_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.backupShareBtn)
                }
            }
        }

        // 3. Instant Local Vault Snapshots
        item {
            BackupMethodCard(
                icon = Icons.Filled.History,
                title = s.backupLocalTitle,
                subtitle = s.backupLocalSub,
                accentColor = MaterialTheme.colorScheme.tertiary
            ) {
                Button(
                    onClick = onCreateLocalSnapshot,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_create_local_snapshot_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.backupCreateSnapshotBtn)
                }

                if (localSnapshots.isEmpty()) {
                    Text(
                        text = s.backupLocalEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        localSnapshots.forEach { snap ->
                            LocalSnapshotRow(
                                snapshot = snap,
                                onRestore = { onRestoreLocalSnapshot(snap) },
                                onDelete = { onDeleteLocalSnapshot(snap) }
                            )
                        }
                    }
                }
            }
        }

        // 4. Phone System SMS Import
        item {
            BackupMethodCard(
                icon = Icons.Filled.Sms,
                title = s.backupSystemSmsTitle,
                subtitle = s.backupSystemSmsSub,
                accentColor = MaterialTheme.colorScheme.primary
            ) {
                FilledTonalButton(
                    onClick = onImportPhoneSystemSms,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_import_system_sms_button")
                ) {
                    Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasSmsPermission) s.backupImportSystemSmsBtn else s.btnGrant
                    )
                }
            }
        }

        // 5. Trash Quick Restore Shortcut
        item {
            BackupMethodCard(
                icon = Icons.Filled.DeleteOutline,
                title = s.backupTrashTitle,
                subtitle = s.backupTrashSub(trashCount),
                accentColor = MaterialTheme.colorScheme.secondary
            ) {
                FilledTonalButton(
                    onClick = onOpenTrash,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_open_trash_button")
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${s.backupOpenTrashBtn} ($trashCount)")
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun BackupHeroCard(title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun BackupSegmentPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = tween(130, easing = MengiLuxuryDecelerate),
        label = "backup_segment_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(130, easing = MengiLuxuryDecelerate),
        label = "backup_segment_fg"
    )
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = if (selected) BorderStroke(0.9.dp, luxuryVerticalRimBrush(highlighted = true)) else null,
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(50))
            .premiumBounceClickable(pressedScale = 0.96f, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OutfitFontFamily
                ),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BackupMethodCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(0.85.dp, luxuryVerticalRimBrush(accent = accentColor)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
            content()
        }
    }
}

@Composable
private fun CloudBackupItemCard(
    record: CloudBackupRecord,
    onRestore: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val dateStr = record.createdAt?.toDate()?.let { dateFmt.format(it) } ?: "..."

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$dateStr • ${record.deviceModel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(0.75.dp, luxuryVerticalRimBrush(highlighted = true))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (record.passwordProtected) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = if (record.passwordProtected) s.backupBadgePassProtected else s.backupBadgeAesAuto,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text(
                text = s.backupItemsSummary(
                    record.messageCount.toInt(),
                    record.templateCount.toInt(),
                    record.contactCount.toInt()
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onRestore,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.btnRestore)
                }
                IconButton(onClick = onRename) {
                    Icon(Icons.Filled.Edit, contentDescription = s.backupRenameTitle)
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = s.btnDelete,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun LocalSnapshotRow(
    snapshot: LocalBackupSnapshot,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = snapshot.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${dateFmt.format(Date(snapshot.createdAt))} • ${
                        s.backupItemsSummary(
                            snapshot.messageCount,
                            snapshot.templateCount,
                            snapshot.contactCount
                        )
                    }",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(
                onClick = onRestore,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(s.btnRestore, style = MaterialTheme.typography.labelMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = s.btnDelete,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CreateBackupDialog(
    needsLabel: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (label: String, passphrase: String) -> Unit
) {
    val s = LocalAppStrings.current
    val defaultName = remember {
        "MengiTex " + SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
    }
    var label by remember { mutableStateOf(defaultName) }
    var passphrase by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryPopCardSurface(
            shape = RoundedCornerShape(28.dp),
            highlighted = true,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                                Icons.Filled.EnhancedEncryption,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Text(
                        text = s.backupDialogCreateTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (needsLabel) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it.take(100) },
                        label = { Text(s.backupDialogLabelField) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = passphrase,
                    onValueChange = { passphrase = it },
                    label = { Text(s.backupDialogPassField) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (s.backupDialogPassHint.isNotBlank()) {
                    Text(
                        text = s.backupDialogPassHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(s.btnCancel) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(label.trim().ifEmpty { defaultName }, passphrase) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("backup_dialog_confirm_create")
                    ) {
                        Text(s.backupBtnConfirmBackup)
                    }
                }
            }
        }
    }
}

@Composable
private fun RestoreBackupDialog(
    sourceLabel: String,
    requiresPassphrase: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (passphrase: String, replaceExisting: Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    var passphrase by remember { mutableStateOf("") }
    var replaceExisting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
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
                                Icons.Filled.Restore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Text(
                        text = "${s.backupDialogRestoreTitle} • $sourceLabel",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (requiresPassphrase) {
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        label = { Text(s.backupDialogRestorePassLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (!replaceExisting) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush(highlighted = !replaceExisting)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .premiumBounceClickable(pressedScale = 0.98f) { replaceExisting = false }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = !replaceExisting, onClick = { replaceExisting = false })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.backupRestoreModeMerge, style = MaterialTheme.typography.titleSmall)
                            if (s.backupRestoreModeMergeSub.isNotBlank()) {
                                Text(
                                    s.backupRestoreModeMergeSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (replaceExisting) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        luxuryVerticalRimBrush(
                            highlighted = replaceExisting,
                            accent = MaterialTheme.colorScheme.error
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .premiumBounceClickable(pressedScale = 0.98f) { replaceExisting = true }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = replaceExisting, onClick = { replaceExisting = true })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.backupRestoreModeReplace, style = MaterialTheme.typography.titleSmall)
                            if (s.backupRestoreModeReplaceSub.isNotBlank()) {
                                Text(
                                    s.backupRestoreModeReplaceSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(s.btnCancel) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(passphrase, replaceExisting) },
                        enabled = !requiresPassphrase || passphrase.isNotBlank(),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("backup_dialog_confirm_restore")
                    ) {
                        Text(s.backupBtnConfirmRestore)
                    }
                }
            }
        }
    }
}

@Composable
private fun RenameBackupDialog(
    currentLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val s = LocalAppStrings.current
    var text by remember { mutableStateOf(currentLabel) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryPopCardSurface(
            shape = RoundedCornerShape(28.dp),
            highlighted = true,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = s.backupRenameTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(100) },
                    label = { Text(s.backupRenameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(s.btnCancel) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                        enabled = text.isNotBlank(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(s.btnSaveAes)
                    }
                }
            }
        }
    }
}
