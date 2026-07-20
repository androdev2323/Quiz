package com.example.quiz.data.repo

import com.example.quiz.data.local.dao.ModuleDao
import com.example.quiz.data.local.entity.ModuleEntity
import com.example.quiz.data.remote.Retrofit.NetworkQuestionDatasourceImpl
import com.example.quiz.data.remote.model.toEntity
import com.example.quiz.domain.Model.QuizModule
import com.example.quiz.domain.repository.ModuleRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ModuleRepoImpl @Inject constructor(
    private val moduleDao: ModuleDao,
    private val networkDataSource: NetworkQuestionDatasourceImpl
) : ModuleRepo {

    override fun getModules(): Flow<List<QuizModule>> {
        return moduleDao.getAllModules().map { entities ->
            entities.map { it.toQuizModule() }
        }
    }

    override suspend fun refreshModules() {
        withContext(Dispatchers.IO) {
            try {
                val response = networkDataSource.getModulesFromUrl("https://gist.githubusercontent.com/dr-samrat/ee986f16da9d8303c1acfd364ece22c5/raw")
                if (response.isSuccessful && response.body() != null) {
                    val entities = response.body()!!.map { it.toEntity() }
                    moduleDao.insertModules(entities)
                }
            } catch (e: Exception) {
            }
        }
    }

    override suspend fun updateModuleProgress(
        moduleId: String,
        completed: Boolean,
        score: Int,
        totalQuestions: Int
    ) {
       withContext(Dispatchers.IO) {
            moduleDao.updateModuleProgress(moduleId, completed, score, totalQuestions)
        }
    }
}

fun ModuleEntity.toQuizModule(): QuizModule {
    return QuizModule(
        id = id,
        title = title,
        description = description,
        questionsUrl = questionsUrl,
        completed = completed,
        score = score,
        totalQuestions = totalQuestions
    )
}
