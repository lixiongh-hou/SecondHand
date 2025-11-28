package com.second.hand.util.network.result

import com.second.hand.util.network.BaseNetWorkUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * 将网络响应Flow转换为Result类型
 *
 * @param T 数据类型
 * @return 包含Result的Flow
 * @author Joker.X
 */
fun <T> Flow<T>.asResult(): Flow<BaseNetWorkUiState<T>> =
    map<T, BaseNetWorkUiState<T>> { BaseNetWorkUiState.Success(it) }
        .onStart { emit(BaseNetWorkUiState.Loading) }
        .catch { emit(BaseNetWorkUiState.Error(exception = it)) }