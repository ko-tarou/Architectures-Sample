package com.example.architectures_sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.architectures_sample.controller.auth.AuthController
import com.example.architectures_sample.controller.auth.OnboardingController
import com.example.architectures_sample.controller.project.ProjectListController
import com.example.architectures_sample.controller.settings.SettingsController
import com.example.architectures_sample.controller.statistics.StatisticsController
import com.example.architectures_sample.controller.task.TaskDetailController
import com.example.architectures_sample.controller.task.TaskListController
import com.example.architectures_sample.data.local.AppDatabase
import com.example.architectures_sample.data.repository.AuthRepository
import com.example.architectures_sample.data.repository.ProjectRepository
import com.example.architectures_sample.data.repository.SyncRepository
import com.example.architectures_sample.data.repository.TaskRepository
import com.example.architectures_sample.navigation.NavGraph
import com.example.architectures_sample.navigation.Screen
import com.example.architectures_sample.ui.theme.ArchitecturesSampleTheme
import com.example.architectures_sample.util.NetworkMonitor
import com.example.architectures_sample.util.PreferencesManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var authRepository: AuthRepository
    private lateinit var projectRepository: ProjectRepository
    private lateinit var taskRepository: TaskRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize database
        database = AppDatabase.getDatabase(this)
        
        // Initialize Firebase
        // Note: Firebase初期化はgoogle-services.jsonが必要です
        // 開発時はローカルのみで動作するようにすることも可能ですが、
        // 認証機能を使用する場合はFirebaseの設定が必要です
        val firebaseAuth = try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            // Firebaseが初期化できない場合（google-services.jsonがない場合など）
            null
        }
        val firestore = try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
        
        // Firebaseが利用できない場合はエラーを表示
        if (firebaseAuth == null || firestore == null) {
            setContent {
                ArchitecturesSampleTheme {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Firebaseが設定されていません")
                            Text("google-services.jsonを追加してください", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            return
        }
        
        // Initialize repositories
        authRepository = AuthRepository(firebaseAuth!!, firestore!!, database.userDao())
        projectRepository = ProjectRepository(
            database.projectDao(),
            database.taskDao(),
            firestore!!
        )
        taskRepository = TaskRepository(database.taskDao(), firestore!!)
        
        val preferencesManager = PreferencesManager(this)
        val networkMonitor = NetworkMonitor(this)
        val syncRepository = SyncRepository(
            projectRepository,
            taskRepository,
            database.projectDao(),
            database.taskDao()
        )
        
        // Monitor network and sync when online
        CoroutineScope(Dispatchers.IO).launch {
            networkMonitor.isOnline.collect { isOnline ->
                if (isOnline) {
                    firebaseAuth?.currentUser?.uid?.let { userId ->
                        syncRepository.syncAll(userId, CoroutineScope(Dispatchers.IO))
                    }
                }
            }
        }
        
        enableEdgeToEdge()
        setContent {
            ArchitecturesSampleTheme {
                TaskManagementApp(
                    authRepository = authRepository,
                    projectRepository = projectRepository,
                    taskRepository = taskRepository,
                    preferencesManager = preferencesManager
                )
            }
        }
    }
}

@Composable
fun TaskManagementApp(
    authRepository: AuthRepository,
    projectRepository: ProjectRepository,
    taskRepository: TaskRepository,
    preferencesManager: PreferencesManager
) {
    val navController = rememberNavController()
    val currentUser = authRepository.getCurrentUserFlow().collectAsState(initial = null)
    var hasSeenOnboarding by remember { mutableStateOf(preferencesManager.hasSeenOnboarding()) }
    
    // Determine start destination
    val startDestination = when {
        !hasSeenOnboarding -> Screen.Onboarding.route
        currentUser.value == null -> Screen.Login.route
        else -> Screen.ProjectList.route
    }
    
    // Initialize controllers
    val authController = remember { AuthController(authRepository) }
    val onboardingController = remember {
        OnboardingController {
            preferencesManager.setHasSeenOnboarding(true)
            hasSeenOnboarding = true
        }
    }
    val currentUserId = currentUser.value?.id ?: ""
    val projectListController = remember(currentUserId) {
        ProjectListController(projectRepository, currentUserId)
    }
    val taskListController = remember { TaskListController(taskRepository) }
    val taskDetailController = remember { TaskDetailController(taskRepository) }
    val statisticsController = remember { StatisticsController(taskRepository) }
    val settingsController = remember { SettingsController(authRepository) }
    
    NavGraph(
        navController = navController,
        startDestination = startDestination,
        authController = authController,
        onboardingController = onboardingController,
        projectListController = projectListController,
        taskListController = taskListController,
        taskDetailController = taskDetailController,
        statisticsController = statisticsController,
        settingsController = settingsController
    )
}
