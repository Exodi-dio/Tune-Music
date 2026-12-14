package me.misa198.airmedy.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch
import me.misa198.airmedy.R
import me.misa198.airmedy.local.ArtistArtworkPreferences

internal data class ArtistArtworkController(
    val paths: Map<String, String>,
    val onChoose: (String) -> Unit,
    val onRemove: (String) -> Unit,
)

/** Shared picker, interactive crop, and persistence for artist artwork. */
@Composable
internal fun rememberArtistArtwork(): ArtistArtworkController {
    val context = LocalContext.current
    val preferences = remember { ArtistArtworkPreferences(context) }
    val paths by preferences.artwork.collectAsStateWithLifecycle(initialValue = emptyMap())
    val scope = rememberCoroutineScope()
    var pendingArtistId by remember { mutableStateOf<String?>(null) }
    var pendingCrop by remember { mutableStateOf<Pair<String, Uri>?>(null) }
    val currentPendingArtistId by rememberUpdatedState(pendingArtistId)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val artistId = currentPendingArtistId
        if (uri != null && artistId != null) pendingCrop = artistId to uri
        pendingArtistId = null
    }

    pendingCrop?.let { (artistId, uri) ->
        LocalImageCropDialog(
            uri = uri,
            aspectRatio = 1f,
            title = stringResource(R.string.artist_artwork_choose),
            onDismiss = { pendingCrop = null },
            onConfirm = { crop ->
                scope.launch {
                    runCatching { preferences.setArtwork(artistId, uri, crop) }.onFailure {
                        Toast.makeText(context, context.getString(R.string.artist_artwork_error), Toast.LENGTH_SHORT).show()
                    }
                }
                pendingCrop = null
            },
        )
    }

    return ArtistArtworkController(
        paths = paths,
        onChoose = { artistId ->
            pendingArtistId = artistId
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onRemove = { artistId ->
            scope.launch {
                runCatching { preferences.clearArtwork(artistId) }.onFailure {
                    Toast.makeText(context, context.getString(R.string.artist_artwork_error), Toast.LENGTH_SHORT).show()
                }
            }
        },
    )
}

@Composable
internal fun ArtistArtworkMenu(
    expanded: Boolean,
    hasCustomArtwork: Boolean,
    onDismiss: () -> Unit,
    onChoose: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    anchor: @Composable () -> Unit,
) {
    AnchoredPopupMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier,
        width = 272.dp,
        offset = DpOffset(x = (-8).dp, y = 8.dp),
        hazeState = hazeState,
        anchor = anchor,
    ) {
        ContextActionMenu(
            buildList {
                add(
                    ContextActionMenuEntry.Action(stringResource(R.string.artist_artwork_choose), MaterialSymbols.Image) {
                        onDismiss()
                        onChoose()
                    },
                )
                if (hasCustomArtwork) {
                    add(
                        ContextActionMenuEntry.Action(stringResource(R.string.artist_artwork_remove), MaterialSymbols.Delete) {
                            onDismiss()
                            onRemove()
                        },
                    )
                }
            },
        )
    }
}
