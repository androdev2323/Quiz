package com.example.quiz.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val questionsUrl: String,
    val completed: Boolean = false,
    val score: Int = 0,
    val totalQuestions: Int = 0
)
