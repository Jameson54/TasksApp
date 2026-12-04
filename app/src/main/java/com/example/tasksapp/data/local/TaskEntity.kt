package com.example.tasksapp.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tasksapp.domain.model.Task
import java.time.LocalDate

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    @ColumnInfo(name = "task_date") val date: String, // ISO: yyyy-MM-dd
    @ColumnInfo(name = "time_minutes") val timeMinutes: Int,
)

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    date = LocalDate.parse(date),
    timeMinutes = timeMinutes,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    date = date.toString(),
    timeMinutes = timeMinutes,
)
