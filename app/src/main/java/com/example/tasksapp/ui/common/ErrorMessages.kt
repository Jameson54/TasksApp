package com.example.tasksapp.ui.common

fun Throwable.userMessage(): String = message?.takeIf { it.isNotBlank() } ?: "Неизвестная ошибка"
