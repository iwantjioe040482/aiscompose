package com.arcadia.aiscompose.View

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.Model.Water
import com.arcadia.aiscompose.Model.WaterView
import com.arcadia.aiscompose.Repository.VehiclePartViewModelFactory
import com.arcadia.aiscompose.Repository.WaterViewModelFactory
import com.arcadia.aiscompose.ViewModel.VehiclePartViewModel
import com.arcadia.aiscompose.ViewModel.WaterViewModel

@Composable
fun VehiclePartScreen(token: String) {

    val factory = remember { VehiclePartViewModelFactory("") }
    val viewModel: VehiclePartViewModel = viewModel(factory = factory)

    var partName by remember { mutableStateOf("") }
    var partNumber by remember { mutableStateOf("") }
    var groupName by remember { mutableStateOf("") }
    var typeId by remember { mutableStateOf("1") }

    var showScanner by remember { mutableStateOf(false) }

    var editId by remember { mutableIntStateOf(0) }

    var errorMessage by remember { mutableStateOf("") }

    val vehiclepartList = viewModel.waterList

//    val parts = remember {
//        mutableStateListOf<VehiclePart>()
//    }

    LaunchedEffect(token) {
        viewModel.setToken(token)
        viewModel.fetchVehiclePart()
    }

    val waterList : List<VehiclePart> = viewModel.waterList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {

//        Text(
//            text = "MASTER VEHICLE PART",
//            fontSize = 22.sp,
//            fontWeight = FontWeight.Bold
//        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Text(
                    text = "Input Data Part",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = partName,
                    onValueChange = { partName = it },
                    label = { Text("Part Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = partNumber,
                    onValueChange = { partNumber = it },
                    label = { Text("Part Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                showScanner = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan Barcode"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

//                OutlinedTextField(
//                    value = typeId,
//                    onValueChange = { typeId = it },
//                    label = { Text("Type ID (Optional)") },
//                    modifier = Modifier.fillMaxWidth(),
//                    keyboardOptions = KeyboardOptions(
//                        keyboardType = KeyboardType.Number
//                    ),
//                    singleLine = true
//                )

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {

                        errorMessage = ""

                        if (partName.isBlank() ||
                            partNumber.isBlank()
                        ) {
                            errorMessage =
                                "Part Name dan Part Number wajib diisi"
                            return@Button
                        }

//                        val duplicate = parts.any {
//                            it.partNumber == partNumber.trim() &&
//                                    it.partId != editId
//                        }
//
//                        if (duplicate) {
//                            errorMessage =
//                                "Part Number sudah terdaftar"
//                            return@Button
//                        }

                        val vehiclePart = VehiclePart(
                            partId = editId,
                            partName = partName.trim(),
                            partNumber = partNumber.trim(),
                            groupName =groupName.trim()
                        )

                        if (editId == 0) {

//                            val newId =
//                                (parts.maxOfOrNull { it.partId } ?: 0) + 1

                            viewModel.submitVechilePart(VehiclePart(1, partName.trim(), partNumber.trim()))
//                            value = ""
                            viewModel.fetchVehiclePart()
//                            viewModel.fetchWaterBill()

//                            parts.add(
//                                VehiclePart(
//                                    partId = newId,
//                                    partName = partName.trim(),
//                                    partNumber = partNumber.trim()
////                                    typeId = typeId.toIntOrNull()
//                                )
//                            )

                        } else {

                            // UPDATE
                            viewModel.updateVehiclePart(vehiclePart)

//                            val index = parts.indexOfFirst {
//                                it.partId == editId
//                            }
//
//                            if (index >= 0) {
//                                parts[index] = VehiclePart(
//                                    partId = editId,
//                                    partName = partName.trim(),
//                                    partNumber = partNumber.trim()
////                                    typeId = typeId.toIntOrNull()
//                                )
//                            }
                        }

                        partName = ""
                        partNumber = ""
                        groupName=""
                        typeId = "1"
                        editId = 0
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (editId == 0) "SIMPAN PART"
                        else "UPDATE PART"
                    )
                }

                if (editId != 0) {
                    TextButton(
                        onClick = {
                            partName = ""
                            partNumber = ""
                            groupName=""
                            typeId = "1"
                            editId = 0
                            errorMessage = ""
                        }
                    ) {
                        Text("Batal Edit")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Data Master Part",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        // TABLE HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF263A5B))
                .padding(10.dp)
        ) {
            TableText("No", 0.5f, Color.White)
            TableText("Part Name", 1.3f, Color.White)
            TableText("Part Number", 1.3f, Color.White)
            TableText("Group Name", 0.5f, Color.White)
//            TableText("Type", 0.5f, Color.White)
            TableText("Action", 0.8f, Color.White)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(vehiclepartList) { part ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    TableText(
                        part.partId.toString(),
                        0.5f
                    )

                    TableText(
                        part.partName ?: "-",
                        1.3f
                    )

                    TableText(
                        part.partNumber ?: "-",
                        1.3f
                    )

                    TableText(
                        part.groupName ?: "",
                        1.3f
                    )

//                    TableText(
//                        "1",
//                        0.5f
//                    )

                    Row(
                        modifier = Modifier.weight(0.8f)
                    ) {

                        TextButton(
                            onClick = {
                                editId = part.partId
                                partName =  part.partName ?: "-"
                                partNumber =  part.partNumber ?: "-"
                                groupName= part.groupName?: ""
                                typeId = "1"
                            }
                        ) {
                            Text("Edit", fontSize = 11.sp)
                        }

                        TextButton(
                            onClick = {
//                                parts.remove(part)
                            }
                        ) {
                            Text(
                                "Del",
                                color = Color.Red,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                HorizontalDivider()
            }
        }
//        LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
//            items(waterList.size) { index ->
//                VehilePartItem(waterList[index])
//            }
//        }

    }

    if (showScanner) {

        AlertDialog(
            onDismissRequest = {
                showScanner = false
            },
            confirmButton = {},
            title = {
                Text("Barcode Scanner")
            },
            text = {
                BarcodeScanner(
                    onBarcodeDetected = { barcode ->
                        partNumber = barcode
                        showScanner = false
                    },
                    onClose = {
                        showScanner = false
                    }
                )
            }
        )
    }
}

@Composable
fun RowScope.TableText(
    value: String,
    weight: Float,
    color: Color = Color.Black
) {
    Text(
        text = value,
        modifier = Modifier
            .weight(weight)
            .padding(end = 3.dp),
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = color
    )
}
