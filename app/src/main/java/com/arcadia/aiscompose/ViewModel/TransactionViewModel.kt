package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.BalanceResponse
import com.arcadia.aiscompose.Model.COAAccess
import com.arcadia.aiscompose.Model.CreditCardItem
import com.arcadia.aiscompose.Model.DailyReport
import com.arcadia.aiscompose.Model.Electricity
import com.arcadia.aiscompose.Model.Expense
import com.arcadia.aiscompose.Model.InsuranceItem
import com.arcadia.aiscompose.Model.MonthlyPivot
import com.arcadia.aiscompose.Model.TransferRequest
import com.arcadia.aiscompose.Model.TransferResponse
import com.arcadia.aiscompose.Model.TaxItem
import com.arcadia.aiscompose.Model.CashFlow
import com.arcadia.aiscompose.Model.Transaction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.arcadia.aiscompose.TransactionApi
import com.arcadia.aiscompose.Model.TransactionView
import com.arcadia.aiscompose.Model.WaterView
import com.arcadia.aiscompose.Repository.TransactionRepository
import com.arcadia.aiscompose.Repository.WaterRepository
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.runtime.livedata.observeAsState
import com.arcadia.aiscompose.Model.CoaUserPostDTO
import com.arcadia.aiscompose.Model.DynamicPivot
import com.arcadia.aiscompose.Model.Income
import com.arcadia.aiscompose.Model.MaintenanceItem
import com.arcadia.aiscompose.Model.PriorityItem

class TransactionViewModel  : ViewModel() {

    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

//    private val _transactionList = MutableStateFlow<List<TransactionView>>(emptyList())
//    val transactionList: StateFlow<List<TransactionView>> get() = _transactionList

//    private val _expenseList = MutableStateFlow<List<Expense>>(emptyList())
//    val expenseList: StateFlow<List<Expense>> get() = _expenseList


//    private val _dailyexpenseList = mutableStateListOf<DailyReport>()
//    val dailyexpenseList: List<DailyReport> get() = _dailyexpenseList

//    private val _dailyexpenseList = MutableStateFlow<List<DailyReport>>(emptyList())
//    val dailyexpenseList: StateFlow<List<DailyReport>> get() = _dailyexpenseList

//    private val _taxList = MutableStateFlow<List<TaxItem>>(emptyList())
//    val taxList: StateFlow<List<TaxItem>> get() = _taxList

//    private val _creditcardList = MutableStateFlow<List<CreditCardItem>>(emptyList())
//    val creditcardList: StateFlow<List<CreditCardItem>> get() = _creditcardList

//    private val _insuranceList = MutableStateFlow<List<InsuranceItem>>(emptyList())
//    val insuranceList: StateFlow<List<InsuranceItem>> get() = _insuranceList

//    private val _balance = MutableStateFlow(0.0)
//    val balance: StateFlow<Double> = _balance

    private val _balance = mutableStateListOf<BalanceResponse>()
    val balance: List<BalanceResponse> get() = _balance

    private val _transactionList = mutableStateListOf<TransactionView>()
    val transactionList: List<TransactionView> get() = _transactionList

    private val _transactionincomeList = mutableStateListOf<TransactionView>()
    val transactionincomeList: List<TransactionView> get() = _transactionincomeList

    private val _dailyexpenseList = mutableStateListOf<DailyReport>()
    val dailyexpenseList: List<DailyReport> get() = _dailyexpenseList

    private val _insuranceList = mutableStateListOf<InsuranceItem>()
    val insuranceList: List<InsuranceItem> get() = _insuranceList

    private val _creditcardList = mutableStateListOf<CreditCardItem>()
    val creditcardList: List<CreditCardItem> get() = _creditcardList

    private val _maintenanceList = mutableStateListOf<MaintenanceItem>()
    val maintenanceList: List<MaintenanceItem> get() = _maintenanceList

    private val _priorityList = mutableStateListOf<PriorityItem>()
    val priorityList: List<PriorityItem> get() = _priorityList

