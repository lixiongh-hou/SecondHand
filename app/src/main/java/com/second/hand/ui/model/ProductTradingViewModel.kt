package com.second.hand.ui.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.second.hand.entity.Product

class ProductTradingViewModel(val product: Product) : BaseViewModel() {

    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val product: Product
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductTradingViewModel(product) as T
        }
    }

    var city by mutableStateOf("")
        private set
    var phone by mutableStateOf("")
        private set

    fun onCityChange(v: String) {
        city = v
    }

    fun onPhoneChange(v: String) {
        phone = v
    }

}