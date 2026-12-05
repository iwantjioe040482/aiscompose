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
import com.arcadia.aiscompose.Model.YearlyTrendResponse
import java.text.NumberFormat
import java.util.Locale

@Composable
fun YearlyIncTrendContent(data: YearlyTrendResponse) {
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

                            data.years.forEachIndexed {index, month ->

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
                                        item.yearlyAmounts[month.year] ?: 0.0

                                    Text(
                                        text = currencyFormat.format(amount),
                                        style = MaterialTheme.typography.bodyMedium
                                    )

// Amount bulan sebelumnya
                                    if (index > 0) {

                                        val previousMonth = data.years[index - 1]

                                        val previousAmount =
                                            item.yearlyAmounts[previousMonth.year] ?: 0.0

                                        MonthlyIncChangeIndicator(
                                            previous = previousAmount,
                                            current = amount
                                        )

                                    } else {
                                        Text(
                                            text = "Tahun pertama",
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
        }
    }
}
//
//package com.arcadia.aiscompose.View
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.arcadia.aiscompose.Model.*
//import java.text.NumberFormat
//import java.util.Locale
//
//@Composable
//fun MonthlyTrendScreen(
//    response: MonthlyTrendResponse
//) {
//    var fromMonth by remember(response.months) {
//        mutableStateOf(response.months.firstOrNull()?.month ?: "")
//    }
//
//    var toMonth by remember(response.months) {
//        mutableStateOf(response.months.lastOrNull()?.month ?: "")
//    }
//
//    var search by remember {
//        mutableStateOf("")
//    }
//
//    val filteredMonths = remember(
//        response.months, fromMonth, toMonth
//    ) {
//        val start = minOf(fromMonth, toMonth)
//        val end = maxOf(fromMonth, toMonth)
//
//        response.months.filter {
//            it.month in start..end
//        }
//    }
//
//    val filteredData = remember(
//        response.data, filteredMonths, search
//    ) {
//        response.data.filter {
//            it.coaCode.contains(search, true) ||
//                    it.coaName.contains(search, true)
//        }
//    }
//
//    val totals = remember(filteredData, filteredMonths) {
//        filteredMonths.associate { month ->
//            month.month to filteredData.sumOf {
//                it.monthlyAmounts[month.month] ?: 0.0
//            }
//        }
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        verticalArrangement = Arrangement.spacedBy(12.dp)
//    ) {
//
//        Text(
//            "Trend Pengeluaran Bulanan",
//            style = MaterialTheme.typography.headlineSmall
//        )
//
//        // FILTER PERIODE
//        Text(
//            "Periode Analisis",
//            style = MaterialTheme.typography.titleSmall
//        )
//
//        Row(
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            MonthDropdown(
//                label = "Dari",
//                months = response.months,
//                selected = fromMonth,
//                onSelected = { fromMonth = it },
//                modifier = Modifier.weight(1f)
//            )
//
//            MonthDropdown(
//                label = "Sampai",
//                months = response.months,
//                selected = toMonth,
//                onSelected = { toMonth = it },
//                modifier = Modifier.weight(1f)
//            )
//        }
//
//        OutlinedTextField(
//            value = search,
//            onValueChange = { search = it },
//            modifier = Modifier.fillMaxWidth(),
//            label = { Text("Cari COA / Kategori") },
//            singleLine = true
//        )
//
//        // SUMMARY
//        val format = remember {
//            NumberFormat.getNumberInstance(
//                Locale("id", "ID")
//            )
//        }
//
//        if (filteredMonths.isNotEmpty()) {
//            Row(
//                horizontalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Card(
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Column(
//                        modifier = Modifier.padding(12.dp)
//                    ) {
//                        Text(
//                            "Bulan awal",
//                            style = MaterialTheme.typography.labelSmall
//                        )
//                        Text(
//                            format.format(
//                                totals[filteredMonths.first().month] ?: 0.0
//                            ),
//                            style = MaterialTheme.typography.titleMedium
//                        )
//                    }
//                }
//
//                Card(
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Column(
//                        modifier = Modifier.padding(12.dp)
//                    ) {
//                        Text(
//                            "Bulan akhir",
//                            style = MaterialTheme.typography.labelSmall
//                        )
//                        Text(
//                            format.format(
//                                totals[filteredMonths.last().month] ?: 0.0
//                            ),
//                            style = MaterialTheme.typography.titleMedium
//                        )
//                    }
//                }
//            }
//        }
//
//        // TABLE
//        if (filteredMonths.isNotEmpty()) {
//            MonthlyTrendTable(
//                months = filteredMonths,
//                data = filteredData
//            )
//        } else {
//            Text("Tidak ada data pada periode tersebut.")
//        }
//    }
//}
//
//@Composable
//private fun MonthDropdown(
//    label: String,
//    months: List<TrendMonth>,
//    selected: String,
//    onSelected: (String) -> Unit,
//    modifier: Modifier = Modifier
//) {
//    var expanded by remember { mutableStateOf(false) }
//
//    val selectedLabel = months.find {
//        it.month == selected
//    }?.label ?: "-"
//
//    Column(modifier = modifier) {
//        Text(
//            label,
//            style = MaterialTheme.typography.labelSmall
//        )
//
//        Box {
//            OutlinedButton(
//                onClick = { expanded = true },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text(
//                    selectedLabel,
//                    maxLines = 1
//                )
//            }
//
//            DropdownMenu(
//                expanded = expanded,
//                onDismissRequest = { expanded = false }
//            ) {
//                months.forEach { month ->
//                    DropdownMenuItem(
//                        text = { Text(month.label) },
//                        onClick = {
//                            onSelected(month.month)
//                            expanded = false
//                        }
//                    )
//                }
//            }
//        }
//    }
//}
