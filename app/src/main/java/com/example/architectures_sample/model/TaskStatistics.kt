package com.example.architectures_sample.model

data class TaskStatistics(
    val weeklyCompleted: Int = 0,
    val monthlyCompleted: Int = 0,
    val overdueTasks: Int = 0,
    val priorityDistribution: Map<TaskPriority, Int> = emptyMap(),
    val projectProgress: Map<String, Float> = emptyMap()
)


