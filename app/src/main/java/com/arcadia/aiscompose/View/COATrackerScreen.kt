package com.arcadia.aiscompose.View


import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.ViewModel.COAViewModel
import com.arcadia.aiscompose.ViewModel.TransactionViewModel
import com.arcadia.aiscompose.Model.BalanceResponse
import com.arcadia.aiscompose.Model.TransactionView
import com.arcadia.aiscompose.Repository.COAViewModelFactory
import com.arcadia.aiscompose.Repository.TransactionViewModelFactory
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import com.arcadia.aiscompose.Model.COAItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import java.util.Calendar
import androidx.compose.ui.text.font.FontWeight
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun COATrackerScreen(token: String) {
    //val vm: COAViewModel = viewModel()
    //val vm2: TransactionViewModel = viewModel()
    val factory2 = remember { COAViewModelFactory(token) }
    val factory = remember { TransactionViewModelFactory(token) }

    val vm2 : TransactionViewModel = viewModel(factory = factory)
    val vm: COAViewModel = viewModel(factory = factory2)

    var transaction by remember { mutableStateOf("Cash") }
    var coaname by remember { mutableStateOf("Cash") }
    var transactionExpanded by remember { mutableStateOf(false) }

    val defaultFromDate = remember {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.timeInMillis
    }

    val defaultToDate = remember {
        Calendar.getInstance().timeInMillis
    }

    var fromDate by remember {
        mutableStateOf<Long?>(defaultFromDate)
    }

    var toDate by remember {
        mutableStateOf<Long?>(defaultToDate)
    }

//    var fromDate by remember { mutableStateOf<Long?>(null) }
//    var toDate by remember { mutableStateOf<Long?>(null) }

    var showFromDatePicker by remember { mutableStateOf(false) }
    var showToDatePicker by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(token) {
        vm2.setToken(token)
        vm.setToken(token)

//        vm2.fetchExpense()
//        vm.fetchCOAExpense()
        vm.fetchCOAAll()

    }

    LaunchedEffect(transaction,coaname,
        fromDate,
        toDate,
        refreshTrigger) {
        vm2.fetchBalanceByCOA(transaction)
        vm2.fetchExpenseByCoa(coaname,
            formatApiDate(fromDate),
            formatApiDate(toDate))
    }


    val balance : List<BalanceResponse> = vm2.balance
    //val balance by vm2.balance.collectAsState()
    //val transactionList by vm2.transactionList.collectAsState()
    val transactionList : List<TransactionView> = vm2.transactionList
    val coaList : List<COAItem> = vm.coatransList
    var showBalance by remember { mutableStateOf(false) }

    if (showFromDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = fromDate
        )

        DatePickerDialog(
            onDismissRequest = { showFromDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    fromDate = datePickerState.selectedDateMillis
                    showFromDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFromDatePicker = false
                }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showToDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = toDate
        )

        DatePickerDialog(
            onDismissRequest = { showToDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    toDate = datePickerState.selectedDateMillis
                    showToDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showToDatePicker = false
                }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "COA Tracker",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth() // <- penting agar bisa center
                .padding(bottom = 1.dp)
        )

        Spacer(modifier = Modifier.height(1.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { showFromDatePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Dari: ${formatDate(fromDate)}")
            }

            OutlinedButton(
                onClick = { showToDatePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Sampai: ${formatDate(toDate)}")
            }

            IconButton(
                onClick = { refreshTrigger++ }
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh"
                )
            }
        }

        Spacer(modifier = Modifier.height(1.dp))

        // Transaction Dropdown - Left-Right (1 row, 2 columns)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Transaction",
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline()
            )

            Box(
                modifier = Modifier
                    .weight(2f)
                    .alignByBaseline()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { transactionExpanded = true }) {
                        Text(coaname)
                    }
                    DropdownMenu(
                        expanded = transactionExpanded,
                        onDismissRequest = { transactionExpanded = false }
                    ) {
                        coaList.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.coa_name) },
                                onClick = {
                                    transaction = item.route_name  // Simpan value (route_name)
                                    coaname=item.coa_name
                                    transactionExpanded = false
                                }
                            )
                        }
                    }


                    val updatedDate: String = balance.firstOrNull()?.updated_at ?: "1900-01-01"!!

                    Text(
                        text = "Last: $updatedDate",
                        //color = Color.Green,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(1.dp))


        val balanceValue = balance.firstOrNull()?.Balance ?: 0.0
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showBalance)
                    "Balance : Rp ${"%,.2f".format(balanceValue)}"
                else
                    "Balance : *****",
                color = if (showBalance) Color.Green else Color.Unspecified,
                style = MaterialTheme.typography.headlineSmall
            )

            IconButton(onClick = { showBalance = !showBalance }) {
                Icon(
                    imageVector = if (showBalance) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (showBalance) "Sembunyikan" else "Tampilkan"
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        LazyColumn(modifier = Modifier
            .weight(1f)
            .navigationBarsPadding()) {
            items(transactionList.size) { index ->
                TransactionItem(transactionList[index])
            }
        }
    }
}

fun formatDate(date: Long?): String {
    return date?.let {
        java.text.SimpleDateFormat(
            "dd-MM-yyyy",
            java.util.Locale("id", "ID")
        ).format(java.util.Date(it))
    } ?: "Pilih"
}

fun formatApiDate(date: Long?): String? {
    return date?.let {
        Instant.ofEpochMilli(it)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(DateTimeFormatter.ISO_LOCAL_DATE)
    }
}