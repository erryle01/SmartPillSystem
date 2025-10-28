package com.example.smartpillsystem.ui.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.model.PatientReminderEntity
import java.text.SimpleDateFormat
import java.util.*

class PatientReminderAdapter(
    private var reminders: List<PatientReminderEntity>,
    private val onReminderClick: ((PatientReminderEntity) -> Unit)? = null
) : RecyclerView.Adapter<PatientReminderAdapter.ReminderViewHolder>() {

    inner class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val medName: TextView = itemView.findViewById(R.id.tvMedName)
        val dosage: TextView = itemView.findViewById(R.id.tvDosage)
        val reminderTime: TextView = itemView.findViewById(R.id.tvReminderTime)
        val reminderDate: TextView = itemView.findViewById(R.id.tvReminderDate)
        val status: TextView = itemView.findViewById(R.id.tvStatus)
        val notes: TextView = itemView.findViewById(R.id.tvNotes)
        val card: CardView = itemView.findViewById(R.id.cardReminder)
        val statusIndicator: View = itemView.findViewById(R.id.statusIndicator)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]

        holder.medName.text = reminder.medName
        holder.dosage.text = "${reminder.dosage} ${reminder.unit}"
        holder.notes.text = if (reminder.notes.isNullOrBlank()) "No notes" else reminder.notes

        // Format date/time
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

        holder.reminderTime.text = "Time: ${reminder.reminderTime ?: "--"}"
        holder.reminderDate.text = "Date: ${reminder.reminderDate ?: "--"}"

        // Status colors
        when (reminder.status.lowercase(Locale.ROOT)) {
            "taken" -> {
                holder.status.text = "Taken"
                holder.status.setTextColor(Color.parseColor("#4CAF50"))
                holder.statusIndicator.setBackgroundColor(Color.parseColor("#4CAF50"))
            }
            "missed" -> {
                holder.status.text = "Missed"
                holder.status.setTextColor(Color.parseColor("#F44336"))
                holder.statusIndicator.setBackgroundColor(Color.parseColor("#F44336"))
            }
            else -> {
                holder.status.text = "Pending"
                holder.status.setTextColor(Color.parseColor("#FFBF00"))
                holder.statusIndicator.setBackgroundColor(Color.parseColor("#FFBF00"))
            }
        }

        holder.card.setOnClickListener {
            onReminderClick?.invoke(reminder)
        }
    }

    override fun getItemCount() = reminders.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<PatientReminderEntity>) {
        reminders = newList
        notifyDataSetChanged()
    }
}
