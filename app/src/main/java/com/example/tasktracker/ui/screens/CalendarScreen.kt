package com.example.tasktracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tasktracker.data.Task
import com.example.tasktracker.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(taskViewModel: TaskViewModel) {
    val activeTasks by taskViewModel.activeTasks.collectAsState()

    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    val currentCalendar = remember { Calendar.getInstance() }

    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    val tasksByDate = remember(activeTasks) {
        activeTasks.groupBy { task ->
            val cal = Calendar.getInstance()
            cal.time = task.dueDate
            "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
        }
    }

    val dateKey = "${selectedDate.get(Calendar.YEAR)}-${selectedDate.get(Calendar.MONTH)}-${selectedDate.get(Calendar.DAY_OF_MONTH)}"
    val tasksForSelectedDate = tasksByDate[dateKey] ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "📅 Календарь задач",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        selectedDate.add(Calendar.MONTH, -1)
                        selectedDate = selectedDate.clone() as Calendar
                    }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Пред.")
                    }

                    Text(
                        text = monthFormat.format(selectedDate.time),
                        style = MaterialTheme.typography.titleLarge
                    )

                    IconButton(onClick = {
                        selectedDate.add(Calendar.MONTH, 1)
                        selectedDate = selectedDate.clone() as Calendar
                    }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "След.")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС").forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 12.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val firstDayOfMonth = Calendar.getInstance().apply {
                    time = selectedDate.time
                    set(Calendar.DAY_OF_MONTH, 1)
                }

                val firstDayOfWeek = firstDayOfMonth.clone() as Calendar
                val dayOfWeek = firstDayOfWeek.get(Calendar.DAY_OF_WEEK)
                val daysToSubtract = if (dayOfWeek == Calendar.SUNDAY) 6 else dayOfWeek - 2
                firstDayOfWeek.add(Calendar.DAY_OF_MONTH, -daysToSubtract)

                for (week in 0..5) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (day in 0..6) {
                            val date = (firstDayOfWeek.clone() as Calendar).apply {
                                add(Calendar.DAY_OF_MONTH, week * 7 + day)
                            }
                            val isCurrentMonth = date.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH)
                            val isToday = isSameDay(date, currentCalendar)
                            val isSelected = isSameDay(date, selectedDate)
                            val dateKeyDay = "${date.get(Calendar.YEAR)}-${date.get(Calendar.MONTH)}-${date.get(Calendar.DAY_OF_MONTH)}"
                            val tasksCount = if (isCurrentMonth) tasksByDate[dateKeyDay]?.size ?: 0 else 0

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isCurrentMonth) date.get(Calendar.DAY_OF_MONTH).toString() else "",
                                        fontSize = 14.sp,
                                        color = when {
                                            isToday -> androidx.compose.ui.graphics.Color(0xFF4CAF50)
                                            isSelected -> androidx.compose.ui.graphics.Color(0xFF2196F3)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = if (isSelected)
                                            androidx.compose.ui.text.font.FontWeight.Bold
                                        else
                                            androidx.compose.ui.text.font.FontWeight.Normal
                                    )

                                    if (tasksCount > 0 && isCurrentMonth) {
                                        Badge(
                                            modifier = Modifier.size(18.dp),
                                            containerColor = androidx.compose.ui.graphics.Color(0xFFFF9800)
                                        ) {
                                            Text(tasksCount.toString(), fontSize = 10.sp)
                                        }
                                    }
                                }

                                if (isCurrentMonth) {
                                    Button(
                                        onClick = {
                                            selectedDate = date.clone() as Calendar
                                        },
                                        modifier = Modifier.matchParentSize(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = androidx.compose.ui.graphics.Color.Transparent
                                        )
                                    ) {}
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "📋 Задачи на ${dateFormat.format(selectedDate.time)}:",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (tasksForSelectedDate.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Нет задач на этот день", color = androidx.compose.ui.graphics.Color.Gray)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasksForSelectedDate) { task ->
                    CalendarTaskCard(
                        task = task,
                        timeFormat = timeFormat
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarTaskCard(
    task: Task,
    timeFormat: SimpleDateFormat
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "${task.category.name} • ${task.priority.name}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = timeFormat.format(task.dueDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = androidx.compose.ui.graphics.Color(0xFF4CAF50)
                )
            }
        }
    }
}

fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
            cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
}