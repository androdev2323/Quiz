package com.example.quiz.data.remote.model

import com.example.quiz.data.local.entity.ModuleEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NetworkModule(
    val id: String,
    val title: String,
    val description: String,
    @SerialName("questions_url") val questionsUrl: String
)

fun NetworkModule.toEntity(): ModuleEntity {
    return ModuleEntity(
        id = id,
        title = title,
        description = description,
        questionsUrl = questionsUrl,
        completed = false,
        score = 0,
        totalQuestions = 10
    )
}
