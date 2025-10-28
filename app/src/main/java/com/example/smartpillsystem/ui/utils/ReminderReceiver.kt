package com.example.smartpillsystem.ui.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.AppConfig

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medName = intent.getStringExtra("med_name") ?: "Medication"
        val reminderId = intent.getIntExtra("reminder_id", 0)

        val notification = NotificationCompat.Builder(context, AppConfig.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_logo) // 🧠 use your own icon
            .setContentTitle("Medication Reminder")
            .setContentText("It’s time to take $medName.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(reminderId, notification)
        }
    }
}
