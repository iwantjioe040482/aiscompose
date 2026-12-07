package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.ViewModel.LocationMasterViewModel
import com.arcadia.aiscompose.ViewModel.LocationViewModel

class  LocationViewModelFactory(private val token: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LocationMasterViewModel::class.java)) {
            return LocationMasterViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}