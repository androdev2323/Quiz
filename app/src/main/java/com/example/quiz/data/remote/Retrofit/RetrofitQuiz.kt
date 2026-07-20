package com.example.quiz.data.remote.Retrofit

import com.example.quiz.data.remote.model.NetworkModule
import com.example.quiz.data.remote.model.NetworkQuestion
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url
import javax.inject.Inject

interface RetrofitQuizApi {
    @GET("dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw")
    suspend fun getQuestions(): Response<List<NetworkQuestion>>

    @GET
    suspend fun getQuestionsFromUrl(@Url url: String): Response<List<NetworkQuestion>>

    @GET
    suspend fun getModulesFromUrl(@Url url: String): Response<List<NetworkModule>>
}

class NetworkQuestionDatasourceImpl @Inject constructor(
    val api: RetrofitQuizApi
): NetworkQuestionDataSource{
    override suspend fun getAllQuestions(): Response<List<NetworkQuestion>> {
        return api.getQuestions()
    }

    override suspend fun getQuestionsFromUrl(url: String): Response<List<NetworkQuestion>> {
        return api.getQuestionsFromUrl(url)
    }

    override suspend fun getModulesFromUrl(url: String): Response<List<NetworkModule>> {
        return api.getModulesFromUrl(url)
    }
}
