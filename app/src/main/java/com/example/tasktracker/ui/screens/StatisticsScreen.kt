package com.example.tasktracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.tasktracker.viewmodel.TaskViewModel
import com.example.tasktracker.utils.PDFExporter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StatisticsScreen(taskViewModel: TaskViewModel) {
    val context = LocalContext.current
    val activeTasks by taskViewModel.activeTasks.collectAsState()
    val archivedTasks by taskViewModel.archivedTasks.collectAsState()

    val totalTasks = activeTasks.size + archivedTasks.size
    val completedTasks = archivedTasks.size
    val activeTasksCount = activeTasks.size
    val completionRate = if (totalTasks > 0) (completedTasks * 100 / totalTasks) else 0

    val categoryStats = archivedTasks.groupBy { it.category }.mapValues { it.value.size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "📊 Моя статистика",
            style = MaterialTheme.typography.headlineMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Общая статистика", style = MaterialTheme.typography.titleLarge)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatCard("Всего задач", totalTasks.toString(), Color(0xFF2196F3))
                    StatCard("Выполнено", completedTasks.toString(), Color(0xFF4CAF50))
                    StatCard("Активных", activeTasksCount.toString(), Color(0xFFFF9800))
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("Прогресс: $completionRate% выполнено")
                LinearProgressIndicator(
                    progress = completionRate / 100f,
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF4CAF50)
                )
            }
        }

        if (categoryStats.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("📁 Выполнено по категориям", style = MaterialTheme.typography.titleLarge)

                    categoryStats.forEach { (category, count) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${category.name}:")
                            Text("$count задач", color = Color(0xFF4CAF50))
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("📅 Продуктивность (последние 7 дней)", style = MaterialTheme.typography.titleLarge)
                ProductivityChart(completedTasks = archivedTasks)
            }
        }

        Button(
            onClick = {
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Text("📎 Экспорт статистики (CSV)")
        }
        Button(
            onClick = {
                val allTasks = activeTasks + archivedTasks
                PDFExporter(context).exportTasksToPDF(allTasks)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63))
        ) {
            Text("📄 Экспорт в PDF")
        }
    }
}

@Composable
fun StatCard(title: String, value: String, color: Color) {
    Card(
        modifier = Modifier.width(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(title, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ProductivityChart(completedTasks: List<com.example.tasktracker.data.Task>) {
    val dateFormat = SimpleDateFormat("dd.MM", Locale.getDefault())
    val calendar = Calendar.getInstance()
    val dailyStats = mutableMapOf<String, Int>()

    for (i in 0 until 7) {
        calendar.time = Date()
        calendar.add(Calendar.DAY_OF_YEAR, -i)
        val dateStr = dateFormat.format(calendar.time)
        dailyStats[dateStr] = 0
    }

    completedTasks.forEach { task ->
        val dateStr = dateFormat.format(task.dueDate)
        if (dailyStats.containsKey(dateStr)) {
            dailyStats[dateStr] = dailyStats[dateStr]!! + 1
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        dailyStats.toSortedMap().forEach { (date, count) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(date, modifier = Modifier.width(50.dp))
                LinearProgressIndicator(
                    progress = (count / 10f).coerceAtMost(1f),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    color = Color(0xFF4CAF50)
                )
                Text("$count", modifier = Modifier.width(30.dp))
            }
        }

        if (completedTasks.isEmpty()) {
            Text("Нет выполненных задач", color = Color.Gray)
        }
    }
}