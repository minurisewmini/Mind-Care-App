package com.example.mindcareapp.models

data class JournalEntry(
    val id: Int,
    val mood: String,       // 😀 🙂 😐 😢
    val note: String,
    val time: String
)
