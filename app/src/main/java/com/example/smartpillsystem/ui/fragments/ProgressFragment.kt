package com.example.smartpillsystem.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.example.smartpillsystem.ui.adapter.ProgressAdapter
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.data.model.ProgressItem
import com.example.smartpillsystem.ui.databinding.FragmentProgressBinding
import com.example.smartpillsystem.ui.utils.SessionManager
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    private var patientList = mutableListOf<PatientItem>()
    private var selectedPatientId: Int? = null
    private lateinit var progressAdapter: ProgressAdapter
    private var allProgressItems = listOf<ProgressItem>()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val TAG = "ProgressFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView: inflating layout")
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: setting up UI")

        // Setup RecyclerView
        binding.recyclerProgress.layoutManager = LinearLayoutManager(requireContext())
        progressAdapter = ProgressAdapter(listOf())
        binding.recyclerProgress.adapter = progressAdapter

        loadPatients()

        // Add reminder button
        binding.fabAddReminder.setOnClickListener {
            Log.d(TAG, "FAB clicked → launching AddMedicationActivity")
            startActivity(Intent(requireContext(), AddMedicationActivity::class.java))
        }

        // Calendar: filter progress by selected day
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
            val formatted = dateFormat.format(selectedDate.time)
            Log.d(TAG, "Calendar date selected: $formatted")
            filterProgressByDate(formatted)
        }

        binding.calendarView.visibility = View.GONE
    }

    private fun loadPatients() {
        val sessionManager = SessionManager(requireContext())
        val userId = sessionManager.getUserId()
        Log.d(TAG, "loadPatients: userId=$userId")

        val url = "${ApiRoutes.GET_PATIENTS}?user_id=$userId"
        Log.d(TAG, "loadPatients: Requesting → $url")

        val request = StringRequest(Request.Method.GET, url,
            { response ->
                Log.d(TAG, "loadPatients: Response → $response")
                if (!isAdded || _binding == null) return@StringRequest

                try {
                    val json = JSONObject(response)
                    if (json.getBoolean("success")) {
                        val array: JSONArray = json.getJSONArray("patients")
                        patientList.clear()
                        val names = mutableListOf<String>()
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            val patientId = obj.getInt("patient_id")
                            val name = "${obj.getString("first_name")} ${obj.getString("last_name")}"
                            Log.d(TAG, "Patient loaded: $patientId → $name")
                            patientList.add(PatientItem(patientId, name))
                            names.add(name)
                        }

                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
                        binding.spinnerProfile.setAdapter(adapter)

                        // Handle patient selection
                        binding.spinnerProfile.setOnItemClickListener { _, _, position, _ ->
                            selectedPatientId = patientList[position].patientId
                            Log.d(TAG, "Patient selected: ID=$selectedPatientId")
                            binding.calendarView.visibility = View.VISIBLE
                            loadProgress(selectedPatientId!!)
                        }
                    } else {
                        Log.w(TAG, "No patients found in response")
                        Toast.makeText(requireContext(), "No patients found", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse patients: ${e.message}", e)
                    Toast.makeText(requireContext(), "Failed to parse patients", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e(TAG, "Network error (patients): ${error.message}", error)
                if (!isAdded || _binding == null) return@StringRequest
                Toast.makeText(requireContext(), "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )

        ApiClient.addToRequestQueue(requireContext(), request)
    }

    private fun loadProgress(patientId: Int) {
        val url = "${ApiRoutes.GET_PROGRESS_BY_PATIENT}?patient_id=$patientId"
        Log.d(TAG, "loadProgress: Requesting → $url")

        val request = StringRequest(Request.Method.GET, url,
            { response ->
                Log.d(TAG, "loadProgress: Response → $response")
                if (!isAdded || _binding == null) return@StringRequest
                try {
                    val json = JSONObject(response)
                    if (json.getBoolean("success")) {
                        val array: JSONArray = json.getJSONArray("progress")
                        val items = mutableListOf<ProgressItem>()
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            val med = obj.getString("med_name")
                            val date = obj.getString("reminder_date")
                            val status = obj.getString("status")
                            Log.d(TAG, "Progress item → med:$med | date:$date | status:$status")
                            items.add(ProgressItem(medName = med, date = date, status = status))
                        }
                        allProgressItems = items

                        val today = dateFormat.format(Date())
                        Log.d(TAG, "Filtering today's progress → $today")
                        filterProgressByDate(today)
                    } else {
                        val msg = json.optString("message", "Unknown error")
                        Log.w(TAG, "Progress load failed: $msg")
                        progressAdapter.updateData(listOf())
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to parse progress: ${e.message}", e)
                    Toast.makeText(requireContext(), "Failed to parse progress", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e(TAG, "Network error (progress): ${error.message}", error)
                if (!isAdded || _binding == null) return@StringRequest
                Toast.makeText(requireContext(), "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        ApiClient.addToRequestQueue(requireContext(), request)
    }

    private fun filterProgressByDate(date: String) {
        if (!isAdded || _binding == null) return
        val filtered = allProgressItems.filter { it.date == date }
        Log.d(TAG, "Filtered progress for $date → ${filtered.size} items")
        progressAdapter.updateData(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: clearing binding")
        _binding = null
    }
}

data class PatientItem(val patientId: Int, val name: String)
