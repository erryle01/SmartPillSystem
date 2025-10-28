//package com.example.smartpillsystem.ui.adapter
//
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.TextView
//import androidx.recyclerview.widget.RecyclerView
//import com.example.smartpillsystem.ui.R
//import com.example.smartpillsystem.ui.data.repository.ReminderItem
//
//class ReminderAdapter(private val reminders: List<ReminderItem>) :
//    RecyclerView.Adapter<ReminderAdapter.ViewHolder>() {
//
//    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
//        val medName: TextView = view.findViewById(R.id.medName)
//        val medTime: TextView = view.findViewById(R.id.medTime)
//        val medDose: TextView = view.findViewById(R.id.medDose)
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_reminder_card, parent, false)
//        return ViewHolder(view)
//    }
//
//    override fun getItemCount() = reminders.size
//
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val r = reminders[position]
//        holder.medName.text = r.medName
//        holder.medTime.text = "${r.date} ${r.time}"
//        holder.medDose.text = "${r.dosage} ${r.unit} (${r.frequency})"
//    }
//}
