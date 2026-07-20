package com.example.quiz.data.repo

import com.example.quiz.data.local.dao.QuestionDao
import com.example.quiz.data.local.entity.QuestionEntity
import com.example.quiz.data.remote.Retrofit.NetworkQuestionDatasourceImpl
import com.example.quiz.domain.Model.Questions
import com.example.quiz.domain.repository.QuestionRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class QuestionRepoImpl @Inject constructor(
    private val networkDataSource: NetworkQuestionDatasourceImpl,
    private val questionDao: QuestionDao
) : QuestionRepo {

    override fun getQuestionsForModule(moduleId: String): Flow<List<Questions>> {
        return questionDao.getQuestionsForModule(moduleId).map { entities ->
            entities.map { it.toQuestion() }
        }
    }

    override suspend fun fetchAndCacheQuestions(moduleId: String, url: String) {
        withContext(Dispatchers.IO) {
             val response = networkDataSource.getQuestionsFromUrl(url)
             if (response.isSuccessful && response.body() != null) {
                 val entities = response.body()!!.map { networkQuestion ->
                     QuestionEntity(
                         id = networkQuestion.id,
                         moduleId = moduleId,
                         questionText = networkQuestion.question,
                         options = networkQuestion.options,
                         correctOption = networkQuestion.correctOptionIndex ?: networkQuestion.correctOption ?: 0,
                         userSelectedOption = null
                     )
                 }
                 questionDao.insertQuestions(entities)
             }
         }
    }

    override suspend fun updateAnswerSelection(
        moduleId: String,
        questionId: Int,
        selectedOption: Int?
    ) {
        withContext(Dispatchers.IO) {
            questionDao.updateAnswer(moduleId, questionId, selectedOption)
        }
    }

    override suspend fun resetAnswers(moduleId: String) {
       withContext(Dispatchers.IO) {
            questionDao.resetAnswers(moduleId)
        }
    }
}

fun QuestionEntity.toQuestion(): Questions {
    return Questions(
        id = id,
        moduleId = moduleId,
        question = questionText,
        options = options,
        correctOption = correctOption,
        userSelectedOption = userSelectedOption
    )
}