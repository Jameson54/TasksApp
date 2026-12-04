package com.example.tasksapp

import com.example.tasksapp.domain.model.Task
import com.example.tasksapp.fake.FakeTaskRepository
import com.example.tasksapp.rules.TestDispatcherRule
import com.example.tasksapp.ui.taskdetail.TaskDetailUiState
import com.example.tasksapp.ui.taskdetail.TaskDetailViewModel
import com.example.tasksapp.ui.taskedit.TaskEditUiState
import com.example.tasksapp.ui.taskedit.TaskEditViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TaskViewModelsTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val date = LocalDate.of(2026, 11, 20)
    private val task = Task(id = 1, title = "Пilot", description = "Описание", date = date, timeMinutes = 540)

    @Test
    fun detailViewModel_loadsAndDeletesTask() = runTest {
        val repository = FakeTaskRepository(listOf(task))
        val viewModel = TaskDetailViewModel(1, repository)

        val loaded = viewModel.uiState.value as TaskDetailUiState.Success
        assertEquals(task, loaded.task)

        viewModel.delete()
        assertTrue(viewModel.uiState.value is TaskDetailUiState.Deleted)
        assertEquals(0, repository.observeTasks(date, com.example.tasksapp.domain.model.SortOrder.DATE_ASC)
            .first().size)
    }

    @Test
    fun editViewModel_validatesTitleAndSavesTask() = runTest {
        val repository = FakeTaskRepository()
        val viewModel = TaskEditViewModel(0, date, repository)
        val editor = viewModel.uiState.value as TaskEditUiState.Editor

        viewModel.onSave()
        assertEquals("Введите название задачи", (viewModel.uiState.value as TaskEditUiState.Editor).error)

        viewModel.onTitleChange("Новая задача")
        viewModel.onDescriptionChange("Текст")
        viewModel.onTimeChange(600)
        viewModel.onSave()

        assertTrue(viewModel.uiState.value is TaskEditUiState.Saved)
        val saved = repository.observeTasks(date, com.example.tasksapp.domain.model.SortOrder.DATE_ASC)
            .first().single()
        assertEquals("Новая задача", saved.title)
        assertEquals(600, saved.timeMinutes)
    }
}
