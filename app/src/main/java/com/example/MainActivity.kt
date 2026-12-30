package com.example

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DecryptedSmsMessage
import com.example.data.MessageDirection
import com.example.data.MessageStatus
import com.example.security.LauncherIconMode
import com.example.security.SmsAdBlockerEngine
import com.example.security.VaultCryptoManager
import com.example.security.isEmulatorOrVirtualStream
import com.example.service.ContactsLoader
import com.example.service.DefaultAppRoleHelper
import com.example.service.MengiCallBridge
import com.example.service.MengiTexNotificationManager
import com.example.service.SmsDispatchManager
import com.example.service.SmsStealthReceiver
import com.example.ui.DrawerDestination
import com.example.ui.MainTab
import com.example.ui.SiriSmsViewModel
import com.example.ui.components.InAppPopMessageOverlay
import com.example.ui.components.MengiEmphasizedAccelerate
import com.example.ui.components.MengiEmphasizedDecelerate
import com.example.ui.components.MengiMotion
import com.example.ui.components.MengiTexLaunchAnimationOverlay
import com.example.ui.components.NextGenAmbientBackdrop
import com.example.ui.components.NextGenIconOrb
import com.example.ui.components.OceanicAuroraBackground
import com.example.ui.components.PremiumBottomNavBar
import com.example.ui.components.PrivacyShieldCurtainOverlay
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.ReferenceOutlinedCircleButton
import com.example.ui.components.SecurityDrawerContent
import com.example.ui.theme.AtelierAcidLime
import com.example.ui.theme.AtelierInk
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.ComposeScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.HiddenLogsScreen
import com.example.ui.screens.InboxAndReportsScreen
import com.example.ui.screens.NotificationManagerScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SecurityCenterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.screens.TrashScreen
import com.example.ui.screens.UpgradeScreen
import com.example.ui.screens.UsageDashboardScreen
import com.example.ui.theme.SiriSmsTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: SiriSmsViewModel by viewModels()
    private val isAppInForegroundState = mutableStateOf(true)
    private val isMainAppMountedState = mutableStateOf(true)
    private val showLaunchAnimationState = mutableStateOf(false)
    private val launchAnimationSessionState = mutableIntStateOf(1)
    private val fastBootDarkState = mutableStateOf<Boolean?>(null)
    private val fastBootLanguageState = mutableStateOf(AppLanguage.SW)
    private val fastBootLockedState = mutableStateOf(false)
    private val fastBootSecurityLevelState = mutableIntStateOf(4)

    private var pendingLaunchIntent: Intent? = null
    private var suppressNextResumeAnimation = false
    private var hasStoppedSinceLaunch = false
    private var isFirstResumeAfterCreate = true

    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF && isMainAppMountedState.value) {
                viewModel.onAppBackgroundedOrScreenOff()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Immediately dismiss Android 12+ static splash screen with 0ms fade delay
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                splashScreen.setOnExitAnimationListener { splashScreenView ->
                    splashScreenView.remove()
                }
            }
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Synchronous <0.2ms boot preference cache so Frame 0 matches exact Dark/Light mode & language
        loadFastBootPrefs()

        runCatching {
            ContextCompat.registerReceiver(
                this,
                screenOffReceiver,
                IntentFilter(Intent.ACTION_SCREEN_OFF),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        // Defer intent handling until after Frame 0 paints so ViewModel/Room/Keystore never block launch animation
        if (hasDirectSmsLaunchTarget(intent)) {
            pendingLaunchIntent = intent
        }

        setContent {
            LaunchedEffect(Unit) {
                pendingLaunchIntent?.let { deferred ->
                    handleNotificationLaunchIntent(deferred)
                    pendingLaunchIntent = null
                }
                withFrameNanos { }
                runCatching { reportFullyDrawn() }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                MengiTexAppRoot(
                    viewModel = viewModel,
                    isAppInForeground = isAppInForegroundState.value,
                    fastBootDark = fastBootDarkState.value,
                    fastBootLanguage = fastBootLanguageState.value,
                    fastBootLocked = fastBootLockedState.value,
                    fastBootSecurityLevel = fastBootSecurityLevelState.intValue,
                    onSyncFastBootPrefs = ::persistFastBootPrefs,
                    onWillLaunchExternalSystemUi = { suppressNextResumeAnimation = true }
                )
            }
        }
    }

    private fun loadFastBootPrefs() {
        runCatching {
            val prefs = getSharedPreferences(FAST_BOOT_PREFS, Context.MODE_PRIVATE)
            if (prefs.contains(KEY_FAST_DARK)) {
                fastBootDarkState.value = prefs.getBoolean(KEY_FAST_DARK, false)
            }
            val langCode = prefs.getString(KEY_FAST_LANG, AppLanguage.SW.code)
            fastBootLanguageState.value = if (langCode == AppLanguage.EN.code) AppLanguage.EN else AppLanguage.SW
            fastBootLockedState.value = false
            fastBootSecurityLevelState.intValue = prefs.getInt(KEY_FAST_SECURITY_LEVEL, 4).coerceIn(1, 5)
        }
    }

    private fun persistFastBootPrefs(
        isDark: Boolean,
        language: AppLanguage,
        hasPasscode: Boolean,
        securityLevel: Int
    ) {
        val clampedLevel = securityLevel.coerceIn(1, 5)
        fastBootDarkState.value = isDark
        fastBootLanguageState.value = language
        fastBootLockedState.value = false
        fastBootSecurityLevelState.intValue = clampedLevel
        runCatching {
            getSharedPreferences(FAST_BOOT_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_FAST_DARK, isDark)
                .putString(KEY_FAST_LANG, language.code)
                .putBoolean(KEY_FAST_LOCKED, false)
                .putInt(KEY_FAST_SECURITY_LEVEL, clampedLevel)
                .apply()
        }
    }

    private fun hasDirectSmsLaunchTarget(intent: Intent?): Boolean {
        val phone = intent?.getStringExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE)?.trim().orEmpty()
        if (phone.isNotEmpty()) return true
        if (intent?.getBooleanExtra(QuickSmsPopActivity.EXTRA_OPEN_COMPOSE, false) == true) return true
        if (!intent?.getStringExtra(QuickSmsPopActivity.EXTRA_OPEN_DRAFT).isNullOrBlank()) return true
        return DefaultAppRoleHelper.parseSmsLaunchIntent(intent) != null
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (hasDirectSmsLaunchTarget(intent)) {
            if (isMainAppMountedState.value) {
                handleNotificationLaunchIntent(intent)
            } else {
                pendingLaunchIntent = intent
            }
        }
    }

    private fun handleNotificationLaunchIntent(intent: Intent?) {
        val phone = intent?.getStringExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE)?.trim().orEmpty()
        val draft = intent?.getStringExtra(QuickSmsPopActivity.EXTRA_OPEN_DRAFT)?.trim().orEmpty()
        val openCompose = intent?.getBooleanExtra(QuickSmsPopActivity.EXTRA_OPEN_COMPOSE, false) == true
        if (phone.isNotEmpty()) {
            val name = intent?.getStringExtra(SmsStealthReceiver.EXTRA_OPEN_NAME)?.trim().orEmpty().ifBlank { phone }
            if (draft.isNotEmpty()) {
                viewModel.openExternalSmsTarget(phone, draft)
            } else {
                viewModel.openConversation(name, phone)
            }
            intent?.removeExtra(SmsStealthReceiver.EXTRA_OPEN_PHONE)
            intent?.removeExtra(SmsStealthReceiver.EXTRA_OPEN_NAME)
            intent?.removeExtra(QuickSmsPopActivity.EXTRA_OPEN_DRAFT)
            intent?.removeExtra(QuickSmsPopActivity.EXTRA_OPEN_COMPOSE)
            return
        }
        if (openCompose || draft.isNotEmpty()) {
            viewModel.openExternalSmsTarget("", draft)
            intent?.removeExtra(QuickSmsPopActivity.EXTRA_OPEN_DRAFT)
            intent?.removeExtra(QuickSmsPopActivity.EXTRA_OPEN_COMPOSE)
            return
        }
        val externalTarget = DefaultAppRoleHelper.parseSmsLaunchIntent(intent)
        if (externalTarget != null) {
            viewModel.openExternalSmsTarget(externalTarget.phoneNumber, externalTarget.draftBody)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (isMainAppMountedState.value) {
            viewModel.recordUserInteraction()
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onRestart() {
        super.onRestart()
        // 0ms instant resume — never block returning users with a splash curtain replay
        hasStoppedSinceLaunch = false
        suppressNextResumeAnimation = false
    }

    override fun onResume() {
        super.onResume()
        isAppInForegroundState.value = true
        suppressNextResumeAnimation = false
        if (isFirstResumeAfterCreate) {
            isFirstResumeAfterCreate = false
            return
        }
        if (isMainAppMountedState.value) {
            viewModel.refreshSystemEnvironment()
        }
    }

    override fun onPause() {
        super.onPause()
        isAppInForegroundState.value = false
    }

    override fun onStop() {
        super.onStop()
        isAppInForegroundState.value = false
        hasStoppedSinceLaunch = true
        if (isMainAppMountedState.value) {
            viewModel.onAppBackgroundedOrScreenOff()
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (isMainAppMountedState.value) {
            viewModel.onTrimMemory(level)
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenOffReceiver) }
        super.onDestroy()
    }

    companion object {
        private const val FAST_BOOT_PREFS = "mengitex_fast_boot"
        private const val KEY_FAST_DARK = "is_dark"
        private const val KEY_FAST_LANG = "lang"
        private const val KEY_FAST_LOCKED = "is_locked"
        private const val KEY_FAST_SECURITY_LEVEL = "security_level"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MengiTexAppRoot(
    viewModel: SiriSmsViewModel,
    isAppInForeground: Boolean,
    fastBootDark: Boolean?,
    fastBootLanguage: AppLanguage,
    fastBootLocked: Boolean,
    fastBootSecurityLevel: Int,
    onSyncFastBootPrefs: (Boolean, AppLanguage, Boolean, Int) -> Unit,
    onWillLaunchExternalSystemUi: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val groupedInboxData by viewModel.groupedInboxData.collectAsStateWithLifecycle()
    val allContacts by viewModel.allContacts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isRightPopMenuOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showIconStealthDialog by remember { mutableStateOf(false) }
    var pendingExportPassphrase by remember { mutableStateOf<String?>(null) }
    var pendingImportedBackupPayload by remember { mutableStateOf<String?>(null) }
    val inboxListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val contactsListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    var inboxSearchQuery by rememberSaveable { mutableStateOf("") }
    var contactsSearchQuery by rememberSaveable { mutableStateOf("") }
    var dismissedDefaultSmsBanner by rememberSaveable { mutableStateOf(false) }

    // Live In-App Pop Message tracker (pops incoming SMS card with Pop Icon + Pop Reply)
    val sessionStartedAt = remember { System.currentTimeMillis() }
    var lastPoppedMessageId by remember { mutableStateOf(-1L) }
    var activePopMessage by remember { mutableStateOf<DecryptedSmsMessage?>(null) }
    var isUserTypingPopReply by remember { mutableStateOf(false) }
    var pendingPopReplyAfterPermission by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    LaunchedEffect(activeMessages, uiState.isLocked) {
        if (uiState.isLocked || activeMessages.isEmpty()) return@LaunchedEffect
        var newestIncoming: DecryptedSmsMessage? = null
        // activeMessages is ordered newest-first: break immediately once below sessionStartedAt (~1 iteration!)
        for (i in 0 until activeMessages.size) {
            val m = activeMessages[i]
            if (m.timestamp < sessionStartedAt) break
            if (m.direction == MessageDirection.INCOMING &&
                !m.isSilentIntercepted &&
                m.status != MessageStatus.BLOCKED_AD &&
                m.id > lastPoppedMessageId
            ) {
                if (newestIncoming == null || m.timestamp > newestIncoming.timestamp) {
                    newestIncoming = m
                }
            }
        }
        val targetIncoming = newestIncoming ?: return@LaunchedEffect

        lastPoppedMessageId = targetIncoming.id
        val isTxn = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            SmsAdBlockerEngine.evaluate(
                senderAddress = targetIncoming.phoneNumber,
                body = targetIncoming.body,
                isSavedContact = false,
                whitelistedSenders = emptySet(),
                autoBlockAdsEnabled = true
            ).isProtectedTransaction
        }
        if (MengiTexNotificationManager.shouldSuppressInAppPop(targetIncoming.phoneNumber, isTxn, uiState.settings)) {
            return@LaunchedEffect
        }
        val viewingSameThread = uiState.activeDestination == DrawerDestination.CONVERSATION &&
            ContactsLoader.normalizePhone(uiState.activeConversationPhone) ==
            ContactsLoader.normalizePhone(targetIncoming.phoneNumber)
        if (!viewingSameThread && !(isUserTypingPopReply && activePopMessage != null)) {
            activePopMessage = targetIncoming
        }
    }

    val effectiveLanguage = if (uiState.hasLoadedSettings) uiState.settings.language else fastBootLanguage
    val appStrings = remember(effectiveLanguage) { stringsFor(effectiveLanguage) }
    val systemIsDark = isSystemInDarkTheme()
    val resolvedDarkTheme = if (uiState.hasLoadedSettings) {
        uiState.settings.resolveIsDarkTheme(systemIsDark)
    } else {
        fastBootDark ?: true
    }
    val effectiveLocked = false
    val effectiveSecurityLevel = if (uiState.hasLoadedSettings) uiState.settings.securityLevel else fastBootSecurityLevel

    LaunchedEffect(
        uiState.hasLoadedSettings,
        resolvedDarkTheme,
        effectiveLanguage,
        uiState.settings.hasPasscode,
        effectiveSecurityLevel
    ) {
        if (uiState.hasLoadedSettings) {
            onSyncFastBootPrefs(
                resolvedDarkTheme,
                effectiveLanguage,
                uiState.settings.hasPasscode,
                effectiveSecurityLevel
            )
        }
    }

    // 1. All core runtime permissions launcher (SMS, Contacts, Mic, SIM, Notifications)
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshSystemEnvironment()
        val queuedPop = pendingPopReplyAfterPermission
        if (queuedPop != null) {
            pendingPopReplyAfterPermission = null
            if (SmsDispatchManager.hasSendSmsPermission(context)) {
                viewModel.sendPopReplyFromBanner(
                    contactName = queuedPop.first,
                    phoneNumber = queuedPop.second,
                    plainBody = queuedPop.third
                )
            } else {
                viewModel.showBanner(
                    if (uiState.settings.language == AppLanguage.EN) {
                        "SMS permission is required to send Pop Reply directly."
                    } else {
                        "Ruhusa ya SMS inahitajika kutuma Pop Reply moja kwa moja."
                    }
                )
            }
        }
    }

    // 2. Dedicated Contacts permission launcher
    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshSystemEnvironment()
        viewModel.showBanner(
            if (uiState.settings.language == AppLanguage.EN) {
                if (granted) "Contacts permission granted." else "Contacts permission was denied."
            } else {
                if (granted) "Ruhusa ya Mawasiliano (Contacts) imewashwa." else "Ruhusa ya Mawasiliano imekataliwa."
            }
        )
    }

    // 3. Dedicated Microphone permission launcher
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshSystemEnvironment()
        viewModel.showBanner(
            if (uiState.settings.language == AppLanguage.EN) {
                if (granted) "Microphone permission granted. Ready for voice dictation."
                else "Microphone permission was denied."
            } else {
                if (granted) "Ruhusa ya Maikrofoni (Mic) imewashwa. Unaweza kuongea ujumbe."
                else "Ruhusa ya Maikrofoni (Mic) imekataliwa."
            }
        )
    }

    // 4. Dedicated Storage Folder permission launcher (Google Play Policy-compliant Android SAF)
    val storageFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            viewModel.onStorageFolderAuthorized(treeUri)
        }
    }

    // 5. Storage Access Framework single file import to AES-256 Hidden Vault
    val importStorageFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importFileFromStorageToVault(uri)
        }
    }

    // 6. Zero-permission Android Photo Picker import to AES-256 Hidden Vault
    val importPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.importFileFromStorageToVault(uri)
        }
    }

    val defaultSmsRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemEnvironment()
        if (DefaultAppRoleHelper.isDefaultSmsApp(context)) {
            if (uiState.hasSmsPermission) {
                viewModel.importPhoneSystemSmsNow()
            }
        }
    }

    val callScreeningRoleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemEnvironment()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSystemEnvironment()
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            val title = MengiTexNotificationManager.resolveRingtoneTitle(
                context = context,
                uri = pickedUri,
                isEnglish = uiState.settings.language == AppLanguage.EN
            )
            viewModel.setNotifRingtone(pickedUri?.toString().orEmpty(), title)
        }
    }

    // 7. SAF CreateDocument launcher for exporting encrypted .mengitex backup files
    val exportBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToSafUri(uri, pendingExportPassphrase)
        }
        pendingExportPassphrase = null
    }

    // 8. SAF OpenDocument launcher for importing & restoring XML / XLM, .mengitex, JSON, CSV, and TXT files (100k+ streaming)
    val importBackupFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.readSafBackupFile(uri) { payload ->
                pendingImportedBackupPayload = payload
            }
        }
    }

    // 9. SAF CreateDocument launcher for exporting standard Android XML / XLM SMS files
    val exportXmlFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/xml")
    ) { uri ->
        if (uri != null) {
            viewModel.exportXmlBackupToSafUri(uri)
        }
    }

    val requestAllPermissions: () -> Unit = {
        onWillLaunchExternalSystemUi()
        val perms = buildList {
            add(Manifest.permission.SEND_SMS)
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.READ_PHONE_STATE)
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionsLauncher.launch(perms.toTypedArray())
    }

    // Automatic by Android System: auto-request missing runtime permissions + Default SMS role once per install (after Frame 1)
    var autoSystemCheckedThisSession by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.hasLoadedSettings, uiState.isLocked) {
        if (!uiState.hasLoadedSettings || uiState.isLocked || autoSystemCheckedThisSession) return@LaunchedEffect
        autoSystemCheckedThisSession = true
        withFrameNanos { }
        kotlinx.coroutines.delay(450L)
        val sysPrefs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            context.getSharedPreferences("mengitex_auto_system_prefs", Context.MODE_PRIVATE)
        }
        val missingPerms = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.SEND_SMS)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECEIVE_SMS)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.READ_SMS)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.READ_CONTACTS)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.READ_PHONE_STATE)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (missingPerms.isNotEmpty() && !sysPrefs.getBoolean("auto_runtime_perms_requested", false)) {
            sysPrefs.edit().putBoolean("auto_runtime_perms_requested", true).apply()
            onWillLaunchExternalSystemUi()
            permissionsLauncher.launch(missingPerms.toTypedArray())
        } else {
            val isDefaultAlready = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                DefaultAppRoleHelper.isDefaultSmsApp(context)
            }
            if (!isDefaultAlready && !sysPrefs.getBoolean("auto_default_sms_requested", false)) {
                sysPrefs.edit().putBoolean("auto_default_sms_requested", true).apply()
                val roleIntent = DefaultAppRoleHelper.createDefaultSmsRoleIntent(context)
                if (roleIntent != null) {
                    onWillLaunchExternalSystemUi()
                    runCatching { defaultSmsRoleLauncher.launch(roleIntent) }
                }
            }
        }
    }

    val requestContactsPermission: () -> Unit = {
        onWillLaunchExternalSystemUi()
        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    val requestMicPermission: () -> Unit = {
        onWillLaunchExternalSystemUi()
        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val requestStoragePermission: () -> Unit = {
        onWillLaunchExternalSystemUi()
        runCatching { storageFolderLauncher.launch(null) }
    }

    val requestSmsPermissions: () -> Unit = {
        onWillLaunchExternalSystemUi()
        val perms = buildList {
            add(Manifest.permission.SEND_SMS)
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.READ_PHONE_STATE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionsLauncher.launch(perms.toTypedArray())
    }

    val requestDefaultSmsRole: () -> Unit = {
        onWillLaunchExternalSystemUi()
        val roleIntent = DefaultAppRoleHelper.createDefaultSmsRoleIntent(context)
        if (roleIntent != null) {
            runCatching { defaultSmsRoleLauncher.launch(roleIntent) }
                .onFailure {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                    }
                }
        } else {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
            }
        }
    }

    val requestCallScreeningRole: () -> Unit = {
        onWillLaunchExternalSystemUi()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                callScreeningRoleLauncher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING))
            } else {
                viewModel.showBanner(
                    if (uiState.settings.language == AppLanguage.EN) "Call Screening is unavailable on this device."
                    else "Huduma ya Call Screening haipatikani kwenye simu hii."
                )
            }
        } else {
            viewModel.showBanner(
                if (uiState.settings.language == AppLanguage.EN) "Silent call blocking requires Android 10 or higher."
                else "Kuzuia simu kimya kunahitaji Android 10 au zaidi."
            )
        }
    }

    // Opt-in Strict Anti-Screenshot / Anti-Recording Flag:
    // Applies hardware FLAG_SECURE on real physical phones, while preventing black-screen lockout on streaming emulators.
    LaunchedEffect(uiState.settings.blockScreenshotsAndRecents) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val allowHardwareFlagSecure = !isEmulatorOrVirtualStream()
        if (uiState.settings.blockScreenshotsAndRecents && allowHardwareFlagSecure) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Android 13+ Recents thumbnail shield: conceals Recent Apps preview WITHOUT blacking out the live display
    LaunchedEffect(uiState.settings.privacyCurtainOnSwitch, uiState.settings.blockScreenshotsAndRecents) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hideRecents = uiState.settings.privacyCurtainOnSwitch || uiState.settings.blockScreenshotsAndRecents
            (context as? Activity)?.setRecentsScreenshotEnabled(!hideRecents)
        }
    }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissBanner()
    }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        SiriSmsTheme(
            darkTheme = resolvedDarkTheme,
            securityLevel = effectiveSecurityLevel,
            dimLightEnabled = uiState.settings.dimLightEnabled,
            dimLightLevel = uiState.settings.dimLightLevel
        ) {
            NextGenAmbientBackdrop {
                    BackHandler(enabled = isRightPopMenuOpen) {
                        isRightPopMenuOpen = false
                    }

                    val s = LocalAppStrings.current
                    val richMotion = uiState.deviceProfile.enableRichVisualEffects

                    Scaffold(
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.safeDrawing
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding)
                            ) {
                                AnimatedContent(
                                    targetState = uiState.activeDestination,
                                    transitionSpec = {
                                        val isOpeningSubScreen = initialState == DrawerDestination.NONE && targetState != DrawerDestination.NONE
                                        val isReturningHome = initialState != DrawerDestination.NONE && targetState == DrawerDestination.NONE
                                        val slideSpec = if (richMotion) MengiMotion.intOffsetSpatialFast() else tween(150, easing = MengiEmphasizedDecelerate)
                                        val enterSlideFrac = if (richMotion) 0.18f else 0.08f
                                        val exitParallaxFrac = if (richMotion) 0.06f else 0.03f

                                        when {
                                            isOpeningSubScreen -> {
                                                (slideInHorizontally(
                                                    animationSpec = slideSpec,
                                                    initialOffsetX = { fullWidth -> (fullWidth * enterSlideFrac).toInt() }
                                                ) + fadeIn(tween(170, easing = MengiEmphasizedDecelerate))) togetherWith
                                                    (slideOutHorizontally(
                                                        animationSpec = slideSpec,
                                                        targetOffsetX = { fullWidth -> -(fullWidth * exitParallaxFrac).toInt() }
                                                    ) + fadeOut(tween(130, easing = MengiEmphasizedAccelerate)))
                                            }
                                            isReturningHome -> {
                                                (slideInHorizontally(
                                                    animationSpec = slideSpec,
                                                    initialOffsetX = { fullWidth -> -(fullWidth * exitParallaxFrac).toInt() }
                                                ) + fadeIn(tween(170, easing = MengiEmphasizedDecelerate))) togetherWith
                                                    (slideOutHorizontally(
                                                        animationSpec = tween(150, easing = MengiEmphasizedAccelerate),
                                                        targetOffsetX = { fullWidth -> (fullWidth * enterSlideFrac).toInt() }
                                                    ) + fadeOut(tween(120, easing = MengiEmphasizedAccelerate)))
                                            }
                                            else -> {
                                                fadeIn(tween(170, easing = MengiEmphasizedDecelerate)) togetherWith
                                                    fadeOut(tween(115, easing = MengiEmphasizedAccelerate))
                                            }
                                        } using SizeTransform(clip = false)
                                    },
                                    label = "destination_transition"
                                ) { dest ->
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        if (dest != DrawerDestination.NONE) {
                                            OceanicAuroraBackground()
                                        }
                                        when (dest) {
                                        DrawerDestination.CONVERSATION -> {
                                            val messagesByThreadKey by viewModel.messagesByThreadKey.collectAsStateWithLifecycle()
                                            val activeThreadFullHistory by viewModel.activeThreadFullHistory.collectAsStateWithLifecycle()
                                            val inFlightOptimisticMessages by viewModel.inFlightOptimisticMessages.collectAsStateWithLifecycle()
                                            val realIdToOptimisticKey by viewModel.realIdToOptimisticKey.collectAsStateWithLifecycle()
                                            val activeTemplates by viewModel.activeTemplates.collectAsStateWithLifecycle()
                                            val messageReactions by viewModel.messageReactions.collectAsStateWithLifecycle()
                                            val pinnedChats by viewModel.pinnedChats.collectAsStateWithLifecycle()
                                            val pinnedMessages by viewModel.pinnedMessages.collectAsStateWithLifecycle()
                                            val activeThreadKey = remember(uiState.activeConversationPhone, uiState.activeConversationName) {
                                                ContactsLoader.resolveCanonicalThreadKey(
                                                    uiState.activeConversationPhone,
                                                    uiState.activeConversationName
                                                )
                                            }
                                            val preIndexedForThread = messagesByThreadKey[activeThreadKey]
                                            val fullHistoryForThread = remember(activeThreadFullHistory, activeThreadKey) {
                                                if (activeThreadFullHistory.first == activeThreadKey) {
                                                    activeThreadFullHistory.second
                                                } else {
                                                    emptyList()
                                                }
                                            }
                                            ConversationScreen(
                                                contactName = uiState.activeConversationName,
                                                phoneNumber = uiState.activeConversationPhone,
                                                initialDraft = uiState.activeConversationDraft,
                                                onConsumeInitialDraft = viewModel::clearActiveConversationDraft,
                                                initialFocusMessageId = uiState.activeConversationFocusMessageId,
                                                initialSearchQuery = uiState.activeConversationSearchQuery,
                                                onConsumeInitialSearchFocus = viewModel::clearActiveConversationSearchFocus,
                                                allActiveMessages = if (preIndexedForThread != null) emptyList() else activeMessages,
                                                preIndexedThreadMessages = preIndexedForThread,
                                                fullThreadHistoryMessages = fullHistoryForThread,
                                                inFlightOptimisticMessages = inFlightOptimisticMessages,
                                                realIdToStableKey = realIdToOptimisticKey,
                                                messageReactions = messageReactions,
                                                isChatPinned = activeThreadKey in pinnedChats,
                                                pinnedMessages = pinnedMessages,
                                                contacts = allContacts,
                                                templates = activeTemplates,
                                                detectedSims = uiState.detectedSims,
                                                settings = uiState.settings,
                                                hasSmsPermission = uiState.hasSmsPermission,
                                                hasMicPermission = uiState.hasMicPermission,
                                                activeSecretReader = uiState.activeSecretReaderMessage,
                                                onSelectSim = viewModel::selectSim,
                                                onTogglePinChat = { viewModel.togglePinConversation(activeThreadKey) },
                                                onTogglePinMessage = viewModel::togglePinMessage,
                                                onUnpinMessage = viewModel::unpinMessage,
                                                onToggleMessageReaction = viewModel::toggleMessageReaction,
                                                onSetMessageReaction = viewModel::setMessageReaction,
                                                onRemoveMessageReaction = viewModel::removeMessageReaction,
                                                onSendDirectMessage = { body, isSecret, fallback ->
                                                    viewModel.sendDirectConversationMessage(
                                                        contactName = uiState.activeConversationName,
                                                        phoneNumber = uiState.activeConversationPhone,
                                                        plainBody = body,
                                                        isSecretBurn = isSecret,
                                                        useSystemFallbackIfDenied = fallback
                                                    )
                                                },
                                                onForwardMessage = viewModel::forwardMessageToRecipients,
                                                onSaveContactName = viewModel::saveContactNameForConversation,
                                                onScheduleDraft = { draft ->
                                                    viewModel.openScheduleForConversation(
                                                        contactName = uiState.activeConversationName,
                                                        phoneNumber = uiState.activeConversationPhone,
                                                        draftBody = draft
                                                    )
                                                },
                                                onOpenSecretReader = viewModel::openSecretReader,
                                                onCloseSecretReader = viewModel::closeSecretReader,
                                                onMoveToTrash = viewModel::moveMessageToTrash,
                                                onMoveMessagesToTrash = viewModel::moveMessagesToTrash,
                                                onToggleDeliveryReport = viewModel::setDeliveryReportsEnabled,
                                                onToggleRcsChat = viewModel::setRcsChatEnabled,
                                                onToggleRcsReadReceipts = viewModel::setRcsReadReceiptsEnabled,
                                                onToggleRcsTypingIndicators = viewModel::setRcsTypingIndicatorsEnabled,
                                                onToggleRcsAutoFallbackSms = viewModel::setRcsAutoFallbackSms,
                                                onRetryFailedMessage = viewModel::retryFailedMessage,
                                                onChatSizeScaleChange = viewModel::setChatSizeScale,
                                                onSendAttachment = { uri, mime, label, caption ->
                                                    viewModel.sendAttachmentInConversation(
                                                        contactName = uiState.activeConversationName,
                                                        phoneNumber = uiState.activeConversationPhone,
                                                        uri = uri,
                                                        mimeType = mime,
                                                        displayLabel = label,
                                                        captionBody = caption
                                                    )
                                                },
                                                onRequestMicPermission = requestMicPermission,
                                                onShowMessage = viewModel::showBanner,
                                                onCopiedSensitiveText = viewModel::scheduleClipboardAutoClearIfEnabled,
                                                onBack = viewModel::closeDestination
                                            )
                                        }

                                        DrawerDestination.COMPOSE -> {
                                            val activeTemplates by viewModel.activeTemplates.collectAsStateWithLifecycle()
                                            ComposeScreen(
                                                contacts = allContacts,
                                                selectedRecipients = uiState.selectedRecipients,
                                                templates = activeTemplates,
                                                detectedSims = uiState.detectedSims,
                                                selectedSimSubId = uiState.settings.selectedSimSubId,
                                                bodyText = uiState.composeBody,
                                                partsCount = uiState.composePartsCount,
                                                isSecretBurn = uiState.composeIsSecretBurn,
                                                hasSmsPermission = uiState.hasSmsPermission,
                                                hasContactsPermission = uiState.hasContactsPermission,
                                                hasMicPermission = uiState.hasMicPermission,
                                                onBack = viewModel::closeDestination,
                                                onRequestPermissions = requestAllPermissions,
                                                onRequestMicPermission = requestMicPermission,
                                                onAppendVoiceText = viewModel::appendVoiceTranscriptToCompose,
                                                onShowMessage = viewModel::showBanner,
                                                onToggleRecipient = viewModel::toggleRecipient,
                                                onSelectAll = { viewModel.selectAllContacts(allContacts) },
                                                onClearAll = viewModel::clearSelectedRecipients,
                                                onAddManualRecipient = viewModel::addManualRecipient,
                                                onSelectSim = viewModel::selectSim,
                                                onBodyChange = viewModel::updateComposeBody,
                                                onSecretBurnChange = viewModel::setComposeSecretBurn,
                                                onUseTemplate = viewModel::applyTemplateToCompose,
                                                onSendNow = viewModel::sendBroadcastNow,
                                                onSchedule = viewModel::scheduleBroadcast
                                            )
                                        }

                                        DrawerDestination.SCHEDULE -> {
                                            val scheduledMessages by viewModel.scheduledMessages.collectAsStateWithLifecycle()
                                            ScheduleScreen(
                                                scheduledMessages = scheduledMessages,
                                                onBack = viewModel::closeDestination,
                                                onSendNow = viewModel::sendScheduledNow,
                                                onMoveToTrash = viewModel::moveMessageToTrash,
                                                onCreateNewSchedule = { viewModel.openDestination(DrawerDestination.COMPOSE) }
                                            )
                                        }

                                        DrawerDestination.TEMPLATES -> {
                                            val activeTemplates by viewModel.activeTemplates.collectAsStateWithLifecycle()
                                            TemplatesScreen(
                                                templates = activeTemplates,
                                                onBack = viewModel::closeDestination,
                                                onUseTemplate = viewModel::applyTemplateToCompose,
                                                onSaveTemplate = viewModel::saveTemplate,
                                                onMoveToTrash = viewModel::moveTemplateToTrash
                                            )
                                        }

                                        DrawerDestination.SECURITY -> {
                                            val trashCount by viewModel.trashCount.collectAsStateWithLifecycle()
                                            SecurityCenterScreen(
                                            settings = uiState.settings,
                                            detectedSims = uiState.detectedSims,
                                            simStateSummary = uiState.simStateSummary,
                                            vaultStats = uiState.vaultStats,
                                            isCallScreeningRoleHeld = uiState.isCallScreeningRoleHeld,
                                            trashCount = trashCount,
                                            onBack = viewModel::closeDestination,
                                            onSecurityLevelChange = viewModel::setSecurityLevel,
                                            onBlockScreenshotsChange = viewModel::setBlockScreenshotsAndRecents,
                                            onPrivacyCurtainChange = viewModel::setPrivacyCurtainOnSwitch,
                                            onClipboardAutoClearChange = viewModel::setClipboardAutoClear,
                                            onSilentUnknownSmsChange = viewModel::setSilentUnknownSms,
                                            onAutoBlockAdsChange = viewModel::setAutoBlockAdsEnabled,
                                            onAutoSweepAdsNow = viewModel::autoSweepExistingAdsNow,
                                            onBlockUnknownCallsChange = viewModel::setBlockUnknownCalls,
                                            onRequestCallScreeningRole = requestCallScreeningRole,
                                            onAutoDeleteSecretChange = viewModel::setAutoDeleteSecret,
                                            onRefreshSims = viewModel::refreshSystemEnvironment,
                                            onOpenIconStealthDialog = { showIconStealthDialog = true },
                                            onOpenHiddenLogs = { viewModel.openDestination(DrawerDestination.HIDDEN_LOGS) },
                                            onOpenTrash = { viewModel.openDestination(DrawerDestination.TRASH) }
                                        )
                                        }

                                        DrawerDestination.USAGE_DASHBOARD -> {
                                            val scheduledMessages by viewModel.scheduledMessages.collectAsStateWithLifecycle()
                                            val trashCount by viewModel.trashCount.collectAsStateWithLifecycle()
                                            UsageDashboardScreen(
                                                messages = activeMessages,
                                                scheduledMessages = scheduledMessages,
                                                trashedCount = trashCount,
                                                vaultStats = uiState.vaultStats,
                                                onOpenConversation = { name, phone ->
                                                    viewModel.openConversation(name, phone)
                                                },
                                                onQuickCompose = { viewModel.openDestination(DrawerDestination.COMPOSE) },
                                                onBack = viewModel::closeDestination
                                            )
                                        }

                                        DrawerDestination.TRASH -> {
                                            val trashedMessages by viewModel.trashedMessages.collectAsStateWithLifecycle()
                                            val trashedTemplates by viewModel.trashedTemplates.collectAsStateWithLifecycle()
                                            TrashScreen(
                                                trashedMessages = trashedMessages,
                                                trashedTemplates = trashedTemplates,
                                                onBack = viewModel::closeDestination,
                                                onRestoreMessage = viewModel::restoreMessage,
                                                onDeleteMessageForever = viewModel::permanentlyDeleteMessage,
                                                onRestoreTemplate = viewModel::restoreTemplate,
                                                onDeleteTemplateForever = viewModel::permanentlyDeleteTemplate,
                                                onEmptyAllTrash = viewModel::emptyTrash
                                            )
                                        }

                                        DrawerDestination.HIDDEN_LOGS -> HiddenLogsScreen(
                                            logs = uiState.vaultLogs,
                                            vaultFiles = uiState.vaultFiles,
                                            stats = uiState.vaultStats,
                                            onBack = viewModel::closeDestination,
                                            onSaveEncryptedNote = viewModel::saveEncryptedVaultNote,
                                            onImportStorageFile = {
                                                onWillLaunchExternalSystemUi()
                                                runCatching { importStorageFileLauncher.launch(arrayOf("*/*")) }
                                            },
                                            onImportPhotoMedia = {
                                                onWillLaunchExternalSystemUi()
                                                runCatching {
                                                    importPhotoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                            },
                                            onReadEncryptedFile = viewModel::readEncryptedVaultNote,
                                            onDeleteEncryptedFile = viewModel::deleteEncryptedVaultFile,
                                            onClearLogs = viewModel::clearVaultLogs
                                        )

                                        DrawerDestination.BACKUP_RESTORE -> {
                                            val trashCount by viewModel.trashCount.collectAsStateWithLifecycle()
                                            BackupRestoreScreen(
                                                localSnapshots = uiState.localSnapshots,
                                                appStorageSummary = uiState.appStorageSummary,
                                                trashCount = trashCount,
                                                hasSmsPermission = uiState.hasSmsPermission,
                                                isBusy = uiState.isBackupBusy,
                                                importProgressText = uiState.importProgressText,
                                                pendingImportedPayload = pendingImportedBackupPayload,
                                                onClearPendingImportedPayload = { pendingImportedBackupPayload = null },
                                                observeCloudBackups = viewModel::observeCloudBackups,
                                                onUploadCloudBackup = viewModel::uploadCloudBackupNow,
                                                onRenameCloudBackup = viewModel::renameCloudBackup,
                                                onDeleteCloudBackup = viewModel::deleteCloudBackup,
                                                onCreateLocalSnapshot = viewModel::createLocalSnapshotNow,
                                                onReadLocalSnapshotPayload = viewModel::readLocalSnapshotPayload,
                                                onDeleteLocalSnapshot = viewModel::deleteLocalSnapshot,
                                                onExportBackupFileRequested = { pass ->
                                                    onWillLaunchExternalSystemUi()
                                                    pendingExportPassphrase = pass
                                                    val defaultName = "MengiTex_Backup_${System.currentTimeMillis()}.mengitex"
                                                    runCatching { exportBackupFileLauncher.launch(defaultName) }
                                                },
                                                onImportBackupFileRequested = {
                                                    onWillLaunchExternalSystemUi()
                                                    runCatching { importBackupFileLauncher.launch(arrayOf("*/*")) }
                                                },
                                                onImportXmlFileRequested = {
                                                    onWillLaunchExternalSystemUi()
                                                    runCatching { importBackupFileLauncher.launch(arrayOf("*/*")) }
                                                },
                                                onExportXmlFileRequested = {
                                                    onWillLaunchExternalSystemUi()
                                                    val defaultXmlName = "MengiTex_SMS_${System.currentTimeMillis()}.xml"
                                                    runCatching { exportXmlFileLauncher.launch(defaultXmlName) }
                                                },
                                                onRestoreFromAppStorageXmlVault = viewModel::restoreFromAppStorageXmlVaultNow,
                                                onShareBackupRequested = { pass ->
                                                    onWillLaunchExternalSystemUi()
                                                    viewModel.prepareShareableBackup(pass) { shareUri ->
                                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "application/octet-stream"
                                                            putExtra(Intent.EXTRA_STREAM, shareUri)
                                                            putExtra(Intent.EXTRA_SUBJECT, "MengiTex AES-256 Encrypted Backup")
                                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                        }
                                                        runCatching {
                                                            context.startActivity(
                                                                Intent.createChooser(shareIntent, "Share MengiTex Backup")
                                                            )
                                                        }
                                                    }
                                                },
                                                onRestoreEncryptedPayload = viewModel::restoreFromEncryptedPayload,
                                                onImportPhoneSystemSms = viewModel::importPhoneSystemSmsNow,
                                                onRequestSmsPermission = requestSmsPermissions,
                                                onOpenTrash = { viewModel.openDestination(DrawerDestination.TRASH) },
                                                onShowMessage = viewModel::showBanner,
                                                onBack = viewModel::closeDestination
                                            )
                                        }

                                        DrawerDestination.SETTINGS -> SettingsScreen(
                                            settings = uiState.settings,
                                            detectedSims = uiState.detectedSims,
                                            onBack = viewModel::closeDestination,
                                            onLanguageChange = viewModel::setLanguage,
                                            onAutoBlockAdsChange = viewModel::setAutoBlockAdsEnabled,
                                            onAutoSweepAdsNow = viewModel::autoSweepExistingAdsNow,
                                            onThemeModeChange = viewModel::setThemeMode,
                                            onDimLightChange = viewModel::setDimLightEnabled,
                                            onDimLightLevelChange = viewModel::setDimLightLevel,
                                            onChatSizeScaleChange = viewModel::setChatSizeScale,
                                            onOpenIconStealthDialog = { showIconStealthDialog = true },
                                            onSelectSim = viewModel::selectSim,
                                            onRefreshSims = viewModel::refreshSystemEnvironment,
                                            onOpenSecurityCenter = { viewModel.openDestination(DrawerDestination.SECURITY) },
                                            onOpenBackupRestore = { viewModel.openDestination(DrawerDestination.BACKUP_RESTORE) },
                                            onOpenNotificationManager = { viewModel.openDestination(DrawerDestination.NOTIFICATIONS) },
                                            onOpenUpgradeCenter = { viewModel.openDestination(DrawerDestination.UPGRADE) },
                                            onGithubRepoChange = viewModel::setGithubUpdateRepo,
                                            onGithubChannelChange = viewModel::setGithubUpdateChannel,
                                            onGithubAutoCheckChange = viewModel::setGithubAutoCheckUpdates,
                                            onGithubCacheRelease = viewModel::cacheGithubLatestRelease,
                                            onUpgradeAllSystems = viewModel::upgradeAllSystemsNow,
                                            systemUpgradeState = uiState.systemUpgradeState,
                                            deviceProfile = uiState.deviceProfile,
                                            dbEngineStats = uiState.dbEngineStats,
                                            backgroundStatus = uiState.backgroundStatus,
                                            isOptimizingDatabase = uiState.isOptimizingDatabase,
                                            onOptimizeDatabaseNow = viewModel::optimizeDatabaseAndSyncNow,
                                            onOpenBatterySettings = {
                                                onWillLaunchExternalSystemUi()
                                                viewModel.openBackgroundBatterySettings()
                                            },
                                            onAlwaysAwakeEngineChange = viewModel::setAlwaysAwakeEngineEnabled,
                                            onMengiCallBridgeChange = viewModel::setMengiCallBridgeEnabled,
                                            onPreferredDialerPackageChange = viewModel::setPreferredDialerPackage,
                                            onQuickSmsPopOnDialChange = viewModel::setQuickSmsPopOnDialEnabled,
                                            onRcsChatEnabledChange = viewModel::setRcsChatEnabled,
                                            onDeliveryReportsChange = viewModel::setDeliveryReportsEnabled,
                                            onRcsReadReceiptsChange = viewModel::setRcsReadReceiptsEnabled,
                                            onRcsTypingIndicatorsChange = viewModel::setRcsTypingIndicatorsEnabled,
                                            onRcsAutoFallbackSmsChange = viewModel::setRcsAutoFallbackSms
                                        )

                                        DrawerDestination.NOTIFICATIONS -> NotificationManagerScreen(
                                            settings = uiState.settings,
                                            hasNotificationPermission = uiState.hasNotificationPermission,
                                            activeNotificationCount = uiState.activeNotificationCount,
                                            recentMessages = activeMessages,
                                            onBack = viewModel::closeDestination,
                                            onRequestNotificationPermission = {
                                                onWillLaunchExternalSystemUi()
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    MengiTexNotificationManager.openSystemAppNotificationSettings(context)
                                                }
                                            },
                                            onMasterToggle = viewModel::setNotificationsMasterEnabled,
                                            onSendTestNotification = viewModel::sendTestNotificationNow,
                                            onClearAllNotifications = viewModel::clearAllActiveNotificationsNow,
                                            onPersonalSmsToggle = viewModel::setNotifyPersonalSms,
                                            onTransactionsOtpToggle = viewModel::setNotifyTransactionsOtp,
                                            onBubbleNotificationsToggle = viewModel::setBubbleNotificationsEnabled,
                                            onInAppPopBannerToggle = viewModel::setInAppPopBannerEnabled,
                                            onDeliveryReportsNotifToggle = viewModel::setNotifyDeliveryReports,
                                            onSilentUnknownToggle = viewModel::setSilentUnknownSms,
                                            onSoundToggle = viewModel::setNotifSoundEnabled,
                                            onPickRingtone = {
                                                onWillLaunchExternalSystemUi()
                                                val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                                    val currentUri = uiState.settings.notifRingtoneUri
                                                        .takeIf { it.isNotBlank() }
                                                        ?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentUri)
                                                }
                                                runCatching { ringtonePickerLauncher.launch(pickerIntent) }
                                            },
                                            onSelectVibratePattern = viewModel::setNotifVibratePattern,
                                            onHeadsUpToggle = viewModel::setNotifHeadsUpEnabled,
                                            onLedToggle = viewModel::setNotifLedEnabled,
                                            onBadgeToggle = viewModel::setNotifBadgeEnabled,
                                            onSelectPreviewMode = viewModel::setNotifPreviewMode,
                                            onActionPopReplyToggle = viewModel::setNotifActionPopReplyEnabled,
                                            onActionMarkReadToggle = viewModel::setNotifActionMarkReadEnabled,
                                            onActionMuteToggle = viewModel::setNotifActionMuteEnabled,
                                            onQuietHoursToggle = viewModel::setQuietHoursEnabled,
                                            onQuietHoursRangeChange = viewModel::setQuietHoursRange,
                                            onQuietHoursAllowTxnToggle = viewModel::setQuietHoursAllowTransactions,
                                            onMuteSender = viewModel::muteNotificationSender,
                                            onUnmuteSender = viewModel::unmuteNotificationSender,
                                            onUnmuteAllSenders = viewModel::clearAllMutedNotificationSenders,
                                            onOpenSystemAppNotifs = {
                                                onWillLaunchExternalSystemUi()
                                                MengiTexNotificationManager.openSystemAppNotificationSettings(context)
                                            },
                                            onOpenSystemBubbles = {
                                                onWillLaunchExternalSystemUi()
                                                MengiTexNotificationManager.openSystemBubbleSettings(context)
                                            },
                                            onOpenSystemChannel = { channelId ->
                                                onWillLaunchExternalSystemUi()
                                                MengiTexNotificationManager.openSystemChannelSettings(
                                                    context = context,
                                                    channelId = channelId,
                                                    settings = uiState.settings
                                                )
                                            },
                                            onApplyPreset = viewModel::applyNotificationPreset,
                                            onSecretVaultToggle = viewModel::setNotifySecretVault,
                                            onScheduledSmsToggle = viewModel::setNotifyScheduledSms,
                                            onBlockedSpamToggle = viewModel::setNotifyBlockedSpam,
                                            onWakeScreenToggle = viewModel::setNotifWakeScreenEnabled,
                                            onResetRingtoneDefault = viewModel::resetNotifRingtoneToDefault,
                                            onTestVibration = viewModel::testNotifVibrationNow,
                                            onSelectLedColor = viewModel::setNotifLedColorArgb,
                                            onSelectPriorityLevel = viewModel::setNotifPriorityLevel,
                                            onOnlyAlertOnceToggle = viewModel::setNotifOnlyAlertOnce,
                                            onGroupBySenderToggle = viewModel::setNotifGroupBySender,
                                            onRepeatSettingsChange = viewModel::setNotifRepeatSettings,
                                            onInAppPopDurationChange = viewModel::setInAppPopDurationSeconds,
                                            onActionCopyOtpToggle = viewModel::setNotifActionCopyOtpEnabled,
                                            onActionCallToggle = viewModel::setNotifActionCallEnabled,
                                            onActionDeleteToggle = viewModel::setNotifActionDeleteEnabled,
                                            onQuietHoursAllowVipToggle = viewModel::setQuietHoursAllowVip,
                                            onAddVipSender = viewModel::addVipNotificationSender,
                                            onRemoveVipSender = viewModel::removeVipNotificationSender,
                                            onClearAllVipSenders = viewModel::clearAllVipNotificationSenders,
                                            onResetAllSettings = viewModel::resetAllNotificationSettings
                                        )

                                        DrawerDestination.UPGRADE -> UpgradeScreen(
                                            settings = uiState.settings,
                                            onBack = viewModel::closeDestination,
                                            onUpdateRepoChange = viewModel::setGithubUpdateRepo,
                                            onUpdateChannelChange = viewModel::setGithubUpdateChannel,
                                            onAutoCheckChange = viewModel::setGithubAutoCheckUpdates,
                                            onCacheLatestRelease = viewModel::cacheGithubLatestRelease,
                                            onUpgradeAllSystems = viewModel::upgradeAllSystemsNow,
                                            systemUpgradeState = uiState.systemUpgradeState,
                                            onUpgradeSinglePart = viewModel::upgradeSingleSystemPart,
                                            deviceProfile = uiState.deviceProfile,
                                            dbEngineStats = uiState.dbEngineStats,
                                            appStorageSummary = uiState.appStorageSummary
                                        )

                                        DrawerDestination.NONE -> {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.TopCenter
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .widthIn(max = 680.dp)
                                                ) {
                                                    // Clean Balanced Header
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                    AnimatedContent(
                                                        targetState = uiState.selectedTab,
                                                        transitionSpec = {
                                                            (slideInVertically(
                                                                animationSpec = MengiMotion.intOffsetSpatialFast(),
                                                                initialOffsetY = { it / 3 }
                                                            ) + fadeIn(tween(160, easing = MengiEmphasizedDecelerate))) togetherWith
                                                                (slideOutVertically(
                                                                    animationSpec = tween(135, easing = MengiEmphasizedAccelerate),
                                                                    targetOffsetY = { -it / 3 }
                                                                ) + fadeOut(tween(110)))
                                                        },
                                                        label = "top_bar_title_anim",
                                                        modifier = Modifier.weight(1f)
                                                    ) { tab ->
                                                        if (tab == MainTab.MESSAGES) {
                                                            Text(
                                                                text = "MengiTex",
                                                                style = MaterialTheme.typography.displayMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onBackground,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.testTag("top_bar_brand_logo")
                                                            )
                                                        } else {
                                                            Text(
                                                                text = s.contactsTitle,
                                                                style = MaterialTheme.typography.displayMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = MaterialTheme.colorScheme.onBackground,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }

                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        ReferenceOutlinedCircleButton(
                                                            icon = Icons.Filled.Call,
                                                            contentDescription = if (uiState.settings.language == AppLanguage.SW) "Fungua MengiCall" else "Open MengiCall",
                                                            onClick = {
                                                                onWillLaunchExternalSystemUi()
                                                                MengiCallBridge.openPreferredDialerOrMengiCall(context)
                                                            },
                                                            size = 44.dp,
                                                            iconSize = 20.dp,
                                                            modifier = Modifier.testTag("top_bar_open_mengicall_button")
                                                        )

                                                        ReferenceOutlinedCircleButton(
                                                            icon = Icons.Filled.MoreVert,
                                                            contentDescription = s.cdOpenDrawer,
                                                            onClick = { isRightPopMenuOpen = !isRightPopMenuOpen },
                                                            size = 44.dp,
                                                            iconSize = 21.dp,
                                                            modifier = Modifier.testTag("top_bar_open_drawer_button")
                                                        )
                                                    }
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxWidth()
                                                ) {
                                                    AnimatedContent(
                                                        targetState = uiState.selectedTab,
                                                        transitionSpec = {
                                                            val toContacts = targetState == MainTab.CONTACTS
                                                            val tabSlideSpec = if (richMotion) MengiMotion.intOffsetSpatialFast() else tween(160, easing = MengiEmphasizedDecelerate)
                                                            val offsetFrac = if (richMotion) 0.14f else 0.06f
                                                            (slideInHorizontally(
                                                                animationSpec = tabSlideSpec,
                                                                initialOffsetX = { w -> if (toContacts) (w * offsetFrac).toInt() else -(w * offsetFrac).toInt() }
                                                            ) + fadeIn(tween(180, easing = MengiEmphasizedDecelerate))) togetherWith
                                                                (slideOutHorizontally(
                                                                    animationSpec = tabSlideSpec,
                                                                    targetOffsetX = { w -> if (toContacts) -(w * offsetFrac).toInt() else (w * offsetFrac).toInt() }
                                                                ) + fadeOut(tween(130, easing = MengiEmphasizedAccelerate))) using SizeTransform(clip = false)
                                                        },
                                                        label = "main_tab_transition"
                                                    ) { tab ->
                                                        when (tab) {
                                                            MainTab.MESSAGES -> {
                                                                val pinnedChats by viewModel.pinnedChats.collectAsStateWithLifecycle()
                                                                val vaultSearchResults by viewModel.vaultSearchResults.collectAsStateWithLifecycle()
                                                                InboxAndReportsScreen(
                                                                    messages = activeMessages,
                                                                    contacts = allContacts,
                                                                    precomputedGroupedInbox = groupedInboxData,
                                                                    vaultSearchResults = vaultSearchResults,
                                                                    onDeepSearchVault = viewModel::searchVaultMessages,
                                                                    filter = uiState.inboxFilter,
                                                                    settings = uiState.settings,
                                                                    isDefaultSmsApp = uiState.isDefaultSmsApp,
                                                                    isMessagesLoading = !uiState.isInitialMessagesLoaded,
                                                                    activeSecretReader = uiState.activeSecretReaderMessage,
                                                                    onSelectFilter = viewModel::setInboxFilter,
                                                                    onOpenConversation = viewModel::openConversation,
                                                                    onOpenConversationAtMessage = viewModel::openConversationAtMessage,
                                                                    onOpenSecretReader = viewModel::openSecretReader,
                                                                    onCloseSecretReader = viewModel::closeSecretReader,
                                                                    onMoveToTrash = viewModel::moveMessageToTrash,
                                                                    onRequestDefaultSmsApp = requestDefaultSmsRole,
                                                                    onSaveContactName = { phone, newName ->
                                                                        viewModel.saveContactNameForConversation(
                                                                            newName = newName,
                                                                            phoneNumber = phone
                                                                        )
                                                                    },
                                                                    onAutoSweepAds = viewModel::autoSweepExistingAdsNow,
                                                                    onAllowBlockedAdSender = viewModel::allowBlockedAdSender,
                                                                    onDeleteAllBlockedAds = viewModel::deleteAllBlockedAdsNow,
                                                                    onDeleteConversations = viewModel::deleteConversationsByThreadKeys,
                                                                    onMarkConversationsRead = viewModel::markConversationsReadByThreadKeys,
                                                                    onToggleMuteConversations = viewModel::toggleMuteConversations,
                                                                    onSetPinConversations = viewModel::setPinConversations,
                                                                    pinnedChats = pinnedChats,
                                                                    onShowMessage = viewModel::showBanner,
                                                                    onQuickCompose = { viewModel.openDestination(DrawerDestination.COMPOSE) },
                                                                    listState = inboxListState,
                                                                    externalSearchQuery = inboxSearchQuery,
                                                                    onExternalSearchQueryChange = { inboxSearchQuery = it },
                                                                    externalDismissedDefaultBanner = dismissedDefaultSmsBanner,
                                                                    onExternalDismissDefaultBanner = { dismissedDefaultSmsBanner = true }
                                                                )
                                                            }

                                                            MainTab.CONTACTS -> ContactsScreen(
                                                                contacts = allContacts,
                                                                selectedRecipients = uiState.selectedRecipients,
                                                                allMessages = activeMessages,
                                                                hasContactsPermission = uiState.hasContactsPermission,
                                                                onRequestPermissions = requestContactsPermission,
                                                                onToggleRecipient = viewModel::toggleRecipient,
                                                                onSelectAll = { viewModel.selectAllContacts(allContacts) },
                                                                onClearAll = viewModel::clearSelectedRecipients,
                                                                onAddManualFriend = viewModel::addManualRecipient,
                                                                onQuickMessageSingle = viewModel::openComposeForSingleContact,
                                                                onOpenConversation = viewModel::openConversation,
                                                                onSaveContactName = { phone, newName ->
                                                                    viewModel.saveContactNameForConversation(
                                                                        newName = newName,
                                                                        phoneNumber = phone
                                                                    )
                                                                },
                                                                onShowMessage = viewModel::showBanner,
                                                                onSendToSelected = { viewModel.openDestination(DrawerDestination.COMPOSE) },
                                                                listState = contactsListState,
                                                                externalSearchQuery = contactsSearchQuery,
                                                                onExternalSearchQueryChange = { contactsSearchQuery = it }
                                                            )
                                                        }
                                                    }
                                                }

                                                    // Stable Slim 2-tab Floating Capsule Bottom Bar (Messages & Contacts)
                                                    PremiumBottomNavBar(
                                                        selectedTab = uiState.selectedTab,
                                                        messagesLabel = s.tabMessages,
                                                        contactsLabel = s.tabContacts,
                                                        onSelectTab = viewModel::selectTab
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                }
                            }
                        }

                    // Right-Side Floating Pop View Touch Dismiss Layer (no transparent tinted scrim)
                    if (isRightPopMenuOpen) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { isRightPopMenuOpen = false }
                                )
                        )
                    }

                    // Right-Side Floating Pop View Menu anchored near the top-right 3-dot button
                    AnimatedVisibility(
                        visible = isRightPopMenuOpen,
                        enter = scaleIn(
                            initialScale = 0.86f,
                            transformOrigin = TransformOrigin(1f, 0f),
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + slideInHorizontally(
                            initialOffsetX = { it / 6 },
                            animationSpec = spring(
                                dampingRatio = 0.82f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(170, easing = MengiEmphasizedDecelerate)),
                        exit = scaleOut(
                            targetScale = 0.88f,
                            transformOrigin = TransformOrigin(1f, 0f),
                            animationSpec = tween(150, easing = MengiEmphasizedAccelerate)
                        ) + slideOutHorizontally(
                            targetOffsetX = { it / 6 },
                            animationSpec = tween(150, easing = MengiEmphasizedAccelerate)
                        ) + fadeOut(tween(130)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(top = 62.dp, end = 10.dp, bottom = 14.dp, start = 14.dp)
                    ) {
                        val scheduledMessages by viewModel.scheduledMessages.collectAsStateWithLifecycle()
                        val trashCount by viewModel.trashCount.collectAsStateWithLifecycle()
                        SecurityDrawerContent(
                            settings = uiState.settings,
                            detectedSims = uiState.detectedSims,
                            scheduledCount = scheduledMessages.size,
                            trashCount = trashCount,
                            hiddenFilesCount = uiState.vaultStats.totalEncryptedFiles,
                            totalMessagesCount = maxOf(uiState.dbEngineStats.activeMessages, activeMessages.size),
                            isDefaultSmsApp = uiState.isDefaultSmsApp,
                            hasUpgradeAvailable = uiState.hasUpgradeAvailable,
                            latestUpgradeTag = uiState.latestUpgradeTag,
                            onSecurityLevelChange = viewModel::setSecurityLevel,
                            onNavigateDestination = { dest ->
                                isRightPopMenuOpen = false
                                viewModel.openDestination(dest)
                            },
                            onClose = { isRightPopMenuOpen = false }
                        )
                    }

                    if (showIconStealthDialog) {
                        IconStealthDialog(
                            currentMode = uiState.settings.launcherIconMode,
                            onSelectMode = { mode ->
                                viewModel.setLauncherIconMode(mode)
                                showIconStealthDialog = false
                            },
                            onDismiss = { showIconStealthDialog = false }
                        )
                    }

                // Live In-App Pop Message Banner with Pop Icon + Inline Pop Reply
                InAppPopMessageOverlay(
                    message = if (!effectiveLocked && isAppInForeground) activePopMessage else null,
                    hidePreviewForPrivacy = uiState.settings.securityLevel >= 4,
                    autoDismissSeconds = uiState.settings.inAppPopDurationSeconds,
                    onOpenConversation = { name, phone ->
                        isUserTypingPopReply = false
                        viewModel.openConversation(name, phone)
                    },
                    onSendPopReply = { name, phone, replyBody ->
                        isUserTypingPopReply = false
                        if (SmsDispatchManager.hasSendSmsPermission(context)) {
                            viewModel.sendPopReplyFromBanner(
                                contactName = name,
                                phoneNumber = phone,
                                plainBody = replyBody
                            )
                        } else {
                            pendingPopReplyAfterPermission = Triple(name, phone, replyBody)
                            requestSmsPermissions()
                        }
                    },
                    onDismiss = {
                        isUserTypingPopReply = false
                        activePopMessage = null
                    },
                    onReplyingStateChange = { typing -> isUserTypingPopReply = typing },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Instant App-Switch Privacy Shield Curtain (triggers only when activity actually pauses/backgrounds)
                AnimatedVisibility(
                    visible = !isAppInForeground && uiState.settings.privacyCurtainOnSwitch && !effectiveLocked,
                    enter = EnterTransition.None,
                    exit = ExitTransition.None
                ) {
                    PrivacyShieldCurtainOverlay()
                }
            }
        }
    }
}

