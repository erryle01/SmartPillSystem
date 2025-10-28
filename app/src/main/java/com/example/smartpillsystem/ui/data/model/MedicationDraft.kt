package com.example.smartpillsystem.ui.data.model

data class MedicationDraft(
    var patientId: Int? = null,
    var medName: String = "",
    var unit: String = "",
    var frequency: String = "",
    var startDate: String = "",
    var reminderTime: String = "",
    var dosage: String = "",
    var currentStock: Int = 0,
    var threshold: Int = 0
)
