package com.example.tasktracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tasktracker.data.Category
import com.example.tasktracker.data.Priority
import com.example.tasktracker.data.Task
import com.example.tasktracker.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveScreen(taskViewModel: TaskViewModel) {
    val allArchivedTasks by taskViewModel.archivedTasks.collectAsState()

    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var selectedPriority by remember { mutableStateOf<Priority?>(null) }
    var searchText by remember { mutableStateOf("") }

    val filteredTasks = allArchivedTasks.filter { task ->
        (selectedCategory == null || task.category == selectedCategory) &&
                (selectedPriority == null || task.priority == selectedPriority) &&
                (searchText.isEmpty() || task.title.contains(searchText, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("📦 Архив задач", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text("🔍 Поиск в архиве") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Категория", style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("Все") }
            )
            Category.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Приоритет", style = MaterialTheme.typography.labelMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedPriority == null,
                onClick = { selectedPriority = null },
                label = { Text("Все") }
            )
            Priority.entries.forEach { priority ->
                FilterChip(
                    selected = selectedPriority == priority,
                    onClick = { selectedPriority = priority },
                    label = { Text(priority.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Найдено: ${filteredTasks.size} задач",
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredTasks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Архив пуст", style = MaterialTheme.typography.titleMedium)
                    Text("Выполненные задачи появятся здесь", style = MaterialTheme.typography.bodySmall)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTasks) { task ->
                    ArchivedTaskCard(
                        task = task,
                        onRestore = { taskViewModel.toggleTaskCompletion(task.id, false) }
                    )
                }
            }
        }
    }
}

@Composable
fun ArchivedTaskCard(task: Task, onRestore: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${task.category.name} • ${task.priority.name}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = dateFormat.format(task.dueDate),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onRestore) {
                Icon(Icons.Default.Restore, contentDescription = "Восстановить")
            }
        }
    }
}