package com.example.quiz.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "questions",
    primaryKeys = ["id", "moduleId"],
    foreignKeys = [
        ForeignKey(
            entity = ModuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["moduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["moduleId"])]
)
data class QuestionEntity(
    val id: Int,
    val moduleId: String,
    val questionText: String,
    val options: List<String>,
    val correctOption: Int,
    val userSelectedOption: Int? = null
)
