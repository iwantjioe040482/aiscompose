package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class VehiclePart(
//    val partId: Int,
//    val partName: String,
//    val partNumber: String,
//    val typeId: Int? = null
    @SerializedName("id")
    val partId: Int = 0,

    @SerializedName("name")
    val partName: String? = null,

    @SerializedName("sn")
    val partNumber: String? = null,

    @SerializedName("group_name")
    val groupName: String? = null

//    @SerializedName("sn")
//    val partNumber: String? = null
)
