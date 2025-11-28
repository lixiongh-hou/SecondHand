package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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

class SearchResultsViewModel(var searchKey: String?) : BaseNetWorkListViewModel<Product>() {

    @Suppress("UNCHECKED_CAST")
    class Factory(
        private val searchKey: String?,
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchResultsViewModel(searchKey) as T
        }
    }

    init {
        initLoad()
    }


    override fun requestListData(): Flow<NetworkResponse<NetworkPageData<Product>>> {
        val requestMap = hashMapOf(
            "searchKey" to searchKey.toString(),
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

    /**
     * 搜索
     *
     * @param keyword 搜索关键词
     * @author Joker.X
     */
    fun onSearch(keyword: String) {
        searchKey = keyword
        onRefresh()
    }
}