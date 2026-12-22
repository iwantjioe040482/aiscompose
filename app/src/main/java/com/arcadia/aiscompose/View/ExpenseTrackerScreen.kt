package com.arcadia.aiscompose.View


import android.app.DatePickerDialog
import androidx.compose.runtime.*
import com.arcadia.aiscompose.Model.Transaction
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.unit.dp
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.ViewModel.COAViewModel
import com.arcadia.aiscompose.ViewModel.TransactionViewModel
import java.time.LocalDate
import androidx.compose.runtime.collectAsState
import com.arcadia.aiscompose.Model.BalanceResponse
import com.arcadia.aiscompose.Model.TransactionView
import com.arcadia.aiscompose.Model.WaterView
import com.arcadia.aiscompose.Repository.COAViewModelFactory
import com.arcadia.aiscompose.ViewModel.WaterViewModel
import com.arcadia.aiscompose.Repository.TransactionRepository
import com.arcadia.aiscompose.Repository.TransactionViewModelFactory
import com.arcadia.aiscompose.Repository.WaterViewModelFactory
import androidx.compose.ui.text.style.TextAlign
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import com.arcadia.aiscompose.Model.COAItem
import java.util.TimeZone
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontWeight
import java.util.Calendar
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerScreen(token: String) {

    val context = LocalContext.current

    val interactionSource = remember {
        MutableInteractionSource()
    }

    //val vm: COAViewModel = viewModel()
    //val vm2: TransactionViewModel = viewModel()
    val factory2 = remember { COAViewModelFactory(token) }
    val factory = remember { TransactionViewModelFactory(token) }

    val vm2 : TransactionViewModel = viewModel(factory = factory)
    val vm: COAViewModel = viewModel(factory = factory2)

    var transaction by rememberSaveable { mutableStateOf("Cash") }
    var transactionExpanded by rememberSaveable { mutableStateOf(false) }

    var selectedCOAId by rememberSaveable { mutableStateOf<Int?>(null) }
    var coaExpanded by rememberSaveable { mutableStateOf(false) }

    var description by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }

    var priority by rememberSaveable { mutableStateOf("Keinginan") }
    var priorityExpanded by rememberSaveable { mutableStateOf(false) }

    var tgl by rememberSaveable {
//        mutableStateOf("")
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }


    LaunchedEffect(token) {
        vm2.setToken(token)
        vm.setToken(token)

        vm2.fetchExpense()
        vm.fetchCOAExpense()
        vm.fetchCOATrans()
    }

    LaunchedEffect(transaction) {
        vm2.fetchBalanceByCOA(transaction)
    }


    val balance : List<BalanceResponse> = vm2.balance
    //val balance by vm2.balance.collectAsState()
    //val transactionList by vm2.transactionList.collectAsState()
    val transactionList : List<TransactionView> = vm2.transactionList
    val coaList : List<COAItem> = vm.coatransList


    var showBalance by remember { mutableStateOf(false) }

    Log.d("COA_UI", "size=${coaList.size}, names=${coaList.map { it.coa_name }}")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Spacer(modifier = Modifier.height(40.dp))

//        Text(
//            text = "Expense Tracker",
//            style = MaterialTheme.typography.titleMedium,
//            textAlign = TextAlign.Center,
//            modifier = Modifier
//                .fillMaxWidth() // <- penting agar bisa center
//                .padding(bottom = 1.dp)
//        )

        // Transaction Dropdown - Left-Right (1 row, 2 columns)
        Row(
            modifier = Modifier
                .fillMaxWidth(),
//                .padding(vertical = 1.dp),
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
                    .weight(1f)
                    .alignByBaseline()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
//                        .padding(horizontal = 1.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { transactionExpanded = true }) {
                        Text(transaction)
                    }
