package com.example.quiz.presentation.QuizScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.quiz.domain.Model.Questions

@Composable
fun QuizProgressBar(
    questions: List<Questions>,
    currentIndex: Int,
    timerProgress: Float,
    modifier: Modifier = Modifier
) {
    val totalQuestions = questions.size
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (i in 0 until totalQuestions) {
            val segmentProgress = when {
                i < currentIndex -> 1f
                i == currentIndex -> timerProgress
                else -> 0f
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF2A244D))
            ) {
                if (segmentProgress > 0f) {
                    val question = questions[i]
                    val hasAnswered = question.userSelectedOption != null

                    val color = if (hasAnswered) {
                        val isCorrect = question.userSelectedOption == question.correctOption
                        if (isCorrect) Color(0xFF4EDEA3) else Color(0xFFFF5252)
                    } else {
                        Color(0xFFD0BCFF)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(segmentProgress)
                            .fillMaxHeight()
                            .background(color)
                    )
                }
            }
        }
    }
}
