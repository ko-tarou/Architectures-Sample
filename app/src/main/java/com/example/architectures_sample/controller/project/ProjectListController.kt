package com.example.architectures_sample.controller.project

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.data.repository.ProjectRepository
import com.example.architectures_sample.model.Project
import com.example.architectures_sample.navigation.Screen
import com.example.architectures_sample.view.project.ProjectListView
import kotlinx.coroutines.launch

/**
 * Controller: プロジェクト一覧のビジネスロジックと状態管理
 */
class ProjectListController(
    private val projectRepository: ProjectRepository,
    private val userId: String
) {
    @Composable
    fun ProjectListScreen(navController: NavController) {
        // 状態管理（Controllerの責務）
        val projects by projectRepository.getProjectsByUserId(userId).collectAsState(initial = emptyList())
        var showDeleteDialog by remember { mutableStateOf<Project?>(null) }
        val scope = rememberCoroutineScope()
        
        // Viewに状態とコールバックを渡す
        ProjectListView(
            projects = projects,
            showDeleteDialog = showDeleteDialog,
            onProjectClick = { project ->
                navController.navigate(Screen.TaskList.createRoute(project.id))
            },
            onProjectEdit = { project ->
                navController.navigate(Screen.ProjectEdit.createRoute(project.id))
            },
            onProjectDelete = { project ->
                showDeleteDialog = project
            },
            onDismissDeleteDialog = {
                showDeleteDialog = null
            },
            onConfirmDelete = {
                showDeleteDialog?.let { project ->
                    scope.launch {
                        projectRepository.deleteProject(project.id)
                        showDeleteDialog = null
                    }
                }
            },
            onStatisticsClick = {
                navController.navigate(Screen.Statistics.route)
            },
            onSettingsClick = {
                navController.navigate(Screen.Settings.route)
            },
            onCreateProjectClick = {
                navController.navigate(Screen.ProjectCreate.route)
            }
        )
    }
    
    @Composable
    fun ProjectCreateScreen(navController: NavController) {
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        
        com.example.architectures_sample.view.project.ProjectCreateView(
            name = name,
            description = description,
            isLoading = isLoading,
            onNameChange = { name = it },
            onDescriptionChange = { description = it },
            onCreateClick = {
                if (name.isNotBlank()) {
                    isLoading = true
                    scope.launch {
                        val project = Project(
                            id = java.util.UUID.randomUUID().toString(),
                            userId = userId,
                            name = name,
                            description = description.ifBlank { null },
                            colorTheme = "#6200EE"
                        )
                        projectRepository.createProject(project)
                        isLoading = false
                        navController.popBackStack()
                    }
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }
    
    @Composable
    fun ProjectEditScreen(navController: NavController, projectId: String) {
        val projectState = remember { mutableStateOf<Project?>(null) }
        var name by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        
        LaunchedEffect(projectId) {
            projectRepository.getProjectById(projectId).collect { project ->
                project?.let {
                    projectState.value = it
                    name = it.name
                    description = it.description ?: ""
                }
            }
        }
        
        com.example.architectures_sample.view.project.ProjectEditView(
            name = name,
            description = description,
            isLoading = isLoading,
            onNameChange = { name = it },
            onDescriptionChange = { description = it },
            onUpdateClick = {
                projectState.value?.let { project ->
                    if (name.isNotBlank()) {
                        isLoading = true
                        scope.launch {
                            projectRepository.updateProject(
                                project.copy(
                                    name = name,
                                    description = description.ifBlank { null }
                                )
                            )
                            isLoading = false
                            navController.popBackStack()
                        }
                    }
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }
}

