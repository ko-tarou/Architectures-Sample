package com.example.architectures_sample.view.task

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

/**
 * View: タスク編集画面のUIコンポーネント
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditView(
    task: com.example.architectures_sample.model.Task?,
    title: String,
    description: String,
    priority: TaskPriority,
    isLoading: Boolean,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPriorityChange: (TaskPriority) -> Unit,
    onUpdateClick: () -> Unit,
    onBackClick: () -> Unit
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
                title = { Text("タスク編集") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("タイトル") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text("詳細説明") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            
            Text("優先度")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = priority == TaskPriority.HIGH,
                    onClick = { onPriorityChange(TaskPriority.HIGH) },
                    label = { Text("高") }
                )
                FilterChip(
                    selected = priority == TaskPriority.MEDIUM,
                    onClick = { onPriorityChange(TaskPriority.MEDIUM) },
                    label = { Text("中") }
                )
                FilterChip(
                    selected = priority == TaskPriority.LOW,
                    onClick = { onPriorityChange(TaskPriority.LOW) },
                    label = { Text("低") }
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = onUpdateClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && title.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                } else {
                    Text("更新")
                }
            }
        }
    }
}

