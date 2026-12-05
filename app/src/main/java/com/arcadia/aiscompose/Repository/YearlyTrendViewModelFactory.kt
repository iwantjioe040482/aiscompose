package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.ViewModel.MonthlyTrendViewModel
import android.content.Context
import com.arcadia.aiscompose.ViewModel.YearlyTrendViewModel

class YearlyTrendViewModelFactory(
//    private val repository: YearlyTrendRepository
    private val context: Context,private val token: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
                YearlyTrendViewModel::class.java
            )
        ) {

            val api = RetrofitClient.instance
                .create(YearlyTrendApi::class.java)

            val repository = YearlyTrendRepository(api)

            @Suppress("UNCHECKED_CAST")
            return YearlyTrendViewModel(repository) as T
//            @Suppress("UNCHECKED_CAST")
//            return YearlyTrendViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}