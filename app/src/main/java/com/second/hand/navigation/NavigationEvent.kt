package com.second.hand.navigation

import androidx.navigation3.runtime.NavKey


/**
 * 导航事件
 * 定义所有可能的导航操作类型
 *
 * @author Joker.X
 */
sealed class NavigationEvent {
    /**
     * 导航到指定路由
     *
     * @param route 目标路由
     * @param singleTask 是否是单例
     */
    data class NavigateTo(
        val route: NavKey,
        val singleTask: Boolean = false
    ) : NavigationEvent()

    /**
     * 返回上一页
     *
     * @author Joker.X
     */
    class NavigateBack() : NavigationEvent()
}