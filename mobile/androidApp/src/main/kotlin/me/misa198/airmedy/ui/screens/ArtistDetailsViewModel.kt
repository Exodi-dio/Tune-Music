package me.misa198.airmedy.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import me.misa198.airmedy.player.DailyTrackListeningStat
import me.misa198.airmedy.player.PlaybackController
import me.misa198.airmedy.player.PlaybackRequest
import me.misa198.airmedy.sync.AndroidLibrarySyncStore
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryArtist
import me.misa198.airmedy.sync.LibraryPlaylist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.sync.metadataObject
import me.misa198.airmedy.ui.libraryAlphabeticalComparator

data class ArtistDetailsUiState(
    val artist: LibraryArtist? = null,
    val albums: List<LibraryAlbum> = emptyList(),
    val tracks: List<LibraryTrack> = emptyList(),
    val listening: List<DailyTrackListeningStat> = emptyList(),
    val playlists: List<LibraryPlaylist> = emptyList(),
    internal val allArtists: List<LibraryArtist> = emptyList(),
    internal val allAlbums: List<LibraryAlbum> = emptyList(),
    internal val artistsById: Map<String, LibraryArtist>? = null,
    internal val albumsById: Map<String, LibraryAlbum>? = null,
    internal val tracksByArtistId: Map<String, List<LibraryTrack>>? = null,
)

internal class ArtistDetailsViewModel(
    syncStore: AndroidLibrarySyncStore,
    private val playbackController: PlaybackController,
) : ViewModel() {
    class Factory(
        private val store: AndroidLibrarySyncStore,
        private val playback: PlaybackController,
    ) : androidx.lifecycle.ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ArtistDetailsViewModel(store, playback) as T
    }

    val uiState: StateFlow<ArtistDetailsUiState> = combine(
        syncStore.artists,
        syncStore.albums,
        syncStore.tracks,
        syncStore.dailyTrackListeningStats,
        syncStore.playlists,
    ) { artists, albums, tracks, listening, playlists ->
        indexArtistDetails(
            ArtistDetailsUiState(
                tracks = tracks,
                listening = listening,
                playlists = playlists,
                allArtists = artists,
                allAlbums = albums,
            ),
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArtistDetailsUiState())

    fun play(artistId: String, shuffle: Boolean) {
        val tracks = artistDetailsUiStateFor(uiState.value, artistId).tracks
        if (tracks.isNotEmpty()) {
            val request = PlaybackRequest(tracks.map { it.id }, 0)
            if (shuffle) playbackController.shuffle(request) else playbackController.play(request)
        }
    }

    fun orderedTrackIds(artistId: String): List<String> =
        artistDetailsUiStateFor(uiState.value, artistId).tracks.map(LibraryTrack::id)
}

internal fun indexArtistDetails(state: ArtistDetailsUiState): ArtistDetailsUiState {
    val tracksByArtist = mutableMapOf<String, MutableList<LibraryTrack>>()
    state.tracks.forEach { track ->
        track.artistIds().forEach { artistId ->
            tracksByArtist.getOrPut(artistId) { mutableListOf() }.add(track)
        }
    }
    return state.copy(
        artistsById = state.allArtists.associateBy(LibraryArtist::id),
        albumsById = state.allAlbums.associateBy(LibraryAlbum::id),
        tracksByArtistId = tracksByArtist,
    )
}

internal fun artistDetailsUiStateFor(
    state: ArtistDetailsUiState,
    artistId: String,
): ArtistDetailsUiState {
    val artist = state.artistsById?.get(artistId)
        ?: state.allArtists.firstOrNull { it.id == artistId }
    val artistTracks = state.tracksByArtistId?.get(artistId).orEmpty().ifEmpty {
        if (state.tracksByArtistId == null) state.tracks.filter { artistId in it.artistIds() } else emptyList()
    }
    val tracksByAlbumId = artistTracks.groupBy { it.albumIdentifier() }
    val albumSource = state.albumsById?.values ?: state.allAlbums
    val albums = albumSource
        .filter { it.id in tracksByAlbumId }
        .sortedWith(
            compareBy<LibraryAlbum, String>(libraryAlphabeticalComparator) { it.sortTitle }
                .thenBy(libraryAlphabeticalComparator) { it.sortArtist }
                .thenBy { it.id },
        )
    val tracks = albums.flatMap { album ->
        tracksByAlbumId[album.id].orEmpty().sortedWith(albumTrackComparator)
    }
    return ArtistDetailsUiState(
        artist = artist,
        albums = albums,
        tracks = tracks,
        listening = state.listening,
        playlists = state.playlists,
    )
}

private val albumTrackComparator = compareBy<LibraryTrack> {
    if (it.discNumber > 0) it.discNumber else Int.MAX_VALUE
}.thenBy {
    if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE
}.thenBy { it.syncOrder }

private fun LibraryTrack.albumIdentifier(): String? = albumId.takeIf(String::isNotBlank)
    ?: metadataObject()?.get("album")
        ?.let { it as? JsonObject }
        ?.get("id")
        ?.let { it as? JsonPrimitive }
        ?.content
        ?.takeIf(String::isNotBlank)

private fun LibraryTrack.artistIds(): Set<String> = metadataObject()
    ?.get("artists")
    ?.let { it as? JsonArray }
    .orEmpty()
    .mapNotNull { value ->
        (value as? JsonObject)
            ?.get("id")
            ?.let { it as? JsonPrimitive }
            ?.content
            ?.takeIf(String::isNotBlank)
    }
    .toSet()
