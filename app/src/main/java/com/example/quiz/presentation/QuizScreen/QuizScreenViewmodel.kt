package com.example.quiz.presentation.QuizScreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quiz.domain.Model.Questions
import com.example.quiz.domain.Model.QuizModule
import com.example.quiz.domain.repository.QuestionRepo
import com.example.quiz.domain.repository.ModuleRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizScreenViewmodel @Inject constructor(
    val repo: QuestionRepo,
    val moduleRepo: ModuleRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading(isDataLoaded = false))
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private var loadedQuestions: List<Questions> = emptyList()
    private var isSplashFinished = false

    private var currentModule: QuizModule? = null
    private var isReviewMode = false

    fun startQuizForModule(module: QuizModule, reviewMode: Boolean) {
        currentModule = module
        isReviewMode = reviewMode
        loadedQuestions = emptyList()
        isSplashFinished = false
        _uiState.update { UiState.Loading(isDataLoaded = false) }

        viewModelScope.launch {
            try {
                if (!reviewMode) {
                    repo.resetAnswers(module.id)
                    repo.fetchAndCacheQuestions(module.id, module.questionsUrl)
                }
            } catch (e: Exception) {

            }


            try {
                val questions = repo.getQuestionsForModule(module.id).first()
                loadedQuestions = questions
            } catch (e: Exception) {

            }
            _uiState.update { UiState.Loading(isDataLoaded = true) }
        }
    }

    fun onLoadingFinished() {
        isSplashFinished = true
        checkTransitionToSuccess()
    }

    private fun checkTransitionToSuccess() {
        val module = currentModule ?: return
        _uiState.update { state ->
            if (state is UiState.Loading && isSplashFinished && loadedQuestions.isNotEmpty()) {
                UiState.Success(
                    quizState = QuizState(
                        questionList = loadedQuestions,
                        currentQuestionIndex = 0,
                        currentStreak = 0
                    ),
                    selectedModule = module,
                    isReviewMode = isReviewMode
                )
            } else {
                state
            }
        }
    }

    fun onAnswerSelected(selectedOptionIndex: Int) {
        _uiState.update { state ->
            if (state is UiState.Success && !state.isReviewMode) {
                val quizState = state.quizState
                val currentIndex = quizState.currentQuestionIndex
                val questions = quizState.questionList

                if (currentIndex in questions.indices) {
                    val currentQuestion = questions[currentIndex]
                    if (currentQuestion.userSelectedOption == null) {
                        viewModelScope.launch {
                            repo.updateAnswerSelection(state.selectedModule.id, currentQuestion.id, selectedOptionIndex)
                        }

                        val updatedQuestion = currentQuestion.copy(userSelectedOption = selectedOptionIndex)
                        val updatedList = questions.toMutableList().apply {
                            set(currentIndex, updatedQuestion)
                        }
                        val isCorrect = selectedOptionIndex == currentQuestion.correctOption
                        val updatedStreak = if (isCorrect) quizState.currentStreak + 1 else 0

                        UiState.Success(
                            quizState = quizState.copy(
                                questionList = updatedList,
                                currentStreak = updatedStreak
                            ),
                            selectedModule = state.selectedModule,
                            isReviewMode = isReviewMode
                        )
                    } else {
                        state
                    }
                } else {
                    state
                }
            } else {
                state
            }
        }
    }

    fun onNextQuestion() {
        _uiState.update { state ->
            if (state is UiState.Success) {
                val quizState = state.quizState
                val currentIndex = quizState.currentQuestionIndex
                val questions = quizState.questionList

                if (currentIndex < questions.lastIndex) {
                    UiState.Success(
                        quizState = quizState.copy(currentQuestionIndex = currentIndex + 1),
                        selectedModule = state.selectedModule,
                        isReviewMode = state.isReviewMode
                    )
                } else {
                    if (!state.isReviewMode) {
                        val maxStreak = calculateMaxStreak(questions)
                        val skipped = questions.count { it.userSelectedOption == -1 || it.userSelectedOption == null }
                        UiState.Restart(
                            quizState = quizState,
                            maxStreak = maxStreak,
                            Skipped = skipped,
                            selectedModule = state.selectedModule
                        )
                    } else {
                        state
                    }
                }
            } else {
                state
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
        _uiState.update { state ->
            if (state is UiState.Success) {
                val quizState = state.quizState
                if (index in quizState.questionList.indices) {
                    UiState.Success(
                        quizState = quizState.copy(currentQuestionIndex = index),
                        selectedModule = state.selectedModule,
                        isReviewMode = state.isReviewMode
                    )
                } else {
                    state
                }
            } else {
                state
            }
        }
    }

    fun finishQuiz() {
        val state = _uiState.value
        if (state is UiState.Restart) {
            val module = state.selectedModule
            val correctAnswers = state.quizState.questionList.count { it.userSelectedOption == it.correctOption }
            viewModelScope.launch {
                moduleRepo.updateModuleProgress(
                    moduleId = module.id,
                    completed = true,
                    score = correctAnswers,
                    totalQuestions = state.quizState.questionList.size
                )
            }
        }
        _uiState.update { UiState.Loading(isDataLoaded = false) }
    }

    fun exitToModuleSelection() {
        _uiState.update { UiState.Loading(isDataLoaded = false) }
    }

    fun restartGame() {
        val state = _uiState.value
        val module = when (state) {
            is UiState.Success -> state.selectedModule
            is UiState.Restart -> state.selectedModule
            else -> null
        }

        if (module != null) {
            startQuizForModule(module, false)
        }
    }
}