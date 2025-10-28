package com.example.smartpillsystem.ui.data.api

import com.example.smartpillsystem.ui.AppConfig

object ApiRoutes {

    // 🧩 Authentication
    const val LOGIN = AppConfig.BASE_URL + "endpoints/login.php"
    const val REGISTER = AppConfig.BASE_URL + "endpoints/register.php"

    // 💊 Reminders CRUD
    const val GET_REMINDERS = AppConfig.BASE_URL + "reminders"
    const val ADD_REMINDER = AppConfig.BASE_URL + "reminders/add"
    const val UPDATE_REMINDER = AppConfig.BASE_URL + "reminders/update"
    const val DELETE_REMINDER = AppConfig.BASE_URL + "reminders/delete"

    // 👤 User profile
    const val GET_USER_PROFILE = AppConfig.BASE_URL + "endpoints/get_profile.php"
    const val UPDATE_USER_PROFILE = AppConfig.BASE_URL + "endpoints/update_profile.php"

    // 🧍‍♂️ Patients
    const val ADD_PATIENT = AppConfig.BASE_URL + "endpoints/add_patient.php"
    const val GET_PATIENTS = AppConfig.BASE_URL + "endpoints/get_patients.php"

    // 💊 Medications
    const val ADD_MEDICATION = AppConfig.BASE_URL + "endpoints/medications.php"

    // 📅 Dashboard — get today's medications for all patients
    const val GET_TODAY_REMINDERS = AppConfig.BASE_URL + "endpoints/get_today_reminders.php"
    const val UPDATE_REMINDER_STATUS = AppConfig.BASE_URL + "endpoints/update_reminder_status.php"

    // 📈 Progress — new endpoints
    const val GET_PATIENTS_PROGRESS = AppConfig.BASE_URL + "endpoints/get_progress.php?"
    const val GET_PROGRESS_BY_PATIENT = AppConfig.BASE_URL + "endpoints/get_progress.php"

    const val GET_PATIENT_REMINDER = AppConfig.BASE_URL + "endpoints/patient_get_reminders.php"

    // 🩺 Patient Login
    const val PATIENT_LOGIN = AppConfig.BASE_URL + "endpoints/patient_login.php"

    // In ApiRoutes or a relevant helper object
    fun profileImageFullUrl(relativePath: String): String {
        return when {
            relativePath.isEmpty() -> ""  // no image
            relativePath.startsWith("http") -> relativePath  // already full URL
            else -> AppConfig.PROFILE_IMAGE_PATH.trimEnd('/') + "/" + relativePath.trimStart('/')
        }
    }

}
