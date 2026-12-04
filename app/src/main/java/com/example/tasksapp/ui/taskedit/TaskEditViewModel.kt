package com.example.tasksapp.ui.taskedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tasksapp.data.AppContainer
import com.example.tasksapp.data.repository.TaskRepository
import com.example.tasksapp.domain.model.Task
import com.example.tasksapp.ui.common.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface TaskEditUiState {
    data object Loading : TaskEditUiState
    data class Editor(
        val title: String,
        val description: String,
        val date: LocalDate,
        val timeMinutes: Int,
        val isEditing: Boolean,
        val error: String? = null,
    ) : TaskEditUiState
    data object Saved : TaskEditUiState
    data class Error(val message: String) : TaskEditUiState
}

class TaskEditViewModel(
    private val taskId: Long,
    private val initialDate: LocalDate,
    private val taskRepository: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskEditUiState>(TaskEditUiState.Loading)
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    init {
        if (taskId == 0L) {
            _uiState.value = emptyEditor(isEditing = false)
        } else {
            load()
        }
    }

    private fun emptyEditor(isEditing: Boolean) = TaskEditUiState.Editor(
        title = "",
        description = "",
        date = initialDate,
        timeMinutes = DEFAULT_TIME_MINUTES,
        isEditing = isEditing,
    )

    fun reload() {
        if (taskId == 0L) {
            _uiState.value = emptyEditor(isEditing = false)
        } else {
            load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = TaskEditUiState.Loading
            _uiState.value = try {
                val task = taskRepository.getTask(taskId)
                if (task != null) {
                    TaskEditUiState.Editor(
                        title = task.title,
                        description = task.description,
                        date = task.date,
                        timeMinutes = task.timeMinutes,
                        isEditing = true,
                    )
                } else {
                    TaskEditUiState.Error("Задача не найдена")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                TaskEditUiState.Error(e.userMessage())
            }
        }
    }

    fun onTitleChange(value: String) = updateEditor { copy(title = value, error = null) }

    fun onDescriptionChange(value: String) = updateEditor { copy(description = value, error = null) }

    fun onDateChange(value: LocalDate) = updateEditor { copy(date = value, error = null) }

    fun onTimeChange(minutesOfDay: Int) = updateEditor { copy(timeMinutes = minutesOfDay, error = null) }

    private fun updateEditor(transform: TaskEditUiState.Editor.() -> TaskEditUiState.Editor) {
        val current = _uiState.value as? TaskEditUiState.Editor ?: return
        _uiState.value = current.transform()
    }

    fun onSave() {
        val current = _uiState.value as? TaskEditUiState.Editor ?: return
        if (current.title.isBlank()) {
            _uiState.value = current.copy(error = "Введите название задачи")
            return
        }
        viewModelScope.launch {
            val task = Task(
                id = if (current.isEditing) taskId else 0,
                title = current.title.trim(),
                description = current.description.trim(),
                date = current.date,
                timeMinutes = current.timeMinutes,
            )
            _uiState.value = try {
                taskRepository.saveTask(task)
                TaskEditUiState.Saved
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                TaskEditUiState.Error(e.userMessage())
            }
        }
    }

    companion object {
        private const val DEFAULT_TIME_MINUTES = 9 * 60

        fun factory(
            container: AppContainer,
            taskId: Long,
            initialDate: LocalDate,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TaskEditViewModel(
                    taskId = taskId,
                    initialDate = initialDate,
                    taskRepository = container.taskRepository,
                )
            }
        }
    }
}
