package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.example.ui.theme.LocalIsDarkTheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ContactItem
import com.example.data.DecryptedSmsMessage
import com.example.service.ContactsLoader
import com.example.service.MengiCallBridge
import com.example.ui.components.LuxuryPopCardSurface
import com.example.ui.components.MengiMotion
import com.example.ui.components.MengiSearchBar
import com.example.ui.components.NextGenGlassSurface
import com.example.ui.components.NextGenGradientFab
import com.example.ui.components.NextGenIconOrb
import com.example.ui.components.OneUiListDivider
import com.example.ui.components.luxuryVerticalRimBrush
import com.example.ui.components.mengiPopScaleEnter
import com.example.ui.components.mengiPopScaleExit
import com.example.ui.components.oneUiGroupedItemShape
import com.example.ui.components.premiumCombinedBounceClickable
import androidx.compose.ui.graphics.lerp
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.android17AvatarColors

/**
 * Dedicated Contacts tab (2nd bottom bar tab) supporting viewing full contact details,
 * searching, adding friends, multi-selecting multiple friends, and launching offline SMS in 1 tap.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactsScreen(
    contacts: List<ContactItem>,
    selectedRecipients: List<ContactItem>,
    allMessages: List<DecryptedSmsMessage> = emptyList(),
    hasContactsPermission: Boolean,
    onRequestPermissions: () -> Unit,
    onToggleRecipient: (ContactItem) -> Unit,
    onSelectAll: () -> Unit,
    onClearAll: () -> Unit,
    onAddManualFriend: (name: String, phone: String, saveToList: Boolean) -> Unit,
    onQuickMessageSingle: (ContactItem) -> Unit,
    onOpenConversation: (name: String, phone: String) -> Unit = { _, _ -> },
    onSaveContactName: (phone: String, newName: String) -> Unit = { _, _ -> },
    onShowMessage: (String) -> Unit = {},
    onSendToSelected: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    externalSearchQuery: String? = null,
    onExternalSearchQueryChange: ((String) -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    var internalSearch by remember { mutableStateOf("") }
    val search = externalSearchQuery ?: internalSearch
    val updateSearch: (String) -> Unit = { next ->
        if (onExternalSearchQueryChange != null) {
            onExternalSearchQueryChange(next)
        } else {
            internalSearch = next
        }
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var inspectedContact by remember { mutableStateOf<ContactItem?>(null) }

    val filtered = remember(contacts, search) {
        if (search.isBlank()) contacts
        else contacts.filter {
            it.name.contains(search, ignoreCase = true) ||
                it.phoneNumber.contains(search, ignoreCase = true)
        }
    }

    val selectedNorms = remember(selectedRecipients) {
        selectedRecipients.map { ContactsLoader.normalizePhone(it.phoneNumber) }.toSet()
    }

    val isDark = LocalIsDarkTheme.current

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            if (!hasContactsPermission) {
                item(key = "contacts_permission_card", contentType = "banner") {
                    NextGenGlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        highlighted = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.permContactsLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (s.permContactsDesc.isNotBlank()) {
                                    Text(
                                        text = s.permContactsDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = onRequestPermissions,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("contacts_grant_permission_button")
                            ) {
                                Text(s.btnGrant, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Refined Search Bar & Circular Add Button
            item(key = "contacts_search_bar", contentType = "search_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MengiSearchBar(
                        query = search,
                        onQueryChange = updateSearch,
                        placeholder = s.contactsSearchHint,
                        clearContentDescription = s.btnClose,
                        inputTestTag = "contacts_search_input",
                        modifier = Modifier.weight(1f)
                    )
                    NextGenIconOrb(
                        icon = Icons.Filled.PersonAdd,
                        contentDescription = s.contactsAddFriend,
                        onClick = { showAddDialog = true },
                        size = 46.dp,
                        accent = true,
                        modifier = Modifier.testTag("contacts_add_friend_button")
                    )
                }
            }

            // Selection controls strip (shown only when actively selecting contacts)
            if (selectedRecipients.isNotEmpty()) {
                item(key = "contacts_selection_strip", contentType = "selection_strip") {
                    NextGenGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        highlighted = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = selectedRecipients.size.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = s.contactsSelectedCount(selectedRecipients.size),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = OutfitFontFamily),
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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
                                        .testTag("contacts_select_all_button")
                                ) {
                                    Text(
                                        text = s.contactsSelectAll,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                                Surface(
                                    onClick = onClearAll,
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = s.contactsClearAll,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "contacts_empty_state", contentType = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(0.56f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Contacts,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(s.contactsEmptyTitle, style = MaterialTheme.typography.titleLarge)
                            Button(
                                onClick = { showAddDialog = true },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.contactsAddFriend)
                            }
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = filtered,
                    key = { _, it -> it.id },
                    contentType = { _, _ -> "contact_row" }
                ) { index, contact ->
                    val isSelected = remember(contact.phoneNumber, selectedNorms) {
                        selectedNorms.contains(ContactsLoader.normalizePhone(contact.phoneNumber))
                    }
                    val cardBg = when {
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        isDark -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceContainerLow, 0.72f)
                        else -> lerp(MaterialTheme.colorScheme.surface, Color.White, 0.92f)
                    }
                    val rowShape = RoundedCornerShape(24.dp)
                    val rowBorder = BorderStroke(
                        width = if (isSelected) 1.35.dp else 0.95.dp,
                        brush = luxuryVerticalRimBrush(highlighted = isSelected)
                    )
                    val avatarShape = CircleShape
                    val (avatarBg, avatarFg) = remember(contact.phoneNumber, isDark) {
                        android17AvatarColors(contact.phoneNumber, isDark)
                    }
                    val initials = remember(contact.name) { extractInitials(contact.name) }
                    Surface(
                        shape = rowShape,
                        color = cardBg,
                        border = rowBorder,
                        tonalElevation = 0.dp,
                        shadowElevation = if (isDark) 2.dp else if (isSelected) 5.dp else 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = tween(120),
                                fadeOutSpec = tween(95),
                                placementSpec = MengiMotion.intOffsetSpatialFast()
                            )
                            .clip(rowShape)
                            .premiumCombinedBounceClickable(
                                pressedScale = 0.978f,
                                onLongClick = { onToggleRecipient(contact) },
                                onClick = {
                                    if (selectedRecipients.isNotEmpty()) {
                                        onToggleRecipient(contact)
                                    } else {
                                        inspectedContact = contact
                                    }
                                }
                            )
                            .testTag("contacts_tab_item_${contact.id}")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.BottomEnd,
                                    modifier = Modifier
                                        .clip(avatarShape)
                                        .clickable { onToggleRecipient(contact) }
                                        .testTag("contacts_select_avatar_${contact.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(avatarShape)
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else avatarBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else avatarFg
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = contact.name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = contact.phoneNumber,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.90f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        MengiCallBridge.launchCall(context, contact.phoneNumber, contact.name)
                                    },
                                    modifier = Modifier.testTag("contacts_call_${contact.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = s.convProfileCall,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onQuickMessageSingle(contact) },
                                    modifier = Modifier.testTag("contacts_quick_sms_${contact.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Sms,
                                            contentDescription = s.contactsQuickSms,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "contacts_bottom_spacer") { Spacer(modifier = Modifier.height(104.dp)) }
            }
        }

        AnimatedVisibility(
            visible = selectedRecipients.isNotEmpty(),
            enter = mengiPopScaleEnter(),
            exit = mengiPopScaleExit(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            NextGenGradientFab(
                text = s.contactsSendToSelected(selectedRecipients.size),
                icon = Icons.AutoMirrored.Filled.Send,
                onClick = onSendToSelected,
                modifier = Modifier.testTag("contacts_send_selected_fab")
            )
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var save by remember { mutableStateOf(true) }

        Dialog(
            onDismissRequest = { showAddDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            LuxuryPopCardSurface(
                shape = RoundedCornerShape(28.dp),
                highlighted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                Icons.Filled.PersonAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Text(
                            text = s.addFriendDialogTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(s.friendNameLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(s.friendPhoneLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = save, onCheckedChange = { save = it })
                        Text(s.saveFriendCheckbox, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(s.btnCancel)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onAddManualFriend(name, phone, save)
                                showAddDialog = false
                            },
                            enabled = phone.trim().length >= 3,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.heightIn(min = 48.dp)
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

    val activeContact = inspectedContact
    if (activeContact != null) {
        ContactFullDetailsSheet(
            contactName = activeContact.name,
            phoneNumber = activeContact.phoneNumber,
            isLocalSaved = activeContact.isLocalSaved,
            allMessages = allMessages,
            onOpenConversation = { name, phone ->
                onOpenConversation(name, phone)
            },
            onSaveContactName = onSaveContactName,
            onShowMessage = onShowMessage,
            onDismiss = { inspectedContact = null }
        )
    }
}
