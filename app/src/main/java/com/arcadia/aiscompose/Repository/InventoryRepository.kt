package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.InventoryItem
import com.arcadia.aiscompose.Model.InventoryRequest
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

class InventoryRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getInventory(): List<InventoryItem> {
        val response = api.getInventory()

        if (!response.isSuccessful) {
            throw Exception("Gagal mengambil data: ${response.code()}")
        }

        return response.body() ?: emptyList()
    }
    suspend fun addInventory(
        data: InventoryRequest
    ) {
        val response = api.addInventory(data)

        if (!response.isSuccessful) {
            throw Exception("Gagal menyimpan data: ${response.code()}")
        }
    }

}