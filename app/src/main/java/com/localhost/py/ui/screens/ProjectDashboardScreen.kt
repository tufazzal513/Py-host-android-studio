package com.localhost.py.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.localhost.py.domain.model.ProcessStatus
import com.localhost.py.domain.model.PythonProject
import com.localhost.py.runtime.ProcessManager
import com.localhost.py.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDashboardScreen(
    project: PythonProject,
    onRunProject: () -> Unit,
    onStopProject: () -> Unit,
    onRestartProject: () -> Unit,
    onInstallDependencies: () -> Unit,
    onOpenEditor: () -> Unit,
    onOpenTerminal: () -> Unit,
    onOpenGit: () -> Unit,
    onOpenLogs: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val processes by ProcessManager.runningProcesses.collectAsState()
    val currentMetrics = processes[project.id]
    val isRunning = currentMetrics?.status == ProcessStatus.RUNNING

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project.name, fontWeight = FontWeight.Bold, color = IdeTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IdeTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenLogs) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = "Logs", tint = IdeTextPrimary)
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("STATUS", fontSize = 11.sp, color = IdeTextSecondary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    modifier = Modifier.size(10.dp),
                                    shape = RoundedCornerShape(5.dp),
                                    color = if (isRunning) IdeGreen else IdeYellow
                                ) {}
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (isRunning) "Running (Foreground Service)" else "Stopped",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = IdeTextPrimary
                                )
                            }
                        }

                        if (isRunning) {
                            Text(
                                "RAM: ${currentMetrics?.memoryUsageMb ?: 0} MB • CPU: ${currentMetrics?.cpuPercentage ?: 0f}%",
                                fontSize = 12.sp,
                                color = IdeKeyword
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = IdeBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isRunning) {
                            Button(
                                onClick = onRunProject,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = IdeGreen),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Run Project", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = onStopProject,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = IdeRed),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Stop", color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onRestartProject,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = IdeSurfaceVariant),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restart")
                            }
                        }
                    }
                }
            }

            // Local Server Detection Banner
            if (isRunning && currentMetrics?.localServerPort != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = IdeSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = IdeKeyword)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Local Web Server Detected", fontWeight = FontWeight.Bold, color = IdeTextPrimary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Local: http://127.0.0.1:${currentMetrics.localServerPort}",
                            fontSize = 13.sp,
                            color = IdeTextPrimary
                        )
                        if (currentMetrics.lanUrl != null) {
                            Text("LAN URL: ${currentMetrics.lanUrl}", fontSize = 12.sp, color = IdeTextSecondary)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val url = "http://127.0.0.1:${currentMetrics.localServerPort}"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IdeAccentLight),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Open in Browser", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Navigation Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardActionCard(
                    title = "Code Editor",
                    subtitle = "Files & Tabs",
                    icon = Icons.Default.Edit,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenEditor
                )

                DashboardActionCard(
                    title = "Terminal",
                    subtitle = "REPL & Shell",
                    icon = Icons.Default.Terminal,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenTerminal
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardActionCard(
                    title = "Git Control",
                    subtitle = "Branch & Commit",
                    icon = Icons.Default.Commit,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenGit
                )

                DashboardActionCard(
                    title = "Pip Packages",
                    subtitle = "Install requirements",
                    icon = Icons.Default.Inventory2,
                    modifier = Modifier.weight(1f),
                    onClick = onInstallDependencies
                )
            }

            // Project Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("CONFIGURATION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = IdeTextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    DetailRow("Entry Point", project.entryPoint)
                    DetailRow("Runtime", project.pythonVersion.displayName)
                    DetailRow("Path", project.rootDirectory.path)
                }
            }
        }
    }
}

@Composable
fun DashboardActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = IdeSurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = IdeKeyword, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = IdeTextPrimary)
            Text(subtitle, fontSize = 11.sp, color = IdeTextSecondary)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = IdeTextSecondary)
        Text(value, fontSize = 12.sp, color = IdeTextPrimary, maxLines = 1)
    }
}
