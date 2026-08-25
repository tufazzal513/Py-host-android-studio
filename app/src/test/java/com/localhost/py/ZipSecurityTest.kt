package com.localhost.py

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ZipSecurityTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testPathTraversalDetected() {
        val targetDir = tempFolder.newFolder("target_project")
        val maliciousEntryName = "../../evil.sh"

        val destinationFile = File(targetDir, maliciousEntryName)
        val isContained = destinationFile.canonicalPath.startsWith(targetDir.canonicalPath)

        // Path traversal must be flagged as NOT contained inside target directory
        assertFalse("Path traversal was not caught!", isContained)
    }

    @Test
    fun testValidZipEntryAllowed() {
        val targetDir = tempFolder.newFolder("safe_project")
        val safeEntryName = "subdir/main.py"

        val destinationFile = File(targetDir, safeEntryName)
        val isContained = destinationFile.canonicalPath.startsWith(targetDir.canonicalPath)

        assertTrue("Safe file was rejected!", isContained)
    }
}
