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
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Repository.HomePartViewModelFactory
import com.arcadia.aiscompose.ViewModel.HomePartViewModel
import androidx.compose.runtime.collectAsState
import com.arcadia.aiscompose.Model.Supplier
import com.arcadia.aiscompose.ViewModel.GroupItemViewModel
import com.arcadia.aiscompose.Repository.GroupItemViewModelFactory
import com.arcadia.aiscompose.Repository.SupplierViewModelFactory
import com.arcadia.aiscompose.ViewModel.SupplierViewModel

@Composable
fun SupplierScreen(token: String) {

    val factory = remember { SupplierViewModelFactory("") }
    val viewModel: SupplierViewModel = viewModel(factory = factory)

    var partName by remember { mutableStateOf("") }
    var partNumber by remember { mutableStateOf("") }
    var groupName by remember { mutableStateOf("") }
    var typeId by remember { mutableStateOf("2") }




    var editId by remember { mutableIntStateOf(0) }

    var errorMessage by remember { mutableStateOf("") }

    val vehiclepartList = viewModel.waterList

//    val parts = remember {
//        mutableStateListOf<VehiclePart>()
//    }

    LaunchedEffect(token) {
        viewModel.setToken(token)
        viewModel.fetchSupplier()
    }

    val waterList : List<Supplier> = viewModel.waterList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {

        Text(
            text = "MASTER SUPPLIER",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Input Data Supplier",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = partName,
                    onValueChange = { partName = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {

                        errorMessage = ""

                        if (partName.isBlank()
                        ) {
                            errorMessage =
                                "Suppleir  Name wajib diisi"
                            return@Button
                        }


                        val vehiclePart = Supplier(
                            supplierId =  editId,
                            supplierName = partName.trim(),
                        )

                        if (editId == 0) {

//                            val newId =
//                                (parts.maxOfOrNull { it.partId } ?: 0) + 1

                            viewModel.submitSupplier(Supplier(1, partName.trim()))
//                            value = ""
                            viewModel.fetchSupplier()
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
                            viewModel.updateSupplier(vehiclePart)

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
                        editId = 0
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (editId == 0) "SIMPAN SUPPLIER"
                        else "UPDATE SUPPLIER"
                    )
                }

                if (editId != 0) {
                    TextButton(
                        onClick = {
                            partName = ""
                            editId = 0
                            errorMessage = ""
                        }
                    ) {
                        Text("Batal Edit")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Data Master Supplier",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        // TABLE HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF263A5B))
                .padding(10.dp)
        ) {
            TableText("No", 0.5f, Color.White)
            TableText("Supplier Name", 1.3f, Color.White)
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
                        part.supplierId.toString(),
                        0.5f
                    )

                    TableText(
                        part.supplierName ?: "-",
                        1.3f
                    )

                    Row(
                        modifier = Modifier.weight(0.8f)
                    ) {

                        TextButton(
                            onClick = {
                                editId = part.supplierId
                                partName =  part.supplierName ?: "-"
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

}

