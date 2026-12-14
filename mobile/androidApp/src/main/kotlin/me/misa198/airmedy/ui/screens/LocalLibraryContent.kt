package me.misa198.airmedy.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import me.misa198.airmedy.R
import me.misa198.airmedy.local.LocalLibraryRuntime
import me.misa198.airmedy.local.LocalLibraryUiState
import me.misa198.airmedy.local.DefaultArtistSeparators
import me.misa198.airmedy.local.localAudioPermissionForSdk
import me.misa198.airmedy.local.localFolderLabel
import me.misa198.airmedy.ui.components.ActionList
import me.misa198.airmedy.ui.components.ActionListContainerStyle
import me.misa198.airmedy.ui.components.ActionListItem
import me.misa198.airmedy.ui.components.AirmedyIconButton
import me.misa198.airmedy.ui.components.AirmedyPillButton
import me.misa198.airmedy.ui.components.AirmedyPillButtonVariant
import me.misa198.airmedy.ui.components.AirmedyTextField
import me.misa198.airmedy.ui.components.HeroCard
import me.misa198.airmedy.ui.components.LabeledCard
import me.misa198.airmedy.ui.components.MaterialSymbol
import me.misa198.airmedy.ui.components.MaterialSymbols
import me.misa198.airmedy.ui.components.TextHelper
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

@Composable
internal fun LocalLibraryContent(
    state: LocalLibraryUiState,
    onAddFolder: () -> Unit,
    onRemoveFolder: (String) -> Unit,
    onReconcile: () -> Unit,
    onAddArtistSeparator: (String) -> Unit = {},
    onRemoveArtistSeparator: (String) -> Unit = {},
    onStorageAccessChanged: () -> Unit = LocalLibraryRuntime::refreshStorageAccess,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAirmedyColors.current
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onStorageAccessChanged()
        if (granted) onReconcile()
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing)) {
        HeroCard(
            symbol = MaterialSymbols.Library,
            title = stringResource(R.string.local_library_title),
            description = if (state.indexing) {
                stringResource(R.string.local_library_indexing)
            } else {
                stringResource(R.string.local_library_track_count, state.trackCount)
            },
            bottomContent = {
                AirmedyPillButton(
                    label = stringResource(R.string.local_library_add_folder),
                    onClick = onAddFolder,
                    variant = AirmedyPillButtonVariant.Primary,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
                )
            },
        )
        state.error?.let { error ->
            Text(text = error, style = MaterialTheme.typography.bodyMedium, color = colors.textMain)
        }
        LabeledCard(label = stringResource(R.string.local_library_folders)) {
            if (state.folders.isEmpty()) {
                Text(
                    text = stringResource(R.string.local_library_no_folders),
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textMuted,
                )
            }
            state.folders.forEach { folder ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MaterialSymbol(MaterialSymbols.Folder, contentDescription = null, tint = colors.textMain)
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            text = localFolderLabel(folder.treeUri),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = folder.treeUri,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    AirmedyIconButton(
                        symbol = MaterialSymbols.Delete,
                        label = stringResource(R.string.local_library_remove_folder),
                        onClick = { onRemoveFolder(folder.treeUri) },
                        enabled = !state.indexing,
                    )
                }
            }
        }
        LabeledCard(label = stringResource(R.string.local_library_artist_separators)) {
            state.artistSeparators.forEach { separator ->
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = separator,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textMain,
                        modifier = Modifier.weight(1f),
                    )
                    if (separator in DefaultArtistSeparators) {
                        Text(
                            text = stringResource(R.string.local_library_separator_default),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                        )
                    } else {
                        AirmedyIconButton(
                            symbol = MaterialSymbols.Delete,
                            label = stringResource(R.string.local_library_remove_separator, separator),
                            onClick = { onRemoveArtistSeparator(separator) },
                        )
                    }
                }
            }
            var newSeparator by remember { mutableStateOf("") }
            fun addSeparator() {
                val value = newSeparator.trim()
                if (value.isNotEmpty()) {
                    onAddArtistSeparator(value)
                    newSeparator = ""
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AirmedyTextField(
                    value = newSeparator,
                    onValueChange = { newSeparator = it },
                    placeholder = stringResource(R.string.local_library_add_separator_hint),
                    modifier = Modifier.weight(1f),
                    showClearButton = false,
                    onDone = ::addSeparator,
                )
                AirmedyIconButton(
                    symbol = MaterialSymbols.Add,
                    label = stringResource(R.string.local_library_add_separator),
                    onClick = ::addSeparator,
                    enabled = newSeparator.isNotBlank(),
                )
            }
            TextHelper(stringResource(R.string.local_library_separator_description))
        }
        ActionList(
            items = buildList {
                if (!state.storageAccessGranted) {
                    add(
                        ActionListItem(
                            labelRes = R.string.local_library_audio_access,
                            leadingSymbol = MaterialSymbols.MusicNote,
                            onClick = {
                                audioPermissionLauncher.launch(localAudioPermissionForSdk(Build.VERSION.SDK_INT))
                            },
                        ),
                    )
                }
                add(
                    ActionListItem(
                        labelRes = R.string.local_library_reconcile,
                        leadingSymbol = MaterialSymbols.Refresh,
                        trailingContent = {
                            if (state.indexing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = colors.textMain)
                            }
                        },
                        onClick = if (state.indexing) null else onReconcile,
                    ),
                )
            },
            containerStyle = ActionListContainerStyle.Card,
        )
        if (!state.storageAccessGranted) {
            TextHelper(stringResource(R.string.local_library_audio_access_description))
        }
        TextHelper(stringResource(R.string.local_library_live_description))
    }
}
