package com.example.tasksapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE task_date = :date ORDER BY time_minutes ASC, id ASC")
    fun observeDateAsc(date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE task_date = :date ORDER BY time_minutes DESC, id DESC")
    fun observeDateDesc(date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE task_date = :date ORDER BY title COLLATE NOCASE ASC, time_minutes ASC")
    fun observeAlphabetical(date: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TaskEntity?

    @Upsert
    suspend fun upsert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Delete
    suspend fun delete(task: TaskEntity)
}
