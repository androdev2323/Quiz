package com.example.quiz.presentation.QuizScreen

import com.example.quiz.domain.Model.Questions

data class QuizState(
    val questionList:List<Questions>,
    val currentStreak:Int,
    val currentQuestionIndex:Int,
    )

sealed interface UiState{

    data class Loading(val isDataLoaded: Boolean = false): UiState
    data class Success(val quizState: QuizState): UiState
    data class Restart(val quizState: QuizState,val maxStreak:Int,val Skipped:Int): UiState

}
