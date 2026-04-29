package com.example.tasktracker.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import com.example.tasktracker.data.Task
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class PDFExporter(private val context: Context) {

    fun exportTasksToPDF(tasks: List<Task>, fileName: String = "task_report_${System.currentTimeMillis()}.pdf") {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas
            val paint = Paint()

            var yPosition = 50f
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

            paint.textSize = 24f
            paint.isFakeBoldText = true
            paint.color = Color.BLACK
            canvas.drawText("TaskTracker - Отчёт по задачам", 50f, yPosition, paint)
            yPosition += 40f

            paint.textSize = 12f
            paint.isFakeBoldText = false
            canvas.drawText("Дата создания: ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())}", 50f, yPosition, paint)
            yPosition += 30f

            val completedTasks = tasks.count { it.isCompleted }
            val activeTasks = tasks.count { !it.isCompleted }

            paint.textSize = 14f
            paint.isFakeBoldText = true
            canvas.drawText("Статистика:", 50f, yPosition, paint)
            yPosition += 25f

            paint.isFakeBoldText = false
            canvas.drawText("• Всего задач: ${tasks.size}", 70f, yPosition, paint)
            yPosition += 20f
            canvas.drawText("• Выполнено: $completedTasks", 70f, yPosition, paint)
            yPosition += 20f
            canvas.drawText("• Активных: $activeTasks", 70f, yPosition, paint)
            yPosition += 30f

            paint.isFakeBoldText = true
            canvas.drawText("Список задач:", 50f, yPosition, paint)
            yPosition += 25f

            paint.textSize = 10f
            canvas.drawText("Название", 50f, yPosition, paint)
            canvas.drawText("Категория", 250f, yPosition, paint)
            canvas.drawText("Приоритет", 370f, yPosition, paint)
            canvas.drawText("Дата", 450f, yPosition, paint)
            canvas.drawText("Статус", 530f, yPosition, paint)
            yPosition += 15f

            paint.strokeWidth = 1f
            canvas.drawLine(50f, yPosition, 545f, yPosition, paint)
            yPosition += 10f

            paint.isFakeBoldText = false
            for (task in tasks.take(20)) {
                if (yPosition > 750) break

                val title = if (task.title.length > 20) task.title.substring(0, 17) + "..." else task.title
                canvas.drawText(title, 50f, yPosition, paint)
                canvas.drawText(task.category.name, 250f, yPosition, paint)
                canvas.drawText(task.priority.name, 370f, yPosition, paint)
                canvas.drawText(dateFormat.format(task.dueDate), 450f, yPosition, paint)
                canvas.drawText(if (task.isCompleted) "✅" else "⏳", 530f, yPosition, paint)
                yPosition += 20f
            }

            pdfDocument.finishPage(page)

            val downloadsDir = context.getExternalFilesDir(null) ?: context.filesDir
            val pdfFile = File(downloadsDir, fileName)
            pdfDocument.writeTo(FileOutputStream(pdfFile))
            pdfDocument.close()

            Toast.makeText(context, "PDF сохранён: ${pdfFile.absolutePath}", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }
}