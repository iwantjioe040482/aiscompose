package com.arcadia.aiscompose.View

import androidx.compose.runtime.*
import com.arcadia.aiscompose.ViewModel.InventoryViewModel
import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.Model.InventoryRequest
import com.arcadia.aiscompose.Model.Location
import com.arcadia.aiscompose.Model.PartSource
import androidx.compose.material3.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.arcadia.aiscompose.Model.PartOption
import com.arcadia.aiscompose.ViewModel.LocationMasterViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryFormScreen(
    parts: List<PartOption>,
    locations: List<Location>,
    partSource: PartSource,
    onPartSourceChange: (PartSource) -> Unit,
    onRefreshLocations: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: (InventoryRequest) -> Unit
) {

    var name by remember { mutableStateOf("") }
    var sn by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }

    var selectedLocation by remember {
        mutableStateOf<Location?>(null)
    }

//    var selectedPart by remember {
//        mutableStateOf<VehiclePart?>(null)
//    }
    var selectedPart by remember {
        mutableStateOf<PartOption?>(null)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var expandedName by remember {
        mutableStateOf(false)
    }

    val interactionSource = remember {
        MutableInteractionSource()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tambah Inventory")
        },
        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

//                OutlinedTextField(
//                    value = name,
//                    onValueChange = { name = it },
//                    label = { Text("Nama Barang") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )
//
//                OutlinedTextField(
//                    value = sn,
//                    onValueChange = { sn = it },
//                    label = { Text("Serial Number (SN)") },
//                    modifier = Modifier.fillMaxWidth(),
//                    singleLine = true
//                )

                var expandedSource by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandedSource,
                    onExpandedChange = {
                        expandedSource = !expandedSource
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = partSource.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sumber Data Barang") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = expandedSource
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedSource,
                        onDismissRequest = {
                            expandedSource = false
                        }
                    ) {
                        PartSource.values().forEach { source ->
                            DropdownMenuItem(
                                text = { Text(source.label) },
                                onClick = {
                                    onPartSourceChange(source)
                                    expandedSource = false

                                    // Reset pilihan barang sebelumnya
                                    name = ""
                                    sn = ""
                                    selectedPart = null
                                }
                            )
                        }
                    }
                }

                // SEARCHABLE DROPDOWN PART
                val filteredParts = remember(name, parts) {
                    parts.filter {
                        (it.partName ?: "").contains(
                            name,
                            ignoreCase = true
                        )
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = expandedName,
                    onExpandedChange = {
                        expandedName = it
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            sn = ""
                            selectedPart = null
                            expandedName = true
                        },
                        label = {
                            Text("Nama Barang")
                        },
                        placeholder = {
                            Text("Cari nama barang...")
                        },
                        singleLine = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = expandedName
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedName,
                        onDismissRequest = {
                            expandedName = false
                        }
                    ) {

//                        filteredParts.forEach { part ->
//
//                            DropdownMenuItem(
//                                text = {
//                                    Column {
//                                        Text(
//                                            text = part.partName ?: "",
//                                            fontWeight = FontWeight.Bold
//                                        )
//
//                                        Text(
//                                            text = "SN: ${part.partNumber ?: ""}",
//                                            fontSize = 12.sp,
//                                            color = Color.Gray
//                                        )
//                                    }
//                                },
//                                onClick = {
//                                    selectedPart = part
//                                    name = part.partName ?: ""
//                                    sn = part.partNumber ?: ""
//                                    expandedName = false
//                                }
//                            )
//                        }
                        filteredParts.forEach { part ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = part.partName,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = "SN: ${part.partNumber}",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                },
                                onClick = {
                                    selectedPart = part
                                    name = part.partName
                                    sn = part.partNumber
                                    expandedName = false
                                }
                            )
                        }
                        if (filteredParts.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text("Barang tidak ditemukan")
                                },
                                onClick = {},
                                enabled = false
                            )
                        }
                    }
                }

                // SN OTOMATIS
                OutlinedTextField(
                    value = sn,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text("Serial Number (SN)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = qty,
                    onValueChange = {
                        qty = it.filter { c -> c.isDigit() }
                    },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true
                )

                Box (
                    modifier = Modifier.fillMaxWidth()
                ){

                    OutlinedTextField(
                        value = selectedLocation?.locationName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Lokasi Penyimpanan") },
                        placeholder = {
                            Text("Pilih lokasi")
                        },
                        trailingIcon = {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null
                            )
                        },

                        modifier = Modifier
                            .fillMaxWidth(),

                        interactionSource = interactionSource
//                            .clickable {
//                                expanded = true
//                            }
                    )

//                    Box(
//                        modifier = Modifier
//                            .matchParentSize()
//                            .clickable {
//                                expanded = true
//                            }
//                    )
                    // Area klik transparan
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                onRefreshLocations()
                                expanded = true
                            }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {
                        locations.forEach { location ->

                            DropdownMenuItem(
                                text = {
                                    Text(location.locationName ?: "-")
                                },
                                onClick = {
                                    selectedLocation = location
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {

            Button(
                enabled = selectedPart != null &&
                        qty.toIntOrNull()?.let { it > 0 } == true &&
                        selectedLocation != null,

//                enabled = name.isNotBlank() &&
//                        qty.toIntOrNull()?.let { it > 0 } == true &&
//                        selectedLocation != null,
                onClick = {

                    onSubmit(
                        InventoryRequest(
//                            name = name.trim(),
//                            sn = sn.trim(),
                            name = selectedPart!!.partName?: "",
                            sn = selectedPart!!.partNumber?: "",
                            qty = qty.toInt(),
                            location_id = selectedLocation!!.locationId
                        )
                    )
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}