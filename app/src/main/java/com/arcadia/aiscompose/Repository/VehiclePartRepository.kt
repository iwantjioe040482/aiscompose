package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

object VehiclePartRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getVehiclePart(token: String): List<VehiclePart> {
        return api.getVehiclePartList("Bearer $token")
    }


    suspend fun submitVehiclePart(token: String,water: VehiclePart) {
        return api.submitVehcilePart("Bearer $token",water,)
    }

    suspend fun updateVehiclePart(
        token: String,
        partId: Int,
        part: VehiclePart
    ): Response<ResponseBody> {
        return api.updateVehcilePart(token = "Bearer $token",
            id = partId,
            data = part
        )
    }
}