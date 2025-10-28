package com.example.smartpillsystem.ui.data.model
import java.util.Date

data class DayItem(
    val date: Date,
    val dayOfWeek: String,
    val dayOfMonth: String,
    val isSelected: Boolean = false
)