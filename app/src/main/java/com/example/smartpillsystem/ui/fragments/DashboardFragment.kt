package com.example.smartpillsystem.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.adapter.TodayReminderAdapter
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.data.model.TodayReminder
import com.example.smartpillsystem.ui.databinding.FragmentDashboardBinding
import com.example.smartpillsystem.ui.fragments.AddMedicationActivity
import com.example.smartpillsystem.ui.utils.AlarmHelper
import com.example.smartpillsystem.ui.utils.SessionManager
import org.json.JSONArray
import org.json.JSONObject

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val reminders = mutableListOf<TodayReminder>()
    private lateinit var adapter: TodayReminderAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TodayReminderAdapter(reminders) { reminder, status ->
            updateReminderStatus(reminder, status)
        }

        binding.recyclerReminders.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerReminders.adapter = adapter

        binding.fabAddReminder.setOnClickListener {
            startActivity(Intent(requireContext(), AddMedicationActivity::class.java))
        }

        loadTodayReminders()
    }

    private fun loadTodayReminders() {
        val userId = SessionManager(requireContext()).getUserId()
        if (userId == -1) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val url = "${ApiRoutes.GET_TODAY_REMINDERS}?user_id=$userId"
        Log.d("DashboardFragment", "Fetching reminders from: $url")

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (!json.optBoolean("success")) {
                        reminders.clear()
                        adapter.updateReminders(reminders)
                        Toast.makeText(requireContext(), "No reminders found", Toast.LENGTH_SHORT).show()
                        return@StringRequest
                    }

                    val array: JSONArray = json.getJSONArray("reminders")
                    reminders.clear()

                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        reminders.add(
                            TodayReminder(
                                reminderId = obj.getInt("reminder_id"),
                                medicationName = obj.getString("med_name"),
                                reminderTime = obj.getString("reminder_time"),
                                patientName = obj.getString("patient_name"),
                                status = obj.optString("status", "pending")
                            )
                        )

                        AlarmHelper.scheduleReminder(
                            requireContext(),
                            i + 1,
                            obj.getString("med_name"),
                            obj.getString("reminder_time")
                        )
                    }

                    adapter.updateReminders(reminders)

                } catch (e: Exception) {
                    Log.e("DashboardFragment", "Parse error: ${e.message}")
                    Toast.makeText(requireContext(), "Parse error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(requireContext(), "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        ApiClient.addToRequestQueue(requireContext(), request)
    }

    private fun updateReminderStatus(reminder: TodayReminder, status: String) {
        val url = "${ApiRoutes.UPDATE_REMINDER_STATUS}?reminder_id=${reminder.reminderId}&status=$status"
        Log.d("DashboardFragment", "Updating reminder: $url")

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->
                val json = JSONObject(response)
                if (json.optBoolean("success")) {
                    Toast.makeText(requireContext(), "${reminder.medicationName} marked as $status", Toast.LENGTH_SHORT).show()
                    loadTodayReminders()
                } else {
                    Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(requireContext(), "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }

    override fun onResume() {
        super.onResume()
        loadTodayReminders()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
