package com.pymobile.ide.domain.model

import java.io.File

enum class PythonVersion(val displayName: String, val binaryName: String) {
    PYTHON_3_11("Python 3.11 (Stable)", "python3.11"),
    PYTHON_3_12("Python 3.12 (Standard)", "python3.12"),
    PYTHON_3_13("Python 3.13 (Preview)", "python3.13")
}

enum class ProcessStatus {
    IDLE,
    STARTING,
    RUNNING,
    STOPPED,
    FAILED,
    RESTARTING,
    COMPLETED
}

enum class ProjectTemplate(val title: String, val description: String) {
    EMPTY("Basic Python Script", "A clean single file project with main.py"),
    FLASK("Flask Web Server", "REST API with local port 5000 binding"),
    FASTAPI("FastAPI App", "High performance async web framework on port 8000"),
    TELEGRAM_BOT("Telegram Bot", "Async polling bot with long-running foreground service"),
    AUTOMATION("Automation & Scraper", "Script using requests and beautifulsoup4")
}

data class PythonProject(
    val id: String,
    val name: String,
    val rootDirectory: File,
    var entryPoint: String = "main.py",
    var pythonVersion: PythonVersion = PythonVersion.PYTHON_3_11,
    var environmentVariables: Map<String, String> = emptyMap(),
    var arguments: String = "",
    var lastRunTime: Long = 0L,
    var lastExitCode: Int? = null,
    var currentBranch: String = "main"
)

data class FileItem(
    val file: File,
    val name: String = file.name,
    val isDirectory: Boolean = file.isDirectory,
    val relativePath: String,
    val size: Long = if (file.isFile) file.length() else 0L,
    val lastModified: Long = file.lastModified()
)

data class ProcessMetrics(
    val projectId: String,
    val projectName: String,
    val status: ProcessStatus,
    val startTime: Long,
    val uptimeMillis: Long,
    val cpuPercentage: Float,
    val memoryUsageMb: Long,
    val localServerPort: Int? = null,
    val lanUrl: String? = null
)

data class LogEntry(
    val id: String,
    val timestamp: Long,
    val level: LogLevel,
    val message: String,
    val projectId: String? = null
)

enum class LogLevel {
    STDOUT,
    STDERR,
    SYSTEM,
    DEPENDENCY,
    GIT
}

data class GitFileStatus(
    val relativePath: String,
    val status: GitChangeType
)

enum class GitChangeType {
    MODIFIED,
    ADDED,
    DELETED,
    UNTRACKED
}
