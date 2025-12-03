package com.example.architectures_sample.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskPriority {
    HIGH,
    MEDIUM,
    LOW
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey
    val id: String,
    val projectId: String,
    val title: String,
    val description: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    fun isOverdue(): Boolean {
        return !isCompleted && dueDate != null && dueDate < System.currentTimeMillis()
    }
}


