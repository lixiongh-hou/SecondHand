package com.second.hand.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object AppNavigator {
    private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

    /**
     * 导航到指定路由
     *
     * @param route 目标路由
     * @author Joker.X
     */
    suspend fun navigateTo(route: NavKey) {
        _navigationEvents.emit(NavigationEvent.NavigateTo(route))
    }

    /**
     * 导航到指定路由
     *
     * @param route 目标路由
     * @param singleTask 是否是单例
     */
    suspend fun navigateTo(route: NavKey, singleTask: Boolean) {
        _navigationEvents.emit(NavigationEvent.NavigateTo(route, singleTask))
    }

    /**
     * 返回上一页
     *
     * @author Joker.X
     */
    suspend fun navigateBack() {
        _navigationEvents.emit(NavigationEvent.NavigateBack())
    }
}

/**
 * 处理导航事件的NavController扩展函数
 *
 * @param event 导航事件
 *
 */
fun NavBackStack<NavKey>.handleNavigationEvent(event: NavigationEvent) {
    when (event) {
        is NavigationEvent.NavigateTo -> {
            if (event.singleTask) {
                this.navigateSingleTask(event.route)
            } else {
                this.add(event.route)
            }
        }

        is NavigationEvent.NavigateBack -> {
            this.removeLastOrNull()
        }

    }
}

/**
 * singleTask 行为：
 * - 若目标 route 已存在，则清除其上所有页面，只保留其下的结构。
 * - 若不存在，则正常 push。
 */
private fun <T> MutableList<T>.navigateSingleTask(route: T) {
    val index = indexOf(route)

    if (index >= 0) {
        // 移除 index 之后所有页面（保留 index 之前的结构）
        while (size > index + 1) {
            removeAt(size - 1)
        }
        // 把 singleTask 页面移动到栈顶（相当于 bringToFront）
        removeAt(index)
        add(route)
    } else {
        // 如果没有存在实例，就正常入栈
        add(route)
    }
}
