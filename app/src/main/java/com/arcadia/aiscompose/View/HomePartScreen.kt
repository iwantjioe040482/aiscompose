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
import com.arcadia.aiscompose.ViewModel.GroupItemViewModel
import com.arcadia.aiscompose.Repository.GroupItemViewModelFactory

@Composable
fun HomePartScreen(token: String) {

    val factory = remember { HomePartViewModelFactory("") }
    val viewModel: HomePartViewModel = viewModel(factory = factory)

    var partName by remember { mutableStateOf("") }
    var partNumber by remember { mutableStateOf("") }
    var groupName by remember { mutableStateOf("") }
    var typeId by remember { mutableStateOf("2") }


    // Gunakan instance ApiService Retrofit yang sudah ada di project.
    val groupFactory = remember {
        GroupItemViewModelFactory(token)
    }

    val groupViewModel: GroupItemViewModel =
        viewModel(factory = groupFactory)

    val groupList by groupViewModel.groupList.collectAsState()
    val groupLoading by groupViewModel.loading.collectAsState()
    val groupError by groupViewModel.error.collectAsState()

    var showScanner by remember { mutableStateOf(false) }

    var editId by remember { mutableIntStateOf(0) }

    var errorMessage by remember { mutableStateOf("") }

    val vehiclepartList = viewModel.waterList

//    val parts = remember {
//        mutableStateListOf<VehiclePart>()
//    }

    LaunchedEffect(token) {
        viewModel.setToken(token)
        viewModel.fetchHomePart()
        groupViewModel.fetchGroupItem()
    }

    val waterList : List<HomePart> = viewModel.waterList

    fun handleScannedBarcode(barcode: String) {

        val scannedSN = barcode.trim()

        // Cari berdasarkan SN / Part Number
        val existingPart = waterList.firstOrNull {
            it.partNumber?.trim()?.equals(scannedSN, ignoreCase = true) == true
        }

        if (existingPart != null) {

            // MODE EDIT
            editId = existingPart.partId
            partName = existingPart.partName ?: ""
            partNumber = existingPart.partNumber ?: scannedSN
            groupName = existingPart.groupName ?: ""
            typeId = "2"

            errorMessage = ""

        } else {

            // MODE ADD
            editId = 0
//            partName = ""
            partNumber = scannedSN
//            groupName = ""
            typeId = "2"

            errorMessage = "SN belum terdaftar. Silakan input data baru."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {

//        Text(
//            text = "MASTER ITEM",
//            fontSize = 22.sp,
//            fontWeight = FontWeight.Bold
//        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
//                modifier = Modifier.padding(16.dp)
                modifier = Modifier
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState())
            ) {

//                Text(
//                    text = "Input Data Item",
//                    fontSize = 18.sp,
//                    fontWeight = FontWeight.Bold
//                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editId == 0) "Input Data Item" else "Edit Data Item",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        color = if (editId == 0)
                            Color(0xFFE3F2FD)
                        else
                            Color(0xFFFFF3E0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (editId == 0) "ADD MODE" else "EDIT MODE",
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 5.dp
                            ),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (editId == 0)
                                Color(0xFF1565C0)
                            else
                                Color(0xFFE65100)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = partName,
                    onValueChange = { partName = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = partNumber,
                    onValueChange = { partNumber = it },
                    label = { Text("Barcode") },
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

                SearchableGroupDropdown(
                    selectedGroup = groupName,
                    onGroupSelected = { selected ->
                        groupName = selected
                    },
                    groupList = groupList
                )
                if (groupLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (groupError.isNotEmpty()) {
                    Text(
                        text = groupError,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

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

                        val vehiclePart = HomePart(
                            partId = editId,
                            partName = partName.trim(),
                            partNumber = partNumber.trim(),
                            groupName=groupName.trim()
                        )

                        if (editId == 0) {

//                            val newId =
//                                (parts.maxOfOrNull { it.partId } ?: 0) + 1

                            viewModel.submitHomePart(HomePart(1, partName.trim(), partNumber.trim(), groupName.trim()))
//                            value = ""
                            viewModel.fetchHomePart()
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
                            viewModel.updateHomePart(vehiclePart)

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
                        typeId = "2"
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
                            typeId = "2"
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
            text = "Data Master Item",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        // TABLE HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF263A5B))
                .padding(5.dp)
        ) {
            TableText("No", 0.5f, Color.White)
            TableText("Item Name", 1.3f, Color.White)
            TableText("Barcode", 1.3f, Color.White)
            TableText("Group Name", 1.3f, Color.White)
//            TableText("Type", 0.5f, Color.White)
            TableText("Action", 0.8f, Color.White)
        }

        LazyColumn(
//            modifier = Modifier.fillMaxSize()
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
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
                        part.groupName ?: "-",
                        1.3f
                    )

//                    TableText(
//                        "2",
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
                                groupName=  part.groupName ?: ""
                                typeId = "2"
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
                        handleScannedBarcode(barcode)
//                        partNumber = barcode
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

