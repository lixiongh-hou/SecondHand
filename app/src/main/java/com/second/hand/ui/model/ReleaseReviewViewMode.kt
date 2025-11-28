package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.second.hand.entity.Product
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.NetworkResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class ReleaseReviewViewMode(val id: Int) : BaseNetWorkViewModel<Product>() {


    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val id: Int,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReleaseReviewViewMode(id) as T
        }
    }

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
}