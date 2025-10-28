package com.example.smartpillsystem.ui

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley
import com.example.smartpillsystem.ui.utils.SessionManager
import com.google.android.material.color.DynamicColors

class MainApplication : Application() {

    companion object {
        lateinit var instance: MainApplication
            private set

        // ✅ Global access to Volley RequestQueue
        lateinit var requestQueue: RequestQueue
            private set
    }

    lateinit var sessionManager: SessionManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        // 🔔 Create notification channel (for reminders)
        createNotificationChannel()

        // 🌐 Initialize global network and session tools
        requestQueue = Volley.newRequestQueue(applicationContext)
        sessionManager = SessionManager(applicationContext)

        // 🎨 Apply Material You dynamic colors
        DynamicColors.applyToActivitiesIfAvailable(this)
    }

    /**
     * ✅ Create a notification channel for pill reminders and alerts
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                AppConfig.CHANNEL_ID,
                AppConfig.CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = AppConfig.CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }
}
