package com.example.tasksapp

import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.domain.model.Task
import com.example.tasksapp.fake.FakeSettingsRepository
import com.example.tasksapp.fake.FakeTaskRepository
import com.example.tasksapp.rules.TestDispatcherRule
import com.example.tasksapp.ui.tasks.TasksListUiState
import com.example.tasksapp.ui.tasks.TasksListViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class TasksListViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val today = LocalDate.of(2026, 11, 20)
    private val tomorrow = today.plusDays(1)

    private val first = Task(id = 1, title = "Борис", description = "", date = today, timeMinutes = 600)
    private val second = Task(id = 2, title = "Анна", description = "", date = today, timeMinutes = 900)
    private val tomorrowTask = Task(id = 3, title = "Завтра", description = "", date = tomorrow, timeMinutes = 480)

    @Test
    fun initialState_showsTasksForStoredDate() = runTest {
        val settings = FakeSettingsRepository()
        settings.setSelectedDate(today)
        val viewModel = TasksListViewModel(
            taskRepository = FakeTaskRepository(listOf(first, second, tomorrowTask)),
            settingsRepository = settings,
        )

        val state = viewModel.uiState.value as TasksListUiState.Success
        assertEquals(today, state.date)
        assertEquals(listOf(1L, 2L), state.tasks.map { it.id })
    }

    @Test
    fun changingDate_andSorting_updatesStateAndSettings() = runTest {
        val settings = FakeSettingsRepository()
        settings.setSelectedDate(today)
        val viewModel = TasksListViewModel(
            taskRepository = FakeTaskRepository(listOf(first, second, tomorrowTask)),
            settingsRepository = settings,
        )

        viewModel.onDateSelected(tomorrow)

        val byDate = viewModel.uiState.value as TasksListUiState.Success
        assertEquals(listOf(3L), byDate.tasks.map { it.id })
        assertEquals(tomorrow, settings.selectedDate.value)

        viewModel.onSortOrderSelected(SortOrder.ALPHABETICAL)

        assertEquals(SortOrder.ALPHABETICAL, settings.sortOrder.value)
        assertTrue(viewModel.uiState.value is TasksListUiState.Success)
    }

    @Test
    fun nextAndPreviousDay_navigateRelativeToSelectedDate() = runTest {
        val settings = FakeSettingsRepository()
        settings.setSelectedDate(today)
        val viewModel = TasksListViewModel(
            taskRepository = FakeTaskRepository(),
            settingsRepository = settings,
        )

        viewModel.onNextDay()
        assertEquals(tomorrow, viewModel.selectedDate.value)

        viewModel.onPreviousDay()
        assertEquals(today, viewModel.selectedDate.value)
    }
}
