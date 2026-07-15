package com.example.quiz.domain.repository

import com.example.quiz.domain.Model.Questions
import kotlinx.coroutines.flow.Flow

interface QuestionRepo {
    fun  getAllQuestions(): Flow<List<Questions>>
}