package com.example.mindcareapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcareapp.R
import com.example.mindcareapp.adapters.JournalAdapter
import com.example.mindcareapp.models.JournalEntry
import com.example.mindcareapp.utils.JournalStorage
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {

    private lateinit var etNote: EditText
    private lateinit var rvJournal: RecyclerView
    private lateinit var adapter: JournalAdapter
    private lateinit var storage: JournalStorage
    private var journalList = mutableListOf<JournalEntry>()
    private var selectedMood = "😀"

    // Mood buttons
    private lateinit var moodHappy: TextView
    private lateinit var moodOkay: TextView
    private lateinit var moodNeutral: TextView
    private lateinit var moodSad: TextView
    private lateinit var moodExcited: TextView
    private lateinit var moodAngry: TextView

    // Mood Chart
    private lateinit var moodChart: LineChart

    // Avg Mood Card Views
    private lateinit var tvAvgMood: TextView
    private lateinit var tvMoodChange: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood_journal, container, false)

        etNote = view.findViewById(R.id.etNote)
        rvJournal = view.findViewById(R.id.rvJournalEntries)
        moodChart = view.findViewById(R.id.moodChart)
        storage = JournalStorage(requireContext())

        moodHappy = view.findViewById(R.id.moodHappy)
        moodOkay = view.findViewById(R.id.moodOkay)
        moodNeutral = view.findViewById(R.id.moodNeutral)
        moodSad = view.findViewById(R.id.moodSad)
        moodExcited = view.findViewById(R.id.moodExcited)
        moodAngry = view.findViewById(R.id.moodAngry)

        // Avg Mood Card
        tvAvgMood = view.findViewById(R.id.tvAvgMood)
        tvMoodChange = view.findViewById(R.id.tvMoodChange)

        journalList = storage.loadEntries()

        // Adapter with delete callback
        adapter = JournalAdapter(journalList) { entryToDelete ->
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Entry")
                .setMessage("Are you sure you want to delete this entry?")
                .setPositiveButton("Delete") { _, _ ->
                    journalList.remove(entryToDelete)
                    adapter.updateData(journalList)
                    storage.saveEntries(journalList)
                    updateMoodChart()
                    updateAverageMood()
                    Toast.makeText(requireContext(), "Entry deleted", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        rvJournal.layoutManager = LinearLayoutManager(requireContext())
        rvJournal.adapter = adapter

        setupMoodChart()

        // Mood click listeners
        moodHappy.setOnClickListener { selectMood("😀", moodHappy) }
        moodOkay.setOnClickListener { selectMood("🙂", moodOkay) }
        moodNeutral.setOnClickListener { selectMood("😐", moodNeutral) }
        moodSad.setOnClickListener { selectMood("😢", moodSad) }
        moodExcited.setOnClickListener { selectMood("🤩", moodExcited) }
        moodAngry.setOnClickListener { selectMood("😡", moodAngry) }

        // Save button
        view.findViewById<View>(R.id.btnSaveMood).setOnClickListener {
            val note = etNote.text.toString().trim()

            if (note.isEmpty()) {
                Toast.makeText(requireContext(), "Please write a note!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val time = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date())

            val newEntry = JournalEntry(
                id = journalList.size + 1,
                mood = selectedMood,
                note = note,
                time = time
            )
            journalList.add(0, newEntry)
            adapter.updateData(journalList)
            storage.saveEntries(journalList)
            etNote.text.clear()

            updateMoodChart()
            updateAverageMood()
            Toast.makeText(requireContext(), "Mood saved!", Toast.LENGTH_SHORT).show()
        }

        updateMoodChart()
        updateAverageMood()
        return view
    }

    private fun selectMood(mood: String, selectedView: TextView) {
        selectedMood = mood

        // Reset all moods
        moodHappy.setBackgroundResource(android.R.color.transparent)
        moodOkay.setBackgroundResource(android.R.color.transparent)
        moodNeutral.setBackgroundResource(android.R.color.transparent)
        moodSad.setBackgroundResource(android.R.color.transparent)
        moodExcited.setBackgroundResource(android.R.color.transparent)
        moodAngry.setBackgroundResource(android.R.color.transparent)

        // Highlight selected
        selectedView.setBackgroundResource(R.drawable.bg_input)
    }

    private fun setupMoodChart() {
        moodChart.axisRight.isEnabled = false
        moodChart.description.isEnabled = false
        moodChart.setTouchEnabled(false)

        val xAxis = moodChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        )

        val yAxis = moodChart.axisLeft
        yAxis.axisMinimum = 0f
        yAxis.axisMaximum = 5f
        yAxis.granularity = 1f

        yAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return when (value.toInt()) {
                    0 -> "😡"
                    1 -> "😢"
                    2 -> "😐"
                    3 -> "🙂"
                    4 -> "😀"
                    5 -> "🤩"
                    else -> ""
                }
            }
        }
    }

    private fun updateMoodChart() {
        val moodMap = mapOf(
            "😡" to 0f,
            "😢" to 1f,
            "😐" to 2f,
            "🙂" to 3f,
            "😀" to 4f,
            "🤩" to 5f
        )

        val entries = mutableListOf<Entry>()
        val sdf = SimpleDateFormat("EEE", Locale.getDefault())
        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

        days.forEachIndexed { index, day ->
            val moodsForDay = journalList.filter {
                sdf.format(
                    SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
                        .parse(it.time) ?: Date()
                ) == day
            }.mapNotNull { moodMap[it.mood] }

            val avgMood = if (moodsForDay.isNotEmpty()) moodsForDay.average().toFloat() else 0f
            entries.add(Entry(index.toFloat(), avgMood))
        }

        val dataSet = LineDataSet(entries, "Mood Trend")
        dataSet.color = resources.getColor(R.color.green, null)
        dataSet.setCircleColor(resources.getColor(R.color.green, null))
        dataSet.lineWidth = 2f
        dataSet.circleRadius = 4f
        dataSet.setDrawValues(false)

        moodChart.data = LineData(dataSet)
        moodChart.invalidate()
    }

    private fun updateAverageMood() {
        if (journalList.isEmpty()) {
            tvAvgMood.text = "No Data"
            tvMoodChange.text = "Last 7 Days"
            return
        }

        val moodMap = mapOf(
            "😡" to 0,
            "😢" to 1,
            "😐" to 2,
            "🙂" to 3,
            "😀" to 4,
            "🤩" to 5
        )

        // Last 7 entries
        val last7 = journalList.take(7).mapNotNull { moodMap[it.mood] }
        val avg = if (last7.isNotEmpty()) last7.average() else 0.0

        val moodText = when (avg.toInt()) {
            5 -> "Super Excited"
            4 -> "Feeling Great"
            3 -> "Feeling Good"
            2 -> "Neutral"
            1 -> "Feeling Low"
            0 -> "Angry"
            else -> "No Data"
        }

        tvAvgMood.text = moodText

        // Compare with previous 7
        val prev7 = if (journalList.size > 7) {
            journalList.drop(7).take(7).mapNotNull { moodMap[it.mood] }
        } else emptyList()

        if (prev7.isNotEmpty()) {
            val prevAvg = prev7.average()
            val change = ((avg - prevAvg) / prevAvg * 100).toInt()
            val sign = if (change >= 0) "+" else ""
            tvMoodChange.text = "Last 7 Days $sign$change%"
            tvMoodChange.setTextColor(
                if (change >= 0) resources.getColor(R.color.green, null)
                else resources.getColor(R.color.red, null)
            )
        } else {
            tvMoodChange.text = "Last 7 Days"
            tvMoodChange.setTextColor(resources.getColor(R.color.dark_gray, null))
        }
    }
}
