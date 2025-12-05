package com.example.architectures_sample.util

import android.content.Context
import com.example.architectures_sample.data.local.dao.TaskDao
import com.example.architectures_sample.model.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Calendar

class TaskScheduler(
    private val context: Context,
    private val taskDao: TaskDao,
    private val notificationManager: TaskNotificationManager
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    fun startMonitoring(tasksFlow: Flow<List<Task>>) {
        scope.launch {
            tasksFlow.collectLatest { tasks ->
                checkAndScheduleNotifications(tasks)
            }
        }
    }
    
    private suspend fun checkAndScheduleNotifications(tasks: List<Task>) {
        val now = System.currentTimeMillis()
        val oneDayInMillis = 24 * 60 * 60 * 1000L
        val oneHourInMillis = 60 * 60 * 1000L
        
        tasks.forEach { task ->
            if (!task.isCompleted && task.dueDate != null) {
                val timeUntilDue = task.dueDate - now
                
                // Notify 1 day before
                if (timeUntilDue in oneHourInMillis..oneDayInMillis) {
                    notificationManager.showTaskDueNotification(task)
                }
                // Notify 1 hour before
                else if (timeUntilDue in 0..oneHourInMillis) {
                    notificationManager.showTaskDueNotification(task)
                }
            } else if (task.isCompleted) {
                // Cancel notification if task is completed
                notificationManager.cancelNotification(task.id)
            }
        }
    }
}


