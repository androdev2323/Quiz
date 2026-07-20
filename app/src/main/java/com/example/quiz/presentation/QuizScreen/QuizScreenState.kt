package com.example.quiz.presentation.QuizScreen

import com.example.quiz.domain.Model.Questions
import com.example.quiz.domain.Model.QuizModule

data class QuizState(
    val questionList: List<Questions>,
    val currentStreak: Int,
    val currentQuestionIndex: Int
)

sealed interface UiState {
    data class Loading(val isDataLoaded: Boolean = false) : UiState
    data class ModuleSelection(val modules: List<QuizModule>) : UiState
    data class Success(
        val quizState: QuizState,
        val selectedModule: QuizModule,
        val isReviewMode: Boolean = false
    ) : UiState
    data class Restart(
        val quizState: QuizState,
        val maxStreak: Int,
        val Skipped: Int,
        val selectedModule: QuizModule
    ) : UiState
}
