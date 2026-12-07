package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.Location
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

object LocationRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getLocation(token: String): List<Location> {
        return api.getLocationList("Bearer $token")
    }

    suspend fun submitLocation(token: String,water: Location) {
        return api.submitLocation("Bearer $token",water,)
    }

    suspend fun updateLocation(
        token: String,
        partId: Int,
        part: Location
    ): Response<ResponseBody> {
        return api.updateLocation(token = "Bearer $token",
            id = partId,
            data = part
        )
    }
}