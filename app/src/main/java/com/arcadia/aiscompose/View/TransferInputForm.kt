package com.arcadia.aiscompose.View

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.Model.COAItem
import com.arcadia.aiscompose.Model.TaxItem
import com.arcadia.aiscompose.Model.TransferResponse
import com.arcadia.aiscompose.Repository.COAIncomeViewModelFactory
import com.arcadia.aiscompose.Repository.TransactionViewModelFactory
import com.arcadia.aiscompose.ViewModel.COAIncomeViewModel
import com.arcadia.aiscompose.ViewModel.ElectricityViewModel
import com.arcadia.aiscompose.ViewModel.TransactionViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
//import androidx.compose.ui.text.input.KeyboardOptions
import java.util.Calendar
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferInputForm(token: String) {

    val context = LocalContext.current

    val interactionSource = remember {
        MutableInteractionSource()
    }

    //    val viewModel: TransactionViewModel = viewModel()
    val paymentOptions = listOf("BCA","Blue", "CIMB", "Cash","Flazz","GoPay","Hana","HSBC","Mandiri","Octo", "Ovo", "ShopeePay")

    var source by rememberSaveable { mutableStateOf(paymentOptions.first()) }
    var destination by rememberSaveable { mutableStateOf(paymentOptions.last()) }
    var amountText by rememberSaveable { mutableStateOf("") }

    var expandedSource by rememberSaveable { mutableStateOf(false) }
    var expandedDestination by rememberSaveable { mutableStateOf(false) }

//    val transferResult by viewModel.transferResult.collectAsState()
    val factory = remember { TransactionViewModelFactory(token) }
    val vm2 : TransactionViewModel = viewModel(factory = factory)

    val factory2 = remember { COAIncomeViewModelFactory(token) }
    val vm: COAIncomeViewModel = viewModel(factory = factory2)

    val transferResult by vm2.transferResult.collectAsState()

    var tgl by rememberSaveable {
//        mutableStateOf("")
        mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()))
    }

    LaunchedEffect(token) {
        vm2.setToken(token)
        vm.setToken(token)
        vm.fetchCOATrans()
    }

    //val transferResult : List<TransferResponse?> = vm2.transferResult
    //val transferResult by viewModel.transferResult
    val coaList : List<COAItem> = vm.coatransList
    //val coaListto : List<COAItem> = vm.coatransList

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 96.dp,   // pindahkan ke sini
            bottom = 80.dp
        )
        , verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Spacer(modifier = Modifier.height(48.dp))
        }

        item {

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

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

            // Source Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedSource,
                onExpandedChange = { expandedSource = !expandedSource }
            ) {
                OutlinedTextField(
                    readOnly = true,
                    value = source,
                    onValueChange = {},
                    label = { Text("Dari") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSource) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expandedSource,
                    onDismissRequest = { expandedSource = false }
                ) {
                    coaList.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.coa_name) },
                            onClick = {
                                source = item.route_name  // Simpan value (route_name)
                                expandedSource = false
                            }
                        )
                    }
//                paymentOptions.forEach {
//                    DropdownMenuItem(
//                        text = { Text(it) },
//                        onClick = {
//                            source = it
//                            expandedSource = false
//                        }
//                    )
//                }
                }
            }
        }

         item {
             // Destination Dropdown
             ExposedDropdownMenuBox(
                 expanded = expandedDestination,
                 onExpandedChange = { expandedDestination = !expandedDestination }
             ) {
                 OutlinedTextField(
                     readOnly = true,
                     value = destination,
                     onValueChange = {},
                     label = { Text("Ke") },
                     trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDestination) },
                     modifier = Modifier.menuAnchor().fillMaxWidth()
                 )

                 ExposedDropdownMenu(
                     expanded = expandedDestination,
                     onDismissRequest = { expandedDestination = false }
                 ) {
                     coaList.forEach { item ->
                         DropdownMenuItem(
                             text = { Text(item.coa_name) },
                             onClick = {
                                 destination = item.route_name  // Simpan value (route_name)
                                 expandedDestination = false
                             }
                         )
                     }
//                paymentOptions.forEach {
//                    DropdownMenuItem(
//                        text = { Text(it) },
//                        onClick = {
//                            destination = it
//                            expandedDestination = false
//                        }
//                    )
//                }
                 }
             }
         }

        item {
            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("Jumlah") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                //keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
            )
        }

        item {
            // Submit Button
            Button(
                onClick = {
                    if (amountText.isNotBlank())
                    {
                        vm2.submitTransfer(source, destination, amountText.toDoubleOrNull() ?: 0.0,tgl)
                        source =paymentOptions.first()
                        destination=paymentOptions.last()
                        amountText=""
                    }
//                isSending = true
//                result = null
//                val transferRequest = TransferRequest(from, to, amount.toIntOrNull() ?: 0)

//                // Jalankan di coroutine scope
//                CoroutineScope(Dispatchers.IO).launch {
//                    try {
//                        val response = ApiClient.api.postTransfer(transferRequest)
//                        withContext(Dispatchers.Main) {
//                            isSending = false
//                            result = if (response.isSuccessful) "Success" else "Failed"
//                        }
//                    } catch (e: Exception) {
//                        withContext(Dispatchers.Main) {
//                            isSending = false
//                            result = "Error: ${e.message}"
//                        }
//                    }
//                }
                },
                //enabled = !isSending,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit")
            }

        }
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                // Form submit transfer (dari sebelumnya)

                transferResult.firstOrNull()?.let { result ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Message: ${result.message}")
                    Text("From: ${result.data.from}")
                    Text("To: ${result.data.to}")
                    Text("Amount: ${result.data.amount}")
                }
            }
        }
    }
}