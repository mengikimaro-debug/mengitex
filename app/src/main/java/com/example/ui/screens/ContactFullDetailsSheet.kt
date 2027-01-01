package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DecryptedSmsMessage
import com.example.data.MessageDirection
import com.example.security.VaultCryptoManager
import com.example.service.ContactsLoader
import com.example.service.FullContactDetails
import com.example.ui.components.LuxuryPopCardSurface
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.premiumBounceClickable
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.android17AvatarColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full Contact Details & Profile Pop View accessible both from:
 * 1. Contacts Tab (view ALL Android + MengiTex details for any contact)
 * 2. Messages Conversation List (view any sender's profile from OUTSIDE the chat text)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFullDetailsSheet(
    contactName: String,
    phoneNumber: String,
    isLocalSaved: Boolean = false,
    allMessages: List<DecryptedSmsMessage>,
    onOpenConversation: (name: String, phone: String) -> Unit,
    onSaveContactName: (phone: String, newName: String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current

    val normPhone = remember(phoneNumber) {
        ContactsLoader.normalizePhone(phoneNumber).ifEmpty { phoneNumber.trim() }
    }
    val isDark = LocalIsDarkTheme.current
    val (avatarBg, avatarFg) = remember(normPhone, isDark) {
        android17AvatarColors(normPhone, isDark)
    }
    val isAlphanumeric = remember(phoneNumber) { ContactsLoader.isAlphanumericSender(phoneNumber) }

    val details by produceState<FullContactDetails?>(initialValue = null, contactName, phoneNumber) {
        value = withContext(Dispatchers.IO) {
            ContactsLoader.loadFullContactDetails(context, contactName, phoneNumber)
        }
    }

    val photoBitmap by produceState<ImageBitmap?>(initialValue = null, details?.photoUri) {
        val uriStr = details?.photoUri
        value = if (!uriStr.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        } else {
            null
        }
    }

    val effectiveName = details?.displayName?.ifBlank { contactName } ?: contactName.ifBlank { phoneNumber }
    val effectivePhone = details?.primaryPhone?.ifBlank { phoneNumber } ?: phoneNumber
    val isSw = s.btnCancel == "Ghairi"
    val contactKeystoreFingerprint = remember(normPhone, effectiveName) {
        VaultCryptoManager.computeKeystoreFingerprint("CONTACT_${normPhone}_$effectiveName")
    }

    val threadMessages by produceState(
        initialValue = emptyList<DecryptedSmsMessage>(),
        key1 = allMessages,
        key2 = normPhone,
        key3 = details?.phones
    ) {
        val targetNorms = buildSet {
            add(ContactsLoader.resolveCanonicalThreadKey(phoneNumber, contactName))
            add(normPhone)
            details?.phones?.forEach { entry ->
                val n = ContactsLoader.normalizePhone(entry.number)
                if (n.isNotEmpty()) add(n)
            }
        }
        value = if (allMessages.size <= 3000) {
            allMessages.filter { msg -> msg.canonicalThreadKey in targetNorms }
        } else {
            withContext(Dispatchers.Default) {
                allMessages.filter { msg -> msg.canonicalThreadKey in targetNorms }
            }
        }
    }

    val sentCount = remember(threadMessages) { threadMessages.count { it.direction == MessageDirection.OUTGOING } }
    val recvCount = remember(threadMessages) { threadMessages.count { it.direction == MessageDirection.INCOMING } }
    val secretCount = remember(threadMessages) { threadMessages.count { it.isSecretBurnAfterRead } }
    val latestMsg = threadMessages.firstOrNull()

    var showRenameDialog by remember { mutableStateOf(false) }

    val sourceBadgeText = when {
        details?.isSavedInSystem == true -> s.contactDetailsSourceSystem
        isAlphanumeric -> s.contactDetailsSourceService
        isLocalSaved -> s.contactDetailsSourceLocal
        else -> s.contactDetailsSourceUnsaved
    }

    val cardBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest
    val innerWellBg = if (isDark) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LuxuryPopCardSurface(
            shape = RoundedCornerShape(28.dp),
            highlighted = true,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .testTag("contact_full_details_sheet"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(0.85.dp, luxuryVerticalRimBrush(highlighted = true), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EnhancedEncryption,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isSw) "Taarifa za Contact" else "Contact Info",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Surface(
                            shape = CircleShape,
                            color = cardBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = s.btnClose,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 1. Hero Identity Card (Avatar + Name + Phone Pill + Source Badge)
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(0.95.dp, luxuryVerticalRimBrush()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(86.dp)
                                    .clip(CircleShape)
                                    .background(avatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoBitmap != null) {
                                    Image(
                                        bitmap = photoBitmap!!,
                                        contentDescription = effectiveName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = extractInitials(effectiveName),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = avatarFg
                                    )
                                }
                            }
                            if (details?.isStarred == true) {
                                Box(
                                    modifier = Modifier
                                        .background(cardBg, CircleShape)
                                        .padding(1.5.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = effectiveName,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (effectivePhone.isNotBlank() && effectivePhone != effectiveName) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = innerWellBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Phone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = effectivePhone,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = sourceBadgeText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // 2. Quick Action Tiles (Message • Call • Copy • Share)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ContactDetailActionBtn(
                        icon = Icons.Filled.Sms,
                        label = s.tabMessages,
                        accent = MaterialTheme.colorScheme.primary,
                        cardBg = cardBg,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("contact_details_action_chat"),
                        onClick = {
                            onDismiss()
                            onOpenConversation(effectiveName, effectivePhone)
                        }
                    )
                    if (!isAlphanumeric) {
                        ContactDetailActionBtn(
                            icon = Icons.Filled.Call,
                            label = s.convProfileCall,
                            accent = MaterialTheme.colorScheme.primary,
                            cardBg = cardBg,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("contact_details_action_call"),
                            onClick = {
                                com.example.service.MengiCallBridge.launchCall(context, effectivePhone, effectiveName)
                            }
                        )
                    }
                    ContactDetailActionBtn(
                        icon = Icons.Filled.ContentCopy,
                        label = s.convActionCopy,
                        accent = MaterialTheme.colorScheme.secondary,
                        cardBg = cardBg,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("contact_details_action_copy"),
                        onClick = {
                            copyTextToClipboard(context, effectiveName, effectivePhone)
                            onShowMessage(s.convProfileNumberCopied)
                        }
                    )
                    ContactDetailActionBtn(
                        icon = Icons.Filled.Share,
                        label = s.contactDetailsShareContact,
                        accent = MaterialTheme.colorScheme.tertiary,
                        cardBg = cardBg,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("contact_details_action_share"),
                        onClick = {
                            val shareSummary = buildString {
                                append(effectiveName)
                                details?.phones?.forEach { append("\n${it.number}${if (it.typeLabel.isNotBlank()) " (${it.typeLabel})" else ""}") }
                                    ?: append("\n$effectivePhone")
                                details?.emails?.forEach { append("\n${it.email}") }
                                if (!details?.organization.isNullOrBlank()) append("\n${details?.organization}")
                            }
                            runCatching {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, effectiveName)
                                    putExtra(Intent.EXTRA_TEXT, shareSummary)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, s.contactDetailsShareContact))
                            }
                        }
                    )
                }

                // 3. Complete Contact Details Card (Phones, Emails, Work, Address, Notes)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cardBg,
                    border = BorderStroke(0.9.dp, luxuryVerticalRimBrush()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                            Text(
                                text = s.contactDetailsTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // All Phone Numbers
                        val phoneList = details?.phones?.takeIf { it.isNotEmpty() }
                            ?: listOf(com.example.service.ContactPhoneEntry(effectivePhone, ""))
                        phoneList.forEachIndexed { idx, entry ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Phone,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = entry.number,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = entry.typeLabel.ifBlank { s.contactDetailsPhones },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    onClick = {
                                        copyTextToClipboard(context, effectiveName, entry.number)
                                        onShowMessage(s.convProfileNumberCopied)
                                    },
                                    shape = CircleShape,
                                    color = innerWellBg,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = s.convActionCopy,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        onDismiss()
                                        onOpenConversation(effectiveName, entry.number)
                                    },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Sms,
                                            contentDescription = s.contactDetailsOpenChat,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // All Email Addresses
                        details?.emails?.forEach { emailEntry ->
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${emailEntry.email}")))
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Email,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = emailEntry.email,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = emailEntry.typeLabel.ifBlank { s.contactDetailsEmails },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = PlusJakartaSansFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    onClick = {
                                        copyTextToClipboard(context, effectiveName, emailEntry.email)
                                        onShowMessage(s.convProfileNumberCopied)
                                    },
                                    shape = CircleShape,
                                    color = innerWellBg,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = s.convActionCopy,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Company / Job Title
                        val orgText = listOfNotNull(
                            details?.jobTitle?.takeIf { it.isNotBlank() },
                            details?.organization?.takeIf { it.isNotBlank() }
                        ).joinToString(" • ")
                        if (orgText.isNotBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            DetailInfoRow(
                                icon = Icons.Filled.Business,
                                label = s.contactDetailsWork,
                                value = orgText
                            )
                        }

                        // Postal Address
                        val addr = details?.address
                        if (!addr.isNullOrBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            DetailInfoRow(
                                icon = Icons.Filled.LocationOn,
                                label = s.contactDetailsAddress,
                                value = addr
                            )
                        }

                        // Notes
                        val noteText = details?.notes
                        if (!noteText.isNullOrBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            DetailInfoRow(
                                icon = Icons.Filled.Notes,
                                label = s.contactDetailsNotes,
                                value = noteText
                            )
                        }
                    }
                }

                // 4. MengiTex Conversation Stats Card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cardBg,
                    border = BorderStroke(0.9.dp, luxuryVerticalRimBrush()),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.5.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                            Text(
                                text = s.contactDetailsActivityTitle,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (threadMessages.isEmpty()) {
                            Text(
                                text = s.contactDetailsNoMessagesYet,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = PlusJakartaSansFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiniStatPill(
                                    label = s.dashboardTotalAll,
                                    value = threadMessages.size.toString(),
                                    wellBg = innerWellBg,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniStatPill(
                                    label = s.dashboardKpiSent,
                                    value = sentCount.toString(),
                                    wellBg = innerWellBg,
                                    modifier = Modifier.weight(1f)
                                )
                                MiniStatPill(
                                    label = s.dashboardKpiReceived,
                                    value = recvCount.toString(),
                                    wellBg = innerWellBg,
                                    modifier = Modifier.weight(1f)
                                )
                                if (secretCount > 0) {
                                    MiniStatPill(
                                        label = s.filterSecret,
                                        value = secretCount.toString(),
                                        wellBg = innerWellBg,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            if (latestMsg != null) {
                                val fmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = innerWellBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${s.contactDetailsLastActivity}: ${fmt.format(Date(latestMsg.timestamp))}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = if (latestMsg.isSecretBurnAfterRead) s.secretCardMask else latestMsg.body,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = PlusJakartaSansFontFamily
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Bottom Action Buttons: Save/Open System Contact + Open Conversation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            val lookupUri = details?.contactLookupUri
                            if (lookupUri != null) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, lookupUri))
                                }
                            } else {
                                showRenameDialog = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("contact_details_secondary_button")
                    ) {
                        Icon(
                            imageVector = if (details?.contactLookupUri != null) Icons.Filled.OpenInNew else Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (details?.contactLookupUri != null) s.contactDetailsOpenSystemContact else s.convProfileSaveContact,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            onDismiss()
                            onOpenConversation(effectiveName, effectivePhone)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("contact_details_open_chat_button")
                    ) {
                        Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.contactDetailsOpenChat,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (details?.contactLookupUri != null) {
                    TextButton(
                        onClick = { showRenameDialog = true },
                        modifier = Modifier.testTag("contact_details_rename_local_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = s.convProfileSaveContact,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        var newName by remember { mutableStateOf(if (effectiveName == effectivePhone) "" else effectiveName) }
        Dialog(
            onDismissRequest = { showRenameDialog = false },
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
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(0.85.dp, luxuryVerticalRimBrush(highlighted = true), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = s.convProfileSaveContact,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text(s.friendNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showRenameDialog = false },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(s.btnCancel)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (newName.trim().isNotEmpty()) {
                                    onSaveContactName(effectivePhone, newName.trim())
                                    showRenameDialog = false
                                    onDismiss()
                                }
                            },
                            enabled = newName.trim().isNotEmpty(),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(s.btnAdd)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactDetailActionBtn(
    icon: ImageVector,
    label: String,
    accent: Color,
    cardBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(0.95.dp, luxuryVerticalRimBrush()),
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(18.dp))
            .premiumBounceClickable(pressedScale = 0.94f, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PlusJakartaSansFontFamily
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniStatPill(
    label: String,
    value: String,
    wellBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = wellBg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
    runCatching {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
