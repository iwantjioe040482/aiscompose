package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Model.Location
import com.arcadia.aiscompose.Model.PartOption
import com.arcadia.aiscompose.Model.PartSource
import com.arcadia.aiscompose.Model.Pricelist
import com.arcadia.aiscompose.Model.Supplier
import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.Repository.GroupItemRepository
import com.arcadia.aiscompose.Repository.HomePartRepository
import com.arcadia.aiscompose.Repository.LocationRepository
import com.arcadia.aiscompose.Repository.PricelistRepository
import com.arcadia.aiscompose.Repository.SupplierRepository
import com.arcadia.aiscompose.Repository.VehiclePartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow

class PricelistViewModel : ViewModel() {
    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

    private var pricelist: List<Pricelist> = emptyList()

    private val _waterList = mutableStateListOf<Pricelist>()
    val waterList: List<Pricelist> get() = _waterList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _partSource = MutableStateFlow(PartSource.VEHICLE_PART)
    val partSource: StateFlow<PartSource> = _partSource

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    private val _groupList = MutableStateFlow<List<Pricelist>>(emptyList())
    val groupList: StateFlow<List<Pricelist>> = _groupList

    private val _parts = MutableStateFlow<List<HomePart>>(emptyList())
    val parts: StateFlow<List<HomePart>> = _parts

    private val _suppliers =
        MutableStateFlow<List<Supplier>>(emptyList())

    val suppliers: StateFlow<List<Supplier>> = _suppliers



//    init {
//        fetchPricelist()
//    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }

    fun loadSuppliers() {
        viewModelScope.launch {
            try {
                _suppliers.value = SupplierRepository.getSupplier("")
            } catch (e: Exception) {
                Log.e("InventoryViewModel", "Load location error", e)
                _message.value = e.message
            }
        }
    }

    fun loadParts() {
        viewModelScope.launch {
            try {
                _parts.value = HomePartRepository.getHomePart("")
                Log.d("PricelistViewModel", "Parts: ${_parts.value.size}")
            } catch (e: Exception) {
                Log.e("InventoryViewModel", "Load location error", e)
                _message.value = e.message
            }
        }
    }

    fun fetchPricelist() {
        Log.d("PricelistViewModel", "fetchPricelist token: $token")
        viewModelScope.launch {
            try {
                val response = PricelistRepository.getPricelist(token.value)

                if (response.success) {
                    pricelist = response.data
                }

//                val data = PricelistRepository.getPricelist(token.value)
                val data = pricelist
                //Log.d("VehiclePartDebug", "Fetched: ${data.size} data")
                Log.d("PricelistDebug", "Fetched: ${data} data")
                _waterList.clear()          // 🔴 Hapus data lama
                _waterList.addAll (data)

                _groupList.value= data

                //val data = api.getWaterList()
                //_waterList.value = data

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("PricelistDebug", "Error fetchPricelist  ${e.message}")
                _error.value = e.message ?: "Gagal mengambil Pricelist"
            }
            finally {
                _loading.value = false
            }
        }
    }
    fun updatePricelist(part: Pricelist)
    {
        viewModelScope.launch {
            try {
                val response = PricelistRepository.updatePricelist(token.value,
                    priclistId = part.priceId,
                    part = part
                )

                if (response.isSuccessful) {
                    fetchPricelist()
                } else {
                    Log.e(
                        "Pricelist",
                        "Update failed: ${response.errorBody()?.string()}"
                    )
                }

            } catch (e: Exception) {
                Log.e("Pricelist", "Update error", e)
            }
        }
    }

    fun submitPricelist(water: Pricelist) {
        viewModelScope.launch {
            try {

                //val data = api.submitWater(water)
                val data = PricelistRepository.submitPricelist(token.value,water)

                fetchPricelist()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}