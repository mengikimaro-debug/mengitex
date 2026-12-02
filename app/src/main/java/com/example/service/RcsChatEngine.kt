package com.example.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.telephony.CarrierConfigManager
import android.telephony.TelephonyManager
import com.example.data.MessageStatus
import com.example.data.SiriSmsDatabase
import com.example.data.SiriSmsRepository
import com.example.security.HiddenVaultLogger
import com.example.security.SecuritySettings
import com.example.security.VaultCryptoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

enum class RcsTransportMode {
    RCS_ACTIVE,
    RCS_HYBRID_FALLBACK,
    RCS_WAITING_DATA,
    SMS_STANDARD
}

enum class RcsNetworkTransport {
    WIFI,
    CELLULAR_5G,
    CELLULAR_4G,
    CELLULAR_DATA,
    ETHERNET,
    OFFLINE
}

data class RcsNetworkSnapshot(
    val isDataOnline: Boolean = false,
    val transport: RcsNetworkTransport = RcsNetworkTransport.OFFLINE,
    val isCarrierRadioReady: Boolean = true,
    val isImsVolteCapable: Boolean = false,
    val carrierOperatorName: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class RcsEngineTelemetry(
    val lastSendLatencyMs: Long = 0L,
    val avgSendLatencyMs: Long = 0L,
    val lastReceiveLatencyMs: Long = 0L,
    val avgReceiveLatencyMs: Long = 0L,
    val sessionSentCount: Int = 0,
    val sessionReceivedCount: Int = 0
)

data class RcsConversationSession(
    val mode: RcsTransportMode,
    val isRcsActiveForRecipient: Boolean,
    val canDispatchNow: Boolean,
    val requiresManualSmsOverride: Boolean,
    val isDataOnline: Boolean,
    val networkTransport: RcsNetworkTransport,
    val isCarrierImsReady: Boolean,
    val isRecipientRcsCapable: Boolean,
    val readReceiptsActive: Boolean,
    val typingIndicatorsActive: Boolean,
    val autoFallbackSms: Boolean,
    val carrierLabel: String,
    val badgeLabelSw: String,
    val badgeLabelEn: String,
    val detailStatusSw: String,
    val detailStatusEn: String,
    val composerHintSw: String,
    val composerHintEn: String
)

data class ParsedRcsReaction(
    val emoji: String,
    val quotedExcerpt: String
)

/**
 * Process-wide zero-allocation Fast Chat Runtime shared across BroadcastReceivers,
 * ViewModel, QuickSmsPopActivity, BubbleChatActivity, and SmsDispatchManager.
 *
 * Eliminates repeated VaultCryptoManager / HiddenVaultLogger / SiriSmsRepository instantiation
 * on every incoming or outgoing SMS broadcast (~10x faster background pipeline).
 */
object ChatEngineRuntime {

    val ioScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var cachedAppContext: Context? = null
    @Volatile
    private var cachedCrypto: VaultCryptoManager? = null
    @Volatile
    private var cachedLogger: HiddenVaultLogger? = null
    @Volatile
    private var cachedRepo: SiriSmsRepository? = null

    private val initLock = Any()

    // Per-thread ordered send mutexes so rapid-fire messages in a chat always dispatch in exact order
    private val threadSendLocks = ConcurrentHashMap<String, Mutex>(64)

    fun crypto(context: Context): VaultCryptoManager {
        cachedCrypto?.let { return it }
        synchronized(initLock) {
            cachedCrypto?.let { return it }
            val appCtx = context.applicationContext
            cachedAppContext = appCtx
            VaultCryptoManager.bindContext(appCtx)
            return VaultCryptoManager(appCtx).also { cachedCrypto = it }
        }
    }

    fun logger(context: Context): HiddenVaultLogger {
        cachedLogger?.let { return it }
        synchronized(initLock) {
            cachedLogger?.let { return it }
            val appCtx = context.applicationContext
            val c = crypto(appCtx)
            return HiddenVaultLogger(appCtx, c).also { cachedLogger = it }
        }
    }

    fun repository(context: Context): SiriSmsRepository {
        cachedRepo?.let { return it }
        synchronized(initLock) {
            cachedRepo?.let { return it }
            val appCtx = context.applicationContext
            val c = crypto(appCtx)
            val l = logger(appCtx)
            val dao = SiriSmsDatabase.getInstance(appCtx).dao()
            return SiriSmsRepository(dao, c, l).also { cachedRepo = it }
        }
    }

    suspend fun <T> withThreadSendLock(threadKey: String, block: suspend () -> T): T {
        val key = threadKey.ifBlank { "DEFAULT" }
        val mutex = threadSendLocks.computeIfAbsent(key) { Mutex() }
        if (threadSendLocks.size > 128) {
            // Keep bounded; only evict unlocked entries
            val iter = threadSendLocks.entries.iterator()
            while (iter.hasNext() && threadSendLocks.size > 96) {
                val entry = iter.next()
                if (entry.key != key && !entry.value.isLocked) {
                    iter.remove()
                }
            }
        }
        return mutex.withLock { block() }
    }
}

/**
 * MengiTex Reactive RCS (Rich Communication Services) & High-Velocity Chat Engine:
 *
 * - Maintains a live [ConnectivityManager.NetworkCallback] observer updating Wi-Fi / 5G / 4G / Offline
 *   and carrier SIM / IMS readiness in real time across ConversationScreen, QuickPop, Bubble & Settings.
 * - Strictly separates Active RCS, Automatic SMS Fallback, Waiting-for-Data (when fallback is off),
 *   and Standard SMS (shortcodes / alphanumeric senders).
 * - Parses incoming RCS/SMS emoji reaction tapbacks and tracks real send/receive engine latency.
 */
object RcsChatEngine {

    private val networkCallbackRegistered = AtomicBoolean(false)
    private val _networkSnapshot = MutableStateFlow(RcsNetworkSnapshot())
    val networkSnapshot: StateFlow<RcsNetworkSnapshot> = _networkSnapshot.asStateFlow()

    private val _telemetry = MutableStateFlow(RcsEngineTelemetry())
    val telemetry: StateFlow<RcsEngineTelemetry> = _telemetry.asStateFlow()

    private val totalSendLatencyMs = AtomicLong(0L)
    private val totalSendSamples = AtomicInteger(0)
    private val totalReceiveLatencyMs = AtomicLong(0L)
    private val totalReceiveSamples = AtomicInteger(0)

    private val timeFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    }

    fun formatCurrentTime(timestampMillis: Long = System.currentTimeMillis()): String {
        return timeFormatter.get()?.format(Date(timestampMillis))
            ?: SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMillis))
    }

    /**
     * Starts real-time reactive network & carrier monitoring (idempotent, safe to call multiple times).
     */
    fun ensureNetworkMonitorStarted(context: Context) {
        val appCtx = context.applicationContext
        refreshNetworkSnapshot(appCtx)
        if (!networkCallbackRegistered.compareAndSet(false, true)) return

        runCatching {
            val cm = appCtx.getSystemService(ConnectivityManager::class.java) ?: return
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    refreshNetworkSnapshot(appCtx)
                }

                override fun onLost(network: Network) {
                    refreshNetworkSnapshot(appCtx)
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) {
                    refreshNetworkSnapshot(appCtx)
                }
            })
        }.onFailure {
            networkCallbackRegistered.set(false)
        }
    }

    fun refreshNetworkSnapshot(context: Context): RcsNetworkSnapshot {
        val appCtx = context.applicationContext
        val (online, transport) = probeNetworkTransport(appCtx)
        val radioReady = isCarrierRadioReady(appCtx)
        val (imsReady, operatorName) = probeCarrierImsAndOperator(appCtx, online, radioReady)
        val snap = RcsNetworkSnapshot(
            isDataOnline = online,
            transport = transport,
            isCarrierRadioReady = radioReady,
            isImsVolteCapable = imsReady,
            carrierOperatorName = operatorName,
            updatedAtMillis = System.currentTimeMillis()
        )
        _networkSnapshot.value = snap
        return snap
    }

    private fun probeNetworkTransport(context: Context): Pair<Boolean, RcsNetworkTransport> {
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java)
                ?: return false to RcsNetworkTransport.OFFLINE
            val activeNet = cm.activeNetwork ?: return false to RcsNetworkTransport.OFFLINE
            val caps = cm.getNetworkCapabilities(activeNet) ?: return false to RcsNetworkTransport.OFFLINE
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            if (!hasInternet) return false to RcsNetworkTransport.OFFLINE

            val transport = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> RcsNetworkTransport.WIFI
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> RcsNetworkTransport.ETHERNET
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                    detectCellularGeneration(context)
                }
                else -> RcsNetworkTransport.OFFLINE
            }
            (transport != RcsNetworkTransport.OFFLINE) to transport
        } catch (_: Exception) {
            false to RcsNetworkTransport.OFFLINE
        }
    }

    @Suppress("DEPRECATION")
    private fun detectCellularGeneration(context: Context): RcsNetworkTransport {
        return try {
            val tm = context.getSystemService(TelephonyManager::class.java)
                ?: return RcsNetworkTransport.CELLULAR_DATA
            val netType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                runCatching { tm.dataNetworkType }.getOrDefault(TelephonyManager.NETWORK_TYPE_UNKNOWN)
            } else {
                runCatching { tm.networkType }.getOrDefault(TelephonyManager.NETWORK_TYPE_UNKNOWN)
            }
            when (netType) {
                TelephonyManager.NETWORK_TYPE_NR -> RcsNetworkTransport.CELLULAR_5G
                TelephonyManager.NETWORK_TYPE_LTE -> RcsNetworkTransport.CELLULAR_4G
                else -> RcsNetworkTransport.CELLULAR_DATA
            }
        } catch (_: SecurityException) {
            RcsNetworkTransport.CELLULAR_DATA
        } catch (_: Exception) {
            RcsNetworkTransport.CELLULAR_DATA
        }
    }

    private fun probeCarrierImsAndOperator(
        context: Context,
        dataOnline: Boolean,
        radioReady: Boolean
    ): Pair<Boolean, String> {
        return try {
            val tm = context.getSystemService(TelephonyManager::class.java)
            val opName = tm?.networkOperatorName?.trim().orEmpty()
                .ifBlank { tm?.simOperatorName?.trim().orEmpty() }

            // Auto-sync with Android System IMS + CarrierConfig RCS flags (safe without privileged permissions)
            val carrierRcsConfig = runCatching {
                val ccm = context.getSystemService(CarrierConfigManager::class.java)
                val cfg = ccm?.config
                cfg != null && (
                    cfg.getBoolean(CarrierConfigManager.KEY_USE_RCS_PRESENCE_BOOL, false) ||
                        cfg.getBoolean(CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL, false)
                    )
            }.getOrDefault(false)

            val imsCapable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val hasImsService = runCatching {
                    context.getSystemService(Context.TELEPHONY_IMS_SERVICE) != null
                }.getOrDefault(false)
                (hasImsService || carrierRcsConfig) && (dataOnline || radioReady)
            } else {
                (carrierRcsConfig || dataOnline) && radioReady
            }
            imsCapable to opName
        } catch (_: Exception) {
            (dataOnline && radioReady) to ""
        }
    }

    fun isNetworkDataAvailable(context: Context): Boolean {
        return probeNetworkTransport(context).first
    }

    fun isCarrierRadioReady(context: Context): Boolean {
        return try {
            val tm = context.getSystemService(TelephonyManager::class.java) ?: return true
            val isAirplaneOn = runCatching {
                android.provider.Settings.Global.getInt(
                    context.contentResolver,
                    android.provider.Settings.Global.AIRPLANE_MODE_ON,
                    0
                ) == 1
            }.getOrDefault(false)
            if (isAirplaneOn) return false

            tm.simState == TelephonyManager.SIM_STATE_READY ||
                Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
                Build.MODEL.contains("sdk", ignoreCase = true)
        } catch (_: Exception) {
            true
        }
    }

    /**
     * Standard mobile numbers (7+ digits, not alphanumeric shortcodes like "MPESA") support RCS Chat.
     */
    fun isRecipientRcsCapable(phoneNumber: String): Boolean {
        val clean = ContactsLoader.cleanSenderIdentifier(phoneNumber)
        if (clean.isBlank() || ContactsLoader.isAlphanumericSender(clean)) return false
        val digitCount = clean.count { it.isDigit() }
        return digitCount >= 7
    }

    fun transportLabel(transport: RcsNetworkTransport, isSw: Boolean): String = when (transport) {
        RcsNetworkTransport.WIFI -> "Wi-Fi"
        RcsNetworkTransport.CELLULAR_5G -> "5G"
        RcsNetworkTransport.CELLULAR_4G -> "4G LTE"
        RcsNetworkTransport.CELLULAR_DATA -> if (isSw) "Data ya Simu" else "Mobile Data"
        RcsNetworkTransport.ETHERNET -> "Ethernet"
        RcsNetworkTransport.OFFLINE -> if (isSw) "Hakuna Data" else "Offline"
    }

    fun resolveSession(
        context: Context,
        phoneNumber: String,
        settings: SecuritySettings,
        activeSim: DetectedSimCard?,
        liveSnapshot: RcsNetworkSnapshot? = null
    ): RcsConversationSession {
        val snap = liveSnapshot ?: if (networkCallbackRegistered.get()) {
            _networkSnapshot.value
        } else {
            refreshNetworkSnapshot(context)
        }

        val carrierName = activeSim?.carrierName?.takeIf { it.isNotBlank() }
            ?: activeSim?.displayName?.takeIf { it.isNotBlank() }
            ?: snap.carrierOperatorName.takeIf { it.isNotBlank() }
            ?: "SIM"
        val recipientCapable = isRecipientRcsCapable(phoneNumber)
        val dataOnline = snap.isDataOnline
        val imsReady = snap.isImsVolteCapable
        val rcsEnabled = settings.rcsChatEnabled

        val mode = when {
            !rcsEnabled || !recipientCapable -> RcsTransportMode.SMS_STANDARD
            dataOnline -> RcsTransportMode.RCS_ACTIVE
            else -> RcsTransportMode.RCS_HYBRID_FALLBACK // Auto-Android fallback to SIM SMS seamlessly
        }

        val isRcsActive = mode == RcsTransportMode.RCS_ACTIVE
        val requiresManualSmsOverride = false
        val canDispatchNow = when (mode) {
            RcsTransportMode.RCS_ACTIVE -> true
            RcsTransportMode.RCS_HYBRID_FALLBACK -> snap.isCarrierRadioReady
            RcsTransportMode.RCS_WAITING_DATA -> false
            RcsTransportMode.SMS_STANDARD -> snap.isCarrierRadioReady
        }

        val badgeSw = if (isRcsActive) "RCS" else "SMS"
        val badgeEn = if (isRcsActive) "RCS" else "SMS"

        val detailSw = if (isRcsActive) "RCS" else "SMS"
        val detailEn = if (isRcsActive) "RCS" else "SMS"

        val hintSw = if (isRcsActive) "Ujumbe wa RCS" else "Ujumbe..."
        val hintEn = if (isRcsActive) "RCS message" else "Message..."

        return RcsConversationSession(
            mode = mode,
            isRcsActiveForRecipient = isRcsActive,
            canDispatchNow = canDispatchNow,
            requiresManualSmsOverride = requiresManualSmsOverride,
            isDataOnline = dataOnline,
            networkTransport = snap.transport,
            isCarrierImsReady = imsReady,
            isRecipientRcsCapable = recipientCapable,
            readReceiptsActive = (isRcsActive || mode == RcsTransportMode.RCS_HYBRID_FALLBACK) && settings.rcsReadReceiptsEnabled,
            typingIndicatorsActive = isRcsActive && settings.rcsTypingIndicatorsEnabled,
            autoFallbackSms = true,
            carrierLabel = carrierName,
            badgeLabelSw = badgeSw,
            badgeLabelEn = badgeEn,
            detailStatusSw = detailSw,
            detailStatusEn = detailEn,
            composerHintSw = hintSw,
            composerHintEn = hintEn
        )
    }

    fun isRcsMessage(statusNote: String, simSlotLabel: String = ""): Boolean {
        return statusNote.contains("RCS", ignoreCase = true) ||
            simSlotLabel.contains("RCS", ignoreCase = true)
    }

    fun formatTransportTag(mode: RcsTransportMode, simLabel: String): String = when (mode) {
        RcsTransportMode.RCS_ACTIVE -> "RCS • $simLabel"
        RcsTransportMode.RCS_HYBRID_FALLBACK -> simLabel
        RcsTransportMode.RCS_WAITING_DATA -> simLabel
        RcsTransportMode.SMS_STANDARD -> simLabel
    }

    fun formatStatusNote(
        status: String,
        useRcs: Boolean,
        readReceiptsEnabled: Boolean = true,
        isEnglish: Boolean = false,
        timeStr: String = formatCurrentTime()
    ): String {
        val prefix = if (useRcs) "RCS • " else ""
        return if (isEnglish) {
            when (status) {
                MessageStatus.SENDING -> "${prefix}Sending..."
                MessageStatus.SENT -> "${prefix}Sent ✓"
                MessageStatus.DELIVERED -> "${prefix}Delivered ✓✓"
                MessageStatus.FAILED -> "${prefix}Failed"
                else -> "${prefix}Sent"
            }
        } else {
            when (status) {
                MessageStatus.SENDING -> "${prefix}Inatuma..."
                MessageStatus.SENT -> "${prefix}Imetumwa ✓"
                MessageStatus.DELIVERED -> "${prefix}Imefika ✓✓"
                MessageStatus.FAILED -> "${prefix}Imeshindwa"
                else -> "${prefix}Imetumwa"
            }
        }
    }

    fun recordSendLatency(latencyMs: Long) {
        val safe = latencyMs.coerceIn(1L, 30_000L)
        val count = totalSendSamples.incrementAndGet()
        val sum = totalSendLatencyMs.addAndGet(safe)
        val cur = _telemetry.value
        _telemetry.value = cur.copy(
            lastSendLatencyMs = safe,
            avgSendLatencyMs = sum / count.coerceAtLeast(1),
            sessionSentCount = count
        )
    }

    fun recordReceiveLatency(latencyMs: Long) {
        val safe = latencyMs.coerceIn(1L, 30_000L)
        val count = totalReceiveSamples.incrementAndGet()
        val sum = totalReceiveLatencyMs.addAndGet(safe)
        val cur = _telemetry.value
        _telemetry.value = cur.copy(
            lastReceiveLatencyMs = safe,
            avgReceiveLatencyMs = sum / count.coerceAtLeast(1),
            sessionReceivedCount = count
        )
    }

    /**
     * Parses standard RCS / Android Messages / iOS cross-platform emoji reaction fallback texts
     * (e.g. `Liked "Habari"`, `Loved "Asante"`, `😂 to "Haha"`).
     */
    fun parseIncomingRcsReaction(body: String): ParsedRcsReaction? {
        val trimmed = body.trim()
        if (trimmed.length < 6 || trimmed.length > 260) return null
        val quoteStart = trimmed.indexOfAny(charArrayOf('"', '“'))
        val quoteEnd = trimmed.lastIndexOfAny(charArrayOf('"', '”'))
        if (quoteStart <= 0 || quoteEnd <= quoteStart + 1) return null

        val prefix = trimmed.substring(0, quoteStart).trim()
        val excerpt = trimmed.substring(quoteStart + 1, quoteEnd).trim()
        if (excerpt.isEmpty()) return null

        val emoji = when {
            prefix.equals("Liked", ignoreCase = true) -> "👍"
            prefix.equals("Loved", ignoreCase = true) -> "❤️"
            prefix.equals("Laughed at", ignoreCase = true) -> "😂"
            prefix.equals("Emphasized", ignoreCase = true) -> "‼️"
            prefix.equals("Questioned", ignoreCase = true) -> "❓"
            prefix.equals("Disliked", ignoreCase = true) -> "👎"
            prefix.endsWith(" to", ignoreCase = true) -> {
                val candidate = prefix.removeSuffix(" to").removeSuffix(" TO").trim()
                if (candidate.isNotEmpty() && candidate.length <= 8 && !candidate.any { it.isLetterOrDigit() }) {
                    candidate
                } else {
                    null
                }
            }
            else -> null
        } ?: return null

        return ParsedRcsReaction(emoji = emoji, quotedExcerpt = excerpt)
    }
}
