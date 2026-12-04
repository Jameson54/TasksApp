package com.example.tasksapp.domain.model

import java.time.LocalDate

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String,
    val date: LocalDate,
    val timeMinutes: Int,
)
