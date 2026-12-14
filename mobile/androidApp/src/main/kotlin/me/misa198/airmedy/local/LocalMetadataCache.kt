package me.misa198.airmedy.local

import android.util.AtomicFile
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class LocalCachedMetadata(
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val metadata: LocalMetadata,
)

@Serializable
private data class LocalMetadataCacheSnapshot(
    val entries: Map<String, LocalCachedMetadata> = emptyMap(),
)

internal fun reusableLocalMetadata(
    cache: Map<String, LocalCachedMetadata>,
    document: LocalAudioDocument,
): LocalMetadata? {
    if (document.lastModifiedMs <= 0L) return null
    return cache[document.uri]
        ?.takeIf {
            it.sizeBytes == document.sizeBytes && it.lastModifiedMs == document.lastModifiedMs
        }
        ?.metadata
}

internal fun retainCurrentLocalMetadata(
    cache: Map<String, LocalCachedMetadata>,
    documents: List<LocalAudioDocument>,
): Map<String, LocalCachedMetadata> {
    val currentUris = documents.mapTo(hashSetOf(), LocalAudioDocument::uri)
    return cache.filterKeys { it in currentUris }
}

/** Best-effort persistent tag cache; document providers remain the source of truth. */
internal class LocalMetadataCacheStore(file: File) {
    private val atomicFile = AtomicFile(file)
    private val json = Json { ignoreUnknownKeys = true }

    fun read(): Map<String, LocalCachedMetadata> {
        if (!atomicFile.baseFile.isFile) return emptyMap()
        return runCatching {
            val encoded = atomicFile.openRead().bufferedReader().use { it.readText() }
            json.decodeFromString<LocalMetadataCacheSnapshot>(encoded).entries
        }.getOrDefault(emptyMap())
    }

    fun write(entries: Map<String, LocalCachedMetadata>) {
        val encoded = json.encodeToString(LocalMetadataCacheSnapshot(entries)).encodeToByteArray()
        val output = atomicFile.startWrite()
        try {
            output.write(encoded)
            atomicFile.finishWrite(output)
        } catch (error: Exception) {
            atomicFile.failWrite(output)
            throw error
        }
    }
}
