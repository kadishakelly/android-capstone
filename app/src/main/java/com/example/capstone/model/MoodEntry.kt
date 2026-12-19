package com.example.capstone.model

data class MoodEntry(
    val id: String = "",
    val mood: String = "",
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)