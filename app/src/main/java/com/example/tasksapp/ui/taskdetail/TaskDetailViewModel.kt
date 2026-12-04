package com.example.tasksapp.ui.taskdetail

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

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState
    data class Success(val task: Task) : TaskDetailUiState
    data class Error(val message: String) : TaskDetailUiState
    data object Deleted : TaskDetailUiState
}

class TaskDetailViewModel(
    private val taskId: Long,
    private val taskRepository: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskDetailUiState>(TaskDetailUiState.Loading)
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = TaskDetailUiState.Loading
            _uiState.value = try {
                val task = taskRepository.getTask(taskId)
                if (task != null) {
                    TaskDetailUiState.Success(task)
                } else {
                    TaskDetailUiState.Error("Задача не найдена")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                TaskDetailUiState.Error(e.userMessage())
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            val task = (uiState.value as? TaskDetailUiState.Success)?.task ?: return@launch
            try {
                taskRepository.deleteTask(task)
                _uiState.value = TaskDetailUiState.Deleted
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = TaskDetailUiState.Error(e.userMessage())
            }
        }
    }

    companion object {
        fun factory(container: AppContainer, taskId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TaskDetailViewModel(
                    taskId = taskId,
                    taskRepository = container.taskRepository,
                )
            }
        }
    }
}
