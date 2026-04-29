package com.example.tasktracker.utils

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.tasktracker.data.Task

enum class ReminderType(val minutes: Long) {
    FIVE_MINUTES(5),
    ONE_HOUR(60),
    ONE_DAY(1440)
}

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "task_reminder_channel"
        const val CHANNEL_NAME = "Напоминания о задачах"
        const val NOTIFICATION_ID_PREFIX = 1000
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о предстоящих задачах"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showTaskReminder(taskTitle: String, taskTime: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle("📋 Напоминание о задаче")
            .setContentText("$taskTitle - запланирована на $taskTime")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_PREFIX, notification)
    }

    fun scheduleNotification(task: Task, reminderType: ReminderType = ReminderType.ONE_HOUR) {
        if (!task.notificationsEnabled) return

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val notificationTime = task.dueDate.time - (reminderType.minutes * 60 * 1000)

        if (notificationTime > System.currentTimeMillis()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    return
                }
            }

            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra("task_title", task.title)
                putExtra("task_id", task.id)
                putExtra("task_due_date", task.dueDate.time)
                putExtra("reminder_minutes", reminderType.minutes)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                NOTIFICATION_ID_PREFIX + task.id.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    notificationTime,
                    pendingIntent
                )
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        }
    }

    fun cancelNotification(taskId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID_PREFIX + taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}