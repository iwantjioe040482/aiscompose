package com.arcadia.aiscompose.ViewModel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.GroupItem
import com.arcadia.aiscompose.Model.HomePart
import com.arcadia.aiscompose.Repository.GroupItemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow

class GroupItemViewModel : ViewModel() {
    private val _token = MutableStateFlow("")
    val token = _token.asStateFlow()

    //private val _waterList = MutableStateFlow<List<WaterView>>(emptyList())
    //val waterList: StateFlow<List<WaterView>> get() = _waterList

    private val _waterList = mutableStateListOf<GroupItem>()
    val waterList: List<GroupItem> get() = _waterList

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error

    private val _groupList = MutableStateFlow<List<GroupItem>>(emptyList())
    val groupList: StateFlow<List<GroupItem>> = _groupList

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

        fetchGroupItem()
    }

    fun setToken(newToken: String) {
        _token.value = newToken
    }


    fun fetchGroupItem() {
        Log.d("GroupItemViewModel", "fetchGroupItem token: $token")
        viewModelScope.launch {
            try {
                val data = GroupItemRepository.getGroupItem(token.value)
                //Log.d("VehiclePartDebug", "Fetched: ${data.size} data")
                Log.d("GroupItemDebug", "Fetched: ${data} data")
                _waterList.clear()          // 🔴 Hapus data lama
                _waterList.addAll (data)

                _groupList.value= data

                //val data = api.getWaterList()
                //_waterList.value = data

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("GroupItemDebug", "Error fetchGroupItem  ${e.message}")
                _error.value = e.message ?: "Gagal mengambil Group Item"
            }
            finally {
                _loading.value = false
            }
        }
    }
    fun updateGroupItem(part: GroupItem)
    {
        viewModelScope.launch {
            try {
                val response = GroupItemRepository.updateGroupItem(token.value,
                    partId = part.groupId,
                    part = part
                )

                if (response.isSuccessful) {
                    fetchGroupItem()
                } else {
                    Log.e(
                        "GroupItem",
                        "Update failed: ${response.errorBody()?.string()}"
                    )
                }

            } catch (e: Exception) {
                Log.e("GroupItem", "Update error", e)
            }
        }
    }

    fun submitGroupItem(water: GroupItem) {
        viewModelScope.launch {
            try {

                //val data = api.submitWater(water)
                val data = GroupItemRepository.submitGroupItem(token.value,water)

                fetchGroupItem()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}