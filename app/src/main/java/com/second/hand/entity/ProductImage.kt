package com.second.hand.entity

import kotlinx.serialization.Serializable

@Serializable
data class ProductImage(
    /**
     * 图片名字
     */
    val name: String,
    /**
     * 图片地址
     */
    val fileUrl: String,
    /**
     * 图片路径
     */
    val path: String
)