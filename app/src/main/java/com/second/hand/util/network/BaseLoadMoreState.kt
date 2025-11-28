package com.second.hand.util.network

/**
 * 加载更多状态
 *
 * @author Joker.X
 */
sealed class BaseLoadMoreState {
    /**
     * 可上拉加载更多状态
     */
    object PullToLoad : BaseLoadMoreState()

    /**
     * 加载中状态
     */
    object Loading : BaseLoadMoreState()

    /**
     * 成功状态
     */
    object Success : BaseLoadMoreState()

    /**
     * 错误状态
     */
    object Error : BaseLoadMoreState()

    /**
     * 没有更多数据状态
     */
    object NoMore : BaseLoadMoreState()
}