package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.ViewModel.PricelistViewModel
import com.arcadia.aiscompose.ViewModel.SupplierViewModel

class PricelistViewModelFactory(private val token: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PricelistViewModel::class.java)) {
            return PricelistViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
