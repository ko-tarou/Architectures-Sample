package com.example.architectures_sample.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.architectures_sample.model.Project
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects WHERE userId = :userId ORDER BY createdAt DESC")
    fun getProjectsByUserId(userId: String): Flow<List<Project>>
    
    @Query("SELECT * FROM projects WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getProjectsByUserIdSync(userId: String): List<Project>
    
    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun getProjectById(projectId: String): Flow<Project?>
    
    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getProjectByIdSync(projectId: String): Project?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<Project>)
    
    @Update
    suspend fun updateProject(project: Project)
    
    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)
    
    @Query("SELECT * FROM projects WHERE isSynced = 0")
    suspend fun getUnsyncedProjects(): List<Project>
}


