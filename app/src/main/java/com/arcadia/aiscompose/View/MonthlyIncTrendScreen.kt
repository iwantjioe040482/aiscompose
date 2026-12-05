package com.arcadia.aiscompose.View

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arcadia.aiscompose.Model.*
import com.arcadia.aiscompose.ViewModel.*
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.Repository.MonthlyTrendViewModelFactory
import com.arcadia.aiscompose.ViewModel.MonthlyTrendViewModel

@Composable
fun MonthlyIncTrendScreen(token: String) {
    val context = LocalContext.current

    val viewModel: MonthlyTrendViewModel = viewModel(
        factory = MonthlyTrendViewModelFactory(context,token)
    )
    val monthlyTrend by viewModel.monthlyTrend.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(token) {
        viewModel.loadMonthlyIncTrend(token)
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                loading -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(text = error!!)
                }

                monthlyTrend != null -> {
                    MonthlhyIncTrendContent(
                        data = monthlyTrend!!
                    )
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
