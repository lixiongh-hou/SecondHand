package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.second.hand.util.Count
import com.second.hand.util.LocalStore
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class SplashViewModel : ViewModel() {
    fun toLogin() {
        val result = flow {
            emit(NetworkModule.apiService.toLogin())
        }.flowOn(Dispatchers.IO).asResult()

        ResultHandler.handleResult(
            showToast = false,
            scope = viewModelScope,
            flow = result,
            onSuccess = { response ->
                LocalStore.putString(Count.TOKEN, response.data?.token.toString())
            }
        )

    }
}