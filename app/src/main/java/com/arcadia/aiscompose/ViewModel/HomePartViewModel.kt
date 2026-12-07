package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Repository.HomePartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomePartViewModel : ViewModel() {
    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

    //private val _waterList = MutableStateFlow<List<WaterView>>(emptyList())
    //val waterList: StateFlow<List<WaterView>> get() = _waterList

    private val _waterList = mutableStateListOf<HomePart>()
    val waterList: List<HomePart> get() = _waterList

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

        fetchHomePart()
    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }


    fun fetchHomePart() {
        Log.d("WaterViewModel", "fetchWater token: $token")
        viewModelScope.launch {
            try {
                val data = HomePartRepository.getHomePart(token.value)
                //Log.d("VehiclePartDebug", "Fetched: ${data.size} data")
                Log.d("HomePartDebug", "Fetched: ${data} data")
                _waterList.clear()          // 🔴 Hapus data lama
                _waterList.addAll (data)

                //val data = api.getWaterList()
                //_waterList.value = data

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("HomePartDebug", "Error fetchWater  ${e.message}")
            }
        }
    }
    fun updateHomePart(part: HomePart)
    {
        viewModelScope.launch {
            try {
                val response = HomePartRepository.updateHomePart(token.value,
                    partId = part.partId,
                    part = part
                )

                if (response.isSuccessful) {
                    fetchHomePart()
                } else {
                    Log.e(
                        "HomePart",
                        "Update failed: ${response.errorBody()?.string()}"
                    )
                }

            } catch (e: Exception) {
                Log.e("HomePart", "Update error", e)
            }
        }
    }

    fun submitHomePart(water: HomePart) {
        viewModelScope.launch {
            try {

                //val data = api.submitWater(water)
                val data = HomePartRepository.submitHomePart(token.value,water)

                fetchHomePart()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}