package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class PricelistResponse(

    @SerializedName("success")
    val success: Boolean = false,

    @SerializedName("total")
    val total: Int = 0,

    @SerializedName("data")
    val data: List<Pricelist> = emptyList()
)