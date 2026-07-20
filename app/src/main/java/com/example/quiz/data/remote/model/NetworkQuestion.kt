package com.example.quiz.data.remote.model

import com.example.quiz.domain.Model.Questions
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int? = null,
    val correctOption: Int? = null
)

fun NetworkQuestion.toQuestion(): Questions{
   return Questions(
       id = this.id,
       moduleId = "",
       question = this.question,
       options = this.options,
       correctOption = this.correctOptionIndex ?: this.correctOption ?: 0
   )
}