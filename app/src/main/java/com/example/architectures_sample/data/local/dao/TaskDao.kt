package com.example.architectures_sample.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.architectures_sample.model.Task
import com.example.architectures_sample.model.TaskPriority
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY createdAt DESC")
    fun getTasksByProjectId(projectId: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY createdAt DESC")
    suspend fun getTasksByProjectIdSync(projectId: String): List<Task>
    
    @Query("SELECT * FROM tasks WHERE projectId = :projectId AND isCompleted = :isCompleted ORDER BY createdAt DESC")
    fun getTasksByProjectIdAndStatus(projectId: String, isCompleted: Boolean): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun getTaskById(taskId: String): Flow<Task?>
    
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    suspend fun getTaskByIdSync(taskId: String): Task?
    
    @Query("SELECT * FROM tasks WHERE projectId = :projectId AND title LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    fun searchTasks(projectId: String, query: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE projectId = :projectId ORDER BY " +
            "CASE WHEN :sortBy = 'priority' THEN " +
            "CASE priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 END " +
            "WHEN :sortBy = 'dueDate' THEN dueDate " +
            "ELSE createdAt END")
    fun getTasksSorted(projectId: String, sortBy: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE dueDate IS NOT NULL AND dueDate < :currentTime AND isCompleted = 0")
    suspend fun getOverdueTasks(currentTime: Long = System.currentTimeMillis()): List<Task>
    
    @Query("SELECT * FROM tasks WHERE createdAt >= :startTime AND createdAt <= :endTime AND isCompleted = 1")
    suspend fun getCompletedTasksInRange(startTime: Long, endTime: Long): List<Task>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<Task>)
    
    @Update
    suspend fun updateTask(task: Task)
    
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: String)
    
    @Query("SELECT * FROM tasks WHERE isSynced = 0")
    suspend fun getUnsyncedTasks(): List<Task>
}


