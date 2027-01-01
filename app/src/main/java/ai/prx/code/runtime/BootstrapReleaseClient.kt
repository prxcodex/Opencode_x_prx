package ai.prx.code.runtime

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class BootstrapAsset(val name: String, val downloadUrl: String, val size: Long)
data class BootstrapRelease(val tag: String, val assets: List<BootstrapAsset>) {
    fun asset(name: String) = assets.firstOrNull { it.name == name }
}

/**
 * Resolves the newest stable *custom-prefix* bootstrap published by this project.
 * It deliberately does not install the stock com.termux bootstrap.
 */
class BootstrapReleaseClient(
    private val repository: String = "prxcodex/Opencode_x_prx"
) {
    fun latestStable(): BootstrapRelease {
        val connection = (URL("https://api.github.com/repos/$repository/releases/latest")
            .openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "OPEN-CODE-PRX")
        }
        try {
            val code = connection.responseCode
            if (code == 404) error("No stable custom-prefix runtime release has been published yet")\n            if (code !in 200..299) error("Release lookup failed (HTTP $code)")
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            check(!json.optBoolean("prerelease", true)) { "Latest release is not stable" }
            val assetsJson = json.getJSONArray("assets")
            val assets = (0 until assetsJson.length()).map { i ->
                val item = assetsJson.getJSONObject(i)
                BootstrapAsset(
                    name = item.getString("name"),
                    downloadUrl = item.getString("browser_download_url"),
                    size = item.optLong("size")
                )
            }
            return BootstrapRelease(json.getString("tag_name"), assets)
        } finally {
            connection.disconnect()
        }
    }
}
