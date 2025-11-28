package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.second.hand.entity.Product
import com.second.hand.ui.view.PersonalCenterDestination
import com.second.hand.util.ResultStore
import com.second.hand.util.network.BaseLoadMoreState
import com.second.hand.util.network.BaseNetWorkListUiState
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.NetworkPageData
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class PersonalViewModel : BaseViewModel() {
    /**
     * 当前选中的标签索引
     */
    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    /**
     * 是否正在进行标签切换动画
     */
    private val _isAnimatingTabChange = MutableStateFlow(false)
    val isAnimatingTabChange: StateFlow<Boolean> = _isAnimatingTabChange.asStateFlow()

    /**
     * 每个标签页的页码
     */
    private val pageIndices = MutableList(PersonalCenterDestination.entries.size) { 1 }

    /**
     * 标记每个标签页是否已加载过数据
     */
    private val tabDataLoaded = MutableList(PersonalCenterDestination.entries.size) { false }

    /**
     * 每页大小
     */
    private val pageSize = 10

    /**
     * 每个标签页的网络请求UI状态
     */
    private val _uiStates = PersonalCenterDestination.entries.map {
        MutableStateFlow<BaseNetWorkListUiState>(BaseNetWorkListUiState.Loading)
    }
    val uiStates: List<StateFlow<BaseNetWorkListUiState>> = _uiStates.map { it.asStateFlow() }

    /**
     * 每个标签页的列表数据
     */
    private val _listDataMap = PersonalCenterDestination.entries.map {
        MutableStateFlow<List<Product>>(emptyList())
    }
    val listDataMap: List<StateFlow<List<Product>>> = _listDataMap.map { it.asStateFlow() }

    /**
     * 每个标签页的加载更多状态
     */
    private val _loadMoreStates = PersonalCenterDestination.entries.map {
        MutableStateFlow<BaseLoadMoreState>(BaseLoadMoreState.PullToLoad)
    }
    val loadMoreStates: List<StateFlow<BaseLoadMoreState>> =
        _loadMoreStates.map { it.asStateFlow() }

    /**
     * 每个标签页的下拉刷新状态
     */
    private val _refreshingStates = PersonalCenterDestination.entries.map {
        MutableStateFlow(false)
    }

    /**
     * 每个标签页的下拉刷新状态
     */
    val refreshingStates: List<StateFlow<Boolean>> = _refreshingStates.map { it.asStateFlow() }

    init {
        // 加载当前选中标签页的数据
        loadTabDataIfNeeded(_selectedTabIndex.value)
    }


    /**
     * 如果标签页数据尚未加载，则加载数据
     */
    private fun loadTabDataIfNeeded(tabIndex: Int) {
        if (!tabDataLoaded[tabIndex]) {
            // 标记该标签页已尝试加载数据
            tabDataLoaded[tabIndex] = true
            // 加载该标签页的数据
            loadListData(tabIndex)
        }
    }

    /**
     * 更新选中的标签
     *
     */
    fun updateSelectedTab(index: Int) {
        if (_selectedTabIndex.value != index) {
            _selectedTabIndex.value = index
            _isAnimatingTabChange.value = true

            // 当切换到新标签页时，检查并按需加载数据
            loadTabDataIfNeeded(index)
        }
    }

    /**
     * 通知标签切换动画已完成
     *
     */
    fun notifyAnimationCompleted() {
        _isAnimatingTabChange.value = false
    }

    /**
     * 根据页面滑动更新选中的标签
     *
     */
    fun updateTabByPage(index: Int) {
        if (!_isAnimatingTabChange.value) {
            _selectedTabIndex.value = index

            // 当滑动到新标签页时，检查并按需加载数据
            loadTabDataIfNeeded(index)
        }
    }


    /**
     * 加载指定标签页的列表数据
     */
    private fun loadListData(tabIndex: Int) {
        // 设置UI状态 - 仅首次加载显示加载中状态
        if (_loadMoreStates[tabIndex].value == BaseLoadMoreState.Loading && pageIndices[tabIndex] == 1) {
            _uiStates[tabIndex].value = BaseNetWorkListUiState.Loading
        }

        val map = hashMapOf<String, String>()
        map["pageNo"] = pageIndices[tabIndex].toString()
        map["pageSize"] = pageSize.toString()
        map["type"] = tabIndex.toString()
        val result = flow {
            emit(
                NetworkModule.apiService.publishList(
                    Json.encodeToString(map)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO).asResult()

        ResultHandler.handleResult(
            showToast = false,
            scope = viewModelScope,
            flow = result,
            onSuccess = { response ->
                handleSuccess(tabIndex, response.data)
            },
            onError = { _, _ ->
                handleError(tabIndex)
            }
        )
    }

    /**
     * 处理成功响应
     */
    private fun handleSuccess(tabIndex: Int, data: NetworkPageData<Product>?) {
        val newList = data?.list ?: emptyList()
        val pagination = data?.pageInfo

        // 计算是否还有下一页数据
        val hasNextPage = if (pagination != null) {
            val total = pagination.total ?: 0
            val size = pagination.pageSize ?: pageSize
            val currentPageNum = pagination.currentPage ?: pageIndices[tabIndex]

            // 当前页的数据量 * 当前页码 < 总数据量，说明还有下一页
            size * currentPageNum < total
        } else {
            false
        }

        when {
            pageIndices[tabIndex] == 1 -> {
                // 刷新或首次加载 - 重置列表
                _listDataMap[tabIndex].value = newList
                _refreshingStates[tabIndex].value = false

                // 更新加载状态
                if (newList.isEmpty()) {
                    _uiStates[tabIndex].value = BaseNetWorkListUiState.Empty
                } else {
                    _uiStates[tabIndex].value = BaseNetWorkListUiState.Success
                    _loadMoreStates[tabIndex].value =
                        if (hasNextPage) BaseLoadMoreState.PullToLoad else BaseLoadMoreState.NoMore
                }
            }

            else -> {
                // 加载更多 - 先显示加载成功，延迟更新数据
                viewModelScope.launch {
                    _loadMoreStates[tabIndex].value = BaseLoadMoreState.Success
                    delay(400)
                    _listDataMap[tabIndex].value += newList
                    _loadMoreStates[tabIndex].value =
                        if (hasNextPage) BaseLoadMoreState.PullToLoad else BaseLoadMoreState.NoMore
                }
            }
        }
    }


    /**
     * 处理错误响应
     */
    private fun handleError(tabIndex: Int) {
        _refreshingStates[tabIndex].value = false

        if (pageIndices[tabIndex] == 1) {
            // 首次加载或刷新失败
            if (_listDataMap[tabIndex].value.isEmpty()) {
                _uiStates[tabIndex].value = BaseNetWorkListUiState.Error
            }
            _loadMoreStates[tabIndex].value = BaseLoadMoreState.PullToLoad
        } else {
            // 加载更多失败，回退页码
            pageIndices[tabIndex]--
            _loadMoreStates[tabIndex].value = BaseLoadMoreState.Error
        }
    }


    /**
     * 重试加载
     *
     * @author Joker.X
     */
    fun retryRequest(tabIndex: Int = _selectedTabIndex.value) {
        pageIndices[tabIndex] = 1
        _loadMoreStates[tabIndex].value = BaseLoadMoreState.Loading
        loadListData(tabIndex)
    }

    /**
     * 触发下拉刷新
     *
     * @author Joker.X
     */
    fun onRefresh(tabIndex: Int = _selectedTabIndex.value) {
        // 如果正在加载中，则不重复请求
        if (_loadMoreStates[tabIndex].value == BaseLoadMoreState.Loading) {
            return
        }

        _refreshingStates[tabIndex].value = true
        pageIndices[tabIndex] = 1
        loadListData(tabIndex)
    }

    /**
     * 加载更多数据
     *
     * @author Joker.X
     */
    fun onLoadMore(tabIndex: Int = _selectedTabIndex.value) {
        // 只有在可加载更多和加载失败状态下才能触发加载
        if (_loadMoreStates[tabIndex].value == BaseLoadMoreState.Loading ||
            _loadMoreStates[tabIndex].value == BaseLoadMoreState.NoMore ||
            _loadMoreStates[tabIndex].value == BaseLoadMoreState.Success
        ) {
            return
        }

        _loadMoreStates[tabIndex].value = BaseLoadMoreState.Loading
        pageIndices[tabIndex]++
        loadListData(tabIndex)
    }

    /**
     * 判断是否应该触发加载更多
     *
     * @author Joker.X
     */
    fun shouldTriggerLoadMore(
        lastIndex: Int,
        totalCount: Int,
        tabIndex: Int = _selectedTabIndex.value
    ): Boolean {
        return lastIndex >= totalCount - 3 &&
                _loadMoreStates[tabIndex].value != BaseLoadMoreState.Loading &&
                _loadMoreStates[tabIndex].value != BaseLoadMoreState.NoMore &&
                _listDataMap[tabIndex].value.isNotEmpty()
    }

    /**
     * 观察来自其他页面的刷新状态
     * 当从其他页面返回时，如果刷新标志为true，则刷新订单列表
     *
     * @author Joker.X
     */
    fun observeRefreshState(resultStore: ResultStore?) {
        resultStore?.getResultState<Boolean>("refresh")?.let {
            if (it) {
                // 刷新全部标签页
                refreshSpecificTabs(listOf(0, 1))
            }
        }?.also {
            resultStore.removeResult<Boolean>("refresh")
        }
    }

    /**
     * 刷新指定的标签页
     * @param tabIndices 需要刷新的标签页索引列表
     */
    private fun refreshSpecificTabs(tabIndices: List<Int>) {
        // 重置指定标签页的加载状态
        tabIndices.forEach { tabIndex ->
            if (tabIndex in tabDataLoaded.indices) {
                resetTabLoadState(tabIndex)
            }
        }

        // 如果当前显示的标签页在刷新列表中，则立即刷新
        val currentTab = _selectedTabIndex.value
        if (currentTab in tabIndices) {
            loadTabDataIfNeeded(currentTab)
        }
    }

    /**
     * 重置指定标签页的加载状态
     */
    private fun resetTabLoadState(tabIndex: Int) {
        if (tabIndex in tabDataLoaded.indices) {
            tabDataLoaded[tabIndex] = false
            pageIndices[tabIndex] = 1
        }
    }


}