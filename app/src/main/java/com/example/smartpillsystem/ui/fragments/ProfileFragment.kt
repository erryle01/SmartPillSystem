package com.example.smartpillsystem.ui.fragments

import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.bumptech.glide.Glide
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.api.ApiRoutes
import com.example.smartpillsystem.ui.databinding.FragmentProfileBinding
import com.example.smartpillsystem.ui.utils.SessionManager
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URL

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager
    private var selectedImageUri: Uri? = null
    private var previewImageView: ImageView? = null

    private val TAG = "ProfileFragment"

    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                selectedImageUri = it
                previewImageView?.setImageURI(it)
                Log.d(TAG, "Image selected: $it")
            } ?: Log.d(TAG, "No image selected")
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        session = SessionManager(requireContext())

        Log.d(TAG, "Displaying user info: ${session.getUserFullName()} | ${session.getUserEmail()}")

        binding.textUserName.text = session.getUserFullName()
        binding.textUserEmail.text = session.getUserEmail() ?: ""

        loadProfileImageFromSession()

        binding.btnEditProfile.setOnClickListener { openEditDialog() }
        binding.btnLogout.setOnClickListener { showLogoutDialog() }

        return binding.root
    }

    private fun loadProfileImageFromSession() {
        val profileImageUrl = session.getProfileImage()
        Log.d("ProfileFragment", "Loading profile image from session: $profileImageUrl")

        if (profileImageUrl.isNotEmpty()) {
            val fullUrl = ApiRoutes.profileImageFullUrl(profileImageUrl)
            Log.d("ProfileFragment", "Full URL for profile image: $fullUrl")

            // Use Glide to load and cache the image
            Glide.with(this)
                .load(fullUrl)
                .placeholder(R.drawable.ic_test) // default image while loading
                .error(R.drawable.ic_test)       // fallback if failed
                .circleCrop()                    // optional, make it circular
                .into(binding.imageProfile)
        } else {
            binding.imageProfile.setImageResource(R.drawable.ic_test)
            Log.d("ProfileFragment", "No profile image found in session, using default")
        }
    }


    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream: InputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val base64 = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
            Log.d(TAG, "Converted image URI to Base64, length=${base64.length}")
            base64
        } catch (e: Exception) {
            Log.e(TAG, "Failed to convert URI to Base64: ${e.message}")
            null
        }
    }

    private fun showLogoutDialog() {
        Log.d(TAG, "Showing logout dialog")
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Yes") { _, _ ->
                Log.d(TAG, "User confirmed logout")
                session.logout()
                val intent = android.content.Intent(requireContext(),
                    com.example.smartpillsystem.ui.auth.LoginActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel") { _, _ ->
                Log.d(TAG, "User cancelled logout")
            }
            .show()
    }

    private fun openEditDialog() {
        Log.d(TAG, "Opening edit profile dialog")
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_profile, null)

        val editFirstName = dialogView.findViewById<EditText>(R.id.editFirstName)
        val editLastName = dialogView.findViewById<EditText>(R.id.editLastName)
        val editEmail = dialogView.findViewById<EditText>(R.id.editEmail)
        val previewImage = dialogView.findViewById<ImageView>(R.id.previewImage)
        val btnSelectImage = dialogView.findViewById<Button>(R.id.btnSelectImage)

        previewImageView = previewImage

        // Prefill text fields
        val fullNameParts = binding.textUserName.text.toString().split(" ")
        editFirstName.setText(fullNameParts.getOrNull(0) ?: "")
        editLastName.setText(fullNameParts.drop(1).joinToString(" "))
        editEmail.setText(binding.textUserEmail.text)

        // Prefill profile image preview with current profile image
        val currentProfileUrl = session.getProfileImage()
        if (currentProfileUrl.isNotEmpty()) {
            Glide.with(this)
                .load(ApiRoutes.profileImageFullUrl(currentProfileUrl))
                .placeholder(R.drawable.ic_test)
                .error(R.drawable.ic_test)
                .circleCrop()
                .into(previewImage)
        } else {
            previewImage.setImageResource(R.drawable.ic_test)
        }

        // Select new image
        btnSelectImage.setOnClickListener {
            Log.d(TAG, "Launching image picker")
            imagePickerLauncher.launch("image/*")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                Log.d(TAG, "Save button clicked")
                saveProfileChanges(
                    editFirstName.text.toString().trim(),
                    editLastName.text.toString().trim(),
                    editEmail.text.toString().trim()
                )
            }
            .setNegativeButton("Cancel") { _, _ ->
                Log.d(TAG, "Edit profile cancelled")
            }
            .show()
    }


    private fun saveProfileChanges(first: String, last: String, email: String) {
        Log.d(TAG, "Saving profile changes: $first $last $email")

        if (first.isEmpty() || last.isEmpty() || email.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "Validation failed: fields are empty")
            return
        }

        val profileImageBase64 = selectedImageUri?.let { uriToBase64(it) }

        val params = JSONObject().apply {
            put("user_id", session.getUserId())
            put("first_name", first)
            put("last_name", last)
            put("email", email)
            profileImageBase64?.let { put("profile_image", it) }
        }

        val request = object : JsonObjectRequest(
            Method.POST, ApiRoutes.UPDATE_USER_PROFILE, params,
            { response ->
                Log.d(TAG, "Server response: $response")
                if (response.optBoolean("success")) {
                    val uploadedImageRelative = response.optString("profile_image", "")
                    val uploadedImageFullUrl = ApiRoutes.profileImageFullUrl(uploadedImageRelative)
                    Log.d(TAG, "Uploaded image URL: $uploadedImageFullUrl")

                    session.saveLogin(session.getUserId(), email, first, last, uploadedImageFullUrl)

                    binding.textUserName.text = session.getUserFullName()
                    binding.textUserEmail.text = session.getUserEmail()
                    loadProfileImageFromSession()

                    Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Profile updated successfully")
                } else {
                    val msg = response.optString("message", "Update failed")
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Profile update failed: $msg")
                }
            },
            { error ->
                Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Network error while saving profile: ${error.message}")
            }) {}

        Volley.newRequestQueue(requireContext()).add(request)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        Log.d(TAG, "ProfileFragment destroyed")
    }
}
