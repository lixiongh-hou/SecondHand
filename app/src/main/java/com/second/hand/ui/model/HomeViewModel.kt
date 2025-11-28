package com.second.hand.ui.model

import com.second.hand.entity.Product
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.NetworkPageData
import com.second.hand.util.network.NetworkResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class HomeViewModel : BaseNetWorkListViewModel<Product>() {

    init {
        initLoad()
    }

    override fun requestListData(): Flow<NetworkResponse<NetworkPageData<Product>>> {
        val requestMap = hashMapOf(
            "searchKey" to "",
            "pageNo" to currentPage.toString(),
            "pageSize" to pageSize.toString()
        )
        return flow {
            emit(
                NetworkModule.apiService.productList(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)
    }
}

