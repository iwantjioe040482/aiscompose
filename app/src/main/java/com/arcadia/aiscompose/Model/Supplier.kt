package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class  Supplier(

    @SerializedName("id")
    val supplierId: Int = 0,

    @SerializedName("name")
    val supplierName: String? = null,

    )
