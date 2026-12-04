package com.example.tasksapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.tasksapp.data.local.AppDatabase
import com.example.tasksapp.data.repository.DataStoreSettingsRepository
import com.example.tasksapp.data.repository.RoomTaskRepository
import com.example.tasksapp.data.repository.SettingsRepository
import com.example.tasksapp.data.repository.TaskRepository

private val Context.tasksSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tasks_settings",
)

interface AppContainer {
    val taskRepository: TaskRepository
    val settingsRepository: SettingsRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val appContext = context.applicationContext

    private val database by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "tasks_database").build()
    }

    private val dataStore: DataStore<Preferences> = appContext.tasksSettingsDataStore

    override val taskRepository: TaskRepository by lazy {
        RoomTaskRepository(database.taskDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        DataStoreSettingsRepository(dataStore)
    }
}
