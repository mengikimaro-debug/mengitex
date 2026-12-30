package com.example.service

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

data class DetectedSimCard(
    val subscriptionId: Int,
    /** 1-based physical slot number (1 = SIM 1, 2 = SIM 2). */
    val slotIndex: Int,
    val displayName: String,
    val carrierName: String,
    val countryIso: String,
    val numberHint: String,
    val isActive: Boolean
)

/**
 * Automatically detects any active SIM card(s) inserted in the device (Single or Dual SIM / eSIM)
 * using SubscriptionManager and TelephonyManager.
 */
object SimCardManager {

    private val blockedCarrierRegex = Regex("(?i)\\bt[\\s\\-]*mobile\\b")
    private val trailingSepRegex = Regex("\\s*[•\\-|]\\s*$")
    private val leadingSepRegex = Regex("^\\s*[•\\-|]\\s*")
    private val multiSpaceRegex = Regex("\\s{2,}")

    /**
     * Strips any "T-Mobile" / "T Mobile" / "TMobile" label (e.g. default emulator carrier)
     * and cleans dangling separators while preserving other carrier names.
     */
    fun sanitizeSimText(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        val trimmed = raw.trim()
        // Zero-allocation fast path for 99% of SMS metadata ("SIM 1", "Vodacom", "Sent ✓✓", etc.)
        if (!trimmed.contains("mobile", ignoreCase = true) &&
            !trimmed.contains("  ") &&
            trimmed.first() !in charArrayOf('•', '-', '|') &&
            trimmed.last() !in charArrayOf('•', '-', '|')
        ) {
            return trimmed
        }
        val cleaned = trimmed
            .replace(blockedCarrierRegex, "")
            .replace(trailingSepRegex, "")
            .replace(leadingSepRegex, "")
            .replace(multiSpaceRegex, " ")
            .trim()
        return cleaned.ifBlank { fallback }
    }

    private const val SIM_CACHE_TTL_MS = 10_000L

    @Volatile
    private var cachedSimsList: List<DetectedSimCard>? = null

    @Volatile
    private var cachedSimsAtMillis: Long = 0L

    @Volatile
    private var cachedSimSummaryText: String? = null

    @Volatile
    private var cachedSimSummaryAtMillis: Long = 0L

    fun invalidateSimCache() {
        cachedSimsAtMillis = 0L
        cachedSimSummaryAtMillis = 0L
    }

    @SuppressLint("MissingPermission")
    fun detectSimCards(context: Context, forceRefresh: Boolean = false): List<DetectedSimCard> {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            val cached = cachedSimsList
            if (cached != null && (now - cachedSimsAtMillis) < SIM_CACHE_TTL_MS) {
                return cached
            }
        }
        val hasPhoneState = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

        val results = mutableListOf<DetectedSimCard>()

