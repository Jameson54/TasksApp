package com.example.tasksapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF80D0C7),
    onPrimary = Color(0xFF102A34),
    secondary = Color(0xFFFFB874),
    background = Color(0xFF102A34),
    surface = Color(0xFF173945),
    onSurface = Color(0xFFE8F2F1),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF13547A),
    onPrimary = Color.White,
    secondary = Color(0xFF00857A),
    background = Color(0xFFF4F7F8),
    surface = Color.White,
    onSurface = Color(0xFF102A34),
)

@Composable
fun TasksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}
