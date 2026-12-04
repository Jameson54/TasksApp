package com.example.tasksapp.ui.taskedit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.tasksapp.R
import com.example.tasksapp.ui.common.ErrorState
import com.example.tasksapp.ui.common.LoadingIndicator
import com.example.tasksapp.ui.common.formatDate
import com.example.tasksapp.ui.common.formatTime
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    uiState: TaskEditUiState,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onRetry: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (Int) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    LaunchedEffect(uiState) {
        if (uiState is TaskEditUiState.Saved) onSaved()
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if ((uiState as? TaskEditUiState.Editor)?.isEditing == true) {
                                R.string.edit_task
                            } else {
                                R.string.new_task
                            },
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (uiState is TaskEditUiState.Editor) {
                        IconButton(onClick = onSave) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = stringResource(R.string.save),
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        when (val state = uiState) {
            TaskEditUiState.Loading, TaskEditUiState.Saved ->
                LoadingIndicator(modifier = Modifier.padding(padding).fillMaxSize())

            is TaskEditUiState.Error -> ErrorState(
                message = state.message,
                onRetry = onRetry,
                modifier = Modifier.padding(padding).fillMaxSize(),
            )

            is TaskEditUiState.Editor -> {
                Column(
                    modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize(),
                ) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = onTitleChange,
                        label = { Text(stringResource(R.string.title_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = state.error != null,
                    )
                    if (state.error != null) {
                        Text(
                            text = state.error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = state.description,
                        onValueChange = onDescriptionChange,
                        label = { Text(stringResource(R.string.description_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = {
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                onDateChange(LocalDate.of(year, month + 1, dayOfMonth))
                            },
                            state.date.year,
                            state.date.monthValue - 1,
                            state.date.dayOfMonth,
                        ).show()
                    }) {
                        Text(stringResource(R.string.date_label, formatDate(state.date)))
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute -> onTimeChange(hour * 60 + minute) },
                            state.timeMinutes / 60,
                            state.timeMinutes % 60,
                            true,
                        ).show()
                    }) {
                        Text(stringResource(R.string.time_label, formatTime(state.timeMinutes)))
                    }
                }
            }
        }
    }
}