    private val _taxList = mutableStateListOf<TaxItem>()
    val taxList: List<TaxItem> get() = _taxList

//    private val _coaaccessList = mutableStateListOf<COAAccess>()
//    val coaaccessList: List<COAAccess> get() = _coaaccessList
    //val coaaccessList = MutableLiveData<List<COAAccess>>()
    private val _coaaccessList = MutableStateFlow<List<COAAccess>>(emptyList())
    val coaaccessList: StateFlow<List<COAAccess>> get() = _coaaccessList

//    private val _transferResult = mutableStateListOf<TransferResponse?>(null)
//    val transferResult: List<TransferResponse?> = _transferResult

    private val _expenseList = mutableStateListOf<Expense>()
    val expenseList: List<Expense> get() = _expenseList

    private val _groupexpenseList = mutableStateListOf<Expense>()
    val groupexpenseList: List<Expense> get() = _groupexpenseList

    private val _groupincomeList = mutableStateListOf<Expense>()
    val groupincomeList: List<Expense> get() = _groupincomeList

    private val _incomeList = mutableStateListOf<Income>()
    val incomeList: List<Income> get() = _incomeList

    private val _transferResult = MutableStateFlow<List<TransferResponse?>>(emptyList())
    val transferResult: StateFlow<List<TransferResponse?>> = _transferResult

    private val _dynamiccashflowlist = mutableStateListOf<CashFlow>()
    val dynamiccashflowlist: List<CashFlow> get() = _dynamiccashflowlist

    private val api: TransactionApi

    init {
        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // Ganti URL ini
            .baseUrl("https://tosft.my.id/") // ganti dengan URL kamu
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(TransactionApi::class.java)
        fetchExpense()
    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }

