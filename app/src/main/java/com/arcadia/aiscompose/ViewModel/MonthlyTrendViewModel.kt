package com.arcadia.aiscompose.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.MonthlyTrendResponse
import com.arcadia.aiscompose.Repository.MonthlyTrendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MonthlyTrendViewModel(
    private val repository: MonthlyTrendRepository
) : ViewModel() {

    private val _monthlyTrend =
        MutableStateFlow<MonthlyTrendResponse?>(null)

    val monthlyTrend: StateFlow<MonthlyTrendResponse?> =
        _monthlyTrend.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadMonthlyIncTrend(token: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val response = repository.getMonthlyIncTrend(token)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {
                        _monthlyTrend.value = body.data
                    } else {
                        _error.value = "Data tidak ditemukan"
                    }
                } else {
                    _error.value = "HTTP Error: ${response.code()}"
                }

            } catch (e: Exception) {
                _error.value = e.message ?: "Terjadi kesalahan"
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadMonthlyTrend(token: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val response = repository.getMonthlyTrend(token)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {
                        _monthlyTrend.value = body.data
                    } else {
                        _error.value = "Data tidak ditemukan"
                    }
                } else {
                    _error.value = "HTTP Error: ${response.code()}"
                }

            } catch (e: Exception) {
                _error.value = e.message ?: "Terjadi kesalahan"
            } finally {
                _loading.value = false
            }
        }
    }
}