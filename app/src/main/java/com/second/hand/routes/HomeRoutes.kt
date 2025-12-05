package com.second.hand.routes

import androidx.navigation3.runtime.NavKey
import com.second.hand.entity.Product
import kotlinx.serialization.Serializable

/**
 * 首页流程模块路由
 */
object HomeRoutes {

    /**
     * 商品发布路由页
     */
    @Serializable
    data object ReleaseProductScreen : NavKey

    /**
     * 发布审核页路由
     *
     * @param id 商品ID
     */
    @Serializable
    data class ReleaseReviewScreen(val id: Int) : NavKey

    /**
     * 搜索页路由
     */
    @Serializable
    data object SearchScreen : NavKey

    /**
     * 搜索结果页
     *
     * @param keyword 搜索关键字
     */
    @Serializable
    data class SearchResultsScreen(val keyword: String) : NavKey

    /**
     * 商品详情页
     *
     * @param id 商品ID
     * @param type 类型 0暂时无人下单 1交易已完成 2申请交易
     */
    @Serializable
    data class ProductDetailsScreen(val id: Int, val type: Int) : NavKey

    /**
     * 商品交易页
     * @param product 商品实体类
     */
    @Serializable
    data class ProductTradingScreen(val product: Product) : NavKey

    /**
     * 商品交易成功页
     *
     * @param price 商品价格
     * @param buyContactWx 购买人微信
     * @param cityInfo 购买人城市
     */
    @Serializable
    data class ProductTradingSuccessScreen(
        val price: String,
        val buyContactWx: String,
        val cityInfo: String
    ) : NavKey
}