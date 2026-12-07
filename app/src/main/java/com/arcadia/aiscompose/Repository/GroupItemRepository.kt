package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

object GroupItemRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getGroupItem(token: String): List<GroupItem> {
        return api.getGroupItem("Bearer $token")
    }


    suspend fun submitGroupItem(token: String,water: GroupItem) {
        return api.submitGroupItem("Bearer $token",water,)
    }

    suspend fun updateGroupItem(
        token: String,
        partId: Int,
        part: GroupItem
    ): Response<ResponseBody> {
        return api.updateGroupItem(token = "Bearer $token",
            id = partId,
            data = part
        )
    }
}