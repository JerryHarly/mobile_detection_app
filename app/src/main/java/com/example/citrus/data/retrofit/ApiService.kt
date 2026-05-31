package com.example.citrus.data.retrofit

import com.example.citrus.data.Article
import com.example.citrus.data.retrofit.response.TrashPredictResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    @Multipart
    @POST("classify")
    suspend fun predictTrash(
        @Part file: MultipartBody.Part,
    ): TrashPredictResponse


    @GET("articles")
    suspend fun getArticles(): Response<List<Article>>
}
