package com.arcadia.aiscompose.Model

data class Bill(
    val id: Int,
    val period: String,
    val type: Int,
    val total: Double,
    val start: Double,
    val end: Double,
    val disc: Double,
    val denda: Double,
    val usage_value: Double? = null,
    val tariff: Double? = null
) {
    val billType: String
        get() = if (type == 1) "Listrik" else "Air"

    val usage: Double
        get() = end - start
}

data class BillResponse(
    val success: Boolean,
    val total: Int,
    val data: List<Bill>
)

data class BillDetailResponse(
    val success: Boolean,
    val data: Bill
)

data class BillInput(
    val period: String,
    val type: Int,
    val start: Double,
    val end: Double,
    val disc: Double,
    val denda: Double
)

data class BillSaveResponse(
    val success: Boolean,
    val message: String,
    val data: BillSaveResult? = null
)

data class BillSaveResult(
    val usage: Double,
    val subtotal: Double,
    val total: Double,
    val tariff: Double,
    val period: String,
    val type: Int
)

