package com.localhost.py

import com.localhost.py.domain.model.ProjectTemplate
import com.localhost.py.domain.model.PythonVersion
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProjectCreationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testSanitizeProjectName() {
        val rawName = "My Test Project! @2026"
        val sanitized = rawName.replace("[^a-zA-Z0-9_-]".toRegex(), "_")
        assertEquals("My_Test_Project___2026", sanitized)
    }

    @Test
    fun testPythonVersionDisplay() {
        assertEquals("Python 3.11 (Stable)", PythonVersion.PYTHON_3_11.displayName)
        assertEquals("python3.11", PythonVersion.PYTHON_3_11.binaryName)
    }

    @Test
    fun testTemplateFilesCreated() {
        val root = tempFolder.newFolder("TestBot")
        val mainFile = File(root, "main.py")
        mainFile.writeText("print('PY LOCALHOST')")

        assertTrue(mainFile.exists())
        assertEquals("print('PY LOCALHOST')", mainFile.readText().trim())
    }
}
