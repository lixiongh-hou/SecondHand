package com.second.hand.routes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * 启动流程模块路由
 *
 */
object LaunchRoutes {
    /**
     * 启动路由页
     */
    @Serializable
    data object SplashScreen: NavKey
}