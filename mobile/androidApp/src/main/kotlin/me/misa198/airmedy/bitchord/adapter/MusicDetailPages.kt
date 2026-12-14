package me.misa198.airmedy.bitchord.adapter

import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.HomeShelf
import me.misa198.airmedy.bitchord.model.ShelfItem
import me.misa198.airmedy.bitchord.model.UiState
import me.misa198.airmedy.player.DailyTrackListeningStat
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryPlaylist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.screens.AlbumDetailsUiState
import me.misa198.airmedy.ui.screens.ArtistDetailsUiState
import me.misa198.airmedy.ui.screens.FavoritesPlaylistId
import me.misa198.airmedy.ui.screens.PlaylistDetailsUiState
import me.misa198.airmedy.ui.screens.playlistArtworkPaths

/** Builds BitChord's real detail models from Tune's local library and listening history. */
internal fun artistDetailPage(
    state: ArtistDetailsUiState,
    adapter: MusicSongAdapter,
    customArtworkPath: String? = null,
): DetailPage {
    val artist = requireNotNull(state.artist)
    val tracksByAlbum = state.tracks.groupBy(LibraryTrack::albumId)
    val listeningByTrack = state.listening
        .groupBy(DailyTrackListeningStat::trackId)
        .mapValues { (_, rows) -> rows.sumOf(DailyTrackListeningStat::listenedSeconds) }
    val playCountByTrack = state.listening
        .groupBy(DailyTrackListeningStat::trackId)
        .mapValues { (_, rows) -> rows.sumOf(DailyTrackListeningStat::playCount) }
    val topSongs = state.tracks
        .sortedWith(
            compareByDescending<LibraryTrack> { listeningByTrack[it.id] ?: 0 }
                .thenByDescending { playCountByTrack[it.id] ?: 0 }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title },
        )
        .map(adapter::song)

    val albumByTrack = tracksByAlbum.flatMap { (albumId, tracks) -> tracks.map { it.id to albumId } }.toMap()
    val listenedByAlbum = state.listening
        .mapNotNull { stat -> albumByTrack[stat.trackId]?.let { it to stat } }
        .groupBy({ (albumId, _) -> albumId }, { (_, stat) -> stat })
        .mapValues { (_, stats) -> stats.sumOf(DailyTrackListeningStat::listenedSeconds) }
    val featured = state.albums.maxWithOrNull(
        compareBy<LibraryAlbum> { listenedByAlbum[it.id] ?: 0 }
            .thenBy { it.releaseDate }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title },
    )
    val featuredTracks = featured?.let { tracksByAlbum[it.id].orEmpty() }.orEmpty()
    val featuredIsSingle = featuredTracks.size <= 2

    val albumItems = state.albums.filter { tracksByAlbum[it.id].orEmpty().size > 2 }.map { album ->
        albumShelfItem(album, tracksByAlbum[album.id].orEmpty().size, adapter, single = false)
    }
    val singleItems = state.albums.filter { tracksByAlbum[it.id].orEmpty().size <= 2 }.map { album ->
        albumShelfItem(album, tracksByAlbum[album.id].orEmpty().size, adapter, single = true)
    }
    val artistTrackIds = state.tracks.mapTo(HashSet(), LibraryTrack::id)
    val playlistItems = state.playlists.mapNotNull { playlist ->
        val matchingTrackIds = playlist.trackIds.filter(artistTrackIds::contains)
        if (matchingTrackIds.isEmpty()) {
            null
        } else {
            ShelfItem(
                title = playlist.displayName(),
                subtitle = "${matchingTrackIds.size} tracks",
                thumbnailUrl = adapter.artworkUrl(
                    playlistArtworkPaths(playlist.copy(trackIds = matchingTrackIds), state.tracks, emptyMap()).firstOrNull(),
                ),
                videoId = null,
                browseId = playlist.id,
            )
        }
    }

    val sections = buildList {
        featured?.let { album ->
            add(
                HomeShelf(
                    title = "Featured",
                    items = listOf(
                        albumShelfItem(album, featuredTracks.size, adapter, featuredIsSingle)
                            .copy(subtitle = if (featuredIsSingle) "Single · Most listened" else "Most listened"),
                    ),
                ),
            )
        }
        if (albumItems.isNotEmpty()) add(HomeShelf(title = "Albums", items = albumItems))
        if (singleItems.isNotEmpty()) add(HomeShelf(title = "Singles & EPs", items = singleItems))
        if (playlistItems.isNotEmpty()) add(HomeShelf(title = "Playlists", items = playlistItems))
    }

    return DetailPage(
        browseId = "local:${artist.id}",
        title = artist.name,
        subtitle = "",
        thumbnailUrl = adapter.artworkUrl(customArtworkPath ?: artist.artworkPath),
        songs = UiState.Success(topSongs),
        type = BrowseType.ARTIST,
        sections = sections,
    )
}

internal fun albumDetailPage(state: AlbumDetailsUiState, adapter: MusicSongAdapter): DetailPage {
    val album = requireNotNull(state.album)
    return DetailPage(
        browseId = "local:${album.id}",
        title = album.title,
        subtitle = buildList {
            if (album.artist.isNotBlank()) add(album.artist)
            add("Album")
            if (album.year > 0) add(album.year.toString())
        }.joinToString(" • "),
        thumbnailUrl = adapter.artworkUrl(album.artworkPath),
        songs = UiState.Success(state.tracks.map(adapter::song)),
        type = BrowseType.ALBUM,
        description = album.copyright.takeIf(String::isNotBlank),
    )
}

internal fun playlistDetailPage(state: PlaylistDetailsUiState, adapter: MusicSongAdapter): DetailPage {
    val playlist = requireNotNull(state.playlist)
    return DetailPage(
        browseId = "local:${playlist.id}",
        title = playlist.displayName(),
        subtitle = "Playlist",
        thumbnailUrl = adapter.artworkUrl(state.customArtworkPath ?: state.artworkPaths.firstOrNull()),
        songs = UiState.Success(state.tracks.map(adapter::song)),
        type = BrowseType.PLAYLIST,
    )
}

internal fun LibraryPlaylist.displayName(): String =
    if (id == FavoritesPlaylistId) "Liked songs" else name.ifBlank { "Playlist" }

private fun albumShelfItem(
    album: LibraryAlbum,
    trackCount: Int,
    adapter: MusicSongAdapter,
    single: Boolean,
): ShelfItem {
    val kind = if (single) "Single" else "Album"
    val detail = when {
        album.year > 0 -> "$kind · ${album.year}"
        trackCount > 0 -> "$kind · $trackCount tracks"
        else -> kind
    }
    return ShelfItem(
        title = album.title,
        subtitle = detail,
        thumbnailUrl = adapter.artworkUrl(album.artworkPath),
        videoId = null,
        browseId = album.id,
    )
}
