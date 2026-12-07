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
import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Repository.GroupItemViewModelFactory
import com.arcadia.aiscompose.ViewModel.GroupItemViewModel

@Composable
fun GroupItemScreen(token: String) {

    val factory = remember { GroupItemViewModelFactory("") }
    val viewModel: GroupItemViewModel= viewModel(factory = factory)

    var groupName by remember { mutableStateOf("") }

    var editId by remember { mutableIntStateOf(0) }

    var errorMessage by remember { mutableStateOf("") }

    val vehiclepartList = viewModel.waterList

//    val parts = remember {
//        mutableStateListOf<VehiclePart>()
//    }

    LaunchedEffect(token) {
        viewModel.setToken(token)
        viewModel.fetchGroupItem()
    }

    val waterList : List<GroupItem> = viewModel.waterList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {

        Text(
            text = "MASTER GROUP ITEM",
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
                    text = "Input Data Group Item",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Group Name") },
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

                        if (groupName.isBlank()
                        ) {
                            errorMessage =
                                "Group Name wajib diisi"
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

                        val vehiclePart = GroupItem(
                            groupName=groupName.trim()
                        )

                        if (editId == 0) {

//                            val newId =
//                                (parts.maxOfOrNull { it.partId } ?: 0) + 1

                            viewModel.submitGroupItem(GroupItem(1, groupName.trim()))
//                            value = ""
                            viewModel.fetchGroupItem()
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
                            viewModel.updateGroupItem(vehiclePart)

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

                        groupName=""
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
                            groupName=""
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
            text = "Data Master Item",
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
            TableText("Group Item Name", 1.3f, Color.White)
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
                        part.groupId.toString(),
                        0.5f
                    )

                    TableText(
                        part.groupName ?: "-",
                        1.3f
                    )


                    Row(
                        modifier = Modifier.weight(0.8f)
                    ) {

                        TextButton(
                            onClick = {
                                editId = part.groupId
                                groupName=  part.groupName ?: ""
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

