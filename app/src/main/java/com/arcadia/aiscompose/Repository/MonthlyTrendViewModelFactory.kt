
package com.arcadia.aiscompose.Repository

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.arcadia.aiscompose.ViewModel.MonthlyTrendViewModel
import android.content.Context

class MonthlyTrendViewModelFactory(
    private val context: Context,private val token: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                MonthlyTrendViewModel::class.java
            )
        ) {
            val api = RetrofitClient.instance
                .create(MonthlyTrendApi::class.java)

            val repository = MonthlyTrendRepository(api)

            @Suppress("UNCHECKED_CAST")
            return MonthlyTrendViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}