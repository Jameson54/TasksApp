package com.example.tasksapp.data.repository

import com.example.tasksapp.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
interface SettingsRepository {
    val selectedDate: Flow<LocalDate>
    val sortOrder: Flow<SortOrder>

    suspend fun setSelectedDate(date: LocalDate)
    suspend fun setSortOrder(sortOrder: SortOrder)
}
