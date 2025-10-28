package com.example.smartpillsystem.ui.data.model

data class PatientDraft(
    var patientId: Int? = null,
    var firstName: String = "",
    var lastName: String = "",
    var dateOfBirth: String = "",
    var age: String = "",
    var genderIdentity: String = "",
    var addressResidential: String = "",
    var addressMailing: String = "",
    var phoneNumber: String = "",
    var email: String = "",
    var emergencyName: String = "",
    var emergencyRelationship: String = "",
    var emergencyPhone: String = ""
)
