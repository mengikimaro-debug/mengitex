package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ScheduleSend
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.example.data.ContactItem
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.android17AvatarColors

data class PendingAttachment(
    val uri: Uri,
    val mimeType: String,
    val fileName: String,
    val sizeLabel: String,
    val isPhoto: Boolean
)

/**
 * Resolves real filename and formatted size from a zero-permission Photo Picker or SAF Document URI.
 */
fun resolveUriFileMeta(context: Context, uri: Uri, fallbackName: String): Pair<String, String> {
    var name = fallbackName
    var sizeBytes = -1L
    runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        }
    }
    val sizeLabel = when {
        sizeBytes <= 0L -> ""
        sizeBytes < 1024L -> "${sizeBytes} B"
        sizeBytes < 1024L * 1024L -> "${sizeBytes / 1024L} KB"
        else -> String.format(java.util.Locale.getDefault(), "%.1f MB", sizeBytes / (1024f * 1024f))
    }
    return name to sizeLabel
}

/**
 * Extracts a clean, centered preview snippet around the first matched word in a long SMS body
 * so search results always display the matched phrase visibly even if it appears deep inside the SMS.
 */
fun extractSearchSnippet(
    body: String,
    query: String,
    maxChars: Int = 120
): String {
    val clean = buildString(body.length) {
        var prevSpace = false
        for (i in 0 until body.length) {
            val ch = body[i]
            if (ch == '\n' || ch == '\r' || ch == '\t' || ch == ' ') {
                if (!prevSpace && isNotEmpty()) {
                    append(' ')
                    prevSpace = true
                }
            } else {
                append(ch)
                prevSpace = false
            }
        }
    }.trim()
    val q = query.trim()
    if (clean.length <= maxChars || q.isEmpty()) return clean

    val lowerClean = clean.lowercase()
    val lowerQ = q.lowercase()
    var matchIdx = lowerClean.indexOf(lowerQ)
    if (matchIdx < 0) {
        val tokens = lowerQ.split(' ').filter { it.isNotEmpty() }
        for (i in 0 until tokens.size) {
            val idx = lowerClean.indexOf(tokens[i])
            if (idx >= 0 && (matchIdx < 0 || idx < matchIdx)) {
                matchIdx = idx
            }
        }
    }
    if (matchIdx <= 28) {
        return clean.take(maxChars)
    }

    val leadingContext = 24
    val start = (matchIdx - leadingContext).coerceAtLeast(0)
    val end = (start + maxChars).coerceAtMost(clean.length)
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < clean.length) "…" else ""
    return "$prefix${clean.substring(start, end).trimStart()}$suffix"
}

/**
 * Highlights all case-insensitive occurrences of [query] (both exact phrase and individual
 * space-separated words) inside [text] for instant search clarity.
 */
fun buildSearchHighlightedText(
    text: String,
    query: String,
    highlightColor: Color,
    highlightBg: Color
): AnnotatedString {
    val q = query.trim()
    if (q.isEmpty() || text.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        append(text)
        val lowerText = text.lowercase()
        val lowerQ = q.lowercase()
        val spanStyle = SpanStyle(
            fontWeight = FontWeight.ExtraBold,
            color = highlightColor,
            background = highlightBg
        )

        var anyPhraseHit = false
        var startIndex = 0
        while (startIndex < lowerText.length) {
            val found = lowerText.indexOf(lowerQ, startIndex)
            if (found < 0) break
            anyPhraseHit = true
            addStyle(
                style = spanStyle,
                start = found,
                end = (found + lowerQ.length).coerceAtMost(text.length)
            )
            startIndex = found + lowerQ.length
        }

        // Also highlight individual search words when searching multi-word SMS queries
        if (!anyPhraseHit && lowerQ.indexOf(' ') >= 0) {
            val tokens = lowerQ.split(' ').filter { it.length >= 2 }
            for (t in 0 until tokens.size) {
                val tok = tokens[t]
                var idx = 0
                while (idx < lowerText.length) {
                    val found = lowerText.indexOf(tok, idx)
                    if (found < 0) break
                    addStyle(
                        style = spanStyle,
                        start = found,
                        end = (found + tok.length).coerceAtMost(text.length)
                    )
                    idx = found + tok.length
                }
            }
        }
    }
}

/**
 * Left-Side `+` Floating Bento Deck Pop View inside ConversationScreen:
 * - Clean solid matte floating card matching the conversation theme seamlessly
 * - Compact header with close button + 2 rows of crisp squircle action tiles with clear labels
 */
