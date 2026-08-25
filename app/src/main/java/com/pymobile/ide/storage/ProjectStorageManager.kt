package com.pymobile.ide.storage

import android.content.Context
import com.pymobile.ide.domain.model.ProjectTemplate
import com.pymobile.ide.domain.model.PythonProject
import com.pymobile.ide.domain.model.PythonVersion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.*
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class ProjectStorageManager(private val context: Context) {

    val projectsDir: File = File(context.filesDir, "projects").apply { mkdirs() }
    val backupsDir: File = File(context.filesDir, "backups").apply { mkdirs() }

    suspend fun getAllProjects(): List<PythonProject> = withContext(Dispatchers.IO) {
        val list = mutableListOf<PythonProject>()
        val dirs = projectsDir.listFiles { f -> f.isDirectory } ?: emptyArray()

        for (dir in dirs) {
            val entryFile = when {
                File(dir, "main.py").exists() -> "main.py"
                File(dir, "app.py").exists() -> "app.py"
                File(dir, "bot.py").exists() -> "bot.py"
                else -> dir.listFiles { f -> f.extension == "py" }?.firstOrNull()?.name ?: "main.py"
            }
            list.add(
                PythonProject(
                    id = dir.name,
                    name = dir.name,
                    rootDirectory = dir,
                    entryPoint = entryFile,
                    pythonVersion = PythonVersion.PYTHON_3_11
                )
            )
        }
        list
    }

    suspend fun createProject(
        name: String,
        template: ProjectTemplate,
        version: PythonVersion
    ): PythonProject = withContext(Dispatchers.IO) {
        val sanitizedName = name.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
        val projectDir = File(projectsDir, sanitizedName)
        if (!projectDir.exists()) projectDir.mkdirs()

        when (template) {
            ProjectTemplate.EMPTY -> {
                File(projectDir, "main.py").writeText(
                    """
                    # PyMobile IDE - Basic Python Project
                    def main():
                        print("Hello from PyMobile Native IDE on Android!")
                        print("Python embedded engine running smoothly.")

                    if __name__ == "__main__":
                        main()
                    """.trimIndent()
                )
                File(projectDir, "README.md").writeText("# $name\nBasic Python Project")
            }

            ProjectTemplate.FLASK -> {
                File(projectDir, "app.py").writeText(
                    """
                    from flask import Flask, jsonify
                    import os

                    app = Flask(__name__)

                    @app.route('/')
                    def index():
                        return jsonify({
                            "status": "online",
                            "message": "Welcome to Flask on PyMobile IDE (Android)!",
                            "device_os": "Android Native"
                        })

                    @app.route('/api/ping')
                    def ping():
                        return jsonify({"pong": True})

                    if __name__ == '__main__':
                        # Bind to all network interfaces for LAN access
                        app.run(host='0.0.0.0', port=5000, debug=False)
                    """.trimIndent()
                )
                File(projectDir, "requirements.txt").writeText("flask>=3.0.0\nwerkzeug>=3.0.0")
                File(projectDir, "README.md").writeText("# $name\nFlask REST Web Server on port 5000")
            }

            ProjectTemplate.FASTAPI -> {
                File(projectDir, "main.py").writeText(
                    """
                    import uvicorn
                    from fastapi import FastAPI

                    app = FastAPI(title="PyMobile API")

                    @app.get("/")
                    def root():
                        return {"message": "FastAPI running locally on Android device"}

                    @app.get("/items/{item_id}")
                    def read_item(item_id: int):
                        return {"item_id": item_id, "active": True}

                    if __name__ == "__main__":
                        uvicorn.run(app, host="0.0.0.0", port=8000)
                    """.trimIndent()
                )
                File(projectDir, "requirements.txt").writeText("fastapi>=0.109.0\nuvicorn>=0.27.0")
            }

            ProjectTemplate.TELEGRAM_BOT -> {
                File(projectDir, "bot.py").writeText(
                    """
                    import time
                    import os

                    BOT_TOKEN = os.getenv("TELEGRAM_BOT_TOKEN", "YOUR_BOT_TOKEN_HERE")

                    def start_bot():
                        print("🤖 Telegram Bot Worker started on PyMobile IDE...")
                        print(f"Token configured: {'Configured' if BOT_TOKEN != 'YOUR_BOT_TOKEN_HERE' else 'Using default'}")
                        print("Listening for updates in background foreground service...")

                        for i in range(1, 100):
                            print(f"[Heartbeat] Telegram Bot worker alive - cycle {i}")
                            time.sleep(3)

                    if __name__ == "__main__":
                        start_bot()
                    """.trimIndent()
                )
                File(projectDir, ".env.example").writeText("TELEGRAM_BOT_TOKEN=123456789:ABCdefGHIjklMNOpqrSTUvwxYZ")
                File(projectDir, "requirements.txt").writeText("requests>=2.31.0\npython-dotenv>=1.0.0")
            }

            ProjectTemplate.AUTOMATION -> {
                File(projectDir, "main.py").writeText(
                    """
                    import requests
                    import json

                    def fetch_data():
                        print("📡 Fetching mock JSON feed...")
                        response = requests.get("https://httpbin.org/get")
                        print(f"Response Status: {response.status_code}")
                        print("Data fetched successfully:")
                        print(json.dumps(response.json(), indent=2))

                    if __name__ == "__main__":
                        fetch_data()
                    """.trimIndent()
                )
                File(projectDir, "requirements.txt").writeText("requests>=2.31.0")
            }
        }

        PythonProject(
            id = sanitizedName,
            name = sanitizedName,
            rootDirectory = projectDir,
            entryPoint = if (template == ProjectTemplate.FLASK) "app.py" else if (template == ProjectTemplate.TELEGRAM_BOT) "bot.py" else "main.py",
            pythonVersion = version
        )
    }

    /**
     * Secure ZIP extraction with Zip-Slip path traversal prevention
     */
    suspend fun importZip(inputStream: InputStream, targetProjectName: String): PythonProject = withContext(Dispatchers.IO) {
        val sanitized = targetProjectName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
        val targetDir = File(projectsDir, sanitized)
        if (!targetDir.exists()) targetDir.mkdirs()

        val canonicalTargetDir = targetDir.canonicalFile

        ZipInputStream(BufferedInputStream(inputStream)).use { zis ->
            var entry: ZipEntry? = zis.nextEntry
            while (entry != null) {
                val file = File(targetDir, entry.name)
                val canonicalFile = file.canonicalFile

                // SECURITY CHECK: Assert canonical path prevents zip slip
                if (!canonicalFile.path.startsWith(canonicalTargetDir.path)) {
                    throw SecurityException("Malicious ZIP entry with path traversal detected: ${entry.name}")
                }

                if (entry.isDirectory) {
                    file.mkdirs()
                } else {
                    file.parentFile?.mkdirs()
                    FileOutputStream(file).use { fos ->
                        zis.copyTo(fos)
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val entryPoint = if (File(targetDir, "main.py").exists()) "main.py" else "app.py"
        PythonProject(
            id = sanitized,
            name = sanitized,
            rootDirectory = targetDir,
            entryPoint = entryPoint,
            pythonVersion = PythonVersion.PYTHON_3_11
        )
    }

    suspend fun exportProjectZip(project: PythonProject, outputStream: OutputStream) = withContext(Dispatchers.IO) {
        ZipOutputStream(BufferedOutputStream(outputStream)).use { zos ->
            project.rootDirectory.walkTopDown().forEach { file ->
                val relativePath = file.relativeTo(project.rootDirectory).path
                if (relativePath.isNotEmpty() && !relativePath.contains("__pycache__")) {
                    val entry = ZipEntry(if (file.isDirectory) "$relativePath/" else relativePath)
                    zos.putNextEntry(entry)
                    if (file.isFile) {
                        file.inputStream().use { it.copyTo(zos) }
                    }
                    zos.closeEntry()
                }
            }
        }
    }

    suspend fun deleteProject(project: PythonProject): Boolean = withContext(Dispatchers.IO) {
        project.rootDirectory.deleteRecursively()
    }
}
