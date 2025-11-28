package com.second.hand.entity

import kotlinx.serialization.Serializable

@Serializable
data class Login(
    /**
     * 登录令牌
     */
    val token: String,
    /**
     * 用户id
     */
    val uid: String,
    /**
     * 登录令牌是否超过24小时
     */
    val isCreatedOver24Hours: Boolean,

)
