package com.example.smartpillsystem.ui.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.data.model.PatientDraft
import com.example.smartpillsystem.ui.databinding.ActivityAddPatientProgressBinding
import com.example.smartpillsystem.ui.utils.SessionManager
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class AddPatientProgressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPatientProgressBinding
    private var currentStep = 1
    private val totalSteps = 3
    private var currentStepView: View? = null
    private val draft = PatientDraft()
    private lateinit var session: SessionManager

    private val TAG = "AddPatientProgress"
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPatientProgressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        Log.d(TAG, "Activity created")

        binding.btnClose.setOnClickListener {
            Log.d(TAG, "Close button clicked")
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        binding.btnBack.setOnClickListener {
            Log.d(TAG, "Back button clicked at step $currentStep")
            saveStepInputs()
            if (currentStep > 1) {
                currentStep--
                showStep(currentStep)
            }
        }

        binding.btnNext.setOnClickListener {
            Log.d(TAG, "Next button clicked at step $currentStep")
            if (!validateCurrentStep()) {
                Log.d(TAG, "Step $currentStep validation failed")
                return@setOnClickListener
            }
            saveStepInputs()
            if (currentStep < totalSteps) {
                currentStep++
                showStep(currentStep)
            } else {
                Log.d(TAG, "All steps completed, submitting patient data")
                submitPatient()
            }
        }

        showStep(currentStep)
    }

    // -------------------------------
    // STEP HANDLING
    // -------------------------------
    private fun showStep(step: Int) {
        Log.d(TAG, "Displaying step $step")
        binding.stepContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        currentStepView = when (step) {
            1 -> inflater.inflate(R.layout.step1_basic, binding.stepContainer, false)
            2 -> inflater.inflate(R.layout.step2_address, binding.stepContainer, false)
            3 -> inflater.inflate(R.layout.step3_emergency, binding.stepContainer, false)
            else -> inflater.inflate(R.layout.step1_basic, binding.stepContainer, false)
        }

        currentStepView?.let { v ->
            binding.stepContainer.addView(v)
            setupStepUI(v, step)
        }

        binding.tvStep.text = "Step $step of $totalSteps"
        binding.btnBack.visibility = if (step == 1) View.GONE else View.VISIBLE
        binding.btnNext.text = if (step == totalSteps) "Save (Optional)" else "Next"
        binding.tvStatus.visibility = View.GONE
    }

    private fun setupStepUI(v: View, step: Int) {
        Log.d(TAG, "Setting up UI for step $step")
        prefillStepInputs(step)

        if (step == 1) {
            val dobInput = v.findViewById<EditText>(R.id.inputDateOfBirth)
            dobInput?.setOnClickListener {
                Log.d(TAG, "Opening date picker for DOB")
                val picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Select Date of Birth")
                    .build()
                picker.show(supportFragmentManager, "dob_picker")
                picker.addOnPositiveButtonClickListener { selection ->
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val date = sdf.format(Date(selection))
                    dobInput.setText(date)
                    Log.d(TAG, "DOB selected: $date")
                }
            }

            val genderField = v.findViewById<MaterialAutoCompleteTextView>(R.id.inputGenderIdentity)
            genderField?.setSimpleItems(
                arrayOf("Male", "Female", "Non-binary", "Prefer not to say")
            )
        }
    }

    private fun prefillStepInputs(step: Int) {
        Log.d(TAG, "Prefilling step $step inputs")
        val v = currentStepView ?: return
        fun setText(id: Int, value: String) {
            v.findViewById<EditText>(id)?.setText(value)
        }

        when (step) {
            1 -> {
                setText(R.id.inputFirstName, draft.firstName)
                setText(R.id.inputLastName, draft.lastName)
                setText(R.id.inputDateOfBirth, draft.dateOfBirth)
                setText(R.id.inputAge, draft.age)
            }

            2 -> {
                setText(R.id.inputGenderIdentity, draft.genderIdentity)
                setText(R.id.inputAddressResidential, draft.addressResidential)
                setText(R.id.inputAddressMailing, draft.addressMailing)
                setText(R.id.inputPhoneNumber, draft.phoneNumber)
                setText(R.id.inputEmail, draft.email)
            }

            3 -> {
                setText(R.id.inputEmergencyName, draft.emergencyName)
                setText(R.id.inputEmergencyRelationship, draft.emergencyRelationship)
                setText(R.id.inputEmergencyPhone, draft.emergencyPhone)
            }
        }
    }

    // -------------------------------
    // SAVE / VALIDATE INPUT
    // -------------------------------
    private fun saveStepInputs() {
        val v = currentStepView ?: return
        fun getText(id: Int) = v.findViewById<EditText>(id)?.text?.toString()?.trim() ?: ""
        Log.d(TAG, "Saving inputs for step $currentStep")

        when (currentStep) {
            1 -> {
                draft.firstName = getText(R.id.inputFirstName)
                draft.lastName = getText(R.id.inputLastName)
                draft.dateOfBirth = getText(R.id.inputDateOfBirth)
                draft.age = getText(R.id.inputAge)
                draft.genderIdentity = getText(R.id.inputGenderIdentity)
            }

            2 -> {
                draft.addressResidential = getText(R.id.inputAddressResidential)
                draft.addressMailing = getText(R.id.inputAddressMailing)
                draft.phoneNumber = getText(R.id.inputPhoneNumber)
                draft.email = getText(R.id.inputEmail)
            }

            3 -> {
                draft.emergencyName = getText(R.id.inputEmergencyName)
                draft.emergencyRelationship = getText(R.id.inputEmergencyRelationship)
                draft.emergencyPhone = getText(R.id.inputEmergencyPhone)
            }
        }
    }

    private fun validateCurrentStep(): Boolean {
        val v = currentStepView ?: return false
        fun notEmpty(id: Int): Boolean {
            val s = v.findViewById<EditText>(id)?.text?.toString()?.trim() ?: ""
            return s.isNotEmpty()
        }

        Log.d(TAG, "Validating step $currentStep")
        return when (currentStep) {
            1 -> {
                val valid = notEmpty(R.id.inputFirstName) &&
                        notEmpty(R.id.inputLastName) &&
                        notEmpty(R.id.inputDateOfBirth)
                if (!valid) Toast.makeText(this, "Please fill First Name, Last Name, and Date of Birth", Toast.LENGTH_SHORT).show()
                valid
            }

            2 -> {
                val valid = notEmpty(R.id.inputAddressResidential) && notEmpty(R.id.inputPhoneNumber)
                if (!valid) Toast.makeText(this, "Please fill Residential Address and Phone Number", Toast.LENGTH_SHORT).show()
                valid
            }

            3 -> true
            else -> true
        }
    }

    // -------------------------------
    // SUBMIT TO SERVER
    // -------------------------------
    private fun submitPatient() {
        if (isSubmitting) {
            Log.d(TAG, "Submission already in progress, ignoring duplicate request")
            return
        }

        saveStepInputs()
        val userId = session.getUserId()

        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        isSubmitting = true
        binding.tvStatus.text = "Saving..."
        binding.tvStatus.visibility = View.VISIBLE
        binding.btnNext.isEnabled = false
        binding.btnBack.isEnabled = false

        val url = ApiRoutes.ADD_PATIENT
        Log.d(TAG, "API URL: $url")

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                isSubmitting = false
                Log.d(TAG, "Response received: $response")
                try {
                    val json = JSONObject(response)
                    val success = json.optBoolean("success", false)
                    val message = json.optString("message", "No message")

                    if (success) {
                        val token = json.optString("token", UUID.randomUUID().toString())
                        Log.d(TAG, "Patient saved successfully with token: $token")
                        val result = Intent().apply {
                            putExtra("patient_token", token)
                            putExtra("patient_first_name", draft.firstName)
                            putExtra("patient_last_name", draft.lastName)
                        }
                        setResult(Activity.RESULT_OK, result)
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        showError(message)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "JSON parsing error: ${e.message}")
                    showError("Invalid server response")
                }
            },
            { error ->
                isSubmitting = false
                Log.e(TAG, "Network error: ${error.message}")
                showError("Network error: ${error.message ?: "unknown"}")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString(),
                    "first_name" to draft.firstName,
                    "last_name" to draft.lastName,
                    "age" to draft.age,
                    "date_of_birth" to draft.dateOfBirth,
                    "gender_identity" to draft.genderIdentity,
                    "address_residential" to draft.addressResidential,
                    "address_mailing" to draft.addressMailing,
                    "phone_number" to draft.phoneNumber,
                    "email" to draft.email,
                    "emergency_contact_name" to draft.emergencyName,
                    "emergency_contact_relationship" to draft.emergencyRelationship,
                    "emergency_contact_phone" to draft.emergencyPhone
                )
            }
        }

        request.retryPolicy = DefaultRetryPolicy(
            10_000,
            DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
            DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        )
        ApiClient.addToRequestQueue(this, request)
    }


    private fun showError(message: String) {
        Log.e(TAG, "Error occurred: $message")
        binding.tvStatus.visibility = View.GONE
        binding.btnNext.isEnabled = true
        binding.btnBack.isEnabled = true
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
