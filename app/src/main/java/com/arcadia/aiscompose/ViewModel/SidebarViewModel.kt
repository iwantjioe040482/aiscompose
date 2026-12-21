package com.arcadia.aiscompose.ViewModel

import androidx.lifecycle.ViewModel
import com.arcadia.aiscompose.Model.MenuItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.HorizontalDivider

class SidebarViewModel : ViewModel() {

    private val _menuItems = MutableStateFlow<List<MenuItem>>(emptyList())
    val menuItems: StateFlow<List<MenuItem>> = _menuItems

    private val _selectedItem = MutableStateFlow<MenuItem?>(null)
    val selectedItem: StateFlow<MenuItem?> = _selectedItem

    init {
        viewModelScope.launch {
            _menuItems.value =
                listOf(
                    MenuItem(route = "Home", label = "Dashbboard", id = "Home"),
                    MenuItem(route = "Chat", label = "Chat", id = "Chat"),
                    MenuItem(route = "PartInput", label = "Vehicle Part", id = "PartInput"),

                    MenuItem(
                        label = "Master Data",
                        id = "MasterData",
                        children = listOf(

                            MenuItem(route = "GroupItemInput", label = "Group Item", id = "GroupItemInput"),
                    MenuItem(route = "HomePartInput", label = "Item", id = "HomePartInput"),
                    MenuItem(route = "LocationInput", label = "Location", id = "LocationInput"),
                    MenuItem(route = "Inventory", label = "Inventory", id = "Inventory"),
                    MenuItem(route = "SupplierInput", label = "Supplier", id = "SupplierInput"),
                    MenuItem(route = "PricelistInput", label = "Pricelist", id = "PricelistInput")
                            )
                    ),
                    MenuItem(
                        label = "Home",
                        id = "House",
                        children = listOf(
                            MenuItem(route = "WaterInput", label = "Water", id = "WaterInput"),
                            MenuItem(route = "ElectricityInput", label = "Electricity", id = "ElectricityInput"),
                            MenuItem(route = "Billing", label = "Billing", id = "Billing")
                        )
                    ),
                    // Report Group
                    MenuItem(
                        label = "Transaction",
                        id = "Transaction",
                        children = listOf(
                        MenuItem(route = "Transaction", label = "Expense", id = "Transaction"),
                        MenuItem(route = "Incomes", label = "Incomes", id = "Incomes"),
                        MenuItem(route = "Transfer", label = "Transfer", id = "Transfer")
                    )
                    ),
                    // Report Group
                    MenuItem(
                        label = "Report",
                        id = "Report",
                        children = listOf(
                            MenuItem(route = "Assets", label = "Assets", id = "Assets"),
                            MenuItem(label = "Trend Report", id = "Trend",
                                children = listOf(
                                    MenuItem(label = "Monthly", id = "Monthly",
                                        children = listOf(
                                            MenuItem(route = "ExpTrend", label = "Expense Trend Report", id = "ExpTrend"),
                                            MenuItem(route = "IncTrend", label = "Income Trend Report", id = "IncTrend"),
                                    )
                                    ),
                                    MenuItem(label = "Yearly",
                                        id = "YearlyReport",
                                        children = listOf(
                                            MenuItem(route = "YearlyExpTrend", label = "Expense Trend Report", id = "YearlyExpTrend"),
                                            MenuItem(route = "YearlyIncTrend", label = "Income Trend Report", id = "YearlyIncTrend"),
                                        )
                                    ),

                                )
                            ),
                            MenuItem(route = "Daily", label = "Expense Daily", id = "Daily"),
                            MenuItem(
                                label = "Monthly",
                                id = "MonthlyReport",
                                children = listOf(
                                    MenuItem(route = "Cash", label = "CashFlow", id = "Cash"),
                                    MenuItem(route = "Cashflow", label = "CashFlow Pivot", id = "Cashflow"),
                                    MenuItem(route = "Expense", label = "Expense Monthly", id = "Expense"),
                                    MenuItem(route = "Pivot", label = "Expense Monthly Pivot", id = "Pivot"),
                                    MenuItem(route = "ExpensePriority", label = "Expense Priority Monthly", id = "ExpensePriority"),
                                    MenuItem(route = "GroupExpense", label = "Group Expense Monthly", id = "GroupExpense"),
                                    MenuItem(route = "GroupExpensePivot", label = "Group Expense Monthly Pivot", id = "GroupExpensePivot"),
                                    MenuItem(route = "Income", label = "Income Monthly", id = "Income"),
                                    MenuItem(route = "IncomePivot", label = "Income Monthly Pivot", id = "IncomePivot"),
                                    MenuItem(route = "GroupIncome", label = "Group Income Monthly", id = "GroupIncome"),
                                )
                            ),

                            MenuItem(route = "COA", label = "Chart Of Account", id = "COA"),
                            MenuItem(route = "Tax", label = "Tax", id = "Tax"),
                            MenuItem(route = "CreditCard", label = "Credit Card", id = "CreditCard"),
                            MenuItem(route = "Insurance", label = "Insurance", id = "Insurance"),
                            MenuItem(route = "Maintenance", label = "Maintenance", id = "Maintenance"),
                        )
                    ),

                    //MenuItem(route = "Payment", label = "Payment", id = "Payment"),
                    MenuItem(
                        label = "Setting",
                        id = "Setting",
                        children = listOf(
                            MenuItem(route = "COAAccess", label = "COA Access", id = "COAAccess")
                        )
                    ),
                    // Logout item
                    MenuItem(route = "ChangePassword", label = "Change Password", id = "ChangePassword"),
                    MenuItem(route = "ContactUs", label = "Contact Us", id = "ContactUs"),
                    MenuItem(route = "Logout", label = "Logout", id = "Logout")
                )
//                listOf(
//                MenuItem(route = "Home", label = "Home", id = "Home"),
//                MenuItem(route = "WaterInput", label = "Water Input", id = "WaterInput"),
//                MenuItem(route = "ElectricityInput", label = "Electricity Input", id =",ElectricityInput" ),
//                MenuItem(route = "Transaction", label = "Expense Input", id ="Transaction" ),
//                MenuItem(route = "Incomes", label = "Incomes Input", id ="Incomes" ),
//                MenuItem(route = "Transfer", label = "Transfer Input", id ="Transfer" ),
//                MenuItem(route = "Pivot", label = "Expense Monthly Report", id ="Pivot" ),
//                MenuItem(route = "Tax", label = "Tax Report", id ="Tax" ),
//                MenuItem(route = "CreditCard", label = "Credit Card Report", id ="CreditCard" ),
//                MenuItem(route = "Insurance", label = "Insurance Report", id ="Insurance" ),
//                MenuItem(route = "Expense", label = "Expense Report", id ="Expense" ) ,
//                MenuItem(route = "Assets", label = "Assets", id ="Assets" )
//
//            )

            _selectedItem.value = _menuItems.value.firstOrNull()
        }
    }

    fun selectMenuItem(item: MenuItem?) {
        _selectedItem.value = item
    }
}