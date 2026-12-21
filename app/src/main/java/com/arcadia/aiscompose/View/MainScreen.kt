package com.arcadia.aiscompose.View

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.runtime.remember
import com.arcadia.aiscompose.ViewModel.SidebarViewModel
import com.arcadia.aiscompose.Model.MenuItem
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.arcadia.aiscompose.ViewModel.LoginViewModel
import androidx.lifecycle.ViewModel
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.saveable.rememberSaveable
import com.arcadia.aiscompose.ViewModel.ChangePasswordViewModel
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.net.Uri
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.arcadia.aiscompose.ViewModel.LocationViewModel
import com.google.accompanist.permissions.*
import android.Manifest
//import androidx.compose.ui.graphics.Color
import android.location.LocationManager
import android.provider.Settings
import com.google.accompanist.permissions.*
import android.content.Context
import kotlinx.coroutines.delay
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcadia.aiscompose.BillApi
import com.arcadia.aiscompose.ViewModel.BillViewModel
import com.arcadia.aiscompose.Repository.BillViewModelFactory
import com.arcadia.aiscompose.TransactionApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


// helper untuk cek expired
fun isTokenExpired(token: String?): Boolean {
    if (token.isNullOrBlank()) return true
    try {
        // Misal JWT (token dibagi 3 bagian)
        val parts = token.split(".")
        if (parts.size != 3) return false
        val payload = android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE)
        val payloadStr = String(payload, Charsets.UTF_8)

        // Cari field exp
        val regex = """"exp":(\d+)""".toRegex()
        val match = regex.find(payloadStr) ?: return false
        val exp = match.groupValues[1].toLong()

        val now = System.currentTimeMillis() / 1000
        return now >= exp
    } catch (e: Exception) {
        e.printStackTrace()
        return false
    }
}
// Helper cek GPS
fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MainScreen(tokenState: MutableState<String?>,  onLogout: () -> Unit,viewModel: SidebarViewModel = viewModel()) {

    val permissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val token = tokenState.value ?: return // Jangan render apapun jika token null (sudah logout)
    Log.d("AssetViewModel", "Calling mainscreen with token: $token")

    val isDarkTheme = isSystemInDarkTheme()
    //var isLoggedIn by remember { mutableStateOf(true) } // ✅ kontrol tampilan Login/Main
//    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
//    val scope = rememberCoroutineScope()
//    val menuItems by viewModel.menuItems.collectAsState()
//    val selectedItem by viewModel.selectedItem.collectAsState()
//    val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
//
//    LazyColumn(modifier = Modifier.padding(16.dp)) {
//        items(menuItems) { item ->
//            MenuItemView(
//                item = item,
//                selectedItem = selectedItem,
//                onClick = { viewModel.selectMenuItem(it) },
//                expandedMap = expandedMap
//            )
//        }
//    }
//    if (!isLoggedIn) {
//        LoginScreen() // ✅ hanya tampilkan Login
//    } else {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    //val legendColor = if (isDarkTheme) Color.White else Color.Black


//    val menuItemsState = viewModel.menuItems.collectAsState()
//    val selectedItemState = viewModel.selectedItem.collectAsState()
            val menuItems by viewModel.menuItems.collectAsState()
            val selectedItem by viewModel.selectedItem.collectAsState()
            val expandedMap = remember { mutableStateMapOf<String, Boolean>() }
//    val menuItems = menuItemsState.value
//    val selectedItem = selectedItemState.value
            val scrollState = rememberScrollState()
    val viewModel3: LoginViewModel = viewModel()
    val viewModel2: ChangePasswordViewModel = viewModel()
    val locvm: LocationViewModel=viewModel()
    val error = viewModel2.errorMessage.value
    val success = viewModel2.successMessage.value
    val coroutineScope = rememberCoroutineScope()

    val context = LocalContext.current
    val locationPermission = rememberPermissionState(
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )
    LaunchedEffect(token)
    {
        while (true) {
            delay(30_000) // cek setiap 30 detik
            if (isTokenExpired(tokenState.value)) {
                tokenState.value = null
                onLogout()
                break
            }
        }
    }

    val retrofit = Retrofit.Builder()
        //        .baseUrl("http://8.222.205.20:3000/") // Ganti URL ini
        .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api = retrofit.create(BillApi::class.java)
//    val api = RetrofitClient.instance
//        .create(BillApi::class.java)

    val billViewModel: BillViewModel = viewModel(
        factory = BillViewModelFactory(api)
    )

    val tariffListrik = 1444.7
    val tariffAir = 5000.0

    LaunchedEffect(Unit) {
        if (!locationPermission.status.isGranted) {
            locationPermission.launchPermissionRequest()
        } else {
            if (!isLocationEnabled(context)) {
                // GPS off → buka settings
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                context.startActivity(intent)
                locvm.getLocationAndSend(token)
            } else {
                // GPS on + permission granted → ambil lokasi
                locvm.getLocationAndSend(token)
            }
        }
    }
//    else {
//        LaunchedEffect(Unit) {
//            locvm.getLocationAndSend(token)
//        }
//    }
//
//    LaunchedEffect(Unit) {
//        if (!locationPermission.status.isGranted) {
//            locationPermission.launchPermissionRequest()
//        } else {
//            locvm.getLocationAndSend(token)
//        }
//    }

            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier
                            .fillMaxHeight()
                            //.verticalScroll(scrollState)
                            .padding(8.dp)
//                        ,
//                        drawerContainerColor = legendColor // ← tambahkan ini untuk mengubah background
            ) {
                Text("Menu", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                Divider()
//                menuItems.forEach { item ->
//                    NavigationDrawerItem(
//                        label = { Text(item.label) },
//                        selected = selectedItem == item,
//                        onClick = {
//                            viewModel.selectMenuItem(item)
//                            scope.launch { drawerState.close() }
//                        },
//                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
//                    )
//                }
                LazyColumn(modifier = Modifier.padding(horizontal = 8.dp)) {
                    items(items = menuItems) { item ->
                        MenuItemView(
                            item = item,
                            selectedItem = selectedItem,
                            onClick = {
                                viewModel.selectMenuItem(it)
                                scope.launch { drawerState.close() }
                            },
                            onLogout = {
                                viewModel.selectMenuItem(menuItems.firstOrNull())
                                //viewModel.selectMenuItem(null) // ✅ optional: clear selected menu
                                onLogout() // ✅ call back to parent
//                                isLoggedIn = false // ✅ keluar dari main layout
//                                // Langsung atur ke Login tanpa tergantung selectedItem
//                                viewModel.selectMenuItem(item.copy(route = "Login")) // atau kosongkan selectedItem
                            },
                            expandedMap = expandedMap,
                            tokenState = tokenState // ✅ Tambahkan ini
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Arcadia Information System") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            }
        ) { innerPadding ->
            // Content Area
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                if (selectedItem == null) {
                    Text("Memuat data...", style = MaterialTheme.typography.bodyLarge)
                } else {
                    when (selectedItem?.route) {
                        "ExpTrend" -> MonthlyTrendScreen(token)
                        "IncTrend" -> MonthlyIncTrendScreen(token)
                        "YearlyExpTrend" -> YearlyTrendScreen(token)
                        "YearlyIncTrend" -> YearlyIncTrendScreen(token)
                        "Home" -> HomeScreen(token)
                        "Chat" -> ChatScreen()
                        "PricelistInput"-> PricelistScreen()
                        "PartInput"-> VehiclePartScreen(token)
                        "HomePartInput"-> HomePartScreen(token)
                        "GroupItemInput"-> GroupItemScreen(token)
                        "SupplierInput"-> SupplierScreen(token)
                        "LocationInput"-> LocationScreen(token)
                        "Inventory"-> InventoryScreen()
                        "WaterInput" -> WaterInputScreen(token)
                        "ElectricityInput" -> ElectricityInputScreen(token)
                        "Transaction" -> ExpenseTrackerScreen(token)
                        "COA" ->COATrackerScreen(token)
                        "Incomes" -> IncomeTrackerScreen(token)
                        "Transfer" -> TransferInputForm(token)
                        "Cashflow" -> CashflowReportScreen(token)
                        "Cash" -> CashReportScreen(token)
                        "Pivot" -> PivotReportScreen(token)
                        "IncomePivot" -> IncomePivotReportScreen(token)
                        "GroupExpensePivot" -> GroupExpensePivotScreen(token)
                        "Tax" -> TaxScreen(token)
                        "CreditCard" -> CreditCardScreen(token)
                        "Maintenance" -> MaintenanceScreen(token)
                        "Insurance" -> InsuranceScreen(token)
                        "Expense" -> ExpenseScreen(token)
                        "GroupExpense" -> GroupExpenseScreen(token)
                        "Income" -> IncomeScreen(token)
                        "GroupIncome" -> GroupIncomeScreen(token)
                        "ExpensePriority" -> ExpensePriorityScreen(token)
                        "Billing"->BillScreen(
                            viewModel = billViewModel,
                            tariffListrik = tariffListrik,
                            tariffAir = tariffAir
                        )
                        "Daily" -> DailyExpenseScreen(token)
                        "COAAccess"-> COAScreen(token)
                        "Assets" -> AssetScreen(token)
                        "ChangePassword" -> ChangePasswordScreen(token,
//                                errorMessage = error,
//                            successMessage = success,
                            onChangePassword = { current, new, confirm ->
                                viewModel2.setToken(token)
                                viewModel2.changePassword(current, new, confirm)
                                viewModel.selectMenuItem(menuItems.firstOrNull()) // opsional: kembalikan ke "Home"
                                onLogout()
                            },
                            onLogout = {
                                coroutineScope.launch {
                                    LoginViewModel().logout(token)
                                    tokenState.value = null // 🔥 Token dihapus
                                }
                            },
                                    //viewModel3.logout(token)
//                                // Tambahkan aksi logout di sini, misalnya hapus token, pindah ke login screen, dll.
//                                tokenState.value = null
                            //}
                        )

                        //"Payment" -> QrisScreen()
//                        "Logout" -> {
//                            // Bisa clear session, token, dsb di sini
//                            LoginScreen(isLoggedIn = false)
//                        }
                        else -> Text("Select a menu item")
                    }
                }
            }
        }
    }
//        }
}

@Composable
fun MenuItemView(
    item: MenuItem,
    selectedItem: MenuItem?,
    onClick: (MenuItem) -> Unit,
    expandedMap: MutableMap<String, Boolean>,
    onLogout: () -> Unit = {},
    indent: Dp = 0.dp,
    //token: String // ⬅️ Tambah ini
    tokenState: MutableState<String?>
) {
    val context = LocalContext.current // ✅ DI SINI: dalam lingkup fungsi @Composable
    val coroutineScope = rememberCoroutineScope()
    val viewModel: LoginViewModel = viewModel()
    val isSelected = item == selectedItem
    val isExpandable = item.children != null

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = indent, top = 8.dp, bottom = 8.dp)
                .clickable ( interactionSource = remember {
                    MutableInteractionSource()
                },
                    indication = null){
                    when {
                        isExpandable -> {
                            expandedMap[item.id] = !(expandedMap[item.id] ?: false)
                        }
                        item.route == "Logout" -> {
                            //val token = viewModel.loginResult.value?.token
                            val token = tokenState.value

                            if (!token.isNullOrBlank()) {
                                coroutineScope.launch {
                                    viewModel.logout(token)
                                    tokenState.value = null // 🔥 Token dihapus
                                    onLogout()
                                }
                            } else {
                                coroutineScope.launch {
                                    tokenState.value = null // Tambahan jaga-jaga
                                    onLogout()
                                }
//                                println("⚠️ Token tidak ditemukan.")
                            }
                        }
                        else -> {
                            if (item.route == "ContactUs") {
                                val phoneNumber = "6281513001462" // Ganti nomor WA
                                val message = "Halo, saya ingin bertanya"
                                val url = "https://wa.me/$phoneNumber?text=${Uri.encode(message)}"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } else {
                                onClick(item)
                            }
                        }
                    }
                }
        ) {
            Text(
                text = item.label,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black,
                fontSize = 18.sp // Ukuran font diperbesar
            )
        }

        // Tampilkan children jika expand
        if (isExpandable && (expandedMap[item.id] ?: false)) {
            item.children?.forEach { child ->
                MenuItemView(
                    item = child,
                    selectedItem = selectedItem,
                    onClick = onClick,
                    onLogout = onLogout,
                    expandedMap = expandedMap,
                    indent = indent + 16.dp,
                    tokenState = tokenState // ⬅️ Kirim token
                )
            }
        }
    }
}
