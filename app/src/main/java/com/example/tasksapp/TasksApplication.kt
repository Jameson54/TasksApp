package com.example.tasksapp

import android.app.Application
import com.example.tasksapp.data.AppContainer
import com.example.tasksapp.data.DefaultAppContainer

class TasksApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
