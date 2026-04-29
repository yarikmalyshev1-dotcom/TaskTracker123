package com.example.tasktracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tasktracker.utils.ReminderType
import java.util.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: Category,
    val priority: Priority,
    val dueDate: Date,
    val isRecurring: Boolean = false,
    val recurrenceType: RecurrenceType? = null,
    val isCompleted: Boolean = false,
    val createdAt: Date = Date(),
    val notificationsEnabled: Boolean = true,
    val reminderTime: ReminderType? = null
)

enum class Category {
    WORK, HOME, STUDY, OTHER
}

enum class Priority {
    LOW, MEDIUM, HIGH
}

enum class RecurrenceType {
    DAILY, WEEKLY, MONTHLY
}