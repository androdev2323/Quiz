package com.example.quiz.domain.repository

import com.example.quiz.domain.Model.Questions
import kotlinx.coroutines.flow.Flow

interface QuestionRepo {
    fun getQuestionsForModule(moduleId: String): Flow<List<Questions>>
    suspend fun fetchAndCacheQuestions(moduleId: String, url: String)
    suspend fun updateAnswerSelection(moduleId: String, questionId: Int, selectedOption: Int?)
    suspend fun resetAnswers(moduleId: String)
}