package com.arcadia.aiscompose.View

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arcadia.aiscompose.Model.MonthlyTrendResponse
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MonthlyTrendContent(
    data: MonthlyTrendResponse
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        Text(
            text = "Monthly Financial Trend",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(data.data) { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "${item.coaCode} - ${item.coaName}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.horizontalScroll(
                                rememberScrollState()
                            )
                        ) {

                            data.months.forEachIndexed {index, month ->

                                Column(
                                    modifier = Modifier
                                        .width(125.dp)
                                        .padding(end = 12.dp)
                                ) {

                                    Text(
                                        text = month.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    val amount =
                                        item.monthlyAmounts[month.month] ?: 0.0

                                    Text(
                                        text = currencyFormat.format(amount),
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    // Amount bulan sebelumnya
                                    if (index > 0) {

                                        val previousMonth = data.months[index - 1]

                                        val previousAmount =
                                            item.monthlyAmounts[previousMonth.month] ?: 0.0

                                        MonthlyChangeIndicator(
                                            previous = previousAmount,
                                            current = amount
                                        )

                                    } else {
                                        Text(
                                            text = "Bulan pertama",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // TOTAL ALL COA
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "TOTAL EXPENSE",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.horizontalScroll(
                                rememberScrollState()
                            )
                        ) {

                            data.months.forEachIndexed { index, month ->

                                Column(
                                    modifier = Modifier
                                        .width(125.dp)
                                        .padding(end = 12.dp)
                                ) {

                                    Text(
                                        text = month.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    val total =
                                        data.totalAllCoa[month.month] ?: 0.0

                                    Text(
                                        text = currencyFormat.format(total),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    // Amount bulan sebelumnya
                                    if (index > 0) {

                                        val previousMonth = data.months[index - 1]

                                        val previousAmount =
                                            data.totalAllCoa[previousMonth.month] ?: 0.0

                                        MonthlyChangeIndicator(
                                            previous = previousAmount,
                                            current = total
                                        )

                                    } else {
                                        Text(
                                            text = "Bulan pertama",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                }

                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        HorizontalDivider()

                        Text(
                            text = "Grand Total: ${
                                currencyFormat.format(data.grandTotal)
                            }",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}