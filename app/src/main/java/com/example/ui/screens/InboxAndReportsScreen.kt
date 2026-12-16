package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import com.example.data.ContactItem
import com.example.data.DecryptedSmsMessage
import com.example.data.MessageDirection
import com.example.data.MessageStatus
import com.example.security.SecuritySettings
import com.example.security.SmsAdBlockerEngine
import com.example.security.isEmulatorOrVirtualStream
import com.example.service.ContactsLoader
import com.example.ui.InboxFilter
import com.example.ui.components.MengiEmphasizedAccelerate
import com.example.ui.components.MengiEmphasizedDecelerate
import com.example.ui.components.MengiStandardEasing
import com.example.ui.components.NextGenFilterPill
import com.example.ui.components.NextGenGlassSurface
import com.example.ui.components.NextGenGradientFab
import com.example.ui.components.OneUiListDivider
import com.example.ui.components.OneUiViewingHeader
import com.example.ui.components.atelierHardShadow
import com.example.ui.components.auraGlassBevelBrush
import com.example.ui.components.mengiPopScaleEnter
import com.example.ui.components.mengiPopScaleExit
import com.example.ui.components.oneUiGroupedItemShape
import com.example.ui.theme.LocalIsDarkTheme
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AtelierAcidLime
import com.example.ui.theme.AtelierInk
import com.example.ui.theme.AtelierPaperCard
import com.example.ui.theme.AtelierPaperSand
import com.example.ui.theme.AtelierVermilionTint
import com.example.ui.theme.AuraAquaDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.android17AvatarColors
import com.example.ui.theme.conversationRowBorderColor
import com.example.ui.theme.conversationRowContainerColor
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private enum class SearchScope {
    ALL, NAMES, MESSAGES, NUMBERS
}

data class ConversationThread(
    val normalizedPhone: String,
    val displayName: String,
    val phoneNumber: String,
    val latestMessage: DecryptedSmsMessage,
    val matchedMessage: DecryptedSmsMessage? = null,
    val matchedMessageCount: Int = 0,
    val messageCount: Int,
    val unreadCount: Int,
    val hasSecretMessage: Boolean,
    val isSilentUnknownThread: Boolean,
    val isBlockedAdThread: Boolean = false,
    val isPinned: Boolean = false,
    val pinnedAtMillis: Long = 0L
)

data class SmsSearchResultItem(
    val message: DecryptedSmsMessage,
    val displayName: String,
    val phoneNumber: String,
    val normalizedPhone: String
)

data class GroupedInboxData(
    val threadsWithMessages: List<Pair<ConversationThread, List<DecryptedSmsMessage>>>,
    val blockedAdsCount: Int
)

private val GENERIC_UNKNOWN_LABELS = setOf(
    "Namba Geni (Haijahifadhiwa)",
    "Unknown Number (Unsaved)"
)

private class SinglePassThreadAcc(
    val normPhone: String,
    val isBlockedAdBucket: Boolean,
    var latest: DecryptedSmsMessage,
    var bestName: String?,
    var bestPhone: String?,
    var count: Int = 0,
    var unread: Int = 0,
    var hasSecret: Boolean = false,
    var anyUnknownOrSilent: Boolean = false,
    val messages: ArrayList<DecryptedSmsMessage> = ArrayList(8)
)

fun buildInboxThreadsSinglePass(
    messages: List<DecryptedSmsMessage>,
    contacts: List<ContactItem>,
    pinnedChats: Map<String, Long> = emptyMap()
): GroupedInboxData {
    if (messages.isEmpty()) return GroupedInboxData(emptyList(), 0)

    val contactNameByNormPhone = HashMap<String, String>(contacts.size + 16)
    for (i in 0 until contacts.size) {
        val c = contacts[i]
        val norm = ContactsLoader.normalizePhone(c.phoneNumber)
        val cleanName = ContactsLoader.cleanSenderIdentifier(c.name)
        if (norm.isNotEmpty() && cleanName.isNotEmpty()) {
            contactNameByNormPhone.putIfAbsent(norm, cleanName)
        }
    }

    val inboxMap = LinkedHashMap<String, SinglePassThreadAcc>(256)
    val adsMap = LinkedHashMap<String, SinglePassThreadAcc>(128)
    var blockedAdsTotal = 0

    for (i in 0 until messages.size) {
        val msg = messages[i]
        val isAdMsg = msg.status == MessageStatus.BLOCKED_AD
        if (isAdMsg) {
            blockedAdsTotal++
        }
        val normKey = msg.canonicalThreadKey
        val targetMap = if (isAdMsg) adsMap else inboxMap

        var acc = targetMap[normKey]
        if (acc == null) {
            acc = SinglePassThreadAcc(
                normPhone = normKey,
                isBlockedAdBucket = isAdMsg,
                latest = msg,
                bestName = null,
                bestPhone = null
            )
            targetMap[normKey] = acc
        } else if (msg.timestamp > acc.latest.timestamp) {
            acc.latest = msg
        }

        acc.count++
        acc.messages.add(msg)

        if (acc.bestPhone == null) {
            val cleanMsgPhone = ContactsLoader.cleanSenderIdentifier(msg.phoneNumber)
            if (cleanMsgPhone.isNotEmpty()) {
                acc.bestPhone = cleanMsgPhone
            }
        }
        if (acc.bestName == null) {
            val cleanMsgName = ContactsLoader.cleanSenderIdentifier(msg.contactName)
            if (cleanMsgName.isNotEmpty() && cleanMsgName !in GENERIC_UNKNOWN_LABELS && cleanMsgName != msg.phoneNumber) {
                acc.bestName = cleanMsgName
            }
        }

        if (!isAdMsg && msg.direction == MessageDirection.INCOMING && !msg.isRead) {
            acc.unread++
        }
        if (msg.isSecretBurnAfterRead) {
            acc.hasSecret = true
        }
        if (msg.isUnknownSender || msg.isSilentIntercepted) {
            acc.anyUnknownOrSilent = true
        }
    }

    val out = ArrayList<Pair<ConversationThread, List<DecryptedSmsMessage>>>(inboxMap.size + adsMap.size)

    fun emitBucket(bucket: LinkedHashMap<String, SinglePassThreadAcc>) {
        for (acc in bucket.values) {
            val latest = acc.latest
            val cleanLatestPhone = ContactsLoader.cleanSenderIdentifier(latest.phoneNumber)
            val cleanLatestName = ContactsLoader.cleanSenderIdentifier(latest.contactName)
            val resolvedPhone = acc.bestPhone
                ?: cleanLatestPhone.ifEmpty { cleanLatestName }.ifEmpty { "SMS" }
            val savedContactName = contactNameByNormPhone[acc.normPhone]
                ?: contactNameByNormPhone[ContactsLoader.normalizePhone(resolvedPhone)]
            val displayName = savedContactName
                ?: acc.bestName
                ?: cleanLatestName.ifEmpty { resolvedPhone }

            val pinnedAt = if (acc.isBlockedAdBucket) null else pinnedChats[acc.normPhone]
            val thread = ConversationThread(
                normalizedPhone = acc.normPhone,
                displayName = displayName,
                phoneNumber = resolvedPhone,
                latestMessage = latest,
                messageCount = acc.count,
                unreadCount = acc.unread,
                hasSecretMessage = acc.hasSecret,
                isSilentUnknownThread = !acc.isBlockedAdBucket && acc.anyUnknownOrSilent && savedContactName == null,
                isBlockedAdThread = acc.isBlockedAdBucket,
                isPinned = pinnedAt != null,
                pinnedAtMillis = pinnedAt ?: 0L
            )
            out.add(thread to acc.messages)
        }
    }

    emitBucket(inboxMap)
    if (pinnedChats.isNotEmpty() && out.size > 1) {
        out.sortWith(
            compareByDescending<Pair<ConversationThread, List<DecryptedSmsMessage>>> { it.first.isPinned }
                .thenByDescending { if (it.first.isPinned) it.first.pinnedAtMillis else 0L }
                .thenByDescending { it.first.latestMessage.timestamp }
        )
    }
    emitBucket(adsMap)

    return GroupedInboxData(out, blockedAdsTotal)
}

