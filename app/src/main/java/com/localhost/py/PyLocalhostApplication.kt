package com.localhost.py

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.localhost.py.runtime.PythonRuntimeManager
import com.localhost.py.storage.ProjectStorageManager

class PyLocalhostApplication : Application() {

    companion object {
        const val CHANNEL_ID = "localhost_py_process_channel"
        lateinit var instance: PyLocalhostApplication
            private set
    }

    lateinit var storageManager: ProjectStorageManager
        private set

    lateinit var runtimeManager: PythonRuntimeManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        storageManager = ProjectStorageManager(this)
        runtimeManager = PythonRuntimeManager(this)

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
