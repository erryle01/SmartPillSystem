package com.example.smartpillsystem.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.auth.LoginActivity
import com.example.smartpillsystem.ui.databinding.ActivityMainBinding
import com.example.smartpillsystem.ui.fragments.DashboardFragment
import com.example.smartpillsystem.ui.fragments.ProfileFragment
import com.example.smartpillsystem.ui.fragments.ProgressFragment
import com.example.smartpillsystem.ui.utils.SessionManager
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔗 View binding setup
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 🧠 Initialize session manager
        sessionManager = SessionManager(this)

        // 🔐 Check login state
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 🧭 Set up bottom navigation
        setupBottomNav()

        // 🏠 Load default fragment
        if (savedInstanceState == null) {
            loadFragment(DashboardFragment())
        }
    }

    /**
     * Setup bottom navigation actions
     */
    private fun setupBottomNav() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> loadFragment(DashboardFragment())
                R.id.nav_progress -> loadFragment(ProgressFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
                R.id.nav_treatment -> {
                    sessionManager.logout()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
            true
        }
    }

    /**
     * Fragment loader helper
     */
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}
