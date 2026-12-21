package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.BillApi
import com.arcadia.aiscompose.ViewModel.BillViewModel

class BillViewModelFactory(
    private val api: BillApi
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(BillViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BillViewModel(api) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
