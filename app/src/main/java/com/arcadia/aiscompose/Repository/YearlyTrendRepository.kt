package com.arcadia.aiscompose.Repository

import retrofit2.Response
import retrofit2.http.GET
import com.arcadia.aiscompose.Model.YearlyTrendApiResponse
import retrofit2.http.Header

interface YearlyTrendApi {

    @GET("yearly-trend")
    suspend fun getYearlyTrend(@Header("Authorization") token: String): Response<YearlyTrendApiResponse>

    @GET("yearly-inc-trend")
    suspend fun getYearlyIncTrend(@Header("Authorization") token: String): Response<YearlyTrendApiResponse>
}


class YearlyTrendRepository(
    private val api: YearlyTrendApi
) {
    suspend fun getYearlyTrend(token: String) =
        api.getYearlyTrend(token)

    suspend fun getYearlyIncTrend(token: String) =
        api.getYearlyIncTrend(token)
}