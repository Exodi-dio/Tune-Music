package me.misa198.airmedy.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LocalMetadataCachePolicyTest {
    @Test
    fun `unchanged document reuses persisted metadata`() {
        val document = document()
        val cache = mapOf(document.uri to cachedMetadata(document))

        assertEquals(cache.getValue(document.uri).metadata, reusableLocalMetadata(cache, document))
    }

    @Test
    fun `size or modification time change requires metadata extraction`() {
        val document = document()
        val cache = mapOf(document.uri to cachedMetadata(document))

        assertNull(reusableLocalMetadata(cache, document.copy(sizeBytes = 101L)))
        assertNull(reusableLocalMetadata(cache, document.copy(lastModifiedMs = 1_001L)))
    }

    @Test
    fun `unknown modification time never makes stale metadata reusable`() {
        val document = document(lastModifiedMs = 0L)
        val cache = mapOf(document.uri to cachedMetadata(document))

        assertNull(reusableLocalMetadata(cache, document))
    }

    @Test
    fun `complete scan prunes only documents no longer in any selected tree`() {
        val current = document()
        val removed = document(uri = "content://music/removed")
        val cache = mapOf(
            current.uri to cachedMetadata(current),
            removed.uri to cachedMetadata(removed),
        )

        assertEquals(setOf(current.uri), retainCurrentLocalMetadata(cache, listOf(current)).keys)
    }

    private fun document(
        uri: String = "content://music/song",
        sizeBytes: Long = 100L,
        lastModifiedMs: Long = 1_000L,
    ) = LocalAudioDocument(
        uri = uri,
        treeUri = "content://music/tree",
        documentId = "song",
        displayName = "song.flac",
        mimeType = "audio/flac",
        sizeBytes = sizeBytes,
        lastModifiedMs = lastModifiedMs,
    )

    private fun cachedMetadata(document: LocalAudioDocument) = LocalCachedMetadata(
        sizeBytes = document.sizeBytes,
        lastModifiedMs = document.lastModifiedMs,
        metadata = fallbackLocalMetadata(document),
    )
}
