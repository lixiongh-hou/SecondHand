package com.second.hand.ui.model

import androidx.lifecycle.viewModelScope
import com.second.hand.util.network.BaseLoadMoreState
import com.second.hand.util.network.BaseNetWorkListUiState
import com.second.hand.util.network.NetworkPageData
import com.second.hand.util.network.NetworkResponse
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.set

/**
 * 网络请求列表ViewModel基类
 *
 * 专门处理列表数据的加载、分页、刷新和加载更多功能
 * 封装了常见的列表操作逻辑，简化子类实现
 */
abstract class BaseNetWorkListViewModel<T : Any> : BaseViewModel() {

    /**
     * 当前页码
     */
    var currentPage = 1

    /**
     * 每页数量
     */
    val pageSize = 10

    /**
     * 网络请求UI状态
     */
    protected val _uiState =
        MutableStateFlow<BaseNetWorkListUiState>(BaseNetWorkListUiState.Loading)
    val uiState: StateFlow<BaseNetWorkListUiState> = _uiState.asStateFlow()

    /**
     * 列表数据
     */
    private val _listData = MutableStateFlow<List<T>>(emptyList())
    val listData: StateFlow<List<T>> = _listData.asStateFlow()


    /**
     * 加载更多状态
     */
    protected val _loadMoreState = MutableStateFlow<BaseLoadMoreState>(BaseLoadMoreState.PullToLoad)
    val loadMoreState: StateFlow<BaseLoadMoreState> = _loadMoreState.asStateFlow()

    /**
     * 下拉刷新状态 (仅用于PullToRefresh组件)
     */
    protected val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /**
     * 是否启用最少加载时间（240毫秒）
     * 子类可重写此属性以启用最少加载时间功能
     */
    val enableMinLoadingTime: Boolean = false

    /**
     * 请求开始时间，用于计算最少加载时间（仅首次加载）
     */
    var requestStartTime: Long = 0

    /**
     * 子类必须实现此方法，提供分页API请求的Flow
     *
     * @param map 除了[currentPage] [pageSize] 两个值还需要格外传人的值
     * @return 返回包含分页数据的Flow
     */
    protected abstract fun requestListData(): Flow<NetworkResponse<NetworkPageData<T>>>

    /**
     * 初始化函数，在子类init块中调用
     */
    protected fun initLoad() {
        loadListData()
    }

    /**
     * 加载列表数据
     */
    private fun loadListData() {
        val isFirstLoading = _loadMoreState.value == BaseLoadMoreState.Loading && currentPage == 1

        // 记录请求开始时间（仅首次加载）并且启用最少加载时间功能
        if (isFirstLoading && enableMinLoadingTime) {
            requestStartTime = System.currentTimeMillis()
        }

        // 设置UI状态 - 仅首次加载显示加载中状态
        if (isFirstLoading) {
            _uiState.value = BaseNetWorkListUiState.Loading
        }
        ResultHandler.handleResult(
            showToast = false,
            scope = viewModelScope,
            flow = requestListData().asResult(),
            onSuccess = { response ->
                handleSuccess(response.data)
            },
            onError = { _, _ ->
                handleError()
            }
        )
    }

    /**
     * 处理成功响应
     */
    private fun handleSuccess(data: NetworkPageData<T>?) {
        val newList = data?.list ?: emptyList()
        val pagination = data?.pageInfo

        // 计算是否还有下一页数据
        val hasNextPage = if (pagination != null) {
            val total = pagination.total ?: 0
            val size = pagination.pageSize ?: pageSize
            val currentPageNum = pagination.currentPage ?: currentPage

            // 当前页的数据量 * 当前页码 < 总数据量，说明还有下一页
            size * currentPageNum < total
        } else {
            false
        }

        when {
            currentPage == 1 -> {
                // 刷新或首次加载 - 重置列表
                _listData.value = newList
                _isRefreshing.value = false

                // 判断是否需要最少加载时间延迟
                if (enableMinLoadingTime) {
                    val elapsedTime = System.currentTimeMillis() - requestStartTime
                    val minLoadingTime = 240L

                    if (elapsedTime < minLoadingTime) {
                        // 延迟设置成功状态
                        viewModelScope.launch {
                            delay(minLoadingTime - elapsedTime)
                            setFirstLoadSuccessState(newList, hasNextPage)
                        }
                    } else {
                        setFirstLoadSuccessState(newList, hasNextPage)
                    }
                } else {
                    setFirstLoadSuccessState(newList, hasNextPage)
                }
            }

            else -> {
                // 加载更多 - 先显示加载成功，延迟更新数据
                viewModelScope.launch {
                    _loadMoreState.value = BaseLoadMoreState.Success
                    delay(400)
                    _listData.value += newList
                    _loadMoreState.value =
                        if (hasNextPage) BaseLoadMoreState.PullToLoad else BaseLoadMoreState.NoMore
                }
            }
        }
    }

    /**
     * 处理错误响应
     */
    private fun handleError() {
        _isRefreshing.value = false

        if (currentPage == 1) {
            // 首次加载或刷新失败
            if (_listData.value.isEmpty()) {
                _uiState.value = BaseNetWorkListUiState.Error
            }
            _loadMoreState.value = BaseLoadMoreState.PullToLoad
        } else {
            // 加载更多失败，回退页码
            currentPage--
            _loadMoreState.value = BaseLoadMoreState.Error
        }
    }

    /**
     * 设置首次加载成功状态
     */
    private fun setFirstLoadSuccessState(newList: List<T>, hasNextPage: Boolean) {
        // 更新加载状态
        if (newList.isEmpty()) {
            _uiState.value = BaseNetWorkListUiState.Empty
        } else {
            _uiState.value = BaseNetWorkListUiState.Success
            _loadMoreState.value =
                if (hasNextPage) BaseLoadMoreState.PullToLoad else BaseLoadMoreState.NoMore
        }
    }

    /**
     * 判断是否应该触发加载更多
     * 显示的最后一项索引接近列表末尾（倒数第3个）
     *
     * @param lastIndex 当前可见的最后一项索引
     * @param totalCount 列表总项数
     * @return 是否应该触发加载更多
     */
    fun shouldTriggerLoadMore(lastIndex: Int, totalCount: Int): Boolean {
        return lastIndex >= totalCount - 3 &&
                loadMoreState.value != BaseLoadMoreState.Loading &&
                loadMoreState.value != BaseLoadMoreState.NoMore &&
                listData.value.isNotEmpty()
    }


    /**
     * 重试请求
     */
    fun retryRequest() {
        currentPage = 1
        _loadMoreState.value = BaseLoadMoreState.Loading
        loadListData()
    }

    /**
     * 触发下拉刷新
     */
    open fun onRefresh() {
        // 如果正在加载中，则不重复请求
        if (_loadMoreState.value == BaseLoadMoreState.Loading) {
            return
        }

        _isRefreshing.value = true
        currentPage = 1
        loadListData()
    }

    /**
     * 加载更多数据
     */
    open fun onLoadMore() {
        // 只有在可加载更多和加载失败状态下才能触发加载
        if (_loadMoreState.value == BaseLoadMoreState.Loading ||
            _loadMoreState.value == BaseLoadMoreState.NoMore ||
            _loadMoreState.value == BaseLoadMoreState.Success
        ) {
            return
        }

        _loadMoreState.value = BaseLoadMoreState.Loading
        currentPage++
        loadListData()
    }
}