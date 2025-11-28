package com.second.hand.ui.model

import com.hjq.toast.Toaster
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.NetworkResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class SearchViewModel : BaseNetWorkViewModel<List<String>>() {

    /**
     * 显示隐藏弹窗的显示状态
     */
    private val _deleteVisible = MutableStateFlow(false)
    val deleteVisible: StateFlow<Boolean> = _deleteVisible.asStateFlow()

    private var type = "0"

    init {
        type = "0"
        executeRequest()
    }

    override fun requestApiFlow(): Flow<NetworkResponse<List<String>>> {
        val requestMap = hashMapOf(
            "type" to type,
        )
        return flow {
            emit(
                NetworkModule.apiService.searchHistory(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)
    }

    fun clearHistory() {
        type = "1"
        executeRequest()
    }

    /**
     * 显示加载弹窗
     *
     */
    fun showDelete() {
        if (getSuccessData().isEmpty()) {
            Toaster.showShort("没有可删除记录")
        } else {
            _deleteVisible.value = true
        }

    }

    /**
     * 隐藏加载弹窗
     *
     */
    fun hideDelete() {
        _deleteVisible.value = false
    }
}