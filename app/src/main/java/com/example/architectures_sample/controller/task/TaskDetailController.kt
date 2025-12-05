package com.example.architectures_sample.controller.task

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.data.repository.TaskRepository
import com.example.architectures_sample.model.TaskPriority
import com.example.architectures_sample.navigation.Screen
import com.example.architectures_sample.view.task.TaskDetailView
import com.example.architectures_sample.view.task.TaskEditView
import kotlinx.coroutines.launch

/**
 * Controller: タスク詳細のビジネスロジックと状態管理
 */
class TaskDetailController(
    private val taskRepository: TaskRepository
) {
    @Composable
    fun TaskDetailScreen(navController: NavController, taskId: String) {
        val task = taskRepository.getTaskById(taskId).collectAsState(initial = null).value
        val scope = rememberCoroutineScope()
        
        TaskDetailView(
            task = task,
            onBackClick = { navController.popBackStack() },
            onEditClick = {
                navController.navigate(Screen.TaskEdit.createRoute(taskId))
            },
            onToggleComplete = { isChecked ->
                task?.let {
                    scope.launch {
                        taskRepository.updateTask(it.copy(isCompleted = isChecked))
                    }
                }
            },
            onDeleteClick = {
                scope.launch {
                    taskRepository.deleteTask(taskId)
                    navController.popBackStack()
                }
            }
        )
    }
    
    @Composable
    fun TaskEditScreen(navController: NavController, taskId: String) {
        val task = taskRepository.getTaskById(taskId).collectAsState(initial = null).value
        var title by remember { mutableStateOf(task?.title ?: "") }
        var description by remember { mutableStateOf(task?.description ?: "") }
        var priority by remember { mutableStateOf(task?.priority ?: TaskPriority.MEDIUM) }
        var isLoading by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        
        LaunchedEffect(task) {
            task?.let {
                title = it.title
                description = it.description ?: ""
                priority = it.priority
            }
        }
        
        TaskEditView(
            task = task,
            title = title,
            description = description,
            priority = priority,
            isLoading = isLoading,
            onTitleChange = { title = it },
            onDescriptionChange = { description = it },
            onPriorityChange = { priority = it },
            onUpdateClick = {
                task?.let { t ->
                    if (title.isNotBlank()) {
                        isLoading = true
                        scope.launch {
                            taskRepository.updateTask(
                                t.copy(
                                    title = title,
                                    description = description.ifBlank { null },
                                    priority = priority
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


