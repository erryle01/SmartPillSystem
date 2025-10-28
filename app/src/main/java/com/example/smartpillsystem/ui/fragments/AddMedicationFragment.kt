package com.example.smartpillsystem.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.DefaultRetryPolicy
import com.android.volley.toolbox.StringRequest
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.data.model.MedicationDraft
import com.example.smartpillsystem.ui.data.model.PatientDraft
import com.example.smartpillsystem.ui.databinding.FragmentAddMedicationBinding
import com.example.smartpillsystem.ui.utils.SessionManager
import com.example.smartpillsystem.ui.main.AddPatientProgressActivity
import org.json.JSONObject

class AddMedicationActivity : AppCompatActivity() {

    private lateinit var binding: FragmentAddMedicationBinding
    private var currentStep = 1
    private val totalSteps = 5
    private var currentStepView: View? = null
    private lateinit var session: SessionManager
    private var selectedPatientId: Int? = null
    private val draft = MedicationDraft(patientId = -1)
    private var isSubmitting = false
    private val patients = mutableListOf<PatientDraft>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentAddMedicationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        binding.btnClose.setOnClickListener {
            clearSelectedPatient()
            clearDraft()
            getSharedPreferences("med_draft", MODE_PRIVATE).edit().clear().apply() // clear saved prefs
            finish()
        }

        binding.btnAddProfile.setOnClickListener {
            startActivity(Intent(this, AddPatientProgressActivity::class.java))
        }
        binding.btnNext.setOnClickListener {
            // Make sure a patient is selected before proceeding from step 2
            if (currentStep == 2 && (selectedPatientId == null || selectedPatientId == -1)) {
                Toast.makeText(this, "Please select a patient first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!validateStep()) {
                Toast.makeText(this, "Please complete all required fields before continuing.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveStepInputs()

            if (currentStep < totalSteps) {
                currentStep++
                showStep(currentStep)
            } else {
                submitMedication()
            }
        }


        binding.btnBack.setOnClickListener { handleBack() }
        binding.btnContinue.setOnClickListener { handleContinue() }

        loadDraftLocally()
        loadPatients()
        setupPatientRecycler(binding.recyclerProfiles)
        binding.btnContinue.isEnabled = selectedPatientId != null


        // Hide steps initially
        binding.stepContainer.visibility = View.GONE
        binding.navButtons.visibility = View.GONE
    }

    private fun clearSelectedPatient() {
        selectedPatientId = null
        draft.patientId = -1

        // Clear visual selection in RecyclerView if visible
        (binding.recyclerProfiles.adapter as? PatientAdapter)?.let { adapter ->
            adapter.clearSelection()
        }

        // Disable Continue button again
        binding.btnContinue.isEnabled = false
        binding.btnContinue.text = "Continue"
    }


    private fun handleBack() {
        if (currentStep > 2) {
            saveStepInputs()
            currentStep--
            showStep(currentStep)
        } else if (currentStep == 2) {
            binding.stepContainer.visibility = View.GONE
            binding.navButtons.visibility = View.GONE
            binding.btnContinue.visibility = View.VISIBLE // show Continue again

            binding.recyclerProfiles.visibility = View.VISIBLE
            binding.btnAddProfile.visibility = View.VISIBLE

            currentStep = 1
            binding.btnContinue.isEnabled = false
            binding.btnContinue.text = "Continue"
        }
    }


    private fun handleContinue() {
        if (currentStep == 1) {
            if (selectedPatientId == null) {
                Toast.makeText(this, "Please select a patient", Toast.LENGTH_SHORT).show()
                return
            }

            // Hide patient list and show step container
            binding.recyclerProfiles.visibility = View.GONE
            binding.btnAddProfile.visibility = View.GONE

            binding.stepContainer.visibility = View.VISIBLE
            binding.navButtons.visibility = View.VISIBLE
            binding.btnContinue.visibility = View.GONE // hide Continue when in step 2

            currentStep = 2
            showStep(currentStep)
        }
    }


    private fun showStep(step: Int) {
        binding.stepContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)
        currentStepView = when (step) {
            2 -> inflater.inflate(R.layout.step_medication_detail, binding.stepContainer, false)
            3 -> inflater.inflate(R.layout.step_frequency, binding.stepContainer, false)
            4 -> inflater.inflate(R.layout.step_reminder, binding.stepContainer, false)
            5 -> inflater.inflate(R.layout.step_inventory, binding.stepContainer, false)
            else -> null
        }

        currentStepView?.let { v ->
            binding.stepContainer.addView(v)
            setupStepUI(v, step)
            prefillStepInputs(v, step)

            // ✅ Add this block for dropdown setup when on step 2
            if (step == 2) {
                val unitDropdown = v.findViewById<AutoCompleteTextView>(R.id.dropdownUnit)
                val units = listOf(
                    // Solid forms
                    "tablet",
                    "capsule",
                    "caplet",
                    "pill",
                    "lozenge",
                    "chewable tablet",
                    "dispersible tablet",
                    "sublingual tablet",
                    "suppository",

                    // Liquid forms
                    "ml",
                    "liter",
                    "drop",
                    "teaspoon (tsp)",
                    "tablespoon (tbsp)",
                    "ampoule",
                    "vial",
                    "syrup",
                    "solution",
                    "suspension",

                    // Inhalation / Nasal
                    "puff",
                    "spray",
                    "inhalation",
                    "nebulizer dose",

                    // Topical forms
                    "cream",
                    "ointment",
                    "gel",
                    "patch",
                    "application",

                    // Injection / Parenteral
                    "injection",
                    "dose",
                    "unit",
                    "IU (International Unit)",
                    "mg",
                    "mcg",
                    "g",

                    // Miscellaneous
                    "sachet",
                    "dropper",
                    "cartridge",
                    "pen",
                    "strip",
                    "bottle"
                )
                val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, units)
                unitDropdown.setAdapter(adapter)
            }
        }

        binding.tvStep.text = "Step $step of $totalSteps"
        binding.btnContinue.text = if (step < totalSteps) "Next" else "Submit"
    }

