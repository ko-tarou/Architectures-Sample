package com.example.architectures_sample.view.task

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.architectures_sample.model.Task
import java.text.SimpleDateFormat
import java.util.*

/**
 * View: タスク一覧画面のUIコンポーネント
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListView(
    tasks: List<Task>,
    showCompleted: Boolean,
    sortBy: String,
    showDeleteDialog: Task?,
    onShowCompletedChange: (Boolean) -> Unit,
    onSortByChange: (String) -> Unit,
    onTaskClick: (Task) -> Unit,
    onTaskToggleComplete: (Task) -> Unit,
    onTaskDelete: (Task) -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onConfirmDelete: () -> Unit,
    onBackClick: () -> Unit,
    onCreateTaskClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("タスク一覧") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "検索")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateTaskClick) {
                Icon(Icons.Default.Add, contentDescription = "新規タスク")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filter and Sort Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilterChip(
                    selected = !showCompleted,
                    onClick = { onShowCompletedChange(false) },
                    label = { Text("未完了") }
                )
                FilterChip(
                    selected = showCompleted,
                    onClick = { onShowCompletedChange(true) },
                    label = { Text("完了") }
                )
                
                SortDropdownMenu(
                    sortBy = sortBy,
                    onSortByChange = onSortByChange
                )
            }
            
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("タスクがありません")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tasks) { task ->
                        TaskCard(
                            task = task,
                            onClick = { onTaskClick(task) },
                            onToggleComplete = { onTaskToggleComplete(task) },
                            onDelete = { onTaskDelete(task) }
                        )
                    }
                }
            }
        }
    }
    
    // Delete Dialog
    showDeleteDialog?.let { task ->
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text("タスクを削除") },
            text = { Text("「${task.title}」を削除してもよろしいですか？") },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text("キャンセル")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskCard(
    task: Task,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                
                task.description?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PriorityChip(priority = task.priority)
                    task.dueDate?.let {
                        Text(
                            text = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date(it)),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )
        }
    }
}

@Composable
private fun PriorityChip(priority: com.example.architectures_sample.model.TaskPriority) {
    val (text, color) = when (priority) {
        com.example.architectures_sample.model.TaskPriority.HIGH -> "高" to MaterialTheme.colorScheme.error
        com.example.architectures_sample.model.TaskPriority.MEDIUM -> "中" to MaterialTheme.colorScheme.primary
        com.example.architectures_sample.model.TaskPriority.LOW -> "低" to MaterialTheme.colorScheme.secondary
    }
    
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}

@Composable
private fun SortDropdownMenu(
    sortBy: String,
    onSortByChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Box {
        TextButton(onClick = { expanded = true }) {
            Text("並び替え")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("作成日順") },
                onClick = {
                    onSortByChange("createdAt")
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("優先度順") },
                onClick = {
                    onSortByChange("priority")
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("期限順") },
                onClick = {
                    onSortByChange("dueDate")
                    expanded = false
                }
            )
        }
    }
}

