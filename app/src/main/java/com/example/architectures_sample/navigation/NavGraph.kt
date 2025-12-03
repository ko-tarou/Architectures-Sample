package com.example.architectures_sample.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.architectures_sample.controller.auth.AuthController
import com.example.architectures_sample.controller.auth.OnboardingController
import com.example.architectures_sample.controller.project.ProjectListController
import com.example.architectures_sample.controller.settings.SettingsController
import com.example.architectures_sample.controller.statistics.StatisticsController
import com.example.architectures_sample.controller.task.TaskDetailController
import com.example.architectures_sample.controller.task.TaskListController

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object ProjectList : Screen("project_list")
    object TaskList : Screen("task_list/{projectId}") {
        fun createRoute(projectId: String) = "task_list/$projectId"
    }
    object TaskDetail : Screen("task_detail/{taskId}") {
        fun createRoute(taskId: String) = "task_detail/$taskId"
    }
    object TaskEdit : Screen("task_edit/{taskId}") {
        fun createRoute(taskId: String) = "task_edit/$taskId"
    }
    object TaskCreate : Screen("task_create/{projectId}") {
        fun createRoute(projectId: String) = "task_create/$projectId"
    }
    object ProjectCreate : Screen("project_create")
    object ProjectEdit : Screen("project_edit/{projectId}") {
        fun createRoute(projectId: String) = "project_edit/$projectId"
    }
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String,
    authController: AuthController,
    onboardingController: OnboardingController,
    projectListController: ProjectListController,
    taskListController: TaskListController,
    taskDetailController: TaskDetailController,
    statisticsController: StatisticsController,
    settingsController: SettingsController
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Splash.route) {
            // Splash screen will be handled in MainActivity
        }
        
        composable(Screen.Onboarding.route) {
            onboardingController.OnboardingScreen(navController)
        }
        
        composable(Screen.Login.route) {
            authController.LoginScreen(navController)
        }
        
        composable(Screen.SignUp.route) {
            authController.SignUpScreen(navController)
        }
        
        composable(Screen.ProjectList.route) {
            projectListController.ProjectListScreen(navController)
        }
        
        composable(Screen.ProjectCreate.route) {
            projectListController.ProjectCreateScreen(navController)
        }
        
        composable(
            route = Screen.ProjectEdit.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            projectListController.ProjectEditScreen(navController, projectId)
        }
        
        composable(
            route = Screen.TaskList.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            taskListController.TaskListScreen(navController, projectId)
        }
        
        composable(
            route = Screen.TaskCreate.route,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId") ?: ""
            taskListController.TaskCreateScreen(navController, projectId)
        }
        
        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            taskDetailController.TaskDetailScreen(navController, taskId)
        }
        
        composable(
            route = Screen.TaskEdit.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: ""
            taskDetailController.TaskEditScreen(navController, taskId)
        }
        
        composable(Screen.Statistics.route) {
            statisticsController.StatisticsScreen(navController)
        }
        
        composable(Screen.Settings.route) {
            settingsController.SettingsScreen(navController)
        }
    }
}

