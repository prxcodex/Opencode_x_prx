package ai.prx.code

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ai.prx.code.runtime.BootstrapDownloadInstaller
import ai.prx.code.runtime.RuntimeAbiDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PrxApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrxApp() {
    var page by remember { mutableStateOf("Chat") }
    var runtimeStatus by remember { mutableStateOf("Checking latest compatible runtime…") }
    var runtimeRelease by remember { mutableStateOf("Not checked") }
    val context = LocalContext.current

    // Automatic first-start/update check. Network and archive work never runs on the UI thread.
    LaunchedEffect(Unit) {
        val abi = RuntimeAbiDetector.detect()
        if (abi == null) {
            runtimeStatus = "Unsupported CPU architecture"
        } else {
            runtimeStatus = "Looking up latest stable ${abi.termuxArch} runtime…"
            try {
                val extracted = withContext(Dispatchers.IO) {
                    BootstrapDownloadInstaller().downloadAndExtract(context.filesDir, abi)
                }
                runtimeStatus = "Latest archive verified and staged. Runtime activation/health checks are still pending."
                runtimeRelease = extracted.parentFile?.name ?: "Verified"
            } catch (e: Exception) {
                runtimeStatus = e.message ?: "Runtime setup failed"
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            topBar = { TopAppBar(title = { Text("OPEN CODE PRX") }) },
            bottomBar = {
                NavigationBar {
                    listOf("Chat", "Runtime", "Packages", "Settings").forEach {
                        NavigationBarItem(
                            selected = page == it,
                            onClick = { page = it },
                            icon = {},
                            label = { Text(it) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                when (page) {
                    "Chat" -> {
                        Text("OpenCode workspace", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("The chat and editor surface will connect to the local OpenCode server after runtime validation.")
                    }
                    "Runtime" -> {
                        val abi = RuntimeAbiDetector.detect()
                        Text("Runtime setup", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Device ABI: ${abi?.termuxArch ?: "Unsupported"}")
                        Text("Android API: ${android.os.Build.VERSION.SDK_INT}")
                        Text("Latest runtime: $runtimeRelease")
                        Spacer(Modifier.height(8.dp))
                        Text(runtimeStatus)
                        Spacer(Modifier.height(8.dp))
                        Text("Package commands stay locked until runtime activation and repository health checks pass.")
                    }
                    "Packages" -> {
                        Text("Package manager", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Package commands are disabled until a verified runtime passes health checks.")
                    }
                    else -> {
                        Text("Settings", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("App-private runtime · localhost-only services · encrypted credentials planned")
                    }
                }
            }
        }
    }
}
