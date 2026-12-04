package com.example.tasksapp.fake

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import com.example.tasksapp.data.local.TaskDao
import com.example.tasksapp.data.local.TaskEntity
import com.example.tasksapp.data.repository.SettingsRepository
import com.example.tasksapp.data.repository.TaskRepository
import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FakeTaskDao : TaskDao {

    private val tasks = MutableStateFlow<List<TaskEntity>>(emptyList())

    override fun observeDateAsc(date: String): Flow<List<TaskEntity>> = observe(
        date,
        compareBy<TaskEntity> { it.timeMinutes }.thenBy { it.id },
    )

    override fun observeDateDesc(date: String): Flow<List<TaskEntity>> = observe(
        date,
        compareByDescending<TaskEntity> { it.timeMinutes }.thenByDescending { it.id },
    )

    override fun observeAlphabetical(date: String): Flow<List<TaskEntity>> = observe(
        date,
        compareBy<TaskEntity> { it.title.lowercase() }.thenBy { it.timeMinutes },
    )

    private fun observe(
        date: String,
        comparator: Comparator<TaskEntity>,
    ): Flow<List<TaskEntity>> = tasks.map { all ->
        all.filter { it.date == date }.sortedWith(comparator)
    }

    override suspend fun getById(id: Long): TaskEntity? = tasks.value.firstOrNull { it.id == id }

    override suspend fun upsert(task: TaskEntity) {
        tasks.value = tasks.value.filterNot { it.id == task.id } + task
    }

    override suspend fun insert(task: TaskEntity): Long {
        val newId = (tasks.value.maxOfOrNull { it.id } ?: 0L) + 1
        tasks.value = tasks.value + task.copy(id = newId)
        return newId
    }

    override suspend fun delete(task: TaskEntity) {
        tasks.value = tasks.value.filterNot { it.id == task.id }
    }
}

class FakePreferencesDataStore : DataStore<Preferences> {

    private val state = MutableStateFlow(preferencesOf())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}

class FakeTaskRepository(initialTasks: List<Task> = emptyList()) : TaskRepository {

    private val tasks = MutableStateFlow(initialTasks)

    override fun observeTasks(date: LocalDate, sortOrder: SortOrder): Flow<List<Task>> =
        tasks.map { all ->
            val forDate = all.filter { it.date == date }
            when (sortOrder) {
                SortOrder.DATE_ASC -> forDate.sortedWith(compareBy<Task> { it.timeMinutes }.thenBy { it.id })
                SortOrder.DATE_DESC -> forDate.sortedWith(compareByDescending<Task> { it.timeMinutes }.thenByDescending { it.id })
                SortOrder.ALPHABETICAL -> forDate.sortedWith(compareBy<Task> { it.title.lowercase() })
            }
        }

    override suspend fun getTask(id: Long): Task? = tasks.value.firstOrNull { it.id == id }

    override suspend fun saveTask(task: Task) {
        tasks.value = if (task.id == 0L) {
            val newId = (tasks.value.maxOfOrNull { it.id } ?: 0L) + 1
            tasks.value + task.copy(id = newId)
        } else {
            tasks.value.filterNot { it.id == task.id } + task
        }
    }

    override suspend fun deleteTask(task: Task) {
        tasks.value = tasks.value.filterNot { it.id == task.id }
    }
}

class FakeSettingsRepository : SettingsRepository {

    override val selectedDate = MutableStateFlow(LocalDate.now())
    override val sortOrder = MutableStateFlow(SortOrder.DATE_ASC)

    override suspend fun setSelectedDate(date: LocalDate) {
        selectedDate.value = date
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        this.sortOrder.value = sortOrder
    }
}
