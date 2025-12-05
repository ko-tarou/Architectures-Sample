package com.example.architectures_sample.model

data class ProjectWithTasks(
    val project: Project,
    val tasks: List<Task>
) {
    val totalTasks: Int
        get() = tasks.size
    
    val completedTasks: Int
        get() = tasks.count { it.isCompleted }
    
    val progress: Float
        get() = project.getProgress(totalTasks, completedTasks)
}


