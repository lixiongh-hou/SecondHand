package com.second.hand.util.network

import kotlinx.serialization.Serializable

@Serializable
data class NetworkResponse<T>(
    /**
     * 真实数据
     * 类型是泛型
     */
    val data: T? = null,

    /**
     * 状态码
     * 等于0表示成功
     */
    val code: Int = 0,

    /**
     * 出错的提示信息
     * 发生了错误不一定有
     */
    val msg: String? = null,


    ) {
    /**
     * 是否成功
     *
     * @return 是否成功
     * @author Joker.X
     */
    val isSucceeded: Boolean
        get() = code == 0
}