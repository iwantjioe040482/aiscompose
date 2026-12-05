
package com.arcadia.aiscompose.View

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.graphics.Color

@Composable
fun MonthlyTrendTable(
    months: List<com.arcadia.aiscompose.Model.TrendMonth>,
    data: List<com.arcadia.aiscompose.Model.MonthlyTrendRow>
) {
    val scrollState = rememberScrollState()

    val currencyFormat = remember {
        NumberFormat.getNumberInstance(
            Locale("id", "ID")
        ).apply {
            maximumFractionDigits = 0
        }
    }

    val totalPerMonth = remember(months, data) {
        months.associate { month ->
            month.month to data.sumOf {
                it.monthlyAmounts[month.month] ?: 0.0
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(12.dp)
            )
    ) {
        // Seluruh kolom bergerak bersama
        Column(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .width(
                    220.dp + (months.size * 125).dp
                )
        ) {

            // HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                    .padding(vertical = 12.dp)
            ) {
                HeaderCell("COA / Kategori", 220.dp)

                months.forEach { month ->
                    HeaderCell(month.label, 125.dp)
                }
            }

            HorizontalDivider()

            // DATA ROWS
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = data,
                    key = { it.coaCode }
                ) { row ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surface
                            )
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(220.dp)
                                .padding(horizontal = 10.dp)
                        ) {
                            Text(
                                row.coaCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                row.coaName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        months.forEachIndexed { index, month ->

                            val amount =
                                row.monthlyAmounts[month.month] ?: 0.0

                            val previousAmount =
                                if (index > 0) {
                                    row.monthlyAmounts[
                                        months[index - 1].month
                                    ] ?: 0.0
                                } else {
                                    null
                                }

                            val color = when {
                                previousAmount == null ->
                                    MaterialTheme.colorScheme.onSurface

                                amount > previousAmount ->
                                    MaterialTheme.colorScheme.error

                                amount < previousAmount ->
                                    Color(0xFF16A34A)

                                else ->
                                    MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .width(125.dp)
                                    .padding(horizontal = 10.dp)
                            ) {
                                Text(
                                    currencyFormat.format(amount),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = color
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                // TOTAL PER BULAN
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(vertical = 14.dp)
                    ) {
                        Text(
                            "TOTAL PENGELUARAN",
                            modifier = Modifier
                                .width(220.dp)
                                .padding(horizontal = 10.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        months.forEach { month ->
                            Text(
                                currencyFormat.format(
                                    totalPerMonth[month.month] ?: 0.0
                                ),
                                modifier = Modifier
                                    .width(125.dp)
                                    .padding(horizontal = 10.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(
    title: String,
    width: Dp
) {
    Text(
        title,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 10.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold
    )
}
