package com.example.quiz.data.remote.Retrofit

import com.example.quiz.data.remote.model.NetworkQuestion
import retrofit2.Response
import retrofit2.http.GET
import javax.inject.Inject

interface RetrofitQuizApi {
    @GET("dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw")
    suspend fun getQuestions(): Response<List<NetworkQuestion>>
}

class NetworkQuestionDatasourceImpl @Inject constructor(
    val api: RetrofitQuizApi
): NetworkQuestionDataSource{
    override suspend fun getAllQuestions(): Response<List<NetworkQuestion>> {
        return api.getQuestions()
    }

}
