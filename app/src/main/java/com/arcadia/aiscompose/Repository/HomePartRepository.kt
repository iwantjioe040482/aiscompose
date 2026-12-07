package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

object HomePartRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getHomePart(token: String): List<HomePart> {
        return api.getHomePartList("Bearer $token")
    }


    suspend fun submitHomePart(token: String,water: HomePart) {
        return api.submitHomePart("Bearer $token",water,)
    }

    suspend fun updateHomePart(
        token: String,
        partId: Int,
        part: HomePart
    ): Response<ResponseBody> {
        return api.updateHomePart(token = "Bearer $token",
            id = partId,
            data = part
        )
    }
}