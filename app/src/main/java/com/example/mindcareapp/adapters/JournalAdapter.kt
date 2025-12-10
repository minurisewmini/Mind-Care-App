package com.example.mindcareapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcareapp.R
import com.example.mindcareapp.models.JournalEntry

class JournalAdapter(
    private var entries: MutableList<JournalEntry>,
    private val onDeleteClick: (JournalEntry) -> Unit // callback for delete
) : RecyclerView.Adapter<JournalAdapter.EntryViewHolder>() {

    inner class EntryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMood: TextView = view.findViewById(R.id.tvMoodEmoji)
        val tvNote: TextView = view.findViewById(R.id.tvJournalNote)
        val tvTime: TextView = view.findViewById(R.id.tvJournalTime)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete) // delete button
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_journal_entry, parent, false)
        return EntryViewHolder(view)
    }

    override fun onBindViewHolder(holder: EntryViewHolder, position: Int) {
        val entry = entries[position]
        holder.tvMood.text = entry.mood
        holder.tvNote.text = entry.note
        holder.tvTime.text = entry.time

        // delete action
        holder.btnDelete.setOnClickListener {
            onDeleteClick(entry)
        }
    }

    override fun getItemCount() = entries.size

    fun updateData(newList: MutableList<JournalEntry>) {
        entries = newList
        notifyDataSetChanged()
    }
}
