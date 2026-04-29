package com.example.tasktracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tasktracker.data.*
import com.example.tasktracker.utils.ReminderType
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(Category.WORK) }
    var selectedPriority by remember { mutableStateOf(Priority.MEDIUM) }
    var selectedDate by remember { mutableStateOf(Date()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var isRecurring by remember { mutableStateOf(false) }
    var recurrenceType by remember { mutableStateOf(RecurrenceType.DAILY) }

    var notificationsEnabled by remember { mutableStateOf(true) }
    var selectedReminderTime by remember { mutableStateOf(ReminderType.ONE_HOUR) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "➕ Новая задача",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название задачи") },
                    placeholder = { Text("Например: Купить продукты") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Категория
                Column {
                    Text("📁 Категория", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Category.entries.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category.name) }
                            )
                        }
                    }
                }

                Column {
                    Text("⚡ Приоритет", style = MaterialTheme.typography.labelMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Priority.entries.forEach { priority ->
                            FilterChip(
                                selected = selectedPriority == priority,
                                onClick = { selectedPriority = priority },
                                label = { Text(priority.name) }
                            )
                        }
                    }
                }

                Button(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("📅 Выбрать дату и время")
                }

                Divider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                Column {
                    Text("🔄 Повторение", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isRecurring,
                            onCheckedChange = { isRecurring = it }
                        )
                        Text("Повторяющаяся задача")
                    }

                    if (isRecurring) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Период:", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecurrenceType.entries.forEach { type ->
                                FilterChip(
                                    selected = recurrenceType == type,
                                    onClick = { recurrenceType = type },
                                    label = { Text(type.name) }
                                )
                            }
                        }
                    }
                }

                Divider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                Column {
                    Text("🔔 Напоминание", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it }
                        )
                        Text("Включить напоминание")
                    }

                    if (notificationsEnabled) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Напомнить за:", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReminderType.entries.forEach { type ->
                                FilterChip(
                                    selected = selectedReminderTime == type,
                                    onClick = { selectedReminderTime = type },
                                    label = {
                                        Text(
                                            when(type) {
                                                ReminderType.FIVE_MINUTES -> "5 мин"
                                                ReminderType.ONE_HOUR -> "1 час"
                                                ReminderType.ONE_DAY -> "1 день"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        val task = Task(
                            title = title,
                            category = selectedCategory,
                            priority = selectedPriority,
                            dueDate = selectedDate,
                            isRecurring = isRecurring,
                            recurrenceType = if (isRecurring) recurrenceType else null,
                            notificationsEnabled = notificationsEnabled,
                            reminderTime = if (notificationsEnabled) selectedReminderTime else null
                        )
                        onSave(task)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("💾 Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("❌ Отмена")
            }
        }
    )

    if (showDatePicker) {
        AlertDialog(
            onDismissRequest = { showDatePicker = false },
            title = { Text("Выберите дату и время") },
            text = {
                Column {
                    Text("Для выбора даты используйте календарь в телефоне")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Сейчас выбрано: $selectedDate")
                }
            },
            confirmButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("OK")
                }
            }
        )
    }
}