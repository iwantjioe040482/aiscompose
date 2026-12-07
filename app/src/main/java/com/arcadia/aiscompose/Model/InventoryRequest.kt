package com.arcadia.aiscompose.Model

data class InventoryRequest(
    val name: String,
    val sn: String,
    val qty: Int,
    val location_id: Int
)