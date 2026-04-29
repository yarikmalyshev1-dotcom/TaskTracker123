package com.example.tasktracker

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tasktracker.data.TaskDatabase
import com.example.tasktracker.data.TaskRepository
import com.example.tasktracker.ui.screens.*
import com.example.tasktracker.ui.theme.TaskTrackerTheme
import com.example.tasktracker.viewmodel.TaskViewModel
import com.example.tasktracker.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }

        val database = TaskDatabase.getDatabase(this)
        val repository = TaskRepository(database.taskDao())

        setContent {
            TaskTrackerTheme {
                TaskTrackerApp(repository)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskTrackerApp(repository: TaskRepository) {
    var isDarkTheme by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

    val factory = TaskViewModelFactory(repository)
    val taskViewModel: TaskViewModel = viewModel(factory = factory)

    TaskTrackerTheme(darkTheme = isDarkTheme) {
        if (showSettings) {
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onThemeChange = { isDarkTheme = it },
                onBack = { showSettings = false }
            )
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("TaskTracker") },
                        actions = {
                            IconButton(onClick = { showSettings = true }) {
                                Icon(Icons.Default.Settings, contentDescription = "Настройки")
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.List, contentDescription = "Задачи") },
                            label = { Text("Задачи") },
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Archive, contentDescription = "Архив") },
                            label = { Text("Архив") },
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.DateRange, contentDescription = "Календарь") },
                            label = { Text("Календарь") },
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 }
                        )
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.BarChart, contentDescription = "Статистика") },
                            label = { Text("Статистика") },
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 }
                        )
                    }
                }
            ) { paddingValues ->
                Box(modifier = Modifier.padding(paddingValues)) {
                    when (selectedTab) {
                        0 -> TaskListScreen(taskViewModel = taskViewModel)
                        1 -> ArchiveScreen(taskViewModel = taskViewModel)
                        2 -> CalendarScreen(taskViewModel = taskViewModel)
                        3 -> StatisticsScreen(taskViewModel = taskViewModel)
                    }
                }
            }
        }
    }
}