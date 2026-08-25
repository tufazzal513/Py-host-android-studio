package com.localhost.py.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.localhost.py.domain.model.ProjectTemplate
import com.localhost.py.domain.model.PythonProject
import com.localhost.py.domain.model.PythonVersion
import com.localhost.py.runtime.ProcessManager
import com.localhost.py.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    projects: List<PythonProject>,
    onCreateProject: (String, ProjectTemplate, PythonVersion) -> Unit,
    onCloneRepo: (String, String) -> Unit,
    onOpenProject: (PythonProject) -> Unit,
    onNavigateRunning: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showCloneDialog by remember { mutableStateOf(false) }
    val runningProcesses by ProcessManager.runningProcesses.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PY LOCALHOST", fontWeight = FontWeight.Bold, color = IdeTextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Android Native", fontSize = 12.sp, color = IdeKeyword)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateRunning) {
                        BadgedBox(
                            badge = {
                                if (runningProcesses.isNotEmpty()) {
                                    Badge { Text("${runningProcesses.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.PlayCircle, contentDescription = "Running", tint = IdeGreen)
                        }
                    }
                    IconButton(onClick = onNavigateSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = IdeTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IdeSurface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = IdeAccentLight,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Project")
            }
        },
        containerColor = IdeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Quick Action Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = IdeSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Project", fontSize = 12.sp)
                }

                Button(
                    onClick = { showCloneDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = IdeSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clone Git", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "PROJECTS (${projects.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = IdeTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (projects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = IdeTextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Python projects found", color = IdeTextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Tap + to create a project or clone from GitHub", fontSize = 12.sp, color = IdeTextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(projects) { project ->
                        val isRunning = runningProcesses.containsKey(project.id)
                        ProjectCard(
                            project = project,
                            isRunning = isRunning,
                            onClick = { onOpenProject(project) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, template, version ->
                onCreateProject(name, template, version)
                showCreateDialog = false
            }
        )
    }

    if (showCloneDialog) {
        CloneGitDialog(
            onDismiss = { showCloneDialog = false },
            onClone = { url, name ->
                onCloneRepo(url, name)
                showCloneDialog = false
            }
        )
    }
}

@Composable
fun ProjectCard(
    project: PythonProject,
    isRunning: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = IdeSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Code,
                contentDescription = null,
                tint = if (isRunning) IdeGreen else IdeKeyword,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(project.name, fontWeight = FontWeight.Bold, color = IdeTextPrimary, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Entry: ${project.entryPoint}", fontSize = 12.sp, color = IdeTextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("•", fontSize = 12.sp, color = IdeTextSecondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(project.pythonVersion.displayName.split(" ")[0], fontSize = 12.sp, color = IdeKeyword)
                }
            }

            if (isRunning) {
                Surface(
                    color = IdeGreen.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "RUNNING",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = IdeGreen
                    )
                }
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = IdeTextSecondary)
            }
        }
    }
}

@Composable
fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onCreate: (String, ProjectTemplate, PythonVersion) -> Unit
) {
    var name by remember { mutableStateOf("MyPythonApp") }
    var selectedTemplate by remember { mutableStateOf(ProjectTemplate.EMPTY) }
    var selectedVersion by remember { mutableStateOf(PythonVersion.PYTHON_3_11) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Python Project", color = IdeTextPrimary) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Template:", fontSize = 12.sp, color = IdeTextSecondary)
                ProjectTemplate.values().forEach { tmpl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedTemplate = tmpl }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (selectedTemplate == tmpl),
                            onClick = { selectedTemplate = tmpl }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(tmpl.title, fontSize = 13.sp, color = IdeTextPrimary)
                            Text(tmpl.description, fontSize = 11.sp, color = IdeTextSecondary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, selectedTemplate, selectedVersion) },
                enabled = name.isNotBlank()
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = IdeSurface
    )
}

@Composable
fun CloneGitDialog(
    onDismiss: () -> Unit,
    onClone: (String, String) -> Unit
) {
    var url by remember { mutableStateOf("https://github.com/") }
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clone Public GitHub Repo", color = IdeTextPrimary) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it
                        if (name.isEmpty() && it.contains("/")) {
                            name = it.substringAfterLast("/").removeSuffix(".git")
                        }
                    },
                    label = { Text("GitHub HTTPS URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Local Project Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onClone(url, name) },
                enabled = url.startsWith("https://github.com/") && name.isNotBlank()
            ) {
                Text("Clone")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = IdeSurface
    )
}
