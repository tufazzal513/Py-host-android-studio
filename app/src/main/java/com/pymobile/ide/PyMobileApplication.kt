package com.pymobile.ide

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.pymobile.ide.runtime.PythonRuntimeManager
import com.pymobile.ide.storage.ProjectStorageManager

class PyMobileApplication : Application() {

    companion object {
        const val CHANNEL_ID = "pymobile_process_channel"
        lateinit var instance: PyMobileApplication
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
