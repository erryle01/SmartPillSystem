package com.example.smartpillsystem.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.adapter.DayAdapter
import com.example.smartpillsystem.ui.adapter.PatientReminderAdapter
import com.example.smartpillsystem.ui.auth.LoginActivity
import com.example.smartpillsystem.ui.data.model.DayItem
import com.example.smartpillsystem.ui.data.model.PatientReminderEntity
import com.example.smartpillsystem.ui.data.repository.ReminderRepository
import com.example.smartpillsystem.ui.utils.SessionManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class PatientMainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var reminderRepository: ReminderRepository

    private lateinit var usernameText: TextView
    private lateinit var profileIcon: ImageView
    private lateinit var menuHamburger: ImageView
    private lateinit var recyclerViewDays: RecyclerView
    private lateinit var recyclerViewReminders: RecyclerView
    private lateinit var tvSelectedDate: TextView
    private lateinit var progressBar: ProgressBar

    private var selectedDate: Date = Date()
    private lateinit var dayAdapter: DayAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_main)

        sessionManager = SessionManager(this)

        if (!sessionManager.isLoggedIn() || !sessionManager.isPatient()) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        reminderRepository = ReminderRepository()

        initViews()
        setupRecyclerViews()
        setupCalendarDays()
        fetchReminders()

        usernameText.text = sessionManager.getUserFullName()
        menuHamburger.setOnClickListener { logout() }

        loadRemindersForDate(selectedDate)
    }

    private fun initViews() {
        usernameText = findViewById(R.id.usernameText)
        profileIcon = findViewById(R.id.profileIcon)
        menuHamburger = findViewById(R.id.menu_hamburger)
        recyclerViewDays = findViewById(R.id.recyclerViewDays)
        recyclerViewReminders = findViewById(R.id.recyclerViewReminders)
        tvSelectedDate = findViewById(R.id.tvSelectedDate)
        progressBar = findViewById(R.id.progressBar)
    }
    private fun fetchReminders() {
        lifecycleScope.launch {
            try {
                val reminders = reminderRepository.fetchRemindersByDate(
                    patientId = 1, // replace with real patient id
                    date = "2025-10-24",
                    context = this@PatientMainActivity
                )
                // handle reminders here
                println(reminders)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }}
    private fun setupRecyclerViews() {
        recyclerViewDays.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerViewReminders.layoutManager = LinearLayoutManager(this)
    }

    private fun setupCalendarDays() {
        val days = generateNext7Days()
        dayAdapter = DayAdapter(days) { day, _ ->
            selectedDate = day.date
            updateSelectedDateText(day.date)
            loadRemindersForDate(day.date)
        }
        recyclerViewDays.adapter = dayAdapter
        updateSelectedDateText(selectedDate)
    }

    private fun generateNext7Days(): List<DayItem> {
        val calendar = Calendar.getInstance()
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val dateFormat = SimpleDateFormat("d", Locale.getDefault())
        val daysList = mutableListOf<DayItem>()

        for (i in 0..6) {
            val date = calendar.time
            daysList.add(
                DayItem(
                    date = date,
                    dayOfWeek = dayFormat.format(date).uppercase(),
                    dayOfMonth = dateFormat.format(date),
                    isSelected = i == 0
                )
            )
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        return daysList
    }

    private fun updateSelectedDateText(date: Date) {
        val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        tvSelectedDate.text = dateFormat.format(date)
    }

    private fun loadRemindersForDate(date: Date) {
        val patientId = sessionManager.getPatientId()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateString = dateFormat.format(date)

        progressBar.visibility = View.VISIBLE
        recyclerViewReminders.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val reminders = reminderRepository.fetchRemindersByDate(
                    patientId,
                    dateString,
                    this@PatientMainActivity
                )

                // ✅ Convert ReminderItem -> PatientReminderEntity for adapter
                val reminderEntities = reminders.map {
                    PatientReminderEntity(
                        reminderId = it.reminderId,
                        medName = it.medName,
                        dosage = it.dosage,
                        unit = it.unit,
                        reminderTime = it.reminderTime,
                        reminderDate = it.reminderDate,
                        status = it.status,
                        notes = it.notes
                    )
                }

                progressBar.visibility = View.GONE
                recyclerViewReminders.visibility = View.VISIBLE

                recyclerViewReminders.adapter = PatientReminderAdapter(reminderEntities)

                if (reminderEntities.isEmpty()) {
                    Toast.makeText(this@PatientMainActivity, "No reminders for this date", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                recyclerViewReminders.visibility = View.VISIBLE
                Toast.makeText(this@PatientMainActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun logout() {
        sessionManager.logout()
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