private fun filterThreadsFast(
    allThreadsWithMessages: List<Pair<ConversationThread, List<DecryptedSmsMessage>>>,
    activeFilter: InboxFilter,
    trimmedQuery: String,
    queryDigits: String,
    searchScope: SearchScope
): List<ConversationThread> {
    val byFilter = when (activeFilter) {
        InboxFilter.ALL, InboxFilter.REPORTS -> allThreadsWithMessages.filter { !it.first.isBlockedAdThread }
        InboxFilter.BLOCKED_ADS -> allThreadsWithMessages.filter { it.first.isBlockedAdThread }
        InboxFilter.UNKNOWN_SILENT -> allThreadsWithMessages.filter { it.first.isSilentUnknownThread }
        InboxFilter.SECRET -> allThreadsWithMessages.filter { it.first.hasSecretMessage }
    }

    if (trimmedQuery.isEmpty()) {
        return byFilter.map { it.first }
    }

    val qLower = trimmedQuery.lowercase()
    val qTokens = qLower.split(Regex("\\s+")).filter { it.isNotEmpty() }
    return byFilter.mapNotNull { (thread, threadMsgs) ->
        val nameHit = thread.displayName.lowercase().let { name ->
            qTokens.all { tok -> name.contains(tok) }
        }
        val numberHit = thread.phoneNumber.lowercase().contains(qLower) ||
            (queryDigits.length >= 2 && thread.normalizedPhone.contains(queryDigits))
        var matchingMsg: DecryptedSmsMessage? = null
        var matchingCount = 0
        if (searchScope != SearchScope.NAMES && searchScope != SearchScope.NUMBERS) {
            for (i in 0 until threadMsgs.size) {
                val m = threadMsgs[i]
                if (!m.isSecretBurnAfterRead && qTokens.all { tok -> m.body.contains(tok, ignoreCase = true) }) {
                    if (matchingMsg == null || m.timestamp > matchingMsg.timestamp) {
                        matchingMsg = m
                    }
                    matchingCount++
                }
            }
        }

        val isMatch = when (searchScope) {
            SearchScope.ALL -> nameHit || numberHit || matchingMsg != null
            SearchScope.NAMES -> nameHit
            SearchScope.NUMBERS -> numberHit
            SearchScope.MESSAGES -> matchingMsg != null
        }
        if (isMatch) {
            thread.copy(matchedMessage = matchingMsg, matchedMessageCount = matchingCount)
        } else {
            null
        }
    }
}

private fun collectMatchingSmsMessagesFast(
    allThreadsWithMessages: List<Pair<ConversationThread, List<DecryptedSmsMessage>>>,
    vaultSearchHits: List<DecryptedSmsMessage>,
    contacts: List<ContactItem>,
    activeFilter: InboxFilter,
    trimmedQuery: String,
    maxResults: Int = 80
): List<SmsSearchResultItem> {
    if (trimmedQuery.isEmpty()) return emptyList()
    val qTokens = trimmedQuery.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (qTokens.isEmpty()) return emptyList()

    val byFilter = when (activeFilter) {
        InboxFilter.ALL, InboxFilter.REPORTS -> allThreadsWithMessages.filter { !it.first.isBlockedAdThread }
        InboxFilter.BLOCKED_ADS -> allThreadsWithMessages.filter { it.first.isBlockedAdThread }
        InboxFilter.UNKNOWN_SILENT -> allThreadsWithMessages.filter { it.first.isSilentUnknownThread }
        InboxFilter.SECRET -> allThreadsWithMessages.filter { it.first.hasSecretMessage }
    }

    val threadLookup = HashMap<String, ConversationThread>(allThreadsWithMessages.size + 16)
    for (i in 0 until allThreadsWithMessages.size) {
        val t = allThreadsWithMessages[i].first
        threadLookup.putIfAbsent(t.normalizedPhone, t)
    }

    val hits = ArrayList<SmsSearchResultItem>(minOf(maxResults, 48))
    val seenIds = HashSet<Long>(128)

    for (i in 0 until byFilter.size) {
        val (thread, threadMsgs) = byFilter[i]
        for (j in 0 until threadMsgs.size) {
            val m = threadMsgs[j]
            if (m.isSecretBurnAfterRead) continue
            var allMatch = true
            for (k in 0 until qTokens.size) {
                if (!m.body.contains(qTokens[k], ignoreCase = true)) {
                    allMatch = false
                    break
                }
            }
            if (allMatch && seenIds.add(m.id)) {
                hits.add(
                    SmsSearchResultItem(
                        message = m,
                        displayName = thread.displayName,
                        phoneNumber = thread.phoneNumber,
                        normalizedPhone = thread.normalizedPhone
                    )
                )
            }
        }
    }

    if (vaultSearchHits.isNotEmpty() && activeFilter != InboxFilter.SECRET) {
        val contactNames = HashMap<String, String>(contacts.size + 16)
        for (i in 0 until contacts.size) {
            val c = contacts[i]
            val norm = ContactsLoader.normalizePhone(c.phoneNumber)
            if (norm.isNotEmpty() && c.name.isNotBlank()) {
                contactNames.putIfAbsent(norm, c.name)
            }
        }
        for (i in 0 until vaultSearchHits.size) {
            val m = vaultSearchHits[i]
            if (m.isSecretBurnAfterRead || !seenIds.add(m.id)) continue
            if (activeFilter == InboxFilter.UNKNOWN_SILENT && !m.isUnknownSender && !m.isSilentIntercepted) continue
            val key = m.canonicalThreadKey
            val knownThread = threadLookup[key]
            val resolvedPhone = knownThread?.phoneNumber
                ?: ContactsLoader.cleanSenderIdentifier(m.phoneNumber).ifEmpty { m.phoneNumber }
            val resolvedName = knownThread?.displayName
                ?: contactNames[key]
                ?: contactNames[ContactsLoader.normalizePhone(resolvedPhone)]
                ?: ContactsLoader.cleanSenderIdentifier(m.contactName).ifEmpty { resolvedPhone }
            hits.add(
                SmsSearchResultItem(
                    message = m,
                    displayName = resolvedName,
                    phoneNumber = resolvedPhone,
                    normalizedPhone = key
                )
            )
        }
    }

    if (hits.size > 1) {
        hits.sortWith(compareByDescending<SmsSearchResultItem> { it.message.timestamp }.thenByDescending { it.message.id })
    }
    return if (hits.size > maxResults) hits.subList(0, maxResults) else hits
}

