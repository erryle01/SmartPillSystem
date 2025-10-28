package com.example.smartpillsystem.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.model.ProgressItem
import androidx.core.graphics.toColorInt

class ProgressAdapter(private var items: List<ProgressItem>) :
    RecyclerView.Adapter<ProgressAdapter.ProgressVH>() {

    fun updateData(newItems: List<ProgressItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_progress, parent, false)
        return ProgressVH(view)
    }

    override fun onBindViewHolder(holder: ProgressVH, position: Int) {
        val item = items[position]
        holder.medName.text = item.medName
        holder.date.text = item.date
        holder.status.text = item.status

        // Color code
        holder.status.setTextColor(
            when (item.status.lowercase()) {
                "done" -> "#4CAF50".toColorInt() // green
                "missed" -> "#F44336".toColorInt() // red
                else -> "#FFC107".toColorInt() // amber for pending
            }
        )
    }

    override fun getItemCount() = items.size

    class ProgressVH(view: View) : RecyclerView.ViewHolder(view) {
        val medName: TextView = view.findViewById(R.id.textMedName)
        val date: TextView = view.findViewById(R.id.textDate)
        val status: TextView = view.findViewById(R.id.textStatus)
    }
}
