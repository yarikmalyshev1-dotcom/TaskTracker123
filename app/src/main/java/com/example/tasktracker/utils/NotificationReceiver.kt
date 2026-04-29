package com.example.tasktracker.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.text.SimpleDateFormat
import java.util.*

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskTitle = intent.getStringExtra("task_title") ?: "Задача"
        val taskId = intent.getLongExtra("task_id", 0)
        val isRepeat = intent.getBooleanExtra("is_repeat", false)
        val reminderMinutes = intent.getLongExtra("reminder_minutes", 60)

        val title = if (isRepeat) {
            "⚠️ Задача не выполнена!"
        } else {
            "⏰ Напоминание о задаче"
        }

        val content = if (isRepeat) {
            "Задача \"$taskTitle\" всё ещё ожидает выполнения!"
        } else {
            val timeText = when (reminderMinutes) {
                5L -> "5 минут"
                60L -> "1 час"
                1440L -> "1 день"
                else -> "$reminderMinutes минут"
            }
            "Задача \"$taskTitle\" начнётся через $timeText"
        }

        val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            NotificationHelper.NOTIFICATION_ID_PREFIX + taskId.toInt(),
            notification
        )

        if (!isRepeat) {
            // val helper = NotificationHelper(context)
        }
    }
}