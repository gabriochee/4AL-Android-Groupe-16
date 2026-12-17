package com.esgi.a4alandroidgroupe16.ui.decks

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.local.CardEntity
import com.esgi.a4alandroidgroupe16.data.local.CardMediaEntity
import com.esgi.a4alandroidgroupe16.data.local.CardSide
import com.esgi.a4alandroidgroupe16.data.local.MediaType

@Composable
internal fun CardEditorScreen(
    deckId: Long,
    card: CardEntity?,
    media: List<CardMediaEntity>,
    processing: Boolean,
    operationError: Boolean,
    onSave: (CardEntity?, Long, String, String, List<CardMediaEntity>) -> Unit,
    onBack: () -> Unit,
) {
    var frontText by rememberSaveable(card?.id) { mutableStateOf(card?.frontText.orEmpty()) }
    var backText by rememberSaveable(card?.id) { mutableStateOf(card?.backText.orEmpty()) }
    var frontLink by rememberSaveable(card?.id) { mutableStateOf("") }
    var backLink by rememberSaveable(card?.id) { mutableStateOf("") }
    var mediaItems by remember(card?.id) { mutableStateOf(media) }
    var linkError by rememberSaveable(card?.id) { mutableStateOf(false) }
    var mediaAccessError by rememberSaveable(card?.id) { mutableStateOf(false) }
    var pendingSide by remember { mutableStateOf(CardSide.FRONT) }
    var pendingType by remember { mutableStateOf(MediaType.IMAGE) }
    val context = LocalContext.current
    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                mediaItems = mediaItems + CardMediaEntity(
                    cardId = card?.id ?: 0,
                    side = pendingSide,
                    type = pendingType,
                    uri = uri.toString(),
                    position = mediaItems.count { it.side == pendingSide },
                )
                mediaAccessError = false
            } catch (_: SecurityException) {
                mediaAccessError = true
            }
        }
    }

    val frontHasContent = frontText.isNotBlank() || mediaItems.any { it.side == CardSide.FRONT }
    val backHasContent = backText.isNotBlank() || mediaItems.any { it.side == CardSide.BACK }
    val hasContent = frontHasContent && backHasContent
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.card_editor), style = MaterialTheme.typography.headlineMedium)
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CardSideEditor(
                side = CardSide.FRONT,
                text = frontText,
                link = frontLink,
                media = mediaItems,
                onTextChange = { frontText = it },
                onLinkChange = { frontLink = it },
                onAddLink = {
                    if (isWebLink(frontLink)) {
                        mediaItems += CardMediaEntity(
                            cardId = card?.id ?: 0,
                            side = CardSide.FRONT,
                            type = MediaType.LINK,
                            uri = frontLink.trim(),
                            position = mediaItems.count { it.side == CardSide.FRONT },
                        )
                        frontLink = ""
                        linkError = false
                    } else {
                        linkError = true
                    }
                },
                onPickImage = {
                    pendingSide = CardSide.FRONT
                    pendingType = MediaType.IMAGE
                    documentPicker.launch(arrayOf("image/*"))
                },
                onPickAudio = {
                    pendingSide = CardSide.FRONT
                    pendingType = MediaType.AUDIO
                    documentPicker.launch(arrayOf("audio/*"))
                },
                onRemoveMedia = { item -> mediaItems = mediaItems - item },
            )
            CardSideEditor(
                side = CardSide.BACK,
                text = backText,
                link = backLink,
                media = mediaItems,
                onTextChange = { backText = it },
                onLinkChange = { backLink = it },
                onAddLink = {
                    if (isWebLink(backLink)) {
                        mediaItems += CardMediaEntity(
                            cardId = card?.id ?: 0,
                            side = CardSide.BACK,
                            type = MediaType.LINK,
                            uri = backLink.trim(),
                            position = mediaItems.count { it.side == CardSide.BACK },
                        )
                        backLink = ""
                        linkError = false
                    } else {
                        linkError = true
                    }
                },
                onPickImage = {
                    pendingSide = CardSide.BACK
                    pendingType = MediaType.IMAGE
                    documentPicker.launch(arrayOf("image/*"))
                },
                onPickAudio = {
                    pendingSide = CardSide.BACK
                    pendingType = MediaType.AUDIO
                    documentPicker.launch(arrayOf("audio/*"))
                },
                onRemoveMedia = { item -> mediaItems = mediaItems - item },
            )
            if (linkError) {
                Text(stringResource(R.string.card_invalid_link), color = MaterialTheme.colorScheme.error)
            }
            if (mediaAccessError) {
                Text(stringResource(R.string.card_media_access_error), color = MaterialTheme.colorScheme.error)
            }
            if (operationError) {
                Text(stringResource(R.string.card_save_error), color = MaterialTheme.colorScheme.error)
            }
            if (!hasContent) {
                Text(stringResource(R.string.card_content_required), color = MaterialTheme.colorScheme.error)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                enabled = hasContent && !processing,
                onClick = { onSave(card, deckId, frontText, backText, mediaItems) },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.save))
            }
            TextButton(
                enabled = !processing,
                onClick = onBack,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.back))
            }
        }
    }
}

@Composable
private fun CardSideEditor(
    side: CardSide,
    text: String,
    link: String,
    media: List<CardMediaEntity>,
    onTextChange: (String) -> Unit,
    onLinkChange: (String) -> Unit,
    onAddLink: () -> Unit,
    onPickImage: () -> Unit,
    onPickAudio: () -> Unit,
    onRemoveMedia: (CardMediaEntity) -> Unit,
) {
    val sideMedia = media.filter { it.side == side }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(if (side == CardSide.FRONT) R.string.card_front_label else R.string.card_back_label),
            style = MaterialTheme.typography.titleLarge,
        )
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            label = {
                Text(stringResource(if (side == CardSide.FRONT) R.string.card_front_text else R.string.card_back_text))
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton(onClick = onPickImage) { Text(stringResource(R.string.card_add_image)) }
            FilledTonalButton(onClick = onPickAudio) { Text(stringResource(R.string.card_add_audio)) }
        }
        OutlinedTextField(
            value = link,
            onValueChange = onLinkChange,
            label = {
                Text(stringResource(if (side == CardSide.FRONT) R.string.card_front_link else R.string.card_back_link))
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        FilledTonalButton(onClick = onAddLink) { Text(stringResource(R.string.card_add_link)) }
        sideMedia.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${stringResource(mediaTypeLabel(item.type))}: ${item.uri}",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                )
                TextButton(onClick = { onRemoveMedia(item) }) {
                    Text(stringResource(R.string.card_remove_media))
                }
            }
        }
    }
}

private fun mediaTypeLabel(type: MediaType): Int = when (type) {
    MediaType.IMAGE -> R.string.card_media_image
    MediaType.AUDIO -> R.string.card_media_audio
    MediaType.LINK -> R.string.card_media_link
}

private fun isWebLink(value: String): Boolean {
    val uri = Uri.parse(value.trim())
    return uri.scheme in setOf("http", "https") && !uri.host.isNullOrBlank()
}
