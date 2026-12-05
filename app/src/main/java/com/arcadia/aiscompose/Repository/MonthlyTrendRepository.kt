package com.arcadia.aiscompose.Repository

import com.arcadia.aiscompose.Model.MonthlyTrendApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

interface MonthlyTrendApi {

    @GET("monthly-trend")
    suspend fun getMonthlyTrend(@Header("Authorization") token: String): Response<MonthlyTrendApiResponse>

    @GET("monthly-inc-trend")
    suspend fun getMonthlyIncTrend(@Header("Authorization") token: String): Response<MonthlyTrendApiResponse>
}

class MonthlyTrendRepository(
    private val api: MonthlyTrendApi
) {
    suspend fun getMonthlyTrend(token: String) =
        api.getMonthlyTrend(token)
    suspend fun getMonthlyIncTrend(token: String) =
        api.getMonthlyIncTrend(token)
}