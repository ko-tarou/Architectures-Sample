package com.example.architectures_sample.data.repository

import com.example.architectures_sample.data.local.dao.TaskDao
import com.example.architectures_sample.model.Task
import com.example.architectures_sample.model.TaskPriority
import com.example.architectures_sample.model.TaskStatistics
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import java.util.Calendar

class TaskRepository(
    private val taskDao: TaskDao,
    private val firestore: FirebaseFirestore
) {
    fun getTasksByProjectId(projectId: String): Flow<List<Task>> {
        return taskDao.getTasksByProjectId(projectId)
    }
    
    fun getTasksByProjectIdAndStatus(projectId: String, isCompleted: Boolean): Flow<List<Task>> {
        return taskDao.getTasksByProjectIdAndStatus(projectId, isCompleted)
    }
    
    fun getTasksSorted(projectId: String, sortBy: String): Flow<List<Task>> {
        return taskDao.getTasksSorted(projectId, sortBy)
    }
    
    fun searchTasks(projectId: String, query: String): Flow<List<Task>> {
        return taskDao.searchTasks(projectId, query)
    }
    
    fun getTaskById(taskId: String): Flow<Task?> {
        return taskDao.getTaskById(taskId)
    }
    
    suspend fun createTask(task: Task): Result<Task> {
        return try {
            // Save to local database first
            taskDao.insertTask(task)
            
            // Try to sync with Firestore
            try {
                firestore.collection("tasks").document(task.id).set(task).await()
                taskDao.updateTask(task.copy(isSynced = true))
            } catch (e: Exception) {
                // If offline, task will be synced later
            }
            
            Result.success(task)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateTask(task: Task): Result<Task> {
        return try {
            val updatedTask = task.copy(updatedAt = System.currentTimeMillis())
            
            // Update local database
            taskDao.updateTask(updatedTask)
            
            // Try to sync with Firestore
            try {
                firestore.collection("tasks").document(task.id).set(updatedTask).await()
                taskDao.updateTask(updatedTask.copy(isSynced = true))
            } catch (e: Exception) {
                // If offline, task will be synced later
            }
            
            Result.success(updatedTask)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            // Delete from local database
            taskDao.deleteTask(taskId)
            
            // Try to delete from Firestore
            try {
                firestore.collection("tasks").document(taskId).delete().await()
            } catch (e: Exception) {
                // If offline, deletion will be synced later
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getTaskStatistics(projectId: String? = null): TaskStatistics {
        val calendar = Calendar.getInstance()
        
        // Weekly completed tasks
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val weekStart = calendar.timeInMillis
        val weeklyCompleted = if (projectId != null) {
            taskDao.getCompletedTasksInRange(weekStart, System.currentTimeMillis())
                .count { it.projectId == projectId }
        } else {
            taskDao.getCompletedTasksInRange(weekStart, System.currentTimeMillis()).size
        }
        
        // Monthly completed tasks
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.timeInMillis
        val monthlyCompleted = if (projectId != null) {
            taskDao.getCompletedTasksInRange(monthStart, System.currentTimeMillis())
                .count { it.projectId == projectId }
        } else {
            taskDao.getCompletedTasksInRange(monthStart, System.currentTimeMillis()).size
        }
        
        // Overdue tasks
        val overdueTasks = if (projectId != null) {
            taskDao.getOverdueTasks().count { it.projectId == projectId }
        } else {
            taskDao.getOverdueTasks().size
        }
        
        // Priority distribution
        val allTasks = if (projectId != null) {
            taskDao.getTasksByProjectIdSync(projectId)
        } else {
            emptyList() // For all projects, we'd need a different approach
        }
        val priorityDistribution = allTasks.groupingBy { it.priority }.eachCount()
            .mapKeys { it.key }
            .withDefault { 0 }
        
        return TaskStatistics(
            weeklyCompleted = weeklyCompleted,
            monthlyCompleted = monthlyCompleted,
            overdueTasks = overdueTasks,
            priorityDistribution = priorityDistribution
        )
    }
    
    suspend fun syncTasks(projectId: String) {
        try {
            // Fetch from Firestore
            val tasksSnapshot = firestore.collection("tasks")
                .whereEqualTo("projectId", projectId)
                .get()
                .await()
            
            val remoteTasks = tasksSnapshot.documents.mapNotNull { it.toObject(Task::class.java) }
            
            // Update local database
            taskDao.insertTasks(remoteTasks.map { it.copy(isSynced = true) })
            
            // Sync unsynced local tasks to Firestore
            val unsyncedTasks = taskDao.getUnsyncedTasks().filter { it.projectId == projectId }
            unsyncedTasks.forEach { task ->
                try {
                    firestore.collection("tasks").document(task.id).set(task).await()
                    taskDao.updateTask(task.copy(isSynced = true))
                } catch (e: Exception) {
                    // Continue with other tasks
                }
            }
        } catch (e: Exception) {
            // Handle sync error
        }
    }
}


