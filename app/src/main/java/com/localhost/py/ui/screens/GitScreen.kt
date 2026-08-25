package com.localhost.py.ui.screens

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
import com.localhost.py.domain.model.GitChangeType
import com.localhost.py.domain.model.GitFileStatus
import com.localhost.py.domain.model.PythonProject
import com.localhost.py.git.GitManager
import com.localhost.py.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GitScreen(
    project: PythonProject,
    gitManager: GitManager,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var commitMessage by remember { mutableStateOf("") }
    var changes by remember { mutableStateOf<List<GitFileStatus>>(emptyList()) }
    var branches by remember { mutableStateOf(listOf("main")) }
    var statusText by remember { mutableStateOf("Git repository ready") }

    LaunchedEffect(project.id) {
        changes = gitManager.getStatus(project)
        branches = gitManager.getBranches(project)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Git - ${project.name}", fontWeight = FontWeight.Bold, color = IdeTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IdeTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        coroutineScope.launch {
                            changes = gitManager.getStatus(project)
                            branches = gitManager.getBranches(project)
                        }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = IdeTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IdeSurface)
            )
        },
        containerColor = IdeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Branch indicator
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AltRoute, contentDescription = null, tint = IdeKeyword)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Current Branch", fontSize = 11.sp, color = IdeTextSecondary)
                        Text(branches.firstOrNull() ?: "main", fontWeight = FontWeight.Bold, color = IdeTextPrimary, fontSize = 15.sp)
                    }
                }
            }

            // Commit box
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("COMMIT CHANGES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IdeTextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = commitMessage,
                        onValueChange = { commitMessage = it },
                        placeholder = { Text("Message (e.g. Update bot handler)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val success = gitManager.commitChanges(project, commitMessage)
                                if (success) {
                                    commitMessage = ""
                                    changes = gitManager.getStatus(project)
                                    statusText = "Committed successfully!"
                                } else {
                                    statusText = "Commit failed or nothing to commit"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = IdeAccentLight),
                        shape = RoundedCornerShape(6.dp),
                        enabled = commitMessage.isNotBlank()
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Commit to ${branches.firstOrNull() ?: "main"}")
                    }
                }
            }

            // Staged / Modified Changes
            Text("CHANGED FILES (${changes.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = IdeTextSecondary)

            if (changes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Working tree clean (no modified files)", color = IdeTextSecondary, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(changes) { file ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = IdeSurfaceVariant),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    when (file.status) {
                                        GitChangeType.MODIFIED -> "M"
                                        GitChangeType.ADDED -> "A"
                                        GitChangeType.DELETED -> "D"
                                        GitChangeType.UNTRACKED -> "?"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = when (file.status) {
                                        GitChangeType.MODIFIED -> IdeYellow
                                        GitChangeType.ADDED -> IdeGreen
                                        GitChangeType.DELETED -> IdeRed
                                        GitChangeType.UNTRACKED -> IdeKeyword
                                    },
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(file.relativePath, fontSize = 13.sp, color = IdeTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
