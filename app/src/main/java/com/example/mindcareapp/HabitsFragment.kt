package com.example.mindcareapp.ui

import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcareapp.R
import com.example.mindcareapp.adapters.HabitAdapter
import com.example.mindcareapp.models.Habit
import com.example.mindcareapp.utils.HabitsStorage

class HabitsFragment : Fragment() {

    private lateinit var rvHabits: RecyclerView
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var storage: HabitsStorage
    private var habitList = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)

        // Initialize local storage helper
        storage = HabitsStorage(requireContext())

        // Load saved habits (if empty, add sample ones)
        habitList = storage.loadHabits().toMutableList()
        if (habitList.isEmpty()) {
            habitList.add(Habit(1, "Meditation", "Morning", false))
            habitList.add(Habit(2, "Reading", "Evening", true))
            habitList.add(Habit(3, "Exercise", "Afternoon", false))
            storage.saveHabits(habitList)
        }

        // Setup RecyclerView
        rvHabits = view.findViewById(R.id.rvHabits)
        rvHabits.layoutManager = LinearLayoutManager(requireContext())

        // Adapter setup
        habitAdapter = HabitAdapter(
            habits = habitList,
            onHabitToggled = { updatedHabit ->
                val index = habitList.indexOfFirst { it.id == updatedHabit.id }
                if (index != -1) {
                    habitList[index] = updatedHabit
                    storage.saveHabits(habitList)
                }
                Toast.makeText(requireContext(), "Toggled: ${updatedHabit.name}", Toast.LENGTH_SHORT).show()
            },
            onEditHabit = { habit, position ->
                showEditHabitDialog(habit, position)
            },
            onDeleteHabit = { habit, position ->
                // ✅ Safe delete
                if (position in habitList.indices) {
                    habitList.removeAt(position)
                    habitAdapter.updateData(habitList)
                    storage.saveHabits(habitList)
                    Toast.makeText(requireContext(), "Deleted ${habit.name}", Toast.LENGTH_SHORT).show()
                }
            }
        )

        rvHabits.adapter = habitAdapter

        // ➕ Add Habit button
        view.findViewById<View>(R.id.btnAddHabit).setOnClickListener {
            showAddHabitDialog()
        }

        return view
    }

    // -----------------------------
    // 🔹 Edit Habit Dialog
    // -----------------------------
    private fun showEditHabitDialog(habit: Habit, position: Int) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_habit, null)

        val etHabitName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etHabitTime = dialogView.findViewById<EditText>(R.id.etHabitTime)

        etHabitName.setText(habit.name)
        etHabitTime.setText(habit.time)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val updatedHabit = habit.copy(
                    name = etHabitName.text.toString().trim(),
                    time = etHabitTime.text.toString().trim()
                )
                if (position in habitList.indices) {
                    habitList[position] = updatedHabit
                    habitAdapter.updateData(habitList)
                    storage.saveHabits(habitList)
                    Toast.makeText(requireContext(), "Updated ${updatedHabit.name}", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // -----------------------------
    // 🔹 Add Habit Dialog
    // -----------------------------
    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_habit, null)

        val etHabitName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etHabitTime = dialogView.findViewById<EditText>(R.id.etHabitTime)

        AlertDialog.Builder(requireContext())
            .setTitle("Add Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = etHabitName.text.toString().trim()
                val time = etHabitTime.text.toString().trim()

                if (name.isNotEmpty() && time.isNotEmpty()) {
                    val newHabit = Habit(
                        id = if (habitList.isEmpty()) 1 else habitList.maxOf { it.id } + 1,
                        name = name,
                        time = time,
                        isCompleted = false
                    )
                    habitList.add(newHabit)
                    habitAdapter.updateData(habitList)
                    storage.saveHabits(habitList)
                    Toast.makeText(requireContext(), "Added $name", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
