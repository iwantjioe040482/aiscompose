package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class YearlyTrendApiResponse(
    val success: Boolean,
    val data: YearlyTrendResponse

)

data class TrendYear(
    val year: String,
    val label: String
)

data class YearlyTrendRow(
    val coaCode: String,
    val coaName: String,
    val yearlyAmounts: Map<String, Double>
)

data class YearlyTrendResponse(
    val years: List<TrendYear>,
    val data: List<YearlyTrendRow>,
    val totalAllCoa: Map<String, Double> = emptyMap(),
    val grandTotal: Double = 0.0
)
