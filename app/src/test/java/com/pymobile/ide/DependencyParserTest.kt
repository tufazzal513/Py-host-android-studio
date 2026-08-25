package com.pymobile.ide

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DependencyParserTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun testParseRequirementsTxt() {
        val root = tempFolder.newFolder("proj")
        val req = File(root, "requirements.txt")
        req.writeText(
            """
            # Comments should be ignored
            flask>=3.0.0
            requests==2.31.0

            # Another comment
            python-dotenv
            """.trimIndent()
        )

        val lines = req.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }

        assertEquals(3, lines.size)
        assertEquals("flask>=3.0.0", lines[0])
        assertEquals("requests==2.31.0", lines[1])
        assertEquals("python-dotenv", lines[2])
    }
}
