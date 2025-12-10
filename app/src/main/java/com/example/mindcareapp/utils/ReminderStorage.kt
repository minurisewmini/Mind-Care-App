package com.example.mindcareapp.utils

import android.content.Context
import com.example.mindcareapp.models.Reminder
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ReminderStorage(context: Context) {
    private val prefs = context.getSharedPreferences("reminders_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveReminders(reminders: List<Reminder>) {
        val json = gson.toJson(reminders)
        prefs.edit().putString("reminders_list", json).apply()
    }

    fun loadReminders(): MutableList<Reminder> {
        val json = prefs.getString("reminders_list", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Reminder>>() {}.type
        return gson.fromJson(json, type)
    }
}