        if (hasPhoneState) {
            try {
                val subManager = context.getSystemService(SubscriptionManager::class.java)
                val activeList = subManager?.activeSubscriptionInfoList.orEmpty()
                activeList.forEach { info ->
                    val slot = info.simSlotIndex + 1
                    val rawCarrier = info.carrierName?.toString()?.takeIf { it.isNotBlank() }
                        ?: info.displayName?.toString()?.takeIf { it.isNotBlank() }
                    val carrier = sanitizeSimText(rawCarrier, "Mtandao SIM $slot")
                    val rawLabel = info.displayName?.toString()?.takeIf { it.isNotBlank() }
                    val sanitizedLabel = sanitizeSimText(rawLabel, "")
                    val label = if (sanitizedLabel.isNotBlank()) sanitizedLabel else "SIM $slot"
                    val phoneHint = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            subManager.getPhoneNumber(info.subscriptionId)
                        } else {
                            @Suppress("DEPRECATION")
                            info.number.orEmpty()
                        }
                    } catch (_: Exception) {
                        ""
                    }
                    results.add(
                        DetectedSimCard(
                            subscriptionId = info.subscriptionId,
                            slotIndex = slot,
                            displayName = label,
                            carrierName = carrier,
                            countryIso = info.countryIso?.uppercase().orEmpty(),
                            numberHint = phoneHint,
                            isActive = true
                        )
                    )
                }
            } catch (_: Exception) {
                // Fall back to TelephonyManager below
            }
        }

        if (results.isEmpty()) {
            try {
                val tm = context.getSystemService(TelephonyManager::class.java)
                val simState = tm?.simState ?: TelephonyManager.SIM_STATE_UNKNOWN
                val rawOperator = tm?.simOperatorName?.takeIf { it.isNotBlank() }
                    ?: tm?.networkOperatorName?.takeIf { it.isNotBlank() }
                    ?: ""
                val operator = sanitizeSimText(rawOperator, "")
                val country = tm?.simCountryIso?.uppercase().orEmpty()

                if (simState == TelephonyManager.SIM_STATE_READY || rawOperator.isNotBlank()) {
                    results.add(
                        DetectedSimCard(
                            subscriptionId = SubscriptionManager.getDefaultSmsSubscriptionId(),
                            slotIndex = 1,
                            displayName = if (operator.isNotBlank()) "SIM 1 • $operator" else "SIM 1",
                            carrierName = operator.ifBlank { "Mtandao wa Simu" },
                            countryIso = country,
                            numberHint = "",
                            isActive = true
                        )
                    )
                }
            } catch (_: Exception) {
                // Ignore
            }
        }

        val frozen = results.sortedBy { it.slotIndex }
        cachedSimsList = frozen
        cachedSimsAtMillis = now
        return frozen
    }

    fun resolveEffectiveSimFromList(
        detected: List<DetectedSimCard>,
        preferredSubId: Int
    ): DetectedSimCard? {
        if (detected.isEmpty()) return null
        if (preferredSubId > 0 && preferredSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            detected.firstOrNull { it.subscriptionId == preferredSubId }?.let { return it }
        }
        val defaultSmsSubId = runCatching { SubscriptionManager.getDefaultSmsSubscriptionId() }
            .getOrDefault(SubscriptionManager.INVALID_SUBSCRIPTION_ID)
        if (defaultSmsSubId > 0 && defaultSmsSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            detected.firstOrNull { it.subscriptionId == defaultSmsSubId }?.let { return it }
        }
        return detected.firstOrNull()
    }

    fun resolveEffectiveSim(context: Context, preferredSubId: Int): DetectedSimCard? {
        val detected = detectSimCards(context)
        resolveEffectiveSimFromList(detected, preferredSubId)?.let { return it }

        val defaultSmsSubId = runCatching { SubscriptionManager.getDefaultSmsSubscriptionId() }
            .getOrDefault(SubscriptionManager.INVALID_SUBSCRIPTION_ID)
        if (defaultSmsSubId > 0 && defaultSmsSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            return DetectedSimCard(
                subscriptionId = defaultSmsSubId,
                slotIndex = 1,
                displayName = "SIM 1",
                carrierName = "Mtandao wa Simu",
                countryIso = "",
                numberHint = "",
                isActive = true
            )
        }
        return null
    }

    fun getCandidateSubIds(context: Context, preferredSubId: Int): List<Int> {
        val candidates = LinkedHashSet<Int>(4)
        val detected = detectSimCards(context)
        val activeIds = detected.mapNotNull { sim ->
            sim.subscriptionId.takeIf { it > 0 && it != SubscriptionManager.INVALID_SUBSCRIPTION_ID }
        }
        val preferredValid = preferredSubId > 0 && preferredSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID
        if (preferredValid && (activeIds.isEmpty() || preferredSubId in activeIds)) {
            candidates.add(preferredSubId)
        }
        val defaultSmsSubId = runCatching { SubscriptionManager.getDefaultSmsSubscriptionId() }
            .getOrDefault(SubscriptionManager.INVALID_SUBSCRIPTION_ID)
        if (defaultSmsSubId > 0 && defaultSmsSubId != SubscriptionManager.INVALID_SUBSCRIPTION_ID) {
            candidates.add(defaultSmsSubId)
        }
        activeIds.forEach { candidates.add(it) }
        return candidates.toList()
    }

    fun getSimStateSummary(context: Context, forceRefresh: Boolean = false): String {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            val cached = cachedSimSummaryText
            if (cached != null && (now - cachedSimSummaryAtMillis) < SIM_CACHE_TTL_MS) {
                return cached
            }
        }
        val tm = context.getSystemService(TelephonyManager::class.java)
        val summary = when (tm?.simState) {
            TelephonyManager.SIM_STATE_READY -> "SIM Iko Tayari"
            TelephonyManager.SIM_STATE_ABSENT -> "Hakuna SIM Iliyoingizwa"
            TelephonyManager.SIM_STATE_PIN_REQUIRED -> "SIM Inahitaji PIN"
            TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Mtandao Umefungwa"
            else -> "Inachunguza SIM..."
        }
        cachedSimSummaryText = summary
        cachedSimSummaryAtMillis = now
        return summary
    }
}
