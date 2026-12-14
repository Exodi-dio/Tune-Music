package me.misa198.airmedy.local

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.serialization.Serializable

@Serializable
internal data class LocalMetadata(
    val title: String,
    val artists: List<String>,
    val albumArtists: List<String>,
    val album: String,
    val genres: List<String>,
    val composers: List<String>,
    val releaseDate: String,
    val durationMs: Long,
    val trackNumber: Int,
    val discNumber: Int,
    val artwork: LocalArtwork?,
)

internal fun interface LocalMetadataExtractor {
    fun extract(document: LocalAudioDocument): LocalMetadata
}

internal fun fallbackLocalMetadata(document: LocalAudioDocument): LocalMetadata = LocalMetadata(
    title = localTrackTitleFromFilename(document.displayName),
    artists = listOf("Unknown artist"),
    albumArtists = listOf("Unknown artist"),
    album = "Unknown album",
    genres = emptyList(),
    composers = emptyList(),
    releaseDate = "",
    durationMs = 0L,
    trackNumber = 0,
    discNumber = 0,
    artwork = null,
)

/** Platform bootstrap extractor. Rich tag writing and format-specific lyrics plug into the same boundary. */
internal class PlatformLocalMetadataExtractor(
    private val context: Context,
    private val artworkCache: LocalArtworkCache,
) : LocalMetadataExtractor {
    override fun extract(document: LocalAudioDocument): LocalMetadata {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, Uri.parse(document.uri))
            fun tag(key: Int): String? = retriever.extractMetadata(key)?.trim()?.takeIf(String::isNotEmpty)
            val artists = localMetadataNames(tag(MediaMetadataRetriever.METADATA_KEY_ARTIST), "Unknown artist")
            val albumArtists = localMetadataNames(tag(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST))
                .ifEmpty { artists }
            val artwork = runCatching { retriever.embeddedPicture?.let(artworkCache::store) }.getOrNull()
            LocalMetadata(
                title = tag(MediaMetadataRetriever.METADATA_KEY_TITLE) ?: localTrackTitleFromFilename(document.displayName),
                artists = artists,
                albumArtists = albumArtists,
                album = tag(MediaMetadataRetriever.METADATA_KEY_ALBUM) ?: "Unknown album",
                genres = localMetadataNames(tag(MediaMetadataRetriever.METADATA_KEY_GENRE)),
                composers = localMetadataNames(tag(MediaMetadataRetriever.METADATA_KEY_COMPOSER)),
                releaseDate = localPartialDate(tag(MediaMetadataRetriever.METADATA_KEY_DATE)),
                durationMs = tag(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L,
                trackNumber = localLeadingNumber(tag(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)),
                discNumber = localLeadingNumber(tag(MediaMetadataRetriever.METADATA_KEY_DISC_NUMBER)),
                artwork = artwork,
            )
        } finally {
            runCatching { retriever.release() }
        }
    }
}
