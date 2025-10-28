package com.example.smartpillsystem.ui.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import org.json.JSONObject

class EditReminderActivity : AppCompatActivity() {

    private lateinit var medName: TextView
    private lateinit var medDose: Button
    private lateinit var medNote: EditText
    private lateinit var statusDropdown: AutoCompleteTextView
    private lateinit var btnDelete: ImageButton
    private lateinit var btnClose: ImageButton
    private lateinit var btnSave: Button

    private var reminderId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_reminder)

        // 🧩 Initialize Views
        medName = findViewById(R.id.tvMedName)
        medDose = findViewById(R.id.btnDose)
        medNote = findViewById(R.id.inputMedNote)
        statusDropdown = findViewById(R.id.dropdownStatus)
        btnDelete = findViewById(R.id.btnDelete)
        btnClose = findViewById(R.id.btnClose)
        btnSave = findViewById(R.id.btnSave)

        // 🔹 Close (X) Button
        btnClose.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        // 🧠 Receive Data from Intent
        reminderId = intent.getIntExtra("reminder_id", -1)
        medName.text = intent.getStringExtra("med_name")
        medDose.text = intent.getStringExtra("dose")
        medNote.setText(intent.getStringExtra("note"))

        val currentStatus = intent.getStringExtra("status") ?: "pending"
        val statuses = listOf("pending", "done", "missed")
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, statuses)
        statusDropdown.setAdapter(adapter)
        statusDropdown.setText(currentStatus, false)

        // 🗑️ Delete
        btnDelete.setOnClickListener { deleteReminder(reminderId) }

        // 💾 Save
        btnSave.setOnClickListener {
            val updatedStatus = statusDropdown.text.toString()
            updateReminderStatus(reminderId, updatedStatus)
        }
    }

    private fun updateReminderStatus(reminderId: Int, status: String) {
        val url = "${ApiRoutes.UPDATE_REMINDER_STATUS}?reminder_id=$reminderId&status=$status"

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                val json = JSONObject(response)
                if (json.optBoolean("success")) {
                    Toast.makeText(this, "Updated successfully!", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK, Intent().putExtra("updated", true))
                    finish()
                } else {
                    Toast.makeText(this, "Update failed.", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        ApiClient.addToRequestQueue(this, request)
    }

    private fun deleteReminder(reminderId: Int) {
        val url = "${ApiRoutes.DELETE_REMINDER}?reminder_id=$reminderId"

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                val json = JSONObject(response)
                if (json.optBoolean("success")) {
                    Toast.makeText(this, "Deleted successfully!", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK, Intent().putExtra("deleted", true))
                    finish()
                } else {
                    Toast.makeText(this, "Delete failed.", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }
}
