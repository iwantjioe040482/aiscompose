package com.arcadia.aiscompose.View

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arcadia.aiscompose.Model.Bill
import com.arcadia.aiscompose.Model.BillInput
import com.arcadia.aiscompose.ViewModel.BillViewModel
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

private val BillBlue = Color(0xFF2563EB)
private val BillYellow = Color(0xFFF59E0B)
private val BillGreen = Color(0xFF16A34A)

private fun billCurrency(value: Double): String {
    return NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    ).format(value)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillScreen(
    viewModel: BillViewModel,
    tariffListrik: Double,
    tariffAir: Double
) {
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var selectedType by remember { mutableIntStateOf(0) }
    var periodFilter by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadBills()
    }

    val filteredBills = bills.filter {
        (selectedType == 0 || it.type == selectedType) &&
                (periodFilter.isBlank() || it.period.contains(periodFilter))
    }

    val totalListrik = bills
        .filter { it.type == 1 }
        .sumOf { it.total }

    val totalAir = bills
        .filter { it.type == 2 }
        .sumOf { it.total }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Bill Management",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Tagihan listrik dan air",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showForm = true },
                icon = {
                    Icon(Icons.Default.Add, contentDescription = null)
                },
                text = { Text("Tambah Tagihan") },
                containerColor = BillBlue,
                contentColor = Color.White
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 90.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BillSummaryCard(
                        title = "Listrik",
                        amount = totalListrik,
                        icon = Icons.Default.Bolt,
                        color = BillYellow,
                        modifier = Modifier.weight(1f)
                    )

                    BillSummaryCard(
                        title = "Air",
                        amount = totalAir,
                        icon = Icons.Default.WaterDrop,
                        color = BillBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    "Filter Tagihan",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                OutlinedTextField(
                    value = periodFilter,
                    onValueChange = { periodFilter = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Periode (YYYY-MM)") },
                    placeholder = { Text("2026-12") },
                    singleLine = true,
                    trailingIcon = {
                        Icon(Icons.Default.CalendarMonth, null)
                    }
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedType == 0,
                        onClick = { selectedType = 0 },
                        label = { Text("Semua") }
                    )

                    FilterChip(
                        selected = selectedType == 1,
                        onClick = { selectedType = 1 },
                        label = { Text("Listrik") },
                        leadingIcon = {
                            Icon(Icons.Default.Bolt, null)
                        }
                    )

                    FilterChip(
                        selected = selectedType == 2,
                        onClick = { selectedType = 2 },
                        label = { Text("Air") },
                        leadingIcon = {
                            Icon(Icons.Default.WaterDrop, null)
                        }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Riwayat Tagihan",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${filteredBills.size} data",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }

            if (loading) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (filteredBills.isEmpty() && !loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Belum ada data tagihan",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(
                filteredBills,
                key = { it.id }
            ) { bill ->
                BillItemCard(bill)
            }
        }
    }

    if (showForm) {
        BillInputDialog(
            tariffListrik = tariffListrik,
            tariffAir = tariffAir,
            onDismiss = { showForm = false },
            onSave = { request ->
                viewModel.saveBill(request) {
                    showForm = false
                }
            }
        )
    }

    if (message.isNotBlank()) {
        // Pesan disediakan oleh ViewModel.
    }
}

