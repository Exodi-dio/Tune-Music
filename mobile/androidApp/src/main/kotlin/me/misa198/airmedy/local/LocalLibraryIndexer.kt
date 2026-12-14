package me.misa198.airmedy.local

import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import me.misa198.airmedy.sync.AndroidLibrarySyncStore

internal data class LocalIndexResult(
    val trackCount: Int,
    val metadataFailures: List<String>,
    val unavailableRoots: List<String>,
    val scanFailures: List<String>,
)

internal class LocalLibraryIndexer(
    private val scanner: LocalAudioTreeScanner,
    private val extractor: LocalMetadataExtractor,
    private val store: AndroidLibrarySyncStore,
    private val metadataCache: LocalMetadataCacheStore,
    private val artistSeparators: suspend () -> List<String> = { DefaultArtistSeparators },
) {
    suspend fun index(folders: List<LocalAudioFolder>): LocalIndexResult {
        val separators = artistSeparators()
        val scan = scanner.scan(folders)
        if (!scan.canReplaceLibrary) {
            return LocalIndexResult(0, emptyList(), scan.unavailableRoots, scan.failures)
        }
        val persistedCache = metadataCache.read()
        val updatedCache = persistedCache.toMutableMap()
        val projections = mutableListOf<LocalTrackProjection>()
        val metadataFailures = mutableListOf<String>()
        scan.documents.forEach { document ->
            currentCoroutineContext().ensureActive()
            val cached = reusableLocalMetadata(updatedCache, document)
            val metadata = when {
                cached != null -> cached
                else -> try {
                    extractor.extract(document).also { extracted ->
                        updatedCache[document.uri] = LocalCachedMetadata(
                            sizeBytes = document.sizeBytes,
                            lastModifiedMs = document.lastModifiedMs,
                            metadata = extracted,
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    metadataFailures += document.uri
                    updatedCache.remove(document.uri)
                    fallbackLocalMetadata(document)
                }
            }
            projections += localTrackProjection(document, metadata, separators)
        }
        val currentCache = retainCurrentLocalMetadata(updatedCache, scan.documents)
        if (currentCache != persistedCache) {
            runCatching { metadataCache.write(currentCache) }
        }
        store.replaceLocalLibrary(
            revision = UUID.randomUUID().toString(),
            imports = projections.map(LocalTrackProjection::track),
            assets = projections.flatMap(LocalTrackProjection::assets),
        )
        return LocalIndexResult(projections.size, metadataFailures, emptyList(), scan.failures)
    }
}
