package com.example.quiz.data.repo

import com.example.quiz.data.remote.Retrofit.NetworkQuestionDatasourceImpl
import com.example.quiz.data.remote.model.toQuestion
import com.example.quiz.domain.Model.Questions
import com.example.quiz.domain.repository.QuestionRepo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class QuestionRepoImpl @Inject constructor(val networkDataSource: NetworkQuestionDatasourceImpl): QuestionRepo
{
    override  fun getAllQuestions(): Flow<List<Questions>> {
        return flow {
            val response = networkDataSource.getAllQuestions()
            if (response.isSuccessful && response.body() != null) {
                emit(response.body()!!.map {
                    it.toQuestion()
                })
            } else {
                emit(emptyList<Questions>())
            }
        }
    }
}