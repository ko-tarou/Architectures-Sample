package com.example.architectures_sample.data.repository

import com.example.architectures_sample.data.local.dao.ProjectDao
import com.example.architectures_sample.data.local.dao.TaskDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SyncRepository(
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val projectDao: ProjectDao,
    private val taskDao: TaskDao
) {
    fun syncAll(userId: String, scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            // Sync projects
            projectRepository.syncProjects(userId)
            
            // Get all projects and sync their tasks
            val projects = projectDao.getProjectsByUserIdSync(userId)
            projects.forEach { project ->
                taskRepository.syncTasks(project.id)
            }
        }
    }
}