    private fun setupStepUI(v: View, step: Int) {
        when (step) {
            3 -> setupFrequencySpinner(v)
            4 -> setupDateTimePickers(v)
        }
    }

    private fun loadPatients() {
        val userId = session.getUserId()
        val url = "${ApiRoutes.GET_PATIENTS}?user_id=$userId"

        val request = object : StringRequest(
            Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONObject(response).getJSONArray("patients")
                    patients.clear()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        patients.add(
                            PatientDraft(
                                patientId = obj.getInt("patient_id"),
                                firstName = obj.getString("first_name"),
                                lastName = obj.getString("last_name")
                            )
                        )
                    }
                    binding.recyclerProfiles.adapter?.notifyDataSetChanged()
                } catch (e: Exception) {
                    Toast.makeText(this, "Failed to parse patients", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {}
        ApiClient.addToRequestQueue(this, request)
    }

    private fun setupPatientRecycler(recycler: RecyclerView) {
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = PatientAdapter(patients) { patientId ->
            selectedPatientId = patientId
            draft.patientId = patientId
            binding.btnContinue.isEnabled = true
            binding.btnContinue.text = "Next"
        }
    }

    private fun setupFrequencySpinner(v: View) {
        val spinner = v.findViewById<Spinner>(R.id.spinnerFrequency)
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Once daily", "Twice daily", "Three times daily", "As needed")
        )
    }

