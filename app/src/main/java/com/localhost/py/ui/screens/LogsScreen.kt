package com.localhost.py.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.localhost.py.domain.model.LogEntry
import com.localhost.py.domain.model.LogLevel
import com.localhost.py.runtime.PythonRuntimeManager
import com.localhost.py.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    projectId: String?,
    runtimeManager: PythonRuntimeManager,
    onBack: () -> Unit
) {
    var logs by remember { mutableStateOf<List<LogEntry>>(emptyList()) }
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        runtimeManager.logFlow.collectLatest { entry ->
            if (projectId == null || entry.projectId == null || entry.projectId == projectId) {
                logs = logs + entry
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Logs & Output Stream", fontWeight = FontWeight.Bold, color = IdeTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IdeTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { logs = emptyList() }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Clear", tint = IdeTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IdeSurface)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp)
        ) {
            items(logs) { entry ->
                Row(modifier = Modifier.padding(vertical = 2.dp)) {
                    Text(
                        "[${dateFormat.format(Date(entry.timestamp))}] ",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = IdeTextSecondary
                    )
                    Text(
                        entry.message,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = when (entry.level) {
                            LogLevel.STDERR -> IdeRed
                            LogLevel.STDOUT -> IdeGreen
                            LogLevel.DEPENDENCY -> IdeYellow
                            LogLevel.GIT -> IdeKeyword
                            LogLevel.SYSTEM -> IdeTextPrimary
                        }
                    )
                }
            }
        }
    }
}
