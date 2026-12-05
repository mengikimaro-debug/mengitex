package com.example.security

import android.content.Context
import com.example.service.ContactsLoader
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

enum class MessageCategory {
    PERSONAL,
    SYSTEM_TRANSACTION,
    ADS_PROMO
}

data class AdBlockDecision(
    val shouldBlock: Boolean,
    val isProtectedTransaction: Boolean,
    val reasonSw: String,
    val reasonEn: String,
    val category: MessageCategory = when {
        shouldBlock -> MessageCategory.ADS_PROMO
        isProtectedTransaction -> MessageCategory.SYSTEM_TRANSACTION
        else -> MessageCategory.PERSONAL
    },
    val confidence: Float = 0.9f
)

/**
 * Autonomous Zero-Wordlist, Zero-Number-Prefix SMS Intelligence Engine (< 0.3ms/msg).
 *
 * Automatically separates:
 * - **SYSTEM / TRANSACTIONAL / OTP** (ledger receipt hashes, formatted monetary precision,
 *   timestamps, key:value blocks, grouped utility tokens, isolated verification PINs)
 * - **ADS / PROMOTIONAL / BULK** (A2P/shortcode routing without transactional DNA, CTA links,
 *   USSD dial actions, excitement/shout entropy, percentage hooks, decorative promo symbols,
 *   multi-item broadcast pitches, 1-way unreplied sender behavior — even from SIM-farm numbers)
 * - **PERSONAL** (subscriber phone geometry, saved contacts, two-way reciprocal threads,
 *   natural conversational syntax)
 *
 * Includes a persistent on-device **4-gram Online Adaptive Learner** that automatically improves
 * from user Allow/Block actions and two-way conversation replies without storing any raw words.
 */
object SmsAdBlockerEngine {

    // Pure structural/syntax regexes — zero dictionary words or fixed phone numbers!
    private val structuralUrlRegex = Regex("""(?i)(?:https?://|www\.)\S+|\b[a-z0-9-]{2,24}\.(?:com|net|org|co|io|tz|ke|ug|ly|me|app|site|xyz|info)(?:/\S*|\b)""")
    private val ussdActionRegex = Regex("""\*\d{2,4}[\d*#]*#""")
    private val formattedAmountRegex = Regex("""\b\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?\b|\b\d{1,9}\.\d{2}\b""")
    private val currencySymbolRegex = Regex("""[\$€£¥₹]|(?<![A-Za-z0-9])[A-Z]{3}\s?\d""")
    private val percentageHookRegex = Regex("""\b\d{1,3}(?:\.\d{1,2})?\s?%""")
    private val retailPriceTagRegex = Regex("""\b\d[\d,.]{1,10}\s?(?:/-|/=)""")
    private val offerUnitRegex = Regex("""(?i)\b\d{1,5}(?:\.\d{1,2})?\s?(?:GB|MB|TB|MINS?|SMS|DK)\b""")
    private val embeddedPhoneRegex = Regex("""(?<![\d.,-])(?:\+?\d[\d\s-]{8,14}\d)(?![\d.,-])""")
    private val arrowOrPipeBroadcastRegex = Regex("""(?:->|=>|\|)""")
    private val timestampOrDateRegex = Regex("""\b(?:\d{1,2}[/-]\d{1,2}[/-]\d{2,4}|\d{4}-\d{2}-\d{2}|\d{1,2}:\d{2}(?:\s?(?:AM|PM|am|pm))?)\b""")
    private val receiptHashCandidateRegex = Regex("""\b(?=[A-Z0-9.-]{7,22}\b)(?=.*[A-Z])(?=.*\d)[A-Z0-9][A-Z0-9.-]*[A-Z0-9]\b""")
    private val groupedUtilityTokenRegex = Regex("""\b\d{4}(?:[\s-]\d{4}){2,5}\b""")
    private val isolatedPinRegex = Regex("""(?<![\d.,-])\d{4,8}(?:-\d{3,4})?(?![\d.,-])""")
    private val keyValueFieldRegex = Regex("""(?:^|\n|,|\|)\s*[A-Za-z]{2,18}\s*:\s*\S+""")

    // Persistent 4-gram online adaptive weights (2048 hashed float buckets: >0 => Ad, <0 => Safe/System)
    private const val MODEL_BUCKETS = 2048
    private const val MODEL_FILE_NAME = "mengitex_adaptive_classifier_v1.bin"
    private val ngramWeights = FloatArray(MODEL_BUCKETS)
    private val senderReputation = ConcurrentHashMap<String, Float>(512)
    private val senderGeometryCache = ConcurrentHashMap<String, SenderGeometry>(2048)
    private val threadOutgoingCounts = ConcurrentHashMap<String, Int>(512)
    private val threadIncomingCounts = ConcurrentHashMap<String, Int>(512)
    private val modelLock = Any()

