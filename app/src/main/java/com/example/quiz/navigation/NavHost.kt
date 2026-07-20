package com.example.quiz.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.quiz.presentation.ModuleSelection.ModuleSelectionScreen
import com.example.quiz.presentation.ModuleSelection.ModuleSelectionViewmodel
import com.example.quiz.presentation.QuizScreen.QuizScreen
import com.example.quiz.presentation.QuizScreen.QuizScreenViewmodel

@Composable
fun QuizNavHost(
    navController: NavHostController,
    moduleSelectionViewModel: ModuleSelectionViewmodel,
    quizViewModel: QuizScreenViewmodel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ModuleListRoute,
        modifier = modifier
    ) {
        composable<ModuleListRoute> {
            val modules by moduleSelectionViewModel.modules.collectAsStateWithLifecycle()
            ModuleSelectionScreen(
                modules = modules,
                onModuleSelected = { module, isReview ->
                    quizViewModel.startQuizForModule(module, isReview)
                    navController.navigate(QuizRoute(moduleId = module.id, isReviewMode = isReview))
                }
            )
        }

        composable<QuizRoute> {
            QuizScreen(
                viewModel = quizViewModel,
                onBackClicked = {
                    quizViewModel.exitToModuleSelection()
                    navController.popBackStack(ModuleListRoute, false)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
