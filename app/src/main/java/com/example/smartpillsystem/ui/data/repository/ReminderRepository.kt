package com.example.smartpillsystem.ui.data.repository

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes.GET_PATIENT_REMINDER
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class ReminderRepository {

    /**
     * Fetch reminders for a specific date
     */
    suspend fun fetchRemindersByDate(
        patientId: Int,
        date: String,
        context: Context
    ): List<ReminderItem> = suspendCoroutine { continuation ->

        val url = "${GET_PATIENT_REMINDER}?patient_id=$patientId&date=$date"

        val request = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                try {
                    val reminders = parseReminders(response)
                    continuation.resume(reminders)
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }
            },
            { error ->
                continuation.resumeWithException(
                    Exception("Failed to fetch reminders: ${error.message}")
                )
            }
        )

        ApiClient.addToRequestQueue(context, request)
    }

    /**
     * Parse JSON response into reminder list
     */
    private fun parseReminders(response: JSONObject): List<ReminderItem> {
        val remindersList = mutableListOf<ReminderItem>()

        if (response.optBoolean("success", false)) {
            val dataArray = response.optJSONArray("data") ?: return remindersList

            for (i in 0 until dataArray.length()) {
                val reminderObj = dataArray.getJSONObject(i)
                remindersList.add(
                    ReminderItem(
                        reminderId = reminderObj.optInt("reminder_id"),
                        medName = reminderObj.optString("med_name", ""),
                        dosage = reminderObj.optString("dosage", ""),
                        unit = reminderObj.optString("unit", ""),
                        reminderTime = reminderObj.optString("reminder_time", ""),
                        reminderDate = reminderObj.optString("reminder_date", ""),
                        status = reminderObj.optString("status", ""),
                        notes = reminderObj.optString("notes", "")
                    )
                )
            }
        }

        return remindersList
    }
}

/**
 * Data class for reminders
 */
data class ReminderItem(
    val reminderId: Int,
    val medName: String,
    val dosage: String,
    val unit: String,
    val reminderTime: String,
    val reminderDate: String,
    val status: String,
    val notes: String
)
