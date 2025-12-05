package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ProductTradingSuccessViewModel(
    val price: String,
    val buyContactWx: String,
    val cityInfo: String
) : BaseViewModel() {
    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val price: String = "",
        private val buyContactWx: String = "",
        private val cityInfo: String = ""
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductTradingSuccessViewModel(price, buyContactWx, cityInfo) as T
        }
    }
}