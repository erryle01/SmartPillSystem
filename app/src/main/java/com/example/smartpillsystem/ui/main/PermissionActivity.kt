package com.example.smartpillsystem.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.auth.LoginActivity
import com.example.smartpillsystem.ui.utils.PermissionHelper
import com.google.android.material.button.MaterialButton

class PermissionActivity : AppCompatActivity() {

    private lateinit var switchNotification: Switch
    private lateinit var switchAlarm: Switch
    private lateinit var switchBackground: Switch
    private lateinit var switchOverlay: Switch
    private lateinit var btnGrant: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission)

        // 🔌 Initialize UI
        switchNotification = findViewById(R.id.switchNotification)
        switchAlarm = findViewById(R.id.switchAlarm)
        switchBackground = findViewById(R.id.switchBackground)
        switchOverlay = findViewById(R.id.switchOverlay)
        btnGrant = findViewById(R.id.btnGrantPermissions)

        // 🟢 Real-time update
        updateSwitchStates()

        // ⚙️ Main button to request all
        btnGrant.setOnClickListener {
            PermissionHelper.requestAll(this) { allGranted ->
                updateSwitchStates()
                if (allGranted) {
                    Toast.makeText(this, "All permissions granted ✅", Toast.LENGTH_SHORT).show()
                    goToLogin()
                } else {
                    Toast.makeText(
                        this,
                        "Please grant all permissions to continue ⚠️",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        // 👆 Allow tapping switches to open settings
        switchNotification.setOnClickListener {
            PermissionHelper.requestNotificationPermission(this)
        }

        switchAlarm.setOnClickListener {
            PermissionHelper.requestExactAlarmPermission(this)
        }

        switchBackground.setOnClickListener {
            PermissionHelper.openBatteryOptimizationSettings(this)
        }

        switchOverlay.setOnClickListener {
            PermissionHelper.requestOverlayPermission(this)
        }
    }

    override fun onResume() {
        super.onResume()
        updateSwitchStates()

        // If all are granted, go directly
        if (PermissionHelper.hasAllPermissions(this)) {
            goToLogin()
        }
    }

    private fun updateSwitchStates() {
        switchNotification.isChecked = PermissionHelper.hasNotificationPermission(this)
        switchAlarm.isChecked = PermissionHelper.hasExactAlarmPermission(this)
        switchBackground.isChecked = PermissionHelper.hasIgnoreBatteryOptimizations(this)
        switchOverlay.isChecked = PermissionHelper.hasOverlayPermission(this)
    }

    private fun goToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
