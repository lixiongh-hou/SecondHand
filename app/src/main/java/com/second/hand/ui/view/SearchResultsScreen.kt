package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.entity.Product
import com.second.hand.routes.HomeRoutes
import com.second.hand.ui.model.SearchResultsViewModel
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable
import com.second.hand.util.RefreshLayout
import com.second.hand.util.network.BaseLoadMoreState
import com.second.hand.util.network.BaseNetWorkListUiState
import com.second.hand.util.network.empty.Empty
import com.second.hand.util.network.view.BaseNetWorkListView

@Composable
fun SearchResultsScreen(
    keyword: String,
    viewModel: SearchResultsViewModel = viewModel(factory = SearchResultsViewModel.Factory(keyword))
) {
    // 网络请求UI状态
    val uiState by viewModel.uiState.collectAsState()
    // 列表数据
    val listData by viewModel.listData.collectAsState()
    // 是否正在刷新
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    // 加载更多状态
    val loadMoreState by viewModel.loadMoreState.collectAsState()

    SearchResultsView(
        initialSearchText = viewModel.searchKey.toString(),
        onBackClick = viewModel::navigateBack,
        onSearch = viewModel::onSearch,
        uiState = uiState,
        listData = listData,
        isRefreshing = isRefreshing,
        loadMoreState = loadMoreState,
        onRefresh = viewModel::onRefresh,
        onLoadMore = viewModel::onLoadMore,
        shouldTriggerLoadMore = viewModel::shouldTriggerLoadMore,
        onRetry = viewModel::retryRequest,
        toProductDetails = {
            viewModel.toPage(HomeRoutes.ProductDetailsScreen(it, 2))
        }
    )
}

/**
 * @param initialSearchText 默认值
 * @param onBackClick 返回上一页回调
 */
@Composable
private fun SearchResultsView(
    initialSearchText: String = "",
    uiState: BaseNetWorkListUiState = BaseNetWorkListUiState.Loading,
    listData: List<Product> = emptyList(),
    isRefreshing: Boolean = false,
    loadMoreState: BaseLoadMoreState = BaseLoadMoreState.Success,
    onBackClick: () -> Unit = {},
    onSearch: (String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onLoadMore: () -> Unit = {},
    shouldTriggerLoadMore: (lastIndex: Int, totalCount: Int) -> Boolean = { _, _ -> false },
    onRetry: () -> Unit = {},
    toProductDetails: (Int) -> Unit = {}
) {
    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxSize()
                .background(color = Color(0xFFF9F9F9))

        ) {
            ImageDrawable(
                modifier = Modifier
                    .fillMaxWidth(),
                id = R.drawable.ic_personal_center_top_bg,
                contentScale = ContentScale.FillWidth
            )
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                TopSearchBar(
                    initialSearchText = initialSearchText,
                    modifier = Modifier.padding(paddingValues),
                    onSearch = onSearch,
                    onBackClick = onBackClick
                )
                SearchResultsContent(
                    uiState = uiState,
                    listData = listData,
                    isRefreshing = isRefreshing,
                    loadMoreState = loadMoreState,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    shouldTriggerLoadMore = shouldTriggerLoadMore,
                    onRetry = onRetry,
                    toProductDetails = toProductDetails
                )
            }

        }
    }
}

@Composable
private fun SearchResultsContent(
    uiState: BaseNetWorkListUiState = BaseNetWorkListUiState.Loading,
    listData: List<Product> = emptyList(),
    isRefreshing: Boolean = false,
    loadMoreState: BaseLoadMoreState = BaseLoadMoreState.Success,
    onRefresh: () -> Unit = {},
    onLoadMore: () -> Unit = {},
    shouldTriggerLoadMore: (lastIndex: Int, totalCount: Int) -> Boolean = { _, _ -> false },
    onRetry: () -> Unit = {},
    toProductDetails: (Int) -> Unit = {}
) {
    BaseNetWorkListView(
        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
        uiState = uiState, onRetry = onRetry, customEmpty = {
            Empty(
                message = "无搜索信息，试试其他关键词～",
                icon = R.drawable.ic_search_empty2
            )
        }) {
        RefreshLayout(
            isGrid = true,
            isRefreshing = isRefreshing,
            loadMoreState = loadMoreState,
            onRefresh = onRefresh,
            onLoadMore = onLoadMore,
            shouldTriggerLoadMore = shouldTriggerLoadMore,
            gridContent = {
                items(listData) {
                    HomeScreenItem(it, toProductDetails)
                }
            })
    }
}

/**
 * 搜索结果页预览
 */
@Preview(showBackground = true)
@Composable
private fun SearchResultsPreview() {
    SecondhandTheme {
        SearchResultsView()
    }
}