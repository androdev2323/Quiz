package com.example.quiz.domain.Model

import kotlinx.serialization.SerialName

data class Questions(
    val id: Int,
    val moduleId: String,
    val question: String,
    val options: List<String>,
    val correctOption: Int,
    val elapsedTime: Long = 120_000L,
    val userSelectedOption: Int? = null
)
