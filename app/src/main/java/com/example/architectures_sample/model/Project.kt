package com.example.architectures_sample.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val description: String? = null,
    val colorTheme: String = "#6200EE", // Material Design primary color
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
) {
    // 進捗状況を計算するためのヘルパー（Viewで使用）
    fun getProgress(totalTasks: Int, completedTasks: Int): Float {
        return if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()
    }
}


