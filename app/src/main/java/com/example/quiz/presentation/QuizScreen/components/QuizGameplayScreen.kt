package com.example.quiz.presentation.QuizScreen.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.quiz.R
import com.example.quiz.presentation.QuizScreen.QuizState

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuizGameplayScreen(
    quizState: QuizState,
    isReviewMode: Boolean = false,
    onAnswerSelected: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onQuestionIndexChanged: (Int) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "StreakPulse")
    val streakScale by if (quizState.currentStreak > 3) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "StreakScale"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    val questions = quizState.questionList
    val currentIndex = quizState.currentQuestionIndex
    val totalQuestions = questions.size

    val pagerState = rememberPagerState(
        initialPage = currentIndex,
        pageCount = { totalQuestions }
    )

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != currentIndex) {
            onQuestionIndexChanged(pagerState.currentPage)
        }
    }

    LaunchedEffect(currentIndex) {
        if (pagerState.currentPage != currentIndex) {
            pagerState.animateScrollToPage(currentIndex)
        }
    }

    val currentQuestion = questions[currentIndex]
    val isAnswered = currentQuestion.userSelectedOption != null

    var timerProgress by remember(currentIndex) { mutableFloatStateOf(1f) }

    LaunchedEffect(currentIndex, isAnswered, isReviewMode) {
        if (isReviewMode) {
            timerProgress = 1f
            return@LaunchedEffect
        }
        if (!isAnswered) {
            val remainingTime = (timerProgress * 2000).toInt()
            if (remainingTime > 0) {
                androidx.compose.animation.core.animate(
                    initialValue = timerProgress,
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = remainingTime,
                        easing = androidx.compose.animation.core.LinearEasing
                    )
                ) { value, _ ->
                    timerProgress = value
                }

                if (timerProgress <= 0f) {
                    onAnswerSelected(-1)
                    onNextQuestion()
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F0B3C))
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color(0xFF2A244D))
                    .clickable { onBackClicked() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "←",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (isReviewMode) "Review Mode" else "Quiz Arena",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${currentIndex + 1} of $totalQuestions",
                color = Color(0xFFCBC3D7),
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Streak:",
                    color = Color(0xFFCBC3D7),
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                Text(
                    text = "🔥",
                    fontSize = 18.sp,
                    modifier = Modifier.scale(streakScale)
                )
                Text(
                    text = "${quizState.currentStreak}",
                    color = if (quizState.currentStreak > 3) Color(0xFFFF5252) else Color(0xFF4EDEA3),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        QuizProgressBar(
            questions = questions,
            currentIndex = currentIndex,
            timerProgress = if (isAnswered) 1f else timerProgress
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) { page ->
            val pageQuestion = questions[page]
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF2A244D), shape = RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pageQuestion.question,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            lineHeight = 30.sp
                        ),
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pageQuestion.options.forEachIndexed { index, option ->
                        val isSelected = pageQuestion.userSelectedOption == index
                        val isCorrect = pageQuestion.correctOption == index
                        val hasAnswered = pageQuestion.userSelectedOption != null

                        val backgroundColor = when {
                            isSelected && isCorrect -> Color(0xFF4EDEA3).copy(alpha = 0.2f)
                            isSelected && !isCorrect -> Color(0xFFFF5252).copy(alpha = 0.2f)
                            hasAnswered && isCorrect -> Color(0xFF4EDEA3).copy(alpha = 0.2f)
                            else -> Color(0xFF2A244D)
                        }

                        val borderColor = when {
                            isSelected && isCorrect -> Color(0xFF4EDEA3)
                            isSelected && !isCorrect -> Color(0xFFFF5252)
                            hasAnswered && isCorrect -> Color(0xFF4EDEA3)
                            isSelected -> Color(0xFFD0BCFF)
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(backgroundColor)
                                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable(enabled = !hasAnswered) {
                                    onAnswerSelected(index)
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = option,
                                color = if (hasAnswered && isCorrect) Color(0xFF4EDEA3) else Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isReviewMode && !isAnswered) {
                SkipButton(modifier = Modifier.weight(0.35f)) {
                    onAnswerSelected(-1)
                    onNextQuestion()
                }
            }
            Button(
                onClick = {
                    if (isReviewMode && currentIndex == questions.lastIndex) {
                        onBackClicked()
                    } else {
                        onNextQuestion()
                    }
                },
                enabled = isReviewMode || isAnswered,
                modifier = Modifier
                    .weight(if (isReviewMode || isAnswered) 1f else 0.65f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5D50C6),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF5D50C6).copy(alpha = 0.5f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = if (currentIndex == questions.lastIndex) {
                        if (isReviewMode) "Finish Review" else "Finish"
                    } else {
                        "Next Question"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
fun SkipButton(modifier: Modifier = Modifier, onButtonClicked: () -> Unit) {
    Column(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xFF2A244D))
            .clickable(onClick = { onButtonClicked() }),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
    ) {
        Image(painter = painterResource(R.drawable.ic_skip), contentDescription = "Skip Icon")
        Text(
            text = "Skip",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xffCBC3D7)
            )
        )
    }
}