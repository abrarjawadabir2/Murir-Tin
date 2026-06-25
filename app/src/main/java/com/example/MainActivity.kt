package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppNavigationContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Intercept any unhandled thread errors to prevent silent crashes and broken InputDispatcher channels
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("MainActivity", "Uncaught Exception on: ${thread.name}", throwable)
            try {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    android.widget.Toast.makeText(
                        applicationContext,
                        "Transit Recovery: ${throwable.localizedMessage ?: "Unexpected status interaction"}",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                // Ignore helper failure
            }
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable)
            } else {
                android.os.Process.killProcess(android.os.Process.myPid())
                System.exit(1)
            }
        }

        super.onCreate(savedInstanceState)
        
        // Pre-create WebView code cache directories to bypass Chromium's simple_file_enumerator warnings
        try {
            val cachePath = cacheDir
            if (cachePath != null) {
                val webViewDir = java.io.File(cachePath, "WebView")
                val defaultDir = java.io.File(webViewDir, "Default")
                val httpCacheDir = java.io.File(defaultDir, "HTTP Cache")
                val codeCacheDir = java.io.File(httpCacheDir, "Code Cache")
                val jsCacheDir = java.io.File(codeCacheDir, "js")
                val wasmCacheDir = java.io.File(codeCacheDir, "wasm")

                val dirs = listOf(webViewDir, defaultDir, httpCacheDir, codeCacheDir, jsCacheDir, wasmCacheDir)
                for (dir in dirs) {
                    if (!dir.exists()) {
                        dir.mkdir()
                    }
                    setPermissionsRecursive(dir)
                }
            }
        } catch (e: Exception) {
            android.util.Log.w("MainActivity", "Pre-creating cache dirs: ${e.message}")
        }

        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDarkMode) {
                AppNavigationContainer(viewModel)
            }
        }
    }

    private fun setPermissionsRecursive(file: java.io.File) {
        try {
            file.setReadable(true, false)
            file.setWritable(true, false)
            file.setExecutable(true, false)
            if (file.isDirectory) {
                val children = file.listFiles()
                if (children != null) {
                    for (child in children) {
                        setPermissionsRecursive(child)
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore helper failure
        }
    }
}
