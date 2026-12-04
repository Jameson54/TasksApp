package com.example.tasksapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.tasksapp.ui.navigation.TasksApp
import com.example.tasksapp.ui.navigation.rememberAppContainer
import com.example.tasksapp.ui.theme.TasksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TasksTheme {
                TasksApp(container = rememberAppContainer())
            }
        }
    }
}