//                    DropdownMenu(
//                        expanded = transactionExpanded,
//                        onDismissRequest = { transactionExpanded = false }
//                    ) {
//                        coaList.forEach { item ->
//                            DropdownMenuItem(
//                                text = { Text(item.coa_name) },
//                                onClick = {
//                                    transaction = item.route_name  // Simpan value (route_name)
//                                    transactionExpanded = false
//                                }
//                            )
//                        }
////                        listOf(
////                            "Allo Bank",
////                            "Blu",
////                            "BCA",
////                            "Cash",
////                            "CIMB",
////                            "Dana",
////                            "Flazz",
////                            "GoPay",
////                            "Hana",
////                            "HSBC",
////                            "Mandiri",
////                            "Octo",
////                            "Ovo",
////                            "Permata",
////                            "ShopeePay"
////                        ).forEach {
////                            DropdownMenuItem(
////                                text = { Text(it) },
////                                onClick = {
////                                    transaction = it
////                                    transactionExpanded = false
////                                }
////                            )
////                        }
//                    }

                    DropdownMenu(
                        expanded = transactionExpanded,
                        onDismissRequest = {
                            transactionExpanded = false
                        },
                        modifier = Modifier.heightIn(max = 600.dp)
                    ) {
                        coaList.forEach { item ->

                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = item.coa_name,
                                        maxLines = 1
                                    )
                                },
                                onClick = {
                                    transaction = item.route_name
                                    transactionExpanded = false
                                }
                            )
                        }
                    }
// di atas, satu kali saja

//                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//
//                    val defaultDate =
//                        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse("1900-01-01")!!
//
//                    val lastupdate = balance.firstOrNull()?.Updated_at ?: defaultDate
//                    val lastupdated = dateFormat.format(lastupdate)

//                    val lastupdated by remember(balance) {
//                        derivedStateOf {
//                            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
//                            val defaultDate = dateFormat.parse("1900-01-01")!!
//                            val lastupdate = balance.firstOrNull()?.Updated_at ?: defaultDate
//                            dateFormat.format(lastupdate)
//                        }
//                    }

//                    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
//                    val defaultDate = remember { dateFormat.parse("1900-01-01")!! }

                    // Format ISO 8601 seperti "2025-07-21T12:15:56.000Z"
//                    val dateFormatIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
//                        timeZone = TimeZone.getTimeZone("UTC")
//                    }

//                    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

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

//        if (showBalance) {
//            Text(
//                text = "Balance: Rp ${"%,.2f".format(balanceValue)}",
//                color = Color.Green,
//                style = MaterialTheme.typography.headlineSmall
//            )
//        }
//        // Balance
//        Text(
//            text = "Balance: Rp ${"%,.2f".format(balance)}",
//            color = Color.Green,
//            style = MaterialTheme.typography.headlineMedium
//        )

        Spacer(modifier = Modifier.height(1.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

//            Text(
//                text = "Tanggal",
//                fontWeight = FontWeight.Medium
//            )
//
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

        // COA Dropdown
        //Text("COA")
        Box(modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            //.padding(8.dp)
        )
        {
            //OutlinedButton(onClick = { coaExpanded = true }, modifier = Modifier.fillMaxWidth()) {
            //    Text(selectedCOAId?.toString() ?: "Pilih COA")
            //}
            COADropdownMenu(
                coaList = vm.coaList,
                selectedId = selectedCOAId,
                onSelect = {
                    selectedCOAId = it
                    coaExpanded = false
                }
            )
        }

        Spacer(modifier = Modifier.height(1.dp))

        // Description
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(1.dp))

        // Amount
        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(1.dp))

        // Priority Dropdown - Left-Right (1 row, 2 columns)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Priority",
                modifier = Modifier
                    .weight(1f)
                    .alignByBaseline()
            )

            Box(
                modifier = Modifier
                    .weight(2f)
                    .alignByBaseline()
            ) {
                TextButton(onClick = { priorityExpanded = true }) {
                    Text(priority)
                }
                DropdownMenu(
                    expanded = priorityExpanded,
                    onDismissRequest = { priorityExpanded = false }
                ) {
                    listOf("Keinginan", "Kebutuhan").forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                priority = it
                                priorityExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(1.dp))

        // Submit Button
        Button(
            onClick = {
                val value = amount.toDoubleOrNull() ?: 0.0
                val priorityId = if (priority == "Kebutuhan") 2 else 1

                if (value > 0 && selectedCOAId != null) {
                    val newExpense = Transaction(
//                        date = LocalDate.now().toString(),
                        date = tgl.toString(),
                        coa_id = selectedCOAId!!,
                        total = value,
                        description = description,
                        priority_id = priorityId
                    )
                    Log.d("TransViewModel","ke sini")

                    vm2.submitExpenses(transaction, newExpense,
                        onSuccess = {
                            vm2.fetchBalanceByCOA(transaction)
                            vm2.fetchExpense()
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
        Text("Daily Expense", style = MaterialTheme.typography.titleMedium,textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth() // <- penting agar bisa center
                .padding(bottom = 1.dp)
        )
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
