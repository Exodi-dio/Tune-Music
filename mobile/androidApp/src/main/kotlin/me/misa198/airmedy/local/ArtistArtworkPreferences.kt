package me.misa198.airmedy.local

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Context.artistArtworkDataStore by preferencesDataStore(name = "artist_artwork")

/** Persists owner-chosen artist images independently of embedded track artwork. */
internal class ArtistArtworkPreferences(private val context: Context) {
    private val mutex = Mutex()

    val artwork: Flow<Map<String, String>> = context.artistArtworkDataStore.data.map { preferences ->
        preferences.asMap().mapNotNull { (key, value) ->
            (value as? String)?.let { key.name to it }
        }.toMap()
    }

    suspend fun setArtwork(artistId: String, uri: Uri, crop: LocalImageCrop = LocalImageCrop()) {
        require(artistId.isNotBlank()) { "Artist ID is blank" }
        mutex.withLock {
            val path = LocalImages.store(context, uri, ArtworkDirectory, "artist", 1f, ArtworkTargetWidth, crop)
            val previous = artwork.first()[artistId]
            context.artistArtworkDataStore.edit { preferences ->
                preferences[stringPreferencesKey(artistId)] = path
            }
            if (previous != null && previous != path) LocalImages.delete(context, previous)
        }
    }

    suspend fun clearArtwork(artistId: String) {
        mutex.withLock {
            val previous = artwork.first()[artistId]
            context.artistArtworkDataStore.edit { preferences ->
                preferences.remove(stringPreferencesKey(artistId))
            }
            LocalImages.delete(context, previous)
        }
    }

    private companion object {
        const val ArtworkDirectory = "artist/artwork"
        const val ArtworkTargetWidth = 512
    }
}
