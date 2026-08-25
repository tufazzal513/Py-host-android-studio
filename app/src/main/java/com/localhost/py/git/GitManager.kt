package com.localhost.py.git

import com.localhost.py.domain.model.GitChangeType
import com.localhost.py.domain.model.GitFileStatus
import com.localhost.py.domain.model.LogLevel
import com.localhost.py.domain.model.PythonProject
import com.localhost.py.runtime.PythonRuntimeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.PersonIdent
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider
import java.io.File

class GitManager(private val runtimeManager: PythonRuntimeManager) {

    suspend fun clonePublicRepository(
        repoUrl: String,
        targetDir: File,
        onProgress: (String) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            if (!repoUrl.startsWith("https://github.com/")) {
                onProgress("Error: Only valid public GitHub URLs (https://github.com/...) are supported.")
                return@withContext false
            }

            onProgress("Cloning repository from $repoUrl...")
            runtimeManager.emitLog(LogLevel.GIT, "Cloning $repoUrl into ${targetDir.name}...")

            Git.cloneRepository()
                .setURI(repoUrl)
                .setDirectory(targetDir)
                .setCloneAllBranches(true)
                .call()
                .use { git ->
                    onProgress("Successfully cloned repository!")
                    runtimeManager.emitLog(LogLevel.GIT, "Repository cloned successfully to ${targetDir.absolutePath}")
                    true
                }
        } catch (e: Exception) {
            onProgress("Git clone failed: ${e.localizedMessage}")
            runtimeManager.emitLog(LogLevel.GIT, "Clone error: ${e.message}")
            false
        }
    }

    suspend fun getStatus(project: PythonProject): List<GitFileStatus> = withContext(Dispatchers.IO) {
        val gitDir = File(project.rootDirectory, ".git")
        if (!gitDir.exists()) return@withContext emptyList()

        try {
            Git.open(project.rootDirectory).use { git ->
                val status = git.status().call()
                val list = mutableListOf<GitFileStatus>()

                status.modified.forEach { list.add(GitFileStatus(it, GitChangeType.MODIFIED)) }
                status.added.forEach { list.add(GitFileStatus(it, GitChangeType.ADDED)) }
                status.removed.forEach { list.add(GitFileStatus(it, GitChangeType.DELETED)) }
                status.untracked.forEach { list.add(GitFileStatus(it, GitChangeType.UNTRACKED)) }

                list
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun commitChanges(
        project: PythonProject,
        message: String,
        authorName: String = "PyMobile User",
        authorEmail: String = "user@localhost_py.ide"
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            Git.open(project.rootDirectory).use { git ->
                git.add().addFilepattern(".").call()
                git.commit()
                    .setMessage(message)
                    .setAuthor(PersonIdent(authorName, authorEmail))
                    .call()
                runtimeManager.emitLog(LogLevel.GIT, "Committed: $message", project.id)
                true
            }
        } catch (e: Exception) {
            runtimeManager.emitLog(LogLevel.GIT, "Commit failed: ${e.message}", project.id)
            false
        }
    }

    suspend fun getBranches(project: PythonProject): List<String> = withContext(Dispatchers.IO) {
        try {
            Git.open(project.rootDirectory).use { git ->
                git.branchList().call().map { it.name.substringAfterLast("/") }
            }
        } catch (e: Exception) {
            listOf("main")
        }
    }
}
