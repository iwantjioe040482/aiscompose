package com.arcadia.aiscompose.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.BillApi
import com.arcadia.aiscompose.Model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BillViewModel (
    private val api: BillApi
) : ViewModel() {

    private val _bills = MutableStateFlow<List<Bill>>(emptyList())
    val bills: StateFlow<List<Bill>> = _bills

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message

    fun loadBills(period: String? = null, type: Int? = null) {
        viewModelScope.launch {
            _loading.value = true

            try {
                val response = api.getBills(period, type)

                if (response.isSuccessful) {
                    _bills.value = response.body()?.data ?: emptyList()
                } else {
                    _message.value = "Gagal mengambil data tagihan"
                }
            } catch (e: Exception) {
                _message.value = e.message ?: "Koneksi gagal"
            } finally {
                _loading.value = false
            }
        }
    }

    fun saveBill(request: BillInput, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true

            try {
                val response = api.insertBill(request)

                if (response.isSuccessful &&
                    response.body()?.success == true
                ) {
                    _message.value = "Tagihan berhasil disimpan"
                    loadBills()
                    onSuccess()
                } else {
                    _message.value =
                        response.body()?.message ?: "Gagal menyimpan"
                }
            } catch (e: Exception) {
                _message.value = e.message ?: "Koneksi gagal"
            } finally {
                _loading.value = false
            }
        }
    }
}
