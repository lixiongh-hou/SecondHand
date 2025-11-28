package com.second.hand.util.network

/**
 * 网络请求结果包装类
 *
 * @param T 数据类型
 * @author Joker.X
 */
sealed interface BaseNetWorkUiState<out T> {
    /**
     * 加载中状态
     *
     */
    data object Loading : BaseNetWorkUiState<Nothing>

    /**
     * 成功状态，包含数据
     *
     * @param T 数据类型
     * @param data 成功返回的数据
     */
    data class Success<T>(val data: T) : BaseNetWorkUiState<T>

    /**
     * 错误状态，包含异常信息
     *
     * @param message 错误信息，可为空
     * @param exception 异常对象
     */
    data class Error(val message: String? = null, val exception: Throwable?) :
        BaseNetWorkUiState<Nothing>

}