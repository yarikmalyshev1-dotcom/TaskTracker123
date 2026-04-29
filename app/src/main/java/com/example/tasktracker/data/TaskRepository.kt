package com.example.tasktracker.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(private val taskDao: TaskDao) {

    fun getActiveTasks(): Flow<List<Task>> = flow {
        val tasks = withContext(Dispatchers.IO) {
            taskDao.getActiveTasks()
        }
        emit(tasks)
    }

    fun getArchivedTasks(): Flow<List<Task>> = flow {
        val tasks = withContext(Dispatchers.IO) {
            taskDao.getArchivedTasks()
        }
        emit(tasks)
    }

    suspend fun addTask(task: Task) {
        withContext(Dispatchers.IO) {
            taskDao.insertTask(task)
        }
    }

    suspend fun updateTask(task: Task) {
        withContext(Dispatchers.IO) {
            taskDao.updateTask(task)
        }
    }

    suspend fun deleteTask(taskId: Long) {
        withContext(Dispatchers.IO) {
            taskDao.deleteTask(taskId)
        }
    }

    suspend fun completeTask(taskId: Long) {
        withContext(Dispatchers.IO) {
            val tasks = taskDao.getActiveTasks()
            val task = tasks.find { it.id == taskId }
            task?.let {
                taskDao.updateTask(it.copy(isCompleted = true))
            }
        }
    }

    suspend fun restoreTask(taskId: Long) {
        withContext(Dispatchers.IO) {
            val tasks = taskDao.getArchivedTasks()
            val task = tasks.find { it.id == taskId }
            task?.let {
                taskDao.updateTask(it.copy(isCompleted = false))
            }
        }
    }

    suspend fun getTaskById(taskId: Long): Task? {
        return withContext(Dispatchers.IO) {
            taskDao.getTaskById(taskId)
        }
    }
}