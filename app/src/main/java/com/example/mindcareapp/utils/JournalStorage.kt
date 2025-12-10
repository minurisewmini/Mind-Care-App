package com.example.mindcareapp.utils

import android.content.Context
import com.example.mindcareapp.models.JournalEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class JournalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("journal_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveEntries(entries: List<JournalEntry>) {
        val json = gson.toJson(entries)
        prefs.edit().putString("journal_list", json).apply()
    }

    fun loadEntries(): MutableList<JournalEntry> {
        val json = prefs.getString("journal_list", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<JournalEntry>>() {}.type
        return gson.fromJson(json, type)
    }
}