    @Volatile
    private var boundAppContext: Context? = null
    @Volatile
    private var isModelLoaded: Boolean = false
    @Volatile
    private var hasActiveNgrams: Boolean = false
    @Volatile
    private var modelDirtyCount: Int = 0
    @Volatile
    private var lastWhitelistRef: Set<String>? = null
    @Volatile
    private var lastNormalizedWhitelist: Set<String> = emptySet()

    private enum class SenderGeometry {
        SUBSCRIBER_PHONE,
        SHORTCODE,
        ALPHANUMERIC_A2P,
        UNKNOWN
    }

    private data class BodyFeatures(
        val length: Int,
        val exclamationCount: Int,
        val questionCount: Int,
        val shoutWordCount: Int,
        val totalAlphaWords: Int,
        val promoSymbolCount: Int,
        val bulletLineCount: Int,
        val hasUrl: Boolean,
        val hasUssd: Boolean,
        val hasPercentHook: Boolean,
        val hasRetailPriceTag: Boolean,
        val offerUnitCount: Int,
        val hasEmbeddedPhone: Boolean,
        val broadcastSeparatorCount: Int,
        val formattedAmountCount: Int,
        val hasCurrencyPattern: Boolean,
        val hasTimestampOrDate: Boolean,
        val receiptHashCount: Int,
        val hasGroupedUtilityToken: Boolean,
        val colonFieldCount: Int,
        val isolatedPinCount: Int,
        val hasNonYearPin: Boolean,
        val hasSenderEchoShortcode: Boolean
    )

    fun warmModel(context: Context) {
        val appCtx = context.applicationContext
        boundAppContext = appCtx
        if (isModelLoaded) return
        synchronized(modelLock) {
            if (isModelLoaded) return
            val file = File(appCtx.filesDir, MODEL_FILE_NAME)
            if (file.exists() && file.length() in 16L..(256L * 1024L)) {
                runCatching {
                    DataInputStream(BufferedInputStream(file.inputStream())).use { dis ->
                        val version = dis.readInt()
                        if (version == 1) {
                            val buckets = dis.readInt().coerceAtMost(MODEL_BUCKETS)
                            var anyNonZero = false
                            for (i in 0 until buckets) {
                                val w = dis.readFloat().coerceIn(-6f, 6f)
                                ngramWeights[i] = w
                                if (w != 0f) anyNonZero = true
                            }
                            hasActiveNgrams = anyNonZero
                            val repCount = dis.readInt().coerceIn(0, 2048)
                            repeat(repCount) {
                                val k = dis.readUTF()
                                val v = dis.readFloat().coerceIn(-8f, 8f)
                                if (k.isNotEmpty()) senderReputation[k] = v
                            }
                        }
                    }
                }
            }
            isModelLoaded = true
        }
    }

    private fun persistModelLocked(force: Boolean = false) {
        val ctx = boundAppContext ?: return
        if (!force && modelDirtyCount < 6) return
        modelDirtyCount = 0
        runCatching {
            val file = File(ctx.filesDir, MODEL_FILE_NAME)
            val tmp = File(ctx.filesDir, "$MODEL_FILE_NAME.tmp")
            DataOutputStream(BufferedOutputStream(tmp.outputStream())).use { dos ->
                dos.writeInt(1)
                dos.writeInt(MODEL_BUCKETS)
                for (i in 0 until MODEL_BUCKETS) {
                    dos.writeFloat(ngramWeights[i])
                }
                val reps = senderReputation.entries.take(1500)
                dos.writeInt(reps.size)
                for ((k, v) in reps) {
                    dos.writeUTF(k.take(64))
                    dos.writeFloat(v)
                }
            }
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
        }
    }

    /**
     * Records behavioral thread telemetry (zero words/numbers stored):
     * User replies automatically mark a canonical thread as trusted two-way conversation.
     */
    fun recordThreadActivity(threadKey: String, isOutgoingReply: Boolean) {
        if (threadKey.isBlank()) return
        if (isOutgoingReply) {
            val cur = threadOutgoingCounts[threadKey] ?: 0
            threadOutgoingCounts[threadKey] = (cur + 1).coerceAtMost(500)
            if (threadOutgoingCounts.size > 4096) threadOutgoingCounts.clear()
        } else {
            val cur = threadIncomingCounts[threadKey] ?: 0
            threadIncomingCounts[threadKey] = (cur + 1).coerceAtMost(500)
            if (threadIncomingCounts.size > 4096) threadIncomingCounts.clear()
        }
    }

