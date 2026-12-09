package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Model.Supplier
import com.arcadia.aiscompose.PartApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Response
import okhttp3.ResponseBody

object SupplierRepository {
    private val api: PartApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // ganti dengan URL kamu
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(PartApi::class.java)
    }

    suspend fun getSupplier(token: String): List<Supplier> {
        return api.getSupplierList("Bearer $token")
    }


    suspend fun submitSupplier(token: String,water: Supplier) {
        return api.submitSupplier("Bearer $token",water,)
    }

    suspend fun updateSupplier(
        token: String,
        supplierId: Int,
        part: Supplier
    ): Response<ResponseBody> {
        return api.updateSupplier(token = "Bearer $token",
            id = supplierId,
            data = part
        )
    }
}