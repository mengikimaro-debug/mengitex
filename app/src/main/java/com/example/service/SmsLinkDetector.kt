package com.example.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Locale

data class DetectedLinkSpan(
    val rawMatch: String,
    val openUrl: String,
    val hostLabel: String,
    val isHttps: Boolean,
    val startIndex: Int,
    val endIndex: Int
)

/**
 * Pure-Kotlin high-precision URL / web link recognizer for SMS chats and composers.
 * Detects:
 *  - Explicit scheme links: https://..., http://...
 *  - www-prefixed links: www.example.com/...
 *  - Bare domain links common in SMS: example.com, youtu.be/xyz, tra.go.tz/pay, bit.ly/3ab
 * Safely ignores decimals (25,000 / 1.5), app versions (v36.0.0), email local@domains, and phone numbers.
 */
object SmsLinkDetector {

    private val COMMON_WEB_TLDS = setOf(
        "com", "org", "net", "edu", "gov", "mil", "int", "info", "biz", "name",
        "io", "co", "me", "ly", "be", "tv", "cc", "ai", "app", "dev", "xyz",
        "site", "online", "store", "shop", "tech", "cloud", "link", "page", "click",
        "tz", "ke", "ug", "rw", "bi", "cd", "za", "ng", "gh", "et", "zm", "mw", "mz",
        "uk", "us", "ca", "de", "fr", "it", "es", "nl", "in", "au", "jp", "cn", "br",
        "ru", "ae", "sa", "eu", "asia", "africa"
    )

    private val CANDIDATE_LINK_REGEX = Regex(
        """(?<![A-Za-z0-9_@./-])(?:https?://[^\s<>"{}|\\^\[\]`]+|www\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+(?::\d{2,5})?(?:/[^\s<>"{}|\\^\[\]`]*)?|(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\.)+[A-Za-z]{2,15}(?::\d{2,5})?(?:/[^\s<>"{}|\\^\[\]`]*)?(?:\?[^\s<>"{}|\\^\[\]`]*)?(?:#[^\s<>"{}|\\^\[\]`]*)?)""",
        RegexOption.IGNORE_CASE
    )

    private val TRAILING_PUNCTUATION = charArrayOf('.', ',', ';', ':', '!', '?', '"', '\'', '>', '…', '”', '’')

    fun extractLinkSpans(
        text: String,
        excludeRanges: List<IntRange> = emptyList()
    ): List<DetectedLinkSpan> {
        if (text.length < 4) return emptyList()
        val results = ArrayList<DetectedLinkSpan>(4)

        for (match in CANDIDATE_LINK_REGEX.findAll(text)) {
            val start = match.range.first
            var end = match.range.last + 1

            // Trim trailing sentence punctuation and unbalanced closing brackets
            while (end > start) {
                val lastChar = text[end - 1]
                val trimBracket = when (lastChar) {
                    ')' -> text.substring(start, end).count { it == '(' } < text.substring(start, end).count { it == ')' }
                    ']' -> text.substring(start, end).count { it == '[' } < text.substring(start, end).count { it == ']' }
                    else -> false
                }
                if (lastChar in TRAILING_PUNCTUATION || trimBracket) {
                    end--
                } else {
                    break
                }
            }

            if (end - start < 4) continue
            val candidate = text.substring(start, end)
            val spanRange = start until end
            if (excludeRanges.any { ex -> spanRange.first < ex.last + 1 && ex.first < spanRange.last + 1 }) {
                continue
            }

            val lower = candidate.lowercase(Locale.ROOT)
            val hasExplicitScheme = lower.startsWith("https://") || lower.startsWith("http://")
            val hasWwwPrefix = lower.startsWith("www.")

            val withoutScheme = when {
                lower.startsWith("https://") -> candidate.substring(8)
                lower.startsWith("http://") -> candidate.substring(7)
                else -> candidate
            }
            val authorityPart = withoutScheme
                .substringBefore('/')
                .substringBefore('?')
                .substringBefore('#')
                .substringBefore(':')
            val domainLabels = authorityPart.split('.')
            if (domainLabels.size < 2 || domainLabels.any { it.isEmpty() }) continue

            val tld = domainLabels.last().lowercase(Locale.ROOT)
            val hasPathOrQuery = withoutScheme.contains('/') || withoutScheme.contains('?')

            // Require known TLD for bare domains without http(s):// or www.
            if (!hasExplicitScheme && !hasWwwPrefix) {
                if (tld !in COMMON_WEB_TLDS) continue
                // Reject version-like tokens such as v1.2.com? No, v1.2 has numeric tld; reject pure numeric labels like 1.2.tz unless path/known
                if (domainLabels.dropLast(1).all { label -> label.all { it.isDigit() } } && !hasPathOrQuery) {
                    continue
                }
            }

            val openUrl = if (hasExplicitScheme) candidate else "https://$candidate"
            if (!isSafeWebUrl(openUrl)) continue

            val cleanHost = authorityPart.removePrefix("www.").removePrefix("WWW.")
            val pathPart = withoutScheme.substringAfter('/', "")
            val compactLabel = buildString {
                append(cleanHost)
                if (pathPart.isNotBlank()) {
                    val trimmedPath = pathPart.take(18)
                    append('/')
                    append(trimmedPath)
                    if (pathPart.length > 18) append('…')
                }
            }

            results.add(
                DetectedLinkSpan(
                    rawMatch = candidate,
                    openUrl = openUrl,
                    hostLabel = compactLabel.ifBlank { openUrl },
                    isHttps = openUrl.lowercase(Locale.ROOT).startsWith("https://"),
                    startIndex = start,
                    endIndex = end
                )
            )
        }
        return results
    }

    fun extractLinksFromText(
        text: String,
        excludeRanges: List<IntRange> = emptyList()
    ): List<DetectedLinkSpan> {
        val spans = extractLinkSpans(text, excludeRanges)
        if (spans.isEmpty()) return emptyList()
        val seen = LinkedHashSet<String>(spans.size)
        val distinct = ArrayList<DetectedLinkSpan>(spans.size)
        for (span in spans) {
            if (seen.add(span.openUrl.lowercase(Locale.ROOT))) {
                distinct.add(span)
            }
        }
        return distinct
    }

    fun containsLink(text: String): Boolean = extractLinkSpans(text).isNotEmpty()

    fun isSafeWebUrl(url: String): Boolean {
        val trimmed = url.trim().lowercase(Locale.ROOT)
        return trimmed.startsWith("https://") || trimmed.startsWith("http://")
    }

    fun openLinkExternally(context: Context, url: String): Boolean {
        val safeUrl = if (isSafeWebUrl(url)) url.trim() else "https://${url.trim()}"
        if (!isSafeWebUrl(safeUrl)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
