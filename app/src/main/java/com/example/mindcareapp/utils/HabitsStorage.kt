package com.example.mindcareapp.utils

import android.content.Context
import com.example.mindcareapp.models.Habit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitsStorage(context: Context) {
    private val prefs = context.getSharedPreferences("habits_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString("habits_list", json).apply()
    }

    fun loadHabits(): MutableList<Habit> {
        val json = prefs.getString("habits_list", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Habit>>() {}.type
        return gson.fromJson(json, type)
    }
}
