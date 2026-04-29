package com.example.tasktracker.utils

import android.content.Context
import androidx.work.*
import com.example.tasktracker.data.TaskDatabase
import java.util.*
import java.util.concurrent.TimeUnit

class TaskReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val database = TaskDatabase.getDatabase(applicationContext)
        val tasks = database.taskDao().getActiveTasks()

        val currentTime = Calendar.getInstance()
        val oneHourLater = Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1)
        }

        tasks.forEach { task ->
            val taskCalendar = Calendar.getInstance().apply {
                time = task.dueDate
            }

            if (taskCalendar.after(currentTime) && taskCalendar.before(oneHourLater)) {
                val notificationHelper = NotificationHelper(applicationContext)
                val timeStr = String.format("%02d:%02d",
                    taskCalendar.get(Calendar.HOUR_OF_DAY),
                    taskCalendar.get(Calendar.MINUTE)
                )
                notificationHelper.showTaskReminder(task.title, timeStr)
            }
        }

        return Result.success()
    }

    companion object {
        @Suppress("unused")
        fun scheduleReminders(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<TaskReminderWorker>(
                1, TimeUnit.HOURS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "task_reminders",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}