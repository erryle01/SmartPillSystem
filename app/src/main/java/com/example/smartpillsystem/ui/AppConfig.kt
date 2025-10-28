package com.example.smartpillsystem.ui

object AppConfig {

    // 🌐 API Configuration
    const val BASE_URL = "https://pillnotify.xyz/"
    const val API_TIMEOUT = 15000 // in milliseconds

    // 🔔 Notification Channels
    const val CHANNEL_ID = "pill_reminder_channel"
    const val CHANNEL_NAME = "Pill Reminders"
    const val CHANNEL_DESCRIPTION = "Reminders for scheduled medications"

    // ⏰ Alarm Defaults
    const val DEFAULT_ALARM_HOUR = 8
    const val DEFAULT_ALARM_MINUTE = 0


    // Profile image base path
    const val PROFILE_IMAGE_PATH = BASE_URL

    // 💾 Session Keys (for SharedPreferences)
    const val PREF_NAME = "SmartAppPrefs"
    const val KEY_IS_LOGGED_IN = "isLoggedIn"
    const val KEY_USER_EMAIL = "userEmail"
    const val KEY_TOKEN = "authToken"

    // 🧠 Environment
    const val DEBUG_MODE = true
}
