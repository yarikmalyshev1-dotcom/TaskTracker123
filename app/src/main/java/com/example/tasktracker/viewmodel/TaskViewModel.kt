package com.example.tasktracker.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasktracker.data.*
import com.example.tasktracker.utils.NotificationHelper
import com.example.tasktracker.utils.ReminderType
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _activeTasks = MutableStateFlow<List<Task>>(emptyList())
    val activeTasks: StateFlow<List<Task>> = _activeTasks.asStateFlow()

    private val _archivedTasks = MutableStateFlow<List<Task>>(emptyList())
    val archivedTasks: StateFlow<List<Task>> = _archivedTasks.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            repository.getActiveTasks().collect { tasks ->
                _activeTasks.value = tasks
            }
        }

        viewModelScope.launch {
            repository.getArchivedTasks().collect { tasks ->
                _archivedTasks.value = tasks
            }
        }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            repository.addTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun toggleTaskCompletion(taskId: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            if (isCompleted) {
                val task = repository.getTaskById(taskId)
                repository.completeTask(taskId)

                task?.let {
                    if (it.isRecurring) {
                        createNextRecurringTask(it)
                    }
                }
            } else {
                repository.restoreTask(taskId)
            }
        }
    }

    private fun createNextRecurringTask(task: Task) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            calendar.time = task.dueDate

            when (task.recurrenceType) {
                RecurrenceType.DAILY -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                RecurrenceType.WEEKLY -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                RecurrenceType.MONTHLY -> calendar.add(Calendar.MONTH, 1)
                null -> return@launch
            }

            val newTask = task.copy(
                id = 0,
                dueDate = calendar.time,
                isCompleted = false,
                createdAt = Date()
            )
            addTask(newTask)
        }
    }

    fun scheduleNotificationForTask(task: Task, context: Context) {
        if (task.notificationsEnabled && !task.isCompleted) {
            val notificationHelper = NotificationHelper(context)
            val reminderType = task.reminderTime ?: ReminderType.ONE_HOUR
            notificationHelper.scheduleNotification(task, reminderType)
        }
    }

    fun updateTaskDueDate(taskId: Long, newDate: Date) {
        viewModelScope.launch {
            val task = repository.getTaskById(taskId)
            task?.let {
                val updatedTask = it.copy(dueDate = newDate)
                repository.updateTask(updatedTask)
            }
        }
    }

    fun getTasksForDate(date: Date): List<Task> {
        val calendar = Calendar.getInstance()
        calendar.time = date

        return _activeTasks.value.filter { task ->
            val taskCalendar = Calendar.getInstance()
            taskCalendar.time = task.dueDate
            taskCalendar.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                    taskCalendar.get(Calendar.MONTH) == calendar.get(Calendar.MONTH) &&
                    taskCalendar.get(Calendar.DAY_OF_MONTH) == calendar.get(Calendar.DAY_OF_MONTH)
        }
    }
}