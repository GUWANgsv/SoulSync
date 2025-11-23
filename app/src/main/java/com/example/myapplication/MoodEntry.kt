package com.example.myapplication

data class MoodEntry(
    val id: String,
    val emoji: String,
    val moodName: String,
    val date: String,
    val time: String,
    val note: String = ""
)