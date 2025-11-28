package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.navigation3.runtime.NavKey
import com.second.hand.navigation.TopLevelDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 主页面ViewModel
 *
 */
class MainViewModel : ViewModel() {

    // 当前选中的导航目标
    private val _currentDestination = MutableStateFlow(TopLevelDestination.HOME.route)
    val currentDestination: StateFlow<NavKey> = _currentDestination.asStateFlow()

    // 当前页面索引
    private val _currentPageIndex = MutableStateFlow(0)
    val currentPageIndex: StateFlow<Int> = _currentPageIndex.asStateFlow()

    /**
     * 更新当前选中的导航项和页面索引
     *
     * @param index 导航项索引
     * @author Joker.X
     */
    fun updateDestination(index: Int) {
        val destination = TopLevelDestination.entries[index]
        _currentPageIndex.value = index
        _currentDestination.value = destination.route
    }

    /**
     * 根据页面索引更新导航项
     *
     * @param index 页面索引
     * @author Joker.X
     */
    fun updatePageIndex(index: Int) {
        _currentPageIndex.value = index
        _currentDestination.value = TopLevelDestination.entries[index].route
    }
}

