package com.localhost.py.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.localhost.py.domain.model.PythonProject
import com.localhost.py.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    project: PythonProject,
    onRunProject: () -> Unit,
    onBack: () -> Unit
) {
    var openFiles by remember {
        val entry = File(project.rootDirectory, project.entryPoint)
        mutableStateOf(if (entry.exists()) listOf(entry) else project.rootDirectory.listFiles()?.filter { it.isFile }?.toList() ?: emptyList())
    }
    var activeFile by remember { mutableStateOf(openFiles.firstOrNull()) }
    var fileContent by remember(activeFile) { mutableStateOf(TextFieldValue(activeFile?.readText() ?: "")) }
    var showFileTreeDrawer by remember { mutableStateOf(false) }
    var isUnsaved by remember { mutableStateOf(false) }

    fun saveCurrentFile() {
        activeFile?.let { file ->
            file.writeText(fileContent.text)
            isUnsaved = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(activeFile?.name ?: "Editor", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = IdeTextPrimary)
                        if (isUnsaved) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(modifier = Modifier.size(6.dp), shape = RoundedCornerShape(3.dp), color = IdeYellow) {}
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IdeTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showFileTreeDrawer = !showFileTreeDrawer }) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Files", tint = IdeTextPrimary)
                    }
                    IconButton(onClick = { saveCurrentFile() }) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = IdeAccentLight)
                    }
                    IconButton(onClick = onRunProject) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = IdeGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IdeSurface)
            )
        },
        containerColor = IdeBackground
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // File Tree Side Panel (Toggleable)
            if (showFileTreeDrawer) {
                Surface(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight(),
                    color = IdeSurface
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("EXPLORER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IdeTextSecondary)
                            IconButton(
                                onClick = {
                                    val newFile = File(project.rootDirectory, "script_${System.currentTimeMillis() % 1000}.py")
                                    newFile.writeText("# New Python Script\n")
                                    openFiles = openFiles + newFile
                                    activeFile = newFile
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "New File", tint = IdeTextPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn {
                            items(project.rootDirectory.listFiles()?.filter { it.isFile } ?: emptyArray()) { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (!openFiles.contains(file)) {
                                                openFiles = openFiles + file
                                            }
                                            activeFile = file
                                            showFileTreeDrawer = false
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        if (file.extension == "py") Icons.Default.Code else Icons.Default.Description,
                                        contentDescription = null,
                                        tint = if (file.extension == "py") IdeKeyword else IdeTextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(file.name, fontSize = 12.sp, color = if (file == activeFile) IdeTextPrimary else IdeTextSecondary)
                                }
                            }
                        }
                    }
                }
                Divider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp),
                    color = IdeBorder
                )
            }

            // Editor Area
            Column(modifier = Modifier.fillMaxSize()) {
                // Open Tabs Row
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(IdeSurface)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    items(openFiles) { file ->
                        val isSelected = file == activeFile
                        Surface(
                            color = if (isSelected) IdeBackground else IdeSurfaceVariant,
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
                            modifier = Modifier
                                .clickable {
                                    activeFile = file
                                    fileContent = TextFieldValue(file.readText())
                                }
                                .padding(horizontal = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(file.name, fontSize = 12.sp, color = if (isSelected) IdeTextPrimary else IdeTextSecondary)
                                Spacer(modifier = Modifier.width(4.dp))
                                if (openFiles.size > 1) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close Tab",
                                        tint = IdeTextSecondary,
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clickable {
                                                val next = openFiles.filter { it != file }
                                                openFiles = next
                                                if (activeFile == file) {
                                                    activeFile = next.firstOrNull()
                                                }
                                            }
                                    )
                                }
                            }
                        }
                    }
                }

                // Editor Text Surface with Line Numbers
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(IdeBackground)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Line numbers
                    val linesCount = fileContent.text.lines().size.coerceAtLeast(1)
                    Column(
                        modifier = Modifier
                            .background(IdeSurface)
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        for (i in 1..linesCount) {
                            Text(
                                "$i",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = IdeTextSecondary.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Divider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp),
                        color = IdeBorder
                    )

                    // Code Editor Text Area with Python Syntax Highlight styling
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        BasicTextField(
                            value = fileContent,
                            onValueChange = {
                                fileContent = it
                                isUnsaved = true
                            },
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = IdeTextPrimary,
                                lineHeight = 18.sp
                            ),
                            cursorBrush = SolidColor(IdeAccentLight),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}
