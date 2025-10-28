package com.example.smartpillsystem.ui.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val reminderId: Int,
    val medName: String,
    val dosage: String,
    val unit: String,
    val frequency: String,
    val date: String,
    val time: String,
    val status: String
)
