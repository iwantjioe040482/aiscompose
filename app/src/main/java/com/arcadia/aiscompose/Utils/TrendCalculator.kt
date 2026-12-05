package com.arcadia.aiscompose.Utils

data class MonthlyChange(
    val percentage: Double?,
    val status: String
)

fun calculateMonthlyChange(
    previous: Double,
    current: Double
): MonthlyChange {

    if (previous == 0.0 && current == 0.0) {
        return MonthlyChange(0.0, "Tetap")
    }

    if (previous == 0.0 && current > 0.0) {
        return MonthlyChange(null, "Baru")
    }

    if (previous > 0.0 && current == 0.0) {
        return MonthlyChange(-100.0, "Turun")
    }

    val percentage =
        ((current - previous) / previous) * 100.0

    return MonthlyChange(
        percentage = percentage,
        status = when {
            percentage > 0 -> "Naik"
            percentage < 0 -> "Turun"
            else -> "Tetap"
        }
    )
}
