package me.misa198.airmedy.bitchord.adapter

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.bitchord.components.HeldContextMenu
import me.misa198.airmedy.bitchord.components.LongPressOrigin
import me.misa198.airmedy.bitchord.components.PlaylistPickerSheet
import me.misa198.airmedy.bitchord.components.SongActionsMenu
import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.LikeStatus
import me.misa198.airmedy.bitchord.model.PlaylistPrivacy
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.model.UserPlaylist
import me.misa198.airmedy.bitchord.screens.DetailScreen
import me.misa198.airmedy.bitchord.components.ReorderPlaylistPage
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.bitchord.theme.BitChordTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.misa198.airmedy.sync.LibraryPlaylist
import me.misa198.airmedy.sync.LibraryTrack

/** Mounts BitChord's detail UI over local playback and playlist actions. */
@Composable
internal fun BitChordDetailContent(
    page: DetailPage,
    currentTrack: LibraryTrack?,
    isPlaying: Boolean,
    favoriteTrackIds: Set<String> = emptySet(),
    availablePlaylists: List<LibraryPlaylist>,
    onPlayTracksAt: (List<String>, Int) -> Unit,
    onShuffleTracks: (List<String>) -> Unit,
    onPlayNext: (String) -> Unit,
    onAddToQueue: (String) -> Unit,
    onFavoriteToggle: (String, Boolean) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (String) -> Unit,
    onMembershipChange: (String, List<String>, Boolean) -> Unit,
    onCreatePlaylist: (String, List<String>) -> Unit,
    onSavePlaylistOrder: ((List<String>) -> Unit)? = null,
    onRemoveFromPlaylist: ((String) -> Unit)? = null,
    onDeleteTrack: ((String) -> Unit)? = null,
    hasCustomArtistArtwork: Boolean = false,
    onChooseArtistArtwork: (() -> Unit)? = null,
    onRemoveArtistArtwork: (() -> Unit)? = null,
    contentPadding: PaddingValues,
    hazeState: HazeState?,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val adapter = remember(context) { MusicSongAdapter(context.filesDir) }
    val currentSong = remember(currentTrack) { currentTrack?.let(adapter::song) }
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var pickerSongs by remember { mutableStateOf<List<Song>?>(null) }
    var activeShelf by remember { mutableStateOf<me.misa198.airmedy.bitchord.model.HomeShelf?>(null) }
    var searching by remember { mutableStateOf(false) }
    var reordering by remember { mutableStateOf(false) }
    val held = remember(menuSong) { menuSong?.let { LongPressOrigin.consume() } }
    val menuHaze = remember(hazeState) { hazeState ?: HazeState() }
    val appFont by AppSettings.appFont.collectAsStateWithLifecycle()

    BitChordTheme(darkTheme = true, font = appFont) {
    DetailScreen(
        page = page,
        currentSong = currentSong,
        isPlaying = isPlaying,
        onSongClick = { songs, index -> onPlayTracksAt(songs.map(Song::videoId), index) },
        onSongLongPress = { menuSong = it },
        onSongSwipe = { onPlayNext(it.videoId) },
        onShuffle = { songs -> onShuffleTracks(songs.map(Song::videoId)) },
        onPlay = { songs -> onPlayTracksAt(songs.map(Song::videoId), 0) },
        onSectionItemClick = { item ->
            val id = item.browseId ?: return@DetailScreen
            if (id.startsWith("album-")) onOpenAlbum(id) else onOpenPlaylist(id)
        },
        onArtistClick = { id, _ -> onOpenArtist(id) },
        onAddSuggested = { onAddToQueue(it.videoId) },
        hasCustomArtistArtwork = hasCustomArtistArtwork,
        onChooseArtistArtwork = onChooseArtistArtwork,
        onRemoveArtistArtwork = onRemoveArtistArtwork,
        contentPadding = contentPadding,
        modifier = modifier,
        listState = listState,
        activeShelf = activeShelf,
        onActiveShelfChange = { activeShelf = it },
        searching = searching,
        onSearchingChange = { searching = it },
        onReorder = if (page.type == BrowseType.PLAYLIST && onSavePlaylistOrder != null) {
            { reordering = true }
        } else {
            null
        },
        reorder = if (reordering && onSavePlaylistOrder != null) {
            { palette ->
                ReorderPlaylistPage(
                    playlist = UserPlaylist(
                        playlistId = page.browseId.removePrefix("local:"),
                        title = page.title,
                        subtitle = "",
                        thumbnailUrl = page.thumbnailUrl,
                    ),
                    entries = page.songs,
                    saving = false,
                    palette = palette,
                    onSave = { ordered ->
                        onSavePlaylistOrder(ordered.map(Song::videoId))
                        reordering = false
                    },
                    onClose = { reordering = false },
                    contentPadding = contentPadding,
                )
            }
        } else {
            null
        },
    )

    HeldContextMenu(
        item = menuSong,
        held = held,
        hazeState = menuHaze,
        onDismiss = { menuSong = null },
        onPreviewClick = { menuSong = null },
    ) { song ->
        val favorite = song.videoId in favoriteTrackIds
        SongActionsMenu(
            song = song,
            signedIn = false,
            likeStatus = if (favorite) LikeStatus.LIKE else LikeStatus.INDIFFERENT,
            onPlayNext = {
                onPlayNext(song.videoId)
                menuSong = null
            },
            onAddToQueue = {
                onAddToQueue(song.videoId)
                menuSong = null
            },
            onStartRadio = null,
            onDownload = {},
            onToggleLike = {
                onFavoriteToggle(song.videoId, !favorite)
                menuSong = null
            },
            onToggleDislike = {},
            onAddToPlaylist = {
                pickerSongs = listOf(song)
                menuSong = null
            },
            onOpenAlbum = {
                onOpenAlbum(it)
                menuSong = null
            },
            onOpenArtist = {
                it?.let(onOpenArtist)
                menuSong = null
            },
            onRemoveFromPlaylist = onRemoveFromPlaylist?.let { remove ->
                {
                    remove(song.videoId)
                    menuSong = null
                }
            },
            onDeleteTrack = onDeleteTrack?.let { delete ->
                {
                    delete(song.videoId)
                    menuSong = null
                }
            },
        )
    }

    val picker = pickerSongs
    if (picker != null) {
        PlaylistPickerSheet(
            playlists = availablePlaylists.map {
                UserPlaylist(
                    playlistId = it.id,
                    title = it.displayName(),
                    subtitle = "${it.trackIds.size} tracks",
                    thumbnailUrl = null,
                )
            },
            loading = false,
            onAdd = { selected ->
                val ids = picker.map(Song::videoId)
                selected.forEach { onMembershipChange(it.playlistId, ids, true) }
                pickerSongs = null
            },
            onCreate = { name, _: PlaylistPrivacy ->
                onCreatePlaylist(name, picker.map(Song::videoId))
                pickerSongs = null
            },
            onDismiss = { pickerSongs = null },
            song = picker.first(),
            offline = true,
        )
    }
    }
}
