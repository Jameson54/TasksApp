package com.example.tasksapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tasksapp.TasksApplication
import com.example.tasksapp.data.AppContainer
import com.example.tasksapp.ui.taskdetail.TaskDetailScreen
import com.example.tasksapp.ui.taskdetail.TaskDetailViewModel
import com.example.tasksapp.ui.taskedit.TaskEditScreen
import com.example.tasksapp.ui.taskedit.TaskEditViewModel
import com.example.tasksapp.ui.tasks.TasksListScreen
import com.example.tasksapp.ui.tasks.TasksListViewModel
import java.time.LocalDate

private const val ROUTE_TASKS = "tasks"
private const val ROUTE_DETAIL = "task_detail/{taskId}"
private const val ROUTE_EDIT = "task_edit/{taskId}/{date}"

@Composable
fun TasksApp(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = ROUTE_TASKS) {
        composable(ROUTE_TASKS) {
            val viewModel: TasksListViewModel = viewModel(
                factory = TasksListViewModel.factory(container),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
            val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

            TasksListScreen(
                uiState = uiState,
                selectedDate = selectedDate,
                sortOrder = sortOrder,
                onDateSelected = viewModel::onDateSelected,
                onSortOrderSelected = viewModel::onSortOrderSelected,
                onAddTask = { navController.navigate("task_edit/0/$selectedDate") },
                onTaskClick = { id -> navController.navigate("task_detail/$id") },
                onRetry = viewModel::retry,
            )
        }

        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.LongType }),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: 0L
            val viewModel: TaskDetailViewModel = viewModel(
                factory = TaskDetailViewModel.factory(container, taskId),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TaskDetailScreen(
                uiState = uiState,
                onBack = { navController.navigateUp() },
                onEdit = { id ->
                    val date = (uiState as? com.example.tasksapp.ui.taskdetail.TaskDetailUiState.Success)
                        ?.task?.date ?: LocalDate.now()
                    navController.navigate("task_edit/$id/$date")
                },
                onDelete = viewModel::delete,
                onRetry = viewModel::load,
            )
        }

        composable(
            route = ROUTE_EDIT,
            arguments = listOf(
                navArgument("taskId") { type = NavType.LongType },
                navArgument("date") { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: 0L
            val date = runCatching {
                LocalDate.parse(backStackEntry.arguments?.getString("date").orEmpty())
            }.getOrDefault(LocalDate.now())

            val viewModel: TaskEditViewModel = viewModel(
                factory = TaskEditViewModel.factory(container, taskId, date),
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            TaskEditScreen(
                uiState = uiState,
                onBack = { navController.navigateUp() },
                onSaved = { navController.navigateUp() },
                onRetry = viewModel::reload,
                onTitleChange = viewModel::onTitleChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onDateChange = viewModel::onDateChange,
                onTimeChange = viewModel::onTimeChange,
                onSave = viewModel::onSave,
            )
        }
    }
}

@Composable
fun rememberAppContainer(): AppContainer =
    (LocalContext.current.applicationContext as TasksApplication).container
