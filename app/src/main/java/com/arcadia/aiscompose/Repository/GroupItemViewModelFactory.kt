package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.ViewModel.GroupItemViewModel

class GroupItemViewModelFactory(private val token: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GroupItemViewModel::class.java)) {
            return GroupItemViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}