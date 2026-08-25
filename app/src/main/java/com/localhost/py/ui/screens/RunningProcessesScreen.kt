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
import com.localhost.py.domain.model.ProcessMetrics
import com.localhost.py.runtime.ProcessManager
import com.localhost.py.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunningProcessesScreen(
    onStopProcess: (String) -> Unit,
    onBack: () -> Unit
) {
    val processes by ProcessManager.runningProcesses.collectAsState()
    val runningList = processes.values.toList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Running Python Processes", fontWeight = FontWeight.Bold, color = IdeTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IdeTextPrimary)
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
                .padding(16.dp)
        ) {
            if (runningList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = IdeGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No active Python processes", color = IdeTextSecondary, fontSize = 15.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(runningList) { metrics ->
                        ProcessItemCard(metrics = metrics, onStop = { onStopProcess(metrics.projectId) })
                    }
                }
            }
        }
    }
}

@Composable
fun ProcessItemCard(metrics: ProcessMetrics, onStop: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = IdeSurface),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(8.dp), shape = RoundedCornerShape(4.dp), color = IdeGreen) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(metrics.projectName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = IdeTextPrimary)
                }

                Button(
                    onClick = onStop,
                    colors = ButtonDefaults.buttonColors(containerColor = IdeRed),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Stop", color = Color.White, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = IdeBorder)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("RAM: ${metrics.memoryUsageMb} MB", fontSize = 12.sp, color = IdeTextSecondary)
                Text("CPU: ${metrics.cpuPercentage}%", fontSize = 12.sp, color = IdeTextSecondary)
                Text("Uptime: ${metrics.uptimeMillis / 1000}s", fontSize = 12.sp, color = IdeKeyword)
            }
        }
    }
}
