package com.example.architectures_sample.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.architectures_sample.MainActivity
import com.example.architectures_sample.model.Task

class TaskNotificationManager(private val context: Context) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    init {
        createNotificationChannel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "タスク通知",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "タスクの期限通知"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    fun showTaskDueNotification(task: Task) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("タスクの期限が近づいています")
            .setContentText(task.title)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(task.id.hashCode(), notification)
    }
    
    fun cancelNotification(taskId: String) {
        notificationManager.cancel(taskId.hashCode())
    }
    
    companion object {
        private const val CHANNEL_ID = "task_notification_channel"
    }
}

