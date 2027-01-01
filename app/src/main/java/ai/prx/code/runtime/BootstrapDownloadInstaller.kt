package ai.prx.code.runtime

import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Blocking installer. Call from Dispatchers.IO/a worker thread, never from the UI thread.
 * It stages files and returns the extracted directory; activation is a separate health-checked step.
 */
class BootstrapDownloadInstaller(
    private val releaseClient: BootstrapReleaseClient = BootstrapReleaseClient()
) {
    fun downloadAndExtract(filesDir: File, abi: RuntimeAbi): File {
        val release = releaseClient.latestStable()
        val archiveName = "bootstrap-${abi.termuxArch}.zip"
        val archiveAsset = release.asset(archiveName)
            ?: error("Latest stable release ${release.tag} has no asset for ${abi.termuxArch}; refusing stale fallback")
        val sumsAsset = release.asset("SHA256SUMS.txt")
            ?: error("Latest stable release has no SHA256SUMS.txt")

        val staging = File(filesDir, "runtime-staging/${release.tag}-${abi.termuxArch}")
        if (staging.exists()) staging.deleteRecursively()
        if (!staging.mkdirs()) error("Cannot create runtime staging directory")

        val archive = File(staging, archiveName)
        val sums = File(staging, "SHA256SUMS.txt")
        download(archiveAsset.downloadUrl, archive)
        download(sumsAsset.downloadUrl, sums)

        val expected = sums.readLines().firstNotNullOfOrNull { line ->
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.size >= 2 && parts.last().removePrefix("*") == archiveName) parts.first() else null
        } ?: error("Checksum entry missing for $archiveName")
        require(expected.matches(Regex("[a-fA-F0-9]{64}"))) { "Invalid SHA-256 entry" }
        val actual = BootstrapArchiveVerifier.sha256(archive)
        require(actual.equals(expected, ignoreCase = true)) { "Bootstrap SHA-256 mismatch" }

        val extracted = File(staging, "root")
        BootstrapArchiveVerifier.extractSafely(archive, extracted)
        require(extracted.listFiles()?.isNotEmpty() == true) { "Bootstrap archive is empty" }
        return extracted
    }

    private fun download(url: String, target: File) {
        require(url.startsWith("https://")) { "Only HTTPS downloads are allowed" }
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "OPEN-CODE-PRX")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) error("Download failed (HTTP $code)")
            connection.inputStream.use { input ->
                target.outputStream().buffered().use { output -> input.copyTo(output) }
            }
        } finally {
            connection.disconnect()
        }
    }
}
