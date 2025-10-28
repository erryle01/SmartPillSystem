package com.example.smartpillsystem.ui.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.model.TodayReminder
import com.example.smartpillsystem.ui.main.EditReminderActivity
import java.text.SimpleDateFormat
import java.util.*

class TodayReminderAdapter(
    reminders: List<TodayReminder> = listOf(),
    private val onStatusChange: ((TodayReminder, String) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_HEADER = 0
    private val TYPE_ITEM = 1
    private val items = mutableListOf<Any>()

    init {
        buildGroupedList(reminders)
    }

    fun updateReminders(reminders: List<TodayReminder>) {
        buildGroupedList(reminders)
    }

    private fun buildGroupedList(reminders: List<TodayReminder>) {
        items.clear()

        val grouped = reminders.groupBy { getTimeOfDay(it.reminderTime) }
        val order = listOf("Morning", "Noon", "Afternoon", "Evening", "Night")

        for (period in order) {
            grouped[period]?.let { list ->
                if (list.isNotEmpty()) {
                    items.add(period)
                    items.addAll(list)
                }
            }
        }
        notifyDataSetChanged()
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
        if (holder is HeaderVH) holder.title.text = items[position] as String
        else if (holder is ReminderVH) holder.bind(items[position] as TodayReminder)
    }

    override fun getItemCount() = items.size

    // ---------------------- //
    //      ViewHolders       //
    // ---------------------- //

    inner class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.sectionTitle)
    }

    inner class ReminderVH(view: View) : RecyclerView.ViewHolder(view) {
        private val medName: TextView = view.findViewById(R.id.textMedicationName)
        private val time: TextView = view.findViewById(R.id.textTime)
        private val patientName: TextView = view.findViewById(R.id.textPatientName)
        private val circle: ImageView = view.findViewById(R.id.imgMedication)

        fun bind(item: TodayReminder) {
            medName.text = item.medicationName
            patientName.text = item.patientName
            time.text = formatTime(item.reminderTime)
            updateIcon(item)

            // Edit reminder
            itemView.setOnClickListener {
                val context = it.context
                val intent = Intent(context, EditReminderActivity::class.java).apply {
                    putExtra("reminder_id", item.reminderId)
                    putExtra("med_name", item.medicationName)
                    putExtra("time", item.reminderTime)
                    putExtra("patient_name", item.patientName)
                }
                context.startActivity(intent)
            }

            // Toggle status
            circle.setOnClickListener {
                val newStatus = if (item.status == "done") "pending" else "done"
                item.status = newStatus
                updateIcon(item)
                onStatusChange?.invoke(item, newStatus)
            }
        }

        private fun updateIcon(item: TodayReminder) {
            when (item.status) {
                "done" -> circle.setImageResource(R.drawable.ic_check_mark)
                else -> circle.setImageResource(R.drawable.ic_dry_clean)
            }
        }

        private fun formatTime(raw: String): String {
            val formats = listOf("HH:mm:ss", "HH:mm")
            for (fmt in formats) {
                try {
                    val input = SimpleDateFormat(fmt, Locale.getDefault())
                    val output = SimpleDateFormat("hh:mm a", Locale.getDefault())
                    val date = input.parse(raw)
                    if (date != null) return output.format(date)
                } catch (_: Exception) {}
            }
            return raw
        }
    }

    // ---------------------- //
    //      Helper            //
    // ---------------------- //

    companion object {
        private fun getTimeOfDay(time: String): String {
            val formats = listOf("HH:mm:ss", "HH:mm")
            for (fmt in formats) {
                try {
                    val sdf = SimpleDateFormat(fmt, Locale.getDefault())
                    val date = sdf.parse(time)
                    if (date != null) {
                        val cal = Calendar.getInstance()
                        cal.time = date
                        val hour = cal.get(Calendar.HOUR_OF_DAY)

                        return when (hour) {
                            in 5..11 -> "Morning"     // 5:00 AM → 11:59 AM
                            12 -> "Noon"              // 12:00 PM → 12:59 PM
                            in 13..16 -> "Afternoon"  // 1:00 PM → 4:59 PM
                            in 17..20 -> "Evening"    // 5:00 PM → 8:59 PM
                            else -> "Night"           // 9:00 PM → 4:59 AM
                        }
                    }
                } catch (_: Exception) { }
            }
            return "Unknown"
        }
    }

}
