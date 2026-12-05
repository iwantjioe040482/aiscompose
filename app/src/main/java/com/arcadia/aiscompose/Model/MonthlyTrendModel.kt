package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class MonthlyTrendApiResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: MonthlyTrendResponse?
)

data class MonthlyTrendResponse(
    @SerializedName("months")
    val months: List<TrendMonth> = emptyList(),

    @SerializedName("data")
    val data: List<MonthlyTrendRow> = emptyList(),

    @SerializedName("totalAllCoa")
    val totalAllCoa: Map<String, Double> = emptyMap(),

    @SerializedName("grandTotal")
    val grandTotal: Double = 0.0

)

data class TrendMonth(
    @SerializedName("month")
    val month: String,

    @SerializedName("label")
    val label: String
)

data class MonthlyTrendRow(
    @SerializedName("coaCode")
    val coaCode: String,

    @SerializedName("coaName")
    val coaName: String,

    @SerializedName("monthlyAmounts")
    val monthlyAmounts: Map<String, Double> = emptyMap()
)