@Composable
fun ConversationAttachmentPopView(
    onPickPhoto: () -> Unit,
    onPickDocument: () -> Unit,
    onPickContactNumber: () -> Unit,
    onOpenTemplates: () -> Unit,
    onToggleSecret: () -> Unit,
    onScheduleSms: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val density = LocalDensity.current
    val verticalOffsetPx = remember(density) { with(density) { 54.dp.roundToPx() } }

    val popAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        popAnim.snapTo(0f)
        popAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.74f,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val deckBg = MaterialTheme.colorScheme.surface
    val tileBg = MaterialTheme.colorScheme.surfaceContainerHigh

    Popup(
        alignment = Alignment.BottomStart,
        offset = IntOffset(0, -verticalOffsetPx),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = deckBg,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier
                .width(218.dp)
                .graphicsLayer {
                    val p = popAnim.value
                    scaleX = 0.88f + 0.12f * p
                    scaleY = 0.88f + 0.12f * p
                    alpha = p.coerceIn(0f, 1f)
                    transformOrigin = TransformOrigin(0.10f, 1f)
                }
                .testTag("attach_left_pop_view")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AttachBentoTile(
                        icon = Icons.Filled.PhotoLibrary,
                        label = s.attachPhoto,
                        tileBg = tileBg,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = {
                            onDismiss()
                            onPickPhoto()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_photo")
                    )
                    AttachBentoTile(
                        icon = Icons.Filled.Description,
                        label = s.attachDocument,
                        tileBg = tileBg,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            onDismiss()
                            onPickDocument()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_document")
                    )
                    AttachBentoTile(
                        icon = Icons.Filled.ContactPhone,
                        label = s.attachContactNumber,
                        tileBg = tileBg,
                        iconBg = MaterialTheme.colorScheme.tertiaryContainer,
                        iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = {
                            onDismiss()
                            onPickContactNumber()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_number")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AttachBentoTile(
                        icon = Icons.Filled.ViewAgenda,
                        label = s.attachTemplate,
                        tileBg = tileBg,
                        iconBg = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = {
                            onDismiss()
                            onOpenTemplates()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_template")
                    )
                    AttachBentoTile(
                        icon = Icons.Filled.LocalFireDepartment,
                        label = s.attachSecretSms,
                        tileBg = tileBg,
                        iconBg = MaterialTheme.colorScheme.errorContainer,
                        iconTint = MaterialTheme.colorScheme.onErrorContainer,
                        onClick = {
                            onDismiss()
                            onToggleSecret()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_secret")
                    )
                    AttachBentoTile(
                        icon = Icons.Filled.ScheduleSend,
                        label = s.attachScheduleSms,
                        tileBg = tileBg,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = {
                            onDismiss()
                            onScheduleSms()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attach_option_schedule")
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachBentoTile(
    icon: ImageVector,
    label: String,
    tileBg: Color,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = tileBg,
        modifier = modifier.heightIn(min = 52.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Contact Number Picker Sheet: select any friend or type a number to insert directly into the chat composer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactNumberPickerSheet(
    contacts: List<ContactItem>,
    onInsertContactCard: (formattedText: String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }

    val filtered = remember(contacts, search) {
        val q = search.trim()
        if (q.isEmpty()) contacts
        else {
            val qDigits = q.filter { it.isDigit() }
            contacts.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.phoneNumber.contains(q, ignoreCase = true) ||
                    (qDigits.length >= 3 && it.phoneNumber.filter { ch -> ch.isDigit() }.contains(qDigits))
            }
        }
    }

    val manualDigits = remember(search) { search.trim().filter { it.isDigit() } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.attachPickContactTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = s.btnClose)
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (search.isEmpty()) {
                            Text(
                                text = s.convForwardSearchHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (manualDigits.length >= 4) {
                val raw = search.trim()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onInsertContactCard("📞 $raw")
                            onDismiss()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${s.convForwardManualAdd}: $raw",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 330.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filtered,
                    key = { it.id },
                    contentType = { "pick_number_contact" }
                ) { contact ->
                    val isDark = LocalIsDarkTheme.current
                    val (avatarBg, avatarFg) = remember(contact.phoneNumber, isDark) {
                        android17AvatarColors(contact.phoneNumber, isDark)
                    }
                    val rowShape = RoundedCornerShape(18.dp)
                    Surface(
                        shape = rowShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(rowShape)
                            .clickable {
                                onInsertContactCard("👤 ${contact.name} — ${contact.phoneNumber}")
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(avatarBg),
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
                                    text = contact.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = contact.phoneNumber,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
