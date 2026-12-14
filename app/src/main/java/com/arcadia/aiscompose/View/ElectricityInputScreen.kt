package com.arcadia.aiscompose.View

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import com.arcadia.aiscompose.ViewModel.ElectricityViewModel
import com.arcadia.aiscompose.Model.Electricity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.arcadia.aiscompose.Model.ElectricityView
import com.arcadia.aiscompose.Model.WaterView
import com.arcadia.aiscompose.Repository.ElectricityViewModelFactory
import com.arcadia.aiscompose.Repository.WaterViewModelFactory
import com.arcadia.aiscompose.ViewModel.WaterViewModel
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import java.util.Calendar
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight

@Composable
fun ElectricityInputScreen(token: String) {

    val context = LocalContext.current

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val factory = remember { ElectricityViewModelFactory(token) }
    val viewModel: ElectricityViewModel = viewModel(factory = factory)

    LaunchedEffect(token) {
        viewModel.setToken(token)
        viewModel.fetchElectricity()
        viewModel.fetchElectricityBill()
    }

//    val viewModel: ElectricityViewModel = viewModel()
    //val electricityList by viewModel.electricityList.collectAsState()
    val electricityList : List<ElectricityView> = viewModel.electricityList
    //val estelectricbillList by viewModel.balance.collectAsState()
    val estelectricbillList: List<Double> = viewModel.balance

    val today = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    var date by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())) }
    var value by remember { mutableStateOf("") }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            // Tampilan untuk orientasi landscape
            Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("Electricity List", style = MaterialTheme.typography.headlineSmall)
//                    Spacer(modifier = Modifier.height(8.dp))
//                    Button(
//                        onClick = {
//                            viewModel.fetchElectricity()
//                            viewModel.fetchElectricityBill()
//                        },
//                        modifier = Modifier.fillMaxWidth()
//                    ) {
//                        Text("Refresh")
//                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(electricityList.size) { index ->
                            ElectricityItem(electricityList[index])
                        }
                    }

                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Est. Billing:", style = MaterialTheme.typography.bodyLarge)
//                        Text(
//                            "Rp ${"%,.2f".format(estelectricbillList)}",
//                            style = MaterialTheme.typography.titleMedium
//                        )
                        Text(
                            "Rp ${"%,.2f".format(estelectricbillList.firstOrNull() ?: 0.0)}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (yyyy-MM-dd)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = value,
                        onValueChange = { value = it },
                        label = { Text("Electricity Value") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.submitElectricity(
                                Electricity(1, date, value.toDoubleOrNull() ?: 0.0)
                            )
                            value = ""
                            viewModel.fetchElectricity()
                            viewModel.fetchElectricityBill()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Text("Submit")
                    }
                }
            }
        } else {
            // Tampilan untuk portrait
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)) {
                Spacer(modifier = Modifier.height(32.dp))

                Text("Electricity List", style = MaterialTheme.typography.headlineSmall)
//                Spacer(modifier = Modifier.height(8.dp))
//
//                Button(
//                    onClick = {
//                        viewModel.fetchElectricity()
//                        viewModel.fetchElectricityBill()
//                    },
//                    modifier = Modifier
//                        .padding(vertical = 8.dp)
//                        .fillMaxWidth()
//                ) {
//                    Text("Refresh")
//                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(electricityList.size) { index ->
                        ElectricityItem(electricityList[index])
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Est. Billing:", style = MaterialTheme.typography.bodyLarge)
//                    Text(
//                        "Rp ${"%,.2f".format(estelectricbillList)}",
//                        style = MaterialTheme.typography.titleMedium
//                    )
                    Text(
                        "Rp ${"%,.2f".format(estelectricbillList.firstOrNull() ?: 0.0)}",
                        style = MaterialTheme.typography.titleMedium
                    )

                }

                // TANGGAL - BISA DIUBAH
                Box(modifier =  Modifier.fillMaxWidth()) {

                    OutlinedTextField(
                        value = date,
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
                                if (date.isNotBlank()) {
                                    try {
                                        val dateFormat = SimpleDateFormat(
                                            "yyyy-MM-dd",
                                            Locale.US
                                        ).apply {
                                            isLenient = false
                                        }

                                        val parsedDate = dateFormat.parse(date)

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

                                        date = String.format(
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

//                OutlinedTextField(
//                    value = date,
//                    onValueChange = { date = it },
//                    label = { Text("Date (yyyy-MM-dd)") },
//                    modifier = Modifier.fillMaxWidth()
//                )

                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Electricity Value") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.submitElectricity(
                            Electricity(1, date, value.toDoubleOrNull() ?: 0.0)
                        )
                        value = ""
                        viewModel.fetchElectricity()
                        viewModel.fetchElectricityBill()
                    },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                ) {
                    Text("Submit")
                }
            }
        }
    }
}
