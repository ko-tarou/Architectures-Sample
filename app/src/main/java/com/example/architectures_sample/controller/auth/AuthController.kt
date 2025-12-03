package com.example.architectures_sample.controller.auth

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.data.repository.AuthRepository
import com.example.architectures_sample.navigation.Screen
import com.example.architectures_sample.view.auth.LoginView
import com.example.architectures_sample.view.auth.SignUpView
import kotlinx.coroutines.launch

/**
 * Controller: 認証関連のビジネスロジックと状態管理
 */
class AuthController(
    private val authRepository: AuthRepository
) {
    @Composable
    fun LoginScreen(navController: NavController) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        
        LoginView(
            email = email,
            password = password,
            isLoading = isLoading,
            errorMessage = errorMessage,
            onEmailChange = { email = it },
            onPasswordChange = { password = it },
            onLoginClick = {
                isLoading = true
                errorMessage = null
                scope.launch {
                    val result = authRepository.signIn(email, password)
                    isLoading = false
                    result.onSuccess {
                        navController.navigate(Screen.ProjectList.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }.onFailure {
                        errorMessage = it.message ?: "ログインに失敗しました"
                    }
                }
            },
            onSignUpClick = {
                navController.navigate(Screen.SignUp.route)
            },
            onPasswordResetClick = {
                // Handle password reset
            }
        )
    }
    
    @Composable
    fun SignUpScreen(navController: NavController) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var displayName by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        
        SignUpView(
            displayName = displayName,
            email = email,
            password = password,
            isLoading = isLoading,
            errorMessage = errorMessage,
            onDisplayNameChange = { displayName = it },
            onEmailChange = { email = it },
            onPasswordChange = { password = it },
            onSignUpClick = {
                isLoading = true
                errorMessage = null
                scope.launch {
                    val result = authRepository.signUp(email, password, displayName)
                    isLoading = false
                    result.onSuccess {
                        navController.navigate(Screen.ProjectList.route) {
                            popUpTo(Screen.SignUp.route) { inclusive = true }
                        }
                    }.onFailure {
                        errorMessage = it.message ?: "登録に失敗しました"
                    }
                }
            },
            onBackClick = {
                navController.popBackStack()
            }
        )
    }
}

