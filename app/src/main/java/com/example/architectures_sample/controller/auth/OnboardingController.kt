package com.example.architectures_sample.controller.auth

import androidx.compose.runtime.*
import androidx.navigation.NavController
import com.example.architectures_sample.navigation.Screen
import com.example.architectures_sample.view.auth.OnboardingPage
import com.example.architectures_sample.view.auth.OnboardingView

/**
 * Controller: オンボーディングのビジネスロジックと状態管理
 */
class OnboardingController(
    private val onComplete: () -> Unit
) {
    @Composable
    fun OnboardingScreen(navController: NavController) {
        var currentPage by remember { mutableStateOf(0) }
        val pages = listOf(
            OnboardingPage(
                title = "タスク管理を簡単に",
                description = "プロジェクト単位でタスクを管理し、効率的に作業を進めましょう"
            ),
            OnboardingPage(
                title = "進捗を可視化",
                description = "プロジェクトの進捗状況を一目で確認できます"
            ),
            OnboardingPage(
                title = "オフライン対応",
                description = "インターネット接続がなくても、基本的な機能を利用できます"
            )
        )
        
        OnboardingView(
            currentPage = currentPage,
            pages = pages,
            onPreviousClick = { currentPage-- },
            onNextClick = { currentPage++ },
            onCompleteClick = {
                onComplete()
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            }
        )
    }
}

