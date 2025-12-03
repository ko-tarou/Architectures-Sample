package com.example.architectures_sample.data.repository

import com.example.architectures_sample.data.local.dao.ProjectDao
import com.example.architectures_sample.data.local.dao.TaskDao
import com.example.architectures_sample.model.Project
import com.example.architectures_sample.model.ProjectWithTasks
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await

class ProjectRepository(
    private val projectDao: ProjectDao,
    private val taskDao: TaskDao,
    private val firestore: FirebaseFirestore
) {
    fun getProjectsByUserId(userId: String): Flow<List<Project>> {
        return projectDao.getProjectsByUserId(userId)
    }
    
    fun getProjectById(projectId: String): Flow<Project?> {
        return projectDao.getProjectById(projectId)
    }
    
    fun getProjectWithTasks(projectId: String): Flow<ProjectWithTasks?> {
        return combine(
            projectDao.getProjectById(projectId),
            taskDao.getTasksByProjectId(projectId)
        ) { project, tasks ->
            project?.let { ProjectWithTasks(it, tasks) }
        }
    }
    
    suspend fun createProject(project: Project): Result<Project> {
        return try {
            // Save to local database first (offline support)
            projectDao.insertProject(project)
            
            // Try to sync with Firestore
            try {
                firestore.collection("projects").document(project.id).set(project).await()
                projectDao.updateProject(project.copy(isSynced = true))
            } catch (e: Exception) {
                // If offline, project will be synced later
            }
            
            Result.success(project)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateProject(project: Project): Result<Project> {
        return try {
            val updatedProject = project.copy(updatedAt = System.currentTimeMillis())
            
            // Update local database
            projectDao.updateProject(updatedProject)
            
            // Try to sync with Firestore
            try {
                firestore.collection("projects").document(project.id).set(updatedProject).await()
                projectDao.updateProject(updatedProject.copy(isSynced = true))
            } catch (e: Exception) {
                // If offline, project will be synced later
            }
            
            Result.success(updatedProject)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun deleteProject(projectId: String): Result<Unit> {
        return try {
            // Delete from local database
            projectDao.deleteProject(projectId)
            
            // Try to delete from Firestore
            try {
                firestore.collection("projects").document(projectId).delete().await()
            } catch (e: Exception) {
                // If offline, deletion will be synced later
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncProjects(userId: String) {
        try {
            // Fetch from Firestore
            val projectsSnapshot = firestore.collection("projects")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val remoteProjects = projectsSnapshot.documents.mapNotNull { it.toObject(Project::class.java) }
            
            // Update local database
            projectDao.insertProjects(remoteProjects.map { it.copy(isSynced = true) })
            
            // Sync unsynced local projects to Firestore
            val unsyncedProjects = projectDao.getUnsyncedProjects()
            unsyncedProjects.forEach { project ->
                try {
                    firestore.collection("projects").document(project.id).set(project).await()
                    projectDao.updateProject(project.copy(isSynced = true))
                } catch (e: Exception) {
                    // Continue with other projects
                }
            }
        } catch (e: Exception) {
            // Handle sync error
        }
    }
}


