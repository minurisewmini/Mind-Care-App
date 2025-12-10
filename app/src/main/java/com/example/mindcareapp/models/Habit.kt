package com.example.mindcareapp.models

data class Habit(
    val id: Int,
    val name: String,
    val time: String,
    var isCompleted: Boolean = false
)
