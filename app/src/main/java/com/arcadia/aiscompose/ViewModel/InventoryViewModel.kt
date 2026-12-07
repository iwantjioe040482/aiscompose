package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.InventoryItem
import com.arcadia.aiscompose.Model.Location
import com.arcadia.aiscompose.Model.InventoryRequest
import com.arcadia.aiscompose.Model.PartSource
import com.arcadia.aiscompose.Model.PartOption
import com.arcadia.aiscompose.Repository.InventoryRepository
import com.arcadia.aiscompose.Repository.LocationRepository
import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.Repository.HomePartRepository
import com.arcadia.aiscompose.Repository.VehiclePartRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow

class InventoryViewModel : ViewModel() {
    private val repository =
        InventoryRepository()

    private val _items =
        MutableStateFlow<List<InventoryItem>>(emptyList())

    val items: StateFlow<List<InventoryItem>> = _items

//    private val _parts = MutableStateFlow<List<VehiclePart>>(emptyList())
//
//    val parts: StateFlow<List<VehiclePart>> = _parts

    private val _parts = MutableStateFlow<List<PartOption>>(emptyList())
    val parts: StateFlow<List<PartOption>> = _parts

    private val _locations =
        MutableStateFlow<List<Location>>(emptyList())

    val locations: StateFlow<List<Location>> = _locations

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _partSource = MutableStateFlow(PartSource.VEHICLE_PART)
    val partSource: StateFlow<PartSource> = _partSource

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    init {
        loadData()
    }

    fun changePartSource(source: PartSource) {
        _partSource.value = source

        viewModelScope.launch {
            try {
                _parts.value = when (source) {

                    PartSource.VEHICLE_PART ->
                        VehiclePartRepository.getVehiclePart("")
                            .map {
                                PartOption(
                                    partName = it.partName ?: "",
                                    partNumber = it.partNumber ?: ""
                                )
                            }

                    PartSource.ITEM ->
                        HomePartRepository.getHomePart("")
                            .map {
                                PartOption(
                                    partName = it.partName ?: "",
                                    partNumber = it.partNumber ?: ""
                                )
                            }
                }
            } catch (e: Exception) {
                Log.e("InventoryViewModel", "Load parts error", e)
                _parts.value = emptyList()
                _message.value = e.message
            }
        }
    }

    fun loadLocations() {
        viewModelScope.launch {
            try {
                _locations.value = LocationRepository.getLocation("")
            } catch (e: Exception) {
                Log.e("InventoryViewModel", "Load location error", e)
                _message.value = e.message
            }
        }
    }

//    fun loadParts(token: String) {
//        viewModelScope.launch {
//            try {
//                _parts.value = VehiclePartRepository.getVehiclePart(token)
//            } catch (e: Exception) {
//                Log.e("InventoryViewModel", "Load parts error", e)
//                _message.value = e.message
//            }
//        }
//    }
    fun loadParts(token: String) {
        viewModelScope.launch {
            try {
                _parts.value = VehiclePartRepository.getVehiclePart(token)
                    .map { part ->
                        PartOption(
                            partName = part.partName ?: "",
                            partNumber = part.partNumber ?: ""
                        )
                    }
            } catch (e: Exception) {
                Log.e("InventoryViewModel", "Load parts error", e)
                _message.value = e.message
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _loading.value = true

            try {
                _items.value = repository.getInventory()
                _locations.value = LocationRepository.getLocation("")
            } catch (e: Exception) {
                _message.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun addInventory(data: InventoryRequest) {
        viewModelScope.launch {
            _loading.value = true

            try {
                repository.addInventory(data)

                _message.value = "Data berhasil disimpan"

                // Refresh daftar
                _items.value = repository.getInventory()

            } catch (e: Exception) {
                _message.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}