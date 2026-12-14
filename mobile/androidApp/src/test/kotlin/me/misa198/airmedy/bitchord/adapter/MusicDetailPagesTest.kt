package me.misa198.airmedy.bitchord.adapter

import java.io.File
import me.misa198.airmedy.bitchord.model.UiState
import me.misa198.airmedy.player.DailyTrackListeningStat
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryArtist
import me.misa198.airmedy.sync.LibraryPlaylist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.screens.ArtistDetailsUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicDetailPagesTest {
    private val adapter = MusicSongAdapter(File("."))
    private val album = LibraryAlbum(id = "album-a", title = "Album A", releaseDate = "2024")
    private val single = LibraryAlbum(id = "album-b", title = "Single B", releaseDate = "2026")
    private val tracks = listOf(
        track("a1", album.id, "A one"),
        track("a2", album.id, "A two"),
        track("a3", album.id, "A three"),
        track("b1", single.id, "B one"),
    )

    @Test
    fun artistPageUsesLocalListeningHistoryAndAllTracks() {
        val state = ArtistDetailsUiState(
            artist = LibraryArtist(id = "artist-a", name = "Artist A"),
            albums = listOf(album, single),
            tracks = tracks,
            listening = listOf(
                stat("a1", 100),
                stat("a2", 50),
                stat("a3", 50),
                stat("b1", 500),
            ),
            playlists = listOf(LibraryPlaylist(id = "playlist-a", name = "My mix", trackIds = listOf("a1", "b1"), metadataJson = "{}")),
        )

        val page = artistDetailPage(state, adapter)
        val songs = (page.songs as UiState.Success).data
        val featured = page.sections.first { it.title == "Featured" }.items.single()

        assertEquals(4, songs.size)
        assertEquals("b1", songs.first().videoId)
        assertEquals(single.id, featured.browseId)
        assertEquals("Single · Most listened", featured.subtitle)
        assertEquals(listOf("album-a"), page.sections.first { it.title == "Albums" }.items.map { it.browseId })
        assertEquals(listOf("album-b"), page.sections.first { it.title == "Singles & EPs" }.items.map { it.browseId })
        assertEquals(listOf("playlist-a"), page.sections.first { it.title == "Playlists" }.items.map { it.browseId })
        assertTrue(page.sections.none { it.title == "Featured" && it.items.size > 1 })
    }

    @Test
    fun customArtistArtworkOverridesDerivedArtwork() {
        val state = ArtistDetailsUiState(
            artist = LibraryArtist(id = "artist-a", name = "Artist A", artworkPath = "derived.webp"),
            albums = listOf(album),
            tracks = tracks,
        )

        val page = artistDetailPage(state, adapter, customArtworkPath = "artist/custom.webp")

        assertEquals(File(".", "artist/custom.webp").toURI().toString(), page.thumbnailUrl)
    }

    @Test
    fun noListeningHistoryFallsBackToNewestRelease() {
        val page = artistDetailPage(
            ArtistDetailsUiState(
                artist = LibraryArtist(id = "artist-a", name = "Artist A"),
                albums = listOf(album, single),
                tracks = tracks,
            ),
            adapter,
        )

        assertEquals(single.id, page.sections.first { it.title == "Featured" }.items.single().browseId)
    }

    private fun track(id: String, albumId: String, title: String) = LibraryTrack(
        id = id,
        title = title,
        artists = "Artist A",
        albumId = albumId,
        duration = 180,
    )

    private fun stat(trackId: String, seconds: Int) = DailyTrackListeningStat(
        sourceDeviceId = "phone",
        localDate = "2026-12-09",
        trackId = trackId,
        listenedSeconds = seconds,
        playCount = 1,
    )
}