    /**
     * Seeds thread reply memory in bulk (e.g. from cached conversations on startup).
     */
    fun seedConversationBehavior(repliedThreadKeys: Collection<String>) {
        for (key in repliedThreadKeys) {
            if (key.isNotBlank()) {
                threadOutgoingCounts.putIfAbsent(key, 1)
            }
        }
    }

    /**
     * Self-learning online feedback update whenever a user allows a sender or blocks an ad manually.
     * Learns purely from structural hashed character 4-grams + sender reputation (no dictionaries).
     */
    fun learnFeedback(
        senderAddress: String,
        sampleBody: String,
        isAd: Boolean,
        senderName: String = ""
    ) {
        val key = canonicalSenderKey(senderAddress.ifBlank { senderName })
        if (key.isEmpty()) return
        val delta = if (isAd) 2.5f else -3.0f
        val gramStep = if (isAd) 0.14f else -0.18f

        synchronized(modelLock) {
            val prevRep = senderReputation[key] ?: 0f
            senderReputation[key] = (prevRep + delta).coerceIn(-8f, 8f)
            updateHashedNgramsLocked(sampleBody, gramStep)
            hasActiveNgrams = true
            modelDirtyCount += 3
            persistModelLocked(force = true)
        }
    }

    private fun updateHashedNgramsLocked(text: String, step: Float) {
        if (text.length < 4) return
        val len = text.length.coerceAtMost(240)
        var h = -2128831035
        for (i in 0 until len - 3) {
            val c0 = text[i].lowercaseChar().code
            val c1 = text[i + 1].lowercaseChar().code
            val c2 = text[i + 2].lowercaseChar().code
            val c3 = text[i + 3].lowercaseChar().code
            h = (c0 * 31 + c1) * 31 + (c2 * 31 + c3)
            val bucket = (h and 0x7FFFFFFF) % MODEL_BUCKETS
            ngramWeights[bucket] = (ngramWeights[bucket] + step).coerceIn(-6f, 6f)
        }
    }

    private fun scoreHashedNgrams(text: String): Float {
        if (!hasActiveNgrams || !isModelLoaded || text.length < 4) return 0f
        val len = text.length.coerceAtMost(240)
        var sum = 0f
        var count = 0
        for (i in 0 until len - 3) {
            val c0 = text[i].lowercaseChar().code
            val c1 = text[i + 1].lowercaseChar().code
            val c2 = text[i + 2].lowercaseChar().code
            val c3 = text[i + 3].lowercaseChar().code
            val h = (c0 * 31 + c1) * 31 + (c2 * 31 + c3)
            val bucket = (h and 0x7FFFFFFF) % MODEL_BUCKETS
            val w = ngramWeights[bucket]
            if (w != 0f) {
                sum += w
                count++
            }
        }
        if (count == 0) return 0f
        return (sum / (count * 0.45f + 4f)).coerceIn(-2.8f, 2.8f)
    }

    /**
     * Pure mathematical address topology (zero hardcoded country codes or number prefixes).
     */
    private fun classifySenderGeometry(cleanSender: String): SenderGeometry {
        if (cleanSender.isEmpty()) return SenderGeometry.UNKNOWN
        senderGeometryCache[cleanSender]?.let { return it }
        if (ContactsLoader.isAlphanumericSender(cleanSender)) {
            if (senderGeometryCache.size > 4096) senderGeometryCache.clear()
            senderGeometryCache[cleanSender] = SenderGeometry.ALPHANUMERIC_A2P
            return SenderGeometry.ALPHANUMERIC_A2P
        }

        var digits = 0
        var firstDigit = '\u0000'
        var uniformDigits = true
        for (i in 0 until cleanSender.length) {
            val c = cleanSender[i]
            if (c in '0'..'9') {
                if (digits == 0) firstDigit = c
                else if (c != firstDigit) uniformDigits = false
                digits++
            }
        }
        val resolved = when {
            digits in 7..15 && !uniformDigits -> SenderGeometry.SUBSCRIBER_PHONE
            digits in 2..6 || (digits > 0 && uniformDigits) -> SenderGeometry.SHORTCODE
            else -> SenderGeometry.UNKNOWN
        }
        if (senderGeometryCache.size > 4096) senderGeometryCache.clear()
        senderGeometryCache[cleanSender] = resolved
        return resolved
    }

