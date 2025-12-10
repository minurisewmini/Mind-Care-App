package com.example.mindcareapp.models

data class Reminder(
    val id: Int,
    val title: String,
    val time: String,
    var isEnabled: Boolean,
    val iconResId: Int
)
