package com.example.architectures_sample.controller.task

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.data.repository.TaskRepository
import com.example.architectures_sample.model.Task
import com.example.architectures_sample.model.TaskPriority
import com.example.architectures_sample.navigation.Screen
import com.example.architectures_sample.view.task.TaskCreateView
import com.example.architectures_sample.view.task.TaskListView
import kotlinx.coroutines.launch
import java.util.*

/**
 * Controller: タスク一覧のビジネスロジックと状態管理
 */
class TaskListController(
    private val taskRepository: TaskRepository
) {
    @Composable
    fun TaskListScreen(navController: NavController, projectId: String) {
        var showCompleted by remember { mutableStateOf(false) }
        var searchQuery by remember { mutableStateOf("") }
        var sortBy by remember { mutableStateOf("createdAt") }
        
        val tasks = if (searchQuery.isNotBlank()) {
            taskRepository.searchTasks(projectId, searchQuery).collectAsState(initial = emptyList()).value
        } else {
            taskRepository.getTasksSorted(projectId, sortBy).collectAsState(initial = emptyList()).value
        }
        
        val filteredTasks = tasks.filter { it.isCompleted == showCompleted }
        var showDeleteDialog by remember { mutableStateOf<Task?>(null) }
        val scope = rememberCoroutineScope()
        
        TaskListView(
            tasks = filteredTasks,
            showCompleted = showCompleted,
            sortBy = sortBy,
            showDeleteDialog = showDeleteDialog,
            onShowCompletedChange = { showCompleted = it },
            onSortByChange = { sortBy = it },
            onTaskClick = { task ->
                navController.navigate(Screen.TaskDetail.createRoute(task.id))
            },
            onTaskToggleComplete = { task ->
                scope.launch {
                    taskRepository.updateTask(task.copy(isCompleted = !task.isCompleted))
                }
            },
            onTaskDelete = { task ->
                showDeleteDialog = task
            },
            onDismissDeleteDialog = {
                showDeleteDialog = null
            },
            onConfirmDelete = {
                showDeleteDialog?.let { task ->
                    scope.launch {
                        taskRepository.deleteTask(task.id)
                        showDeleteDialog = null
                    }
                }
            },
            onBackClick = { navController.popBackStack() },
            onCreateTaskClick = {
                navController.navigate(Screen.TaskCreate.createRoute(projectId))
            }
        )
    }
    
    @Composable
    fun TaskCreateScreen(navController: NavController, projectId: String) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
        var isLoading by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        
        TaskCreateView(
            title = title,
            description = description,
            priority = priority,
            isLoading = isLoading,
            onTitleChange = { title = it },
            onDescriptionChange = { description = it },
            onPriorityChange = { priority = it },
            onCreateClick = {
                if (title.isNotBlank()) {
                    isLoading = true
                    scope.launch {
                        val task = Task(
                            id = UUID.randomUUID().toString(),
                            projectId = projectId,
                            title = title,
                            description = description.ifBlank { null },
                            priority = priority,
                            dueDate = null
                        )
                        taskRepository.createTask(task)
                        isLoading = false
                        navController.popBackStack()
                    }
                }
            },
            onBackClick = { navController.popBackStack() }
        )
    }
}

