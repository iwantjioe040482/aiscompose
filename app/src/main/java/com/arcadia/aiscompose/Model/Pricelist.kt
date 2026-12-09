package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class Pricelist(

    @SerializedName("price_id")
    val priceId: Int = 0,

    @SerializedName("part_name")
    val partName: String? = null,

    @SerializedName("supplier_name")
    val supplierNumber: String? = null,

    @SerializedName("from_date")
    val fromDate: String? = null,

    @SerializedName("to_date")
    val toDate: String? = null,

    @SerializedName("price")
    val price: Double? = null

)