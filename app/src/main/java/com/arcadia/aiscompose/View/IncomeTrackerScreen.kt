package com.arcadia.aiscompose.View

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.*
import com.arcadia.aiscompose.Model.Transaction
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Visibility
//import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.ViewModel.COAIncomeViewModel
import com.arcadia.aiscompose.ViewModel.TransactionViewModel
import java.time.LocalDate
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import com.arcadia.aiscompose.Repository.COAIncomeViewModelFactory
import com.arcadia.aiscompose.Repository.TransactionViewModelFactory
import com.arcadia.aiscompose.ViewModel.COAViewModel
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.arcadia.aiscompose.Model.BalanceResponse
import com.arcadia.aiscompose.Model.COAItem
import com.arcadia.aiscompose.Model.TransactionView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import java.util.Calendar
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight


@Composable
fun IncomeTrackerScreen(token: String) {

    val context = LocalContext.current

    val interactionSource = remember {
        MutableInteractionSource()
    }

    var selectedCOAId by remember { mutableStateOf<Int?>(null) }
    var coaExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    //val vm: COAIncomeViewModel = viewModel()
 // val vm2: TransactionViewModel = viewModel()
    val factory2 = remember { COAIncomeViewModelFactory(token) }
    val vm: COAIncomeViewModel = viewModel(factory = factory2)


    val factory = remember { TransactionViewModelFactory(token) }
    val vm2 : TransactionViewModel = viewModel(factory = factory)

//    val data by vm.coaList.collectAsState()

    var transaction by remember { mutableStateOf("Cash") }
    var transactionExpanded by remember { mutableStateOf(false) }

    var tgl by remember {
//        mutableStateOf("")
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }


    LaunchedEffect(token) {
        vm2.setToken(token)
        vm2.fetchIncome()
        vm.setToken(token)
        vm.fetchCOAIncomes()
        vm.fetchCOATrans()
    }

    LaunchedEffect(transaction) {
        vm2.fetchBalanceByCOA(transaction)
    }

    val transactionList : List<TransactionView> = vm2.transactionincomeList
    //val balance by vm2.balance.collectAsState()
    val balance : List<BalanceResponse> = vm2.balance
    val data = vm.coaList
    val coaList : List<COAItem> = vm.coatransList
    var showBalance by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
//            .padding(4.dp)
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = "Tanggal",
                fontWeight = FontWeight.Medium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // TANGGAL - BISA DIUBAH
                Box(modifier = Modifier.weight(1.5f)) {

                    OutlinedTextField(
                        value = tgl,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Pilih tanggal"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {

                                val calendar = Calendar.getInstance()

//                                        val parsedDate = SimpleDateFormat(
//                                            "yyyy-MM-dd",
//                                            Locale.US
//                                        ).parse(toDateDate)
//                                        if (parsedDate != null) {
//                                            calendar.time = parsedDate
//                                        }

                                // Parse tanggal hanya jika tidak kosong
                                if (tgl.isNotBlank()) {
                                    try {
                                        val dateFormat = SimpleDateFormat(
                                            "yyyy-MM-dd",
                                            Locale.US
                                        ).apply {
                                            isLenient = false
                                        }

                                        val parsedDate = dateFormat.parse(tgl)

                                        if (parsedDate != null) {
                                            calendar.time = parsedDate
                                        }
                                    } catch (e: Exception) {
                                        // Gunakan tanggal hari ini jika format tidak valid
                                        calendar.time = Calendar.getInstance().time
                                    }
                                }


                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->

                                        tgl = String.format(
                                            Locale.US,
                                            "%04d-%02d-%02d",
                                            year,
                                            month + 1,
                                            day
                                        )

                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }
                    )
                }

//                // JAM - TIDAK BISA DIUBAH
//                OutlinedTextField(
//                    value = toDateTime,
//                    onValueChange = {},
//                    readOnly = true,
//                    label = { Text("Waktu") },
//                    modifier = Modifier.weight(1f),
//                    singleLine = true
//                )
            }
        }
        Spacer(modifier = Modifier.height(1.dp))

//        Text(
//            text = "Income Tracker",
//            style = MaterialTheme.typography.titleMedium,
//            textAlign = TextAlign.Center,
//            modifier = Modifier
//                .fillMaxWidth() // <- penting agar bisa center
//                .padding(bottom = 2.dp)
//        )

        // COA Dropdown
        COADropdownMenu(
            coaList = data,
            selectedId = selectedCOAId,
            onSelect = {
                selectedCOAId = it
                coaExpanded = true
            }
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Description
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Amount
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(2.dp))

        // ⬇️ Transaction in 1 Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

                Text(
                    text = "Transaction",
                    modifier = Modifier.weight(1f)
                )

                Box(modifier = Modifier.weight(2f)) {
                    // Transaction Dropdown - Left-Right (1 row, 2 columns)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { transactionExpanded = true }) {
                            Text(transaction)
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
                                        transactionExpanded = false
                                    }
                                )
                            }
//                            listOf(
//                                "Allo Bank",
//                                "BCA",
//                                "Blu",
//                                "Cash",
//                                "CIMB",
//                                "Dana",
//                                "Flazz",
//                                "GoPay",
//                                "Hana",
//                                "HSBC",
//                                "Mandiri",
//                                "Octo",
//                                "Ovo",
//                                "Permata",
//                                "ShopeePay"
//                            ).forEach {
//                                DropdownMenuItem(
//                                    text = { Text(it) },
//                                    onClick = {
//                                        transaction = it
//                                        transactionExpanded = false
//                                    }
//                                )
//                            }
                        }

                        val updatedDate: String =
                            balance.firstOrNull()?.updated_at ?: "1900-01-01"!!

                        Text(
                            text = "Last: $updatedDate",
                            fontSize = 13.sp
                        )
                    }

                }

        }

        Spacer(modifier = Modifier.height(2.dp))

        val balanceValue = balance.firstOrNull()?.Balance?: 0.0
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

//        Text(
//            text = "Balance: Rp ${"%,.2f".format(balanceValue)}",
//            color = Color.Green,
//            style = MaterialTheme.typography.headlineMedium
//        )
//        // Balance
//        Text(
//            text = "Balance: Rp ${"%,.2f".format(balance)}",
//            color = Color.Green,
//            style = MaterialTheme.typography.headlineMedium
//        )

        Spacer(modifier = Modifier.height(2.dp))

        // Submit Button
        Button(
            onClick = {
                val value = amount.toDoubleOrNull() ?: 0.0
                if (value > 0 && selectedCOAId != null) {
                    val newExpense = Transaction(
//                        date = LocalDate.now().toString(),
                        date = tgl.toString(),
                        coa_id = selectedCOAId!!,
                        total = value,
                        description = description,
                        priority_id = 1
                    )
                    vm2.submitIncomes(transaction, newExpense,
                        onSuccess = {
                            vm2.fetchBalanceByCOA(transaction)
                            vm2.fetchIncome()
                            amount = ""
                            description = ""
                        },
                        onError = {
                            println("Error submit: ${it.message}")
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(1.dp))

        // Expense List
        Text("Daily Income", style = MaterialTheme.typography.titleMedium,textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth() // <- penting agar bisa center
                .padding(bottom = 1.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))

        LazyColumn(modifier = Modifier
            .weight(1f)
            .navigationBarsPadding()
        ) {
            items(transactionList.size) { index ->
                TransactionItem(transactionList[index])
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}