@Composable
private fun IconStealthDialog(
    currentMode: LauncherIconMode,
    onSelectMode: (LauncherIconMode) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
        icon = { Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(s.iconDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (s.iconDialogDesc.isNotBlank()) {
                    Text(
                        s.iconDialogDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconModeOptionRow(
                    selected = currentMode == LauncherIconMode.VISIBLE,
                    title = s.iconOptVisibleTitle,
                    subtitle = s.iconOptVisibleSub,
                    icon = Icons.Filled.Shield,
                    onClick = { onSelectMode(LauncherIconMode.VISIBLE) }
                )

                IconModeOptionRow(
                    selected = currentMode == LauncherIconMode.DISGUISE_CALC,
                    title = s.iconOptCalcTitle,
                    subtitle = s.iconOptCalcSub,
                    icon = Icons.Filled.Calculate,
                    onClick = { onSelectMode(LauncherIconMode.DISGUISE_CALC) }
                )

                IconModeOptionRow(
                    selected = currentMode == LauncherIconMode.HIDDEN,
                    title = s.iconOptHiddenTitle,
                    subtitle = s.iconOptHiddenSub,
                    icon = Icons.Filled.VisibilityOff,
                    onClick = { onSelectMode(LauncherIconMode.HIDDEN) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(s.btnClose) }
        }
    )
}

@Composable
private fun IconModeOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerLow,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
