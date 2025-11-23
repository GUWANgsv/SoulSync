package com.example.myapplication

data class Habit(
    val id: String,
    var name: String,
    var icon: String,
    var completedDates: MutableList<String> = mutableListOf(),
    val createdDate: String
)