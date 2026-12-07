package com.arcadia.aiscompose.Model

data class InventoryItem(
    val id: Int,
    val name: String,
    val sn: String,
    val qty: Int,
    val location_id: Int,
    val location_name: String,
    val timestamp: String
)
