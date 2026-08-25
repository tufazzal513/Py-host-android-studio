package com.pymobile.ide.runtime

import android.content.Context
import android.util.Log
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import com.pymobile.ide.domain.model.LogLevel
import com.pymobile.ide.domain.model.LogEntry
import com.pymobile.ide.domain.model.PythonProject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.InputStream
import java.util.UUID

class PythonRuntimeManager(private val context: Context) {

    private val TAG = "PythonRuntimeManager"
    private var isInitialized = false

    private val _logFlow = MutableSharedFlow<LogEntry>(replay = 50)
    val logFlow = _logFlow.asSharedFlow()

    init {
        initializePython()
    }

    private fun initializePython() {
        try {
            if (!Python.isStarted()) {
                Python.start(AndroidPlatform(context))
                isInitialized = true
                Log.i(TAG, "Chaquopy embedded Python engine initialized successfully")
            } else {
                isInitialized = true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start embedded Python platform: ${e.message}", e)
            isInitialized = false
        }
    }

    fun isReady(): Boolean = isInitialized

    fun getPythonInstance(): Python? {
        if (!isInitialized) {
            initializePython()
        }
        return if (Python.isStarted()) Python.getInstance() else null
    }

    /**
     * Executes pip install inside the app's python environment
     */
    suspend fun installPackage(packageName: String, onProgress: (String) -> Unit): Boolean {
        return try {
            onProgress("Starting installation of $packageName...")
            val py = getPythonInstance()
            if (py == null) {
                onProgress("Error: Python runtime not started")
                return false
            }

            // Using pip module invocation
            val sys = py.getModule("sys")
            val pipModule = py.getModule("pip._internal.cli.main")
            
            onProgress("Downloading wheels and resolving dependencies for $packageName...")
            // Run pip main
            val exitCode = pipModule.callAttr("main", arrayOf("install", "--no-cache-dir", packageName)).toInt()
            
            if (exitCode == 0) {
                onProgress("Successfully installed $packageName")
                true
            } else {
                onProgress("Installation exited with code $exitCode. Some native C-extensions may not be compiled for Android ABI.")
                false
            }
        } catch (e: Exception) {
            onProgress("Pip install error: ${e.localizedMessage}")
            false
        }
    }

    fun emitLog(level: LogLevel, message: String, projectId: String? = null) {
        val entry = LogEntry(
            id = UUID.randomUUID().toString(),
            timestamp = System.currentTimeMillis(),
            level = level,
            message = message,
            projectId = projectId
        )
        CoroutineScope(Dispatchers.Default).launch {
            _logFlow.emit(entry)
        }
    }
}
