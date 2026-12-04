package com.example.tasksapp

import com.example.tasksapp.data.local.TaskEntity
import com.example.tasksapp.data.repository.RoomTaskRepository
import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.fake.FakeTaskDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RoomTaskRepositoryTest {

    private val date = LocalDate.of(2026, 11, 20)

    @Test
    fun observeTasks_appliesSortOrderFromRepository() = runTest {
        val dao = FakeTaskDao()
        dao.upsert(TaskEntity(id = 1, title = "Борис", description = "", date = date.toString(), timeMinutes = 600))
        dao.upsert(TaskEntity(id = 2, title = "Анна", description = "", date = date.toString(), timeMinutes = 900))
        val repository = RoomTaskRepository(dao)

        val dateAsc = repository.observeTasks(date, SortOrder.DATE_ASC).first()
        assertEquals(listOf(1L, 2L), dateAsc.map { it.id })

        val dateDesc = repository.observeTasks(date, SortOrder.DATE_DESC).first()
        assertEquals(listOf(2L, 1L), dateDesc.map { it.id })

        val alphabetical = repository.observeTasks(date, SortOrder.ALPHABETICAL).first()
        assertEquals(listOf(2L, 1L), alphabetical.map { it.id })
    }

    @Test
    fun observeTasks_filtersBySelectedDate() = runTest {
        val dao = FakeTaskDao()
        dao.upsert(TaskEntity(id = 1, title = "Сегодня", description = "", date = date.toString(), timeMinutes = 480))
        dao.upsert(TaskEntity(id = 2, title = "Завтра", description = "", date = date.plusDays(1).toString(), timeMinutes = 480))
        val repository = RoomTaskRepository(dao)

        val tasks = repository.observeTasks(date, SortOrder.DATE_ASC).first()

        assertEquals(1, tasks.size)
        assertEquals("Сегодня", tasks.first().title)
        assertEquals(date, tasks.first().date)
    }

    @Test
    fun saveAndDeleteTask_workThroughRepository() = runTest {
        val dao = FakeTaskDao()
        val repository = RoomTaskRepository(dao)

        repository.saveTask(com.example.tasksapp.domain.model.Task(
            title = "Новая задача",
            description = "Описание",
            date = date,
            timeMinutes = 540,
        ))
        val saved = repository.observeTasks(date, SortOrder.DATE_ASC).first().single()
        assertEquals("Новая задача", saved.title)

        repository.deleteTask(saved)
        assertEquals(0, repository.observeTasks(date, SortOrder.DATE_ASC).first().size)
    }
}
