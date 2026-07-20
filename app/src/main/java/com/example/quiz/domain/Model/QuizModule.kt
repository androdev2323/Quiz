package com.example.quiz.domain.Model

data class QuizModule(
    val id: String,
    val title: String,
    val description: String,
    val questionsUrl: String,
    val completed: Boolean,
    val score: Int,
    val totalQuestions: Int
)
