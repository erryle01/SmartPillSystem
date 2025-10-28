package com.example.smartpillsystem.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.model.TodayReminder
import java.text.SimpleDateFormat
import java.util.*

class SectionedReminderAdapter(
    reminders: List<TodayReminder>,
    private val onStatusChange: (TodayReminder, String) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_HEADER = 0
    private val TYPE_ITEM = 1
    private val items = mutableListOf<Any>()

    init {
        // 🕒 Group reminders by time of day
        val grouped = reminders.groupBy { getTimeOfDay(it.reminderTime) }

        val order = listOf("Morning", "Noon", "Afternoon", "Evening", "Night")
        for (period in order) {
            grouped[period]?.let { list ->
                items.add(period)
                items.addAll(list)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) TYPE_HEADER else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            val view = inflater.inflate(R.layout.item_section_header, parent, false)
            HeaderVH(view)
        } else {
            val view = inflater.inflate(R.layout.item_today_medication, parent, false)
            ReminderVH(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderVH) {
            holder.title.text = items[position] as String
        } else if (holder is ReminderVH) {
            holder.bind(items[position] as TodayReminder)
        }
    }

    override fun getItemCount() = items.size

    inner class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.sectionTitle)
    }

    inner class ReminderVH(view: View) : RecyclerView.ViewHolder(view) {
        private val medName: TextView = view.findViewById(R.id.textMedicationName)
        private val time: TextView = view.findViewById(R.id.textTime)
        private val patient: TextView = view.findViewById(R.id.textPatientName)
        private val circle: ImageView = view.findViewById(R.id.imgMedication)
        private var currentStatus = "pending"

        fun bind(item: TodayReminder) {
            medName.text = item.medicationName
            patient.text = item.patientName

            val formattedTime = try {
                val input = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val output = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val date = input.parse(item.reminderTime)
                output.format(date ?: item.reminderTime)
            } catch (e: Exception) {
                item.reminderTime
            }
            time.text = formattedTime

            updateCircleIcon()

            // ✅ Toggle done/undone when tapped
            circle.setOnClickListener {
                currentStatus = if (currentStatus == "done") "pending" else "done"
                updateCircleIcon()
                onStatusChange(item, currentStatus)
            }
        }

        private fun updateCircleIcon() {
            val iconRes = if (currentStatus == "done") {
                R.drawable.ic_check_mark // your check icon
            } else {
                R.drawable.ic_dry_clean // your hollow circle icon
            }
            circle.setImageResource(iconRes)
        }
    }

    companion object {
        // 🕓 Classify time into morning/noon/afternoon/evening/night
        private fun getTimeOfDay(time: String): String {
            return try {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val date = sdf.parse(time)
                val cal = Calendar.getInstance()
                cal.time = date!!
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                when (hour) {
                    in 5..11 -> "Morning"
                    in 12..13 -> "Noon"
                    in 14..17 -> "Afternoon"
                    in 18..21 -> "Evening"
                    else -> "Night"
                }
            } catch (e: Exception) {
                "Unknown"
            }
        }
    }
}
