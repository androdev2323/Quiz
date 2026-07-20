package com.example.quiz.navigation

import kotlinx.serialization.Serializable

@Serializable
object ModuleListRoute

@Serializable
data class QuizRoute(
    val moduleId: String,
    val isReviewMode: Boolean
)
