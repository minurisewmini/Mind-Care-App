package com.example.mindcareapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcareapp.R
import com.example.mindcareapp.models.Reminder

class ReminderAdapter(
    private var reminders: MutableList<Reminder>,
    private val onToggle: (Reminder, Int) -> Unit,
    private val onDelete: (Reminder, Int) -> Unit
) : RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder>() {

    inner class ReminderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvReminderTitle)
        val tvTime: TextView = view.findViewById(R.id.tvReminderTime)
        val switchEnable: Switch = view.findViewById(R.id.switchReminder)
        val ivIcon: ImageView = view.findViewById(R.id.ivReminderIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val reminder = reminders[position]

        // Title & time
        holder.tvTitle.text = reminder.title
        holder.tvTime.text = "Everyday at ${reminder.time}"

        // Switch state
        holder.switchEnable.isChecked = reminder.isEnabled

        // Background update
        updateBackground(holder.itemView, reminder.isEnabled)

        // Switch listener
        holder.switchEnable.setOnCheckedChangeListener { _, isChecked ->
            reminder.isEnabled = isChecked
            updateBackground(holder.itemView, isChecked)
            onToggle(reminder, position)
        }

        // Long press to delete
        holder.itemView.setOnLongClickListener {
            onDelete(reminder, position)
            true
        }

        // (Optional) set different icons based on title
        when {
            reminder.title.contains("breathe", true) -> holder.ivIcon.setImageResource(R.drawable.ic_breathe)
            reminder.title.contains("walk", true) -> holder.ivIcon.setImageResource(R.drawable.ic_walk)
            reminder.title.contains("water", true) -> holder.ivIcon.setImageResource(R.drawable.ic_water)
            reminder.title.contains("stretch", true) -> holder.ivIcon.setImageResource(R.drawable.ic_stretch)
            else -> holder.ivIcon.setImageResource(R.drawable.ic_reminders)
        }
    }

    override fun getItemCount() = reminders.size

    fun updateData(newList: MutableList<Reminder>) {
        reminders = newList
        notifyDataSetChanged()
    }

    fun deleteItem(position: Int) {
        reminders.removeAt(position)
        notifyItemRemoved(position)
    }

    private fun updateBackground(view: View, isEnabled: Boolean) {
        if (isEnabled) {
            view.setBackgroundResource(R.drawable.bg_reminder_enabled)
        } else {
            view.setBackgroundResource(R.drawable.bg_reminder_item)
        }
    }
}
