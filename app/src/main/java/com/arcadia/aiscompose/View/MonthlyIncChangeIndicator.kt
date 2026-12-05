
package com.arcadia.aiscompose.View

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.arcadia.aiscompose.Utils.calculateMonthlyChange
import java.util.Locale

@Composable
fun MonthlyIncChangeIndicator(
    previous: Double,
    current: Double,
    modifier: Modifier = Modifier
) {
    val result = calculateMonthlyChange(
        previous = previous,
        current = current
    )

    val color = when (result.status) {
        "Turun" -> MaterialTheme.colorScheme.error
        "Naik" -> Color(0xFF16A34A)
        "Baru" -> Color(0xFF2563EB)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val label = when (result.status) {
        "Baru" -> "↑ Baru"
        "Naik" -> "↑ ${
            String.format(
                Locale.US,
                "%.1f",
                result.percentage
            )
        }%"
        "Turun" -> "↓ ${
            String.format(
                Locale.US,
                "%.1f",
                kotlin.math.abs(result.percentage!!)
            )
        }%"
        else -> "→ 0%"
    }

    Text(
        text = label,
        modifier = modifier,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}
