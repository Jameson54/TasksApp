package com.example.tasksapp.data.repository

import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.domain.model.Task
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TaskRepository {
    fun observeTasks(date: LocalDate, sortOrder: SortOrder): Flow<List<Task>>
    suspend fun getTask(id: Long): Task?
    suspend fun saveTask(task: Task)
    suspend fun deleteTask(task: Task)
}
