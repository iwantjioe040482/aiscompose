package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.ViewModel.VehiclePartViewModel

class VehiclePartViewModelFactory(private val token: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VehiclePartViewModel::class.java)) {
            return VehiclePartViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}