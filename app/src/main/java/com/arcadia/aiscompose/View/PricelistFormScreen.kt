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
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Model.PartOption
import com.arcadia.aiscompose.Model.Pricelist
import com.arcadia.aiscompose.Model.Supplier
import com.arcadia.aiscompose.ViewModel.LocationMasterViewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.QrCodeScanner
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import android.app.DatePickerDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricelistFormScreen(
    parts: List<HomePart>,
    suppliers: List<Supplier>,
    onDismiss: () -> Unit,
    onSubmit: (Pricelist) -> Unit
) {

    //    val context = LocalContext.current
    //
    //    var barcodeText by remember {
    //        mutableStateOf("")
    //    }
    //
    //    var scanMessage by remember {
    //        mutableStateOf("")
    //    }
    //
    //    val scannerOptions = remember {
    //        GmsBarcodeScannerOptions.Builder()
    //            .setBarcodeFormats(
    //                Barcode.FORMAT_EAN_13,
    //                Barcode.FORMAT_EAN_8,
    //                Barcode.FORMAT_QR_CODE,
    //                Barcode.FORMAT_CODE_128
    //            )
    //            .build()
    //    }
    //
    //    val scanner = remember(context) {
    //        GmsBarcodeScanning.getClient(
    //            context,
    //            scannerOptions
    //        )
    //    }
    //
    //    fun findPartByBarcode(code: String) {
    //
    //        val foundPart = parts.firstOrNull { part ->
    //
    //            part.partNumber?.trim()?.equals(
    //                code.trim(),
    //                ignoreCase = true
    //            ) == true
    //
    //        }
    //
    //        if (foundPart != null) {
    //
    //            selectedPart = foundPart
    //
    //            name = foundPart.partName ?: ""
    //
    //            sn = foundPart.partNumber ?: ""
    //
    //            scanMessage = "Barang ditemukan"
    //
    //            expandedName = false
    //
    //        } else {
    //
    //            selectedPart = null
    //
    //            name = ""
    //            sn = ""
    //
    //            scanMessage = "Barcode tidak ditemukan!"
    //
    //        }
    //    }
    //
    //    fun startBarcodeScanner() {
    //
    //        scanner.startScan()
    //            .addOnSuccessListener { barcode ->
    //
    //                val code = barcode.rawValue ?: ""
    //
    //                barcodeText = code
    //
    //                findPartByBarcode(code)
    //
    //            }
    //            .addOnCanceledListener {
    //                // User membatalkan scan
    //            }
    //            .addOnFailureListener { error ->
    //
    //                Toast.makeText(
    //                    context,
    //                    "Scan gagal: ${error.message}",
    //                    Toast.LENGTH_SHORT
    //                ).show()
    //
    //            }
    //    }

    val context = LocalContext.current

    var barcodeText by remember {
        mutableStateOf("")
    }

    var scanMessage by remember {
        mutableStateOf("")
    }

    val scannerOptions = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_CODE_128
            )
            .build()
    }

    val scanner = remember(context) {
        GmsBarcodeScanning.getClient(
            context,
            scannerOptions
        )
    }

    var name by remember { mutableStateOf("") }
    var sn by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0") }
//    var toDateDate by remember {
//        mutableStateOf(
//            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
//        )
//    }

    var toDateDate by remember {
        mutableStateOf("")
    }

    val toDateTime = "23:59:59"

    var selectedSupplier by remember {
        mutableStateOf<Supplier?>(null)
    }

    var selectedPart by remember {
        mutableStateOf<HomePart?>(null)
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

    fun formatMySqlDateTime(date: Date): String {
        val sdf = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.US
        )
        sdf.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        return sdf.format(date)
    }

    fun findPartByBarcode(code: String) {

        val foundPart = parts.firstOrNull { part ->

            part.partNumber?.trim()?.equals(
                code.trim(),
                ignoreCase = true
            ) == true
        }

        if (foundPart != null) {

            selectedPart = foundPart

            // Otomatis isi nama barang
            name = foundPart.partName ?: ""

            // SN adalah barcode
            sn = foundPart.partNumber ?: ""

            scanMessage = "Barang ditemukan"

            expandedName = false

        } else {

            selectedPart = null
            name = ""
            sn = code

            scanMessage = "Barang tidak ditemukan!"
        }
    }

    fun startBarcodeScanner() {

        scanner.startScan()
            .addOnSuccessListener { barcode ->

                val code = barcode.rawValue ?: ""

                barcodeText = code

                findPartByBarcode(code)

            }
            .addOnCanceledListener {
                // User membatalkan scan
            }
            .addOnFailureListener { error ->

                Toast.makeText(
                    context,
                    "Scan gagal: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()

            }
    }


    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tambah Pricelist")
        },
        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {


                var expandedSource by remember { mutableStateOf(false) }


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

                        filteredParts.forEach { part ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = part.partName?:"",
                                            fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                            text = "SN: ${part.partNumber}",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                },
//                                onClick = {
//                                    selectedPart = part
//                                    name = part.partName?:""
//                                    sn = part.partNumber?:""
//                                    expandedName = false
//                                }
                                onClick = {
                                    selectedPart = part
                                    name = part.partName ?: ""
                                    sn = part.partNumber ?: ""
                                    barcodeText = part.partNumber ?: ""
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
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                startBarcodeScanner()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan Barcode"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = {
                        price = it.filter { c -> c.isDigit() }
                    },
                    label = { Text("Price") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = "To Date",
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        // TANGGAL - BISA DIUBAH
                        Box(modifier = Modifier.weight(1.5f)) {

                            OutlinedTextField(
                                value = toDateDate,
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
                                        if (toDateDate.isNotBlank()) {
                                            try {
                                                val dateFormat = SimpleDateFormat(
                                                    "yyyy-MM-dd",
                                                    Locale.US
                                                ).apply {
                                                    isLenient = false
                                                }

                                                val parsedDate = dateFormat.parse(toDateDate)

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

                                                toDateDate = String.format(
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

                        // JAM - TIDAK BISA DIUBAH
                        OutlinedTextField(
                            value = toDateTime,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Waktu") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }

                Box (
                    modifier = Modifier.fillMaxWidth()
                ){

                    OutlinedTextField(
                        value = selectedSupplier?.supplierName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Supplier") },
                        placeholder = {
                            Text("Pilih supplier")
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
                    )

                    // Area klik transparan
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
//                                onRefreshSuppliers()
                                expanded = true
                            }
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {
                        suppliers.forEach { supplier ->

                            DropdownMenuItem(
                                text = {
                                    Text(supplier.supplierName ?: "-")
                                },
                                onClick = {
                                    selectedSupplier = supplier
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
                        price.toIntOrNull()?.let { it > 0 } == true &&
                        selectedSupplier != null,

                onClick = {

                    onSubmit(
                        Pricelist(
                            priceId = 1,
                            partName =  selectedPart!!.partId.toString()?: "",
                            supplierNumber = selectedSupplier!!.supplierId.toString()?: "",
                            fromDate = formatMySqlDateTime(Date()),
//                            fromDate =  System.currentTimeMillis().toString(),
//                            toDate = System.currentTimeMillis().toString(),
                            toDate = if (toDateDate.isNotBlank()) {
                                "$toDateDate $toDateTime"
                            } else {
                                null
                            },
                            price = price.toDoubleOrNull() ?: 0.0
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