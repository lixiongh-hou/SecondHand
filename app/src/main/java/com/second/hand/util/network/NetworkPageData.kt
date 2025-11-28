package com.second.hand.util.network

import kotlinx.serialization.Serializable

/**
 * 网络响应分页模型
 *
 * @param T 数据类型
 * @param list 列表
 * @param pageInfo 分页数据
 */
@Serializable
data class NetworkPageData<T>(
    /**
     * 列表
     */
    var list: List<T>? = null,

    /**
     * 分页数据
     */
    var pageInfo: PageInfo? = null,
)

/**
 * 分页模型
 *
 * @param totalPage 总页数
 * @param total 总条数
 * @param currentPage 当前页码
 * @param pageSize 每页显示条数
 */
@Serializable
data class PageInfo(
    /**
     * 总页数
     */
    val totalPage: Int? = null,

    /**
     * 总条数
     */
    val total: Int? = null,

    /**
     * 当前页码
     */
    val currentPage: Int? = null,

    /**
     * 每页显示条数
     */
    val pageSize: Int? = null,
)