    private fun countRegex(regex: Regex, input: String, cap: Int = Int.MAX_VALUE): Int {
        var m = regex.find(input) ?: return 0
        var c = 1
        while (c < cap) {
            m = m.next() ?: break
            c++
        }
        return c
    }

    private fun extractBodyFeatures(body: String, senderDigitsOnly: String): BodyFeatures {
        val len = body.length
        var exclamationCount = 0
        var questionCount = 0
        var promoSymbolCount = 0
        var bulletLineCount = 0

        var digitCount = 0
        var upperLetterCount = 0
        var anyLetterCount = 0
        var hasDot = false
        var hasStar = false
        var hasHash = false
        var hasPercent = false
        var hasSlash = false
        var hasHyphen = false
        var hasColon = false
        var hasComma = false
        var hasCurrencyChar = false
        var hasPipeOrGt = false

        var wordLen = 0
        var wordUpperCount = 0
        var wordLetterCount = 0
        var wordHasDigit = false
        var shoutWordCount = 0
        var totalAlphaWords = 0
        var atLineStart = true

        for (i in 0 until len) {
            val c = body[i]
            when (c) {
                '!' -> exclamationCount++
                '?' -> questionCount++
                '.' -> hasDot = true
                '*' -> hasStar = true
                '#' -> hasHash = true
                '%' -> hasPercent = true
                '/' -> hasSlash = true
                '-' -> hasHyphen = true
                ':' -> hasColon = true
                ',' -> hasComma = true
                '|', '>' -> hasPipeOrGt = true
                '$', '€', '£', '¥', '₹' -> hasCurrencyChar = true
            }
            when {
                c == '\n' -> atLineStart = true
                c.isWhitespace() -> Unit
                atLineStart -> {
                    if (c == '•' || c == '▶' || c == '✅' || Character.isHighSurrogate(c) || c == '-' || c == '*') {
                        bulletLineCount++
                    } else if (c in '1'..'9' && i + 1 < len && (body[i + 1] == '.' || body[i + 1] == ')')) {
                        bulletLineCount++
                    }
                    atLineStart = false
                }
            }

            if (c.isLetterOrDigit()) {
                wordLen++
                if (c in '0'..'9') {
                    digitCount++
                    wordHasDigit = true
                } else {
                    anyLetterCount++
                    wordLetterCount++
                    if (c.isUpperCase()) {
                        upperLetterCount++
                        wordUpperCount++
                    }
                }
            } else {
                if (wordLen > 0) {
                    if (!wordHasDigit && wordLetterCount >= 2) {
                        totalAlphaWords++
                        if (wordLetterCount >= 3 && wordUpperCount == wordLetterCount) {
                            shoutWordCount++
                        }
                    }
                    wordLen = 0
                    wordUpperCount = 0
                    wordLetterCount = 0
                    wordHasDigit = false
                }
            }

            val code = c.code
            if (Character.isHighSurrogate(c) ||
                code in 0x2600..0x27BF ||
                code in 0x2B00..0x2BFF
            ) {
                promoSymbolCount++
            }
        }
        if (wordLen > 0 && !wordHasDigit && wordLetterCount >= 2) {
            totalAlphaWords++
            if (wordLetterCount >= 3 && wordUpperCount == wordLetterCount) {
                shoutWordCount++
            }
        }

        // Single-pass structural character gating: skip regexes whose mandatory characters are absent (~10-25x faster)
        val hasDigit = digitCount > 0
        val hasUrl = hasDot && structuralUrlRegex.containsMatchIn(body)
        val hasUssd = hasStar && hasHash && ussdActionRegex.containsMatchIn(body)
        val hasPercentHook = hasPercent && hasDigit && percentageHookRegex.containsMatchIn(body)
        val hasRetailPriceTag = hasSlash && hasDigit && (hasHyphen || body.contains('=')) && retailPriceTagRegex.containsMatchIn(body)
        val offerUnitCount = if (hasDigit && anyLetterCount >= 2) countRegex(offerUnitRegex, body, cap = 4) else 0
        val hasEmbeddedPhone = if (digitCount >= 9) {
            var found = false
            var m = embeddedPhoneRegex.find(body)
            while (m != null) {
                val d = extractDigits(m.value)
                if (d.length in 9..13 && d != senderDigitsOnly) {
                    found = true
                    break
                }
                m = m.next()
            }
            found
        } else false
        val broadcastSeparatorCount = if (hasPipeOrGt) countRegex(arrowOrPipeBroadcastRegex, body, cap = 3) else 0
        val formattedAmounts = if (hasDigit && (hasComma || hasDot)) countRegex(formattedAmountRegex, body, cap = 4) else 0
        val hasCurrency = (hasCurrencyChar || (hasDigit && upperLetterCount >= 3)) && currencySymbolRegex.containsMatchIn(body)
        val hasTimestampOrDate = hasDigit && (hasSlash || hasHyphen || hasColon) && timestampOrDateRegex.containsMatchIn(body)
        val receiptHashes = if (digitCount >= 2 && upperLetterCount >= 2) {
            var count = 0
            var m = receiptHashCandidateRegex.find(body)
            while (m != null) {
                if (isGenuineReceiptToken(m.value)) {
                    count++
                    if (count >= 3) break
                }
                m = m.next()
            }
            count
        } else 0
        val hasGroupedToken = digitCount >= 12 && groupedUtilityTokenRegex.containsMatchIn(body)
        val colonFields = if (hasColon) countRegex(keyValueFieldRegex, body, cap = 3) else 0

        var isolatedPinCount = 0
        var hasNonYearPin = false
        var hasSenderEchoShortcode = false
        if (len <= 240 && digitCount >= 4) {
            var m = isolatedPinRegex.find(body)
            while (m != null) {
                val tok = m.value
                isolatedPinCount++
                val isShortcodeEcho = senderDigitsOnly.length in 3..6 && tok == senderDigitsOnly
                if (isShortcodeEcho) {
                    hasSenderEchoShortcode = true
                } else {
                    val asInt = tok.toIntOrNull()
                    val isLikelyCalendarYear = tok.length == 4 && asInt != null && asInt in 1990..2099
                    if (!isLikelyCalendarYear || tok.length >= 5 || tok.contains('-')) {
                        hasNonYearPin = true
                    }
                }
                m = m.next()
            }
        }

        return BodyFeatures(
            length = len,
            exclamationCount = exclamationCount,
            questionCount = questionCount,
            shoutWordCount = shoutWordCount,
            totalAlphaWords = totalAlphaWords,
            promoSymbolCount = promoSymbolCount,
            bulletLineCount = bulletLineCount,
            hasUrl = hasUrl,
            hasUssd = hasUssd,
            hasPercentHook = hasPercentHook,
            hasRetailPriceTag = hasRetailPriceTag,
            offerUnitCount = offerUnitCount,
            hasEmbeddedPhone = hasEmbeddedPhone,
            broadcastSeparatorCount = broadcastSeparatorCount,
            formattedAmountCount = formattedAmounts,
            hasCurrencyPattern = hasCurrency,
            hasTimestampOrDate = hasTimestampOrDate,
            receiptHashCount = receiptHashes,
            hasGroupedUtilityToken = hasGroupedToken,
            colonFieldCount = colonFields,
            isolatedPinCount = isolatedPinCount,
            hasNonYearPin = hasNonYearPin,
            hasSenderEchoShortcode = hasSenderEchoShortcode
        )
    }

