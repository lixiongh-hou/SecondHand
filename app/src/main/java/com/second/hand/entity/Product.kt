package com.second.hand.entity

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    /**
     * 商品id *发布商品接口返回*
     */
    val goodId: Int = 0,
    /**
     * 联系微信
     */
    val contactWx: String = "",
    /**
     * 商品创建时间
     */
    val createdTime: String = "",
    /**
     * 商品描述
     */
    val goodDesc: String = "",
    /**
     * 商品名称
     */
    val goodName: String = "",
    /**
     *  商品ID
     */
    val id: Int = 0,
    /**
     * 图片，多个用英文逗号分隔
     */
    val imgUrl: String = "",
    /**
     * 价格
     */
    val price: String = "",
    /**
     * 卖家所在城市
     */
    val sellerCity: String = "",
    /**
     * 商品状态，0-审核中，1-已发布
     */
    val status: Int = 0,
    /**
     * 发布者用户ID
     */
    val uid: Int = 0,
    /**
     * 商品发布者信息
     */
    val uinfo: Uinfo? = null,
    /**
     * 商品更新时间
     */
    val updatedTime: String = ""
)

@Serializable
data class Uinfo(
    /**
     * 发布者头像
     */
    val avatar: String = "",
    /**
     * 发布者的ID
     */
    val id: Int = 0,
    /**
     * 发布者的名字
     */
    val name: String = "",
    /**
     * 发布者联系方式
     */
    val phone: String = "",
    val rate: Int = 0,
    val vip: Boolean = false
)