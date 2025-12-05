package com.second.hand.ui.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.second.hand.entity.Product
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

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

    /**
     * 交易商品
     */
    fun transaction(success: () -> Unit) {
        showLoadingModal()
        val requestMap = hashMapOf(
            "id" to product.id.toString(),
            "buyContactWx" to phone,
            "cityInfo" to city
        )
        val result = flow {
            emit(
                NetworkModule.apiService.applyTrade(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)

        ResultHandler.handleResultWithData(
            scope = viewModelScope,
            flow = result.asResult(),
            onLoading = { _uiLoadingState.value = BaseNetWorkUiState.Loading },
            showToast = true,
            onData = { data ->
                _uiLoadingState.value = BaseNetWorkUiState.Success(data)
                viewModelScope.launch {
                    delay(500)
                    hideLoadingModal()
                    navigateBack()
                    success.invoke()
                }
            },
            onError = { message, exception ->
                _uiLoadingState.value = BaseNetWorkUiState.Error(message, exception)
                viewModelScope.launch {
                    delay(500)
                    hideLoadingModal()
                }
            }
        )

    }

}