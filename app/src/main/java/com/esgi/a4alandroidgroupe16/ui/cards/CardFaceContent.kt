package com.esgi.a4alandroidgroupe16.ui.cards

import android.content.ActivityNotFoundException
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.local.CardMediaEntity
import com.esgi.a4alandroidgroupe16.data.local.MediaType
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun CardFaceContent(
    text: String,
    media: List<CardMediaEntity>,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    textContent: (@Composable (String) -> Unit)? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (text.isNotBlank()) {
            if (textContent == null) {
                Text(text, style = textStyle)
            } else {
                textContent(text)
            }
        }
        CardMediaContent(media)
    }
}

@Composable
internal fun CardMediaContent(media: List<CardMediaEntity>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        media.sortedBy(CardMediaEntity::position).forEach { item ->
            when (item.type) {
                MediaType.IMAGE -> CardImage(item.uri)
                MediaType.AUDIO -> CardAudio(item.uri)
                MediaType.LINK -> CardLink(item.uri)
            }
        }
    }
}

@Composable
private fun CardImage(uriString: String) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, uriString) {
        value = withContext(Dispatchers.IO) {
            try {
                decodeCardImage(context, uriString)
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }

    if (bitmap == null) {
        Text(stringResource(R.string.card_media_unavailable), color = MaterialTheme.colorScheme.error)
    } else {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = stringResource(R.string.card_media_image),
            modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Fit,
        )
    }
}

private fun decodeCardImage(context: Context, uriString: String): Bitmap? {
    val uri = Uri.parse(uriString)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    val boundsStream = context.contentResolver.openInputStream(uri) ?: return null
    boundsStream.use {
        BitmapFactory.decodeStream(it, null, bounds)
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (
        bounds.outWidth / sampleSize > MAX_IMAGE_DIMENSION ||
        bounds.outHeight / sampleSize > MAX_IMAGE_DIMENSION
    ) {
        sampleSize *= 2
    }

    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }
}

@Composable
private fun CardAudio(uriString: String) {
    val context = LocalContext.current
    var prepared by remember(uriString) { mutableStateOf(false) }
    var playing by remember(uriString) { mutableStateOf(false) }
    var failed by remember(uriString) { mutableStateOf(false) }
    val player = remember(uriString) { MediaPlayer() }

    DisposableEffect(uriString, player) {
        player.setOnPreparedListener { prepared = true }
        player.setOnCompletionListener { playing = false }
        player.setOnErrorListener { _, _, _ ->
            playing = false
            failed = true
            true
        }

        try {
            player.setDataSource(context, Uri.parse(uriString))
            player.prepareAsync()
        } catch (_: IOException) {
            failed = true
        } catch (_: IllegalArgumentException) {
            failed = true
        } catch (_: SecurityException) {
            failed = true
        } catch (_: IllegalStateException) {
            failed = true
        }
        onDispose {
            player.setOnPreparedListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
            player.release()
        }
    }

    Button(
        enabled = prepared && !failed,
        onClick = {
            try {
                if (playing) {
                    player.pause()
                    playing = false
                } else {
                    player.start()
                    playing = true
                }
            } catch (_: IllegalStateException) {
                failed = true
            }
        },
    ) {
        Text(
            stringResource(
                when {
                    failed -> R.string.card_media_unavailable
                    !prepared -> R.string.card_audio_loading
                    playing -> R.string.card_audio_pause
                    else -> R.string.card_audio_play
                }
            )
        )
    }
}

@Composable
private fun CardLink(uri: String) {
    val uriHandler = LocalUriHandler.current
    var failed by remember(uri) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(
            onClick = {
                try {
                    uriHandler.openUri(uri)
                    failed = false
                } catch (_: ActivityNotFoundException) {
                    failed = true
                } catch (_: IllegalArgumentException) {
                    failed = true
                }
            },
        ) {
            Text(stringResource(R.string.card_open_link))
        }
        Text(uri, style = MaterialTheme.typography.bodySmall)
        if (failed) {
            Text(stringResource(R.string.card_media_unavailable), color = MaterialTheme.colorScheme.error)
        }
    }
}

private const val MAX_IMAGE_DIMENSION = 1_200
