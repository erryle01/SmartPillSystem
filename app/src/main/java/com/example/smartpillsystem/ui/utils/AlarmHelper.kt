package com.example.smartpillsystem.ui.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.*

object AlarmHelper {

    /**
     * Schedule a reminder for a specific medication and time (HH:mm).
     */
    fun scheduleReminder(context: Context, reminderId: Int, medName: String, time: String) {
        try {
            val (hour, minute) = time.split(":").map { it.toInt() }

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DAY_OF_MONTH, 1) // move to next day if already past
                }
            }

            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = "com.example.smartpillsystem.ACTION_REMINDER"
                putExtra("reminder_id", reminderId)
                putExtra("med_name", medName)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminderId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

            // Use appropriate method based on Android version
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            calendar.timeInMillis,
                            pendingIntent
                        )
                    }
                }
                else -> {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            }

            println("✅ Reminder scheduled for $medName at ${calendar.time}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Cancel a scheduled reminder.
     */
    fun cancelReminder(context: Context, reminderId: Int) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.example.smartpillsystem.ACTION_REMINDER"
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            println("❌ Reminder $reminderId canceled")
        }
    }
}