    private fun setupDateTimePickers(v: View) {
        val startDate = v.findViewById<EditText>(R.id.inputStartDate)
        val reminderTime = v.findViewById<EditText>(R.id.inputReminderTime)

        startDate.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            android.app.DatePickerDialog(
                this, { _, y, m, d ->
                    startDate.setText(String.format("%04d-%02d-%02d", y, m + 1, d))
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            ).show()
        }

        reminderTime.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            android.app.TimePickerDialog(
                this, { _, h, m ->
                    reminderTime.setText(String.format("%02d:%02d:00", h, m))
                },
                cal.get(java.util.Calendar.HOUR_OF_DAY),
                cal.get(java.util.Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun saveStepInputs() {
        val v = currentStepView ?: return
        when (currentStep) {
            2 -> {
                draft.medName = v.findViewById<EditText>(R.id.inputMedicationName).text.toString().trim()
                draft.unit = v.findViewById<EditText>(R.id.dropdownUnit).text.toString().trim()
            }
            3 -> draft.frequency = v.findViewById<Spinner>(R.id.spinnerFrequency).selectedItem.toString()
            4 -> {
                draft.startDate = v.findViewById<EditText>(R.id.inputStartDate).text.toString().trim()
                draft.reminderTime = v.findViewById<EditText>(R.id.inputReminderTime).text.toString().trim()
                draft.dosage = v.findViewById<EditText>(R.id.inputDosage).text.toString().trim()
            }
            5 -> {
                draft.currentStock = v.findViewById<EditText>(R.id.inputCurrentStock).text.toString().toIntOrNull() ?: 0
                draft.threshold = v.findViewById<EditText>(R.id.inputThreshold).text.toString().toIntOrNull() ?: 0
            }
        }
        saveDraftLocally()
    }

    private fun prefillStepInputs(v: View, step: Int) {
        when (step) {
            2 -> {
                v.findViewById<EditText>(R.id.inputMedicationName).setText(draft.medName)
                v.findViewById<EditText>(R.id.dropdownUnit).setText(draft.unit)
            }
            3 -> {
                val spinner = v.findViewById<Spinner>(R.id.spinnerFrequency)
                val pos = (spinner.adapter as ArrayAdapter<String>).getPosition(draft.frequency)
                if (pos >= 0) spinner.setSelection(pos)
            }
            4 -> {
                v.findViewById<EditText>(R.id.inputStartDate).setText(draft.startDate)
                v.findViewById<EditText>(R.id.inputReminderTime).setText(draft.reminderTime)
                v.findViewById<EditText>(R.id.inputDosage).setText(draft.dosage)
            }
            5 -> {
                v.findViewById<EditText>(R.id.inputCurrentStock).setText(draft.currentStock.toString())
                v.findViewById<EditText>(R.id.inputThreshold).setText(draft.threshold.toString())
            }
        }
    }

    private fun validateStep(): Boolean {
        val v = currentStepView ?: return false
        return when (currentStep) {
            2 -> {
                val name = v.findViewById<EditText>(R.id.inputMedicationName).text.toString().trim()
                val unit = v.findViewById<EditText>(R.id.dropdownUnit).text.toString().trim()
                if (name.isEmpty() || unit.isEmpty()) {
                    Toast.makeText(this, "Enter medication name and unit", Toast.LENGTH_SHORT).show()
                    false
                } else true
            }
            else -> true
        }
    }

    private fun submitMedication() {
        if (isSubmitting) return
        isSubmitting = true
        saveStepInputs()

        val patientId = draft.patientId ?: run {
            Toast.makeText(this, "No patient selected", Toast.LENGTH_SHORT).show()
            isSubmitting = false
            return
        }

        val url = ApiRoutes.ADD_MEDICATION
        val params = hashMapOf(
            "patient_id" to patientId.toString(),
            "med_name" to draft.medName,
            "unit" to draft.unit,
            "dosage" to draft.dosage,
            "frequency" to draft.frequency,
            "start_date" to draft.startDate,
            "reminder_time" to draft.reminderTime,
            "current_stock" to draft.currentStock.toString(),
            "threshold" to draft.threshold.toString()
        )

        val request = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    Log.d("AddMedication", "✅ Server response: $response")

                    val json = JSONObject(response)
                    if (json.optBoolean("success", false)) {
                        Toast.makeText(this, "Medication added successfully!", Toast.LENGTH_SHORT).show()

                        // Clear all saved data
                        clearDraft()
                        getSharedPreferences("med_draft", MODE_PRIVATE).edit().clear().apply()
                        selectedPatientId = null
                        draft.patientId = -1

                        // Reset UI
                        binding.recyclerProfiles.visibility = View.VISIBLE
                        binding.btnAddProfile.visibility = View.VISIBLE
                        binding.stepContainer.visibility = View.GONE
                        binding.navButtons.visibility = View.GONE
                        binding.btnContinue.visibility = View.VISIBLE
                        binding.btnContinue.isEnabled = false

                        currentStep = 1

                        finish() // Optional: remove if you want to stay on the screen
                    } else {
                        val msg = json.optString("message", "Error adding medication")
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                        Log.e("AddMedication", "❌ Server returned error: $msg")
                    }
                } catch (e: Exception) {
                    Log.e("AddMedication", "❌ Invalid server response: ${e.message}")
                    Toast.makeText(this, "Invalid server response", Toast.LENGTH_LONG).show()
                } finally {
                    isSubmitting = false
                }
            },
            { error ->
                val errMsg = error.networkResponse?.data?.let { String(it) } ?: error.message
                Log.e("AddMedication", "❌ Network error: $errMsg")
                Toast.makeText(this, "Network error: $errMsg", Toast.LENGTH_LONG).show()
                isSubmitting = false
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                Log.d("AddMedication", "📤 Request params: ${params.entries.joinToString { "${it.key}=${it.value}" }}")
                return params
            }
        }


        request.retryPolicy = DefaultRetryPolicy(
            10000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )

        ApiClient.addToRequestQueue(this, request)
    }

