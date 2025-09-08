package com.example.habittracker

data class Habit(
    val id: Long,
    val name: String,
    var isCompleted: Boolean,
    var streak: Int
)
