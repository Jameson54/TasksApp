package com.example.tasksapp.ui.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ruLocale = Locale("ru")
private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", ruLocale)

fun formatDate(date: LocalDate): String = date.format(fullDateFormatter)

fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

fun formatTime(minutesOfDay: Int): String = String.format(
    ruLocale,
    "%02d:%02d",
    minutesOfDay / 60,
    minutesOfDay % 60,
)
