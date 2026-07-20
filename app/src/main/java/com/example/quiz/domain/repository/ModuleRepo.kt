package com.example.quiz.domain.repository

import com.example.quiz.domain.Model.QuizModule
import kotlinx.coroutines.flow.Flow

interface ModuleRepo {
    fun getModules(): Flow<List<QuizModule>>
    suspend fun refreshModules()
    suspend fun updateModuleProgress(moduleId: String, completed: Boolean, score: Int, totalQuestions: Int)
}
