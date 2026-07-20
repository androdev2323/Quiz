package com.example.quiz.presentation.QuizScreen

import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quiz.presentation.QuizScreen.components.QuizGameplayScreen
import com.example.quiz.presentation.QuizScreen.components.QuizSuccessScreen
import com.example.quiz.presentation.QuizScreen.components.SplashLoadingScnreen

@Composable
fun QuizScreen(
    viewModel: QuizScreenViewmodel,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    QuizScreenContent(
        state = state,
        onAnswerSelected = viewModel::onAnswerSelected,
        onNextQuestion = viewModel::onNextQuestion,
        onRestartClicked = viewModel::restartGame,
        onLoadingFinished = viewModel::onLoadingFinished,
        onQuestionIndexChanged = viewModel::updateQuestionIndex,
        onBackClicked = onBackClicked,
        onFinishClicked = {
            viewModel.finishQuiz()
            onBackClicked()
        },
        modifier = modifier
    )
}

@Composable
private fun QuizScreenContent(
    state: UiState,
    onAnswerSelected: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onRestartClicked: () -> Unit,
    onLoadingFinished: () -> Unit,
    onQuestionIndexChanged: (Int) -> Unit,
    onBackClicked: () -> Unit,
    onFinishClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        is UiState.Loading -> {
            var progress by remember { mutableFloatStateOf(0f) }
            LaunchedEffect(state.isDataLoaded) {
                if (!state.isDataLoaded) {
                    androidx.compose.animation.core.animate(
                        initialValue = progress,
                        targetValue = 90f,
                        animationSpec = tween(durationMillis = 1800)
                    ) { value, _ ->
                        progress = value
                    }
                } else {
                    val remainingProgress = 100f - progress
                    val duration = (remainingProgress * 20).toInt().coerceAtLeast(400)

                    androidx.compose.animation.core.animate(
                        initialValue = progress,
                        targetValue = 100f,
                        animationSpec = tween(durationMillis = duration)
                    ) { value, _ ->
                        progress = value
                    }
                    onLoadingFinished()
                }
            }
            SplashLoadingScnreen(progress = progress)
        }
        is UiState.ModuleSelection -> {
            LaunchedEffect(Unit) {
                onBackClicked()
            }
        }
        is UiState.Success -> {
            QuizGameplayScreen(
                quizState = state.quizState,
                isReviewMode = state.isReviewMode,
                onAnswerSelected = onAnswerSelected,
                onNextQuestion = onNextQuestion,
                onQuestionIndexChanged = onQuestionIndexChanged,
                onBackClicked = onBackClicked,
                modifier = modifier.fillMaxSize()
            )
        }
        is UiState.Restart -> {
            val quizState = state.quizState
            val correctAnswers = quizState.questionList.count { it.userSelectedOption == it.correctOption }
            QuizSuccessScreen(
                score = correctAnswers,
                totalQuestions = quizState.questionList.size,
                maxStreak = state.maxStreak,
                skipped = state.Skipped,
                onRestartClicked = onRestartClicked,
                onFinishClicked = onFinishClicked
            )
        }
    }
}
