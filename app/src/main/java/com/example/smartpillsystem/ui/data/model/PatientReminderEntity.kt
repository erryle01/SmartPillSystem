package com.example.smartpillsystem.ui.data.model

data class PatientReminderEntity(
    val reminderId: Int,
    val medName: String,
    val dosage: String,
    val unit: String,
    val reminderTime: String,
    val reminderDate: String,
    val status: String,
    val notes: String?
)

