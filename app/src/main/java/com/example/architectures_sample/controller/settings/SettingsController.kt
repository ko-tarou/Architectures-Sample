package com.example.architectures_sample.controller.settings

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.data.repository.AuthRepository
import com.example.architectures_sample.view.settings.SettingsView
import kotlinx.coroutines.launch

/**
 * Controller: ビジネスロジックと状態管理を担当
 * Viewは直接操作せず、Viewに状態とコールバックを渡す
 */
class SettingsController(
    private val authRepository: AuthRepository
) {
    @Composable
    fun SettingsScreen(navController: NavController) {
        // 状態管理（Controllerの責務）
        var darkTheme by remember { mutableStateOf(false) }
        var notificationsEnabled by remember { mutableStateOf(true) }
        val currentUser = authRepository.getCurrentUserFlow().collectAsState(initial = null).value
        val scope = rememberCoroutineScope()
        
        // Viewに状態とコールバックを渡す
        SettingsView(
            currentUser = currentUser,
            darkTheme = darkTheme,
            notificationsEnabled = notificationsEnabled,
            onDarkThemeChanged = { darkTheme = it },
            onNotificationsEnabledChanged = { notificationsEnabled = it },
            onBackClick = { navController.popBackStack() },
            onLogoutClick = {
                scope.launch {
                    authRepository.signOut()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        )
    }
}
