package com.arcadia.aiscompose

import com.arcadia.aiscompose.Model.*
import retrofit2.Response
import retrofit2.http.*

interface BillApi {


    @GET("bill")
    suspend fun getBills(
        @Query("period") period: String? = null,
        @Query("type") type: Int? = null
    ): Response<BillResponse>

    @GET("bill/{id}")
    suspend fun getBill(
        @Path("id") id: Int
    ): Response<BillDetailResponse>

    @POST("bill")
    suspend fun insertBill(
        @Body request: BillInput
    ): Response<BillSaveResponse>

    @PUT("bill/{id}")
    suspend fun updateBill(
        @Path("id") id: Int,
        @Body request: BillInput
    ): Response<BillSaveResponse>

    @DELETE("bill/{id}")
    suspend fun deleteBill(
        @Path("id") id: Int
    ): Response<BillSaveResponse>
}
