package com.arcadia.aiscompose.ViewModel


import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.Assets
import com.arcadia.aiscompose.Model.VehiclePart
import com.arcadia.aiscompose.Model.Water
import com.arcadia.aiscompose.Model.WaterView
import com.arcadia.aiscompose.Repository.VehiclePartRepository
import com.arcadia.aiscompose.WaterApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class VehiclePartViewModel : ViewModel() {
    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

    //private val _waterList = MutableStateFlow<List<WaterView>>(emptyList())
    //val waterList: StateFlow<List<WaterView>> get() = _waterList

    private val _waterList = mutableStateListOf<VehiclePart>()
    val waterList: List<VehiclePart> get() = _waterList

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

        fetchVehiclePart()
    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }


    fun fetchVehiclePart() {
        Log.d("WaterViewModel", "fetchWater token: $token")
        viewModelScope.launch {
            try {
                val data = VehiclePartRepository.getVehiclePart(token.value)
                //Log.d("VehiclePartDebug", "Fetched: ${data.size} data")
                Log.d("VehiclePartDebug", "Fetched: ${data} data")
                _waterList.clear()          // 🔴 Hapus data lama
                _waterList.addAll (data)

                //val data = api.getWaterList()
                //_waterList.value = data

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("VehiclePartDebug", "Error fetchWater  ${e.message}")
            }
        }
    }
    fun updateVehiclePart(part: VehiclePart)
    {
        viewModelScope.launch {
            try {
                val response = VehiclePartRepository.updateVehiclePart(token.value,
                    partId = part.partId,
                    part = part
                )

                if (response.isSuccessful) {
                    fetchVehiclePart()
                } else {
                    Log.e(
                        "VehiclePart",
                        "Update failed: ${response.errorBody()?.string()}"
                    )
                }

            } catch (e: Exception) {
                Log.e("VehiclePart", "Update error", e)
            }
        }
    }

    fun submitVechilePart(water: VehiclePart) {
        viewModelScope.launch {
            try {

                //val data = api.submitWater(water)
                val data = VehiclePartRepository.submitVehiclePart(token.value,water)

                fetchVehiclePart()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}