package com.arcadia.aiscompose.View

import com.arcadia.aiscompose.ViewModel.TransactionViewModel
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.fillMaxSize
import com.arcadia.aiscompose.Model.DailyReport
import com.arcadia.aiscompose.Repository.TransactionViewModelFactory
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import android.util.Log

@Composable
fun DailyExpenseScreen(token: String) {
    //, viewModel: TransactionViewModel = viewModel()
//    val factory = remember { TransactionViewModelFactory(token) }
//    val viewModel: TransactionViewModel = viewModel(factory = factory)
    val factory = remember { TransactionViewModelFactory(token) }
    val vm2 : TransactionViewModel = viewModel(factory = factory)

//    , viewModel: TransactionViewModel = viewModel()
//    val data by viewModel.dailyexpenseList.collectAsState()
    LaunchedEffect(token) {
        vm2.setToken(token)
//        vm2.fetchDailyExpense()
        val sdf = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.US
        )

        val cal = java.util.Calendar.getInstance()
        val toDate = sdf.format(cal.time)

        cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
        val fromDate = sdf.format(cal.time)

        vm2.fetchDailyExpense(fromDate, toDate)
    }

    val data : List<DailyReport> = vm2.dailyexpenseList

//    LaunchedEffect(true) {
//        viewModel.fetchDailyExpense()
//    }

//    LaunchedEffect(token) {
//        viewModel.setToken(token)
//        viewModel.fetchDailyExpense()
//    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 56.dp)
    ) {
        // Tampilkan layar hanya jika data sudah diisi
        if (data.isNotEmpty()) {

            DailyExpenseChartView(data = data,
                onFilterDate = { fromDate, toDate ->

                    Log.d("DAILY_EXPENSE", "From: $fromDate")
                    Log.d("DAILY_EXPENSE", "To: $toDate")

                    // Request API berdasarkan tanggal pilihan
                    vm2.fetchDailyExpense(
                        fromDate,
                        toDate
                    )
                }
            ) // 👈 satu chart per item
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}



