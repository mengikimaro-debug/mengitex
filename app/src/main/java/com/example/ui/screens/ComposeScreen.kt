package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ContactItem
import com.example.data.DecryptedTemplate
import com.example.security.VaultCryptoManager
import com.example.service.ContactsLoader
import com.example.service.DetectedSimCard
import com.example.service.SmsLinkDetector
import com.example.service.VoiceDictationHelper
import com.example.ui.components.ComposerDetectedLinkBanner
import com.example.ui.components.LinkHighlightVisualTransformation
import com.example.ui.components.LuxuryActionMode
import com.example.ui.components.LuxuryComposerActionButton
import com.example.ui.components.LuxuryComposerCapsule
import com.example.ui.components.LuxuryComposerLeadingOrb
import com.example.ui.components.LuxuryPopCardSurface
import com.example.ui.components.LuxurySimSwitchPopup
import com.example.ui.components.MengiSearchBar
import com.example.ui.components.OneUi85SubScreenHeader
import com.example.ui.components.PulsingStatusDot
import com.example.ui.components.VoiceWaveformVisualizer
import com.example.ui.components.luxuryComposerBackdrop
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.android17AvatarColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComposeScreen(
    contacts: List<ContactItem>,
    selectedRecipients: List<ContactItem>,
    templates: List<DecryptedTemplate>,
    detectedSims: List<DetectedSimCard>,
    selectedSimSubId: Int,
    bodyText: String,
    partsCount: Int,
    isSecretBurn: Boolean,
    hasSmsPermission: Boolean,
    hasContactsPermission: Boolean,
    hasMicPermission: Boolean,
    onBack: () -> Unit,
    onRequestPermissions: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onAppendVoiceText: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onToggleRecipient: (ContactItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    onAddManualRecipient: (name: String, phone: String, saveToList: Boolean) -> Unit,
    onSelectSim: (Int) -> Unit,
    onBodyChange: (String) -> Unit,
    onSecretBurnChange: (Boolean) -> Unit,
    onUseTemplate: (DecryptedTemplate) -> Unit,
    onSendNow: (useSystemFallback: Boolean) -> Unit,
    onSchedule: (triggerAtMillis: Long) -> Unit
) {
    BackHandler(onBack = onBack)
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val isSw = s.btnCancel == "Ghairi"

    var contactSearch by remember { mutableStateOf("") }
    var directPhoneInput by remember { mutableStateOf("") }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showKeystoreDialog by remember { mutableStateOf(false) }
    var popViewedContact by remember { mutableStateOf<ContactItem?>(null) }
    // Always keep contacts & search bar visible so user can search or pick numbers anytime
    var expandContactsPicker by remember { mutableStateOf(true) }
    var isVoiceListening by remember { mutableStateOf(false) }
    var voiceRmsLevel by remember { mutableFloatStateOf(0f) }
    var partialVoicePreview by remember { mutableStateOf("") }

    val composeKeystoreFingerprint = remember(selectedRecipients.size) {
        val scope = selectedRecipients.joinToString("_") { it.phoneNumber }.ifBlank { "NEW_MESSAGE_COMPOSE" }
        VaultCryptoManager.computeKeystoreFingerprint(scope)
    }

    val activeSim = remember(detectedSims, selectedSimSubId) {
        detectedSims.firstOrNull { it.subscriptionId == selectedSimSubId } ?: detectedSims.firstOrNull()
    }

    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                onAppendVoiceText(spoken)
                onShowMessage(
                    if (s.language == AppLanguage.SW) "Sauti imebadilishwa kuwa maandishi. Gusa Tuma."
                    else "Voice converted to SMS text. Tap Send."
                )
            }
        }
    }
    val launchSystemVoiceFallback: () -> Unit = {
        val launched = runCatching {
            systemVoiceLauncher.launch(VoiceDictationHelper.buildSystemVoiceIntent(s.language))
        }.isSuccess
        if (!launched) {
            onShowMessage(
                if (s.language == AppLanguage.SW) "Huduma ya sauti haipatikani kwenye simu hii."
                else "Voice recognition is unavailable on this device."
            )
        }
    }
    val voiceHelper = remember(context) {
        VoiceDictationHelper(
            context = context,
            onListeningChanged = { listening ->
                isVoiceListening = listening
                if (!listening) partialVoicePreview = ""
            },
            onRmsLevelChanged = { rms -> voiceRmsLevel = rms },
            onPartialTranscript = { partial -> partialVoicePreview = partial },
            onFinalTranscript = { transcript ->
                partialVoicePreview = ""
                onAppendVoiceText(transcript)
                onShowMessage(
                    if (s.language == AppLanguage.SW) "Sauti imeingizwa kwenye ujumbe. Gusa Tuma."
                    else "Voice added to message. Tap Send."
                )
            },
            onError = { err -> onShowMessage(err) },
            onRequestSystemFallback = launchSystemVoiceFallback
        )
    }

    DisposableEffect(voiceHelper) {
        onDispose { voiceHelper.stopListening() }
    }

    val filteredContacts = remember(contacts, contactSearch) {
        val q = contactSearch.trim()
        if (q.isEmpty()) contacts
        else contacts.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.phoneNumber.contains(q, ignoreCase = true)
        }
    }

    val searchDigitsCandidate = remember(contactSearch) {
        val cleaned = contactSearch.trim()
        val digits = cleaned.filter { it.isDigit() }
        if (digits.length >= 3) cleaned else null
    }

    val selectedNorms = remember(selectedRecipients) {
        selectedRecipients.map { ContactsLoader.normalizePhone(it.phoneNumber) }.toSet()
    }

    val isDark = LocalIsDarkTheme.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        OneUi85SubScreenHeader(
            title = s.composeTitle,
            subtitle = activeSim?.let { "SIM ${it.slotIndex}" },
            backIcon = Icons.AutoMirrored.Filled.ArrowBack,
            backContentDescription = s.cdBack,
            backTestTag = "compose_back_button",
            onBack = onBack
        )

        // 2. Scrollable Middle Content: SIM Selector + Direct Add Phone Number + Contact Search Bar + Contacts List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            if (!hasSmsPermission || !hasContactsPermission) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.permBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                if (s.permBannerSub.isNotBlank()) {
                                    Text(
                                        text = s.permBannerSub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onRequestPermissions,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("compose_request_permissions_button")
                            ) {
                                Text(s.btnGrant)
                            }
                        }
                    }
                }
            }

            // Detected SIM Card Selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.simSelectorHeader,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (detectedSims.isEmpty()) {
                            item {
                                FilterChip(
                                    selected = true,
                                    onClick = onRequestPermissions,
                                    border = null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    label = { Text(s.simDefaultFallback) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.SimCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                )
                            }
                        } else {
                            items(detectedSims, key = { it.subscriptionId }) { sim ->
                                val isSelected = sim.subscriptionId == selectedSimSubId ||
                                    (selectedSimSubId == -1 && sim == detectedSims.first())
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectSim(sim.subscriptionId) },
                                    border = null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    label = { Text(sim.displayName) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Filled.Check else Icons.Filled.SimCard,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("sim_chip_${sim.slotIndex}")
                                )
                            }
                        }
                    }
                }
            }

            // Recipients + Direct Add Phone Number + Contact Search Bar + Scrollable Contacts Card
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                    tonalElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    border = BorderStroke(0.85.dp, luxuryVerticalRimBrush(highlighted = true)),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.GroupAdd,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = s.recipientsHeader(selectedRecipients.size),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = { showAddFriendDialog = true },
                                    modifier = Modifier.testTag("compose_add_manual_number_button")
                                ) {
                                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(s.btnAddNumber)
                                }
                                TextButton(onClick = { expandContactsPicker = !expandContactsPicker }) {
                                    Text(if (expandContactsPicker) s.btnHideList else s.btnShowList)
                                }
                            }
                        }

                        // Selected Recipients Chips (shows both Name and Phone Number)
                        if (selectedRecipients.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                selectedRecipients.forEach { person ->
                                    val chipLabel = if (person.name != person.phoneNumber && person.phoneNumber.isNotBlank()) {
                                        "${person.name} (${person.phoneNumber})"
                                    } else {
                                        person.name
                                    }
                                    InputChip(
                                        selected = true,
                                        onClick = { onToggleRecipient(person) },
                                        border = null,
                                        colors = InputChipDefaults.inputChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                            selectedTrailingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        label = {
                                            Text(
                                                text = chipLabel,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        // A. Direct Add Phone Number Bar ("sehemu kuadd namba")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = directPhoneInput,
                                onValueChange = { directPhoneInput = it },
                                placeholder = {
                                    Text(
                                        text = if (isSw) "Andika namba ya simu kuongeza (mf. 07...)" else "Type phone number to add...",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Phone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("compose_direct_phone_input")
                            )
                            Button(
                                onClick = {
                                    val cleaned = directPhoneInput.trim()
                                    if (cleaned.length >= 3) {
                                        onAddManualRecipient(cleaned, cleaned, false)
                                        directPhoneInput = ""
                                    }
                                },
                                enabled = directPhoneInput.trim().length >= 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("compose_direct_phone_add_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSw) "Ongeza" else "Add")
                            }
                        }

                        // B. Contact Search Bar + Scrollable Contacts List ("namba zitokee kwa contact na bar search")
                        AnimatedVisibility(
                            visible = expandContactsPicker,
                            enter = com.example.ui.components.mengiExpandEnter(),
                            exit = com.example.ui.components.mengiExpandExit()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                MengiSearchBar(
                                    query = contactSearch,
                                    onQueryChange = { contactSearch = it },
                                    placeholder = if (isSw) "Tafuta jina au namba kwenye Contacts..." else s.contactsSearchHint,
                                    clearContentDescription = s.btnClose,
                                    inputTestTag = "compose_contact_search_input"
                                )

                                // If user typed digits in the search bar, offer 1-tap Add Number
                                if (searchDigitsCandidate != null) {
                                    Surface(
                                        onClick = {
                                            onAddManualRecipient(searchDigitsCandidate, searchDigitsCandidate, false)
                                            contactSearch = ""
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("compose_search_add_number_pill")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PersonAdd,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = if (isSw) {
                                                    "+ Ongeza Namba Mpya: $searchDigitsCandidate"
                                                } else {
                                                    "+ Add Phone Number: $searchDigitsCandidate"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isSw) {
                                                "Anwani (${filteredContacts.size})"
                                            } else {
                                                "Contacts (${filteredContacts.size})"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                onClick = onSelectAll,
                                                enabled = contacts.isNotEmpty(),
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("compose_select_all_contacts")
                                            ) {
                                                Text(
                                                    text = s.btnAll,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = onClearAll,
                                                enabled = selectedRecipients.isNotEmpty(),
                                                shape = RoundedCornerShape(50),
                                                color = if (selectedRecipients.isNotEmpty()) {
                                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainer
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Text(
                                                    text = s.btnClear,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (selectedRecipients.isNotEmpty()) {
                                                        MaterialTheme.colorScheme.onSurface
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                    },
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (filteredContacts.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = s.contactsEmptyTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 220.dp)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        filteredContacts.take(150).forEach { contact ->
                                            val checked = selectedNorms.contains(ContactsLoader.normalizePhone(contact.phoneNumber))
                                            val (avatarBg, avatarFg) = remember(contact.phoneNumber, isDark) {
                                                android17AvatarColors(contact.phoneNumber, isDark)
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = if (checked) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLow
                                                },
                                                border = BorderStroke(
                                                    if (checked) 1.2.dp else 0.9.dp,
                                                    luxuryVerticalRimBrush(highlighted = checked)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .premiumBounceClickable(pressedScale = 0.98f) { onToggleRecipient(contact) }
                                                    .testTag("contact_row_${contact.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Checkbox(
                                                        checked = checked,
                                                        onCheckedChange = { onToggleRecipient(contact) }
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .clip(CircleShape)
                                                            .background(avatarBg),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = contact.name.take(1).uppercase(),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = avatarFg
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = contact.name,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = contact.phoneNumber,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                    // 1-tap Contact Pop View button ("Upande wa contact Niki view contact iwe kwa pop")
                                                    IconButton(
                                                        onClick = { popViewedContact = contact },
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .testTag("compose_contact_pop_view_${contact.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.AccountCircle,
                                                            contentDescription = s.contactDetailsViewProfileCd,
                                                            tint = MaterialTheme.colorScheme.secondary,
                                                            modifier = Modifier.size(20.dp)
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
                }
            }

            // Quick Template Picker Row
            if (templates.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.quickTemplatesHeader,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(templates.take(8), key = { it.id }) { tmpl ->
                                AssistChip(
                                    onClick = { onUseTemplate(tmpl) },
                                    border = null,
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                        leadingIconContentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    label = { Text(tmpl.title) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.Description,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        }

        // 3. Signature Floating Sculpted Composer Dock
        val canAct = selectedRecipients.isNotEmpty() && bodyText.isNotBlank()
        var isComposeInputFocused by remember { mutableStateOf(false) }
        var showSendSimPopup by remember { mutableStateOf(false) }
        val composeHaptic = LocalHapticFeedback.current

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryComposerBackdrop(MaterialTheme.colorScheme.background)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Row 1: Flush Metadata Bar (Full-label Secret Burn left + Full-label Char/Parts Counter right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = { onSecretBurnChange(!isSecretBurn) }
                            )
                            .testTag("compose_secret_burn_switch"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSecretBurn) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = if (isSecretBurn) {
                                null
                            } else {
                                BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.78f))
                            },
                            modifier = Modifier.height(34.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = s.secretBurnToggleTitle,
                                    tint = if (isSecretBurn) {
                                        MaterialTheme.colorScheme.onTertiary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(13.5.dp)
                                )
                                Text(
                                    text = s.secretBurnToggleTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = if (isSecretBurn) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isSecretBurn) {
                                        MaterialTheme.colorScheme.onTertiary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = { showKeystoreDialog = true }
                            ),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.78f)),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = s.charPartsCounter(bodyText.length, partsCount),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.2.sp
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                val draftLinks = remember(bodyText) {
                    SmsLinkDetector.extractLinksFromText(bodyText)
                }
                AnimatedVisibility(
                    visible = draftLinks.isNotEmpty(),
                    enter = com.example.ui.components.mengiExpandEnter(),
                    exit = com.example.ui.components.mengiExpandExit()
                ) {
                    ComposerDetectedLinkBanner(
                        links = draftLinks,
                        isSw = isSw,
                        onOpenLink = { link ->
                            if (!SmsLinkDetector.openLinkExternally(context, link.openUrl)) {
                                onShowMessage(
                                    if (isSw) "Hakuna browser iliyopatikana kufungua link hii."
                                    else "No browser app found to open this link."
                                )
                            }
                        },
                        onCopyLink = { link ->
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("MengiTex Link", link.openUrl))
                            onShowMessage(if (isSw) "Link imenakiliwa." else "Link copied.")
                        },
                        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
                    )
                }

                // Floating Live Voice Waveform & Real-Time Transcript Banner
                AnimatedVisibility(
                    visible = isVoiceListening,
                    enter = com.example.ui.components.mengiExpandEnter(),
                    exit = com.example.ui.components.mengiExpandExit()
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(0.95.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.50f)),
                        shadowElevation = if (isDark) 0.dp else 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PulsingStatusDot(color = MaterialTheme.colorScheme.error, size = 7.dp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = partialVoicePreview.ifBlank {
                                        if (s.language == AppLanguage.SW) "Inasikiliza — ongea ujumbe wako…" else s.voiceListeningHint
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (s.language == AppLanguage.SW) "Sauti → Maandishi ya SMS" else "Voice → SMS text",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            VoiceWaveformVisualizer(
                                rmsLevel = voiceRmsLevel,
                                color = MaterialTheme.colorScheme.primary,
                                barCount = 5
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { voiceHelper.finishListening() }
                                    .testTag("compose_voice_done_button")
                            ) {
                                Text(
                                    text = if (s.language == AppLanguage.SW) "Maliza" else "Done",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Matched Signature Pair: Floating 58dp Input Capsule + Matched 58dp Sculpted Send Jewel
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    LuxuryComposerCapsule(
                        isFocused = isComposeInputFocused,
                        isSecretBurnArmed = isSecretBurn,
                        modifier = Modifier.weight(1f)
                    ) {
                        LuxuryComposerLeadingOrb(
                            icon = Icons.Filled.ScheduleSend,
                            contentDescription = s.btnSchedule,
                            active = canAct,
                            enabled = canAct,
                            testTag = "compose_schedule_button",
                            onClick = { showScheduleDialog = true }
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .align(Alignment.CenterVertically)
                                .padding(start = 4.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (bodyText.isEmpty()) {
                                Text(
                                    text = s.unlimitedPlaceholder,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 15.5.sp,
                                        lineHeight = 21.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = bodyText,
                                onValueChange = onBodyChange,
                                minLines = 1,
                                maxLines = 6,
                                visualTransformation = LinkHighlightVisualTransformation(MaterialTheme.colorScheme.primary),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.5.sp,
                                    lineHeight = 21.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isComposeInputFocused = it.isFocused }
                                    .testTag("compose_unlimited_message_input")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .premiumBounceClickable {
                                    if (isVoiceListening) {
                                        voiceHelper.finishListening()
                                    } else if (hasMicPermission) {
                                        voiceHelper.startListening(s.language)
                                    } else {
                                        onRequestMicPermission()
                                    }
                                }
                                .testTag("compose_voice_mic_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isVoiceListening) MaterialTheme.colorScheme.errorContainer
                                        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.9f else 0.75f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isVoiceListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                    contentDescription = s.voiceDictateBtn,
                                    tint = if (isVoiceListening) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Box {
                        LuxuryComposerActionButton(
                            mode = if (canAct) LuxuryActionMode.SEND_READY else LuxuryActionMode.SEND_DISABLED,
                            isSecretBurnArmed = isSecretBurn,
                            contentDescription = s.btnSendCount(selectedRecipients.size),
                            testTag = "compose_send_now_button",
                            enabled = canAct,
                            onClick = {
                                if (hasSmsPermission) onSendNow(false) else onRequestPermissions()
                            },
                            onLongClick = {
                                composeHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showSendSimPopup = true
                            }
                        )

                        LuxurySimSwitchPopup(
                            expanded = showSendSimPopup,
                            sims = detectedSims,
                            activeSim = activeSim,
                            isSw = isSw,
                            onSelectSim = onSelectSim,
                            onDismiss = { showSendSimPopup = false }
                        )
                    }
                }

                if (!hasSmsPermission && selectedRecipients.isNotEmpty() && bodyText.isNotBlank()) {
                    TextButton(
                        onClick = { onSendNow(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("compose_system_fallback_button")
                    ) {
                        Text(s.btnSystemSmsFallback)
                    }
                }
            }
        }
    }

    if (showAddFriendDialog) {
        AddRecipientDialog(
            onDismiss = { showAddFriendDialog = false },
            onAdd = { name, phone, save ->
                onAddManualRecipient(name, phone, save)
                showAddFriendDialog = false
            }
        )
    }

    if (showScheduleDialog) {
        ScheduleTimePickerDialog(
            onDismiss = { showScheduleDialog = false },
            onConfirm = { triggerMillis ->
                showScheduleDialog = false
                onSchedule(triggerMillis)
            }
        )
    }

    if (showKeystoreDialog) {
        KeystoreChatSecurityDialog(
            chatTitle = s.composeTitle,
            scopeKey = composeKeystoreFingerprint,
            encryptedMessageCount = selectedRecipients.size,
            isSecretBurnArmed = isSecretBurn,
            onToggleSecretBurn = { onSecretBurnChange(!isSecretBurn) },
            onCopyFingerprint = { fp ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Keystore Fingerprint", fp))
                onShowMessage(fp)
            },
            onDismiss = { showKeystoreDialog = false }
        )
    }

    // Contact Pop View Dialog when viewing a contact from New Message ("Upande wa contact Niki view contact iwe kwa pop")
    val contactToPop = popViewedContact
    if (contactToPop != null) {
        ComposeContactQuickPopDialog(
            contact = contactToPop,
            isSelected = selectedNorms.contains(ContactsLoader.normalizePhone(contactToPop.phoneNumber)),
            onToggleSelect = {
                onToggleRecipient(contactToPop)
                popViewedContact = null
            },
            onShowMessage = onShowMessage,
            onDismiss = { popViewedContact = null }
        )
    }
}

@Composable
private fun ComposeContactQuickPopDialog(
    contact: ContactItem,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val isSw = s.btnCancel == "Ghairi"
    val fingerprint = remember(contact.phoneNumber) {
        VaultCryptoManager.computeKeystoreFingerprint("CONTACT_${contact.phoneNumber}")
    }

    val isDark = LocalIsDarkTheme.current
    val (avatarBg, avatarFg) = remember(contact.phoneNumber, isDark) {
        android17AvatarColors(contact.phoneNumber, isDark)
    }

    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val popBg = MaterialTheme.colorScheme.surfaceContainerLowest
    val wellBg = MaterialTheme.colorScheme.surfaceContainerLow

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryPopCardSurface(
            shape = RoundedCornerShape(28.dp),
            highlighted = true,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .padding(horizontal = 20.dp)
                .testTag("compose_contact_pop_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isSw) "Taarifa za Mtu" else "Contact Info",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Surface(
                            shape = CircleShape,
                            color = wellBg,
                            border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = s.btnClose,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(avatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = contact.name.take(1).uppercase(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = avatarFg
                    )
                }

                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = wellBg,
                    border = BorderStroke(1.dp, luxuryVerticalRimBrush())
                ) {
                    Text(
                        text = contact.phoneNumber,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            com.example.service.MengiCallBridge.launchCall(context, contact.phoneNumber, contact.name)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (isSw) "Piga" else "Call")
                    }
                    FilledTonalButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText(contact.name, contact.phoneNumber))
                            onShowMessage(s.convProfileNumberCopied)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = wellBg,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, luxuryVerticalRimBrush()),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Copy")
                    }
                }

                Button(
                    onClick = onToggleSelect,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isSelected) {
                            if (isSw) "Ondoa Kwenye Wapokeaji" else "Remove Recipient"
                        } else {
                            if (isSw) "Chagua Kutuma SMS" else "Select for SMS"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddRecipientDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, phone: String, saveToList: Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var saveToList by remember { mutableStateOf(true) }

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
                    text = s.addFriendDialogTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.friendNameLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_friend_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.friendPhoneLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_friend_phone_input")
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = saveToList, onCheckedChange = { saveToList = it })
                    Text(s.saveFriendCheckbox, style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(s.btnCancel) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onAdd(name, phone, saveToList) },
                        enabled = phone.trim().length >= 3,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("add_friend_confirm_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.btnAdd)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleTimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val s = LocalAppStrings.current
    var selectedOffsetMinutes by remember { mutableIntStateOf(15) }
    val targetMillis = remember(selectedOffsetMinutes) {
        Calendar.getInstance().apply {
            add(Calendar.MINUTE, selectedOffsetMinutes)
        }.timeInMillis
    }
    val formatter = remember { SimpleDateFormat("EEE, dd MMM yyyy • HH:mm", Locale.getDefault()) }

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
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                Icons.Filled.ScheduleSend,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    Text(
                        text = s.scheduleDialogTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = s.scheduleWillSendAt(formatter.format(Date(targetMillis))),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    s.schedulePresets.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { (mins, label) ->
                                val isSel = selectedOffsetMinutes == mins
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectedOffsetMinutes = mins },
                                    border = BorderStroke(
                                        1.dp,
                                        luxuryVerticalRimBrush(highlighted = isSel)
                                    ),
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    label = { Text(label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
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
                        onClick = { onConfirm(targetMillis) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("confirm_schedule_sms_button")
                    ) {
                        Text(s.btnSaveSchedule)
                    }
                }
            }
        }
    }
}