    /**
     * Mathematical token entropy guard for transaction/receipt references:
     * Accepts real interleaved/ledger IDs (`AB12CD34EF`, `KQ88Z19M`, `CHK9102834`, `MP260412.1122.A123`)
     * while rejecting single-transition promo codes or year tags (`PROMO25`, `BONUS50`, `VIP2026`, `GB1000`).
     */
    private fun isGenuineReceiptToken(token: String): Boolean {
        if (token.length !in 7..22) return false
        var letters = 0
        var digits = 0
        var transitions = 0
        var lastKind = 0 // 1=letter, 2=digit
        for (i in 0 until token.length) {
            val c = token[i]
            val kind = when {
                c in 'A'..'Z' -> {
                    letters++
                    1
                }
                c in '0'..'9' -> {
                    digits++
                    2
                }
                else -> 0
            }
            if (kind != 0) {
                if (lastKind != 0 && lastKind != kind) transitions++
                lastKind = kind
            }
        }
        if (letters < 2 || digits < 2) return false
        if (token.contains('.') && digits >= 4 && transitions >= 2) return true
        if (transitions >= 2 && digits >= 3) return true
        if (token.length >= 9 && digits >= 5 && letters >= 2) return true
        return false
    }

    /**
     * Autonomous structural + behavioral + self-learning classification.
     * Operates without hardcoded number prefixes or keyword blacklists (~0.2ms/msg).
     */
    fun evaluate(
        senderAddress: String,
        body: String,
        isSavedContact: Boolean,
        whitelistedSenders: Set<String> = emptySet(),
        autoBlockAdsEnabled: Boolean = true,
        senderName: String = ""
    ): AdBlockDecision {
        if (!autoBlockAdsEnabled) {
            return AdBlockDecision(false, false, "", "", MessageCategory.PERSONAL, 1.0f)
        }

        val cleanSender = ContactsLoader.cleanSenderIdentifier(senderAddress)
            .ifEmpty { ContactsLoader.cleanSenderIdentifier(senderName) }
        val cleanName = ContactsLoader.cleanSenderIdentifier(senderName)
            .ifEmpty { cleanSender }

        val canonicalKey = canonicalSenderKey(cleanSender.ifEmpty { cleanName })
        if (whitelistedSenders.isNotEmpty() && canonicalKey.isNotEmpty()) {
            val normalizedWhitelist = resolveNormalizedWhitelist(whitelistedSenders)
            val nameKey = canonicalSenderKey(cleanName)
            if (canonicalKey in normalizedWhitelist || (nameKey.isNotEmpty() && nameKey in normalizedWhitelist)) {
                return AdBlockDecision(false, false, "", "", MessageCategory.PERSONAL, 1.0f)
            }
        }

        val geometry = classifySenderGeometry(cleanSender)
        val senderDigitsOnly = extractDigits(cleanSender)
        val threadKey = ContactsLoader.resolveCanonicalThreadKey(cleanSender, cleanName)
        val userReplies = threadOutgoingCounts[threadKey] ?: 0
        val incomingRepeatCount = threadIncomingCounts[threadKey] ?: 0
        val hasTwoWayHistory = userReplies > 0

        val f = extractBodyFeatures(body, senderDigitsOnly)

        // 1. SYSTEM / TRANSACTIONAL / VERIFICATION STRUCTURAL SCORE (zero word lists!)
        var systemScore = 0f
        if (f.receiptHashCount > 0) {
            systemScore += 3.6f + ((f.receiptHashCount - 1) * 1.1f).coerceAtMost(2.2f)
        }
        if (f.hasGroupedUtilityToken) {
            systemScore += 4.2f
        }
        val hasLedgerCorroboration = f.receiptHashCount > 0 ||
            f.hasGroupedUtilityToken ||
            f.hasTimestampOrDate ||
            f.colonFieldCount >= 1 ||
            f.formattedAmountCount >= 2
        if (f.formattedAmountCount > 0) {
            systemScore += if (hasLedgerCorroboration) {
                1.6f + ((f.formattedAmountCount - 1) * 0.9f).coerceAtMost(2.0f)
            } else {
                0.35f
            }
        }
        if (f.hasTimestampOrDate) {
            systemScore += 1.3f
        }
        if (f.hasCurrencyPattern && hasLedgerCorroboration) {
            systemScore += 1.4f
        }
        if (f.colonFieldCount >= 2) {
            systemScore += 1.6f
        } else if (f.colonFieldCount == 1) {
            systemScore += 0.8f
        }

        // Concise automated verification/OTP shape (isolated numeric code + calm non-promo formatting)
        val isAutomatedGateway = geometry == SenderGeometry.ALPHANUMERIC_A2P || geometry == SenderGeometry.SHORTCODE
        val looksLikeOtpStructure = f.length in 10..155 &&
            f.totalAlphaWords <= 18 &&
            f.hasNonYearPin &&
            f.isolatedPinCount in 1..2 &&
            f.exclamationCount == 0 &&
            !f.hasUssd &&
            !f.hasPercentHook &&
            !f.hasRetailPriceTag &&
            f.offerUnitCount == 0 &&
            f.bulletLineCount == 0 &&
            f.promoSymbolCount == 0 &&
            !f.hasSenderEchoShortcode &&
            !(f.totalAlphaWords > 13 && f.colonFieldCount == 0 && f.hasEmbeddedPhone) &&
            (f.shoutWordCount == 0 || f.colonFieldCount >= 1) &&
            (!f.hasUrl || body.contains("#"))
        if (looksLikeOtpStructure && (isAutomatedGateway || f.colonFieldCount >= 1 || f.isolatedPinCount == 1)) {
            systemScore += if (isAutomatedGateway) 3.8f else 2.2f
        }

        // Commercial hype signals penalize pure transactional confidence
        if (f.exclamationCount >= 2) systemScore -= 1.6f
        if (f.hasUssd) systemScore -= 1.8f
        if (f.hasPercentHook) systemScore -= 1.5f
        if (f.hasRetailPriceTag) systemScore -= 1.2f
        if (f.offerUnitCount > 0 && f.receiptHashCount == 0) systemScore -= 1.1f
        if (f.promoSymbolCount >= 2) systemScore -= 1.2f

        // 2. PROMOTIONAL / AD STRUCTURAL SCORE (zero number prefixes, zero word lists!)
        var adScore = 0f
        when (geometry) {
            SenderGeometry.SHORTCODE -> adScore += 1.9f
            SenderGeometry.ALPHANUMERIC_A2P -> adScore += 1.8f
            SenderGeometry.SUBSCRIBER_PHONE -> Unit
            SenderGeometry.UNKNOWN -> adScore += 0.6f
        }
        if (f.hasUrl && !hasTwoWayHistory && f.receiptHashCount == 0 && !looksLikeOtpStructure) {
            adScore += 3.0f
        }
        if (f.hasUssd) {
            adScore += 3.0f
        }
        if (f.hasPercentHook) {
            adScore += 2.1f
        }
        if (f.hasRetailPriceTag && f.receiptHashCount == 0) {
            adScore += 2.2f
        }
        if (f.offerUnitCount > 0 && !hasTwoWayHistory && f.receiptHashCount == 0) {
            adScore += (1.9f + (f.offerUnitCount - 1) * 0.6f).coerceAtMost(3.1f)
        }
        if (f.hasEmbeddedPhone && !isSavedContact && !hasTwoWayHistory &&
            f.receiptHashCount == 0 && !f.hasTimestampOrDate && f.formattedAmountCount < 2
        ) {
            adScore += 1.8f
        }
        if (f.exclamationCount > 0) {
            adScore += (1.1f + (f.exclamationCount - 1) * 0.7f).coerceAtMost(3.0f)
        }
        if (f.shoutWordCount > 0) {
            val shoutRatio = if (f.totalAlphaWords > 0) f.shoutWordCount.toFloat() / f.totalAlphaWords else 0f
            // Guard: a single uppercase word inside a financial receipt is ignored
            if (f.receiptHashCount == 0 || f.shoutWordCount >= 3) {
                adScore += when {
                    f.shoutWordCount >= 3 || shoutRatio >= 0.35f -> 2.3f
                    f.shoutWordCount == 2 -> 1.3f
                    else -> 0.7f
                }
            }
        }
        if (f.promoSymbolCount > 0 && (isAutomatedGateway || !isSavedContact)) {
            adScore += (1.0f + (f.promoSymbolCount - 1) * 0.5f).coerceAtMost(2.5f)
        }
        if (f.bulletLineCount >= 2 || f.broadcastSeparatorCount >= 2) {
            adScore += 1.7f
        }
        if (f.hasSenderEchoShortcode) {
            // Pitch telling recipient to reply/send back to the sender shortcode itself
            adScore += 2.2f
        }
        val hasCommercialSignal = f.hasUrl || f.hasUssd || f.hasPercentHook || f.hasRetailPriceTag ||
            f.offerUnitCount > 0 || f.exclamationCount > 0 || f.shoutWordCount > 0 ||
            f.promoSymbolCount > 0 || f.bulletLineCount > 0 || f.broadcastSeparatorCount > 0
        if (!hasTwoWayHistory && !isSavedContact && !looksLikeOtpStructure &&
            f.receiptHashCount == 0 && !f.hasTimestampOrDate && f.hasNonYearPin &&
            (hasCommercialSignal || (f.totalAlphaWords > 10 && f.length > 60))
        ) {
            // Promotional copy embedding a reply/bundle/callout number (e.g. "... kwenda 15544")
            adScore += 1.4f
        }
        if (!hasTwoWayHistory && incomingRepeatCount >= 2 && systemScore < 2.0f && !isSavedContact) {
            // Repeated one-way broadcast push with zero user replies
            adScore += 1.2f
        }
        if (isAutomatedGateway && f.length > 145 && systemScore < 2.0f) {
            adScore += 0.9f
        }

        // 3. PERSONAL / HUMAN CONVERSATION SCORE
        var personalScore = 0f
        if (geometry == SenderGeometry.SUBSCRIBER_PHONE) {
            personalScore += if (isSavedContact) 2.2f else 1.5f
        }
        if (isSavedContact) personalScore += 3.2f
        if (hasTwoWayHistory) personalScore += 3.6f
        if (f.questionCount > 0 && !f.hasUrl && !f.hasUssd && !f.hasPercentHook &&
            !f.hasRetailPriceTag && f.offerUnitCount == 0 && f.promoSymbolCount == 0
        ) {
            personalScore += 0.7f
        }

        // 4. SELF-LEARNING ADAPTIVE ADJUSTMENT (sender reputation + 4-gram weights)
        val rep = senderReputation[canonicalKey] ?: 0f
        val ngramBias = if (!hasTwoWayHistory && !isSavedContact) scoreHashedNgrams(body) else 0f
        val learnedAdShift = rep + ngramBias
        if (learnedAdShift > 0f) {
            adScore += learnedAdShift
        } else if (learnedAdShift < 0f) {
            personalScore += abs(learnedAdShift)
        }

        // 5. FINAL AUTONOMOUS CLASSIFICATION DECISION
        // A. Genuine System / Financial Transaction / Utility Token / Verification OTP -> Always Protected
        val isStrongSystem = systemScore >= 2.6f && systemScore >= adScore
        if (isStrongSystem) {
            val confidence = (systemScore / (systemScore + adScore + 1f)).coerceIn(0.6f, 0.99f)
            return AdBlockDecision(
                shouldBlock = false,
                isProtectedTransaction = true,
                reasonSw = "Mfumo/Muamala au msimbo wa usalama umetambuliwa kiotomatiki",
                reasonEn = "System transaction / verification auto-detected",
                category = MessageCategory.SYSTEM_TRANSACTION,
                confidence = confidence
            )
        }

        // B. Automated / Commercial Ad Classification (no hardcoded numbers or keyword lists!)
        val isClearAd = when {
            // Automated A2P / Shortcode gateway without system/transaction DNA and without 2-way human trust
            isAutomatedGateway && !hasTwoWayHistory && !isSavedContact && rep > -2.0f -> {
                adScore >= 1.5f
            }
            // Normal/regular SMS number carrying commercial ad structure without being saved or replied to
            !isSavedContact && !hasTwoWayHistory -> {
                adScore > personalScore + 0.6f && adScore >= 2.8f
            }
            // Saved contacts are protected unless overwhelmed by unsolicited multi-signal promo blasts & 0 replies
            else -> {
                !hasTwoWayHistory && adScore > personalScore + 1.5f && adScore >= 6.8f
            }
        }

        if (isClearAd) {
            val label = cleanSender.ifEmpty { cleanName }
            val confidence = (adScore / (adScore + personalScore + systemScore + 1f)).coerceIn(0.6f, 0.99f)
            val reasonSw = if (isAutomatedGateway) {
                "Tangazo limetambuliwa ($label)"
            } else {
                "Tangazo limetambuliwa ($label)"
            }
            val reasonEn = if (isAutomatedGateway) {
                "Auto-detected promotional broadcast ($label)"
            } else {
                "Auto-detected promotional SMS ($label)"
            }
            return AdBlockDecision(
                shouldBlock = true,
                isProtectedTransaction = false,
                reasonSw = reasonSw,
                reasonEn = reasonEn,
                category = MessageCategory.ADS_PROMO,
                confidence = confidence
            )
        }

        // C. Personal / Conversational Message -> Safely in Inbox
        val personalConf = (personalScore / (personalScore + adScore + 1f)).coerceIn(0.55f, 0.99f)
        return AdBlockDecision(
            shouldBlock = false,
            isProtectedTransaction = false,
            reasonSw = "",
            reasonEn = "",
            category = MessageCategory.PERSONAL,
            confidence = personalConf
        )
    }

    private fun extractDigits(input: String): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length)
        for (i in 0 until input.length) {
            val c = input[i]
            if (c in '0'..'9') sb.append(c)
        }
        return sb.toString()
    }

    private fun resolveNormalizedWhitelist(whitelistedSenders: Set<String>): Set<String> {
        if (whitelistedSenders.isEmpty()) return emptySet()
        val cachedInput = lastWhitelistRef
        if (cachedInput === whitelistedSenders || cachedInput == whitelistedSenders) {
            return lastNormalizedWhitelist
        }
        val out = HashSet<String>(whitelistedSenders.size * 2)
        for (w in whitelistedSenders) {
            val wk = canonicalSenderKey(w)
            if (wk.isNotEmpty()) out.add(wk)
        }
        lastNormalizedWhitelist = out
        lastWhitelistRef = whitelistedSenders
        return out
    }

    fun canonicalSenderKey(sender: String): String {
        val trimmed = sender.trim()
        if (trimmed.isEmpty()) return ""
        return if (ContactsLoader.isAlphanumericSender(trimmed)) {
            trimmed.uppercase(Locale.ROOT)
        } else {
            ContactsLoader.normalizePhone(trimmed).ifEmpty { trimmed.uppercase(Locale.ROOT) }
        }
    }
}
