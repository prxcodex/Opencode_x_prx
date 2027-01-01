package ai.prx.code

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
                        Text("Runtime setup", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Device ABI: ${android.os.Build.SUPPORTED_ABIS.joinToString()}")
                        Text("Android API: ${android.os.Build.VERSION.SDK_INT}")
                        Text("Bootstrap: not installed")
                        Text("Latest stable metadata resolution and custom-prefix compatibility are required before installation.")
                    }
                    "Packages" -> {
                        Text("Package manager", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Package commands remain disabled until a verified, app-compatible runtime is installed.")
                    }
                    else -> {
                        Text("Settings", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("Local runtime · localhost-only services · encrypted credentials planned")
                    }
                }
            }
        }
    }
}
