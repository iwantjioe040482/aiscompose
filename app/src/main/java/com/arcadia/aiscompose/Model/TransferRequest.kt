package com.arcadia.aiscompose.Model

data class TransferRequest(
    val from: String,
    val to: String,
    val amount: Double,
    val tgl: String
)

data class TransferResponse(
    val message: String,
    val data: TransferRequest
)
