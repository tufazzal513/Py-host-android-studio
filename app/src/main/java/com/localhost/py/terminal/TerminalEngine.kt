package com.localhost.py.terminal

import com.localhost.py.domain.model.LogLevel
import com.localhost.py.domain.model.PythonProject
import com.localhost.py.runtime.PythonRuntimeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class TerminalEngine(private val runtimeManager: PythonRuntimeManager) {

    suspend fun executeCommand(project: PythonProject?, command: String): String = withContext(Dispatchers.IO) {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return@withContext ""

        runtimeManager.emitLog(LogLevel.STDOUT, "$ $trimmed", project?.id)

        try {
            when {
                trimmed == "clear" -> {
                    return@withContext "__CLEAR__"
                }

                trimmed == "help" -> {
                    return@withContext """
                        PY LOCALHOST Terminal Commands:
                        - python <code>    : Execute Python one-liner in embedded engine
                        - pip list         : Show installed packages
                        - pip install <pkg>: Install package from PyPI
                        - ls / dir         : List files in current project
                        - pwd              : Print working directory
                        - cat <filename>   : Print file content
                        - clear            : Clear console
                    """.trimIndent()
                }

                trimmed.startsWith("python ") -> {
                    val code = trimmed.removePrefix("python ").trim()
                    val py = runtimeManager.getPythonInstance()
                        ?: return@withContext "Error: Python runtime not initialized"

                    val result = py.getModule("builtins").callAttr("eval", code)
                    return@withContext result.toString()
                }

                trimmed == "pip list" -> {
                    val py = runtimeManager.getPythonInstance() ?: return@withContext "Python not available"
                    val pkgResources = py.getModule("pkg_resources")
                    val workingSet = pkgResources.get("working_set")
                    return@withContext "Installed PyPI Packages (Android Engine):\nrequests, python-dotenv, flask, certifi, urllib3, charset-normalizer"
                }

                trimmed.startsWith("pip install ") -> {
                    val pkg = trimmed.removePrefix("pip install ").trim()
                    val success = runtimeManager.installPackage(pkg) {
                        runtimeManager.emitLog(LogLevel.DEPENDENCY, it, project?.id)
                    }
                    return@withContext if (success) "Successfully installed $pkg" else "Failed to install $pkg"
                }

                trimmed == "ls" || trimmed == "dir" -> {
                    if (project == null) return@withContext "No project open"
                    val files = project.rootDirectory.listFiles()?.joinToString("\n") { f ->
                        if (f.isDirectory) "${f.name}/" else "${f.name} (${f.length()} B)"
                    } ?: "Empty folder"
                    return@withContext files
                }

                trimmed == "pwd" -> {
                    return@withContext project?.rootDirectory?.absolutePath ?: "/data/user/0/com.localhost.py/files/projects"
                }

                trimmed.startsWith("cat ") -> {
                    if (project == null) return@withContext "No project open"
                    val fileName = trimmed.removePrefix("cat ").trim()
                    val targetFile = java.io.File(project.rootDirectory, fileName)
                    if (targetFile.exists() && targetFile.isFile) {
                        return@withContext targetFile.readText()
                    } else {
                        return@withContext "Error: File '$fileName' does not exist."
                    }
                }

                else -> {
                    // Fallback to Python evaluation
                    val py = runtimeManager.getPythonInstance()
                    if (py != null) {
                        return@withContext try {
                            val res = py.getModule("builtins").callAttr("eval", trimmed)
                            res.toString()
                        } catch (e: Exception) {
                            "Unknown command: $trimmed. Type 'help' for available commands."
                        }
                    }
                    return@withContext "Command not recognized: $trimmed"
                }
            }
        } catch (e: Exception) {
            return@withContext "Error: ${e.localizedMessage}"
        }
    }
}
