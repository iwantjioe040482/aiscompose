package com.arcadia.aiscompose.View

import androidx.compose.runtime.*
import com.arcadia.aiscompose.ViewModel.InventoryViewModel
import com.arcadia.aiscompose.Model.InventoryItem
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
import com.arcadia.aiscompose.Model.Pricelist
import com.arcadia.aiscompose.ViewModel.PricelistViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.text.NumberFormat

val dateFormat = SimpleDateFormat(
    "dd-MM-yyyy HH:mm",
    Locale.getDefault()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PricelistScreen(
    viewModel: PricelistViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()
) {

    val items by viewModel.groupList.collectAsState()
    val loading by viewModel.loading.collectAsState()
//    val message by viewModel.message.collectAsState()

    var showForm by remember {
        mutableStateOf(false)
    }
    LaunchedEffect(Unit)
    {
        viewModel.fetchPricelist()
    }
    // Load data ketika form dibuka
    LaunchedEffect(showForm) {
        if (showForm) {
            viewModel.loadParts()
            viewModel.loadSuppliers()
        }
    }

//    LaunchedEffect(Unit) {
//        viewModel.loadParts("")
//    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("Pricelist")
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showForm = true }
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah"
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            if (loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (items.isEmpty() && !loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Belum ada data pricelist")
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(items) { item ->

                    InventoryCard(item)
                }
            }
        }
    }

    if (showForm) {
        PricelistFormScreen (
            parts = viewModel.parts.collectAsState().value,
            suppliers =  viewModel.suppliers.collectAsState().value,
            onDismiss = {
                showForm = false
            },
            onSubmit = { data ->
                viewModel.submitPricelist(data)
                viewModel.fetchPricelist()
//                viewModel.loadParts("")
                showForm = false
            }
        )
    }

//    message?.let {
//        AlertDialog(
//            onDismissRequest = {
//                viewModel.clearMessage()
//            },
//            title = {
//                Text("Informasi")
//            },
//            text = {
//                Text(it)
//            },
//            confirmButton = {
//                TextButton(
//                    onClick = {
//                        viewModel.clearMessage()
//                    }
//                ) {
//                    Text("OK")
//                }
//            }
//        )
//    }
}


fun formatRupiah(value: String?): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    formatter.minimumFractionDigits = 0

    val amount = value?.toDoubleOrNull() ?: 0.0

    return formatter.format(amount)
}

fun formatDateTime(dateString: String?): String {
    if (dateString.isNullOrBlank()) return "-"

    return try {
        val inputFormat = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            Locale.getDefault()
        )
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")

        val outputFormat = SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.getDefault()
        )

        outputFormat.format(inputFormat.parse(dateString)!!)
    } catch (e: Exception) {
        dateString
    }
}

@Composable
fun InventoryCard(item: Pricelist) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = item.partName?:"",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

//                Text("From: ${item.fromDate}")
                Text("From: ${formatDateTime(item.fromDate)}")

//                Text("To: ${item.toDate}")
                Text("To: ${formatDateTime(item.toDate)}")
//                Text(
//                    text = "Qty: ${item.qty}",
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.primary
//                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.supplierNumber?.toString() ?: "0")

                Spacer(Modifier.width(5.dp))

//                Text(item.price?.toString() ?: "0")
                Text(formatRupiah(item.price?.toString() ?: "0"))
            }

//            Spacer(Modifier.height(6.dp))
//
//            Text(
//                text = item.timestamp,
//                style = MaterialTheme.typography.bodySmall,
//                color = Color.Gray
//            )
        }
    }
}