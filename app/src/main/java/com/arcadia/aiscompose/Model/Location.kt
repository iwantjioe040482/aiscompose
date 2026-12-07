package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class Location(

    @SerializedName("id")
    val locationId: Int = 0,

    @SerializedName("name")
    val locationName: String? = null,


)
