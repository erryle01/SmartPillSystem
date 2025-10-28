package com.example.smartpillsystem.ui.data.model

data class TodayReminder(
    val reminderId: Int,
    val medicationName: String,
    val reminderTime: String,
    val patientName: String,
    var status: String = "pending" // 👈 added for icon tracking

)
