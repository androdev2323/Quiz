package com.example.quiz.presentation.QuizScreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quiz.domain.Model.Questions
import com.example.quiz.domain.repository.QuestionRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizScreenViewmodel @Inject constructor(val repo: QuestionRepo) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading(isDataLoaded = false))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var loadedQuestions: List<Questions> = emptyList()
    private var isSplashFinished = false

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        isSplashFinished = false
        _uiState.value = UiState.Loading(isDataLoaded = false)
        viewModelScope.launch {
            repo.getAllQuestions().collectLatest { questions ->
                loadedQuestions = questions
                val state = _uiState.value
                if (state is UiState.Loading) {
                    _uiState.value = UiState.Loading(isDataLoaded = true)
                }
                checkTransitionToSuccess()
            }
        }
    }

    fun onLoadingFinished() {
        isSplashFinished = true
        checkTransitionToSuccess()
    }

    private fun checkTransitionToSuccess() {
        if (isSplashFinished && loadedQuestions.isNotEmpty()) {
            Log.d("ganesh","we are here")
            _uiState.value = UiState.Success(
                QuizState(
                    questionList = loadedQuestions,
                    currentQuestionIndex = 0,
                    currentStreak = 0
                )
            )
        }
    }

    fun onAnswerSelected(selectedOptionIndex: Int) {
        val state = _uiState.value
        if (state is UiState.Success) {
            val quizState = state.quizState
            val currentIndex = quizState.currentQuestionIndex
            val questions = quizState.questionList

            if (currentIndex in questions.indices) {
                val currentQuestion = questions[currentIndex]
                if (currentQuestion.userSelectedOption == null) {
                    val updatedQuestion = currentQuestion.copy(userSelectedOption = selectedOptionIndex)
                    val updatedList = questions.toMutableList().apply {
                        set(currentIndex, updatedQuestion)
                    }
                    val isCorrect = selectedOptionIndex == currentQuestion.correctOption
                    val updatedStreak = if (isCorrect) quizState.currentStreak + 1 else 0

                    _uiState.value = UiState.Success(
                        quizState.copy(
                            questionList = updatedList,
                            currentStreak = updatedStreak
                        )
                    )
                }
            }
        }
    }

    fun onNextQuestion() {
        val state = _uiState.value
        if (state is UiState.Success) {
            val quizState = state.quizState
            val currentIndex = quizState.currentQuestionIndex
            val questions = quizState.questionList

            if (currentIndex < questions.lastIndex) {
                _uiState.value = UiState.Success(
                    quizState.copy(currentQuestionIndex = currentIndex + 1)
                )
            } else {
                val maxStreak = calculateMaxStreak(questions)
                val skipped = questions.count { it.userSelectedOption == -1 || it.userSelectedOption == null }
                _uiState.value = UiState.Restart(
                    quizState = quizState,
                    maxStreak = maxStreak,
                    Skipped = skipped
                )
            }
        }
    }

    private fun calculateMaxStreak(questions: List<Questions>): Int {
        var maxStreak = 0
        var currentStreak = 0
        for (q in questions) {
            val isCorrect = q.userSelectedOption != null && q.userSelectedOption == q.correctOption
            if (isCorrect) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak)
            } else {
                currentStreak = 0
            }
        }
        return maxStreak
    }

    fun updateQuestionIndex(index: Int) {
        val state = _uiState.value
        if (state is UiState.Success) {
            val quizState = state.quizState
            if (index in quizState.questionList.indices) {
                _uiState.value = UiState.Success(
                    quizState.copy(currentQuestionIndex = index)
                )
            }
        }
    }

    fun restartGame() {
        val state = _uiState.value
        val currentQuestions = when (state) {
            is UiState.Success -> state.quizState.questionList
            is UiState.Restart -> state.quizState.questionList
            else -> emptyList()
        }

        if (currentQuestions.isNotEmpty()) {
            val resetQuestions = currentQuestions.map { it.copy(userSelectedOption = null) }
            _uiState.value = UiState.Success(
                QuizState(
                    questionList = resetQuestions,
                    currentQuestionIndex = 0,
                    currentStreak = 0
                )
            )
        } else {
            loadQuestions()
        }
    }
}