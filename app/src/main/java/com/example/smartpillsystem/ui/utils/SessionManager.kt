package com.example.smartpillsystem.ui.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.smartpillsystem.ui.AppConfig

class SessionManager(context: Context) {

    companion object {
        private const val PREF_NAME = AppConfig.PREF_NAME
        private const val KEY_IS_LOGGED_IN = AppConfig.KEY_IS_LOGGED_IN
        private const val KEY_USER_EMAIL = AppConfig.KEY_USER_EMAIL
        private const val KEY_USER_ID = "id"
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"
        private const val KEY_PROFILE_IMAGE = "profile_image"

        // Patient keys
        private const val KEY_IS_PATIENT = "isPatient"
        private const val KEY_PATIENT_ID = "patientId"
        private const val KEY_PATIENT_TOKEN = "token"
        private const val KEY_PATIENT_NAME = "patientName"

        private const val TAG = "SessionManager"
    }

    private val pref: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = pref.edit()

    fun saveLogin(userId: Int, email: String, firstName: String, lastName: String, profileImage: String) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USER_EMAIL, email)
        editor.putString(KEY_FIRST_NAME, firstName)
        editor.putString(KEY_LAST_NAME, lastName)
        editor.putString(KEY_PROFILE_IMAGE, profileImage)
        editor.apply()

        Log.d(TAG, "Saved login: id=$userId, email=$email, name=$firstName $lastName, profileImage=$profileImage")
    }

    fun getUserFullName(): String {
        val first = pref.getString(KEY_FIRST_NAME, "") ?: ""
        val last = pref.getString(KEY_LAST_NAME, "") ?: ""
        val fullName = "$first $last".trim()
        Log.d(TAG, "Retrieved full name: $fullName")
        return fullName
    }

    fun updateProfileImage(profileImage: String) {
        editor.putString(KEY_PROFILE_IMAGE, profileImage)
        editor.apply()
        Log.d(TAG, "Updated profile image: $profileImage")
    }

    fun getProfileImage(): String {
        val profileImage = pref.getString(KEY_PROFILE_IMAGE, "") ?: ""
        Log.d(TAG, "Retrieved profile image: $profileImage")
        return profileImage
    }

    fun getUserEmail(): String? {
        val email = pref.getString(KEY_USER_EMAIL, null)
        Log.d(TAG, "Retrieved email: $email")
        return email
    }

    fun getUserId(): Int {
        val id = pref.getInt(KEY_USER_ID, -1)
        Log.d(TAG, "Retrieved user ID: $id")
        return id
    }

    fun isLoggedIn(): Boolean {
        val loggedIn = pref.getBoolean(KEY_IS_LOGGED_IN, false)
        Log.d(TAG, "Checked isLoggedIn: $loggedIn")
        return loggedIn
    }
    // -------------------- PATIENT LOGIN -------------------- //
    fun savePatientLogin(patientId: Int, token: String, name: String) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putBoolean(KEY_IS_PATIENT, true)
        editor.putInt(KEY_PATIENT_ID, patientId)
        editor.putString(KEY_PATIENT_TOKEN, token)
        editor.putString(KEY_PATIENT_NAME, name)
        editor.apply()
        Log.d(TAG, "Saved patient login: id=$patientId, name=$name")
    }

    fun getPatientId(): Int {
        val id = pref.getInt(KEY_PATIENT_ID, -1)
        Log.d(TAG, "Retrieved patient ID: $id")
        return id
    }

    fun isPatient(): Boolean = pref.getBoolean(KEY_IS_PATIENT, false)

    fun getPatientToken(): String? = pref.getString(KEY_PATIENT_TOKEN, null)

    fun logout() {
        editor.clear()
        editor.apply()
        Log.d(TAG, "Session cleared, user logged out")
    }
}
