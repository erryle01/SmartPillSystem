package com.example.smartpillsystem.ui.fragments

import android.content.Intent
import android.os.Bundle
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup RecyclerView
        binding.recyclerProgress.layoutManager = LinearLayoutManager(requireContext())
        progressAdapter = ProgressAdapter(listOf())
        binding.recyclerProgress.adapter = progressAdapter

        loadPatients()

        // Add reminder button
        binding.fabAddReminder.setOnClickListener {
            startActivity(Intent(requireContext(), AddMedicationActivity::class.java))
        }

        // Calendar: filter progress by selected day
        binding.calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
            filterProgressByDate(dateFormat.format(selectedDate.time))
        }

        // Hide calendar initially
        binding.calendarView.visibility = View.GONE
    }

    private fun loadPatients() {
        val sessionManager = SessionManager(requireContext())
        val userId = sessionManager.getUserId()

        val url = "${ApiRoutes.GET_PATIENTS}?user_id=$userId"
        val request = StringRequest(Request.Method.GET, url,
            { response ->
                if (!isAdded || _binding == null) return@StringRequest // Guard UI updates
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
                            patientList.add(PatientItem(patientId, name))
                            names.add(name)
                        }

                        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
                        binding.spinnerProfile.setAdapter(adapter)

                        // Handle patient selection
                        binding.spinnerProfile.setOnItemClickListener { _, _, position, _ ->
                            selectedPatientId = patientList[position].patientId
                            binding.calendarView.visibility = View.VISIBLE
                            loadProgress(selectedPatientId!!)
                        }
                    } else {
                        Toast.makeText(requireContext(), "No patients found", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Failed to parse patients", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                if (!isAdded || _binding == null) return@StringRequest // Guard UI updates
                error.printStackTrace()
                Toast.makeText(requireContext(), "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        ApiClient.addToRequestQueue(requireContext(), request)
    }

    private fun loadProgress(patientId: Int) {
        val url = "${ApiRoutes.GET_PROGRESS_BY_PATIENT}?patient_id=$patientId"
        val request = StringRequest(Request.Method.GET, url,
            { response ->
                if (!isAdded || _binding == null) return@StringRequest // Guard UI updates
                try {
                    val json = JSONObject(response)
                    if (json.getBoolean("success")) {
                        val array: JSONArray = json.getJSONArray("progress")
                        val items = mutableListOf<ProgressItem>()
                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            items.add(
                                ProgressItem(
                                    medName = obj.getString("med_name"),
                                    date = obj.getString("reminder_date"),
                                    status = obj.getString("status")
                                )
                            )
                        }
                        allProgressItems = items

                        // Default: show today's progress
                        val today = dateFormat.format(Date())
                        filterProgressByDate(today)
                    } else {
                        progressAdapter.updateData(listOf())
                        Toast.makeText(requireContext(), json.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(requireContext(), "Failed to parse progress", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                if (!isAdded || _binding == null) return@StringRequest // Guard UI updates
                error.printStackTrace()
                Toast.makeText(requireContext(), "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        )
        ApiClient.addToRequestQueue(requireContext(), request)
    }

    private fun filterProgressByDate(date: String) {
        if (!isAdded || _binding == null) return // Guard UI updates
        val filtered = allProgressItems.filter { it.date == date }
        progressAdapter.updateData(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

data class PatientItem(val patientId: Int, val name: String)
