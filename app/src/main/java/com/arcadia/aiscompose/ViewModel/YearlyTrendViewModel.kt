package com.arcadia.aiscompose.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arcadia.aiscompose.Model.YearlyTrendResponse
import com.arcadia.aiscompose.Repository.YearlyTrendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class YearlyTrendViewModel(
    private val repository: YearlyTrendRepository
) : ViewModel() {

    private val _yearlyTrend =
        MutableStateFlow<YearlyTrendResponse?>(null)

    val yearlyTrend = _yearlyTrend.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun  loadYearlyIncTrend(token: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val response = repository.getYearlyIncTrend(token)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {
                        _yearlyTrend.value = body.data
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

    fun loadYearlyTrend(token: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            try {
                val response = repository.getYearlyTrend(token)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body?.success == true) {
                        _yearlyTrend.value = body.data
                    } else {
                        _error.value = "Data tidak ditemukan"
                    }
                } else {
                    _error.value = "HTTP Error: ${response.code()}"
                }

            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}