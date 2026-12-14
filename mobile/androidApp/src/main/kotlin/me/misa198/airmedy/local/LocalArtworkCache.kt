package me.misa198.airmedy.local

import java.io.File
import java.security.MessageDigest
import kotlinx.serialization.Serializable

@Serializable
internal data class LocalArtwork(
    val key: String,
    val sha256: String,
    val sizeBytes: Long,
    val mimeType: String,
    val relativePath: String,
)

/** Bounded-by-library-content artwork cache; audio files are never copied here. */
internal class LocalArtworkCache(private val filesDir: File) {
    private val directory = File(filesDir, "local-artwork")

    fun store(bytes: ByteArray): LocalArtwork? {
        if (bytes.isEmpty()) return null
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val hash = digest.joinToString("") { "%02x".format(it) }
        val mimeType = when {
            bytes.startsWith(0xFF, 0xD8, 0xFF) -> "image/jpeg"
            bytes.startsWith(0x89, 0x50, 0x4E, 0x47) -> "image/png"
            bytes.startsWith(0x52, 0x49, 0x46, 0x46) -> "image/webp"
            else -> "image/jpeg"
        }
        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val relativePath = "local-artwork/$hash.$extension"
        val output = File(filesDir, relativePath)
        if (!output.isFile) {
            directory.mkdirs()
            val temporary = File(directory, ".$hash.tmp")
            try {
                temporary.writeBytes(bytes)
                if (!temporary.renameTo(output)) {
                    output.writeBytes(temporary.readBytes())
                    temporary.delete()
                }
            } finally {
                if (temporary.exists()) temporary.delete()
            }
        }
        return LocalArtwork(hash, hash, bytes.size.toLong(), mimeType, relativePath)
    }

    private fun ByteArray.startsWith(vararg prefix: Int): Boolean =
        size >= prefix.size && prefix.indices.all { (this[it].toInt() and 0xFF) == prefix[it] }
}
