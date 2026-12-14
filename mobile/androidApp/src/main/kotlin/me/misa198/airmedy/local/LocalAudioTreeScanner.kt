package me.misa198.airmedy.local

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class LocalAudioDocument(
    val uri: String,
    val treeUri: String,
    val documentId: String,
    val displayName: String,
    val mimeType: String?,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
)

internal data class LocalAudioScan(
    val documents: List<LocalAudioDocument>,
    val unavailableRoots: List<String>,
    val failures: List<String>,
) {
    val canReplaceLibrary: Boolean get() = unavailableRoots.isEmpty()
}

/** Recursively enumerates user-authorized document trees without copying audio into app storage. */
internal class LocalAudioTreeScanner(private val resolver: ContentResolver) {
    suspend fun scan(folders: List<LocalAudioFolder>): LocalAudioScan {
        val documents = linkedMapOf<String, LocalAudioDocument>()
        val unavailableRoots = mutableListOf<String>()
        val failures = mutableListOf<String>()
        folders.forEach { folder ->
            currentCoroutineContext().ensureActive()
            val rootUri = Uri.parse(folder.treeUri)
            try {
                scanRoot(rootUri, folder.treeUri, documents)
            } catch (error: SecurityException) {
                unavailableRoots += folder.treeUri
                failures += "${folder.treeUri}: ${error.message ?: "Document tree is unavailable"}"
            } catch (error: IllegalArgumentException) {
                unavailableRoots += folder.treeUri
                failures += "${folder.treeUri}: ${error.message ?: "Invalid document tree"}"
            }
        }
        return LocalAudioScan(
            documents = documents.values.sortedWith(compareBy({ it.displayName.lowercase() }, { it.uri })),
            unavailableRoots = unavailableRoots.distinct(),
            failures = failures,
        )
    }

    private suspend fun scanRoot(
        rootUri: Uri,
        treeUri: String,
        output: MutableMap<String, LocalAudioDocument>,
    ) {
        val rootDocumentId = DocumentsContract.getTreeDocumentId(rootUri)
        val pending = ArrayDeque<String>()
        pending += rootDocumentId
        val visited = mutableSetOf<String>()
        while (pending.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val parentDocumentId = pending.removeFirst()
            if (!visited.add(parentDocumentId)) continue
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(rootUri, parentDocumentId)
            resolver.query(childrenUri, Projection, null, null, null)?.use { cursor ->
                val documentIdColumn = cursor.requiredColumn(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val displayNameColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeTypeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                val lastModifiedColumn = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                while (cursor.moveToNext()) {
                    currentCoroutineContext().ensureActive()
                    val documentId = cursor.string(documentIdColumn)
                        ?: throw SecurityException("Document provider omitted a document ID")
                    val displayName = cursor.string(displayNameColumn).orEmpty()
                    val mimeType = cursor.string(mimeTypeColumn)
                    if (mimeType == DocumentsContract.Document.MIME_TYPE_DIR) {
                        pending += documentId
                        continue
                    }
                    if (!isSupportedLocalAudio(displayName, mimeType)) continue
                    val documentUri = DocumentsContract.buildDocumentUriUsingTree(rootUri, documentId)
                    output[documentUri.toString()] = LocalAudioDocument(
                        uri = documentUri.toString(),
                        treeUri = treeUri,
                        documentId = documentId,
                        displayName = displayName.ifBlank { "Unknown song" },
                        mimeType = mimeType,
                        sizeBytes = cursor.long(sizeColumn).coerceAtLeast(0L),
                        lastModifiedMs = cursor.long(lastModifiedColumn).coerceAtLeast(0L),
                    )
                }
            } ?: throw SecurityException("Document provider returned no cursor")
        }
    }

    private fun Cursor.requiredColumn(column: String): Int = getColumnIndex(column)
        .takeIf { it >= 0 }
        ?: throw SecurityException("Document provider omitted $column")

    private fun Cursor.string(column: Int): String? = column
        .takeIf { it >= 0 && !isNull(it) }
        ?.let(::getString)

    private fun Cursor.long(column: Int): Long = column
        .takeIf { it >= 0 && !isNull(it) }
        ?.let(::getLong)
        ?: 0L

    private companion object {
        val Projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
    }
}