/**
 * Premium Conversations Inbox.
 * Groups all SMS messages by contact/phone into rich, clean conversation threads with zero top-bar clutter.
 */
@Composable
fun InboxAndReportsScreen(
    messages: List<DecryptedSmsMessage>,
    contacts: List<ContactItem> = emptyList(),
    precomputedGroupedInbox: GroupedInboxData? = null,
    vaultSearchResults: Pair<String, List<DecryptedSmsMessage>> = "" to emptyList(),
    onDeepSearchVault: (query: String, blockedAdsOnly: Boolean) -> Unit = { _, _ -> },
    filter: InboxFilter,
    settings: SecuritySettings,
    isDefaultSmsApp: Boolean = false,
    isMessagesLoading: Boolean = false,
    activeSecretReader: DecryptedSmsMessage?,
    onSelectFilter: (InboxFilter) -> Unit,
    onOpenConversation: (contactName: String, phoneNumber: String) -> Unit,
    onOpenConversationAtMessage: (contactName: String, phoneNumber: String, focusMessageId: Long?, searchQuery: String) -> Unit = { name, phone, _, _ ->
        onOpenConversation(name, phone)
    },
    onOpenSecretReader: (DecryptedSmsMessage) -> Unit,
    onCloseSecretReader: (burnNow: Boolean) -> Unit,
    onMoveToTrash: (DecryptedSmsMessage) -> Unit,
    onRequestDefaultSmsApp: () -> Unit = {},
    onSaveContactName: (phone: String, newName: String) -> Unit = { _, _ -> },
    onAutoSweepAds: () -> Unit = {},
    onAllowBlockedAdSender: (contactName: String, phoneNumber: String) -> Unit = { _, _ -> },
    onDeleteAllBlockedAds: () -> Unit = {},
    onDeleteConversations: (Set<String>) -> Unit = {},
    onMarkConversationsRead: (Set<String>) -> Unit = {},
    onToggleMuteConversations: (List<String>, Boolean) -> Unit = { _, _ -> },
    onSetPinConversations: (Set<String>, Boolean) -> Unit = { _, _ -> },
    pinnedChats: Map<String, Long> = emptyMap(),
    onShowMessage: (String) -> Unit = {},
    onQuickCompose: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    externalSearchQuery: String? = null,
    onExternalSearchQueryChange: ((String) -> Unit)? = null,
    externalDismissedDefaultBanner: Boolean? = null,
    onExternalDismissDefaultBanner: (() -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isSw = settings.language == AppLanguage.SW
    var internalSearchQuery by remember { mutableStateOf("") }
    val searchQuery = externalSearchQuery ?: internalSearchQuery
    val updateSearchQuery: (String) -> Unit = { next ->
        if (onExternalSearchQueryChange != null) {
            onExternalSearchQueryChange(next)
        } else {
            internalSearchQuery = next
        }
    }
    var searchScope by remember { mutableStateOf(SearchScope.ALL) }
    var internalDismissedDefaultBanner by remember { mutableStateOf(false) }
    val dismissedDefaultBanner = externalDismissedDefaultBanner ?: internalDismissedDefaultBanner
    val dismissDefaultBanner: () -> Unit = {
        if (onExternalDismissDefaultBanner != null) {
            onExternalDismissDefaultBanner()
        } else {
            internalDismissedDefaultBanner = true
        }
    }
    var inspectedProfileTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedThreadKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
    var popViewAnchorThread by remember { mutableStateOf<ConversationThread?>(null) }
    val isSelectionMode = selectedThreadKeys.isNotEmpty()

    BackHandler(enabled = isSelectionMode || popViewAnchorThread != null) {
        if (popViewAnchorThread != null) {
            popViewAnchorThread = null
            if (selectedThreadKeys.size <= 1) {
                selectedThreadKeys = emptySet()
            }
        } else {
            selectedThreadKeys = emptySet()
        }
    }

    // Clean filter options: All (ad-free), Blocked Ads, Unknown Silent, Secret
    val visibleFilters = remember {
        listOf(InboxFilter.ALL, InboxFilter.BLOCKED_ADS, InboxFilter.UNKNOWN_SILENT, InboxFilter.SECRET)
    }

    val activeFilter = if (filter == InboxFilter.REPORTS) InboxFilter.ALL else filter
    val trimmedQuery = searchQuery.trim()
    val queryDigits = remember(trimmedQuery) { trimmedQuery.filter { it.isDigit() } }
    val isBlockedAdsTab = activeFilter == InboxFilter.BLOCKED_ADS

    LaunchedEffect(trimmedQuery, isBlockedAdsTab) {
        onDeepSearchVault(trimmedQuery, isBlockedAdsTab)
    }

    val activeVaultSearchHits = remember(vaultSearchResults, trimmedQuery, isBlockedAdsTab) {
        val expectedKey = "$trimmedQuery|$isBlockedAdsTab"
        if (trimmedQuery.isNotEmpty() && vaultSearchResults.first == expectedKey) {
            vaultSearchResults.second
        } else {
            emptyList()
        }
    }

    // Zero-latency precomputed thread index from ViewModel when ready; never flash an empty screen if messages already arrived!
    val groupedInboxData = if (precomputedGroupedInbox != null &&
        (precomputedGroupedInbox.threadsWithMessages.isNotEmpty() || messages.isEmpty())
    ) {
        precomputedGroupedInbox
    } else if (messages.size <= 160) {
        remember(messages, contacts, pinnedChats) {
            buildInboxThreadsSinglePass(messages, contacts, pinnedChats)
        }
    } else {
        val asyncGrouped by androidx.compose.runtime.produceState(
            initialValue = remember(messages.firstOrNull()?.id, messages.size) {
                buildInboxThreadsSinglePass(messages.take(120), contacts, pinnedChats)
            },
            key1 = messages,
            key2 = contacts,
            key3 = pinnedChats
        ) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                buildInboxThreadsSinglePass(messages, contacts, pinnedChats)
            }
        }
        asyncGrouped
    }

    val allThreadsWithMessages = groupedInboxData.threadsWithMessages
    val blockedAdsMessageCount = groupedInboxData.blockedAdsCount

    // Zero-hop synchronous filtering when browsing inbox tabs, async on Default for active text search over >100 threads
    val conversations = if (trimmedQuery.isEmpty() || allThreadsWithMessages.size <= 100) {
        remember(allThreadsWithMessages, activeFilter, trimmedQuery, queryDigits, searchScope) {
            filterThreadsFast(
                allThreadsWithMessages = allThreadsWithMessages,
                activeFilter = activeFilter,
                trimmedQuery = trimmedQuery,
                queryDigits = queryDigits,
                searchScope = searchScope
            )
        }
    } else {
        val asyncFiltered by androidx.compose.runtime.produceState(
            initialValue = remember(allThreadsWithMessages, activeFilter) {
                filterThreadsFast(
                    allThreadsWithMessages = allThreadsWithMessages,
                    activeFilter = activeFilter,
                    trimmedQuery = "",
                    queryDigits = "",
                    searchScope = SearchScope.ALL
                )
            },
            key1 = allThreadsWithMessages,
            key2 = activeFilter,
            key3 = "$trimmedQuery|$searchScope"
        ) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                filterThreadsFast(
                    allThreadsWithMessages = allThreadsWithMessages,
                    activeFilter = activeFilter,
                    trimmedQuery = trimmedQuery,
                    queryDigits = queryDigits,
                    searchScope = searchScope
                )
            }
        }
        asyncFiltered
    }

    // Individual SMS message matches across all chats + deep SQLite archive
    val shouldShowSmsMatches = trimmedQuery.isNotEmpty() &&
        (searchScope == SearchScope.ALL || searchScope == SearchScope.MESSAGES)
    val matchedSmsItems: List<SmsSearchResultItem> = if (!shouldShowSmsMatches) {
        emptyList()
    } else if (allThreadsWithMessages.size <= 100) {
        remember(allThreadsWithMessages, activeVaultSearchHits, contacts, activeFilter, trimmedQuery) {
            collectMatchingSmsMessagesFast(
                allThreadsWithMessages = allThreadsWithMessages,
                vaultSearchHits = activeVaultSearchHits,
                contacts = contacts,
                activeFilter = activeFilter,
                trimmedQuery = trimmedQuery
            )
        }
    } else {
        val asyncSmsHits by androidx.compose.runtime.produceState(
            initialValue = emptyList<SmsSearchResultItem>(),
            key1 = allThreadsWithMessages,
            key2 = activeVaultSearchHits,
            key3 = "$activeFilter|$trimmedQuery"
        ) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                collectMatchingSmsMessagesFast(
                    allThreadsWithMessages = allThreadsWithMessages,
                    vaultSearchHits = activeVaultSearchHits,
                    contacts = contacts,
                    activeFilter = activeFilter,
                    trimmedQuery = trimmedQuery
                )
            }
        }
        asyncSmsHits
    }

    val visibleConversations = if (trimmedQuery.isNotEmpty() && searchScope == SearchScope.MESSAGES) {
        emptyList()
    } else {
        conversations
    }

    // Also match saved contacts that don't have an active thread yet so searching a friend lets you start chatting instantly
    val matchedNewContacts = remember(contacts, allThreadsWithMessages, trimmedQuery, queryDigits, searchScope) {
        if (trimmedQuery.isEmpty() || searchScope == SearchScope.MESSAGES) {
            emptyList()
        } else {
            val existingNorms = HashSet<String>(allThreadsWithMessages.size)
            for (i in 0 until allThreadsWithMessages.size) {
                existingNorms.add(allThreadsWithMessages[i].first.normalizedPhone)
            }
            val qLower = trimmedQuery.lowercase()
            val hits = ArrayList<ContactItem>(6)
            for (i in 0 until contacts.size) {
                val contact = contacts[i]
                val norm = ContactsLoader.normalizePhone(contact.phoneNumber)
                if (norm in existingNorms) continue
                val nameMatch = contact.name.lowercase().contains(qLower)
                val numMatch = contact.phoneNumber.lowercase().contains(qLower) ||
                    (queryDigits.length >= 2 && contact.phoneNumber.filter { it.isDigit() }.contains(queryDigits))
                val matches = when (searchScope) {
                    SearchScope.NAMES -> nameMatch
                    SearchScope.NUMBERS -> numMatch
                    else -> nameMatch || numMatch
                }
                if (matches) {
                    hits.add(contact)
                    if (hits.size >= 6) break
                }
            }
            hits
        }
    }

    val totalMatches = visibleConversations.size + matchedSmsItems.size + matchedNewContacts.size
    val isDarkTheme = LocalIsDarkTheme.current

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 0. Curated Circular "Recent Orbit" Contact Strip (Bespoke Designer Story-Style Quick Access)
            if (trimmedQuery.isEmpty() && activeFilter == InboxFilter.ALL && conversations.isNotEmpty()) {
                item(key = "inbox_active_deck_rail", contentType = "active_deck") {
                    val quickThreads = remember(conversations) { conversations.take(8) }
                    val unreadRingColor = MaterialTheme.colorScheme.primary
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        items(quickThreads, key = { "deck_${it.normalizedPhone}" }) { quick ->
                            val (qBg, qFg) = remember(quick.normalizedPhone, isDarkTheme) {
                                android17AvatarColors(quick.normalizedPhone, isDarkTheme)
                            }
                            val shortLabel = remember(quick.displayName) {
                                quick.displayName.trim().substringBefore(" ").take(10)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .width(62.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenConversation(quick.displayName, quick.phoneNumber) }
                                    .padding(vertical = 2.dp)
                            ) {
                                Box(modifier = Modifier.size(58.dp)) {
                                    // Solid matte ring for quick contacts (no wireframe border)
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .align(Alignment.Center)
                                            .clip(CircleShape)
                                            .background(
                                                if (quick.unreadCount > 0) unreadRingColor
                                                else MaterialTheme.colorScheme.surfaceContainerHigh
                                            )
                                            .padding(3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(qBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = extractInitials(quick.displayName),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = qFg
                                            )
                                        }
                                    }
                                    if (quick.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .background(MaterialTheme.colorScheme.background, CircleShape)
                                                .padding(1.8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary)
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = if (quick.unreadCount > 9) "9+" else "${quick.unreadCount}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    } else if (quick.isPinned) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .background(MaterialTheme.colorScheme.background, CircleShape)
                                                .padding(1.5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PushPin,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(10.dp).rotate(45f)
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (quick.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (quick.unreadCount > 0) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 1. Matte Android Vision Segmented Filter Control
            if (trimmedQuery.isEmpty()) {
                item(key = "inbox_filter_or_scope_pills", contentType = "filter_pills") {
                    val activeFilterIdx = visibleFilters.indexOf(activeFilter).coerceAtLeast(0)
                    val ribbonShape = RoundedCornerShape(50)
                    val pillShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(ribbonShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(4.dp)
                        ) {
                            val segW = maxWidth / visibleFilters.size.toFloat()
                            val glideOffset by animateDpAsState(
                                targetValue = segW * activeFilterIdx,
                                animationSpec = spring(
                                    dampingRatio = 0.80f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "inbox_filter_glide"
                            )
                            Box(
                                modifier = Modifier
                                    .offset(x = glideOffset)
                                    .width(segW)
                                    .fillMaxHeight()
                                    .clip(pillShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                visibleFilters.forEach { entry ->
                                    val isSel = activeFilter == entry
                                    val label = when (entry) {
                                        InboxFilter.ALL, InboxFilter.REPORTS -> s.filterAll
                                        InboxFilter.BLOCKED_ADS -> if (blockedAdsMessageCount > 0) {
                                            "${s.filterBlockedAds} ($blockedAdsMessageCount)"
                                        } else {
                                            s.filterBlockedAds
                                        }
                                        InboxFilter.UNKNOWN_SILENT -> s.filterUnknownSilent
                                        InboxFilter.SECRET -> s.filterSecret
                                    }
                                    val tabTextColor = if (isSel) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(pillShape)
                                            .clickable { onSelectFilter(entry) }
                                            .padding(horizontal = 4.dp)
                                            .testTag("inbox_filter_${entry.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            color = tabTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Matte Android M3 Search Bar Capsule
            item(key = "inbox_search_pill", contentType = "search_pill") {
                val searchShape = RoundedCornerShape(50)
                val isSearching = searchQuery.isNotEmpty()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(searchShape)
                        .background(
                            if (isSearching) MaterialTheme.colorScheme.surfaceContainerHigh
                            else MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = if (isSearching) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = s.convSearchHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = {
                                    updateSearchQuery(it)
                                    if (it.isBlank()) searchScope = SearchScope.ALL
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("conversations_search_input")
                            )
                        }
                        if (trimmedQuery.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = s.searchMatchesCount(totalMatches),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = searchQuery.isNotEmpty(),
                            enter = mengiPopScaleEnter(),
                            exit = mengiPopScaleExit()
                        ) {
                            IconButton(
                                onClick = {
                                    updateSearchQuery("")
                                    searchScope = SearchScope.ALL
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Live Smart Search Scope Pills when searching
            if (trimmedQuery.isNotEmpty()) {
                item(key = "inbox_search_scope_pills", contentType = "filter_pills") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val scopes = listOf(
                                SearchScope.ALL to s.searchScopeAll,
                                SearchScope.NAMES to s.searchScopeNames,
                                SearchScope.MESSAGES to s.searchScopeMessages,
                                SearchScope.NUMBERS to s.searchScopeNumbers
                            )
                            items(scopes) { (scope, label) ->
                                NextGenFilterPill(
                                    selected = searchScope == scope,
                                    label = label,
                                    onClick = { searchScope = scope },
                                    modifier = Modifier.testTag("search_scope_${scope.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // 4. Blocked Ads Shield & Quick Actions Card when viewing Blocked Ads tab
            if (activeFilter == InboxFilter.BLOCKED_ADS && trimmedQuery.isEmpty()) {
                item(key = "inbox_blocked_ads_banner", contentType = "banner") {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.errorContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Block,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = s.adBlockerBannerTitle(blockedAdsMessageCount),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onAutoSweepAds,
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("inbox_sweep_ads_button")
                                ) {
                                    Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(s.adBlockerSweepBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                if (blockedAdsMessageCount > 0) {
                                    Button(
                                        onClick = onDeleteAllBlockedAds,
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer,
                                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                                        ),
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .testTag("inbox_delete_all_ads_button")
                                    ) {
                                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(s.adBlockerDeleteAllBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Post-install System Ownership card: one-tap takeover as Android's Default SMS App
            if (!isDefaultSmsApp && !dismissedDefaultBanner && trimmedQuery.isEmpty()) {
                item(key = "inbox_default_sms_banner", contentType = "banner") {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 6.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = s.defaultSmsBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = dismissDefaultBanner,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = s.btnCancel,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = onRequestDefaultSmsApp,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("inbox_set_default_sms_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sms,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.defaultSmsSetNowBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 6. Conversation List / Search Sections (Chats + Individual SMS + Contacts) / Empty State
            if (isMessagesLoading && visibleConversations.isEmpty() && matchedSmsItems.isEmpty() && matchedNewContacts.isEmpty()) {
                items(count = 6, key = { idx -> "inbox_skeleton_$idx" }) { _ ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.42f)
                                    .height(13.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.74f)
                                    .height(11.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            )
                        }
                    }
                }
            } else if (visibleConversations.isEmpty() && matchedSmsItems.isEmpty() && matchedNewContacts.isEmpty()) {
                item(key = "inbox_empty_state", contentType = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(0.58f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (trimmedQuery.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Text(
                                    text = s.searchNoResultsTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                if (s.searchNoResultsHint.isNotBlank()) {
                                    Text(
                                        text = s.searchNoResultsHint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                if (activeFilter == InboxFilter.UNKNOWN_SILENT || activeFilter == InboxFilter.BLOCKED_ADS) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (activeFilter == InboxFilter.BLOCKED_ADS) {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (activeFilter == InboxFilter.BLOCKED_ADS) {
                                                Icons.Filled.CheckCircle
                                            } else {
                                                Icons.Filled.NotificationsOff
                                            },
                                            contentDescription = null,
                                            tint = if (activeFilter == InboxFilter.BLOCKED_ADS) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            },
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer)
                                            .testTag("inbox_empty_brand_logo"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Sms,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = when (activeFilter) {
                                        InboxFilter.BLOCKED_ADS -> s.inboxEmptyBlockedAds
                                        InboxFilter.UNKNOWN_SILENT -> s.inboxEmptyUnknown
                                        InboxFilter.SECRET -> s.inboxEmptySecret
                                        else -> s.inboxEmptyAll
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                if (activeFilter != InboxFilter.BLOCKED_ADS) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    NextGenGradientFab(
                                        text = s.btnNewMessage,
                                        icon = Icons.Filled.Edit,
                                        onClick = onQuickCompose,
                                        modifier = Modifier.testTag("inbox_empty_compose_button")
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Section A: Matching Conversations / Chats (or normal full Inbox list when not searching)
                if (trimmedQuery.isNotEmpty() && visibleConversations.isNotEmpty()) {
                    item(key = "search_section_chats", contentType = "search_section_header") {
                        SearchSectionHeader(
                            title = s.searchSectionChats,
                            count = visibleConversations.size
                        )
                    }
                }
                itemsIndexed(
                    items = visibleConversations,
                    key = { _, it -> "${it.isBlockedAdThread}_${it.normalizedPhone}" },
                    contentType = { _, _ -> "conversation_row" }
                ) { index, thread ->
                    val isThreadSelected = thread.normalizedPhone in selectedThreadKeys
                    PremiumConversationRow(
                        thread = thread,
                        rowShape = RoundedCornerShape(20.dp),
                        showBottomDivider = false,
                        highlightQuery = trimmedQuery,
                        isSelected = isThreadSelected,
                        isSelectionMode = isSelectionMode,
                        isDark = isDarkTheme,
                        modifier = Modifier.animateItem(),
                        onViewProfile = {
                            if (isSelectionMode) {
                                selectedThreadKeys = if (isThreadSelected) {
                                    selectedThreadKeys - thread.normalizedPhone
                                } else {
                                    selectedThreadKeys + thread.normalizedPhone
                                }
                            } else {
                                inspectedProfileTarget = thread.displayName to thread.phoneNumber
                            }
                        },
                        onAllowBlockedAd = if (thread.isBlockedAdThread) {
                            { onAllowBlockedAdSender(thread.displayName, thread.phoneNumber) }
                        } else null,
                        onClick = {
                            if (isSelectionMode) {
                                selectedThreadKeys = if (isThreadSelected) {
                                    selectedThreadKeys - thread.normalizedPhone
                                } else {
                                    selectedThreadKeys + thread.normalizedPhone
                                }
                            } else if (trimmedQuery.isNotEmpty() && thread.matchedMessage != null) {
                                onOpenConversationAtMessage(
                                    thread.displayName,
                                    thread.phoneNumber,
                                    thread.matchedMessage.id,
                                    trimmedQuery
                                )
                            } else {
                                onOpenConversation(thread.displayName, thread.phoneNumber)
                            }
                        },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedThreadKeys = selectedThreadKeys + thread.normalizedPhone
                            popViewAnchorThread = thread
                        }
                    )
                }

                // Section B: Individual Matching SMS Messages across all chats (tap to jump straight to that exact SMS)
                if (matchedSmsItems.isNotEmpty()) {
                    item(key = "search_section_messages", contentType = "search_section_header") {
                        SearchSectionHeader(
                            title = s.searchSectionMessages,
                            count = matchedSmsItems.size,
                            modifier = Modifier.padding(top = if (visibleConversations.isNotEmpty()) 8.dp else 0.dp)
                        )
                    }
                    itemsIndexed(
                        items = matchedSmsItems,
                        key = { _, item -> "sms_search_hit_${item.message.id}" },
                        contentType = { _, _ -> "sms_search_hit" }
                    ) { _, item ->
                        SmsSearchResultRow(
                            item = item,
                            query = trimmedQuery,
                            isDark = isDarkTheme,
                            modifier = Modifier.animateItem(),
                            onClick = {
                                onOpenConversationAtMessage(
                                    item.displayName,
                                    item.phoneNumber,
                                    item.message.id,
                                    trimmedQuery
                                )
                            }
                        )
                    }
                }

                // Section C: Saved Contacts without an active thread yet
                if (matchedNewContacts.isNotEmpty()) {
                    item(key = "search_section_contacts", contentType = "search_section_header") {
                        SearchSectionHeader(
                            title = s.searchSectionContacts,
                            count = matchedNewContacts.size,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    itemsIndexed(
                        items = matchedNewContacts,
                        key = { _, it -> "contact_match_${it.id}" },
                        contentType = { _, _ -> "contact_search_match" }
                    ) { idx, contact ->
                        val (avatarBg, avatarFg) = remember(contact.phoneNumber, isDarkTheme) {
                            android17AvatarColors(contact.phoneNumber, isDarkTheme)
                        }
                        val rowShape = oneUiGroupedItemShape(idx, matchedNewContacts.size)
                        val highlightColor = MaterialTheme.colorScheme.primary
                        val highlightBg = MaterialTheme.colorScheme.primaryContainer
                        Surface(
                            shape = rowShape,
                            color = conversationRowContainerColor(
                                isDark = isDarkTheme,
                                isSelected = false,
                                hasUnread = false
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .clickable { onOpenConversation(contact.name, contact.phoneNumber) }
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(avatarBg)
                                            .clickable {
                                                inspectedProfileTarget = contact.name to contact.phoneNumber
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = extractInitials(contact.name),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = avatarFg
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = buildSearchHighlightedText(contact.name, trimmedQuery, highlightColor, highlightBg),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildSearchHighlightedText(contact.phoneNumber, trimmedQuery, highlightColor, highlightBg),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ChatBubbleOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = s.searchStartNewChat,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                if (idx < matchedNewContacts.lastIndex) {
                                    OneUiListDivider()
                                }
                            }
                        }
                    }
                }

                item(key = "inbox_bottom_spacer") { Spacer(modifier = Modifier.height(104.dp)) }
            }
        }

        AnimatedVisibility(
            visible = isSelectionMode && popViewAnchorThread == null,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it }
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(
                animationSpec = tween(180, easing = MengiEmphasizedAccelerate),
                targetOffsetY = { it }
            ) + fadeOut(tween(130)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            val allVisibleKeys = conversations.mapTo(HashSet(conversations.size)) { it.normalizedPhone }
            val isAllSelected = allVisibleKeys.isNotEmpty() && selectedThreadKeys.containsAll(allVisibleKeys)
            val allSelectedPinned = selectedThreadKeys.isNotEmpty() && selectedThreadKeys.all { it in pinnedChats }
            ConversationMultiSelectFloatingBar(
                selectedCount = selectedThreadKeys.size,
                totalCount = conversations.size.coerceAtLeast(selectedThreadKeys.size),
                isAllSelected = isAllSelected,
                allSelectedPinned = allSelectedPinned,
                isSw = isSw,
                onMarkAllToggle = {
                    selectedThreadKeys = if (isAllSelected) emptySet() else allVisibleKeys
                },
                onTogglePin = {
                    onSetPinConversations(selectedThreadKeys, !allSelectedPinned)
                    selectedThreadKeys = emptySet()
                },
                onMarkRead = {
                    onMarkConversationsRead(selectedThreadKeys)
                    selectedThreadKeys = emptySet()
                },
                onDelete = {
                    onDeleteConversations(selectedThreadKeys)
                    selectedThreadKeys = emptySet()
                },
                onOpenMorePopView = {
                    val anchor = conversations.firstOrNull { it.normalizedPhone in selectedThreadKeys }
                        ?: conversations.firstOrNull()
                    if (anchor != null) {
                        popViewAnchorThread = anchor
                    }
                },
                onExitSelection = {
                    selectedThreadKeys = emptySet()
                }
            )
        }

        AnimatedVisibility(
            visible = !(isSelectionMode && popViewAnchorThread == null),
            enter = mengiPopScaleEnter(),
            exit = mengiPopScaleExit(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 12.dp)
        ) {
            NextGenGradientFab(
                text = "",
                icon = Icons.Filled.Edit,
                onClick = onQuickCompose,
                modifier = Modifier.testTag("inbox_compose_fab")
            )
        }
    }

    val activePopThread = popViewAnchorThread
    if (activePopThread != null) {
        val allVisibleKeys = conversations.mapTo(HashSet(conversations.size)) { it.normalizedPhone }
        val effectiveSelectedKeys = if (selectedThreadKeys.isNotEmpty()) {
            selectedThreadKeys
        } else {
            setOf(activePopThread.normalizedPhone)
        }
        val isAllSelected = allVisibleKeys.isNotEmpty() && effectiveSelectedKeys.containsAll(allVisibleKeys)
        val anchorMuteKey = SmsAdBlockerEngine.canonicalSenderKey(activePopThread.phoneNumber)
        val isAnchorMuted = anchorMuteKey.isNotEmpty() && anchorMuteKey in settings.mutedNotificationSenders
        val isAnchorPinned = effectiveSelectedKeys.isNotEmpty() && effectiveSelectedKeys.all { it in pinnedChats }
        val canCallAnchor = activePopThread.phoneNumber.count { it.isDigit() } >= 3

        ConversationListPopViewDialog(
            anchorThread = activePopThread,
            selectedCount = effectiveSelectedKeys.size,
            totalCount = conversations.size.coerceAtLeast(effectiveSelectedKeys.size),
            isAllSelected = isAllSelected,
            isAnchorMuted = isAnchorMuted,
            isAnchorPinned = isAnchorPinned,
            isSw = isSw,
            canCallAnchor = canCallAnchor,
            onMarkAll = {
                selectedThreadKeys = allVisibleKeys
            },
            onUnmarkAll = {
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
            },
            onSelectMoreOnList = {
                selectedThreadKeys = effectiveSelectedKeys
                popViewAnchorThread = null
            },
            onTogglePinSelected = {
                onSetPinConversations(effectiveSelectedKeys, !isAnchorPinned)
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
            },
            onDeleteSelected = {
                onDeleteConversations(effectiveSelectedKeys)
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
            },
            onMarkSelectedRead = {
                onMarkConversationsRead(effectiveSelectedKeys)
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
            },
            onToggleMuteSelected = {
                val targetSenders = conversations
                    .filter { it.normalizedPhone in effectiveSelectedKeys }
                    .map { it.phoneNumber.ifBlank { it.displayName } }
                    .ifEmpty { listOf(activePopThread.phoneNumber.ifBlank { activePopThread.displayName }) }
                onToggleMuteConversations(targetSenders, !isAnchorMuted)
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
            },
            onOpenAnchorChat = {
                val name = activePopThread.displayName
                val phone = activePopThread.phoneNumber
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
                onOpenConversation(name, phone)
            },
            onViewAnchorProfile = {
                val name = activePopThread.displayName
                val phone = activePopThread.phoneNumber
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
                inspectedProfileTarget = name to phone
            },
            onCallAnchor = {
                val name = activePopThread.displayName
                val phone = activePopThread.phoneNumber
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
                com.example.service.MengiCallBridge.launchCall(context, phone, name)
            },
            onCopyAnchorNumber = {
                val copyValue = activePopThread.phoneNumber.ifBlank { activePopThread.displayName }
                runCatching {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("phone", copyValue))
                }
                onShowMessage(
                    if (isSw) "Imenakiliwa: $copyValue" else "Copied: $copyValue"
                )
                selectedThreadKeys = emptySet()
                popViewAnchorThread = null
            },
            onAllowBlockedAd = if (activePopThread.isBlockedAdThread) {
                {
                    onAllowBlockedAdSender(activePopThread.displayName, activePopThread.phoneNumber)
                    selectedThreadKeys = emptySet()
                    popViewAnchorThread = null
                }
            } else null,
            onDismiss = {
                popViewAnchorThread = null
                if (selectedThreadKeys.size <= 1) {
                    selectedThreadKeys = emptySet()
                }
            }
        )
    }

    if (activeSecretReader != null) {
        SecretBurnReaderDialog(
            message = activeSecretReader,
            autoBurnOnClose = activeSecretReader.isSecretBurnAfterRead || settings.autoDeleteSecretAfterRead,
            onClose = onCloseSecretReader
        )
    }

    val profileTarget = inspectedProfileTarget
    if (profileTarget != null) {
        val (targetName, targetPhone) = profileTarget
        val matchingLocal = remember(contacts, targetPhone) {
            val norm = ContactsLoader.normalizePhone(targetPhone)
            contacts.any { it.isLocalSaved && ContactsLoader.normalizePhone(it.phoneNumber) == norm }
        }
        ContactFullDetailsSheet(
            contactName = targetName,
            phoneNumber = targetPhone,
            isLocalSaved = matchingLocal,
            allMessages = messages,
            onOpenConversation = { name, phone ->
                onOpenConversation(name, phone)
            },
            onSaveContactName = onSaveContactName,
            onShowMessage = onShowMessage,
            onDismiss = { inspectedProfileTarget = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PremiumConversationRow(
    thread: ConversationThread,
    rowShape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(20.dp),
    showBottomDivider: Boolean = false,
    highlightQuery: String = "",
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    isDark: Boolean = false,
    modifier: Modifier = Modifier,
    onViewProfile: () -> Unit = {},
    onAllowBlockedAd: (() -> Unit)? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val previewMsg = thread.matchedMessage ?: thread.latestMessage
    val hasUnread = thread.unreadCount > 0
    val (avatarBg, avatarFg) = remember(thread.normalizedPhone, isDark) {
        android17AvatarColors(thread.normalizedPhone, isDark)
    }
    val formattedTime = remember(previewMsg.timestamp, s.convYesterday) {
        formatSmartConversationTime(previewMsg.timestamp, s.convYesterday)
    }
    val highlightColor = MaterialTheme.colorScheme.primary
    val highlightBg = MaterialTheme.colorScheme.primaryContainer

    val cardShape = RoundedCornerShape(24.dp)
    val avatarShape = CircleShape
    val targetRowBg = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        thread.isBlockedAdThread -> MaterialTheme.colorScheme.errorContainer
        hasUnread -> conversationRowContainerColor(
            isSelected = false,
            isBlockedAd = false,
            hasUnread = true,
            isDark = isDark
        )
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val rowBg = targetRowBg

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(rowBg)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("conversation_row_${thread.normalizedPhone}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // Smooth Circular Matte Avatar with Animated Selection Checkmark
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier
                    .clip(avatarShape)
                    .clickable(onClick = onViewProfile)
                    .testTag("inbox_avatar_profile_${thread.normalizedPhone}")
            ) {
                AnimatedContent(
                    targetState = isSelected,
                    transitionSpec = {
                        (scaleIn(
                            initialScale = 0.72f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium)
                        ) + fadeIn(tween(150))) togetherWith
                            (scaleOut(targetScale = 0.72f, animationSpec = tween(110)) + fadeOut(tween(110)))
                    },
                    label = "avatar_select_swap"
                ) { selected ->
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(avatarShape)
                            .background(if (selected) MaterialTheme.colorScheme.primary else avatarBg),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else if (thread.isSilentUnknownThread && thread.displayName == thread.phoneNumber) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsOff,
                                contentDescription = s.contactDetailsViewProfileCd,
                                tint = avatarFg,
                                modifier = Modifier.size(21.dp)
                            )
                        } else {
                            Text(
                                text = extractInitials(thread.displayName),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = avatarFg
                            )
                        }
                    }
                }
                if (thread.hasSecretMessage && !isSelected) {
                    Box(
                        modifier = Modifier
                            .background(rowBg, CircleShape)
                            .padding(1.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = buildSearchHighlightedText(
                                text = thread.displayName,
                                query = highlightQuery,
                                highlightColor = highlightColor,
                                highlightBg = highlightBg
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                lineHeight = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (thread.isPinned) {
                            Icon(
                                imageVector = Icons.Filled.PushPin,
                                contentDescription = if (s.btnCancel == "Ghairi") "Imebandikwa Juu" else "Pinned",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .rotate(45f)
                                    .testTag("pinned_chat_badge_${thread.normalizedPhone}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (onAllowBlockedAd != null) {
                        Surface(
                            onClick = onAllowBlockedAd,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = s.adBlockerAllowSenderBtn,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (hasUnread) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                ),
                                color = if (hasUnread) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (previewMsg.direction == MessageDirection.OUTGOING) {
                        if (previewMsg.status == MessageStatus.SENDING) {
                            com.example.ui.components.NeonCherrySendingLoader(
                                size = 13.dp,
                                strokeWidth = 1.05.dp
                            )
                        } else {
                            val (tickIcon, tickColor) = when (previewMsg.status) {
                                MessageStatus.DELIVERED -> Icons.Filled.DoneAll to MaterialTheme.colorScheme.primary
                                MessageStatus.SENT -> Icons.Filled.Done to MaterialTheme.colorScheme.onSurfaceVariant
                                MessageStatus.FAILED -> Icons.Filled.ErrorOutline to MaterialTheme.colorScheme.error
                                else -> Icons.Filled.Done to MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Icon(
                                imageVector = tickIcon,
                                contentDescription = null,
                                tint = tickColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (previewMsg.isSecretBurnAfterRead) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = s.secretCardMask,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = MaterialTheme.colorScheme.tertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        val preview = remember(previewMsg.body, highlightQuery) {
                            if (highlightQuery.isNotEmpty()) {
                                extractSearchSnippet(previewMsg.body, highlightQuery, maxChars = 130)
                            } else {
                                previewMsg.body
                            }
                        }
                        Text(
                            text = buildSearchHighlightedText(
                                text = preview,
                                query = highlightQuery,
                                highlightColor = highlightColor,
                                highlightBg = highlightBg
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 14.2.sp,
                                lineHeight = 20.sp
                            ),
                            color = if (hasUnread) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = if (highlightQuery.isNotEmpty()) 2 else 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (highlightQuery.isNotEmpty() && thread.matchedMessageCount > 1) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 2.5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${thread.matchedMessageCount} SMS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else if (hasUnread) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 8.dp, vertical = 2.5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (thread.unreadCount > 99) "99+" else thread.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else if (thread.isSilentUnknownThread) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SmsSearchResultRow(
    item: SmsSearchResultItem,
    query: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val msg = item.message
    val (avatarBg, avatarFg) = remember(item.normalizedPhone, isDark) {
        android17AvatarColors(item.normalizedPhone, isDark)
    }
    val formattedTime = remember(msg.timestamp, s.convYesterday) {
        formatSmartConversationTime(msg.timestamp, s.convYesterday)
    }
    val snippet = remember(msg.body, query) {
        extractSearchSnippet(msg.body, query, maxChars = 150)
    }
    val highlightColor = MaterialTheme.colorScheme.primary
    val highlightBg = MaterialTheme.colorScheme.primaryContainer
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClick = onClick)
            .testTag("sms_search_result_${msg.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = extractInitials(item.displayName),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = avatarFg
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildSearchHighlightedText(
                            text = item.displayName,
                            query = query,
                            highlightColor = highlightColor,
                            highlightBg = highlightBg
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (msg.direction == MessageDirection.OUTGOING) {
                        if (msg.status == MessageStatus.SENDING) {
                            com.example.ui.components.NeonCherrySendingLoader(
                                modifier = Modifier.padding(top = 2.dp),
                                size = 13.dp,
                                strokeWidth = 1.05.dp
                            )
                        } else {
                            val (tickIcon, tickColor) = when (msg.status) {
                                MessageStatus.DELIVERED -> Icons.Filled.DoneAll to MaterialTheme.colorScheme.primary
                                MessageStatus.SENT -> Icons.Filled.Done to MaterialTheme.colorScheme.onSurfaceVariant
                                MessageStatus.FAILED -> Icons.Filled.ErrorOutline to MaterialTheme.colorScheme.error
                                else -> Icons.Filled.Done to MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Icon(
                                imageVector = tickIcon,
                                contentDescription = null,
                                tint = tickColor,
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = buildSearchHighlightedText(
                            text = snippet,
                            query = query,
                            highlightColor = highlightColor,
                            highlightBg = highlightBg
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.8.sp,
                            lineHeight = 19.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

internal fun extractInitials(displayName: String): String {
    val clean = displayName.trim()
    if (clean.isEmpty()) return "?"
    val parts = clean.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
        clean.first().isLetter() -> clean.take(2).uppercase()
        else -> clean.filter { it.isDigit() }.takeLast(2).ifEmpty { "#" }
    }
}

private val inboxTimeFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
}
private val inboxSameYearFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
}
private val inboxOtherYearFormat = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
}
private val inboxCalendarPool = object : ThreadLocal<Calendar>() {
    override fun initialValue(): Calendar = Calendar.getInstance()
}

private fun formatSmartConversationTime(timestamp: Long, yesterdayLabel: String): String {
    val cal = inboxCalendarPool.get() ?: Calendar.getInstance()
    cal.timeInMillis = System.currentTimeMillis()
    val nowYear = cal.get(Calendar.YEAR)
    val nowDay = cal.get(Calendar.DAY_OF_YEAR)
    cal.timeInMillis = timestamp
    val sameYear = nowYear == cal.get(Calendar.YEAR)
    val dayDiff = nowDay - cal.get(Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> (inboxTimeFormat.get() ?: SimpleDateFormat("HH:mm", Locale.getDefault())).format(Date(timestamp))
        sameYear && dayDiff == 1 -> yesterdayLabel
        sameYear -> (inboxSameYearFormat.get() ?: SimpleDateFormat("dd MMM", Locale.getDefault())).format(Date(timestamp))
        else -> (inboxOtherYearFormat.get() ?: SimpleDateFormat("dd/MM/yy", Locale.getDefault())).format(Date(timestamp))
    }
}

@Composable
fun SecretBurnReaderDialog(
    message: DecryptedSmsMessage,
    autoBurnOnClose: Boolean,
    onClose: (burnNow: Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val allowHardwareFlagSecure = !isEmulatorOrVirtualStream()
        val wasAlreadySecure = ((window?.attributes?.flags ?: 0) and WindowManager.LayoutParams.FLAG_SECURE) != 0
        if (allowHardwareFlagSecure) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (allowHardwareFlagSecure && !wasAlreadySecure) {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    AlertDialog(
        onDismissRequest = { onClose(autoBurnOnClose) },
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        icon = {
            Icon(
                imageVector = if (autoBurnOnClose) Icons.Filled.LocalFireDepartment else Icons.Filled.Shield,
                contentDescription = null,
                tint = if (autoBurnOnClose) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = message.contactName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = message.phoneNumber,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                val readerDesc = if (autoBurnOnClose) s.secretReaderAutoBurnDesc else s.secretReaderNormalDesc
                if (readerDesc.isNotBlank()) {
                    Text(
                        text = readerDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onClose(true) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("secret_reader_burn_button")
            ) {
                Text(s.secretReaderBurnBtn)
            }
        },
        dismissButton = {
            if (!autoBurnOnClose) {
                TextButton(onClick = { onClose(false) }) {
                    Text(s.secretReaderCloseOnlyBtn)
                }
            }
        }
    )
}
