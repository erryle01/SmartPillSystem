package com.example.smartpillsystem.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.databinding.ActivityLoginBinding
import com.example.smartpillsystem.ui.main.MainActivity
import com.example.smartpillsystem.ui.main.PatientMainActivity
import com.example.smartpillsystem.ui.utils.SessionManager
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // ✅ Auto-redirect if already logged in
        if (sessionManager.isLoggedIn()) {
            val isPatient = sessionManager.isPatient()
            val intent = if (isPatient)
                Intent(this, PatientMainActivity::class.java)
            else
                Intent(this, MainActivity::class.java)

            startActivity(intent)
            finish()
            return
        }

        // 🔑 Admin login button
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            binding.errorText.visibility = View.GONE

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(username, password)
            }
        }

        // 🔹 Patient token login
        binding.btnPatientLogin.setOnClickListener {
            val token = binding.etPatientToken.text.toString().trim()
            binding.errorText.visibility = View.GONE

            if (token.isEmpty()) {
                Toast.makeText(this, "Please enter your patient token", Toast.LENGTH_SHORT).show()
            } else {
                loginPatientWithToken(token)
            }
        }

        // Forgot password
        binding.textForgotPassword.setOnClickListener {
            Toast.makeText(this, "Forgot password flow coming soon", Toast.LENGTH_SHORT).show()
        }

        // Register
        binding.textRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    // 🔹 ADMIN LOGIN API
    private fun loginUser(username: String, password: String) {
        val url = ApiRoutes.LOGIN
        val params = JSONObject().apply {
            put("username", username)
            put("password", password)
        }

        binding.btnLogin.isEnabled = false
        binding.errorText.visibility = View.GONE

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            params,
            { response ->
                binding.btnLogin.isEnabled = true
                handleLoginResponse(response)
            },
            { error ->
                binding.btnLogin.isEnabled = true
                binding.errorText.text = "Network error: ${error.message ?: "Unknown error"}"
                binding.errorText.visibility = View.VISIBLE
            }
        )

        ApiClient.addToRequestQueue(this, request)
    }

    // 🔹 HANDLE ADMIN LOGIN RESPONSE
    private fun handleLoginResponse(response: JSONObject) {
        val success = response.optBoolean("success", false)
        val message = response.optString("message", "")

        if (success) {
            val userObj = response.optJSONObject("user")
            if (userObj != null) {
                val userId = userObj.optInt("id", -1)
                val email = userObj.optString("email", "")
                val firstName = userObj.optString("first_name", "")
                val lastName = userObj.optString("last_name", "")
                val profileImage = userObj.optString("profile_image", "")

                if (userId != -1) {
                    sessionManager.saveLogin(userId, email, firstName, lastName, profileImage)
                    Toast.makeText(this, "Welcome $firstName $lastName", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, MainActivity::class.java)
                    intent.putExtra("isPatient", false)
                    startActivity(intent)
                    finish()
                } else {
                    binding.errorText.text = "Invalid user data from server"
                    binding.errorText.visibility = View.VISIBLE
                }
            } else {
                binding.errorText.text = "Malformed server response"
                binding.errorText.visibility = View.VISIBLE
            }
        } else {
            binding.errorText.text = message.ifEmpty { "Login failed. Please try again." }
            binding.errorText.visibility = View.VISIBLE
        }
    }

    // 🔹 PATIENT TOKEN LOGIN
    private fun loginPatientWithToken(token: String) {
        val url = ApiRoutes.PATIENT_LOGIN
        val params = JSONObject().apply {
            put("token", token)
        }

        binding.btnPatientLogin.isEnabled = false
        binding.errorText.visibility = View.GONE

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            params,
            { response ->
                binding.btnPatientLogin.isEnabled = true
                handlePatientLoginResponse(response)
            },
            { error ->
                binding.btnPatientLogin.isEnabled = true
                binding.errorText.text = "Network error: ${error.message ?: "Unknown error"}"
                binding.errorText.visibility = View.VISIBLE
            }
        )

        ApiClient.addToRequestQueue(this, request)
    }

    // 🔹 HANDLE PATIENT TOKEN RESPONSE
    private fun handlePatientLoginResponse(response: JSONObject) {
        val success = response.optBoolean("success", false)
        val message = response.optString("message", "")

        if (success) {
            val patientObj = response.optJSONObject("patient")
            if (patientObj != null) {
                val id = patientObj.optInt("patient_id", -1)
                val token = patientObj.optString("token", "")
                val name = "${patientObj.optString("first_name")} ${patientObj.optString("last_name")}".trim()

                if (id != -1 && token.isNotEmpty()) {
                    sessionManager.savePatientLogin(id, token, name)
                    Toast.makeText(this, "Welcome $name!", Toast.LENGTH_SHORT).show()

                    // ✅ Redirect to PatientMainActivity instead
                    val intent = Intent(this, PatientMainActivity::class.java)
                    intent.putExtra("isPatient", true)
                    startActivity(intent)
                    finish()
                } else {
                    binding.errorText.text = "Invalid patient data from server"
                    binding.errorText.visibility = View.VISIBLE
                }
            } else {
                binding.errorText.text = "Malformed server response"
                binding.errorText.visibility = View.VISIBLE
            }
        } else {
            binding.errorText.text = message.ifEmpty { "Invalid token" }
            binding.errorText.visibility = View.VISIBLE
        }
    }
}
