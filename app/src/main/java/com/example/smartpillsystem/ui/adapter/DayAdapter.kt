package com.example.smartpillsystem.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartpillsystem.ui.R
import com.example.smartpillsystem.ui.data.model.DayItem

class DayAdapter(
    private val days: List<DayItem>,
    private val onDayClick: (DayItem, Int) -> Unit
) : RecyclerView.Adapter<DayAdapter.DayViewHolder>() {

    private var selectedPosition = 0

    inner class DayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dayOfWeek: TextView = itemView.findViewById(R.id.tvDayOfWeek)
        val dayOfMonth: TextView = itemView.findViewById(R.id.tvDayOfMonth)
        val cardView: CardView = itemView.findViewById(R.id.dayCard)

        fun bind(day: DayItem, position: Int) {
            dayOfWeek.text = day.dayOfWeek
            dayOfMonth.text = day.dayOfMonth

            // Highlight selected day
            if (position == selectedPosition) {
                cardView.setCardBackgroundColor(Color.parseColor("#FFBF00"))
                dayOfWeek.setTextColor(Color.BLACK)
                dayOfMonth.setTextColor(Color.BLACK)
                cardView.elevation = 8f
            } else {
                cardView.setCardBackgroundColor(Color.WHITE)
                dayOfWeek.setTextColor(Color.parseColor("#666666"))
                dayOfMonth.setTextColor(Color.BLACK)
                cardView.elevation = 4f
            }

            itemView.setOnClickListener {
                val oldPosition = selectedPosition
                selectedPosition = position
                notifyItemChanged(oldPosition)
                notifyItemChanged(selectedPosition)
                onDayClick(day, position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        holder.bind(days[position], position)
    }

    override fun getItemCount() = days.size

    fun updateSelection(position: Int) {
        val oldPosition = selectedPosition
        selectedPosition = position
        notifyItemChanged(oldPosition)
        notifyItemChanged(selectedPosition)
    }
}