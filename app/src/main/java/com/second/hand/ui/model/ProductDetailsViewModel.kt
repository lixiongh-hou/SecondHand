package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.second.hand.entity.Product
import com.second.hand.util.ResultStore
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.NetworkResponse
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class ProductDetailsViewModel(val id: Int, val type: Int, val resultStore: ResultStore?) :
    BaseNetWorkViewModel<Product>() {

    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val id: Int = 0,
        private val type: Int = 0,
        private val resultStore: ResultStore? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProductDetailsViewModel(id, type, resultStore) as T
        }
    }

    /**
     * 显示隐藏弹窗的显示状态
     */
    private val _deleteVisible = MutableStateFlow(false)
    val deleteVisible: StateFlow<Boolean> = _deleteVisible.asStateFlow()

    init {
        executeRequest()
    }


    override fun requestApiFlow(): Flow<NetworkResponse<Product>> {
        val requestMap = hashMapOf(
            "id" to id,
        )
        return flow {
            emit(
                NetworkModule.apiService.productDetail(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)
    }

    /**
     * 删除商品
     */
    fun deleteProduct() {
        showLoadingModal()
        val requestMap = hashMapOf(
            "id" to id,
        )
        val result = flow {
            emit(
                NetworkModule.apiService.deleteProduct(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)
        ResultHandler.handleResultWithData(
            scope = viewModelScope,
            flow = result.asResult(),
            onLoading = { _uiLoadingState.value = BaseNetWorkUiState.Loading },
            showToast = showErrorToast,
            onData = { data ->
                _uiLoadingState.value = BaseNetWorkUiState.Success(data)
                resultStore?.setResult("refresh", true)
                viewModelScope.launch {
                    delay(500)
                    hideLoadingModal()
                    navigateBack()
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

    /**
     * 显示删除弹窗
     *
     */
    fun showDelete() {
        _deleteVisible.value = true

    }

    /**
     * 隐藏删除弹窗
     *
     */
    fun hideDelete() {
        _deleteVisible.value = false
    }
}