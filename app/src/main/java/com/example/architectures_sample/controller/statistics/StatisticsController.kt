package com.example.architectures_sample.controller.statistics

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.data.repository.TaskRepository
import com.example.architectures_sample.view.statistics.StatisticsView
import kotlinx.coroutines.launch

/**
 * Controller: 統計・分析のビジネスロジックと状態管理
 */
class StatisticsController(
    private val taskRepository: TaskRepository
) {
    @Composable
    fun StatisticsScreen(navController: NavController) {
        val statistics = remember { mutableStateOf<com.example.architectures_sample.model.TaskStatistics?>(null) }
        val scope = rememberCoroutineScope()
        
        LaunchedEffect(Unit) {
            scope.launch {
                statistics.value = taskRepository.getTaskStatistics()
            }
        }
        
        StatisticsView(
            statistics = statistics.value,
            onBackClick = { navController.popBackStack() }
        )
    }
}


