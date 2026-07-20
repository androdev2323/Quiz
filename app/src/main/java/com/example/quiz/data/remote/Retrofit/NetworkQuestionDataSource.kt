package com.example.quiz.data.remote.Retrofit

import com.example.quiz.data.remote.model.NetworkModule
import com.example.quiz.data.remote.model.NetworkQuestion
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import javax.inject.Inject

interface NetworkQuestionDataSource{

    suspend fun getAllQuestions(): Response<List<NetworkQuestion>>

    suspend fun getQuestionsFromUrl(url: String): Response<List<NetworkQuestion>>

    suspend fun getModulesFromUrl(url: String): Response<List<NetworkModule>>
}
