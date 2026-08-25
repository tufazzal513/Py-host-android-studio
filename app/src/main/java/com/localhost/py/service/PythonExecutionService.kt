package com.localhost.py.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.localhost.py.MainActivity
import com.localhost.py.PyLocalhostApplication
import com.localhost.py.R
import com.localhost.py.runtime.ProcessManager

class PythonExecutionService : Service() {

    companion object {
        const val NOTIFICATION_ID = 1001
        const val EXTRA_PROJECT_ID = "extra_project_id"
        const val EXTRA_PROJECT_NAME = "extra_project_name"
        const val EXTRA_ENTRY_POINT = "extra_entry_point"
        const val ACTION_STOP = "com.localhost.py.action.STOP"
    }

    private var currentProjectId: String? = null
    private var currentProjectName: String? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            val projectId = intent.getStringExtra(EXTRA_PROJECT_ID)
            if (projectId != null) {
                ProcessManager.stopProject(projectId)
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        currentProjectId = intent?.getStringExtra(EXTRA_PROJECT_ID)
        currentProjectName = intent?.getStringExtra(EXTRA_PROJECT_NAME) ?: "Python Process"

        val notification = buildNotification(currentProjectName ?: "Python Process")
        startForeground(NOTIFICATION_ID, notification)

        return START_STICKY
    }

    private fun buildNotification(projectName: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, PythonExecutionService::class.java).apply {
            action = ACTION_STOP
            putExtra(EXTRA_PROJECT_ID, currentProjectId)
        }
        val pendingStop = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, PyLocalhostApplication.CHANNEL_ID)
            .setContentTitle("$projectName 🟢")
            .setContentText("Python process running in background")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .setContentIntent(pendingOpen)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", pendingStop)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
