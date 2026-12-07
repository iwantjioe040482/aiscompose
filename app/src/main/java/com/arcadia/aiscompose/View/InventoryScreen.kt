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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    viewModel: InventoryViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()
) {

    val items by viewModel.items.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val message by viewModel.message.collectAsState()

    var showForm by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
            viewModel.loadParts("")
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("Inventory")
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
                    Text("Belum ada data inventory")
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
        InventoryFormScreen(
            parts = viewModel.parts.collectAsState().value,
            locations = viewModel.locations.collectAsState().value,
            partSource = viewModel.partSource.collectAsState().value,
            onPartSourceChange = { source: PartSource ->
                viewModel.changePartSource(source)
            },
            onRefreshLocations = {
                viewModel.loadLocations()
            },
            onDismiss = {
                showForm = false
            },
            onSubmit = { data ->
                viewModel.addInventory(data)
                viewModel.loadParts("")
                showForm = false
            }
        )
    }

    message?.let {
        AlertDialog(
            onDismissRequest = {
                viewModel.clearMessage()
            },
            title = {
                Text("Informasi")
            },
            text = {
                Text(it)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearMessage()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun InventoryCard(item: InventoryItem) {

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
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text("SN: ${item.sn}")

                Text(
                    text = "Qty: ${item.qty}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.width(5.dp))

                Text(item.location_name)
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = item.timestamp,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}