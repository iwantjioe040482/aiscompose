package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Model.Supplier
import com.arcadia.aiscompose.Repository.GroupItemRepository
import com.arcadia.aiscompose.Repository.SupplierRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow

class SupplierViewModel : ViewModel() {
    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

    //private val _waterList = MutableStateFlow<List<WaterView>>(emptyList())
    //val waterList: StateFlow<List<WaterView>> get() = _waterList

    private val _waterList = mutableStateListOf<Supplier>()
    val waterList: List<Supplier> get() = _waterList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error


//    val _balance = MutableStateFlow(0.0)
//    val balance: StateFlow<Double> = _balance

    private val _balance = mutableStateListOf(0.0)
    val balance: List<Double> get() = _balance
//    private val api: WaterApi

    init {

//        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // Ganti URL ini
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//
//        api = retrofit.create(WaterApi::class.java)

        fetchSupplier()
    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }


    fun fetchSupplier() {
        Log.d("SupplierViewModel", "fetchSupplier token: $token")
        viewModelScope.launch {
            try {
                val data = SupplierRepository.getSupplier(token.value)
                //Log.d("VehiclePartDebug", "Fetched: ${data.size} data")
                Log.d("SupplierDebug", "Fetched: ${data} data")
                _waterList.clear()          // 🔴 Hapus data lama
                _waterList.addAll (data)


                //val data = api.getWaterList()
                //_waterList.value = data

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("SupplierDebug", "Error fetchSupplier  ${e.message}")
                _error.value = e.message ?: "Gagal mengambil Supplier"
            }
            finally {
                _loading.value = false
            }
        }
    }
    fun updateSupplier(part: Supplier)
    {
        viewModelScope.launch {
            try {
                val response = SupplierRepository.updateSupplier(token.value,
                    supplierId  = part.supplierId,
                    part = part
                )

                if (response.isSuccessful) {
                    fetchSupplier()
                } else {
                    Log.e(
                        "Supplier",
                        "Update failed: ${response.errorBody()?.string()}"
                    )
                }

            } catch (e: Exception) {
                Log.e("Supplier", "Update error", e)
            }
        }
    }

    fun submitSupplier(water: Supplier) {
        viewModelScope.launch {
            try {

                //val data = api.submitWater(water)
                val data = SupplierRepository.submitSupplier(token.value,water)

                fetchSupplier()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}