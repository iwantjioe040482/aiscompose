
package com.arcadia.aiscompose.Model

import com.google.gson.annotations.SerializedName

data class GroupItem(

    @SerializedName("id")
    val groupId: Int = 0,

    @SerializedName("name")
    val groupName: String? = null,

)
