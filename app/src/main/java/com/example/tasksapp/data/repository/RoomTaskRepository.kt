package com.example.tasksapp.data.repository

import com.example.tasksapp.data.local.TaskDao
import com.example.tasksapp.data.local.toDomain
import com.example.tasksapp.data.local.toEntity
import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class RoomTaskRepository(
    private val taskDao: TaskDao,
) : TaskRepository {

    override fun observeTasks(date: LocalDate, sortOrder: SortOrder): Flow<List<Task>> {
        val dateKey = date.toString()
        val flow = when (sortOrder) {
            SortOrder.DATE_ASC -> taskDao.observeDateAsc(dateKey)
            SortOrder.DATE_DESC -> taskDao.observeDateDesc(dateKey)
            SortOrder.ALPHABETICAL -> taskDao.observeAlphabetical(dateKey)
        }
        return flow.map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun getTask(id: Long): Task? = taskDao.getById(id)?.toDomain()

    override suspend fun saveTask(task: Task) {
        val existing = if (task.id != 0L) taskDao.getById(task.id) else null
        val entity = task.toEntity()
        if (existing != null) {
            taskDao.upsert(entity)
        } else {
            taskDao.insert(entity)
        }
    }

    override suspend fun deleteTask(task: Task) = taskDao.delete(task.toEntity())
}