// Dashboard card
@Composable
fun BillSummaryCard(
    title: String,
    amount: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(28.dp)
            )

            Text(
                title,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                billCurrency(amount),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Total tagihan",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Card riwayat tagihan
@Composable
fun BillItemCard(bill: Bill) {
    val isElectric = bill.type == 1

    val color = if (isElectric) BillYellow else BillBlue

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        if (isElectric) Icons.Default.Bolt
                        else Icons.Default.WaterDrop,
                        contentDescription = null,
                        tint = color
                    )

                    Column {
                        Text(
                            if (isElectric) "Listrik" else "Air",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            bill.period,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = color.copy(alpha = 0.12f)
                ) {
                    Text(
                        if (isElectric) "LISTRIK" else "AIR",
                        color = color,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Meter awal", fontSize = 11.sp)
                    Text(
                        bill.start.toString(),
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text("Meter akhir", fontSize = 11.sp)
                    Text(
                        bill.end.toString(),
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text("Pemakaian", fontSize = 11.sp)
                    Text(
                        "${bill.usage} ${if (isElectric) "kWh" else "m³"}",
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Total Tagihan",
                    fontWeight = FontWeight.Bold
                )

                Text(
                    billCurrency(bill.total),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = BillGreen
                )
            }

            if (bill.disc > 0 || bill.denda > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Diskon: ${billCurrency(bill.disc)}",
                        fontSize = 11.sp
                    )
                    Text(
                        "Denda: ${billCurrency(bill.denda)}",
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillInputDialog(
    tariffListrik: Double,
    tariffAir: Double,
    onDismiss: () -> Unit,
    onSave: (BillInput) -> Unit
) {
    var period by remember { mutableStateOf("") }
    var type by remember { mutableIntStateOf(1) }

    var start by remember { mutableStateOf("") }
    var end by remember { mutableStateOf("") }
    var disc by remember { mutableStateOf("0") }
    var denda by remember { mutableStateOf("0") }

    val startValue = start.toDoubleOrNull() ?: 0.0
    val endValue = end.toDoubleOrNull() ?: 0.0
    val discValue = disc.toDoubleOrNull() ?: 0.0
    val dendaValue = denda.toDoubleOrNull() ?: 0.0

    val tariff = if (type == 1) tariffListrik else tariffAir

    val usage = endValue - startValue
    val subtotal = usage * tariff

    val total = if (type == 1) {
        (subtotal - discValue + dendaValue) * 1.04
    } else {
        subtotal - discValue + dendaValue
    }

    val valid = period.matches(
        Regex("^\\d{4}-(0[1-9]|1[0-2])$")
    ) &&
            start.isNotBlank() &&
            end.isNotBlank() &&
            startValue >= 0 &&
            endValue >= startValue &&
            discValue >= 0 &&
            dendaValue >= 0 &&
            tariff > 0 &&
            total >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Input Tagihan",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Periode
                OutlinedTextField(
                    value = period,
                    onValueChange = { period = it },
                    label = { Text("Periode (YYYY-MM)") },
                    placeholder = { Text("2025-07") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Jenis tagihan
                Text(
                    "Jenis Tagihan",
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = type == 1,
                        onClick = { type = 1 },
                        label = { Text("Listrik") },
                        leadingIcon = {
                            Icon(Icons.Default.Bolt, null)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = type == 2,
                        onClick = { type = 2 },
                        label = { Text("Air") },
                        leadingIcon = {
                            Icon(Icons.Default.WaterDrop, null)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Meter awal
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Meter Awal") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Meter akhir
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("Meter Akhir") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Preview pemakaian
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme
                            .secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Perhitungan Pemakaian",
                            fontWeight = FontWeight.Bold
                        )

                        BillDetailRow(
                            "Pemakaian",
                            "${usage} ${if (type == 1) "kWh" else "m³"}"
                        )

                        BillDetailRow(
                            "Tarif",
                            billCurrency(tariff)
                        )

                        BillDetailRow(
                            "Subtotal",
                            billCurrency(subtotal)
                        )
                    }
                }

                // Diskon
                OutlinedTextField(
                    value = disc,
                    onValueChange = { disc = it },
                    label = { Text("Diskon (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Denda
                OutlinedTextField(
                    value = denda,
                    onValueChange = { denda = it },
                    label = { Text("Denda (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Total tagihan
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = BillGreen.copy(alpha = 0.12f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            "TOTAL TAGIHAN",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = BillGreen
                        )

                        Text(
                            billCurrency(total.coerceAtLeast(0.0)),
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = BillGreen
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        BillInput(
                            period = period,
                            type = type,
                            start = startValue,
                            end = endValue,
                            disc = discValue,
                            denda = dendaValue
                        )
                    )
                },
                enabled = valid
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

@Composable
fun BillDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp)
        Text(
            value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
