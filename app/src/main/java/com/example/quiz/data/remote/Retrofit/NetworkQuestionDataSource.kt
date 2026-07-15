package com.example.quiz.data.remote.Retrofit

import com.example.quiz.data.remote.model.NetworkQuestion
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import javax.inject.Inject

interface NetworkQuestionDataSource{

    suspend fun getAllQuestions(): Response<List<NetworkQuestion>>
}
