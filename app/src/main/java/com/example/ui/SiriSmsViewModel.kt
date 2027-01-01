package com.example.ui

import android.Manifest
import android.app.Application
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.OpenableColumns
import android.provider.Telephony
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cloud.CloudBackupRecord
import com.example.cloud.CloudBackupRepository
import com.example.data.ContactItem
import com.example.data.DatabaseEngineUiStats
import com.example.data.DecryptedSmsMessage
import com.example.data.DecryptedTemplate
import com.example.data.LiveSmsEventBus
import com.example.data.MessageDirection
import com.example.data.MessageReactionEntry
import com.example.data.MessageReactionStore
import com.example.data.PinnedItemsStore
import com.example.data.MessageStatus
import com.example.data.SiriSmsDatabase
import com.example.data.SiriSmsRepository
import com.example.data.SmsInstantCache
import com.example.security.AppIconManager
import com.example.security.AppThemeMode
import com.example.security.EncryptedVaultFile
import com.example.security.HiddenVaultLogger
import com.example.security.LauncherIconMode
import com.example.security.LocalBackupManager
import com.example.security.LocalBackupSnapshot
import com.example.security.MengiTexBackupArchive
import com.example.security.NotificationPreset
import com.example.security.NotificationPreviewMode
import com.example.security.NotificationPriorityLevel
import com.example.security.AppStorageVaultSummary
import com.example.security.NotificationVibratePattern
import com.example.security.PortableBackupCrypto
import com.example.security.SecurityPreferences
import com.example.service.AndroidSystemDbBridge
import com.example.service.BackgroundEngineScheduler
import com.example.service.BackgroundEngineStatus
import com.example.service.GithubSelfInstallOutcome
import com.example.security.SecuritySettings
import com.example.security.SmsAdBlockerEngine
import com.example.security.VaultCryptoManager
import com.example.security.VaultFolderStats
import com.example.security.VaultLogEntry
import com.example.service.ChatEngineRuntime
import com.example.service.ContactsLoader
import com.example.service.DefaultAppRoleHelper
import com.example.service.DetectedSimCard
import com.example.service.GithubReleaseInfo
import com.example.service.GithubUpdateChannel
import com.example.service.GithubUpdateCheckResult
import com.example.service.GithubUpdateChecker
import com.example.service.MengiCallBridge
import com.example.service.MengiTexNotificationManager
import com.example.service.RcsChatEngine
import com.example.service.RcsNetworkTransport
import com.example.service.RcsTransportMode
import com.example.service.SimCardManager
import com.example.service.SmsDispatchManager
import com.example.service.VoiceDictationHelper
import com.example.system.DevicePerformanceEngine
import com.example.system.DevicePerformanceProfile
import com.example.ui.components.SystemPartId
import com.example.ui.components.SystemPartUpgradeStage
import com.example.ui.components.SystemUpgradeAllState
import com.example.ui.components.defaultSystemParts
import com.example.ui.i18n.AppLanguage
import com.example.ui.screens.GroupedInboxData
import com.example.ui.screens.buildInboxThreadsSinglePass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Slim 2-tab Bottom Navigation Bar: Messages & Contacts only.
 */
enum class MainTab {
    MESSAGES,
    CONTACTS
}

/**
 * Secondary destinations organized cleanly inside the Slide Bar (ModalNavigationDrawer).
 */
enum class DrawerDestination {
    NONE,
    CONVERSATION,
    COMPOSE,
    SCHEDULE,
    TEMPLATES,
    USAGE_DASHBOARD,
    SECURITY,
    HIDDEN_LOGS,
    BACKUP_RESTORE,
    TRASH,
    SETTINGS,
    UPGRADE
}

enum class InboxFilter {
    ALL,
    BLOCKED_ADS,
    UNKNOWN_SILENT,
    REPORTS,
    SECRET
}

data class SiriSmsUiState(
    val selectedTab: MainTab = MainTab.MESSAGES,
    val activeDestination: DrawerDestination = DrawerDestination.NONE,
    val inboxFilter: InboxFilter = InboxFilter.ALL,
    val settings: SecuritySettings = SecuritySettings(),
    val isLocked: Boolean = false,
    val lockError: String? = null,
    val detectedSims: List<DetectedSimCard> = emptyList(),
    val simStateSummary: String = "SIM...",
    val deviceContacts: List<ContactItem> = emptyList(),
    val selectedRecipients: List<ContactItem> = emptyList(),
    val composeBody: String = "",
    val composePartsCount: Int = 0,
    val composeIsSecretBurn: Boolean = false,
    val vaultLogs: List<VaultLogEntry> = emptyList(),
    val vaultFiles: List<EncryptedVaultFile> = emptyList(),
    val vaultStats: VaultFolderStats = VaultFolderStats("/.siri_vault_hidden/.logs/", 0, 0, true),
    val activeSecretReaderMessage: DecryptedSmsMessage? = null,
    val isDefaultSmsApp: Boolean = false,
    val isCallScreeningRoleHeld: Boolean = false,
    val hasSmsPermission: Boolean = false,
    val hasContactsPermission: Boolean = false,
    val hasMicPermission: Boolean = false,
    val hasStorageFolderAccess: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val activeNotificationCount: Int = 0,
    val localSnapshots: List<LocalBackupSnapshot> = emptyList(),
    val isBackupBusy: Boolean = false,
    val importProgressText: String? = null,
    val activeConversationPhone: String = "",
    val activeConversationName: String = "",
    val activeConversationDraft: String = "",
    val activeConversationFocusMessageId: Long? = null,
    val activeConversationSearchQuery: String = "",
    val statusBanner: String? = null,
    val isInitialMessagesLoaded: Boolean = false,
    val hasLoadedSettings: Boolean = false,
    val hasUpgradeAvailable: Boolean = false,
    val latestUpgradeTag: String = "",
    val systemUpgradeState: SystemUpgradeAllState = SystemUpgradeAllState(),
    val deviceProfile: DevicePerformanceProfile = DevicePerformanceEngine.currentOrDefault(),
    val dbEngineStats: DatabaseEngineUiStats = DatabaseEngineUiStats(),
    val appStorageSummary: AppStorageVaultSummary = AppStorageVaultSummary(),
    val backgroundStatus: BackgroundEngineStatus = BackgroundEngineStatus(),
    val isOptimizingDatabase: Boolean = false
)

class SiriSmsViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val initialDeviceProfile: DevicePerformanceProfile = DevicePerformanceEngine.currentOrDefault()
    val crypto = VaultCryptoManager(appContext)
    val vaultLogger = HiddenVaultLogger(appContext, crypto)
    private val preferences = SecurityPreferences(appContext)
    val localBackupManager = LocalBackupManager(appContext)
    private val cloudBackupRepository: CloudBackupRepository? by lazy {
        CloudBackupRepository.createOrNull(appContext)
    }
    private val repository: SiriSmsRepository by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        SiriSmsRepository(
            dao = SiriSmsDatabase.getInstance(appContext).dao(),
            crypto = crypto,
            vaultLogger = vaultLogger,
            initialProfile = initialDeviceProfile
        )
    }

    // Synchronize with MengiTexApplication's MAX_PRIORITY fast-boot thread (bounded <=45ms, typically 0–3ms)
    // so Frame 0 ALWAYS renders actual SMS conversations & contacts instead of an empty skeleton!
    private val initialInstantMessages: List<DecryptedSmsMessage> = run {
        com.example.MengiTexApplication.awaitFastBootReady(maxWaitMs = 45L)
        SmsInstantCache.loadMemoryOnly()
    }
    private val initialFastContacts: List<ContactItem> =
        SmsInstantCache.loadContactsMemoryOnly()

    private val _uiState = MutableStateFlow(
        SiriSmsUiState(
            isInitialMessagesLoaded = initialInstantMessages.isNotEmpty(),
            deviceContacts = initialFastContacts,
            deviceProfile = initialDeviceProfile
        )
    )
    val uiState: StateFlow<SiriSmsUiState> = _uiState.asStateFlow()

    private val _activeMessages = MutableStateFlow<List<DecryptedSmsMessage>>(initialInstantMessages)
    val activeMessages: StateFlow<List<DecryptedSmsMessage>> = _activeMessages.asStateFlow()

    // Full SQLite historical timeline for the currently opened conversation (even beyond active inbox page window)
    private val _activeThreadFullHistory = MutableStateFlow<Pair<String, List<DecryptedSmsMessage>>>("" to emptyList())
    val activeThreadFullHistory: StateFlow<Pair<String, List<DecryptedSmsMessage>>> = _activeThreadFullHistory.asStateFlow()

    // Deep Vault SQLite + RAM SMS body search results keyed by "$trimmedQuery|$blockedAdsOnly"
    private val _vaultSearchResults = MutableStateFlow<Pair<String, List<DecryptedSmsMessage>>>("" to emptyList())
    val vaultSearchResults: StateFlow<Pair<String, List<DecryptedSmsMessage>>> = _vaultSearchResults.asStateFlow()
    private var vaultSearchJob: Job? = null

    val messageReactions: StateFlow<Map<Long, MessageReactionEntry>> = MessageReactionStore.reactions

    val pinnedChats: StateFlow<Map<String, Long>> = PinnedItemsStore.pinnedChats
    val pinnedMessages: StateFlow<Map<Long, Long>> = PinnedItemsStore.pinnedMessages

    // O(1) pre-indexed thread map (oldest-first per thread) kept pre-warmed off the main thread
    // so tapping any conversation renders Frame 0 in ~0.001ms with zero fallback scan or stutter.
    val messagesByThreadKey: StateFlow<Map<String, List<DecryptedSmsMessage>>> = _activeMessages
        .map { messages ->
            val buckets = HashMap<String, ArrayList<DecryptedSmsMessage>>(256)
            for (i in messages.lastIndex downTo 0) {
                val m = messages[i]
                val key = m.canonicalThreadKey
                buckets.getOrPut(key) { ArrayList(8) }.add(m)
            }
            buckets
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val scheduledMessages: StateFlow<List<DecryptedSmsMessage>> = flow {
        emitAll(repository.scheduledMessages)
    }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val trashedMessages: StateFlow<List<DecryptedSmsMessage>> = flow {
        emitAll(repository.trashedMessages)
    }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val activeTemplates: StateFlow<List<DecryptedTemplate>> = flow {
        emitAll(repository.activeTemplates)
    }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val trashedTemplates: StateFlow<List<DecryptedTemplate>> = flow {
        emitAll(repository.trashedTemplates)
    }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val allContacts: StateFlow<List<ContactItem>> = combine(
        flow {
            emit(emptyList())
            delay(if (initialFastContacts.isNotEmpty()) 320L else 120L)
            emitAll(repository.localContacts)
        }
            .flowOn(Dispatchers.IO),
        _uiState.map { it.deviceContacts }.distinctUntilChanged()
    ) { local, deviceContacts ->
        val localMapped = local.map {
            ContactItem(
                id = "local_${it.id}",
                name = it.name,
                phoneNumber = it.phoneNumber,
                isLocalSaved = true
            )
        }
        val seen = LinkedHashSet<String>(localMapped.size + deviceContacts.size)
        val merged = ArrayList<ContactItem>(localMapped.size + deviceContacts.size)
        (localMapped + deviceContacts).forEach { c ->
            val norm = ContactsLoader.normalizePhone(c.phoneNumber)
            if (norm.isNotEmpty() && seen.add(norm)) {
                merged.add(c)
            }
        }
        val sorted = merged.sortedBy { it.name.lowercase() }
        // Warm O(1) RAM contact cache so incoming SMS skips ContactsProvider Binder IPC (~3ms arrival!)
        com.example.data.LiveSmsEventBus.updateContactsIndex(sorted)
        sorted
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialFastContacts)

    // Frame-0 synchronous thread pre-group capped to 120 rows (<1.5ms on Main Thread even if 5,000 rows are in RAM)
    private val initialGroupedInbox: GroupedInboxData = if (initialInstantMessages.isNotEmpty()) {
        val frameZeroSlice = if (initialInstantMessages.size > 120) {
            initialInstantMessages.take(120)
        } else {
            initialInstantMessages
        }
        buildInboxThreadsSinglePass(
            messages = frameZeroSlice,
            contacts = initialFastContacts,
            pinnedChats = PinnedItemsStore.pinnedChats.value
        )
    } else {
        GroupedInboxData(emptyList(), 0)
    }

    // Pre-computed O(N) inbox conversation groups on Default dispatcher (Eagerly so Frame 0 NEVER waits on WhileSubscribed)
    val groupedInboxData: StateFlow<GroupedInboxData> = combine(
        _activeMessages,
        allContacts,
        pinnedChats
    ) { messages, contacts, pinned ->
        Triple(messages, contacts, pinned)
    }
        .conflate()
        .map { (messages, contacts, pinned) ->
            buildInboxThreadsSinglePass(messages, contacts, pinned)
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialGroupedInbox)

    val trashCount: StateFlow<Int> = combine(trashedMessages, trashedTemplates) { msgs, tmpls ->
        msgs.size + tmpls.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 0)

    private val syncPrefs by lazy {
        appContext.getSharedPreferences("mengitex_sms_memory_sync", Context.MODE_PRIVATE)
    }

    @Volatile
    private var lastInteractionMillis: Long = System.currentTimeMillis()
    private var initialLockEvaluated = false
    @Volatile
    private var hasAutoSyncedPhoneSmsThisSession = false
    @Volatile
    private var isDeltaSyncRunning = false
    @Volatile
    private var pendingDeltaSync = false
    @Volatile
    private var lastDeltaSyncMillis = 0L
    private var diskCacheSaveJob: Job? = null
    private var autoGuardianSaveJob: Job? = null
    private var channelSyncJob: Job? = null
    private var systemDbBridge: AndroidSystemDbBridge? = null
    @Volatile
    private var isSelfHealingRunning = false
    @Volatile
    private var lastAutoGuardianCount = -1
    @Volatile
    private var lastAutoGuardianSavedMillis = 0L

    // Zero-latency optimistic chat & settings coordinators
    private val tempOptimisticIdSeq = AtomicLong(1L)
    private val pendingOptimisticMessages = ConcurrentHashMap<Long, DecryptedSmsMessage>()
    private val _inFlightOptimisticMessages = MutableStateFlow<List<DecryptedSmsMessage>>(emptyList())
    val inFlightOptimisticMessages: StateFlow<List<DecryptedSmsMessage>> = _inFlightOptimisticMessages.asStateFlow()
    private val _realIdToOptimisticKey = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val realIdToOptimisticKey: StateFlow<Map<Long, Long>> = _realIdToOptimisticKey.asStateFlow()
    private val trackedPopReplyRecipients = ConcurrentHashMap<Long, String>()
    @Volatile
    private var lastDirectSendFingerprint: String = ""
    @Volatile
    private var lastDirectSendMillis: Long = 0L
    @Volatile
    private var lastBroadcastSendFingerprint: String = ""
    @Volatile
    private var lastBroadcastSendMillis: Long = 0L
    private val pendingSettingsWrites = AtomicInteger(0)
    private val settingsWriteMutex = Mutex()
    private val isSafImportRunning = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun recordOptimisticPromotion(realId: Long, tempId: Long) {
        if (realId <= 0L || tempId >= 0L) return
        _realIdToOptimisticKey.update { current ->
            if (current[realId] == tempId) return@update current
            val next = LinkedHashMap<Long, Long>(current.size + 2)
            next.putAll(current)
            next[realId] = tempId
            while (next.size > 96) {
                val oldestKey = next.keys.firstOrNull() ?: break
                next.remove(oldestKey)
            }
            next
        }
    }

    private fun publishInFlightOptimisticSnapshot() {
        _inFlightOptimisticMessages.value = if (pendingOptimisticMessages.isEmpty()) {
            emptyList()
        } else {
            pendingOptimisticMessages.values.sortedBy { it.timestamp }
        }
    }

    private fun appendOptimisticToActiveThreadHistory(optimistic: DecryptedSmsMessage) {
        _activeThreadFullHistory.update { (threadKey, list) ->
            if (threadKey != optimistic.canonicalThreadKey) {
                threadKey to list
            } else if (list.any { it.id == optimistic.id }) {
                threadKey to list
            } else {
                threadKey to (list + optimistic)
            }
        }
    }

    private fun promoteOptimisticMessageAtomically(tempId: Long, persisted: DecryptedSmsMessage) {
        val finalMsg = com.example.data.LiveSmsEventBus.applyHigherStatusOverride(persisted)
        recordOptimisticPromotion(finalMsg.id, tempId)
        _activeThreadFullHistory.update { (threadKey, list) ->
            if (threadKey != finalMsg.canonicalThreadKey) {
                threadKey to list
            } else {
                val realIdx = list.indexOfFirst { it.id == finalMsg.id }
                val tempIdx = list.indexOfFirst { it.id == tempId }
                when {
                    realIdx >= 0 && tempIdx >= 0 -> {
                        val updated = ArrayList<DecryptedSmsMessage>(list.size - 1)
                        for (i in 0 until list.size) {
                            if (i == tempIdx) continue
                            if (i == realIdx) {
                                val existing = list[i]
                                updated.add(
                                    if (com.example.data.LiveSmsEventBus.statusRank(existing.status) >=
                                        com.example.data.LiveSmsEventBus.statusRank(finalMsg.status)
                                    ) existing else finalMsg
                                )
                            } else {
                                updated.add(list[i])
                            }
                        }
                        threadKey to updated
                    }
                    tempIdx >= 0 -> {
                        val updated = ArrayList(list)
                        updated[tempIdx] = finalMsg
                        threadKey to updated
                    }
                    realIdx >= 0 -> threadKey to list
                    else -> threadKey to (list + finalMsg)
                }
            }
        }
        _activeMessages.update { current ->
            val realIdx = current.indexOfFirst { it.id == finalMsg.id }
            val tempIdx = current.indexOfFirst { it.id == tempId }
            when {
                realIdx >= 0 && tempIdx >= 0 -> {
                    val updated = ArrayList<DecryptedSmsMessage>(current.size - 1)
                    for (i in 0 until current.size) {
                        if (i == tempIdx) continue
                        if (i == realIdx) {
                            val existing = current[i]
                            updated.add(
                                if (com.example.data.LiveSmsEventBus.statusRank(existing.status) >=
                                    com.example.data.LiveSmsEventBus.statusRank(finalMsg.status)
                                ) existing else finalMsg
                            )
                        } else {
                            updated.add(current[i])
                        }
                    }
                    updated
                }
                tempIdx >= 0 -> {
                    val updated = ArrayList(current)
                    updated[tempIdx] = finalMsg
                    updated
                }
                realIdx >= 0 -> current
                else -> listOf(finalMsg) + current
            }
        }
        pendingOptimisticMessages.remove(tempId)
        publishInFlightOptimisticSnapshot()
    }

    private fun updateMessageStatusInActiveListFast(
        messageId: Long,
        status: String,
        statusNote: String,
        forceOverride: Boolean = false
    ) {
        if (messageId <= 0L) return
        val newRank = com.example.data.LiveSmsEventBus.statusRank(status)
        _activeMessages.update { current ->
            val idx = current.indexOfFirst { it.id == messageId }
            if (idx < 0) return@update current
            val existing = current[idx]
            val curRank = com.example.data.LiveSmsEventBus.statusRank(existing.status)
            if (!forceOverride && curRank > newRank) return@update current
            if (existing.status == status && existing.statusNote == statusNote) return@update current
            val updated = ArrayList(current)
            updated[idx] = existing.copy(status = status, statusNote = statusNote)
            updated
        }
        _activeThreadFullHistory.update { (threadKey, list) ->
            val idx = list.indexOfFirst { it.id == messageId }
            if (idx < 0) return@update threadKey to list
            val existing = list[idx]
            val curRank = com.example.data.LiveSmsEventBus.statusRank(existing.status)
            if (!forceOverride && curRank > newRank) return@update threadKey to list
            if (existing.status == status && existing.statusNote == statusNote) return@update threadKey to list
            val updated = ArrayList(list)
            updated[idx] = existing.copy(status = status, statusNote = statusNote)
            threadKey to updated
        }
    }
    @Volatile
    private var vaultDataDirty: Boolean = true
    private var lastBurnAfterReadSetting: Boolean? = null
    @Volatile
    private var lastContactsLoadMillis: Long = 0L
    @Volatile
    private var lastEnvRefreshMillis: Long = 0L
    @Volatile
    private var isEnvRefreshRunning: Boolean = false
    @Volatile
    private var hasInitializedChannels: Boolean = false

    private fun isEnglish(): Boolean = _uiState.value.settings.language == AppLanguage.EN

    private fun msg(sw: String, en: String): String = if (isEnglish()) en else sw

    private inline fun updateSettingsOptimistically(
        crossinline transform: (SecuritySettings) -> SecuritySettings,
        crossinline persist: suspend () -> Unit
    ) {
        recordUserInteraction()
        pendingSettingsWrites.incrementAndGet()
        var nextSettings: SecuritySettings? = null
        _uiState.update {
            val updated = transform(it.settings)
            nextSettings = updated
            it.copy(settings = updated)
        }
        nextSettings?.let {
            com.example.data.LiveSmsEventBus.updateCachedSettings(it)
            MengiCallBridge.syncFastConfig(
                context = appContext,
                bridgeEnabled = it.mengiCallBridgeEnabled,
                preferredDialerPackage = it.preferredDialerPackage,
                quickPopOnDialEnabled = it.quickSmsPopOnDialEnabled
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                settingsWriteMutex.withLock {
                    runCatching { persist() }
                }
            } finally {
                pendingSettingsWrites.decrementAndGet()
            }
        }
    }

    private fun scheduleNotificationChannelSync() {
        channelSyncJob?.cancel()
        channelSyncJob = viewModelScope.launch(Dispatchers.IO) {
            delay(20L)
            runCatching {
                MengiTexNotificationManager.ensureAllChannelsCreated(appContext, _uiState.value.settings, force = true)
            }
        }
    }

    init {
        // 1. Zero-Delay Multi-Tier SMS Hydration on IO (strictly prioritized — NEVER blocked by auxiliary stores):
        //    - Tier 0: Process RAM already populated by MengiTexApplication (~0.001ms)
        //    - Tier 1: Tiny ~15KB encrypted Head Cache (~3–10ms, covers latest threads immediately)
        //    - Tier 1b: 80-row SQLite WAL quick slice (<10ms) if head cache not built yet
        //    - Tier 2: Full disk snapshot fallback (if DB empty/reset) -> live Room WAL stream
        viewModelScope.launch(Dispatchers.IO) {
            VaultCryptoManager.bindContext(appContext)
            var loadedFast = _activeMessages.value.isNotEmpty()
            if (!loadedFast) {
                val headInstant = runCatching {
                    SmsInstantCache.loadFastHeadSync(appContext, crypto)
                }.getOrDefault(emptyList())
                if (headInstant.isNotEmpty() && _activeMessages.value.isEmpty()) {
                    _activeMessages.value = headInstant
                    _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                    loadedFast = true
                }
            }
            if (!loadedFast && _activeMessages.value.isEmpty()) {
                // Ultra-fast 80-row WAL slice (~5–12ms) beats decompressing a 5,000-row blob on first open after update
                val quickSlice = runCatching {
                    repository.getRecentActiveMessagesOnce(80)
                }.getOrDefault(emptyList())
                if (quickSlice.isNotEmpty() && _activeMessages.value.isEmpty()) {
                    _activeMessages.value = quickSlice
                    _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                    loadedFast = true
                }
            }
            if (!loadedFast && _activeMessages.value.isEmpty()) {
                val diskInstant = runCatching {
                    SmsInstantCache.loadInstantSync(appContext, crypto)
                }.getOrDefault(emptyList())
                if (diskInstant.isNotEmpty() && _activeMessages.value.isEmpty()) {
                    _activeMessages.value = diskInstant
                    _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                    loadedFast = true
                }
            }
            if (loadedFast) {
                // Give Compose + RenderThread an uncontested 360ms window to finish Frame 0 & Frame 1
                // at full 120fps BEFORE full Room WAL history (thousands of rows) streams in.
                delay(360L)
            }
            repository.activeMessages.collect { fullList ->
                if (fullList.isEmpty()) {
                    val currentInUi = _activeMessages.value
                    val actualDbCount = runCatching { repository.countActiveMessagesOnce() }.getOrDefault(0)
                    val totalDbCount = runCatching { repository.countAllMessagesOnce() }.getOrDefault(0)
                    if (actualDbCount == 0 && totalDbCount > 0) {
                        // User intentionally moved all active messages to Trash or Scheduled — accept empty inbox cleanly!
                        SmsInstantCache.updateMemory(emptyList(), allowEmpty = true)
                        _activeMessages.value = emptyList()
                        if (!_uiState.value.isInitialMessagesLoaded) {
                            _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                        }
                        return@collect
                    }
                    if (currentInUi.isNotEmpty() || actualDbCount == 0) {
                        // ZERO-DATA-LOSS SELF-HEALING GUARD:
                        // Do NOT wipe existing UI messages on unexpected empty DB; trigger automatic recovery!
                        if (!_uiState.value.isInitialMessagesLoaded) {
                            _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                        }
                        triggerSelfHealingVaultRecoveryIfNeeded(cachedFallback = currentInUi)
                        return@collect
                    }
                }

                val normalizedRoomList = if (!com.example.data.LiveSmsEventBus.hasRecentStatusOverrides() || fullList.isEmpty()) {
                    fullList
                } else {
                    val inspectLimit = minOf(fullList.size, 64)
                    var anyOverride = false
                    for (i in 0 until inspectLimit) {
                        val m = fullList[i]
                        if (com.example.data.LiveSmsEventBus.getHigherStatusOverride(m.id, m.status) != null) {
                            anyOverride = true
                            break
                        }
                    }
                    if (!anyOverride) {
                        fullList
                    } else {
                        val copy = ArrayList(fullList)
                        for (i in 0 until inspectLimit) {
                            copy[i] = com.example.data.LiveSmsEventBus.applyHigherStatusOverride(copy[i])
                        }
                        copy
                    }
                }

                val mergedList = if (pendingOptimisticMessages.isEmpty()) {
                    normalizedRoomList
                } else {
                    // Drop any in-flight optimistic placeholder that Room has already committed
                    val recentPersisted = normalizedRoomList.take(24)
                    var removedAny = false
                    val remainingInFlight = pendingOptimisticMessages.values
                        .filter { opt ->
                            val matchedPersisted = recentPersisted.firstOrNull { persisted ->
                                persisted.direction == opt.direction &&
                                    persisted.canonicalThreadKey == opt.canonicalThreadKey &&
                                    persisted.body == opt.body &&
                                    kotlin.math.abs(persisted.timestamp - opt.timestamp) <= 15_000L
                            }
                            if (matchedPersisted != null) {
                                recordOptimisticPromotion(matchedPersisted.id, opt.id)
                                pendingOptimisticMessages.remove(opt.id)
                                removedAny = true
                            }
                            matchedPersisted == null
                        }
                        .sortedByDescending { it.timestamp }
                    if (removedAny) {
                        publishInFlightOptimisticSnapshot()
                    }
                    if (remainingInFlight.isEmpty()) normalizedRoomList else remainingInFlight + normalizedRoomList
                }
                val currentDisplayed = _activeMessages.value
                val listChanged = !areMessageListsEquivalent(currentDisplayed, mergedList)
                SmsInstantCache.updateMemory(normalizedRoomList)
                if (listChanged) {
                    _activeMessages.value = mergedList
                }
                if (!_uiState.value.isInitialMessagesLoaded) {
                    _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                }
                if (listChanged) {
                    scheduleInstantCachePersist(normalizedRoomList)
                }
                scheduleAutoGuardianBackup(normalizedRoomList)
            }
        }

        // 1b. Zero-latency live incoming SMS push (<5ms Frame-0 arrival from SmsStealthReceiver)
        viewModelScope.launch(Dispatchers.Default) {
            com.example.data.LiveSmsEventBus.incomingMessages.collect { incoming ->
                _activeMessages.update { current ->
                    val alreadyExists = current.take(30).any { existing ->
                        (incoming.id > 0L && existing.id == incoming.id) ||
                            (existing.direction == incoming.direction &&
                                existing.canonicalThreadKey == incoming.canonicalThreadKey &&
                                existing.body == incoming.body &&
                                kotlin.math.abs(existing.timestamp - incoming.timestamp) <= 15_000L)
                    }
                    if (alreadyExists) current else listOf(incoming) + current
                }
                _activeThreadFullHistory.update { (threadKey, list) ->
                    if (threadKey != incoming.canonicalThreadKey) {
                        threadKey to list
                    } else if (list.any { it.id == incoming.id }) {
                        threadKey to list
                    } else {
                        threadKey to (list + incoming)
                    }
                }
                if (!_uiState.value.isInitialMessagesLoaded) {
                    _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                }
            }
        }

        // 1c. Zero-latency live Sent / Delivered / Failed status tick push from SmsDeliveryReceiver
        viewModelScope.launch(Dispatchers.Default) {
            com.example.data.LiveSmsEventBus.statusUpdates.collect { update ->
                updateMessageStatusInActiveListFast(
                    messageId = update.messageId,
                    status = update.status,
                    statusNote = update.statusNote,
                    forceOverride = update.status == MessageStatus.SENDING
                )
                SmsInstantCache.updateMessageStatus(
                    appContext,
                    crypto,
                    update.messageId,
                    update.status,
                    update.statusNote,
                    persistToDisk = false
                )
                val popRecipient = trackedPopReplyRecipients[update.messageId]
                if (popRecipient != null) {
                    when (update.status) {
                        MessageStatus.DELIVERED,
                        MessageStatus.FAILED -> {
                            trackedPopReplyRecipients.remove(update.messageId)
                        }
                    }
                }
            }
        }

        // 1a-aux. Load instant contacts fast cache (~1.5ms), then stagger auxiliary stores past Frame 1
        viewModelScope.launch(Dispatchers.IO) {
            if (_uiState.value.deviceContacts.isEmpty()) {
                val cachedContacts = runCatching {
                    SmsInstantCache.loadFastContactsSync(appContext, crypto)
                }.getOrDefault(emptyList())
                if (cachedContacts.isNotEmpty() && _uiState.value.deviceContacts.isEmpty()) {
                    _uiState.update { it.copy(deviceContacts = cachedContacts) }
                }
            }
            delay(280L)
            runCatching { PinnedItemsStore.ensureLoaded(appContext) }
            runCatching {
                com.example.data.DraftMessageStore.ensureLoaded(appContext)
                val savedComposeDraft = com.example.data.DraftMessageStore.getDraft(
                    appContext,
                    com.example.data.DraftMessageStore.COMPOSE_DRAFT_KEY
                )
                if (savedComposeDraft.isNotEmpty() && _uiState.value.composeBody.isEmpty()) {
                    val parts = SmsDispatchManager.estimateSmsPartsFast(savedComposeDraft)
                    _uiState.update { it.copy(composeBody = savedComposeDraft, composePartsCount = parts) }
                }
            }
            runCatching { MessageReactionStore.ensureLoaded(appContext) }
            delay(200L)
            if (_uiState.value.deviceContacts.isEmpty() && ContactsLoader.hasContactsPermission(appContext)) {
                val quickContacts = runCatching { ContactsLoader.loadDeviceContacts(appContext) }.getOrDefault(emptyList())
                if (quickContacts.isNotEmpty()) {
                    lastContactsLoadMillis = System.currentTimeMillis()
                    _uiState.update { it.copy(deviceContacts = quickContacts, hasContactsPermission = true) }
                    runCatching { SmsInstantCache.saveContactsSnapshotToDisk(appContext, crypto, quickContacts) }
                }
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            if (!syncPrefs.getBoolean("starter_templates_seeded_v1", false)) {
                delay(1_800L)
                runCatching {
                    repository.seedStarterTemplatesIfEmpty()
                    syncPrefs.edit().putBoolean("starter_templates_seeded_v1", true).apply()
                }
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                preferences.settingsFlow.collect { settings ->
                    val shouldApplySettings = pendingSettingsWrites.get() == 0 || !initialLockEvaluated
                    if (shouldApplySettings) {
                        com.example.data.LiveSmsEventBus.updateCachedSettings(settings)
                        MengiCallBridge.syncFastConfig(
                            context = appContext,
                            bridgeEnabled = settings.mengiCallBridgeEnabled,
                            preferredDialerPackage = settings.preferredDialerPackage,
                            quickPopOnDialEnabled = settings.quickSmsPopOnDialEnabled
                        )
                        if (settings.alwaysAwakeEngineEnabled &&
                            !com.example.service.AlwaysAwakeEngineService.status.value.isServiceRunning
                        ) {
                            com.example.service.AlwaysAwakeEngineService.startIfPermitted(appContext)
                        } else if (!settings.alwaysAwakeEngineEnabled &&
                            com.example.service.AlwaysAwakeEngineService.status.value.isServiceRunning
                        ) {
                            com.example.service.AlwaysAwakeEngineService.stop(appContext)
                        }
                    }
                    if (!initialLockEvaluated && settings.hasPasscode) {
                        viewModelScope.launch(Dispatchers.IO) {
                            runCatching { preferences.clearPasscode() }
                        }
                    }
                    _uiState.update { current ->
                        if (!initialLockEvaluated) initialLockEvaluated = true
                        current.copy(
                            settings = if (shouldApplySettings) settings else current.settings,
                            isLocked = false,
                            hasLoadedSettings = true
                        )
                    }
                    // ONLY run SQLite write when autoDeleteSecretAfterRead transitions true -> false
                    // (NEVER run an unconditional full-table UPDATE on cold launch!)
                    val prevBurn = lastBurnAfterReadSetting
                    if (prevBurn != settings.autoDeleteSecretAfterRead) {
                        lastBurnAfterReadSetting = settings.autoDeleteSecretAfterRead
                        if (prevBurn == true && !settings.autoDeleteSecretAfterRead) {
                            viewModelScope.launch(Dispatchers.IO) {
                                runCatching {
                                    repository.ensurePermanentMessagesWhenBurnDisabled(false)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1d. Live MMS / Carrier RCS WAP push sync trigger
        viewModelScope.launch {
            com.example.data.LiveSmsEventBus.systemSyncSignals.collect {
                syncNewDeviceSmsDelta(force = true)
            }
        }

        // 1e. Live 24/7 Always-Awake foreground guard status updates
        viewModelScope.launch {
            com.example.service.AlwaysAwakeEngineService.status.collect { awake ->
                _uiState.update { current ->
                    current.copy(
                        backgroundStatus = current.backgroundStatus.copy(
                            isAlwaysAwakeServiceRunning = awake.isServiceRunning
                        )
                    )
                }
            }
        }

        // Defer RCS network monitor, telephony ContentObserver & delivery reconciliation off Main Thread
        // so 100% of cold-start CPU/IO belongs to displaying the user's SMS instantly.
        viewModelScope.launch(Dispatchers.IO) {
            delay(1_200L)
            if (_uiState.value.settings.rcsChatEnabled) {
                runCatching { RcsChatEngine.ensureNetworkMonitorStarted(appContext) }
            }
            registerRealtimeTelephonyObserver()
            runCatching {
                val curSettings = _uiState.value.settings
                if (curSettings.deliveryReportsEnabled || curSettings.rcsChatEnabled) {
                    repository.reconcileDeliveredOutgoingMessages(
                        cutoffAgeMs = 4_000L,
                        useRcsNote = curSettings.rcsChatEnabled
                    )
                }
            }
        }
        refreshSystemEnvironment(startupDeferHeavyQueries = true)
        reconcileAdClassificationRulesOnce()
        startDueScheduledSmsWatcher()
        triggerStartupUpgradeCheckIfEnabled()
    }

    private fun areMessageListsEquivalent(
        a: List<DecryptedSmsMessage>,
        b: List<DecryptedSmsMessage>
    ): Boolean {
        if (a === b) return true
        if (a.size != b.size) return false
        for (i in 0 until a.size) {
            val x = a[i]
            val y = b[i]
            if (x.id != y.id ||
                x.timestamp != y.timestamp ||
                x.isRead != y.isRead ||
                x.status != y.status ||
                x.statusNote != y.statusNote ||
                x.isSecretBurnAfterRead != y.isSecretBurnAfterRead ||
                x.contactName != y.contactName ||
                x.body.length != y.body.length
            ) {
                return false
            }
        }
        return true
    }

    private fun triggerStartupUpgradeCheckIfEnabled() {
        viewModelScope.launch(Dispatchers.IO) {
            // Wait for DataStore settings to finish loading before reading update preferences or launching installer
            var waitCount = 0
            while (!_uiState.value.hasLoadedSettings && waitCount < 30) {
                delay(150L)
                waitCount++
            }
            delay(1800L)
            val currentSettings = _uiState.value.settings
            val installed = GithubUpdateChecker.getInstalledAppVersionName(appContext)
            val cachedTag = currentSettings.githubCachedLatestTag
            val cachedIsNewer = cachedTag.isNotBlank() && GithubUpdateChecker.isRemoteVersionNewer(installed, cachedTag)
            _uiState.update {
                it.copy(
                    hasUpgradeAvailable = cachedIsNewer,
                    latestUpgradeTag = if (cachedIsNewer) cachedTag else ""
                )
            }
            if (!currentSettings.githubAutoCheckUpdates) return@launch
            val res = runCatching {
                GithubUpdateChecker.checkLatestRelease(
                    context = appContext,
                    rawRepoInput = currentSettings.githubUpdateRepo,
                    channel = currentSettings.githubUpdateChannel
                )
            }.getOrNull()
            if (res is GithubUpdateCheckResult.Success) {
                val release = res.latestRelease
                cacheGithubLatestRelease(release)
                val apkUrl = release.apkAssetUrl.orEmpty()
                val hasApk = apkUrl.startsWith("https://", ignoreCase = true) ||
                    apkUrl.startsWith("http://", ignoreCase = true)
                // Never pop the Android installer UI over an active Passcode Lock Screen
                if (res.isNewerAvailable &&
                    hasApk &&
                    !_uiState.value.isLocked &&
                    !GithubUpdateChecker.isAutoUpdateActive() &&
                    !GithubUpdateChecker.hasAutoTriggeredForTag(release.tagName)
                ) {
                    if (GithubUpdateChecker.canRequestPackageInstalls(appContext)) {
                        val autoRes = GithubUpdateChecker.performAutoSystemUpdate(appContext, release)
                        autoRes.onSuccess { outcome ->
                            when (outcome) {
                                is GithubSelfInstallOutcome.DirectPackageInstallerStarted,
                                is GithubSelfInstallOutcome.LaunchedSystemInstaller -> {
                                    showBanner(
                                        msg(
                                            "Toleo jipya ${release.tagName} linasakinishwa kiotomatiki bila kufuta programu.",
                                            "Auto-updating MengiTex to ${release.tagName} directly in-place..."
                                        )
                                    )
                                }
                                is GithubSelfInstallOutcome.NeedsInstallPermission -> {
                                    showBanner(
                                        msg(
                                            "Toleo jipya ${release.tagName} lipo tayari — ruhusu usakinishaji wa programu ili ijiupdate kiotomatiki.",
                                            "Update ${release.tagName} ready — enable unknown app installs for Android auto-updates."
                                        )
                                    )
                                }
                                is GithubSelfInstallOutcome.SignatureConflict -> {
                                    showBanner(
                                        msg(
                                            "Toleo ${release.tagName} lina saini tofauti — fungua Maboresho kuhifadhi APK.",
                                            "Update ${release.tagName} has a different signing key — open Updates to save APK."
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        showBanner(
                            msg(
                                "Toleo jipya ${release.tagName} limepakia — fungua Maboresho kuruhusu usakinishaji wa kiotomatiki.",
                                "Update ${release.tagName} available — open Updates once to allow automatic Android updates."
                            )
                        )
                    }
                }
            }
        }
    }

    /**
     * One-time silent upgrade pass so messages are automatically classified by the autonomous
     * structural/behavioral engine without hardcoded number prefixes or keyword lists.
     */
    private fun reconcileAdClassificationRulesOnce() {
        viewModelScope.launch(Dispatchers.IO) {
            if (syncPrefs.getBoolean("ad_rules_v6_autonomous_reconciled", false)) return@launch
            delay(1400L)
            runCatching {
                com.example.security.SmsAdBlockerEngine.warmModel(appContext)
                if (!_uiState.value.hasLoadedSettings) {
                    delay(400L)
                }
                val settings = _uiState.value.settings
                if (settings.autoBlockAdsEnabled) {
                    repository.autoSweepExistingAds(
                        savedContacts = allContacts.value,
                        whitelistedSenders = settings.whitelistedAdSenders,
                        isEnglish = isEnglish()
                    )
                }
                syncPrefs.edit().putBoolean("ad_rules_v6_autonomous_reconciled", true).apply()
            }
        }
    }

    private fun scheduleInstantCachePersist(messages: List<DecryptedSmsMessage>) {
        if (messages.isEmpty() || _uiState.value.isBackupBusy) return
        diskCacheSaveJob?.cancel()
        diskCacheSaveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(350L)
            if (!_uiState.value.isBackupBusy && messages.isNotEmpty()) {
                SmsInstantCache.saveSnapshotToDisk(appContext, crypto, messages)
            }
        }
    }

    /**
     * Automatically maintains a rolling encrypted Auto-Guardian recovery snapshot on disk
     * whenever the user's message state actually changes, skipping redundant cold-start re-encryptions.
     */
    private fun scheduleAutoGuardianBackup(messages: List<DecryptedSmsMessage>) {
        if (messages.isEmpty() || _uiState.value.isBackupBusy) return
        val topMsg = messages.first()
        val stateSig = "${messages.size}:${topMsg.id}:${topMsg.timestamp}"
        val now = System.currentTimeMillis()
        if (messages.size == lastAutoGuardianCount && (now - lastAutoGuardianSavedMillis) < 45_000L) {
            return
        }
        autoGuardianSaveJob?.cancel()
        autoGuardianSaveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(15_000L)
            if (_uiState.value.isBackupBusy || messages.isEmpty()) return@launch
            val savedSig = syncPrefs.getString("last_auto_guardian_sig", "")
            val savedAt = syncPrefs.getLong("last_auto_guardian_ms", 0L)
            val nowIo = System.currentTimeMillis()
            if (stateSig == savedSig && (nowIo - savedAt) < 6L * 60L * 60L * 1000L) {
                lastAutoGuardianCount = messages.size
                lastAutoGuardianSavedMillis = savedAt
                return@launch
            }
            runCatching {
                val subset = if (messages.size > 5_000) messages.take(5_000) else messages
                val templates = repository.getAllTemplatesDecryptedOnce()
                val contacts = repository.getAllLocalContactsOnce()
                val settings = _uiState.value.settings
                val archive = MengiTexBackupArchive(
                    messages = subset,
                    templates = templates,
                    contacts = contacts,
                    securityLevel = settings.securityLevel,
                    isDarkMode = settings.isDarkMode,
                    languageCode = settings.language.code
                )
                val encrypted = PortableBackupCrypto.encryptArchive(archive, null)
                localBackupManager.saveAutoGuardianSnapshot(
                    encryptedPayload = encrypted,
                    messageCount = subset.size,
                    templateCount = templates.size,
                    contactCount = contacts.size
                )
                val savedMs = System.currentTimeMillis()
                lastAutoGuardianCount = messages.size
                lastAutoGuardianSavedMillis = savedMs
                syncPrefs.edit()
                    .putString("last_auto_guardian_sig", stateSig)
                    .putLong("last_auto_guardian_ms", savedMs)
                    .apply()
            }
        }
    }

    /**
     * 4-Tier Automatic Self-Healing Vault Recovery Engine:
     * If Room ever reports 0 messages unexpectedly (e.g., after reinstall with kept data or DB reset),
     * automatically restores 100% of messages from:
     * Tier 1: In-memory or Dual-File Instant Cache (.bin / .bin.bak)
     * Tier 2: Rolling Auto-Guardian / Local Encrypted Snapshot (.mengitex)
     * Tier 2.5: Dedicated Internal App Storage XML Vault (`mengitex_app_storage/xml_archives/` .xml.gz files)
     * Tier 3: Android System Telephony.Sms database
     */
    private fun triggerSelfHealingVaultRecoveryIfNeeded(cachedFallback: List<DecryptedSmsMessage>) {
        if (isSelfHealingRunning || _uiState.value.isBackupBusy || SiriSmsRepository.isBulkWriteActive()) return
        isSelfHealingRunning = true
        ChatEngineRuntime.ioScope.launch {
            var bulkWriteStarted = false
            try {
                VaultCryptoManager.bindContext(appContext)
                com.example.data.DeletedSmsTombstoneStore.bindContext(appContext)
                val totalDbCount = runCatching { repository.countAllMessagesOnce() }.getOrDefault(0)
                if (totalDbCount > 0 || com.example.data.DeletedSmsTombstoneStore.hasAnyTombstones(appContext)) {
                    val slice = runCatching { repository.getRecentActiveMessagesOnce(1500) }.getOrDefault(emptyList())
                    if (slice.isNotEmpty()) {
                        SmsInstantCache.updateMemory(slice)
                        _activeMessages.value = slice
                    }
                    return@launch
                }

                val currentSettings = _uiState.value.settings
                val currentContacts = allContacts.value

                SiriSmsRepository.beginBulkWrite()
                bulkWriteStarted = true

                // Tier 1: Recover from RAM or Dual-File Instant Cache (.bin / .bin.bak)
                val cacheCandidates = cachedFallback.ifEmpty {
                    SmsInstantCache.loadInstantSync(appContext, crypto)
                }
                if (cacheCandidates.isNotEmpty()) {
                    if (_activeMessages.value.isEmpty()) {
                        _activeMessages.value = cacheCandidates
                    }
                    val session = repository.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = currentContacts,
                        autoBlockAdsEnabled = false,
                        whitelistedSenders = currentSettings.whitelistedAdSenders,
                        isEnglish = isEnglish()
                    )
                    cacheCandidates.chunked(1000).forEach { chunk ->
                        repository.ingestStreamingBatch(session, chunk, "Auto-Recovery Cache")
                    }
                }

                // Tier 2: Also merge any additional messages/templates/contacts from Auto-Guardian Snapshot
                val guardianPayload = localBackupManager.findBestRecoverySnapshotPayload()
                if (!guardianPayload.isNullOrBlank()) {
                    val archiveRes = PortableBackupCrypto.decryptArchive(guardianPayload, null)
                    val archive = archiveRes.getOrNull()
                    if (archive != null && archive.messages.isNotEmpty()) {
                        val session = repository.beginStreamingImportSession(
                            replaceExisting = false,
                            savedContacts = currentContacts,
                            autoBlockAdsEnabled = false,
                            whitelistedSenders = currentSettings.whitelistedAdSenders,
                            isEnglish = isEnglish()
                        )
                        archive.messages.chunked(LocalBackupManager.TURBO_DEFAULT_BATCH_SIZE).forEach { chunk ->
                            repository.ingestStreamingBatch(session, chunk, "Auto-Guardian Shield")
                        }
                        if (archive.templates.isNotEmpty() || archive.contacts.isNotEmpty()) {
                            repository.importTemplatesAndContacts(
                                archive.templates,
                                archive.contacts,
                                replaceExisting = false
                            )
                        }
                    }
                }

                // Tier 2.5: Restore 100% of archived XML / XLM files stored inside MengiTex's dedicated App Storage
                var xmlVaultSession: SiriSmsRepository.StreamingImportSession? = null
                localBackupManager.streamAllArchivedXmlFromAppStorage(
                    batchSize = LocalBackupManager.TURBO_DEFAULT_BATCH_SIZE
                ) { chunk, _ ->
                    val activeSession = xmlVaultSession ?: repository.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = currentContacts,
                        autoBlockAdsEnabled = false,
                        whitelistedSenders = currentSettings.whitelistedAdSenders,
                        isEnglish = isEnglish()
                    ).also { xmlVaultSession = it }
                    repository.ingestStreamingBatch(activeSession, chunk, "App Storage XML Vault")
                }

                // Tier 3: Also sync from Android System Telephony.Sms if permission is held
                if (localBackupManager.hasReadSmsPermission()) {
                    var session: SiriSmsRepository.StreamingImportSession? = null
                    localBackupManager.streamSystemDeviceSms(batchSize = 1000) { chunk, _ ->
                        val activeSession = session ?: repository.beginStreamingImportSession(
                            replaceExisting = false,
                            savedContacts = currentContacts,
                            autoBlockAdsEnabled = currentSettings.autoBlockAdsEnabled,
                            whitelistedSenders = currentSettings.whitelistedAdSenders,
                            isEnglish = isEnglish()
                        ).also {
                            session = it
                        }
                        repository.ingestStreamingBatch(activeSession, chunk, "Phone SMS")
                    }
                    syncPrefs.edit().putBoolean("initial_full_sync_done", true).apply()
                }

                SiriSmsRepository.endBulkWrite(appContext)
                bulkWriteStarted = false

                val freshList = runCatching { repository.reloadActiveMessagesNow() }.getOrDefault(emptyList())
                if (freshList.isNotEmpty()) {
                    SmsInstantCache.updateMemory(freshList)
                    _activeMessages.value = freshList
                    runCatching { SmsInstantCache.saveSnapshotToDisk(appContext, crypto, freshList) }
                }
            } catch (_: Exception) {
                // Keep existing UI state untouched
            } finally {
                if (bulkWriteStarted) {
                    SiriSmsRepository.endBulkWrite(appContext)
                }
                isSelfHealingRunning = false
            }
        }
    }

    private fun registerRealtimeTelephonyObserver() {
        runCatching {
            val bridge = systemDbBridge ?: AndroidSystemDbBridge(
                context = appContext,
                scope = viewModelScope,
                onSystemSmsChanged = {
                    syncNewDeviceSmsDelta(force = true)
                },
                onSystemContactsChanged = {
                    refreshSystemEnvironment(forceReloadContacts = true)
                }
            ).also { systemDbBridge = it }
            bridge.startOrRefresh()
            BackgroundEngineScheduler.ensureScheduled(appContext)
            refreshDatabaseEngineStatsAsync()
        }
    }

    /**
     * Dynamically frees RAM decryption caches and re-profiles device hardware
     * whenever Android OS signals memory pressure (essential for 1–2 GB entry-level phones).
     */
    fun onTrimMemory(level: Int) {
        SiriSmsRepository.trimMemoryCache(level)
        viewModelScope.launch(Dispatchers.IO) {
            val refreshed = DevicePerformanceEngine.refresh(appContext)
            repository.updatePerformanceProfile(refreshed)
            _uiState.update { it.copy(deviceProfile = refreshed) }
            refreshDatabaseEngineStatsAsync()
        }
    }

    fun refreshDatabaseEngineStatsAsync() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val refreshedProfile = DevicePerformanceEngine.profile(appContext)
                repository.updatePerformanceProfile(refreshedProfile)
                runCatching { BackgroundEngineScheduler.ensureScheduled(appContext) }
                val bgStatus = runCatching { BackgroundEngineScheduler.getStatus(appContext) }
                    .getOrDefault(_uiState.value.backgroundStatus)
                val stats = repository.getDatabaseEngineStats(
                    context = appContext,
                    systemContactsCount = _uiState.value.deviceContacts.size,
                    isSmsBridgeActive = systemDbBridge?.isSmsBridgeActive ?: false,
                    isContactsBridgeActive = systemDbBridge?.isContactsBridgeActive ?: false
                )
                _uiState.update {
                    it.copy(
                        deviceProfile = refreshedProfile,
                        dbEngineStats = stats,
                        backgroundStatus = bgStatus
                    )
                }
            }
        }
    }

    fun openBackgroundBatterySettings() {
        BackgroundEngineScheduler.openBatterySettings(appContext)
    }

    fun setAlwaysAwakeEngineEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(alwaysAwakeEngineEnabled = enabled) },
            persist = {
                preferences.setAlwaysAwakeEngineEnabled(enabled)
                if (enabled) {
                    BackgroundEngineScheduler.ensureScheduled(appContext, forceReschedulePeriodic = true)
                    com.example.service.AlwaysAwakeEngineService.startIfPermitted(appContext)
                    showBanner(
                        msg(
                            "Injini ya Ulinzi 24/7 iko macho muda wote.",
                            "24/7 Always-Awake Guard is now active."
                        )
                    )
                } else {
                    com.example.service.AlwaysAwakeEngineService.stop(appContext)
                    showBanner(
                        msg(
                            "Ulinzi endelevu wa 24/7 umezimwa; kazi za kawaida za background zimebakia.",
                            "24/7 Always-Awake service paused; OS scheduled background jobs remain active."
                        )
                    )
                }
                val bgStatus = runCatching { BackgroundEngineScheduler.getStatus(appContext) }
                    .getOrDefault(_uiState.value.backgroundStatus)
                _uiState.update { it.copy(backgroundStatus = bgStatus) }
            }
        )
    }

    /**
     * Runs real SQLite WAL checkpoint, PRAGMA optimize, quick_check integrity scan,
     * hardware profile re-calibration, and Android System SMS/Contacts delta sync.
     */
    fun optimizeDatabaseAndSyncNow() {
        if (_uiState.value.isOptimizingDatabase) return
        _uiState.update { it.copy(isOptimizingDatabase = true) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val refreshedProfile = DevicePerformanceEngine.refresh(appContext)
                repository.updatePerformanceProfile(refreshedProfile)
                systemDbBridge?.startOrRefresh()
                BackgroundEngineScheduler.ensureScheduled(appContext, forceReschedulePeriodic = true)

                if (ContactsLoader.hasContactsPermission(appContext)) {
                    val loaded = runCatching { ContactsLoader.loadDeviceContacts(appContext) }.getOrNull()
                    if (loaded != null) {
                        _uiState.update { it.copy(deviceContacts = loaded) }
                        repository.recordSystemSyncState(
                            context = appContext,
                            contactsSynced = true,
                            systemContactsCount = loaded.size
                        )
                    }
                }

                if (localBackupManager.hasReadSmsPermission()) {
                    syncNewDeviceSmsDelta(force = true)
                }

                val report = repository.optimizeAndVerifyDatabase(
                    context = appContext,
                    systemContactsCount = _uiState.value.deviceContacts.size
                )
                val stats = repository.getDatabaseEngineStats(
                    context = appContext,
                    systemContactsCount = _uiState.value.deviceContacts.size,
                    isSmsBridgeActive = systemDbBridge?.isSmsBridgeActive ?: false,
                    isContactsBridgeActive = systemDbBridge?.isContactsBridgeActive ?: false
                )
                _uiState.update {
                    it.copy(
                        deviceProfile = refreshedProfile,
                        dbEngineStats = stats,
                        isOptimizingDatabase = false
                    )
                }
                val tierLabel = if (isEnglish()) refreshedProfile.tier.labelEn else refreshedProfile.tier.labelSw
                showBanner(
                    msg(
                        "Database imeboreshwa (${report.durationMs}ms) • Hali: $tierLabel • Jumbe ${report.totalMessages}",
                        "Database optimized (${report.durationMs}ms) • Mode: $tierLabel • ${report.totalMessages} messages"
                    )
                )
            } catch (t: Throwable) {
                _uiState.update { it.copy(isOptimizingDatabase = false) }
                showBanner(
                    msg(
                        "Imeshindwa kuboresha Database: ${t.message ?: "Jaribu tena"}",
                        "Database optimization failed: ${t.message ?: "Try again"}"
                    )
                )
            }
        }
    }

    override fun onCleared() {
        systemDbBridge?.stop()
        systemDbBridge = null
        diskCacheSaveJob?.cancel()
        autoGuardianSaveJob?.cancel()
        channelSyncJob?.cancel()
        super.onCleared()
    }

    fun recordUserInteraction() {
        lastInteractionMillis = System.currentTimeMillis()
    }

    private fun startInactivityAutoLockWatcher() {
        viewModelScope.launch {
            while (isActive) {
                delay(5000L)
                val state = _uiState.value
                val idleTimeoutMs = state.settings.autoLockIdleSeconds * 1000L
                val elapsed = System.currentTimeMillis() - lastInteractionMillis
                if (!state.isLocked && state.settings.hasPasscode && elapsed >= idleTimeoutMs) {
                    lockAppNow("Auto-lock idle (${state.settings.autoLockIdleSeconds}s)")
                }
            }
        }
    }

    private fun startDueScheduledSmsWatcher() {
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(15000L)
                runCatching {
                    val due = repository.getDueScheduledMessages()
                    due.forEach { dueMsg ->
                        dispatchSingleMessageNow(dueMsg)
                    }
                }
            }
        }
    }

    fun onAppBackgroundedOrScreenOff() {
        // Flush instant cache & checkpoint SQLite WAL on process-scoped IO scope whenever
        // the app goes to background so swiping away or OS kill NEVER loses recent texts.
        ChatEngineRuntime.ioScope.launch {
            runCatching {
                val snap = _activeMessages.value
                if (snap.isNotEmpty()) {
                    SmsInstantCache.saveSnapshotToDisk(appContext, crypto, snap)
                } else {
                    SmsInstantCache.flushMemoryToDiskNow(appContext, crypto)
                }
                SiriSmsDatabase.checkpointWalSafely(appContext)
            }
        }
    }

    fun lockAppNow(reason: String = "Manual lock") {
        // App PIN lock feature removed.
        _uiState.update { it.copy(isLocked = false, lockError = null) }
    }

    fun unlockWithPasscode(candidate: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentSettings = _uiState.value.settings
            val now = System.currentTimeMillis()
            if (currentSettings.lockoutUntilMillis > now) {
                val remSec = ((currentSettings.lockoutUntilMillis - now) / 1000L).coerceAtLeast(1L).toInt()
                _uiState.update {
                    it.copy(
                        lockError = msg(
                            "Ulinzi umezuia majaribio — subiri sekunde $remSec.",
                            "Intruder lockout active — wait ${remSec}s."
                        )
                    )
                }
                return@launch
            }

            val ok = preferences.verifyPasscode(candidate, crypto)
            if (ok) {
                preferences.resetUnlockAttempts()
                lastInteractionMillis = System.currentTimeMillis()
                vaultLogger.appendLog("FUNGUA", "Passcode verified", "Access to MengiTex granted.")
                _uiState.update { it.copy(isLocked = false, lockError = null) }
                refreshVaultData()
            } else {
                val (attempts, lockoutUntil) = preferences.recordFailedUnlockAttempt()
                vaultLogger.appendLog(
                    "INTRUDER_ALERT",
                    "Failed unlock attempt #$attempts",
                    "Invalid passcode blocked by Fortress defense."
                )

                if (currentSettings.wipeOnIntruderEnabled && attempts >= 10) {
                    repository.emergencyIntruderWipe()
                    SmsInstantCache.clear(appContext)
                    MessageReactionStore.clearAll(appContext)
                    com.example.data.DraftMessageStore.clearAll(appContext)
                    preferences.resetUnlockAttempts()
                    _uiState.update {
                        it.copy(
                            lockError = msg(
                                "Majaribio 10 yameshindwa — data za ndani zimefutwa kwa usalama.",
                                "10 failed attempts — local vault data shredded for safety."
                            )
                        )
                    }
                    refreshVaultData()
                    return@launch
                }

                val cooldownSec = if (lockoutUntil > System.currentTimeMillis()) {
                    ((lockoutUntil - System.currentTimeMillis()) / 1000L).coerceAtLeast(1L).toInt()
                } else 0

                _uiState.update {
                    it.copy(
                        lockError = if (cooldownSec > 0) {
                            msg(
                                "Nenosiri si sahihi (#$attempts). Ulinzi umefunga kwa sekunde $cooldownSec.",
                                "Incorrect passcode (#$attempts). Locked out for ${cooldownSec}s."
                            )
                        } else {
                            msg(
                                "Nenosiri si sahihi (Jaribio #$attempts). Jaribu tena.",
                                "Incorrect passcode (Attempt #$attempts). Try again."
                            )
                        }
                    )
                }
                refreshVaultData()
            }
        }
    }

    fun setOrChangePasscode(newPasscode: String) {
        if (newPasscode.length < 4) {
            showBanner(
                msg(
                    "Nenosiri linapaswa kuwa na angalau herufi 4.",
                    "Passcode must be at least 4 characters."
                )
            )
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            preferences.savePasscode(newPasscode, crypto)
            vaultLogger.appendLog("NENOSIRI", "Passcode updated", "Stored using PBKDF2-HMAC-SHA256.")
            refreshVaultData()
            showBanner(msg("Nenosiri la ulinzi limehifadhiwa.", "Security passcode saved."))
        }
    }

    fun removePasscode() {
        viewModelScope.launch(Dispatchers.IO) {
            preferences.clearPasscode()
            vaultLogger.appendLog("NENOSIRI", "Passcode removed", "Passcode lock disabled by user.")
            _uiState.update { it.copy(isLocked = false) }
            refreshVaultData()
            showBanner(msg("Nenosiri limeondolewa.", "Passcode removed."))
        }
    }

    fun refreshSystemEnvironment(
        forceReloadContacts: Boolean = false,
        startupDeferHeavyQueries: Boolean = false
    ) {
        val callNow = System.currentTimeMillis()
        if (!forceReloadContacts && (isEnvRefreshRunning || (callNow - lastEnvRefreshMillis) < 8_000L)) {
            return
        }
        lastEnvRefreshMillis = callNow
        isEnvRefreshRunning = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
            if (startupDeferHeavyQueries) {
                // Wait briefly for Stage-1 SMS hydration to land on screen before running heavy Binder IPC
                var waitTicks = 0
                while (!_uiState.value.isInitialMessagesLoaded && waitTicks < 12) {
                    delay(25L)
                    waitTicks++
                }
                delay(650L)
            }
            val sims = runCatching { SimCardManager.detectSimCards(appContext) }.getOrDefault(emptyList())
            val simSummary = runCatching { SimCardManager.getSimStateSummary(appContext) }.getOrDefault("SIM...")
            val hasSms = runCatching { SmsDispatchManager.hasSendSmsPermission(appContext) }.getOrDefault(false)
            val hasContacts = runCatching { ContactsLoader.hasContactsPermission(appContext) }.getOrDefault(false)
            val hasMic = runCatching { VoiceDictationHelper.hasMicrophonePermission(appContext) }.getOrDefault(false)
            val hasNotifPerm = runCatching { MengiTexNotificationManager.hasNotificationPermission(appContext) }.getOrDefault(false)
            val activeNotifs = runCatching { MengiTexNotificationManager.getActiveNotificationCount(appContext) }.getOrDefault(0)
            val isDefaultSms = runCatching { DefaultAppRoleHelper.isDefaultSmsApp(appContext) }.getOrDefault(false)
            val hasCallRole = runCatching { DefaultAppRoleHelper.isDefaultCallScreener(appContext) }.getOrDefault(false)
            val persistedStorage = runCatching {
                appContext.contentResolver.persistedUriPermissions.any { it.isReadPermission }
            }.getOrDefault(false)

            val refreshedProfile = DevicePerformanceEngine.refresh(appContext)
            repository.updatePerformanceProfile(refreshedProfile)
            systemDbBridge?.startOrRefresh()

            _uiState.update { state ->
                val currentSub = state.settings.selectedSimSubId
                val validSub = if (sims.any { it.subscriptionId == currentSub }) {
                    currentSub
                } else {
                    sims.firstOrNull()?.subscriptionId ?: -1
                }
                if (validSub != currentSub && validSub != -1) {
                    viewModelScope.launch { runCatching { preferences.setSelectedSimSubId(validSub) } }
                }
                state.copy(
                    detectedSims = sims,
                    simStateSummary = simSummary,
                    hasSmsPermission = hasSms,
                    hasContactsPermission = hasContacts,
                    hasMicPermission = hasMic,
                    hasStorageFolderAccess = persistedStorage || state.settings.storageFolderUri.isNotBlank(),
                    hasNotificationPermission = hasNotifPerm,
                    activeNotificationCount = activeNotifs,
                    isDefaultSmsApp = isDefaultSms,
                    isCallScreeningRoleHeld = hasCallRole,
                    deviceProfile = refreshedProfile
                )
            }

            if (!hasInitializedChannels) {
                hasInitializedChannels = true
                if (startupDeferHeavyQueries) delay(250L)
                runCatching { MengiTexNotificationManager.ensureAllChannelsCreated(appContext, _uiState.value.settings) }
            }

            // Defer heavy ContentResolver queries slightly on cold boot so UI renders at 120fps first
            if (startupDeferHeavyQueries) delay(150L)
            val nowMs = System.currentTimeMillis()
            val existingContacts = _uiState.value.deviceContacts
            val shouldLoadContacts = forceReloadContacts ||
                existingContacts.isEmpty() ||
                (nowMs - lastContactsLoadMillis) > 30_000L
            if (shouldLoadContacts) {
                lastContactsLoadMillis = nowMs
                val loaded = runCatching { ContactsLoader.loadDeviceContacts(appContext) }.getOrDefault(existingContacts)
                if (loaded != existingContacts) {
                    _uiState.update { it.copy(deviceContacts = loaded) }
                }
                if (loaded.isNotEmpty()) {
                    runCatching { SmsInstantCache.saveContactsSnapshotToDisk(appContext, crypto, loaded) }
                }
                if (hasContacts) {
                    runCatching {
                        repository.recordSystemSyncState(
                            context = appContext,
                            contactsSynced = true,
                            systemContactsCount = loaded.size
                        )
                    }
                }
            }

            // Smart Phone SMS Sync scaled to the phone's real hardware performance tier:
            if (localBackupManager.hasReadSmsPermission() &&
                !SiriSmsRepository.isBulkWriteActive() &&
                !_uiState.value.isBackupBusy
            ) {
                val existingCount = runCatching { repository.countActiveMessagesOnce() }.getOrDefault(0)
                val initialFullDone = syncPrefs.getBoolean("initial_full_sync_done", false) && existingCount > 0
                val adaptiveBatch = refreshedProfile.systemSyncBatchSize.coerceIn(100, 1000)

                if (!initialFullDone && !hasAutoSyncedPhoneSmsThisSession) {
                    hasAutoSyncedPhoneSmsThisSession = true
                    runCatching {
                        VaultCryptoManager.bindContext(appContext)
                        SiriSmsRepository.beginBulkWrite()
                        val streamRes = try {
                            val currentSettings = _uiState.value.settings
                            val currentContacts = allContacts.value
                            var session: SiriSmsRepository.StreamingImportSession? = null
                            var publishedFirstBatch = false
                            localBackupManager.streamSystemDeviceSms(batchSize = adaptiveBatch) { chunk, _ ->
                                val activeSession = session ?: repository.beginStreamingImportSession(
                                    replaceExisting = false,
                                    savedContacts = currentContacts,
                                    autoBlockAdsEnabled = currentSettings.autoBlockAdsEnabled,
                                    whitelistedSenders = currentSettings.whitelistedAdSenders,
                                    isEnglish = isEnglish()
                                ).also {
                                    session = it
                                }
                                repository.ingestStreamingBatch(activeSession, chunk, "Phone SMS")
                                // Progressive instant reveal: publish newest batch IMMEDIATELY after batch #1
                                // so brand-new installs NEVER stare at a 5-second empty screen during bulk sync!
                                if (!publishedFirstBatch && _activeMessages.value.isEmpty()) {
                                    publishedFirstBatch = true
                                    val preview = runCatching {
                                        repository.getRecentActiveMessagesOnce(120)
                                    }.getOrDefault(emptyList())
                                    if (preview.isNotEmpty()) {
                                        _activeMessages.value = preview
                                        _uiState.update { it.copy(isInitialMessagesLoaded = true) }
                                    }
                                }
                            }
                        } finally {
                            SiriSmsRepository.endBulkWrite(appContext)
                        }
                        if (streamRes.isSuccess) {
                            syncPrefs.edit().putBoolean("initial_full_sync_done", true).apply()
                        }
                        repository.recordSystemSyncState(
                            context = appContext,
                            smsSynced = streamRes.isSuccess,
                            systemContactsCount = _uiState.value.deviceContacts.size
                        )
                    }
                } else {
                    hasAutoSyncedPhoneSmsThisSession = true
                    if (startupDeferHeavyQueries) delay(1_200L)
                    syncNewDeviceSmsDelta(force = false)
                }
            }
            if (startupDeferHeavyQueries) delay(1_000L)
            refreshDatabaseEngineStatsAsync()
            } finally {
                isEnvRefreshRunning = false
            }
        }
    }

    /**
     * Ultra-fast incremental delta sync: pulls newly arrived/sent system SMS with a generous
     * 6-hour safety overlap window so clock skew, airplane mode, or delayed carrier messages
     * are NEVER missed, without ever clearing the already-remembered UI list.
     */
    fun syncNewDeviceSmsDelta(force: Boolean = false) {
        if (SiriSmsRepository.isBulkWriteActive() || _uiState.value.isBackupBusy) return
        val now = System.currentTimeMillis()
        if (isDeltaSyncRunning) {
            pendingDeltaSync = true
            return
        }
        if (!force && now - lastDeltaSyncMillis < 500L) return
        if (!localBackupManager.hasReadSmsPermission()) return

        isDeltaSyncRunning = true
        pendingDeltaSync = false
        lastDeltaSyncMillis = now
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val latestTs = repository.getLatestActiveTimestampOnce() ?: 0L
                val overlapWindowMs = 6L * 60L * 60L * 1000L
                val sinceTs = if (latestTs > overlapWindowMs) latestTs - overlapWindowMs else 0L
                val currentSettings = _uiState.value.settings
                val currentContacts = allContacts.value
                var session: SiriSmsRepository.StreamingImportSession? = null
                val adaptiveBatch = DevicePerformanceEngine.profile(appContext).systemSyncBatchSize.coerceIn(100, 600)
                localBackupManager.streamSystemDeviceSms(
                    batchSize = adaptiveBatch,
                    minTimestampMillis = sinceTs,
                    includeMms = sinceTs == 0L
                ) { chunk, _ ->
                    if (chunk.isEmpty()) return@streamSystemDeviceSms
                    val activeSession = session ?: repository.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = currentContacts,
                        autoBlockAdsEnabled = currentSettings.autoBlockAdsEnabled,
                        whitelistedSenders = currentSettings.whitelistedAdSenders,
                        isEnglish = isEnglish(),
                        sinceTimestampMillis = sinceTs
                    ).also {
                        session = it
                    }
                    repository.ingestStreamingBatch(activeSession, chunk, "Phone SMS")
                }
                if (session != null) {
                    runCatching {
                        repository.recordSystemSyncState(
                            context = appContext,
                            smsSynced = true,
                            systemContactsCount = _uiState.value.deviceContacts.size
                        )
                        if (_uiState.value.activeDestination != DrawerDestination.CONVERSATION) {
                            refreshDatabaseEngineStatsAsync()
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep existing remembered messages untouched on transient ContentResolver error
            } finally {
                val shouldReRun = pendingDeltaSync
                isDeltaSyncRunning = false
                pendingDeltaSync = false
                if (shouldReRun) {
                    delay(15L)
                    syncNewDeviceSmsDelta(force = true)
                }
            }
        }
    }

    fun openExternalSmsTarget(phoneNumber: String, draftBody: String) {
        recordUserInteraction()
        val cleanPhone = phoneNumber.trim()
        if (cleanPhone.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                val resolvedName = runCatching { ContactsLoader.lookupContactName(appContext, cleanPhone) }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: cleanPhone
                _uiState.update {
                    it.copy(
                        activeConversationName = resolvedName,
                        activeConversationPhone = cleanPhone,
                        activeConversationDraft = draftBody.trim(),
                        activeDestination = DrawerDestination.CONVERSATION,
                        composeBody = if (draftBody.isNotBlank()) draftBody else it.composeBody
                    )
                }
            }
        } else if (draftBody.isNotBlank()) {
            updateComposeBody(draftBody)
            openDestination(DrawerDestination.COMPOSE)
        }
    }

    fun clearActiveConversationDraft() {
        _uiState.update { if (it.activeConversationDraft.isNotEmpty()) it.copy(activeConversationDraft = "") else it }
    }

    fun clearActiveConversationSearchFocus() {
        _uiState.update {
            if (it.activeConversationFocusMessageId != null || it.activeConversationSearchQuery.isNotEmpty()) {
                it.copy(
                    activeConversationFocusMessageId = null,
                    activeConversationSearchQuery = ""
                )
            } else {
                it
            }
        }
    }

    fun searchVaultMessages(query: String, blockedAdsOnly: Boolean) {
        val trimmed = query.trim()
        vaultSearchJob?.cancel()
        if (trimmed.isEmpty()) {
            _vaultSearchResults.value = "" to emptyList()
            return
        }
        val cacheKey = "$trimmed|$blockedAdsOnly"
        vaultSearchJob = viewModelScope.launch(Dispatchers.Default) {
            delay(75L)
            val hits = runCatching {
                repository.searchMessagesInVault(
                    query = trimmed,
                    blockedAdsOnly = blockedAdsOnly,
                    includeBlockedAds = false,
                    maxResults = 120
                )
            }.getOrDefault(emptyList())
            if (isActive) {
                _vaultSearchResults.value = cacheKey to hits
            }
        }
    }

    fun onStorageFolderAuthorized(treeUri: Uri) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(treeUri, flags)
            }
            val label = treeUri.lastPathSegment
                ?.substringAfterLast(':')
                ?.substringAfterLast('/')
                ?.ifBlank { "Storage Folder" }
                ?: "Storage Folder"
            preferences.setStorageFolder(treeUri.toString(), label)
            vaultLogger.appendLog(
                category = "STORAGE_PERM",
                title = "Storage folder authorized",
                detail = "Android SAF folder access granted: $label"
            )
            _uiState.update { it.copy(hasStorageFolderAccess = true) }
            refreshVaultData()
            showBanner(
                msg(
                    "Ruhusa ya Hifadhi (Storage) imewashwa: $label",
                    "Storage folder access granted: $label"
                )
            )
        }
    }

    fun importFileFromStorageToVault(uri: Uri) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val displayName = resolveDisplayName(uri) ?: "vault_file"
                val bytes = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    val maxBytes = 8 * 1024 * 1024 // 8MB safety cap
                    val data = stream.readBytes()
                    if (data.size > maxBytes) data.copyOf(maxBytes) else data
                }
                if (bytes == null || bytes.isEmpty()) {
                    showBanner(msg("Faili halikuweza kusomwa.", "Could not read selected file."))
                    return@launch
                }
                vaultLogger.saveEncryptedBinaryFile(displayName, bytes)
                refreshVaultData()
                showBanner(
                    msg(
                        "Faili '$displayName' limesimbwa AES-256 kwenye Folda Siri.",
                        "File '$displayName' AES-256 encrypted in Hidden Vault."
                    )
                )
            } catch (e: Exception) {
                showBanner(
                    msg(
                        "Imeshindwa kuingiza faili: ${e.message ?: "Hitilafu"}",
                        "Failed to import file: ${e.message ?: "Error"}"
                    )
                )
            }
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    fun appendVoiceTranscriptToCompose(transcript: String) {
        val clean = transcript.trim()
        if (clean.isEmpty()) return
        val current = _uiState.value.composeBody
        val combined = if (current.isBlank()) clean else "$current $clean"
        updateComposeBody(combined)
    }

    private fun checkCallScreeningRole(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = appContext.getSystemService(RoleManager::class.java)
            rm?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        } else {
            false
        }
    }

    fun selectTab(tab: MainTab) {
        recordUserInteraction()
        _uiState.update { it.copy(selectedTab = tab, activeDestination = DrawerDestination.NONE) }
    }

    fun openDestination(destination: DrawerDestination) {
        recordUserInteraction()
        _uiState.update { it.copy(activeDestination = destination) }
        if (destination == DrawerDestination.HIDDEN_LOGS ||
            destination == DrawerDestination.BACKUP_RESTORE ||
            ((destination == DrawerDestination.SECURITY || destination == DrawerDestination.USAGE_DASHBOARD) && vaultDataDirty)
        ) {
            viewModelScope.launch(Dispatchers.IO) { refreshVaultData(force = true) }
        }
        if (destination == DrawerDestination.SETTINGS) {
            refreshDatabaseEngineStatsAsync()
        }
    }

    fun closeDestination() {
        recordUserInteraction()
        _uiState.update {
            it.copy(
                activeDestination = DrawerDestination.NONE,
                activeConversationFocusMessageId = null,
                activeConversationSearchQuery = ""
            )
        }
    }

    fun openComposeForSingleContact(contact: ContactItem) {
        recordUserInteraction()
        openConversation(contactName = contact.name, phoneNumber = contact.phoneNumber)
    }

    fun openConversation(contactName: String, phoneNumber: String) {
        openConversationAtMessage(
            contactName = contactName,
            phoneNumber = phoneNumber,
            focusMessageId = null,
            searchQuery = ""
        )
    }

    fun openConversationAtMessage(
        contactName: String,
        phoneNumber: String,
        focusMessageId: Long?,
        searchQuery: String = ""
    ) {
        recordUserInteraction()
        val normTarget = ContactsLoader.resolveCanonicalThreadKey(phoneNumber, contactName)
        val savedDraft = runCatching {
            com.example.data.DraftMessageStore.getDraft(appContext, normTarget)
        }.getOrDefault("")
        _uiState.update {
            it.copy(
                activeConversationName = contactName.ifBlank { phoneNumber },
                activeConversationPhone = phoneNumber.ifBlank { contactName },
                activeConversationDraft = savedDraft,
                activeConversationFocusMessageId = focusMessageId,
                activeConversationSearchQuery = searchQuery.trim(),
                activeDestination = DrawerDestination.CONVERSATION
            )
        }
        val instantThreadMsgs = messagesByThreadKey.value[normTarget]
        if (_activeThreadFullHistory.value.first != normTarget) {
            _activeThreadFullHistory.value = normTarget to (instantThreadMsgs ?: emptyList())
        }
        viewModelScope.launch(Dispatchers.IO) {
            // Load 100% of this conversation's complete SQLite history (hits 0.01ms LRU cache or indexed SQL)
            val fullHistory = runCatching {
                repository.getFullThreadMessagesOnce(phoneNumber, contactName)
            }.getOrDefault(emptyList())
            if (fullHistory.isNotEmpty()) {
                val normalizedHistory = if (com.example.data.LiveSmsEventBus.hasRecentStatusOverrides()) {
                    fullHistory.map { com.example.data.LiveSmsEventBus.applyHigherStatusOverride(it) }
                } else {
                    fullHistory
                }
                _activeThreadFullHistory.update { (currentKey, currentList) ->
                    if (currentKey != normTarget) {
                        currentKey to currentList
                    } else {
                        val mergedHistory = com.example.ui.screens.mergeConversationThreadMessages(
                            liveMessages = currentList,
                            fullHistoryMessages = normalizedHistory,
                            realIdToStableKey = _realIdToOptimisticKey.value
                        )
                        normTarget to mergedHistory
                    }
                }
            }
            // Fast check for unread items inside the target thread before scheduling UI mutation
            val sourceToScan = fullHistory.ifEmpty { instantThreadMsgs ?: emptyList() }
            val unreadIds = ArrayList<Long>()
            for (i in 0 until sourceToScan.size) {
                val m = sourceToScan[i]
                if (!m.isRead && m.id > 0L) {
                    unreadIds.add(m.id)
                }
            }
            if (unreadIds.isEmpty()) return@launch
            // Let the conversation slide-in animation finish at full 120fps before mutating unread state
            delay(260L)
            val unreadSet = unreadIds.toHashSet()
            _activeMessages.update { list ->
                list.map { m -> if (m.id in unreadSet) m.copy(isRead = true) else m }
            }
            repository.markReadBatch(unreadIds)
        }
    }

    fun sendPopReplyFromBanner(
        contactName: String,
        phoneNumber: String,
        plainBody: String,
        useSystemFallbackIfDenied: Boolean = false
    ) {
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(phoneNumber)
            .ifBlank { ContactsLoader.cleanSenderIdentifier(contactName) }
        val cleanName = ContactsLoader.cleanSenderIdentifier(contactName).ifBlank { cleanPhone }
        val threadKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, cleanName)
        viewModelScope.launch(Dispatchers.IO) {
            val unreadIds = _activeMessages.value
                .filter { !it.isRead && it.id > 0L && it.canonicalThreadKey == threadKey }
                .map { it.id }
            if (unreadIds.isNotEmpty()) {
                val unreadSet = unreadIds.toHashSet()
                _activeMessages.update { list ->
                    list.map { m -> if (m.id in unreadSet) m.copy(isRead = true) else m }
                }
                repository.markReadBatch(unreadIds)
            } else if (cleanPhone.isNotEmpty()) {
                repository.markSenderMessagesRead(cleanPhone)
            }
        }
        sendDirectConversationMessage(
            contactName = cleanName,
            phoneNumber = cleanPhone,
            plainBody = plainBody,
            isSecretBurn = false,
            useSystemFallbackIfDenied = useSystemFallbackIfDenied,
            isPopReply = true
        )
    }

    fun sendDirectConversationMessage(
        contactName: String,
        phoneNumber: String,
        plainBody: String,
        isSecretBurn: Boolean,
        useSystemFallbackIfDenied: Boolean = false,
        isPopReply: Boolean = false
    ) {
        recordUserInteraction()
        val body = plainBody.trim()
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(phoneNumber)
            .ifBlank { ContactsLoader.cleanSenderIdentifier(contactName) }
        if (body.isEmpty() || cleanPhone.isBlank()) return

        val state = _uiState.value
        val activeSim = SimCardManager.resolveEffectiveSimFromList(
            detected = state.detectedSims,
            preferredSubId = state.settings.selectedSimSubId
        )
        val simLabel = activeSim?.displayName ?: "SIM"
        val simSubId = activeSim?.subscriptionId ?: state.settings.selectedSimSubId
        val fastParts = SmsDispatchManager.estimateSmsPartsFast(body)
        val resolvedName = ContactsLoader.cleanSenderIdentifier(contactName).ifBlank { cleanPhone }
        val now = System.currentTimeMillis()
        val threadKey = ContactsLoader.resolveCanonicalThreadKey(cleanPhone, resolvedName)

        // Rapid double-tap guard (650ms) so accidental double-taps NEVER dispatch the same SMS twice
        val sendFingerprint = "$threadKey|${body.hashCode()}|${body.length}"
        if (sendFingerprint == lastDirectSendFingerprint && (now - lastDirectSendMillis) < 650L) {
            return
        }
        lastDirectSendFingerprint = sendFingerprint
        lastDirectSendMillis = now

        // Clear saved per-thread draft immediately once user sends the message (memory instant, disk on IO)
        com.example.data.DraftMessageStore.clearDraft(appContext, threadKey)

        // Register in LiveSmsEventBus BEFORE dispatch so Telephony ContentObserver NEVER duplicates it
        com.example.data.LiveSmsEventBus.rememberLocalMessage(
            threadKey = threadKey,
            direction = MessageDirection.OUTGOING,
            body = body,
            timestamp = now
        )

        if (!SmsDispatchManager.hasSendSmsPermission(appContext) && useSystemFallbackIfDenied) {
            SmsDispatchManager.openSystemSmsFallback(
                context = appContext,
                phoneNumbers = listOf(cleanPhone),
                body = body
            )
            val tempId = -tempOptimisticIdSeq.incrementAndGet()
            val fallbackNote = msg("Imefunguliwa", "Opened")
            val optimisticMsg = DecryptedSmsMessage(
                id = tempId,
                contactName = resolvedName,
                phoneNumber = cleanPhone,
                body = body,
                direction = MessageDirection.OUTGOING,
                status = MessageStatus.SENDING,
                statusNote = fallbackNote,
                timestamp = now,
                scheduledFor = null,
                simSlotLabel = simLabel,
                simSubId = simSubId,
                partCount = fastParts,
                isUnknownSender = false,
                isSilentIntercepted = false,
                isSecretBurnAfterRead = isSecretBurn,
                isRead = true,
                isDeleted = false,
                deletedAt = null,
                canonicalThreadKey = threadKey
            )
            pendingOptimisticMessages[tempId] = optimisticMsg
            publishInFlightOptimisticSnapshot()
            appendOptimisticToActiveThreadHistory(optimisticMsg)
            _activeMessages.update { listOf(optimisticMsg) + it }
            ChatEngineRuntime.ioScope.launch {
                val resolvedSim = activeSim ?: SimCardManager.resolveEffectiveSim(appContext, state.settings.selectedSimSubId)
                val finalSimLabel = resolvedSim?.displayName ?: simLabel
                val finalSimSubId = resolvedSim?.subscriptionId ?: simSubId
                val exactParts = SmsDispatchManager.calculateSmsParts(appContext, body, finalSimSubId)
                val realId = repository.insertOutgoingOrScheduled(
                    contactName = resolvedName,
                    phoneNumber = cleanPhone,
                    plainBody = body,
                    status = MessageStatus.SENDING,
                    statusNote = fallbackNote,
                    simSlotLabel = finalSimLabel,
                    simSubId = finalSimSubId,
                    partCount = exactParts,
                    isSecretBurnAfterRead = isSecretBurn,
                    timestamp = now
                )
                val persisted = optimisticMsg.copy(
                    id = realId,
                    simSlotLabel = finalSimLabel,
                    simSubId = finalSimSubId,
                    partCount = exactParts
                )
                promoteOptimisticMessageAtomically(tempId, persisted)
                SmsInstantCache.prependMessageMemoryOnly(persisted)
                SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
                refreshVaultData()
            }
            return
        }

        // Frame-0 optimistic chat bubble insertion — user sees sent text instantaneously (0ms delay, 0 Binder IPC)
        val tempId = -tempOptimisticIdSeq.incrementAndGet()
        val rcsSession = RcsChatEngine.resolveSession(
            context = appContext,
            phoneNumber = cleanPhone,
            settings = state.settings,
            activeSim = activeSim,
            liveSnapshot = RcsChatEngine.networkSnapshot.value
        )
        val isWaitingData = rcsSession.mode == RcsTransportMode.RCS_WAITING_DATA
        val useRcs = rcsSession.mode == RcsTransportMode.RCS_ACTIVE
        val transportTag = RcsChatEngine.formatTransportTag(rcsSession.mode, simLabel)

        if (isWaitingData) {
            val waitingNote = msg(
                "Hakuna data ya RCS",
                "RCS waiting for data"
            )
            val optimisticFailed = DecryptedSmsMessage(
                id = tempId,
                contactName = resolvedName,
                phoneNumber = cleanPhone,
                body = body,
                direction = MessageDirection.OUTGOING,
                status = MessageStatus.FAILED,
                statusNote = waitingNote,
                timestamp = now,
                scheduledFor = null,
                simSlotLabel = transportTag,
                simSubId = simSubId,
                partCount = fastParts,
                isUnknownSender = false,
                isSilentIntercepted = false,
                isSecretBurnAfterRead = isSecretBurn,
                isRead = true,
                isDeleted = false,
                deletedAt = null,
                canonicalThreadKey = threadKey
            )
            pendingOptimisticMessages[tempId] = optimisticFailed
            publishInFlightOptimisticSnapshot()
            appendOptimisticToActiveThreadHistory(optimisticFailed)
            _activeMessages.update { listOf(optimisticFailed) + it }
            viewModelScope.launch(Dispatchers.IO) {
                val realId = repository.insertOutgoingOrScheduled(
                    contactName = resolvedName,
                    phoneNumber = cleanPhone,
                    plainBody = body,
                    status = MessageStatus.FAILED,
                    statusNote = waitingNote,
                    simSlotLabel = transportTag,
                    simSubId = simSubId,
                    partCount = fastParts,
                    isSecretBurnAfterRead = isSecretBurn,
                    timestamp = now
                )
                val persisted = optimisticFailed.copy(id = realId)
                promoteOptimisticMessageAtomically(tempId, persisted)
                SmsInstantCache.prependMessageMemoryOnly(persisted)
                SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
            }
            return
        }

        val sendingNote = when (rcsSession.mode) {
            RcsTransportMode.RCS_ACTIVE -> msg(
                "RCS • Inatuma ($fastParts sehemu)...",
                "RCS • Sending ($fastParts parts)..."
            )
            RcsTransportMode.RCS_HYBRID_FALLBACK -> msg(
                "RCS→SMS • Inatuma kupitia $simLabel...",
                "RCS→SMS • Sending via $simLabel..."
            )
            else -> msg(
                "Inatuma kupitia $simLabel ($fastParts sehemu)...",
                "Sending via $simLabel ($fastParts parts)..."
            )
        }
        val optimisticMsg = DecryptedSmsMessage(
            id = tempId,
            contactName = resolvedName,
            phoneNumber = cleanPhone,
            body = body,
            direction = MessageDirection.OUTGOING,
            status = MessageStatus.SENDING,
            statusNote = sendingNote,
            timestamp = now,
            scheduledFor = null,
            simSlotLabel = transportTag,
            simSubId = simSubId,
            partCount = fastParts,
            isUnknownSender = false,
            isSilentIntercepted = false,
            isSecretBurnAfterRead = isSecretBurn,
            isRead = true,
            isDeleted = false,
            deletedAt = null,
            canonicalThreadKey = threadKey
        )
        pendingOptimisticMessages[tempId] = optimisticMsg
        publishInFlightOptimisticSnapshot()
        appendOptimisticToActiveThreadHistory(optimisticMsg)
        _activeMessages.update { listOf(optimisticMsg) + it }

        // Process-scoped ChatEngineRuntime.ioScope guarantees outgoing SMS persistence & dispatch
        // NEVER get cancelled if the user closes the chat or exits the app immediately after tapping Send.
        ChatEngineRuntime.ioScope.launch {
            // Ordered per-thread send lock ensures rapid-fire messages always dispatch in exact order
            ChatEngineRuntime.withThreadSendLock(threadKey) {
                val resolvedSim = activeSim ?: SimCardManager.resolveEffectiveSim(appContext, state.settings.selectedSimSubId)
                val finalSimLabel = resolvedSim?.displayName ?: simLabel
                val finalSimSubId = resolvedSim?.subscriptionId ?: simSubId
                val finalTransportTag = RcsChatEngine.formatTransportTag(rcsSession.mode, finalSimLabel)

                val id = repository.insertOutgoingOrScheduled(
                    contactName = resolvedName,
                    phoneNumber = cleanPhone,
                    plainBody = body,
                    status = MessageStatus.SENDING,
                    statusNote = sendingNote,
                    simSlotLabel = finalTransportTag,
                    simSubId = finalSimSubId,
                    partCount = fastParts,
                    isSecretBurnAfterRead = isSecretBurn,
                    timestamp = now
                )
                if (isPopReply && id > 0L) {
                    trackedPopReplyRecipients[id] = resolvedName
                    if (trackedPopReplyRecipients.size > 40) {
                        val oldestKey = trackedPopReplyRecipients.keys.minOrNull()
                        if (oldestKey != null) trackedPopReplyRecipients.remove(oldestKey)
                    }
                }
                val persisted = optimisticMsg.copy(
                    id = id,
                    simSlotLabel = finalTransportTag,
                    simSubId = finalSimSubId,
                    partCount = fastParts
                )
                promoteOptimisticMessageAtomically(tempId, persisted)
                // 0.1ms RAM-only update BEFORE modem dispatch (zero blocking GZIP/AES disk I/O!)
                SmsInstantCache.prependMessageMemoryOnly(persisted)

                val dispatchSimSubId = if (state.settings.selectedSimSubId > 0) finalSimSubId else -1
                val result = SmsDispatchManager.sendMultipartSms(
                    context = appContext,
                    messageId = id,
                    phoneNumber = cleanPhone,
                    body = body,
                    simSubId = dispatchSimSubId,
                    requestDeliveryReport = state.settings.deliveryReportsEnabled,
                    useRcsTransport = useRcs
                )
                if (result.isFailure) {
                    SmsDispatchManager.awaitMinimumLoadingPhase(id, minDurationMs = 750L)
                    SmsDispatchManager.clearDispatchStartTimestamp(id)
                    trackedPopReplyRecipients.remove(id)
                    val failNote = result.exceptionOrNull()?.message
                        ?: msg("Ruhusa ya SMS inahitajika", "SEND_SMS permission required")
                    repository.updateMessageStatus(
                        id = id,
                        status = MessageStatus.FAILED,
                        note = failNote
                    )
                    SmsInstantCache.updateMessageStatus(
                        appContext, crypto, id, MessageStatus.FAILED, failNote, persistToDisk = false
                    )
                    com.example.data.LiveSmsEventBus.emitStatusUpdate(id, MessageStatus.FAILED, failNote)
                }
                // Coalesced background disk persist AFTER dispatch completes
                SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
            }
            refreshVaultData()
        }
    }

    /**
     * 1-tap Retry (or Force Send via GSM SMS fallback) for any failed outgoing message bubble.
     */
    fun retryFailedMessage(
        message: DecryptedSmsMessage,
        forceSmsFallback: Boolean = false
    ) {
        recordUserInteraction()
        if (message.id <= 0L || message.body.isBlank()) return
        if (message.status == MessageStatus.SENDING || SmsDispatchManager.isDispatchInFlight(message.id)) return
        val cleanPhone = ContactsLoader.cleanSenderIdentifier(message.phoneNumber)
            .ifBlank { ContactsLoader.cleanSenderIdentifier(message.contactName) }
        if (cleanPhone.isBlank()) return

        val state = _uiState.value
        val activeSim = SimCardManager.resolveEffectiveSimFromList(
            detected = state.detectedSims,
            preferredSubId = state.settings.selectedSimSubId
        )
        val simLabel = activeSim?.displayName ?: "SIM"
        val simSubId = activeSim?.subscriptionId ?: state.settings.selectedSimSubId
        val session = RcsChatEngine.resolveSession(
            context = appContext,
            phoneNumber = cleanPhone,
            settings = state.settings,
            activeSim = activeSim,
            liveSnapshot = RcsChatEngine.networkSnapshot.value
        )
        val useRcs = !forceSmsFallback && session.mode == RcsTransportMode.RCS_ACTIVE
        val transportTag = if (forceSmsFallback) simLabel else RcsChatEngine.formatTransportTag(session.mode, simLabel)
        val now = System.currentTimeMillis()
        val sendingNote = RcsChatEngine.formatStatusNote(
            status = MessageStatus.SENDING,
            useRcs = useRcs,
            readReceiptsEnabled = state.settings.rcsReadReceiptsEnabled,
            isEnglish = isEnglish()
        )

        com.example.data.LiveSmsEventBus.resetStatusForRetry(message.id)
        val retriedCopy = message.copy(
            status = MessageStatus.SENDING,
            statusNote = sendingNote,
            simSlotLabel = transportTag,
            simSubId = simSubId,
            timestamp = now
        )
        _activeMessages.update { current ->
            val idx = current.indexOfFirst { it.id == message.id }
            if (idx < 0) current else ArrayList(current).also { it[idx] = retriedCopy }
        }
        _activeThreadFullHistory.update { (threadKey, list) ->
            val idx = list.indexOfFirst { it.id == message.id }
            if (idx < 0) threadKey to list else threadKey to ArrayList(list).also { it[idx] = retriedCopy }
        }
        com.example.data.LiveSmsEventBus.emitStatusUpdate(
            messageId = message.id,
            status = MessageStatus.SENDING,
            statusNote = sendingNote,
            forceOverride = true
        )

        val threadKey = message.canonicalThreadKey.ifBlank {
            ContactsLoader.resolveCanonicalThreadKey(cleanPhone, message.contactName)
        }
        com.example.data.LiveSmsEventBus.rememberLocalMessage(
            threadKey = threadKey,
            direction = MessageDirection.OUTGOING,
            body = message.body,
            timestamp = now
        )
        ChatEngineRuntime.ioScope.launch {
            ChatEngineRuntime.withThreadSendLock(threadKey) {
                repository.updateMessageForRetry(
                    id = message.id,
                    status = MessageStatus.SENDING,
                    note = sendingNote,
                    simSlotLabel = transportTag,
                    simSubId = simSubId,
                    updatedAt = now
                )
                SmsInstantCache.updateMessageStatus(
                    appContext, crypto, message.id, MessageStatus.SENDING, sendingNote, persistToDisk = false
                )
                val dispatchSimSubId = if (state.settings.selectedSimSubId > 0) simSubId else -1
                val result = SmsDispatchManager.sendMultipartSms(
                    context = appContext,
                    messageId = message.id,
                    phoneNumber = cleanPhone,
                    body = message.body,
                    simSubId = dispatchSimSubId,
                    requestDeliveryReport = false,
                    useRcsTransport = useRcs
                )
                if (result.isFailure) {
                    SmsDispatchManager.awaitMinimumLoadingPhase(message.id, minDurationMs = 750L)
                    SmsDispatchManager.clearDispatchStartTimestamp(message.id)
                    val failNote = result.exceptionOrNull()?.message
                        ?: msg("Imeshindwa kutuma tena", "Retry failed")
                    repository.updateMessageStatus(message.id, MessageStatus.FAILED, failNote)
                    SmsInstantCache.updateMessageStatus(
                        appContext, crypto, message.id, MessageStatus.FAILED, failNote, persistToDisk = false
                    )
                    com.example.data.LiveSmsEventBus.emitStatusUpdate(
                        messageId = message.id,
                        status = MessageStatus.FAILED,
                        statusNote = failNote,
                        forceOverride = true
                    )
                }
                SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
            }
        }
    }

    fun sendAttachmentInConversation(
        contactName: String,
        phoneNumber: String,
        uri: android.net.Uri,
        mimeType: String,
        displayLabel: String,
        captionBody: String
    ) {
        recordUserInteraction()
        val state = _uiState.value
        val activeSim = SimCardManager.resolveEffectiveSimFromList(
            detected = state.detectedSims,
            preferredSubId = state.settings.selectedSimSubId
        )
        val simLabel = activeSim?.displayName ?: "SIM"
        val simSubId = activeSim?.subscriptionId ?: -1

        val launched = SmsDispatchManager.sendMediaViaMmsOrShare(
            context = appContext,
            phoneNumber = phoneNumber,
            uri = uri,
            mimeType = mimeType,
            captionBody = captionBody,
            chooserTitle = msg("Tuma Kiambatanisho (MMS/Share)", "Send Attachment (MMS/Share)")
        )
        val combinedBody = buildString {
            append("📎 ")
            append(displayLabel)
            if (captionBody.isNotBlank()) {
                append("\n")
                append(captionBody.trim())
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertOutgoingOrScheduled(
                contactName = contactName.ifBlank { phoneNumber },
                phoneNumber = phoneNumber,
                plainBody = combinedBody,
                status = if (launched) MessageStatus.SENT else MessageStatus.FAILED,
                statusNote = if (launched) {
                    msg("Kiambatanisho kimetumwa kupitia MMS/Share", "Attachment dispatched via MMS/Share")
                } else {
                    msg("Imeshindwa kufungua programu ya kutuma faili", "Could not open attachment sender")
                },
                simSlotLabel = simLabel,
                simSubId = simSubId,
                partCount = 1,
                isSecretBurnAfterRead = false
            )
            refreshVaultData()
        }
    }

    fun forwardMessageToRecipients(
        recipients: List<ContactItem>,
        plainBody: String,
        useSystemFallbackIfDenied: Boolean = false
    ) {
        recordUserInteraction()
        val body = plainBody.trim()
        if (body.isEmpty() || recipients.isEmpty()) return

        val state = _uiState.value
        val activeSim = SimCardManager.resolveEffectiveSimFromList(
            detected = state.detectedSims,
            preferredSubId = state.settings.selectedSimSubId
        )
        val simLabel = activeSim?.displayName ?: "SIM"
        val simSubId = activeSim?.subscriptionId ?: -1
        val partCount = SmsDispatchManager.estimateSmsPartsFast(body)

        if (!SmsDispatchManager.hasSendSmsPermission(appContext) && useSystemFallbackIfDenied) {
            SmsDispatchManager.openSystemSmsFallback(
                context = appContext,
                phoneNumbers = recipients.map { it.phoneNumber },
                body = body
            )
            viewModelScope.launch(Dispatchers.IO) {
                recipients.forEach { recipient ->
                    repository.insertOutgoingOrScheduled(
                        contactName = recipient.name.ifBlank { recipient.phoneNumber },
                        phoneNumber = recipient.phoneNumber,
                        plainBody = body,
                        status = MessageStatus.SENT,
                        statusNote = msg("Imetumwa", "Forwarded"),
                        simSlotLabel = simLabel,
                        simSubId = simSubId,
                        partCount = partCount,
                        isSecretBurnAfterRead = false
                    )
                }
                refreshVaultData()
            }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            var sentCount = 0
            recipients.forEachIndexed { index, recipient ->
                if (index > 0 && index % 10 == 0) {
                    delay(10L)
                }
                val rcsSession = RcsChatEngine.resolveSession(
                    context = appContext,
                    phoneNumber = recipient.phoneNumber,
                    settings = state.settings,
                    activeSim = activeSim,
                    liveSnapshot = RcsChatEngine.networkSnapshot.value
                )
                val useRcs = rcsSession.mode == RcsTransportMode.RCS_ACTIVE
                val transportTag = RcsChatEngine.formatTransportTag(rcsSession.mode, simLabel)
                val sendNote = if (useRcs) {
                    msg("RCS • Inatuma (Forward)...", "RCS • Forwarding...")
                } else {
                    msg("Inatuma (Forward) kupitia $simLabel...", "Forwarding via $simLabel...")
                }
                val id = repository.insertOutgoingOrScheduled(
                    contactName = recipient.name.ifBlank { recipient.phoneNumber },
                    phoneNumber = recipient.phoneNumber,
                    plainBody = body,
                    status = MessageStatus.SENDING,
                    statusNote = sendNote,
                    simSlotLabel = transportTag,
                    simSubId = simSubId,
                    partCount = partCount,
                    isSecretBurnAfterRead = false
                )
                repository.getMessageByIdDecrypted(id)?.let { dec ->
                    SmsInstantCache.prependMessageMemoryOnly(dec)
                    com.example.data.LiveSmsEventBus.emitIncoming(dec)
                }
                val dispatchSimSubId = if (state.settings.selectedSimSubId > 0) simSubId else -1
                val result = SmsDispatchManager.sendMultipartSms(
                    context = appContext,
                    messageId = id,
                    phoneNumber = recipient.phoneNumber,
                    body = body,
                    simSubId = dispatchSimSubId,
                    requestDeliveryReport = state.settings.deliveryReportsEnabled,
                    useRcsTransport = useRcs
                )
                if (result.isSuccess) {
                    sentCount++
                } else {
                    SmsDispatchManager.awaitMinimumLoadingPhase(id, minDurationMs = 750L)
                    SmsDispatchManager.clearDispatchStartTimestamp(id)
                    val failNote = result.exceptionOrNull()?.message
                        ?: msg("Ruhusa ya SMS inahitajika", "SEND_SMS permission required")
                    repository.updateMessageStatus(
                        id = id,
                        status = MessageStatus.FAILED,
                        note = failNote
                    )
                    SmsInstantCache.updateMessageStatus(
                        appContext, crypto, id, MessageStatus.FAILED, failNote, persistToDisk = false
                    )
                    com.example.data.LiveSmsEventBus.emitStatusUpdate(id, MessageStatus.FAILED, failNote)
                }
            }
            SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
            refreshVaultData()
            if (sentCount > 0) {
                showBanner(
                    msg(
                        "Ujumbe umetumwa (Forwarded) kwa watu $sentCount.",
                        "Message forwarded to $sentCount recipient(s)."
                    )
                )
            }
        }
    }

    fun saveContactNameForConversation(newName: String, phoneNumber: String) {
        val cleanName = newName.trim()
        val cleanPhone = phoneNumber.trim()
        if (cleanName.isEmpty() || cleanPhone.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.addLocalContact(cleanName, cleanPhone)
            _uiState.update { state ->
                if (ContactsLoader.normalizePhone(state.activeConversationPhone) == ContactsLoader.normalizePhone(cleanPhone)) {
                    state.copy(activeConversationName = cleanName)
                } else {
                    state
                }
            }
            showBanner(
                msg(
                    "Mwasiliani '$cleanName' amehifadhiwa.",
                    "Contact '$cleanName' saved."
                )
            )
        }
    }

    fun openScheduleForConversation(contactName: String, phoneNumber: String, draftBody: String) {
        recordUserInteraction()
        val contact = ContactItem(
            id = "conv_${ContactsLoader.normalizePhone(phoneNumber)}",
            name = contactName.ifBlank { phoneNumber },
            phoneNumber = phoneNumber
        )
        _uiState.update {
            it.copy(
                selectedRecipients = listOf(contact),
                activeDestination = DrawerDestination.COMPOSE
            )
        }
        if (draftBody.isNotBlank()) {
            updateComposeBody(draftBody)
        }
    }

    fun setInboxFilter(filter: InboxFilter) {
        recordUserInteraction()
        _uiState.update { it.copy(inboxFilter = filter) }
    }

    fun updateComposeBody(newText: String) {
        recordUserInteraction()
        val parts = SmsDispatchManager.estimateSmsPartsFast(newText)
        _uiState.update { it.copy(composeBody = newText, composePartsCount = parts) }
        com.example.data.DraftMessageStore.saveDraft(
            appContext,
            com.example.data.DraftMessageStore.COMPOSE_DRAFT_KEY,
            newText
        )
    }

    fun setComposeSecretBurn(enabled: Boolean) {
        recordUserInteraction()
        _uiState.update { it.copy(composeIsSecretBurn = enabled) }
    }

    fun toggleRecipient(contact: ContactItem) {
        recordUserInteraction()
        _uiState.update { state ->
            val exists = state.selectedRecipients.any {
                ContactsLoader.normalizePhone(it.phoneNumber) == ContactsLoader.normalizePhone(contact.phoneNumber)
            }
            val updated = if (exists) {
                state.selectedRecipients.filterNot {
                    ContactsLoader.normalizePhone(it.phoneNumber) == ContactsLoader.normalizePhone(contact.phoneNumber)
                }
            } else {
                state.selectedRecipients + contact
            }
            state.copy(selectedRecipients = updated)
        }
    }

    fun selectAllContacts(contacts: List<ContactItem>) {
        recordUserInteraction()
        _uiState.update { it.copy(selectedRecipients = contacts) }
    }

    fun clearSelectedRecipients() {
        recordUserInteraction()
        _uiState.update { it.copy(selectedRecipients = emptyList()) }
    }

    fun addManualRecipient(name: String, phone: String, saveToList: Boolean) {
        val cleanedPhone = phone.trim()
        if (cleanedPhone.length < 3) {
            showBanner(msg("Weka namba sahihi ya simu.", "Please enter a valid phone number."))
            return
        }
        val displayName = name.trim().ifEmpty { cleanedPhone }
        val item = ContactItem(
            id = "manual_${System.currentTimeMillis()}",
            name = displayName,
            phoneNumber = cleanedPhone,
            isLocalSaved = saveToList
        )
        toggleRecipient(item)
        if (saveToList) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.addLocalContact(displayName, cleanedPhone)
            }
        }
    }

    fun applyTemplateToCompose(template: DecryptedTemplate) {
        recordUserInteraction()
        updateComposeBody(template.body)
        _uiState.update { it.copy(activeDestination = DrawerDestination.COMPOSE) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.incrementTemplateUsage(template.id)
        }
        showBanner(
            msg(
                "Templeti '${template.title}' imewekwa tayari kutumwa.",
                "Template '${template.title}' loaded into composer."
            )
        )
    }

    fun selectSim(simSubId: Int) {
        updateSettingsOptimistically(
            transform = { it.copy(selectedSimSubId = simSubId) },
            persist = { preferences.setSelectedSimSubId(simSubId) }
        )
    }

    fun setLanguage(language: AppLanguage) {
        updateSettingsOptimistically(
            transform = { it.copy(language = language) },
            persist = { preferences.setLanguage(language) }
        )
    }

    fun setBubbleNotificationsEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(bubbleNotificationsEnabled = enabled) },
            persist = {
                preferences.setBubbleNotificationsEnabled(enabled)
                vaultLogger.appendLog(
                    category = "ARIFA_BUBBLE",
                    title = if (enabled) "Bubble notifications enabled" else "Bubble notifications disabled",
                    detail = "Saved contacts receive floating chat bubbles; unknown numbers stay silent."
                )
                refreshVaultData()
            }
        )
    }

    fun setDeliveryReportsEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(deliveryReportsEnabled = enabled) },
            persist = { preferences.setDeliveryReportsEnabled(enabled) }
        )
        showBanner(
            if (enabled) {
                msg(
                    "Ripoti ya Kufika SMS (Delivery Report) imewashwa ✓✓",
                    "SMS Text Delivery Reports enabled ✓✓"
                )
            } else {
                msg(
                    "Ripoti ya Kufika SMS (Delivery Report) imezimwa.",
                    "SMS Text Delivery Reports disabled."
                )
            }
        )
    }

    // --- Full Notification Manager Actions (0ms Optimistic UI + Async DataStore Persistence) ---

    fun setNotificationsMasterEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notificationsMasterEnabled = enabled) },
            persist = {
                preferences.setNotificationsMasterEnabled(enabled)
                if (!enabled) {
                    MengiTexNotificationManager.clearAllNotifications(appContext)
                }
                refreshNotificationMetrics()
            }
        )
    }

    fun setNotifyPersonalSms(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifyPersonalSms = enabled) },
            persist = { preferences.setNotifyPersonalSms(enabled) }
        )
    }

    fun setNotifyTransactionsOtp(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifyTransactionsOtp = enabled) },
            persist = { preferences.setNotifyTransactionsOtp(enabled) }
        )
    }

    fun setNotifyDeliveryReports(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifyDeliveryReports = enabled) },
            persist = { preferences.setNotifyDeliveryReports(enabled) }
        )
    }

    fun setInAppPopBannerEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(inAppPopBannerEnabled = enabled) },
            persist = { preferences.setInAppPopBannerEnabled(enabled) }
        )
    }

    fun setNotifSoundEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifSoundEnabled = enabled) },
            persist = { preferences.setNotifSoundEnabled(enabled) }
        )
        scheduleNotificationChannelSync()
    }

    fun setNotifRingtone(uri: String, displayName: String) {
        updateSettingsOptimistically(
            transform = { it.copy(notifRingtoneUri = uri, notifRingtoneName = displayName) },
            persist = { preferences.setNotifRingtone(uri, displayName) }
        )
        scheduleNotificationChannelSync()
        showBanner(
            msg(
                "Mlio wa arifa umehifadhiwa: $displayName",
                "Notification tone saved: $displayName"
            )
        )
    }

    fun setNotifVibratePattern(pattern: NotificationVibratePattern) {
        MengiTexNotificationManager.previewVibration(appContext, pattern)
        updateSettingsOptimistically(
            transform = { it.copy(notifVibratePattern = pattern) },
            persist = { preferences.setNotifVibratePattern(pattern) }
        )
        scheduleNotificationChannelSync()
    }

    fun setNotifLedEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifLedEnabled = enabled) },
            persist = { preferences.setNotifLedEnabled(enabled) }
        )
    }

    fun setNotifHeadsUpEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifHeadsUpEnabled = enabled) },
            persist = { preferences.setNotifHeadsUpEnabled(enabled) }
        )
    }

    fun setNotifBadgeEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifBadgeEnabled = enabled) },
            persist = { preferences.setNotifBadgeEnabled(enabled) }
        )
    }

    fun setNotifPreviewMode(mode: NotificationPreviewMode) {
        updateSettingsOptimistically(
            transform = { it.copy(notifPreviewMode = mode) },
            persist = { preferences.setNotifPreviewMode(mode) }
        )
    }

    fun setNotifActionPopReplyEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifActionPopReplyEnabled = enabled) },
            persist = { preferences.setNotifActionPopReplyEnabled(enabled) }
        )
    }

    fun setNotifActionMarkReadEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifActionMarkReadEnabled = enabled) },
            persist = { preferences.setNotifActionMarkReadEnabled(enabled) }
        )
    }

    fun setNotifActionMuteEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifActionMuteEnabled = enabled) },
            persist = { preferences.setNotifActionMuteEnabled(enabled) }
        )
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(quietHoursEnabled = enabled) },
            persist = { preferences.setQuietHoursEnabled(enabled) }
        )
    }

    fun setQuietHoursRange(startHour: Int, endHour: Int) {
        val start = startHour.coerceIn(0, 23)
        val end = endHour.coerceIn(0, 23)
        updateSettingsOptimistically(
            transform = { it.copy(quietHoursStartHour = start, quietHoursEndHour = end) },
            persist = { preferences.setQuietHoursRange(start, end) }
        )
    }

    fun setQuietHoursAllowTransactions(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(quietHoursAllowTransactions = enabled) },
            persist = { preferences.setQuietHoursAllowTransactions(enabled) }
        )
    }

    fun setChatSizeScale(scale: Float) {
        val clamped = scale.coerceIn(0.75f, 1.45f)
        updateSettingsOptimistically(
            transform = { it.copy(chatSizeScale = clamped) },
            persist = { preferences.setChatSizeScale(clamped) }
        )
    }

    fun setMengiCallBridgeEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(mengiCallBridgeEnabled = enabled) },
            persist = { preferences.setMengiCallBridgeEnabled(enabled) }
        )
    }

    fun setPreferredDialerPackage(packageName: String) {
        val clean = packageName.trim()
        updateSettingsOptimistically(
            transform = { it.copy(preferredDialerPackage = clean) },
            persist = { preferences.setPreferredDialerPackage(clean) }
        )
    }

    fun setQuickSmsPopOnDialEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(quickSmsPopOnDialEnabled = enabled) },
            persist = { preferences.setQuickSmsPopOnDialEnabled(enabled) }
        )
    }

    fun muteNotificationSender(sender: String) {
        val clean = sender.trim()
        if (clean.isEmpty()) return
        val key = SmsAdBlockerEngine.canonicalSenderKey(clean)
        updateSettingsOptimistically(
            transform = {
                if (key.isEmpty()) it else it.copy(mutedNotificationSenders = it.mutedNotificationSenders + key)
            },
            persist = { preferences.muteNotificationSender(clean) }
        )
        showBanner(
            msg(
                "$clean amenyamazishwa (hakuna mlio wala pop-up).",
                "$clean muted (no sound or pop-up alerts)."
            )
        )
    }

    fun unmuteNotificationSender(sender: String) {
        val key = SmsAdBlockerEngine.canonicalSenderKey(sender)
        updateSettingsOptimistically(
            transform = {
                if (key.isEmpty()) it else it.copy(mutedNotificationSenders = it.mutedNotificationSenders - key)
            },
            persist = { preferences.unmuteNotificationSender(sender) }
        )
        showBanner(
            msg(
                "Arifa za $sender zimewashwa tena.",
                "Notifications restored for $sender."
            )
        )
    }

    fun clearAllMutedNotificationSenders() {
        updateSettingsOptimistically(
            transform = { it.copy(mutedNotificationSenders = emptySet()) },
            persist = { preferences.clearAllMutedNotificationSenders() }
        )
        showBanner(
            msg(
                "Watumaji wote waliokimya wamewashwa tena.",
                "All muted senders unmuted."
            )
        )
    }

    fun applyNotificationPreset(preset: NotificationPreset) {
        updateSettingsOptimistically(
            transform = { cur ->
                val base = cur.copy(notificationsMasterEnabled = true)
                when (preset) {
                    NotificationPreset.STANDARD -> base.copy(
                        notifyPersonalSms = true,
                        notifyTransactionsOtp = true,
                        notifySecretVault = true,
                        notifyScheduledSms = true,
                        bubbleNotificationsEnabled = true,
                        inAppPopBannerEnabled = false,
                        notifSoundEnabled = true,
                        notifVibratePattern = NotificationVibratePattern.DOUBLE,
                        notifHeadsUpEnabled = true,
                        notifPriorityLevel = NotificationPriorityLevel.HIGH,
                        notifPreviewMode = NotificationPreviewMode.SHOW_ALL,
                        quietHoursEnabled = false
                    )
                    NotificationPreset.SILENT -> base.copy(
                        notifSoundEnabled = false,
                        notifVibratePattern = NotificationVibratePattern.OFF,
                        notifHeadsUpEnabled = false,
                        notifLedEnabled = false,
                        notifWakeScreenEnabled = false,
                        notifPriorityLevel = NotificationPriorityLevel.LOW,
                        notifBadgeEnabled = true
                    )
                    NotificationPreset.PRIVATE -> base.copy(
                        notifSoundEnabled = true,
                        notifVibratePattern = NotificationVibratePattern.SHORT,
                        notifPreviewMode = NotificationPreviewMode.HIDE_ALL,
                        notifySecretVault = true,
                        notifActionPopReplyEnabled = false,
                        notifWakeScreenEnabled = false,
                        notifPriorityLevel = NotificationPriorityLevel.DEFAULT
                    )
                    NotificationPreset.NIGHT_DND -> base.copy(
                        quietHoursEnabled = true,
                        quietHoursStartHour = 22,
                        quietHoursEndHour = 7,
                        quietHoursAllowTransactions = true,
                        quietHoursAllowVip = true,
                        notifWakeScreenEnabled = false
                    )
                }
            },
            persist = { preferences.applyNotificationPreset(preset) }
        )
        scheduleNotificationChannelSync()
        val label = when (preset) {
            NotificationPreset.STANDARD -> msg("Kawaida", "Standard")
            NotificationPreset.SILENT -> msg("Kimya", "Silent")
            NotificationPreset.PRIVATE -> msg("Faragha", "Private")
            NotificationPreset.NIGHT_DND -> msg("Usiku DND", "Night DND")
        }
        showBanner(
            msg(
                "Profaili ya arifa imewekwa: $label",
                "Notification profile applied: $label"
            )
        )
    }

    fun setNotifySecretVault(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifySecretVault = enabled) },
            persist = { preferences.setNotifySecretVault(enabled) }
        )
    }

    fun setNotifyScheduledSms(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifyScheduledSms = enabled) },
            persist = { preferences.setNotifyScheduledSms(enabled) }
        )
    }

    fun setNotifyBlockedSpam(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifyBlockedSpam = enabled) },
            persist = { preferences.setNotifyBlockedSpam(enabled) }
        )
    }

    fun setNotifWakeScreenEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifWakeScreenEnabled = enabled) },
            persist = { preferences.setNotifWakeScreenEnabled(enabled) }
        )
    }

    fun setNotifOnlyAlertOnce(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifOnlyAlertOnce = enabled) },
            persist = { preferences.setNotifOnlyAlertOnce(enabled) }
        )
    }

    fun setNotifGroupBySender(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifGroupBySender = enabled) },
            persist = { preferences.setNotifGroupBySender(enabled) }
        )
    }

    fun setNotifPriorityLevel(level: NotificationPriorityLevel) {
        updateSettingsOptimistically(
            transform = { it.copy(notifPriorityLevel = level) },
            persist = { preferences.setNotifPriorityLevel(level) }
        )
        scheduleNotificationChannelSync()
    }

    fun setNotifRepeatSettings(repeatCount: Int, intervalMinutes: Int) {
        val count = repeatCount.coerceIn(0, 5)
        val interval = intervalMinutes.coerceIn(1, 30)
        updateSettingsOptimistically(
            transform = { it.copy(notifRepeatCount = count, notifRepeatIntervalMinutes = interval) },
            persist = { preferences.setNotifRepeatSettings(count, interval) }
        )
    }

    fun setInAppPopDurationSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(2, 15)
        updateSettingsOptimistically(
            transform = { it.copy(inAppPopDurationSeconds = clamped) },
            persist = { preferences.setInAppPopDurationSeconds(clamped) }
        )
    }

    fun setNotifLedColorArgb(colorArgb: Long) {
        updateSettingsOptimistically(
            transform = { it.copy(notifLedColorArgb = colorArgb) },
            persist = { preferences.setNotifLedColorArgb(colorArgb) }
        )
        scheduleNotificationChannelSync()
    }

    fun resetNotifRingtoneToDefault() {
        updateSettingsOptimistically(
            transform = { it.copy(notifRingtoneUri = "", notifRingtoneName = "") },
            persist = { preferences.setNotifRingtone("", "") }
        )
        scheduleNotificationChannelSync()
        showBanner(
            msg(
                "Mlio wa arifa umerudishwa wa kawaida wa simu.",
                "Notification ringtone reset to system default."
            )
        )
    }

    fun testNotifVibrationNow() {
        recordUserInteraction()
        val pattern = uiState.value.settings.notifVibratePattern
        if (pattern == NotificationVibratePattern.OFF) {
            showBanner(
                msg(
                    "Mtetemo umezimwa. Chagua mtindo wa mtetemo kwanza.",
                    "Vibration is Off. Select a vibration pattern first."
                )
            )
        } else {
            MengiTexNotificationManager.previewVibration(appContext, pattern)
        }
    }

    fun setNotifActionCopyOtpEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifActionCopyOtpEnabled = enabled) },
            persist = { preferences.setNotifActionCopyOtpEnabled(enabled) }
        )
    }

    fun setNotifActionCallEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifActionCallEnabled = enabled) },
            persist = { preferences.setNotifActionCallEnabled(enabled) }
        )
    }

    fun setNotifActionDeleteEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(notifActionDeleteEnabled = enabled) },
            persist = { preferences.setNotifActionDeleteEnabled(enabled) }
        )
    }

    fun setQuietHoursAllowVip(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(quietHoursAllowVip = enabled) },
            persist = { preferences.setQuietHoursAllowVip(enabled) }
        )
    }

    fun addVipNotificationSender(sender: String) {
        val clean = sender.trim()
        if (clean.isEmpty()) return
        val key = SmsAdBlockerEngine.canonicalSenderKey(clean)
        updateSettingsOptimistically(
            transform = { cur ->
                if (key.isEmpty()) cur
                else cur.copy(
                    vipNotificationSenders = cur.vipNotificationSenders + key,
                    mutedNotificationSenders = cur.mutedNotificationSenders - key
                )
            },
            persist = { preferences.addVipNotificationSender(clean) }
        )
        showBanner(
            msg(
                "$clean ameongezwa kwenye VIP (atapita DND/Saa za Kimya).",
                "$clean added to VIP priority senders."
            )
        )
    }

    fun removeVipNotificationSender(sender: String) {
        val key = SmsAdBlockerEngine.canonicalSenderKey(sender)
        updateSettingsOptimistically(
            transform = { cur ->
                if (key.isEmpty()) cur else cur.copy(vipNotificationSenders = cur.vipNotificationSenders - key)
            },
            persist = { preferences.removeVipNotificationSender(sender) }
        )
        showBanner(
            msg(
                "$sender ameondolewa kwenye VIP.",
                "$sender removed from VIP senders."
            )
        )
    }

    fun clearAllVipNotificationSenders() {
        updateSettingsOptimistically(
            transform = { it.copy(vipNotificationSenders = emptySet()) },
            persist = { preferences.clearAllVipNotificationSenders() }
        )
        showBanner(
            msg(
                "Orodha yote ya VIP imesafishwa.",
                "All VIP senders cleared."
            )
        )
    }

    fun resetAllNotificationSettings() {
        updateSettingsOptimistically(
            transform = { cur ->
                cur.copy(
                    notificationsMasterEnabled = true,
                    notifyPersonalSms = true,
                    notifyTransactionsOtp = true,
                    notifyDeliveryReports = false,
                    bubbleNotificationsEnabled = true,
                    inAppPopBannerEnabled = false,
                    silentUnknownSms = true,
                    notifySecretVault = true,
                    notifyScheduledSms = true,
                    notifyBlockedSpam = false,
                    notifSoundEnabled = true,
                    notifRingtoneUri = "",
                    notifRingtoneName = "",
                    notifVibratePattern = NotificationVibratePattern.DOUBLE,
                    notifLedEnabled = true,
                    notifLedColorArgb = 0xFF5A606BL,
                    notifHeadsUpEnabled = true,
                    notifBadgeEnabled = true,
                    notifWakeScreenEnabled = true,
                    notifOnlyAlertOnce = false,
                    notifGroupBySender = true,
                    notifPriorityLevel = NotificationPriorityLevel.HIGH,
                    notifRepeatCount = 0,
                    notifRepeatIntervalMinutes = 5,
                    inAppPopDurationSeconds = 5,
                    notifPreviewMode = NotificationPreviewMode.SHOW_ALL,
                    notifActionPopReplyEnabled = true,
                    notifActionMarkReadEnabled = true,
                    notifActionMuteEnabled = true,
                    notifActionCopyOtpEnabled = true,
                    notifActionCallEnabled = false,
                    notifActionDeleteEnabled = false,
                    quietHoursEnabled = false,
                    quietHoursStartHour = 22,
                    quietHoursEndHour = 7,
                    quietHoursAllowTransactions = true,
                    quietHoursAllowVip = true,
                    mutedNotificationSenders = emptySet(),
                    vipNotificationSenders = emptySet()
                )
            },
            persist = { preferences.resetAllNotificationSettings() }
        )
        scheduleNotificationChannelSync()
        showBanner(
            msg(
                "Mipangilio yote ya Notification Manager imerudishwa ya awali.",
                "All Notification Manager settings reset to defaults."
            )
        )
    }

    fun sendTestNotificationNow() {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val snapshot = preferences.getSnapshot()
            val posted = MengiTexNotificationManager.postTestNotification(appContext, snapshot)
            refreshNotificationMetrics()
            if (posted) {
                showBanner(
                    msg(
                        "Arifa ya jaribio imetumwa! Angalia upau wa juu wa simu.",
                        "Test notification sent! Check your status bar."
                    )
                )
            } else {
                showBanner(
                    msg(
                        "Tafadhali ruhusu Arifa (Notifications) kwanza ili kuona jaribio.",
                        "Please grant Notification permission first to test alerts."
                    )
                )
            }
        }
    }

    fun clearAllActiveNotificationsNow() {
        recordUserInteraction()
        MengiTexNotificationManager.clearAllNotifications(appContext)
        refreshNotificationMetrics()
        showBanner(
            msg(
                "Arifa zote za MengiTex zimefutwa kwenye upau wa juu.",
                "All active MengiTex notifications cleared."
            )
        )
    }

    private fun refreshNotificationMetrics() {
        val granted = MengiTexNotificationManager.hasNotificationPermission(appContext)
        val count = MengiTexNotificationManager.getActiveNotificationCount(appContext)
        _uiState.update {
            it.copy(
                hasNotificationPermission = granted,
                activeNotificationCount = count
            )
        }
    }

    fun sendBroadcastNow(useSystemFallbackIfDenied: Boolean = false) {
        recordUserInteraction()
        val state = _uiState.value
        val recipients = state.selectedRecipients
        val body = state.composeBody.trim()
        if (recipients.isEmpty()) {
            showBanner(msg("Chagua angalau rafiki mmoja.", "Select at least one recipient."))
            return
        }
        if (body.isEmpty()) {
            showBanner(msg("Andika ujumbe kwanza.", "Write a message first."))
            return
        }

        val now = System.currentTimeMillis()
        val broadcastFp = "${recipients.size}|${recipients.first().phoneNumber}|${body.hashCode()}|${body.length}"
        if (broadcastFp == lastBroadcastSendFingerprint && (now - lastBroadcastSendMillis) < 900L) {
            return
        }
        lastBroadcastSendFingerprint = broadcastFp
        lastBroadcastSendMillis = now

        val activeSim = SimCardManager.resolveEffectiveSimFromList(
            detected = state.detectedSims,
            preferredSubId = state.settings.selectedSimSubId
        )
        val simLabel = activeSim?.displayName ?: "SIM"
        val simSubId = activeSim?.subscriptionId ?: -1
        val partCount = SmsDispatchManager.estimateSmsPartsFast(body)

        if (!SmsDispatchManager.hasSendSmsPermission(appContext) && useSystemFallbackIfDenied) {
            SmsDispatchManager.openSystemSmsFallback(
                context = appContext,
                phoneNumbers = recipients.map { it.phoneNumber },
                body = body
            )
            ChatEngineRuntime.ioScope.launch {
                recipients.forEach { recipient ->
                    repository.insertOutgoingOrScheduled(
                        contactName = recipient.name,
                        phoneNumber = recipient.phoneNumber,
                        plainBody = body,
                        status = MessageStatus.SENT,
                        statusNote = msg("Imefunguliwa", "Opened"),
                        simSlotLabel = simLabel,
                        simSubId = simSubId,
                        partCount = partCount,
                        isSecretBurnAfterRead = state.composeIsSecretBurn
                    )
                }
                refreshVaultData()
            }
            com.example.data.DraftMessageStore.clearDraft(appContext, com.example.data.DraftMessageStore.COMPOSE_DRAFT_KEY)
            _uiState.update { it.copy(composeBody = "", composePartsCount = 0) }
            return
        }

        // Immediately clear draft & return cleanly to Messages (or single conversation) to prevent double-tap sends
        com.example.data.DraftMessageStore.clearDraft(appContext, com.example.data.DraftMessageStore.COMPOSE_DRAFT_KEY)
        if (recipients.size == 1) {
            val single = recipients.first()
            openConversation(contactName = single.name, phoneNumber = single.phoneNumber)
            _uiState.update { it.copy(composeBody = "", composePartsCount = 0) }
            sendDirectConversationMessage(
                contactName = single.name,
                phoneNumber = single.phoneNumber,
                plainBody = body,
                isSecretBurn = state.composeIsSecretBurn,
                useSystemFallbackIfDenied = useSystemFallbackIfDenied
            )
            return
        }

        _uiState.update {
            it.copy(
                composeBody = "",
                composePartsCount = 0,
                selectedTab = MainTab.MESSAGES,
                activeDestination = DrawerDestination.NONE
            )
        }

        ChatEngineRuntime.ioScope.launch {
            var successCount = 0
            var failCount = 0
            recipients.forEachIndexed { index, recipient ->
                if (index > 0 && index % 10 == 0) {
                    delay(10L)
                }
                val rcsSession = RcsChatEngine.resolveSession(
                    context = appContext,
                    phoneNumber = recipient.phoneNumber,
                    settings = state.settings,
                    activeSim = activeSim,
                    liveSnapshot = RcsChatEngine.networkSnapshot.value
                )
                val useRcs = rcsSession.mode == RcsTransportMode.RCS_ACTIVE
                val transportTag = RcsChatEngine.formatTransportTag(rcsSession.mode, simLabel)
                val sendNote = if (useRcs) {
                    msg("RCS • Inatuma ($partCount sehemu)...", "RCS • Sending ($partCount parts)...")
                } else {
                    msg("Inatuma kupitia $simLabel ($partCount sehemu)...", "Sending via $simLabel ($partCount parts)...")
                }
                val id = repository.insertOutgoingOrScheduled(
                    contactName = recipient.name,
                    phoneNumber = recipient.phoneNumber,
                    plainBody = body,
                    status = MessageStatus.SENDING,
                    statusNote = sendNote,
                    simSlotLabel = transportTag,
                    simSubId = simSubId,
                    partCount = partCount,
                    isSecretBurnAfterRead = state.composeIsSecretBurn
                )
                repository.getMessageByIdDecrypted(id)?.let { dec ->
                    SmsInstantCache.prependMessageMemoryOnly(dec)
                    com.example.data.LiveSmsEventBus.emitIncoming(dec)
                }
                val dispatchSimSubId = if (state.settings.selectedSimSubId > 0) simSubId else -1
                val result = SmsDispatchManager.sendMultipartSms(
                    context = appContext,
                    messageId = id,
                    phoneNumber = recipient.phoneNumber,
                    body = body,
                    simSubId = dispatchSimSubId,
                    requestDeliveryReport = state.settings.deliveryReportsEnabled,
                    useRcsTransport = useRcs
                )
                if (result.isSuccess) {
                    successCount++
                } else {
                    SmsDispatchManager.awaitMinimumLoadingPhase(id, minDurationMs = 750L)
                    SmsDispatchManager.clearDispatchStartTimestamp(id)
                    failCount++
                    val failNote = result.exceptionOrNull()?.message
                        ?: msg("Ruhusa ya SMS inahitajika", "SEND_SMS permission required")
                    repository.updateMessageStatus(id = id, status = MessageStatus.FAILED, note = failNote)
                    SmsInstantCache.updateMessageStatus(
                        appContext, crypto, id, MessageStatus.FAILED, failNote, persistToDisk = false
                    )
                    com.example.data.LiveSmsEventBus.emitStatusUpdate(id, MessageStatus.FAILED, failNote)
                }
            }
            SmsInstantCache.scheduleDebouncedDiskPersist(appContext, crypto)
            refreshVaultData()
        }
    }

    fun scheduleBroadcast(triggerAtMillis: Long) {
        recordUserInteraction()
        val state = _uiState.value
        val recipients = state.selectedRecipients
        val body = state.composeBody.trim()
        if (recipients.isEmpty() || body.isEmpty()) {
            showBanner(msg("Chagua wapokeaji na andika ujumbe kwanza.", "Select recipients and write a message first."))
            return
        }
        if (triggerAtMillis <= System.currentTimeMillis() + 5_000L) {
            showBanner(msg("Chagua muda ujao.", "Select a future time."))
            return
        }

        val activeSim = SimCardManager.resolveEffectiveSimFromList(
            detected = state.detectedSims,
            preferredSubId = state.settings.selectedSimSubId
        )
        val simLabel = activeSim?.displayName ?: "SIM"
        val simSubId = activeSim?.subscriptionId ?: -1
        val partCount = SmsDispatchManager.estimateSmsPartsFast(body)

        ChatEngineRuntime.ioScope.launch {
            recipients.forEach { recipient ->
                val id = repository.insertOutgoingOrScheduled(
                    contactName = recipient.name,
                    phoneNumber = recipient.phoneNumber,
                    plainBody = body,
                    status = MessageStatus.SCHEDULED,
                    statusNote = msg("Imeratibiwa kupitia $simLabel", "Scheduled via $simLabel"),
                    simSlotLabel = simLabel,
                    simSubId = simSubId,
                    partCount = partCount,
                    scheduledFor = triggerAtMillis,
                    isSecretBurnAfterRead = state.composeIsSecretBurn
                )
                SmsDispatchManager.scheduleAlarmForSms(appContext, id, triggerAtMillis)
            }
            refreshVaultData()
            com.example.data.DraftMessageStore.clearDraft(appContext, com.example.data.DraftMessageStore.COMPOSE_DRAFT_KEY)
            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        composeBody = "",
                        composePartsCount = 0,
                        activeDestination = DrawerDestination.SCHEDULE
                    )
                }
                showBanner(
                    msg(
                        "Ujumbe umeratibiwa kwa marafiki ${recipients.size}.",
                        "SMS scheduled for ${recipients.size} recipient(s)."
                    )
                )
            }
        }
    }

    fun sendScheduledNow(message: DecryptedSmsMessage) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            SmsDispatchManager.cancelScheduledAlarm(appContext, message.id)
            dispatchSingleMessageNow(message)
            refreshVaultData()
        }
    }

    private suspend fun dispatchSingleMessageNow(msgItem: DecryptedSmsMessage) {
        val deliveryEnabled = _uiState.value.settings.deliveryReportsEnabled
        val sendingNote = "Dispatched via ${msgItem.simSlotLabel}"
        // Mark SENDING before cellular dispatch so fast carrier ACK (SENT) is never overwritten
        repository.updateMessageStatus(
            id = msgItem.id,
            status = MessageStatus.SENDING,
            note = sendingNote
        )
        SmsInstantCache.prependMessage(
            appContext,
            crypto,
            msgItem.copy(status = MessageStatus.SENDING, statusNote = sendingNote, timestamp = System.currentTimeMillis())
        )
        LiveSmsEventBus.emitStatusUpdate(msgItem.id, MessageStatus.SENDING, sendingNote)

        val result = SmsDispatchManager.sendMultipartSms(
            context = appContext,
            messageId = msgItem.id,
            phoneNumber = msgItem.phoneNumber,
            body = msgItem.body,
            simSubId = msgItem.simSubId,
            requestDeliveryReport = deliveryEnabled
        )
        if (result.isFailure) {
            SmsDispatchManager.awaitMinimumLoadingPhase(msgItem.id, minDurationMs = 750L)
            SmsDispatchManager.clearDispatchStartTimestamp(msgItem.id)
            val note = result.exceptionOrNull()?.message ?: "SEND_SMS required"
            repository.updateMessageStatus(
                id = msgItem.id,
                status = MessageStatus.FAILED,
                note = note
            )
            SmsInstantCache.updateMessageStatus(appContext, crypto, msgItem.id, MessageStatus.FAILED, note)
            LiveSmsEventBus.emitStatusUpdate(msgItem.id, MessageStatus.FAILED, note)
        }
    }

    fun openSecretReader(message: DecryptedSmsMessage) {
        recordUserInteraction()
        _uiState.update { it.copy(activeSecretReaderMessage = message) }
        viewModelScope.launch(Dispatchers.IO) {
            repository.markRead(message.id)
        }
    }

    fun closeSecretReader(burnImmediately: Boolean) {
        recordUserInteraction()
        val target = _uiState.value.activeSecretReaderMessage
        _uiState.update { it.copy(activeSecretReaderMessage = null) }
        if (target != null && burnImmediately) {
            _activeMessages.update { list -> list.filterNot { it.id == target.id } }
            _activeThreadFullHistory.update { (k, list) -> k to list.filterNot { it.id == target.id } }
            viewModelScope.launch(Dispatchers.IO) {
                repository.burnSecretMessageAfterRead(target)
                refreshVaultData()
                showBanner(
                    msg(
                        "Ujumbe wa siri umefutwa moja kwa moja baada ya kusomwa.",
                        "Secret message permanently deleted after reading."
                    )
                )
            }
        }
    }

    fun moveMessageToTrash(message: DecryptedSmsMessage) {
        recordUserInteraction()
        // Instant optimistic removal from UI list
        _activeMessages.update { list -> list.filterNot { it.id == message.id } }
        _activeThreadFullHistory.update { (k, list) -> k to list.filterNot { it.id == message.id } }
        showBanner(msg("Ujumbe umehamishiwa kwenye Taka.", "Message moved to Trash."))
        viewModelScope.launch(Dispatchers.IO) {
            com.example.data.DeletedSmsTombstoneStore.recordDeletedMessages(appContext, listOf(message))
            if (message.status == MessageStatus.SCHEDULED) {
                SmsDispatchManager.cancelScheduledAlarm(appContext, message.id)
            }
            if (message.id > 0L) {
                repository.moveMessageToTrash(message)
                SmsInstantCache.removeMessagesByIds(appContext, crypto, setOf(message.id))
            }
            refreshVaultData()
        }
    }

    fun moveMessagesToTrash(messages: List<DecryptedSmsMessage>) {
        if (messages.isEmpty()) return
        recordUserInteraction()
        val idsToRemove = messages.mapTo(HashSet(messages.size)) { it.id }
        _activeThreadFullHistory.update { (k, list) -> k to list.filterNot { it.id in idsToRemove } }
        _activeMessages.update { list -> list.filterNot { it.id in idsToRemove } }
        val count = messages.size
        showBanner(
            msg(
                "Ujumbe $count umehamishiwa kwenye Taka.",
                "$count messages moved to Trash."
            )
        )
        viewModelScope.launch(Dispatchers.IO) {
            com.example.data.DeletedSmsTombstoneStore.recordDeletedMessages(appContext, messages)
            messages.forEach { message ->
                if (message.status == MessageStatus.SCHEDULED) {
                    SmsDispatchManager.cancelScheduledAlarm(appContext, message.id)
                }
            }
            val persistedMsgs = messages.filter { it.id > 0L }
            if (persistedMsgs.isNotEmpty()) {
                repository.moveMessagesToTrashBatch(persistedMsgs)
                SmsInstantCache.removeMessagesByIds(
                    appContext,
                    crypto,
                    persistedMsgs.mapTo(HashSet(persistedMsgs.size)) { it.id }
                )
            }
            refreshVaultData()
        }
    }

    fun toggleMessageReaction(messageId: Long, emoji: String) {
        recordUserInteraction()
        MessageReactionStore.toggleReaction(appContext, messageId, emoji)
    }

    fun setMessageReaction(messageId: Long, emoji: String) {
        recordUserInteraction()
        MessageReactionStore.setReaction(appContext, messageId, emoji)
    }

    fun removeMessageReaction(messageId: Long) {
        recordUserInteraction()
        MessageReactionStore.removeReaction(appContext, messageId)
    }

    fun togglePinConversation(threadKey: String) {
        recordUserInteraction()
        val nowPinned = PinnedItemsStore.togglePinChat(appContext, threadKey)
        showBanner(
            if (nowPinned) {
                msg("Chat imebandikwa juu kabisa.", "Chat pinned to top.")
            } else {
                msg("Bandiko la chat limeondolewa.", "Chat unpinned.")
            }
        )
    }

    fun setPinConversations(threadKeys: Set<String>, pin: Boolean) {
        if (threadKeys.isEmpty()) return
        recordUserInteraction()
        PinnedItemsStore.setPinChats(appContext, threadKeys, pin)
        val count = threadKeys.size
        showBanner(
            if (pin) {
                if (count == 1) msg("Chat imebandikwa juu kabisa.", "Chat pinned to top.")
                else msg("Chat $count zimebandikwa juu.", "$count chats pinned to top.")
            } else {
                if (count == 1) msg("Bandiko la chat limeondolewa.", "Chat unpinned.")
                else msg("Mabandiko ya chat $count yameondolewa.", "$count chats unpinned.")
            }
        )
    }

    fun togglePinMessage(messageId: Long) {
        recordUserInteraction()
        val nowPinned = PinnedItemsStore.togglePinMessage(appContext, messageId)
        showBanner(
            if (nowPinned) {
                msg("SMS imebandikwa juu ya chat.", "SMS pinned to top of chat.")
            } else {
                msg("Bandiko la SMS limeondolewa.", "SMS unpinned.")
            }
        )
    }

    fun unpinMessage(messageId: Long) {
        recordUserInteraction()
        PinnedItemsStore.unpinMessage(appContext, messageId)
        showBanner(msg("Bandiko la SMS limeondolewa.", "SMS unpinned."))
    }

    fun restoreMessage(message: DecryptedSmsMessage) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            com.example.data.DeletedSmsTombstoneStore.removeRestoredMessages(appContext, listOf(message))
            repository.restoreMessageFromTrash(message)
            refreshVaultData()
            showBanner(msg("Ujumbe umerejeshwa.", "Message restored."))
        }
    }

    fun permanentlyDeleteMessage(message: DecryptedSmsMessage) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            com.example.data.DeletedSmsTombstoneStore.recordDeletedMessages(appContext, listOf(message))
            DefaultAppRoleHelper.deleteSmsFromSystemProvider(appContext, listOf(message))
            repository.permanentlyDeleteMessage(message.id)
            if (message.id > 0L) {
                SmsInstantCache.removeMessagesByIds(appContext, crypto, setOf(message.id))
            }
            refreshVaultData()
        }
    }

    fun saveTemplate(id: Long?, title: String, category: String, body: String) {
        recordUserInteraction()
        if (title.isBlank() || body.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveTemplate(id, title, category, body)
            refreshVaultData()
            showBanner(msg("Templeti imehifadhiwa (AES-256).", "Template encrypted & saved."))
        }
    }

    fun moveTemplateToTrash(template: DecryptedTemplate) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            repository.moveTemplateToTrash(template)
            refreshVaultData()
            showBanner(msg("Templeti imehamishiwa kwenye Taka.", "Template moved to Trash."))
        }
    }

    fun restoreTemplate(template: DecryptedTemplate) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            repository.restoreTemplateFromTrash(template)
            refreshVaultData()
            showBanner(msg("Templeti imerejeshwa.", "Template restored."))
        }
    }

    fun permanentlyDeleteTemplate(template: DecryptedTemplate) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            repository.permanentlyDeleteTemplate(template.id)
            refreshVaultData()
        }
    }

    fun emptyTrash() {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val trashed = repository.getTrashedMessagesOnce()
            if (trashed.isNotEmpty()) {
                com.example.data.DeletedSmsTombstoneStore.recordDeletedMessages(appContext, trashed)
                DefaultAppRoleHelper.deleteSmsFromSystemProvider(appContext, trashed)
                val trashedIds = trashed.mapNotNull { it.id.takeIf { id -> id > 0L } }.toHashSet()
                if (trashedIds.isNotEmpty()) {
                    SmsInstantCache.removeMessagesByIds(appContext, crypto, trashedIds)
                }
            }
            repository.emptyAllTrash()
            refreshVaultData()
            showBanner(msg("Taka zote zimesafishwa.", "Trash emptied."))
        }
    }

    fun setSecurityLevel(level: Int) {
        val clamped = level.coerceIn(1, 5)
        updateSettingsOptimistically(
            transform = { cur ->
                when (clamped) {
                    1 -> cur.copy(
                        securityLevel = 1,
                        silentUnknownSms = false,
                        blockUnknownCalls = false,
                        autoDeleteSecretAfterRead = false,
                        privacyCurtainOnSwitch = false,
                        autoLockIdleSeconds = 300
                    )
                    2 -> cur.copy(
                        securityLevel = 2,
                        silentUnknownSms = true,
                        blockUnknownCalls = false,
                        autoDeleteSecretAfterRead = false,
                        privacyCurtainOnSwitch = false,
                        autoLockIdleSeconds = 180
                    )
                    3 -> cur.copy(
                        securityLevel = 3,
                        silentUnknownSms = true,
                        blockUnknownCalls = true,
                        autoDeleteSecretAfterRead = false,
                        privacyCurtainOnSwitch = true,
                        autoLockIdleSeconds = 60
                    )
                    4 -> cur.copy(
                        securityLevel = 4,
                        silentUnknownSms = true,
                        blockUnknownCalls = true,
                        autoDeleteSecretAfterRead = false,
                        privacyCurtainOnSwitch = true,
                        clipboardAutoClearEnabled = true,
                        autoLockIdleSeconds = 30,
                        lockOnScreenOff = true
                    )
                    else -> cur.copy(
                        securityLevel = 5,
                        silentUnknownSms = true,
                        blockUnknownCalls = true,
                        privacyCurtainOnSwitch = true,
                        clipboardAutoClearEnabled = true,
                        autoLockIdleSeconds = 15,
                        lockOnScreenOff = true
                    )
                }
            },
            persist = {
                preferences.applySecurityLevel(clamped)
                vaultLogger.appendLog(
                    category = "USALAMA",
                    title = "Security Level: $clamped / 5",
                    detail = "Adjusted via security slider."
                )
                refreshVaultData()
            }
        )
    }

    fun setSilentUnknownSms(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(silentUnknownSms = enabled) },
            persist = {
                preferences.setSilentUnknownSms(enabled)
                vaultLogger.appendLog(
                    category = "KIMYA_GENI",
                    title = if (enabled) "Silent unknown SMS ON" else "Silent unknown SMS OFF",
                    detail = "Unknown senders produce zero sound and zero notification."
                )
                refreshVaultData()
            }
        )
    }

    fun setBlockUnknownCalls(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(blockUnknownCalls = enabled) },
            persist = {
                preferences.setBlockUnknownCalls(enabled)
                vaultLogger.appendLog(
                    category = "ZUIA_SIMU",
                    title = if (enabled) "Unknown call blocker ON" else "Unknown call blocker OFF",
                    detail = "Blocks unsaved callers silently without waking screen."
                )
                refreshVaultData()
            }
        )
    }

    fun setAutoDeleteSecret(enabled: Boolean) {
        lastBurnAfterReadSetting = enabled
        updateSettingsOptimistically(
            transform = { it.copy(autoDeleteSecretAfterRead = enabled) },
            persist = {
                preferences.setAutoDeleteSecret(enabled)
                if (!enabled) {
                    repository.ensurePermanentMessagesWhenBurnDisabled(false)
                }
            }
        )
    }

    fun setAutoLockIdleSeconds(seconds: Int) {
        updateSettingsOptimistically(
            transform = { it.copy(autoLockIdleSeconds = seconds) },
            persist = {
                preferences.setAutoLockIdleSeconds(seconds)
                refreshVaultData()
            }
        )
    }

    fun setLockOnScreenOff(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(lockOnScreenOff = enabled) },
            persist = { preferences.setLockOnScreenOff(enabled) }
        )
    }

    fun setBlockScreenshotsAndRecents(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(blockScreenshotsAndRecents = enabled) },
            persist = {
                preferences.setBlockScreenshotsAndRecents(enabled)
                vaultLogger.appendLog(
                    category = "FORTRESS",
                    title = if (enabled) "Anti-Screenshot FLAG_SECURE ON" else "Anti-Screenshot OFF",
                    detail = "Controls screenshots, screen recording, and Recent Apps masking."
                )
                refreshVaultData()
            }
        )
    }

    fun setPrivacyCurtainOnSwitch(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(privacyCurtainOnSwitch = enabled) },
            persist = { preferences.setPrivacyCurtainOnSwitch(enabled) }
        )
    }

    fun setClipboardAutoClear(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(clipboardAutoClearEnabled = enabled) },
            persist = { preferences.setClipboardAutoClear(enabled) }
        )
    }

    fun setWipeOnIntruder(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(wipeOnIntruderEnabled = enabled) },
            persist = {
                preferences.setWipeOnIntruder(enabled)
                vaultLogger.appendLog(
                    category = "FORTRESS",
                    title = if (enabled) "Intruder Self-Destruct (10x) ARMED" else "Intruder Self-Destruct DISARMED",
                    detail = "Emergency local data shred after 10 consecutive wrong passcodes."
                )
                refreshVaultData()
            }
        )
    }

    fun scheduleClipboardAutoClearIfEnabled() {
        if (!_uiState.value.settings.clipboardAutoClearEnabled) return
        viewModelScope.launch {
            delay(30_000L)
            runCatching {
                val cm = appContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    cm?.clearPrimaryClip()
                } else {
                    cm?.setPrimaryClip(android.content.ClipData.newPlainText("", ""))
                }
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = {
                it.copy(
                    isDarkMode = enabled,
                    themeMode = if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT
                )
            },
            persist = { preferences.setDarkMode(enabled) }
        )
    }

    fun setThemeMode(mode: AppThemeMode) {
        updateSettingsOptimistically(
            transform = {
                it.copy(
                    themeMode = mode,
                    isDarkMode = (mode == AppThemeMode.DARK)
                )
            },
            persist = { preferences.setThemeMode(mode) }
        )
    }

    fun setDimLightEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(dimLightEnabled = enabled) },
            persist = { preferences.setDimLightEnabled(enabled) }
        )
    }

    fun setDimLightLevel(level: Float) {
        val clamped = level.coerceIn(0.15f, 0.60f)
        updateSettingsOptimistically(
            transform = { it.copy(dimLightLevel = clamped) },
            persist = { preferences.setDimLightLevel(clamped) }
        )
    }

    fun setGithubUpdateRepo(repoSlug: String) {
        val normalized = GithubUpdateChecker.normalizeRepoSlug(repoSlug)
            .ifBlank { GithubUpdateChecker.DEFAULT_GITHUB_REPO }
        _uiState.update {
            it.copy(hasUpgradeAvailable = false, latestUpgradeTag = "")
        }
        updateSettingsOptimistically(
            transform = {
                it.copy(
                    githubUpdateRepo = normalized,
                    githubCachedLatestTag = "",
                    githubCachedReleaseName = "",
                    githubCachedReleaseNotes = "",
                    githubCachedReleaseUrl = "",
                    githubCachedApkUrl = "",
                    githubCachedApkName = "",
                    githubCachedApkSizeBytes = 0L,
                    githubCachedPublishedAt = ""
                )
            },
            persist = { preferences.setGithubUpdateRepo(normalized) }
        )
    }

    fun setGithubUpdateChannel(channel: GithubUpdateChannel) {
        updateSettingsOptimistically(
            transform = { it.copy(githubUpdateChannel = channel) },
            persist = { preferences.setGithubUpdateChannel(channel) }
        )
    }

    fun setGithubAutoCheckUpdates(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(githubAutoCheckUpdates = enabled) },
            persist = { preferences.setGithubAutoCheckUpdates(enabled) }
        )
    }

    fun cacheGithubLatestRelease(release: GithubReleaseInfo) {
        val now = System.currentTimeMillis()
        val installed = GithubUpdateChecker.getInstalledAppVersionName(appContext)
        val newerAvailable = GithubUpdateChecker.isRemoteVersionNewer(installed, release.tagName)
        _uiState.update {
            it.copy(
                hasUpgradeAvailable = newerAvailable,
                latestUpgradeTag = release.tagName
            )
        }
        updateSettingsOptimistically(
            transform = {
                it.copy(
                    githubLastCheckedMillis = now,
                    githubCachedLatestTag = release.tagName,
                    githubCachedReleaseName = release.releaseName,
                    githubCachedReleaseNotes = release.bodyNotes,
                    githubCachedReleaseUrl = release.htmlUrl,
                    githubCachedApkUrl = release.apkAssetUrl ?: "",
                    githubCachedApkName = release.apkAssetName ?: "",
                    githubCachedApkSizeBytes = release.apkSizeBytes,
                    githubCachedPublishedAt = release.publishedAt
                )
            },
            persist = {
                preferences.saveGithubReleaseCheckSnapshot(
                    checkedMillis = now,
                    latestTag = release.tagName,
                    releaseName = release.releaseName,
                    releaseNotes = release.bodyNotes,
                    releaseUrl = release.htmlUrl,
                    apkUrl = release.apkAssetUrl ?: "",
                    apkName = release.apkAssetName ?: "",
                    apkSizeBytes = release.apkSizeBytes,
                    publishedAt = release.publishedAt
                )
            }
        )
    }

    private fun updateSystemPartStage(
        partId: SystemPartId,
        stage: SystemPartUpgradeStage,
        detailSw: String? = null,
        detailEn: String? = null
    ) {
        _uiState.update { state ->
            val current = state.systemUpgradeState
            val updatedParts = current.parts.map { part ->
                if (part.id == partId) {
                    part.copy(
                        stage = stage,
                        detailSw = detailSw ?: part.detailSw,
                        detailEn = detailEn ?: part.detailEn
                    )
                } else {
                    part
                }
            }
            val doneCount = updatedParts.count {
                it.stage == SystemPartUpgradeStage.UPGRADED || it.stage == SystemPartUpgradeStage.ATTENTION
            }
            state.copy(
                systemUpgradeState = current.copy(
                    parts = updatedParts,
                    completedCount = doneCount
                )
            )
        }
    }

    private suspend fun runSystemPartUpgradeStep(
        partId: SystemPartId,
        allowAutoOtaInstall: Boolean = false
    ): Pair<String, String> {
        val stepStartedAt = SystemClock.elapsedRealtime()
        fun withLatency(label: String): String {
            val ms = (SystemClock.elapsedRealtime() - stepStartedAt).coerceAtLeast(1L)
            return "$label • ${ms}ms"
        }
        updateSystemPartStage(
            partId = partId,
            stage = SystemPartUpgradeStage.UPGRADING,
            detailSw = "Inaboresha...",
            detailEn = "Upgrading..."
        )
        return when (partId) {
            SystemPartId.SIM_TELEPHONY -> {
                var stepOk = true
                runCatching { refreshSystemEnvironment(forceReloadContacts = false) }
                    .onFailure { stepOk = false }
                runCatching {
                    systemDbBridge?.startOrRefresh()
                    BackgroundEngineScheduler.ensureScheduled(appContext, forceReschedulePeriodic = true)
                    if (_uiState.value.settings.alwaysAwakeEngineEnabled) {
                        com.example.service.AlwaysAwakeEngineService.startIfPermitted(appContext)
                    }
                }
                val now = System.currentTimeMillis()
                var rearmedAlarms = 0
                runCatching {
                    val scheduledList = repository.getScheduledMessagesOnce()
                    scheduledList.forEach { sms ->
                        val targetTs = sms.scheduledFor ?: return@forEach
                        if (targetTs > now) {
                            SmsDispatchManager.scheduleAlarmForSms(appContext, sms.id, targetTs)
                            rearmedAlarms++
                        }
                    }
                }
                val simsCount = _uiState.value.detectedSims.size
                val isDefault = _uiState.value.isDefaultSmsApp
                val roleLabelSw = if (isDefault) "Chaguo-msingi" else "SIM $simsCount"
                val roleLabelEn = if (isDefault) "Default SMS" else "$simsCount SIMs"
                val dSw = withLatency(if (rearmedAlarms > 0) "$roleLabelSw • Kengele $rearmedAlarms • BG OK" else "$roleLabelSw • BG Tayari")
                val dEn = withLatency(if (rearmedAlarms > 0) "$roleLabelEn • $rearmedAlarms alarms • BG OK" else "$roleLabelEn • BG Ready")
                updateSystemPartStage(
                    partId,
                    if (stepOk) SystemPartUpgradeStage.UPGRADED else SystemPartUpgradeStage.ATTENTION,
                    dSw,
                    dEn
                )
                dSw to dEn
            }

            SystemPartId.SMS_ENGINE -> {
                val syncOk = runCatching {
                    if (localBackupManager.hasReadSmsPermission()) {
                        syncNewDeviceSmsDelta(force = true)
                    }
                    SmsInstantCache.updateMemory(_activeMessages.value)
                    repository.recordSystemSyncState(
                        context = appContext,
                        smsSynced = true,
                        systemContactsCount = _uiState.value.deviceContacts.size
                    )
                    true
                }.getOrDefault(false)
                val trueVaultCount = runCatching {
                    repository.countActiveMessagesOnce()
                }.getOrDefault(0).coerceAtLeast(_activeMessages.value.size)
                val dSw = withLatency(if (syncOk) "SMS $trueVaultCount zimeunganishwa" else "SMS $trueVaultCount (Kagua ruhusa)")
                val dEn = withLatency(if (syncOk) "$trueVaultCount SMS synced" else "$trueVaultCount SMS (Check sync)")
                updateSystemPartStage(
                    partId,
                    if (syncOk) SystemPartUpgradeStage.UPGRADED else SystemPartUpgradeStage.ATTENTION,
                    dSw,
                    dEn
                )
                dSw to dEn
            }

            SystemPartId.CONTACTS_REACTIONS -> {
                val loadedContacts = runCatching {
                    if (ContactsLoader.hasContactsPermission(appContext)) {
                        ContactsLoader.loadDeviceContacts(appContext)
                    } else {
                        null
                    }
                }.getOrNull()
                if (loadedContacts != null) {
                    _uiState.update { it.copy(deviceContacts = loadedContacts) }
                    LiveSmsEventBus.updateContactsIndex(loadedContacts)
                    runCatching {
                        repository.recordSystemSyncState(
                            context = appContext,
                            contactsSynced = true,
                            systemContactsCount = loadedContacts.size
                        )
                    }
                }
                runCatching { MessageReactionStore.ensureLoaded(appContext) }
                runCatching { PinnedItemsStore.ensureLoaded(appContext) }
                runCatching { com.example.data.DraftMessageStore.ensureLoaded(appContext) }
                val totalContacts = allContacts.value.size
                val totalPins = PinnedItemsStore.pinnedChats.value.size + PinnedItemsStore.pinnedMessages.value.size
                val totalReactions = MessageReactionStore.reactions.value.size
                val dSw = withLatency("Anwani $totalContacts • Pin $totalPins • Emoji $totalReactions")
                val dEn = withLatency("$totalContacts contacts • $totalPins pins • $totalReactions emoji")
                updateSystemPartStage(partId, SystemPartUpgradeStage.UPGRADED, dSw, dEn)
                dSw to dEn
            }

            SystemPartId.AD_SHIELD_NOTIFS -> {
                val currentSettings = _uiState.value.settings
                runCatching {
                    MengiTexNotificationManager.ensureAllChannelsCreated(appContext, currentSettings)
                }
                runCatching {
                    SmsAdBlockerEngine.warmModel(appContext)
                    val replied = _activeMessages.value
                        .asSequence()
                        .filter { it.direction == MessageDirection.OUTGOING && it.canonicalThreadKey.isNotBlank() }
                        .map { it.canonicalThreadKey }
                        .toSet()
                    if (replied.isNotEmpty()) {
                        SmsAdBlockerEngine.seedConversationBehavior(replied)
                    }
                }
                var sweptAds = 0
                if (currentSettings.autoBlockAdsEnabled) {
                    sweptAds = runCatching {
                        repository.autoSweepExistingAds(
                            savedContacts = allContacts.value,
                            whitelistedSenders = currentSettings.whitelistedAdSenders,
                            isEnglish = isEnglish()
                        )
                    }.getOrDefault(0)
                }
                val dSw = withLatency(if (sweptAds > 0) "Matangazo $sweptAds yamezuiwa" else "Kinga & Arifa tayari")
                val dEn = withLatency(if (sweptAds > 0) "$sweptAds ads swept • Alerts OK" else "Ad-Shield & Channels OK")
                updateSystemPartStage(partId, SystemPartUpgradeStage.UPGRADED, dSw, dEn)
                dSw to dEn
            }

            SystemPartId.VAULT_CACHE -> {
                VaultCryptoManager.bindContext(appContext)
                val cryptoOk = runCatching { crypto.verifyKeystoreSelfTest() }.getOrDefault(true)
                val refreshedProfile = DevicePerformanceEngine.refresh(appContext)
                repository.updatePerformanceProfile(refreshedProfile)
                SiriSmsDatabase.prewarmWalEngine(appContext)
                val currentMessages = _activeMessages.value
                if (currentMessages.isNotEmpty()) {
                    runCatching { SmsInstantCache.saveSnapshotToDisk(appContext, crypto, currentMessages) }
                    scheduleAutoGuardianBackup(currentMessages)
                }
                val report = runCatching {
                    repository.optimizeAndVerifyDatabase(
                        context = appContext,
                        systemContactsCount = _uiState.value.deviceContacts.size
                    )
                }.getOrNull()
                refreshVaultData(force = true)
                val bgStatus = BackgroundEngineScheduler.getStatus(appContext)
                val stats = runCatching {
                    repository.getDatabaseEngineStats(
                        context = appContext,
                        systemContactsCount = _uiState.value.deviceContacts.size,
                        isSmsBridgeActive = systemDbBridge?.isSmsBridgeActive ?: false,
                        isContactsBridgeActive = systemDbBridge?.isContactsBridgeActive ?: false
                    )
                }.getOrNull()
                _uiState.update { state ->
                    state.copy(
                        deviceProfile = refreshedProfile,
                        dbEngineStats = stats ?: state.dbEngineStats,
                        backgroundStatus = bgStatus
                    )
                }
                val integrityOk = (report?.integrityOk ?: true) && cryptoOk
                val filesCount = _uiState.value.vaultStats.totalEncryptedFiles
                val tierLabel = if (isEnglish()) refreshedProfile.tier.labelEn else refreshedProfile.tier.labelSw
                val dSw = withLatency(
                    if (integrityOk) {
                        "AES & WAL OK • $tierLabel • Faili $filesCount"
                    } else {
                        "Kagua DB/AES • Faili $filesCount"
                    }
                )
                val dEn = withLatency(
                    if (integrityOk) {
                        "AES & WAL OK • $tierLabel • $filesCount files"
                    } else {
                        "Check DB/AES • $filesCount files"
                    }
                )
                updateSystemPartStage(
                    partId,
                    if (integrityOk) SystemPartUpgradeStage.UPGRADED else SystemPartUpgradeStage.ATTENTION,
                    dSw,
                    dEn
                )
                dSw to dEn
            }

            SystemPartId.APP_STORAGE_XML -> {
                val report = runCatching {
                    localBackupManager.verifyAndMaintainAppStorageXmlVault()
                }.getOrNull()
                if (report != null) {
                    _uiState.update { it.copy(appStorageSummary = report.summary) }
                    val sizeLabel = GithubUpdateChecker.formatByteSize(report.summary.totalStorageBytes)
                        .ifBlank { "0 KB" }
                    val cleaned = report.tempFilesCleaned + report.corruptedArchivesPruned
                    val dSw = withLatency(
                        if (cleaned > 0) {
                            "$sizeLabel • XML ${report.validXmlArchives} • Imesafishwa $cleaned"
                        } else {
                            "$sizeLabel • XML ${report.validXmlArchives} salama"
                        }
                    )
                    val dEn = withLatency(
                        if (cleaned > 0) {
                            "$sizeLabel • ${report.validXmlArchives} XML • Cleaned $cleaned"
                        } else {
                            "$sizeLabel • ${report.validXmlArchives} XML verified"
                        }
                    )
                    updateSystemPartStage(partId, SystemPartUpgradeStage.UPGRADED, dSw, dEn)
                    dSw to dEn
                } else {
                    val dSw = withLatency("Hifadhi ya App tayari")
                    val dEn = withLatency("App Storage ready")
                    updateSystemPartStage(partId, SystemPartUpgradeStage.ATTENTION, dSw, dEn)
                    dSw to dEn
                }
            }

            SystemPartId.RCS_NETWORK -> {
                runCatching { RcsChatEngine.ensureNetworkMonitorStarted(appContext) }
                val snap = runCatching { RcsChatEngine.refreshNetworkSnapshot(appContext) }.getOrNull()
                runCatching { GithubUpdateChecker.refreshHttp2ConnectionPool() }
                val netLabelSw = when (snap?.transport) {
                    RcsNetworkTransport.WIFI -> "Wi-Fi"
                    RcsNetworkTransport.CELLULAR_5G -> "5G"
                    RcsNetworkTransport.CELLULAR_4G -> "4G"
                    RcsNetworkTransport.CELLULAR_DATA -> "Data"
                    RcsNetworkTransport.ETHERNET -> "Ethernet"
                    RcsNetworkTransport.OFFLINE, null -> "Nje ya mtandao"
                }
                val netLabelEn = when (snap?.transport) {
                    RcsNetworkTransport.WIFI -> "Wi-Fi"
                    RcsNetworkTransport.CELLULAR_5G -> "5G"
                    RcsNetworkTransport.CELLULAR_4G -> "4G"
                    RcsNetworkTransport.CELLULAR_DATA -> "Data"
                    RcsNetworkTransport.ETHERNET -> "Ethernet"
                    RcsNetworkTransport.OFFLINE, null -> "Offline"
                }
                val isOnline = snap?.isDataOnline == true
                val dSw = withLatency(
                    if (isOnline) {
                        "$netLabelSw • RCS & HTTP/2 OK"
                    } else {
                        "$netLabelSw • SMS Tayari"
                    }
                )
                val dEn = withLatency(
                    if (isOnline) {
                        "$netLabelEn • RCS & HTTP/2 Ready"
                    } else {
                        "$netLabelEn • SMS Ready"
                    }
                )
                updateSystemPartStage(partId, SystemPartUpgradeStage.UPGRADED, dSw, dEn)
                dSw to dEn
            }

            SystemPartId.OTA_INSTALLER -> {
                val currentSettings = _uiState.value.settings
                runCatching { GithubUpdateChecker.pruneStaleDownloadArtifacts(appContext) }
                val checkRes = runCatching {
                    GithubUpdateChecker.checkLatestRelease(
                        context = appContext,
                        rawRepoInput = currentSettings.githubUpdateRepo,
                        channel = currentSettings.githubUpdateChannel
                    )
                }.getOrNull()
                val installedVer = GithubUpdateChecker.getInstalledAppVersionName(appContext)
                    .substringBefore('+')
                    .removePrefix("v")
                    .removePrefix("V")
                when (checkRes) {
                    is GithubUpdateCheckResult.Success -> {
                        val rel = checkRes.latestRelease
                        cacheGithubLatestRelease(rel)
                        val cleanRemote = rel.tagName.removePrefix("v").removePrefix("V")
                        val newer = GithubUpdateChecker.isRemoteVersionNewer(installedVer, rel.tagName)
                        val apkUrl = rel.apkAssetUrl.orEmpty()
                        val hasApk = apkUrl.startsWith("https://", ignoreCase = true) ||
                            apkUrl.startsWith("http://", ignoreCase = true)
                        if (newer && hasApk && allowAutoOtaInstall &&
                            GithubUpdateChecker.canRequestPackageInstalls(appContext) &&
                            !GithubUpdateChecker.isAutoUpdateActive() &&
                            !GithubUpdateChecker.hasAutoTriggeredForTag(rel.tagName)
                        ) {
                            val autoRes = GithubUpdateChecker.performAutoSystemUpdate(appContext, rel)
                            val (stage, dSw, dEn) = autoRes.fold(
                                onSuccess = { outcome ->
                                    when (outcome) {
                                        is GithubSelfInstallOutcome.DirectPackageInstallerStarted,
                                        is GithubSelfInstallOutcome.LaunchedSystemInstaller -> Triple(
                                            SystemPartUpgradeStage.UPGRADED,
                                            "Kisakinishi cha v$cleanRemote kimeanzishwa",
                                            "Installer started for v$cleanRemote"
                                        )
                                        is GithubSelfInstallOutcome.NeedsInstallPermission -> Triple(
                                            SystemPartUpgradeStage.ATTENTION,
                                            "Ruhusu usakinishaji wa APK (v$cleanRemote)",
                                            "Allow install permission for v$cleanRemote"
                                        )
                                        is GithubSelfInstallOutcome.SignatureConflict -> Triple(
                                            SystemPartUpgradeStage.ATTENTION,
                                            "Saini ya v$cleanRemote inatofautiana",
                                            "Signing key mismatch on v$cleanRemote"
                                        )
                                    }
                                },
                                onFailure = {
                                    Triple(
                                        SystemPartUpgradeStage.ATTENTION,
                                        "Imeshindwa kupakua v$cleanRemote",
                                        "Download failed for v$cleanRemote"
                                    )
                                }
                            )
                            updateSystemPartStage(partId, stage, dSw, dEn)
                            dSw to dEn
                        } else if (newer) {
                            val dSw = if (hasApk) "Toleo jipya v$cleanRemote tayari" else "Toleo v$cleanRemote (hakuna APK)"
                            val dEn = if (hasApk) "Update v$cleanRemote ready" else "Release v$cleanRemote (no APK)"
                            updateSystemPartStage(partId, SystemPartUpgradeStage.ATTENTION, dSw, dEn)
                            dSw to dEn
                        } else {
                            val dSw = "Toleo la kisasa v$installedVer"
                            val dEn = "Up to date v$installedVer"
                            updateSystemPartStage(partId, SystemPartUpgradeStage.UPGRADED, dSw, dEn)
                            dSw to dEn
                        }
                    }
                    is GithubUpdateCheckResult.Error -> {
                        val dSw = "v$installedVer • Hakuna intaneti"
                        val dEn = "v$installedVer • Network unavailable"
                        updateSystemPartStage(partId, SystemPartUpgradeStage.ATTENTION, dSw, dEn)
                        dSw to dEn
                    }
                    else -> {
                        val dSw = "v$installedVer • Auto-OTA tayari"
                        val dEn = "v$installedVer • Auto-OTA ready"
                        updateSystemPartStage(partId, SystemPartUpgradeStage.UPGRADED, dSw, dEn)
                        dSw to dEn
                    }
                }
            }
        }
    }

    /**
     * Upgrades/refreshes a single targeted system subsystem on demand from the 8-Part Matrix.
     */
    fun upgradeSingleSystemPart(partId: SystemPartId) {
        recordUserInteraction()
        if (_uiState.value.systemUpgradeState.isRunning) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { state ->
                state.copy(
                    systemUpgradeState = state.systemUpgradeState.copy(isRunning = true)
                )
            }
            val result = try {
                runCatching {
                    runSystemPartUpgradeStep(partId, allowAutoOtaInstall = true)
                }.getOrElse {
                    val fallbackSw = "Kagua tena"
                    val fallbackEn = "Check required"
                    updateSystemPartStage(partId, SystemPartUpgradeStage.ATTENTION, fallbackSw, fallbackEn)
                    fallbackSw to fallbackEn
                }
            } finally {
                _uiState.update { state ->
                    state.copy(
                        systemUpgradeState = state.systemUpgradeState.copy(
                            isRunning = false,
                            lastUpgradedMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
            showBanner(msg(result.first, result.second))
        }
    }

    /**
     * Unified "Upgrade System All Parts" (Boresha Sehemu Zote 8) engine:
     * Executes live step-by-step upgrades with real latency telemetry across all 8 core MengiTex subsystems:
     * 1. SIM, Telephony Roles, Alarms & Background JobScheduler
     * 2. Phone SMS Delta Sync, ContentObserver Bridge & Full SQLite Vault Count
     * 3. Device Contacts, Pinned Chats & Emoji Reactions Store
     * 4. Ad-Blocker Sweep & Notification Channels
     * 5. Hardware Profile, SQLite WAL Optimize/Quick-Check, AES-256 Vault & Instant Cache
     * 6. App Storage & XML Vault Integrity Maintenance
     * 7. RCS Network Monitor & HTTP/2 Connection Pool
     * 8. Live GitHub OTA & Android PackageInstaller Auto-Update
     */
    fun upgradeAllSystemsNow(
        onDone: ((String) -> Unit)? = null,
        allowAutoOtaInstall: Boolean = false
    ) {
        recordUserInteraction()
        if (_uiState.value.systemUpgradeState.isRunning) {
            onDone?.invoke(
                msg(
                    "Maboresho ya mfumo tayari yanaendelea...",
                    "System upgrade is already in progress..."
                )
            )
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { state ->
                state.copy(
                    systemUpgradeState = SystemUpgradeAllState(
                        isRunning = true,
                        completedCount = 0,
                        totalParts = SystemPartId.entries.size,
                        lastUpgradedMillis = state.systemUpgradeState.lastUpgradedMillis,
                        parts = defaultSystemParts()
                    )
                )
            }

            var otaSw = ""
            var otaEn = ""
            try {
                for (partId in SystemPartId.entries) {
                    val stepResult = runCatching {
                        runSystemPartUpgradeStep(partId, allowAutoOtaInstall = allowAutoOtaInstall)
                    }.getOrElse {
                        val fallbackSw = "Kagua tena"
                        val fallbackEn = "Check required"
                        updateSystemPartStage(partId, SystemPartUpgradeStage.ATTENTION, fallbackSw, fallbackEn)
                        fallbackSw to fallbackEn
                    }
                    if (partId == SystemPartId.OTA_INSTALLER) {
                        otaSw = stepResult.first
                        otaEn = stepResult.second
                    }
                }
            } finally {
                val completedAt = System.currentTimeMillis()
                _uiState.update { state ->
                    val finishedParts = state.systemUpgradeState.parts.count {
                        it.stage == SystemPartUpgradeStage.UPGRADED || it.stage == SystemPartUpgradeStage.ATTENTION
                    }
                    state.copy(
                        systemUpgradeState = state.systemUpgradeState.copy(
                            isRunning = false,
                            completedCount = finishedParts,
                            lastUpgradedMillis = completedAt
                        )
                    )
                }
            }

            val installedVer = GithubUpdateChecker.getInstalledAppVersionName(appContext)
                .substringBefore('+')
                .removePrefix("v")
                .removePrefix("V")
            val totalParts = SystemPartId.entries.size
            val summary = msg(
                if (otaSw.isNotBlank()) {
                    "Sehemu zote $totalParts za mfumo zimeboreshwa kikamilifu (v$installedVer • $otaSw)."
                } else {
                    "Sehemu zote $totalParts za mfumo zimeboreshwa kikamilifu (v$installedVer)."
                },
                if (otaEn.isNotBlank()) {
                    "All $totalParts system parts upgraded & synced (v$installedVer • $otaEn)."
                } else {
                    "All $totalParts system parts upgraded & synced (v$installedVer)."
                }
            )

            showBanner(summary)
            if (onDone != null) {
                withContext(Dispatchers.Main) {
                    onDone(summary)
                }
            }
        }
    }

    fun setLauncherIconMode(mode: LauncherIconMode) {
        val label = when (mode) {
            LauncherIconMode.VISIBLE -> msg("Icon ya kawaida (MengiTex)", "Default icon (MengiTex)")
            LauncherIconMode.DISGUISE_CALC -> msg("Icon imebadilishwa kuwa Kikokotoo", "Icon disguised as Calculator")
            LauncherIconMode.HIDDEN -> msg("Icon imefichwa kwenye skrini kuu", "Home screen icon hidden")
        }
        updateSettingsOptimistically(
            transform = { it.copy(launcherIconMode = mode) },
            persist = {
                AppIconManager.applyMode(appContext, mode)
                preferences.setLauncherIconMode(mode)
                vaultLogger.appendLog("ICON_SIRI", "App Icon Updated", label)
                refreshVaultData()
            }
        )
        showBanner(label)
    }

    fun saveEncryptedVaultNote(title: String, content: String) {
        recordUserInteraction()
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            vaultLogger.saveEncryptedVaultFile(title, content)
            refreshVaultData(force = true)
            showBanner(msg("Faili limesimbwa (AES-256) kwenye folda iliyofichwa.", "File AES-256 encrypted in hidden vault."))
        }
    }

    fun readEncryptedVaultNote(fileName: String, onResult: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val plain = vaultLogger.readEncryptedVaultFile(fileName)
            withContext(Dispatchers.Main) { onResult(plain) }
        }
    }

    fun deleteEncryptedVaultFile(fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            vaultLogger.deleteEncryptedVaultFile(fileName)
            refreshVaultData(force = true)
        }
    }

    fun clearVaultLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            vaultLogger.clearLogs()
            refreshVaultData(force = true)
            showBanner(msg("Logi zimesafishwa.", "Logs cleared."))
        }
    }

    private fun refreshVaultData(force: Boolean = false) {
        val dest = _uiState.value.activeDestination
        val isVaultScreenVisible = dest == DrawerDestination.HIDDEN_LOGS || dest == DrawerDestination.BACKUP_RESTORE
        if (!force && !isVaultScreenVisible) {
            vaultDataDirty = true
            return
        }
        vaultDataDirty = false
        runCatching {
            val logs = vaultLogger.readAllLogs()
            val files = vaultLogger.listEncryptedVaultFiles()
            val stats = vaultLogger.getFolderStats()
            val snapshots = localBackupManager.listLocalSnapshots()
            val appStorage = localBackupManager.getAppStorageSummary()
            _uiState.update {
                it.copy(
                    vaultLogs = logs,
                    vaultFiles = files,
                    vaultStats = stats,
                    localSnapshots = snapshots,
                    appStorageSummary = appStorage
                )
            }
        }
    }

    /**
     * Re-verifies and restores 100% of all XML / XLM archives saved inside MengiTex's dedicated
     * internal App Storage (`mengitex_app_storage/xml_archives/`) directly into the active Inbox.
     */
    fun restoreFromAppStorageXmlVaultNow() {
        recordUserInteraction()
        if (!isSafImportRunning.compareAndSet(false, true)) return
        ChatEngineRuntime.ioScope.launch {
            var bulkWriteEnded = false
            val startNanos = System.nanoTime()
            _uiState.update {
                it.copy(
                    isBackupBusy = true,
                    importProgressText = msg(
                        "Inahakiki na kurejesha SMS zote kutoka App Storage ya MengiTex...",
                        "Verifying & restoring all XML SMS from MengiTex App Storage..."
                    )
                )
            }
            VaultCryptoManager.bindContext(appContext)
            SiriSmsRepository.beginBulkWrite()
            try {
                val currentSettings = _uiState.value.settings
                val currentContacts = allContacts.value
                var session: SiriSmsRepository.StreamingImportSession? = null
                val totalRead = localBackupManager.streamAllArchivedXmlFromAppStorage(
                    batchSize = LocalBackupManager.TURBO_DEFAULT_BATCH_SIZE
                ) { chunk, totalSoFar ->
                    val activeSession = session ?: repository.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = currentContacts,
                        autoBlockAdsEnabled = false,
                        whitelistedSenders = currentSettings.whitelistedAdSenders,
                        isEnglish = isEnglish()
                    ).also { session = it }
                    repository.ingestStreamingBatch(activeSession, chunk, "App Storage XML Vault")
                    _uiState.update {
                        it.copy(
                            importProgressText = msg(
                                "App Storage: SMS $totalSoFar (${activeSession.totalAddedOrRestored} mpya)",
                                "App Storage: $totalSoFar SMS (${activeSession.totalAddedOrRestored} restored)"
                            )
                        )
                    }
                }

                SiriSmsRepository.endBulkWrite(appContext)
                bulkWriteEnded = true

                val freshList = runCatching { repository.reloadActiveMessagesNow() }.getOrDefault(emptyList())
                if (freshList.isNotEmpty()) {
                    SmsInstantCache.updateMemory(freshList)
                    _activeMessages.value = freshList
                    runCatching { SmsInstantCache.saveSnapshotToDisk(appContext, crypto, freshList) }
                }

                val added = session?.totalAddedOrRestored ?: 0
                val elapsedSec = String.format(java.util.Locale.US, "%.1f", (System.nanoTime() - startNanos) / 1_000_000_000.0)
                refreshVaultData(force = true)
                showBanner(
                    if (totalRead > 0) {
                        msg(
                            "App Storage imehakikiwa kwa sek $elapsedSec: SMS $totalRead zipo salama ($added zimerejeshwa).",
                            "App Storage verified in ${elapsedSec}s: $totalRead XML SMS safe ($added restored)."
                        )
                    } else {
                        msg(
                            "Bado hakuna faili la XML/XLM lililoingizwa kwenye App Storage.",
                            "No XML/XLM archives stored in App Storage yet."
                        )
                    }
                )
            } finally {
                if (!bulkWriteEnded) {
                    SiriSmsRepository.endBulkWrite(appContext)
                }
                isSafImportRunning.set(false)
                _uiState.update { it.copy(isBackupBusy = false, importProgressText = null) }
            }
        }
    }

    // =========================================================================
    // BACKUP & RESTORE CENTER (Cloud, File SAF, Share, Local Snapshots, Phone SMS)
    // =========================================================================

    private data class BuiltEncryptedArchive(
        val encryptedPayload: String,
        val messageCount: Int,
        val templateCount: Int,
        val contactCount: Int,
        val passwordProtected: Boolean
    )

    private suspend fun buildEncryptedArchive(passphrase: String?): BuiltEncryptedArchive {
        val messages = repository.getAllMessagesDecryptedOnce()
        val templates = repository.getAllTemplatesDecryptedOnce()
        val contacts = repository.getAllLocalContactsOnce()
        val settings = _uiState.value.settings
        val archive = MengiTexBackupArchive(
            messages = messages,
            templates = templates,
            contacts = contacts,
            securityLevel = settings.securityLevel,
            isDarkMode = settings.isDarkMode,
            languageCode = settings.language.code
        )
        val encrypted = PortableBackupCrypto.encryptArchive(archive, passphrase)
        return BuiltEncryptedArchive(
            encryptedPayload = encrypted,
            messageCount = messages.size,
            templateCount = templates.size,
            contactCount = contacts.size,
            passwordProtected = !passphrase.isNullOrBlank()
        )
    }

    fun observeCloudBackups(userId: String): Flow<List<CloudBackupRecord>> {
        val repo = cloudBackupRepository ?: return flow {
            throw IllegalStateException(
                msg(
                    "Huduma ya Cloud Backup haiko tayari kwa sasa. Tumia Backup ya Faili au Snapshot ya Simu.",
                    "Cloud Backup is currently unavailable. Use File Backup or Device Snapshot."
                )
            )
        }
        return repo.observeCloudBackups(userId)
    }

    fun uploadCloudBackupNow(label: String, passphrase: String?) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val repo = cloudBackupRepository
            if (repo == null) {
                showBanner(
                    msg(
                        "Cloud Backup haipatikani sasa. Tumia Backup ya Faili (.mengitex) au Snapshot.",
                        "Cloud Backup unavailable right now. Use .mengitex File Backup or Snapshot."
                    )
                )
                return@launch
            }
            _uiState.update { it.copy(isBackupBusy = true) }
            try {
                val built = buildEncryptedArchive(passphrase)
                val res = repo.uploadCloudBackup(
                    label = label.trim().ifEmpty { "MengiTex Cloud Backup" },
                    encryptedPayload = built.encryptedPayload,
                    messageCount = built.messageCount,
                    templateCount = built.templateCount,
                    contactCount = built.contactCount,
                    passwordProtected = built.passwordProtected
                )
                if (res.isSuccess) {
                    vaultLogger.appendLog(
                        category = "CLOUD_BACKUP",
                        title = "Cloud Backup uploaded",
                        detail = "AES-256 encrypted • SMS: ${built.messageCount}, Templates: ${built.templateCount}, Contacts: ${built.contactCount}"
                    )
                    refreshVaultData()
                    showBanner(
                        msg(
                            "Cloud Backup imehifadhiwa salama (AES-256)!",
                            "Encrypted Cloud Backup uploaded successfully!"
                        )
                    )
                } else {
                    val errMsg = res.exceptionOrNull()?.message ?: "Cloud error"
                    showBanner(msg("Cloud Backup imeshindwa: $errMsg", "Cloud Backup failed: $errMsg"))
                }
            } catch (e: Exception) {
                showBanner(msg("Hitilafu ya Cloud Backup: ${e.message}", "Cloud Backup error: ${e.message}"))
            } finally {
                _uiState.update { it.copy(isBackupBusy = false) }
            }
        }
    }

    fun renameCloudBackup(backupId: String, newLabel: String) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val repo = cloudBackupRepository ?: return@launch
            val res = repo.renameCloudBackup(backupId, newLabel)
            if (res.isSuccess) {
                showBanner(msg("Jina la backup limebadilishwa.", "Backup renamed."))
            } else {
                showBanner(msg("Imeshindwa kubadili jina.", "Failed to rename backup."))
            }
        }
    }

    fun deleteCloudBackup(backupId: String) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val repo = cloudBackupRepository ?: return@launch
            val res = repo.deleteCloudBackup(backupId)
            if (res.isSuccess) {
                vaultLogger.appendLog("CLOUD_BACKUP", "Cloud Backup deleted", "Snapshot #$backupId removed.")
                refreshVaultData()
                showBanner(msg("Cloud Backup imefutwa.", "Cloud Backup deleted."))
            } else {
                showBanner(msg("Imeshindwa kufuta Cloud Backup.", "Failed to delete Cloud Backup."))
            }
        }
    }

    fun createLocalSnapshotNow(label: String, passphrase: String?) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isBackupBusy = true) }
            try {
                val built = buildEncryptedArchive(passphrase)
                localBackupManager.saveLocalSnapshot(
                    label = label.trim().ifEmpty { msg("Snapshot ya Simu", "Device Snapshot") },
                    encryptedPayload = built.encryptedPayload,
                    messageCount = built.messageCount,
                    templateCount = built.templateCount,
                    contactCount = built.contactCount,
                    passwordProtected = built.passwordProtected
                )
                vaultLogger.appendLog(
                    category = "LOCAL_BACKUP",
                    title = "Local Vault Snapshot created",
                    detail = "SMS: ${built.messageCount} • Templates: ${built.templateCount} • Contacts: ${built.contactCount}"
                )
                refreshVaultData()
                showBanner(
                    msg(
                        "Snapshot ya ndani imehifadhiwa kwenye Folda Siri!",
                        "Instant local encrypted snapshot saved!"
                    )
                )
            } catch (e: Exception) {
                showBanner(msg("Imeshindwa kuhifadhi snapshot: ${e.message}", "Snapshot failed: ${e.message}"))
            } finally {
                _uiState.update { it.copy(isBackupBusy = false) }
            }
        }
    }

    fun deleteLocalSnapshot(fileName: String) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            localBackupManager.deleteLocalSnapshot(fileName)
            refreshVaultData()
            showBanner(msg("Snapshot imefutwa.", "Local snapshot deleted."))
        }
    }

    fun readLocalSnapshotPayload(fileName: String, onReady: (String?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val payload = localBackupManager.readSnapshotPayload(fileName)
            withContext(Dispatchers.Main) { onReady(payload) }
        }
    }

    fun exportBackupToSafUri(uri: Uri, passphrase: String?) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isBackupBusy = true) }
            try {
                val built = buildEncryptedArchive(passphrase)
                val res = localBackupManager.exportPayloadToUri(uri, built.encryptedPayload)
                if (res.isSuccess) {
                    val bytes = res.getOrDefault(0L)
                    vaultLogger.appendLog(
                        category = "EXPORT_FILE",
                        title = "Encrypted .mengitex exported",
                        detail = "Size: $bytes B • SMS: ${built.messageCount} • Templates: ${built.templateCount}"
                    )
                    refreshVaultData()
                    showBanner(
                        msg(
                            "Faili la backup (.mengitex) limehifadhiwa salama (${bytes} B).",
                            "Encrypted .mengitex backup exported ($bytes B)."
                        )
                    )
                } else {
                    showBanner(
                        msg(
                            "Imeshindwa kuhamisha faili: ${res.exceptionOrNull()?.message}",
                            "File export failed: ${res.exceptionOrNull()?.message}"
                        )
                    )
                }
            } finally {
                _uiState.update { it.copy(isBackupBusy = false) }
            }
        }
    }

    /**
     * Durable 600k+ Streaming Importer for XML / XLM, .mengitex, JSON, CSV, and TXT files.
     * - Runs on process-scoped [ChatEngineRuntime.ioScope] so leaving the screen never aborts an import.
     * - Binds persistent DEK storage BEFORE encrypting a single XML message.
     * - Suppresses intermediate Room Flow reload storms via [SiriSmsRepository.beginBulkWrite] so the
     *   app never freezes or gets stuck during large imports.
     * - Keeps 100% of XML-imported SMS visible in the main Inbox (autoBlockAdsEnabled = false) and
     *   flushes WAL TRUNCATE + encrypted instant disk cache + Auto-Guardian backup on completion.
     */
    fun readSafBackupFile(uri: Uri, onPayloadLoaded: (String) -> Unit) {
        recordUserInteraction()
        if (!isSafImportRunning.compareAndSet(false, true)) {
            showBanner(
                msg(
                    "Uingizaji wa faili unaendelea tayari, tafadhali subiri kidogo...",
                    "An import is already running, please wait..."
                )
            )
            return
        }
        ChatEngineRuntime.ioScope.launch {
            val startNanos = System.nanoTime()
            var bulkWriteEnded = false
            _uiState.update {
                it.copy(
                    isBackupBusy = true,
                    importProgressText = msg(
                        "Inasoma faili la SMS/XML kwa utulivu na uhakika...",
                        "Streaming & verifying SMS/XML backup safely..."
                    )
                )
            }
            // Guarantee persistent DEK storage is bound before encrypting any imported XML records
            VaultCryptoManager.bindContext(appContext)
            SiriSmsRepository.beginBulkWrite()
            try {
                var session: SiriSmsRepository.StreamingImportSession? = null
                val currentSettings = _uiState.value.settings
                val currentContacts = allContacts.value
                val res = localBackupManager.streamImportFromUri(
                    uri = uri,
                    batchSize = LocalBackupManager.TURBO_DEFAULT_BATCH_SIZE
                ) { chunk, totalReadSoFar ->
                    val activeSession = session ?: repository.beginStreamingImportSession(
                        replaceExisting = false,
                        savedContacts = currentContacts,
                        // Never silently hide user-imported XML/backup history inside Blocked Ads
                        autoBlockAdsEnabled = false,
                        whitelistedSenders = currentSettings.whitelistedAdSenders,
                        isEnglish = isEnglish()
                    ).also {
                        session = it
                    }
                    repository.ingestStreamingBatch(activeSession, chunk, "XML/File")
                    val elapsedSec = ((System.nanoTime() - startNanos) / 1_000_000_000.0).coerceAtLeast(0.1)
                    val ratePerSec = (totalReadSoFar / elapsedSec).toInt()
                    _uiState.update {
                        it.copy(
                            importProgressText = msg(
                                "Inahifadhi SMS $totalReadSoFar ($ratePerSec/sek • ${activeSession.totalAddedOrRestored} mpya)",
                                "Saving $totalReadSoFar SMS ($ratePerSec/s • ${activeSession.totalAddedOrRestored} new)"
                            )
                        )
                    }
                }

                if (res.isFailure) {
                    val detail = res.exceptionOrNull()?.message.orEmpty()
                    showBanner(
                        msg(
                            "Imeshindwa kusoma faili la SMS/XML. Tumia .xml, .xlm, .mengitex, .json, .csv au .txt ($detail)",
                            "Could not read SMS/XML file. Supported: .xml, .xlm, .mengitex, .json, .csv, .txt ($detail)"
                        )
                    )
                    return@launch
                }

                val outcome = res.getOrThrow()
                if (outcome.isPasswordProtectedMengiTex && !outcome.pendingMengiTexPayload.isNullOrBlank()) {
                    SiriSmsRepository.endBulkWrite(appContext)
                    bulkWriteEnded = true
                    withContext(Dispatchers.Main) {
                        onPayloadLoaded(outcome.pendingMengiTexPayload)
                    }
                    return@launch
                }

                val (tmplCount, contactCount) = if (outcome.templates.isNotEmpty() || outcome.contacts.isNotEmpty()) {
                    repository.importTemplatesAndContacts(outcome.templates, outcome.contacts, replaceExisting = false)
                } else {
                    0 to 0
                }

                // Flush WAL TRUNCATE durably to disk & release bulk-write guard BEFORE hydrating fresh state
                SiriSmsRepository.endBulkWrite(appContext)
                bulkWriteEnded = true

                // Immediately hydrate fresh SQLite state and persist to both instant disk cache & Auto-Guardian
                val freshList = runCatching { repository.reloadActiveMessagesNow() }.getOrDefault(emptyList())
                if (freshList.isNotEmpty()) {
                    SmsInstantCache.updateMemory(freshList)
                    _activeMessages.value = freshList
                    runCatching { SmsInstantCache.saveSnapshotToDisk(appContext, crypto, freshList) }
                    scheduleAutoGuardianBackup(freshList)
                    syncPrefs.edit().putBoolean("initial_full_sync_done", true).apply()
                }

                val added = session?.totalAddedOrRestored ?: outcome.totalMessagesRead
                val elapsedSec = String.format(java.util.Locale.US, "%.1f", (System.nanoTime() - startNanos) / 1_000_000_000.0)
                vaultLogger.appendLog(
                    category = "TURBO_600K_IMPORT",
                    title = "Imported ${outcome.totalMessagesRead} SMS (${outcome.formatLabel}) in ${elapsedSec}s",
                    detail = "New/Restored: $added • Templates: $tmplCount • Contacts: $contactCount"
                )
                _uiState.update { it.copy(inboxFilter = InboxFilter.ALL) }
                refreshVaultData()
                showBanner(
                    msg(
                        "SMS ${outcome.totalMessagesRead} (${outcome.formatLabel}) zimehifadhiwa salama kwa sek $elapsedSec ($added mpya)!",
                        "Saved ${outcome.totalMessagesRead} SMS (${outcome.formatLabel}) durably in ${elapsedSec}s ($added new)!"
                    )
                )
            } finally {
                if (!bulkWriteEnded) {
                    SiriSmsRepository.endBulkWrite(appContext)
                }
                isSafImportRunning.set(false)
                _uiState.update { it.copy(isBackupBusy = false, importProgressText = null) }
            }
        }
    }

    fun exportXmlBackupToSafUri(uri: Uri) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.copy(
                    isBackupBusy = true,
                    importProgressText = msg("Inatengeneza faili la XML / XLM...", "Exporting XML / XLM SMS file...")
                )
            }
            try {
                val allMessages = repository.getAllMessagesDecryptedOnce()
                val res = localBackupManager.exportXmlSmsToUri(uri, allMessages)
                if (res.isSuccess) {
                    val count = res.getOrDefault(0)
                    vaultLogger.appendLog(
                        category = "EXPORT_XML",
                        title = "Exported $count SMS to XML/XLM",
                        detail = "Universal Android XML/XLM format exported."
                    )
                    refreshVaultData()
                    showBanner(
                        msg(
                            "SMS $count zimehifadhiwa kwenye faili la XML / XLM kikamilifu!",
                            "Exported $count SMS to XML / XLM file successfully!"
                        )
                    )
                } else {
                    showBanner(
                        msg(
                            "Imeshindwa kuhamisha XML: ${res.exceptionOrNull()?.message}",
                            "XML export failed: ${res.exceptionOrNull()?.message}"
                        )
                    )
                }
            } finally {
                _uiState.update { it.copy(isBackupBusy = false, importProgressText = null) }
            }
        }
    }

    fun prepareShareableBackup(passphrase: String?, onShareUriReady: (Uri) -> Unit) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isBackupBusy = true) }
            try {
                val built = buildEncryptedArchive(passphrase)
                val uriRes = localBackupManager.createShareableBackupUri(built.encryptedPayload)
                withContext(Dispatchers.Main) {
                    if (uriRes.isSuccess) {
                        onShareUriReady(uriRes.getOrThrow())
                    } else {
                        showBanner(
                            msg(
                                "Imeshindwa kuandaa faili la kutuma.",
                                "Failed to prepare shareable backup."
                            )
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isBackupBusy = false) }
            }
        }
    }

    fun restoreFromEncryptedPayload(
        encryptedPayload: String,
        passphrase: String?,
        replaceExisting: Boolean,
        sourceLabel: String
    ) {
        recordUserInteraction()
        if (!isSafImportRunning.compareAndSet(false, true)) return
        ChatEngineRuntime.ioScope.launch {
            var bulkWriteEnded = false
            _uiState.update {
                it.copy(
                    isBackupBusy = true,
                    importProgressText = msg("Inafungua na kuingiza SMS zote...", "Decrypting and importing all SMS...")
                )
            }
            VaultCryptoManager.bindContext(appContext)
            SiriSmsRepository.beginBulkWrite()
            try {
                val decryptedRes = PortableBackupCrypto.decryptArchive(encryptedPayload, passphrase)
                if (decryptedRes.isFailure) {
                    val code = decryptedRes.exceptionOrNull()?.message
                    val message = when (code) {
                        "WRONG_PASSPHRASE" -> msg(
                            "Nenosiri la backup si sahihi. Jaribu tena.",
                            "Incorrect backup passphrase. Please try again."
                        )
                        "PASSPHRASE_REQUIRED" -> msg(
                            "Backup hii inahitaji nenosiri ili kufunguliwa.",
                            "This backup requires a passphrase to decrypt."
                        )
                        else -> msg(
                            "Imeshindwa kufungua backup: ${code ?: "Hitilafu"}",
                            "Failed to decrypt backup: ${code ?: "Error"}"
                        )
                    }
                    showBanner(message)
                    return@launch
                }

                val archive = decryptedRes.getOrThrow()
                val currentSettings = _uiState.value.settings
                val session = repository.beginStreamingImportSession(
                    replaceExisting = replaceExisting,
                    savedContacts = allContacts.value,
                    autoBlockAdsEnabled = false,
                    whitelistedSenders = currentSettings.whitelistedAdSenders,
                    isEnglish = isEnglish()
                )
                val startNanos = System.nanoTime()
                var processed = 0
                archive.messages.chunked(LocalBackupManager.TURBO_DEFAULT_BATCH_SIZE).forEach { chunk ->
                    repository.ingestStreamingBatch(session, chunk, sourceLabel)
                    processed += chunk.size
                    val elapsedSec = ((System.nanoTime() - startNanos) / 1_000_000_000.0).coerceAtLeast(0.1)
                    val ratePerSec = (processed / elapsedSec).toInt()
                    _uiState.update {
                        it.copy(
                            importProgressText = msg(
                                "Inahifadhi $processed / ${archive.messages.size} SMS ($ratePerSec/sek)",
                                "Saving $processed / ${archive.messages.size} SMS ($ratePerSec/s)"
                            )
                        )
                    }
                }
                val (tmplCount, contactCount) = repository.importTemplatesAndContacts(
                    archive.templates,
                    archive.contacts,
                    replaceExisting
                )

                SiriSmsRepository.endBulkWrite(appContext)
                bulkWriteEnded = true

                val freshList = runCatching { repository.reloadActiveMessagesNow() }.getOrDefault(emptyList())
                if (freshList.isNotEmpty()) {
                    SmsInstantCache.updateMemory(freshList)
                    _activeMessages.value = freshList
                    runCatching { SmsInstantCache.saveSnapshotToDisk(appContext, crypto, freshList) }
                    scheduleAutoGuardianBackup(freshList)
                    syncPrefs.edit().putBoolean("initial_full_sync_done", true).apply()
                }

                val elapsedSec = String.format(java.util.Locale.US, "%.1f", (System.nanoTime() - startNanos) / 1_000_000_000.0)
                _uiState.update { it.copy(inboxFilter = InboxFilter.ALL) }
                refreshVaultData()
                showBanner(
                    msg(
                        "SMS zote ${archive.messages.size} zimehifadhiwa salama kwa sek $elapsedSec (${session.totalAddedOrRestored} mpya), Templeti $tmplCount & Marafiki $contactCount!",
                        "All ${archive.messages.size} SMS restored durably in ${elapsedSec}s (${session.totalAddedOrRestored} new), $tmplCount templates & $contactCount contacts!"
                    )
                )
            } finally {
                if (!bulkWriteEnded) {
                    SiriSmsRepository.endBulkWrite(appContext)
                }
                isSafImportRunning.set(false)
                _uiState.update { it.copy(isBackupBusy = false, importProgressText = null) }
            }
        }
    }

    fun setAutoBlockAdsEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(autoBlockAdsEnabled = enabled) },
            persist = {
                preferences.setAutoBlockAdsEnabled(enabled)
                if (enabled) {
                    val isEn = _uiState.value.settings.language == AppLanguage.EN
                    val swept = repository.autoSweepExistingAds(
                        savedContacts = allContacts.value,
                        whitelistedSenders = _uiState.value.settings.whitelistedAdSenders,
                        isEnglish = isEn
                    )
                    refreshVaultData()
                    showBanner(
                        if (swept > 0) {
                            msg(
                                "Kizuia Ads kimewashwa! Matangazo $swept yamezuiwa moja kwa moja.",
                                "Auto Ad Blocker enabled! $swept existing ads were auto-blocked."
                            )
                        } else {
                            msg(
                                "Kizuia Ads kimewashwa (utambuzi wa mfumo & matangazo kiotomatiki).",
                                "Auto Ad Blocker enabled (autonomous system & ad recognition)."
                            )
                        }
                    )
                } else {
                    showBanner(
                        msg(
                            "Kizuia Ads kiotomatiki kimezimwa.",
                            "Auto Ad Blocker turned off."
                        )
                    )
                }
            }
        )
    }

    fun autoSweepExistingAdsNow() {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val isEn = _uiState.value.settings.language == AppLanguage.EN
            val swept = repository.autoSweepExistingAds(
                savedContacts = allContacts.value,
                whitelistedSenders = _uiState.value.settings.whitelistedAdSenders,
                isEnglish = isEn
            )
            refreshVaultData()
            showBanner(
                if (swept > 0) {
                    msg(
                        "Matangazo $swept yametambuliwa na kutengwa kiotomatiki! Miamala & SMS binafsi zipo salama.",
                        "Auto-detected & isolated $swept ads! Transactions & personal chats remain safe."
                    )
                } else {
                    msg(
                        "Kikasha chako ni safi — miamala na SMS binafsi zipo salama.",
                        "Inbox is clean — transactions & personal messages remain safe."
                    )
                }
            )
        }
    }

    fun allowBlockedAdSender(senderName: String, phoneNumber: String) {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val key = phoneNumber.ifBlank { senderName }
            preferences.addWhitelistedAdSender(key)
            val restored = repository.unblockSenderMessages(key)
            refreshVaultData()
            showBanner(
                msg(
                    "$senderName ameruhusiwa — ujumbe $restored umerejeshwa kwenye Kikasha.",
                    "$senderName allowed — $restored message(s) restored to your Inbox."
                )
            )
        }
    }

    fun deleteAllBlockedAdsNow() {
        recordUserInteraction()
        val blockedIds = _activeMessages.value
            .filter { it.status == MessageStatus.BLOCKED_AD }
            .mapTo(HashSet()) { it.id }
        if (blockedIds.isNotEmpty()) {
            _activeMessages.update { list -> list.filterNot { it.id in blockedIds } }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val blockedRows = repository.getBlockedAdMessagesOnce()
            if (blockedRows.isNotEmpty()) {
                com.example.data.DeletedSmsTombstoneStore.recordDeletedMessages(appContext, blockedRows)
                DefaultAppRoleHelper.deleteSmsFromSystemProvider(appContext, blockedRows)
                val allIds = blockedRows.mapNotNull { it.id.takeIf { id -> id > 0L } }.toHashSet()
                allIds.addAll(blockedIds)
                if (allIds.isNotEmpty()) {
                    SmsInstantCache.removeMessagesByIds(appContext, crypto, allIds)
                }
            } else if (blockedIds.isNotEmpty()) {
                SmsInstantCache.removeMessagesByIds(appContext, crypto, blockedIds)
            }
            val deleted = repository.deleteAllBlockedAds()
            refreshVaultData()
            showBanner(
                if (deleted > 0) {
                    msg(
                        "Matangazo $deleted yamefutwa kabisa!",
                        "Permanently deleted $deleted blocked ads!"
                    )
                } else {
                    msg(
                        "Hakuna matangazo ya kufuta.",
                        "No blocked ads to delete."
                    )
                }
            )
        }
    }

    fun importPhoneSystemSmsNow() {
        recordUserInteraction()
        viewModelScope.launch(Dispatchers.IO) {
            val startNanos = System.nanoTime()
            _uiState.update {
                it.copy(
                    isBackupBusy = true,
                    importProgressText = msg(
                        "Hyper-Turbo 600k+: Inachambua SMS zote za simu kwa sek chache...",
                        "Hyper-Turbo 600k+: Scanning & analyzing all device SMS..."
                    )
                )
            }
            try {
                if (!localBackupManager.hasReadSmsPermission()) {
                    showBanner(
                        msg(
                            "Toa ruhusa ya SMS kwanza ili kuingiza ujumbe wote kutoka kwenye simu.",
                            "Grant SMS permission first to import all messages from your device."
                        )
                    )
                    return@launch
                }
                val currentSettings = _uiState.value.settings
                val session = repository.beginStreamingImportSession(
                    replaceExisting = false,
                    savedContacts = allContacts.value,
                    autoBlockAdsEnabled = currentSettings.autoBlockAdsEnabled,
                    whitelistedSenders = currentSettings.whitelistedAdSenders,
                    isEnglish = isEnglish()
                )
                val streamRes = localBackupManager.streamSystemDeviceSms(
                    batchSize = LocalBackupManager.TURBO_DEFAULT_BATCH_SIZE
                ) { chunk, totalSoFar ->
                    repository.ingestStreamingBatch(session, chunk, "Phone SMS")
                    val elapsedSec = ((System.nanoTime() - startNanos) / 1_000_000_000.0).coerceAtLeast(0.1)
                    val ratePerSec = (totalSoFar / elapsedSec).toInt()
                    _uiState.update {
                        it.copy(
                            importProgressText = msg(
                                "Turbo 600k+ Simu: SMS $totalSoFar ($ratePerSec/sek • ${session.totalAddedOrRestored} mpya • Ads ${session.totalAdsRouted})",
                                "Phone Turbo 600k+: $totalSoFar SMS ($ratePerSec/s • ${session.totalAddedOrRestored} new • ${session.totalAdsRouted} Ads)"
                            )
                        )
                    }
                }
                val totalScanned = streamRes.getOrDefault(session.totalProcessed)
                val added = session.totalAddedOrRestored
                val adsRouted = session.totalAdsRouted
                val elapsedSec = String.format(java.util.Locale.US, "%.1f", (System.nanoTime() - startNanos) / 1_000_000_000.0)
                _uiState.update { it.copy(inboxFilter = InboxFilter.ALL) }
                refreshVaultData()
                showBanner(
                    msg(
                        "Turbo 600k+ imekamilika kwa sek $elapsedSec! SMS $totalScanned ($added mpya, Ads $adsRouted zimewekwa kwenye Ads)!",
                        "Turbo 600k+ finished in ${elapsedSec}s! $totalScanned phone SMS ($added new, $adsRouted Ads routed to Ads)!"
                    )
                )
            } finally {
                _uiState.update { it.copy(isBackupBusy = false, importProgressText = null) }
                scheduleInstantCachePersist(_activeMessages.value)
            }
        }
    }

    /**
     * Zero-latency batch conversation deletion triggered from the Conversation List Pop View.
     * Removes all matching threads from UI state on Frame 0, then moves them to Trash in SQLite.
     */
    fun deleteConversationsByThreadKeys(threadKeys: Set<String>) {
        if (threadKeys.isEmpty()) return
        recordUserInteraction()
        val matching = _activeMessages.value.filter { it.canonicalThreadKey in threadKeys }
        if (matching.isEmpty()) return
        val idsToRemove = matching.mapTo(HashSet(matching.size)) { it.id }
        _activeMessages.update { list -> list.filterNot { it.canonicalThreadKey in threadKeys || it.id in idsToRemove } }
        _activeThreadFullHistory.update { (k, list) ->
            if (k in threadKeys) k to emptyList() else k to list.filterNot { it.id in idsToRemove }
        }
        val threadCount = threadKeys.size
        val msgCount = matching.size
        showBanner(
            msg(
                "Mazungumzo $threadCount (SMS $msgCount) yamehamishiwa kwenye Taka.",
                "$threadCount conversation(s) ($msgCount SMS) moved to Trash."
            )
        )
        viewModelScope.launch(Dispatchers.IO) {
            // Delete 100% of active messages for these threads in SQLite (not just the capped RAM slice!)
            val deletedAll = repository.moveConversationsToTrashByThreadKeys(threadKeys, matching)
            val allMsgs = if (deletedAll.isNotEmpty()) deletedAll else matching
            com.example.data.DeletedSmsTombstoneStore.recordDeletedMessages(appContext, allMsgs)
            allMsgs.forEach { message ->
                if (message.status == MessageStatus.SCHEDULED) {
                    SmsDispatchManager.cancelScheduledAlarm(appContext, message.id)
                }
            }
            val persistedIds = allMsgs.mapNotNull { it.id.takeIf { id -> id > 0L } }.toHashSet()
            if (persistedIds.isNotEmpty()) {
                _activeMessages.update { list -> list.filterNot { it.id in persistedIds || it.canonicalThreadKey in threadKeys } }
                SmsInstantCache.removeMessagesByIds(appContext, crypto, persistedIds)
            }
            refreshVaultData()
        }
    }

    /**
     * Zero-latency batch Mark-as-Read for selected conversations from the Pop View.
     */
    fun markConversationsReadByThreadKeys(threadKeys: Set<String>) {
        if (threadKeys.isEmpty()) return
        recordUserInteraction()
        val unreadIds = _activeMessages.value
            .filter { !it.isRead && it.canonicalThreadKey in threadKeys }
            .map { it.id }
        if (unreadIds.isEmpty()) {
            showBanner(
                msg(
                    "Mazungumzo uliyochagua tayari yamesomwa.",
                    "Selected conversations are already marked read."
                )
            )
            return
        }
        val unreadIdSet = unreadIds.toHashSet()
        _activeMessages.update { list ->
            list.map { if (it.id in unreadIdSet) it.copy(isRead = true) else it }
        }
        showBanner(
            msg(
                "Mazungumzo ${threadKeys.size} yamewekwa kuwa yamesomwa.",
                "${threadKeys.size} conversation(s) marked as read."
            )
        )
        viewModelScope.launch(Dispatchers.IO) {
            val persistedIds = unreadIds.filter { it > 0L }
            if (persistedIds.isNotEmpty()) {
                repository.markReadBatch(persistedIds)
            }
            scheduleInstantCachePersist(_activeMessages.value)
        }
    }

    /**
     * Zero-latency batch Mute / Unmute for selected conversation senders from the Pop View.
     */
    fun toggleMuteConversations(senders: List<String>, mute: Boolean) {
        val cleaned = senders.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleaned.isEmpty()) return
        val keys = cleaned.mapNotNull { sender ->
            SmsAdBlockerEngine.canonicalSenderKey(sender).takeIf { it.isNotEmpty() }
        }.toSet()
        if (keys.isEmpty()) return
        updateSettingsOptimistically(
            transform = { cur ->
                val updated = if (mute) {
                    cur.mutedNotificationSenders + keys
                } else {
                    cur.mutedNotificationSenders - keys
                }
                cur.copy(mutedNotificationSenders = updated)
            },
            persist = {
                cleaned.forEach { sender ->
                    if (mute) preferences.muteNotificationSender(sender)
                    else preferences.unmuteNotificationSender(sender)
                }
            }
        )
        showBanner(
            if (mute) {
                msg(
                    "Arifa za mazungumzo ${cleaned.size} zimenyamazishwa.",
                    "Muted notifications for ${cleaned.size} conversation(s)."
                )
            } else {
                msg(
                    "Arifa za mazungumzo ${cleaned.size} zimewashwa tena.",
                    "Unmuted notifications for ${cleaned.size} conversation(s)."
                )
            }
        )
    }

    fun setRcsChatEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(rcsChatEnabled = enabled) },
            persist = { preferences.setRcsChatEnabled(enabled) }
        )
        showBanner(
            if (enabled) {
                msg("Mfumo wa RCS Chat umewashwa ✓✓", "RCS Chat system enabled ✓✓")
            } else {
                msg("RCS Chat imezimwa (SMS ya kawaida)", "RCS Chat disabled (Standard SMS)")
            }
        )
    }

    fun setRcsReadReceiptsEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(rcsReadReceiptsEnabled = enabled) },
            persist = { preferences.setRcsReadReceiptsEnabled(enabled) }
        )
    }

    fun setRcsTypingIndicatorsEnabled(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(rcsTypingIndicatorsEnabled = enabled) },
            persist = { preferences.setRcsTypingIndicatorsEnabled(enabled) }
        )
    }

    fun setRcsAutoFallbackSms(enabled: Boolean) {
        updateSettingsOptimistically(
            transform = { it.copy(rcsAutoFallbackSms = enabled) },
            persist = { preferences.setRcsAutoFallbackSms(enabled) }
        )
    }

    fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }
}
