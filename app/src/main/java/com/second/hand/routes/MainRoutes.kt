package com.second.hand.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 主页流程模块路由
 *
 */
object MainRoutes {

    /**
     * 主页路由页
     */
    @Serializable
    data object MainScreen : NavKey

    /**
     * 首页路由
     */
    @Serializable
    data object HomeScreen : NavKey

    /**
     * 快递查询页路由
     */
    @Serializable
    data object ExpressScreen : NavKey

    /**
     * 个人中心路由页
     */
    @Serializable
    data object PersonalCenterScreen : NavKey

    /**
     * 交易咨询页路由
     */
    @Serializable
    data object ConsultingScreen : NavKey

    /**
     * 我的页路由
     */
    @Serializable
    data object MineScreen : NavKey
}