package com.example.quiz.data.remote.model

import com.example.quiz.domain.Model.Questions
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkQuestion(
   val id:Int,
    val question:String,
    val options:List<String>,
   @SerialName("correctOptionIndex")
    val correctOption:Int
)

fun NetworkQuestion.toQuestion(): Questions{
   return Questions(
       id = this.id,
       question = this.question,
       options = this.options,
       correctOption = this.correctOption,

   )
}