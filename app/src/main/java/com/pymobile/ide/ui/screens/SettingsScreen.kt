package com.pymobile.ide.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pymobile.ide.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Runtime Config", fontWeight = FontWeight.Bold, color = IdeTextPrimary) },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Battery Optimization Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BatteryAlert, contentDescription = null, tint = IdeYellow)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Battery Optimization", fontWeight = FontWeight.Bold, color = IdeTextPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "To prevent Android OEM killers from terminating long-running Telegram bots or web servers in background, disable battery optimization for PyMobile IDE.",
                        fontSize = 12.sp,
                        color = IdeTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = IdeSurfaceVariant),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Open Battery Settings", fontSize = 12.sp)
                    }
                }
            }

            // Runtime details
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = IdeKeyword)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Engine Architecture", fontWeight = FontWeight.Bold, color = IdeTextPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Embedded Python: Chaquopy 3.11/3.12 Engine", fontSize = 12.sp, color = IdeTextSecondary)
                    Text("• Native ABIs: arm64-v8a, x86_64, armeabi-v7a", fontSize = 12.sp, color = IdeTextSecondary)
                    Text("• Process Model: Native Android Process & Foreground Service", fontSize = 12.sp, color = IdeTextSecondary)
                    Text("• Git Integration: Pure Java JGit v6.9 engine", fontSize = 12.sp, color = IdeTextSecondary)
                    Text("• Storage: Private app sandbox (/data/user/0/com.pymobile.ide)", fontSize = 12.sp, color = IdeTextSecondary)
                }
            }

            // Security statement
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = IdeSurface),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = IdeGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Security & Privacy", fontWeight = FontWeight.Bold, color = IdeTextPrimary)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "All execution occurs 100% locally on your smartphone CPU & RAM. No code or environment keys are uploaded to external servers.",
                        fontSize = 12.sp,
                        color = IdeTextSecondary
                    )
                }
            }
        }
    }
}
