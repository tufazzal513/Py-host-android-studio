package com.pymobile.ide.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pymobile.ide.domain.model.PythonProject
import com.pymobile.ide.terminal.TerminalEngine
import com.pymobile.ide.theme.*
import kotlinx.coroutines.launch

data class TerminalLine(val text: String, val isCommand: Boolean = false, val isError: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalScreen(
    project: PythonProject?,
    terminalEngine: TerminalEngine,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var commandInput by remember { mutableStateOf("") }
    var history by remember {
        mutableStateOf(
            listOf(
                TerminalLine("PyMobile IDE Interactive Shell (Android Native Engine)", false),
                TerminalLine("Type 'help' for commands or 'python <expr>' to evaluate.", false)
            )
        )
    }
    val listState = rememberLazyListState()

    fun runCommand(cmd: String) {
        if (cmd.isBlank()) return
        val currentCmd = cmd.trim()
        commandInput = ""
        history = history + TerminalLine("$ $currentCmd", isCommand = true)

        coroutineScope.launch {
            val output = terminalEngine.executeCommand(project, currentCmd)
            if (output == "__CLEAR__") {
                history = emptyList()
            } else if (output.isNotEmpty()) {
                history = history + TerminalLine(output, isCommand = false, isError = output.startsWith("Error"))
            }
            listState.animateScrollToItem((history.size - 1).coerceAtLeast(0))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Terminal - ${project?.name ?: "Global"}", fontWeight = FontWeight.Bold, color = IdeTextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IdeTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { history = emptyList() }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Clear", tint = IdeTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IdeSurface)
            )
        },
        containerColor = Color.Black
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp)
        ) {
            // Output console
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(history) { line ->
                    Text(
                        text = line.text,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = when {
                            line.isError -> IdeRed
                            line.isCommand -> IdeKeyword
                            else -> IdeGreen
                        },
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            // Quick Shell Commands Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("help", "ls", "pip list", "pwd", "clear").forEach { cmd ->
                    Surface(
                        color = IdeSurfaceVariant,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(2.dp)
                    ) {
                        TextButton(
                            onClick = { runCommand(cmd) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(cmd, fontSize = 11.sp, color = IdeTextPrimary, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IdeSurface, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("$", fontFamily = FontFamily.Monospace, color = IdeKeyword, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                TextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = IdeTextPrimary,
                        unfocusedTextColor = IdeTextPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    singleLine = true,
                    placeholder = { Text("Enter command or Python code...", fontSize = 12.sp, color = IdeTextSecondary) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { runCommand(commandInput) })
                )
                IconButton(onClick = { runCommand(commandInput) }) {
                    Icon(Icons.Default.Send, contentDescription = "Run", tint = IdeAccentLight)
                }
            }
        }
    }
}