    fun fetchBalanceByCOA(coaId: String) {
        viewModelScope.launch {
            try {
                val data = TransactionRepository.getBalance(token.value,coaId)
                _balance.clear()          // 🔴 Hapus data lama
                _balance.addAll (data)

//                println("Fetching balance for COA: $coaId") // Tambahkan log ini
//                val result = api.getBalanceByCOA(coaId)
//                _balance.value =  result.firstOrNull()?.Balance ?: 0.0
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchTax() {
        viewModelScope.launch {
            try {
//                val data = api.getTax()
//                _taxList.value = data
                val data = TransactionRepository.getTax(token.value)
                _taxList.clear()          // 🔴 Hapus data lama
                _taxList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun fetchPriorityReport() {
        viewModelScope.launch {
            try {

                val data = TransactionRepository.getPriorityReport(token.value)
                _priorityList.clear()          // 🔴 Hapus data lama
                _priorityList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchCreditCard() {
        viewModelScope.launch {
            try {
//                val data = api.getCreditCard()
//                _creditcardList.value = data

                val data = TransactionRepository.getCreditCard(token.value)
                _creditcardList.clear()          // 🔴 Hapus data lama
                _creditcardList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchGroupExpense() {
        viewModelScope.launch {
            try {

                val data = TransactionRepository.getGroupExpense(token.value)
                _groupexpenseList.clear()          // 🔴 Hapus data lama
                _groupexpenseList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchGroupIncome() {
        viewModelScope.launch {
            try {

                val data = TransactionRepository.getGroupIncome(token.value)
                _groupincomeList.clear()          // 🔴 Hapus data lama
                _groupincomeList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchMaintenance() {
        viewModelScope.launch {
            try {
//                val data = api.getCreditCard()
//                _creditcardList.value = data

                val data = TransactionRepository.getMaintenance(token.value)
                _maintenanceList.clear()          // 🔴 Hapus data lama
                _maintenanceList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchInsurance() {
        viewModelScope.launch {
            try {
//                val data = api.getInsurance()
//                _insuranceList.value = data
                val data = TransactionRepository.getInsurance(token.value)
                _insuranceList.clear()          // 🔴 Hapus data lama
                _insuranceList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    fun submitCOAAccess(selectedItems: List<CoaUserPostDTO>) {
        viewModelScope.launch {
            try {
                TransactionRepository.saveCOAAccess(token.value,selectedItems)
                //Log.d("COASubmit", "Data submitted: $selectedItems")
            } catch (e: Exception) {
                Log.e("COASubmit", "Error submitting data", e)
            }
        }
    }
    fun fetchCOAAccess() {
        viewModelScope.launch {
            try {
                Log.d("COAAcces", "token value: ${token.value}")

                val data = TransactionRepository.getCOAAceess(token.value)
                Log.d("COAAcces", "data size: ${data.size}")
                _coaaccessList.value = data
                //_coaaccessList.clear()          // 🔴 Hapus data lama
                //_coaaccessList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchExpenseReport() {
        viewModelScope.launch {
            try {
//                val data = api.getExpenseReport()
//                //val filteredData = data.filter { it.coa_name == "Beban Bensin" }
//                //Log.d("ExpenseChartView", "Expenses size: ${filteredData.size}")
//                _expenseList.value = data
                val data = TransactionRepository.getExpenseReport(token.value)
                _expenseList.clear()          // 🔴 Hapus data lama
                _expenseList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchIncomeReport() {
        viewModelScope.launch {
            try {
//                val data = api.getExpenseReport()
//                //val filteredData = data.filter { it.coa_name == "Beban Bensin" }
//                //Log.d("ExpenseChartView", "Expenses size: ${filteredData.size}")
//                _expenseList.value = data
                val data = TransactionRepository.getIncomeReport(token.value)
                _incomeList.clear()          // 🔴 Hapus data lama
                _incomeList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchDailyExpense(fromDate: String,
                          toDate: String) {
        viewModelScope.launch {
            try {
//                val data = api.getDailyExpense()
//                _dailyexpenseList.value = data
                val data = TransactionRepository.getDailyExpense(token.value, fromDate,toDate)
                _dailyexpenseList.clear()          // 🔴 Hapus data lama
                _dailyexpenseList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchExpenseByCoa(coaId: String,
                          fromDate: String?,
                          toDate: String?) {
        viewModelScope.launch {
            try {
//                val data = api.getExpense()
//                _transactionList.value = data
                val data = TransactionRepository.getExpenseByCoa(token.value,coaId,fromDate,toDate)
                _transactionList.clear()          // 🔴 Hapus data lama
                _transactionList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    fun fetchExpense() {
        viewModelScope.launch {
            try {
//                val data = api.getExpense()
//                _transactionList.value = data
                val data = TransactionRepository.getExpense(token.value)
                _transactionList.clear()          // 🔴 Hapus data lama
                _transactionList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchIncome() {
        viewModelScope.launch {
            try {
//                val data = api.getExpense()
//                _transactionList.value = data
                val data = TransactionRepository.getIncome(token.value)
                _transactionincomeList.clear()          // 🔴 Hapus data lama
                _transactionincomeList.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun fetchCash() {
        viewModelScope.launch {
            try {
//                val data = api.getExpense()
//                _transactionList.value = data
                val data = TransactionRepository.getCash(token.value)
                _dynamiccashflowlist.clear()          // 🔴 Hapus data lama
                _dynamiccashflowlist.addAll (data)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun submitTransfer(from: String,To: String, Amount : Double,
                       tgl: String, onSuccess: () -> Unit = {}, onError: (Throwable) -> Unit = {})
    {
        viewModelScope.launch {
            try {
//                val data = TransactionRepository.getExpense(token.value)
//                _transactionList.clear()          // 🔴 Hapus data lama
//                _transactionList.addAll (data)

                val request = TransferRequest(from, To, Amount,tgl)
                val response =TransactionRepository.postTransfer(token.value,request)
                Log.d("TransferViewModel", "Response from server: $response")
                _transferResult.value = response
//                _transferResult.clear()
//                _transferResult.addAll(response)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }

    }

    fun submitIncome(typetransaction: String,expense: Transaction, onSuccess: () -> Unit = {}, onError: (Throwable) -> Unit = {})
    {
        viewModelScope.launch {
            try {
                when (typetransaction) {
                    "Allo Bank" -> TransactionRepository.submitAlloBankIncome(token.value,expense)
                    "BCA" -> TransactionRepository.submitBCAIncome(token.value,expense)
                    "Cash" -> TransactionRepository.submitCashIncome(token.value,expense)
                    "CIMB" -> TransactionRepository.submitCIMBIncome(token.value,expense)
                    "Dana" -> TransactionRepository.submitDanaIncome(token.value,expense)
                    "GoPay" -> TransactionRepository.submitGoPayIncome(token.value,expense)
                    "Hana" -> TransactionRepository.submitHanaIncome(token.value,expense)
                    "Mandiri" ->  TransactionRepository.submitMandiriIncome(token.value,expense)
                    "Octo" -> TransactionRepository.submitOctoIncome(token.value,expense)
                    "Ovo" -> TransactionRepository.submitOvoIncome(token.value,expense)
                    "Permata" -> TransactionRepository.submitPermataIncome(token.value,expense)

//                    "Allo Bank" -> api.submitAlloBankIncome(expense)
//                    "BCA" -> api.submitBCAIncome(expense)
//                    "Cash" -> api.submitCashIncome(expense)
//                    "CIMB" -> api.submitCIMBIncome(expense)
//                    "Dana" -> api.submitDanaIncome(expense)
//                    "GoPay" -> api.submitGoPayIncome(expense)
//                    "Hana" -> api.submitHanaIncome(expense)
//                    "Mandiri" ->  api.submitMandiriIncome(expense)
//                    "Octo" -> api.submitOctoIncome(expense)
//                    "Ovo" -> api.submitOvoIncome(expense)
//                    "Permata" -> api.submitPermataIncome(expense)
                    // Tambahkan jika ada lainnya
                    else -> throw IllegalArgumentException("Unknown transaction type: $typetransaction")
                }
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }

    }

    fun submitExpense(typetransaction: String,expense: Transaction, onSuccess: () -> Unit = {}, onError: (Throwable) -> Unit = {}) {
        viewModelScope.launch {
            try {
                when (typetransaction) {

                    "Allo Bank" -> TransactionRepository.submitAlloBankExpense(token.value,expense)
                    "BCA" -> TransactionRepository.submitBCAExpense(token.value,expense)
                    "Cash" -> TransactionRepository.submitCashExpense(token.value,expense)
                    "CIMB" -> TransactionRepository.submitCIMBExpense(token.value,expense)
                    "Dana" -> TransactionRepository.submitDanaExpense(token.value,expense)
                    "Flazz" -> TransactionRepository.submitFlazzExpense(token.value,expense)
                    "GoPay" -> TransactionRepository.submitGoPayExpense(token.value,expense)
                    "Hana" ->  TransactionRepository.submitHanaExpense(token.value,expense)
                    "Mandiri" ->  TransactionRepository.submitMandiriExpense(token.value,expense)
                    "Octo" -> TransactionRepository.submitOctoExpense(token.value,expense)
                    "Ovo" -> TransactionRepository.submitOvoExpense(token.value,expense)
                    "Permata" ->  TransactionRepository.submitPermataExpense(token.value,expense)
                    "ShopeePay" -> TransactionRepository.submitShopeeExpense(token.value,expense)

//                    "Allo Bank" -> api.submitAlloBankExpense(expense)
//                    "BCA" -> api.submitBCAExpense(expense)
//                    "Cash" -> api.submitCashExpense(expense)
//                    "CIMB" -> api.submitCIMBExpense(expense)
//                    "Dana" -> api.submitDanaExpense(expense)
//                    "Flazz" -> api.submitFlazzExpense(expense)
//                    "GoPay" -> api.submitGoPayExpense(expense)
//                    "Hana" ->  api.submitHanaExpense(expense)
//                    "Mandiri" ->  api.submitMandiriExpense(expense)
//                    "Octo" -> api.submitOctoExpense(expense)
//                    "Ovo" -> api.submitOvoExpense(expense)
//                    "Permata" ->  api.submitPermataExpense(expense)
//                    "ShopeePay" -> api.submitShopeeExpense(expense)

                    // Tambahkan jika ada lainnya
                    else -> throw IllegalArgumentException("Unknown transaction type: $typetransaction")
                }
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    fun submitExpenses(type: String,expense: Transaction, onSuccess: () -> Unit = {}, onError: (Throwable) -> Unit = {}) {
        Log.d("TransViewModel",type)

        viewModelScope.launch {
            try {
                TransactionRepository.submitExpenses(token.value, type, expense)
                Log.d("TransViewModel",type)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    fun submitIncomes(type: String,expense: Transaction, onSuccess: () -> Unit = {}, onError: (Throwable) -> Unit = {}) {
        Log.d("TransViewModel",type)

        viewModelScope.launch {
            try {
                TransactionRepository.submitIncomes(token.value, type, expense)
                Log.d("TransViewModel",type)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }


}