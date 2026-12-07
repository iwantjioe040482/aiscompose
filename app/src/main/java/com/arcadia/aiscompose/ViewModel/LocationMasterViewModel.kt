package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Model.Location
import com.arcadia.aiscompose.Repository.HomePartRepository
import com.arcadia.aiscompose.Repository.LocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LocationMasterViewModel : ViewModel() {
    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

    //private val _waterList = MutableStateFlow<List<WaterView>>(emptyList())
    //val waterList: StateFlow<List<WaterView>> get() = _waterList

    private val _waterList = mutableStateListOf<Location>()
    val waterList: List<Location> get() = _waterList


//    private val api: WaterApi

    init {

//        val retrofit = Retrofit.Builder()
//            .baseUrl("http://8.222.205.20:3000/") // Ganti URL ini
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//
//        api = retrofit.create(WaterApi::class.java)

        fetchLocation()
    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }


    fun fetchLocation() {
        Log.d("LocationMasterViewModel", "fetchLocation token: $token")
        viewModelScope.launch {
            try {
                val data = LocationRepository.getLocation(token.value)
                Log.d("LocationDebug", "Fetched: ${data} data")
                _waterList.clear()          // 🔴 Hapus data lama
                _waterList.addAll (data)

                //val data = api.getWaterList()
                //_waterList.value = data

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("LocationDebug", "Error fetchWater  ${e.message}")
            }
        }
    }

    fun updateLocation(part: Location)
    {
        viewModelScope.launch {
            try {
                val response = LocationRepository.updateLocation(token.value,
                    partId = part.locationId,
                    part = part
                )

                if (response.isSuccessful) {
                    fetchLocation()
                } else {
                    Log.e(
                        "Location",
                        "Update failed: ${response.errorBody()?.string()}"
                    )
                }

            } catch (e: Exception) {
                Log.e("HomePart", "Update error", e)
            }
        }
    }

    fun submitLocation(water: Location) {
        viewModelScope.launch {
            try {

                //val data = api.submitWater(water)
                val data = LocationRepository.submitLocation(token.value,water)

                fetchLocation()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}