    private fun saveDraftLocally() {
        val prefs = getSharedPreferences("med_draft", MODE_PRIVATE)
        with(prefs.edit()) {
            putInt("patientId", draft.patientId ?: -1)
            putString("medName", draft.medName)
            putString("unit", draft.unit)
            putString("frequency", draft.frequency)
            putString("startDate", draft.startDate)
            putString("reminderTime", draft.reminderTime)
            putString("dosage", draft.dosage)
            putInt("currentStock", draft.currentStock)
            putInt("threshold", draft.threshold)
            apply()
        }
    }

    private fun loadDraftLocally() {
        val prefs = getSharedPreferences("med_draft", MODE_PRIVATE)
        draft.patientId = prefs.getInt("patientId", -1).takeIf { it != -1 }
        draft.medName = prefs.getString("medName", "") ?: ""
        draft.unit = prefs.getString("unit", "") ?: ""
        draft.frequency = prefs.getString("frequency", "") ?: ""
        draft.startDate = prefs.getString("startDate", "") ?: ""
        draft.reminderTime = prefs.getString("reminderTime", "") ?: ""
        draft.dosage = prefs.getString("dosage", "") ?: ""
        draft.currentStock = prefs.getInt("currentStock", 0)
        draft.threshold = prefs.getInt("threshold", 0)
        selectedPatientId = draft.patientId
    }

    private fun clearDraft() {
        getSharedPreferences("med_draft", MODE_PRIVATE).edit().clear().apply()
    }

    class PatientAdapter(
        private val patients: List<PatientDraft>,
        private val onSelect: (Int) -> Unit
    ) : RecyclerView.Adapter<PatientAdapter.PatientVH>() {

        private var selectedId: Int? = null

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): PatientVH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_patient_card, parent, false)
            return PatientVH(view)
        }

        override fun getItemCount() = patients.size

        override fun onBindViewHolder(holder: PatientVH, position: Int) {
            val patient = patients[position]
            holder.name.text = "${patient.firstName} ${patient.lastName}"
            holder.check.visibility = if (patient.patientId == selectedId) View.VISIBLE else View.GONE

            holder.itemView.setOnClickListener {
                selectedId = patient.patientId
                selectedId?.let { onSelect(it) }
                notifyDataSetChanged()
            }
        }

        fun clearSelection() {
            selectedId = null
            notifyDataSetChanged()
        }

        class PatientVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val name: TextView = itemView.findViewById(R.id.txtProfileName)
            val check: ImageView = itemView.findViewById(R.id.imgCheck)
        }
    }

}
