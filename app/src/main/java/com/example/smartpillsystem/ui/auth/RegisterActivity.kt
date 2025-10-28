package com.example.smartpillsystem.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.example.smartpillsystem.ui.data.api.ApiClient
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.databinding.ActivityRegisterBinding
import com.example.smartpillsystem.ui.utils.SessionManager
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // 🧍 Gender dropdown setup
        val genderOptions = listOf("Male", "Female", "Other")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genderOptions)
        binding.genderDropdown.setAdapter(adapter)

        // 🟢 Register button click
        binding.registerButton.setOnClickListener {
            val email = binding.emailEditText.text.toString().trim()
            val username = binding.usernameEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()
            val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()
            val firstName = binding.firstNameEditText.text.toString().trim()
            val lastName = binding.lastNameEditText.text.toString().trim()
            val gender = binding.genderDropdown.text.toString().trim()

            when {
                email.isEmpty() || username.isEmpty() || password.isEmpty() ||
                        confirmPassword.isEmpty() || firstName.isEmpty() ||
                        lastName.isEmpty() || gender.isEmpty() -> {
                    showError("Please fill in all fields")
                }
                password != confirmPassword -> showError("Passwords do not match")
                else -> registerUser(username, email, password, firstName, lastName, gender)
            }
        }

        // 🔙 Go back to login
        binding.loginTextView.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser(
        username: String,
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        gender: String
    ) {
        val url = ApiRoutes.REGISTER
        val params = JSONObject().apply {
            put("username", username)
            put("email", email)
            put("password", password)
            put("first_name", firstName)
            put("last_name", lastName)
            put("gender", gender)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            url,
            params,
            { response ->
                handleRegisterResponse(response)
            },
            { error ->
                showError("Network error: ${error.message ?: "Unknown error"}")
            }
        )

        ApiClient.addToRequestQueue(this, request)
    }

    private fun handleRegisterResponse(response: JSONObject) {
        val success = response.optBoolean("success", false)
        val message = response.optString("message", "")

        if (success) {
            val userObj = response.optJSONObject("user")

            if (userObj != null) {
                val userId = userObj.optInt("user_id", -1)
                val userEmail = userObj.optString("email", "")
                val username = userObj.optString("username", "")
                val firstName = userObj.optString("first_name", "")
                val lastName = userObj.optString("last_name", "")
                val profileImage = userObj.optString("profile_image","")


                if (userId != -1 && userEmail.isNotEmpty()) {
                    // Save login session with full name
                    sessionManager.saveLogin(userId, userEmail, firstName, lastName, profileImage)

                    Toast.makeText(
                        this,
                        "Welcome $username! Registration successful.",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Go to main dashboard
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    showError("Invalid user data from server.")
                }
            }
            else {
                showError("Malformed server response.")
            }
        } else {
            showError(message.ifEmpty { "Registration failed. Try again." })
        }
    }

    private fun showError(message: String) {
        binding.errorTextView.apply {
            text = message
            visibility = View.VISIBLE
        }
    }
}
