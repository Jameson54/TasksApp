package com.example.tasksapp.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tasksapp.data.AppContainer
import com.example.tasksapp.data.repository.SettingsRepository
import com.example.tasksapp.data.repository.TaskRepository
import com.example.tasksapp.domain.model.SortOrder
import com.example.tasksapp.domain.model.Task
import com.example.tasksapp.ui.common.userMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
sealed interface TasksListUiState {
    data object Loading : TasksListUiState
    data class Success(
        val date: LocalDate,
        val sortOrder: SortOrder,
        val tasks: List<Task>,
    ) : TasksListUiState
    data class Error(val message: String) : TasksListUiState
}
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TasksListViewModel(
    private val taskRepository: TaskRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DATE_ASC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _retryTick = MutableStateFlow(0)

    val uiState: StateFlow<TasksListUiState> = combine(
        _selectedDate,
        _sortOrder,
        _retryTick,
    ) { date, sort, _ -> date to sort }
        .flatMapLatest { (date, sort) ->
            taskRepository.observeTasks(date, sort)
                .map<List<Task>, TasksListUiState> { tasks ->
                    TasksListUiState.Success(date, sort, tasks)
                }
                .catch { emit(TasksListUiState.Error(it.userMessage())) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, TasksListUiState.Loading)

    init {
        // Восстанавливаем сохранённые настройки (последняя дата и сортировка) из DataStore.
        viewModelScope.launch {
            settingsRepository.selectedDate.collect { _selectedDate.value = it }
        }
        viewModelScope.launch {
            settingsRepository.sortOrder.collect { _sortOrder.value = it }
        }
    }

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
        viewModelScope.launch { settingsRepository.setSelectedDate(date) }
    }

    fun onNextDay() = onDateSelected(_selectedDate.value.plusDays(1))

    fun onPreviousDay() = onDateSelected(_selectedDate.value.minusDays(1))

    fun onToday() = onDateSelected(LocalDate.now())

    fun onSortOrderSelected(sort: SortOrder) {
        _sortOrder.value = sort
        viewModelScope.launch { settingsRepository.setSortOrder(sort) }
    }

    fun retry() {
        _retryTick.value++
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TasksListViewModel(
                    taskRepository = container.taskRepository,
                    settingsRepository = container.settingsRepository,
                )
            }
        }
    }
}
