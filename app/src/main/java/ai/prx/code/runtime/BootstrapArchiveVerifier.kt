package ai.prx.code.runtime

import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

object BootstrapArchiveVerifier {
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Extracts only regular files/directories and rejects zip-slip paths. */
    fun extractSafely(archive: File, destination: File) {
        val root = destination.canonicalFile
        if (!root.exists() && !root.mkdirs()) error("Cannot create runtime directory")
        ZipInputStream(FileInputStream(archive).buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val output = File(root, entry.name).canonicalFile
                if (output != root && !output.path.startsWith(root.path + File.separator)) {
                    error("Unsafe archive path rejected")
                }
                if (entry.isDirectory) {
                    if (!output.exists() && !output.mkdirs()) error("Cannot create directory")
                } else {
                    output.parentFile?.let { if (!it.exists() && !it.mkdirs()) error("Cannot create parent") }
                    output.outputStream().buffered().use { out -> zip.copyTo(out) }
                }
                zip.closeEntry()
            }
        }
    }
}
