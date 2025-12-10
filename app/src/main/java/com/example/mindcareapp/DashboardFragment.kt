package com.example.mindcareapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mindcareapp.R
import com.example.mindcareapp.models.JournalEntry
import com.example.mindcareapp.utils.JournalStorage
import com.example.mindcareapp.utils.HabitsStorage

class DashboardFragment : Fragment() {

    private lateinit var tvMoodOfDay: TextView
    private lateinit var tvHabitPercent: TextView
    private lateinit var progressHabit: ProgressBar
    private lateinit var btnSettings: ImageView  // ✅ settings button

    private lateinit var storage: JournalStorage
    private lateinit var habitStorage: HabitsStorage

    private var journalList = mutableListOf<JournalEntry>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_dashboard, container, false)

        tvMoodOfDay = view.findViewById(R.id.tvMoodOfDay)
        tvHabitPercent = view.findViewById(R.id.tvHabitPercent)
        progressHabit = view.findViewById(R.id.progressHabit)
        btnSettings = view.findViewById(R.id.btnSettings)

        storage = JournalStorage(requireContext())
        habitStorage = HabitsStorage(requireContext())

        journalList = storage.loadEntries()

        loadMoodOfDay()
        loadHabitCompletion()

        // ✅ Handle settings click (manual fragment transaction)
        btnSettings.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, SettingsFragement()) // container id from MainActivity
                .addToBackStack(null) // allow going back
                .commit()
        }

        return view
    }

    private fun loadMoodOfDay() {
        if (journalList.isNotEmpty()) {
            val latestEntry = journalList.first()
            tvMoodOfDay.text = when (latestEntry.mood) {
                "😀" -> "Happy 😀"
                "🙂" -> "Okay 🙂"
                "😐" -> "Neutral 😐"
                "😢" -> "Sad 😢"
                "🤩" -> "Excited 🤩"
                "😡" -> "Angry 😡"
                else -> latestEntry.mood
            }
        } else {
            tvMoodOfDay.text = "No mood logged"
        }
    }

    private fun loadHabitCompletion() {
        val habits = habitStorage.loadHabits()
        if (habits.isNotEmpty()) {
            val completed = habits.count { it.isCompleted }
            val total = habits.size
            val percent = (completed * 100) / total
            updateHabitProgress(percent)
        } else {
            updateHabitProgress(0)
        }
    }

    private fun updateHabitProgress(percent: Int) {
        tvHabitPercent.text = "$percent%"
        progressHabit.progress = percent
    }
}
