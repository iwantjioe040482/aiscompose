package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Model.Pricelist
import com.arcadia.aiscompose.Model.PricelistResponse
import com.arcadia.aiscompose.Model.Supplier
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

object PricelistRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getPricelist(token: String): PricelistResponse {
        return api.getPricelistList("Bearer $token")
    }


    suspend fun submitPricelist(token: String,water: Pricelist) {
        return api.submitPricelist("Bearer $token",water,)
    }

    suspend fun updatePricelist(
        token: String,
        priclistId: Int,
        part: Pricelist
    ): Response<ResponseBody> {
        return api.updatePricelist(token = "Bearer $token",
            id = priclistId,
            data = part
        )
    }
}