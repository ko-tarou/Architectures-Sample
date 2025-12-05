package com.example.architectures_sample.view.task

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.architectures_sample.model.Task
import com.example.architectures_sample.model.TaskPriority
import java.text.SimpleDateFormat
import java.util.*

/**
 * View: タスク詳細画面のUIコンポーネント
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailView(
    task: Task?,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleComplete: (Boolean) -> Unit,
    onDeleteClick: () -> Unit
) {
    if (task == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("タスク詳細") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "戻る")
                    }
                },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "編集")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.headlineMedium
            )
            
            task.description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            
            Divider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("優先度")
                Text(
                    text = when (task.priority) {
                        TaskPriority.HIGH -> "高"
                        TaskPriority.MEDIUM -> "中"
                        TaskPriority.LOW -> "低"
                    }
                )
            }
            
            task.dueDate?.let {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("期限")
                    Text(
                        text = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault()).format(Date(it))
                    )
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("完了状態")
                Switch(
                    checked = task.isCompleted,
                    onCheckedChange = onToggleComplete
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = onDeleteClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("削除")
            }
        }
    }
}

