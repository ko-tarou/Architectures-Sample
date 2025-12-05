package com.example.architectures_sample.view.statistics

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.architectures_sample.model.TaskPriority
import com.example.architectures_sample.model.TaskStatistics

/**
 * View: 統計・分析画面のUIコンポーネント
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsView(
    statistics: TaskStatistics?,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("統計・分析") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            statistics?.let { stats ->
                StatCard(
                    title = "週間完了タスク",
                    value = stats.weeklyCompleted.toString()
                )
                
                StatCard(
                    title = "月間完了タスク",
                    value = stats.monthlyCompleted.toString()
                )
                
                StatCard(
                    title = "期限超過タスク",
                    value = stats.overdueTasks.toString()
                )
                
                // Priority Distribution
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "優先度別分布",
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        PriorityDistributionItem(
                            label = "高",
                            count = stats.priorityDistribution[TaskPriority.HIGH] ?: 0
                        )
                        PriorityDistributionItem(
                            label = "中",
                            count = stats.priorityDistribution[TaskPriority.MEDIUM] ?: 0
                        )
                        PriorityDistributionItem(
                            label = "低",
                            count = stats.priorityDistribution[TaskPriority.LOW] ?: 0
                        )
                    }
                }
            } ?: run {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

@Composable
private fun PriorityDistributionItem(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label)
        Text(text = count.toString())
    }
}

