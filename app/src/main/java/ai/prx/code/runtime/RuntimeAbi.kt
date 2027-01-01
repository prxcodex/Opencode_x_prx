package ai.prx.code.runtime

import android.os.Build

data class RuntimeAbi(val termuxArch: String, val android10Plus: Boolean)

object RuntimeAbiDetector {
    fun detect(): RuntimeAbi? {
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: return null
        val arch = when (abi) {
            "arm64-v8a" -> "aarch64"
            "armeabi-v7a", "armeabi" -> "arm"
            "x86" -> "i686"
            "x86_64" -> "x86_64"
            else -> return null
        }
        return RuntimeAbi(arch, Build.VERSION.SDK_INT >= 29)
    }
}
