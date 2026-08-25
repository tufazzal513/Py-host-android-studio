package com.pymobile.ide.storage

import com.pymobile.ide.domain.model.LogLevel
import com.pymobile.ide.domain.model.PythonProject
import com.pymobile.ide.runtime.PythonRuntimeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DependencyManager(private val runtimeManager: PythonRuntimeManager) {

    suspend fun parseRequirements(project: PythonProject): List<String> = withContext(Dispatchers.IO) {
        val reqFile = File(project.rootDirectory, "requirements.txt")
        if (!reqFile.exists()) return@withContext emptyList()

        reqFile.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
    }

    suspend fun installAllDependencies(
        project: PythonProject,
        onProgress: (String) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        val packages = parseRequirements(project)
        if (packages.isEmpty()) {
            onProgress("No requirements.txt or empty dependencies list.")
            return@withContext true
        }

        onProgress("📦 Found ${packages.size} packages in requirements.txt...")
        runtimeManager.emitLog(LogLevel.DEPENDENCY, "Starting installation of ${packages.size} packages...", project.id)

        var allSuccess = true
        for (pkg in packages) {
            onProgress("⚙️ Installing $pkg...")
            val success = runtimeManager.installPackage(pkg) { msg ->
                onProgress(msg)
                runtimeManager.emitLog(LogLevel.DEPENDENCY, msg, project.id)
            }
            if (!success) {
                allSuccess = false
            }
        }

        if (allSuccess) {
            onProgress("✅ All dependencies successfully resolved and installed!")
        } else {
            onProgress("⚠️ Completed with warnings. Some packages with C-extensions may not work on Android.")
        }
        allSuccess
    }
}
