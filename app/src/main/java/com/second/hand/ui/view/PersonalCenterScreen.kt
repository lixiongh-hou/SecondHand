package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.entity.Product
import com.second.hand.routes.HomeRoutes
import com.second.hand.ui.model.PersonalViewModel
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable
import com.second.hand.util.LocalResultStore
import com.second.hand.util.NetWorkImage
import com.second.hand.util.RefreshLayout
import com.second.hand.util.network.BaseLoadMoreState
import com.second.hand.util.network.BaseNetWorkListUiState
import com.second.hand.util.network.empty.Empty
import com.second.hand.util.network.view.BaseNetWorkListView
import kotlinx.coroutines.launch

/**
 * 个人中心页
 */
@Composable
fun PersonalCenterScreen(
    viewModel: PersonalViewModel = viewModel()
) {
    val resultStore = LocalResultStore.current
    // 当前选中的标签索引
    val selectedTabIndex by viewModel.selectedTabIndex.collectAsState()
    // 是否正在进行标签切换动画
    val isAnimatingTabChange by viewModel.isAnimatingTabChange.collectAsState()

    // 获取标签页状态提供者
    val tabStateProvider: @Composable (Int) -> OrderTabState = { index ->
        val uiState by viewModel.uiStates[index].collectAsState()
        val orderList by viewModel.listDataMap[index].collectAsState()
        val isRefreshing by viewModel.refreshingStates[index].collectAsState()
        val loadMoreState by viewModel.loadMoreStates[index].collectAsState()

        OrderTabState(
            uiState = uiState,
            orderList = orderList,
            isRefreshing = isRefreshing,
            loadMoreState = loadMoreState,
            onRetry = { viewModel.retryRequest(index) },
            onRefresh = { viewModel.onRefresh(index) },
            onLoadMore = { viewModel.onLoadMore(index) },
            shouldTriggerLoadMore = { lastIndex, totalCount ->
                viewModel.shouldTriggerLoadMore(lastIndex, totalCount, index)
            }
        )
    }

    PersonalCenter(
        selectedTabIndex = selectedTabIndex,
        isAnimatingTabChange = isAnimatingTabChange,
        onTabSelected = viewModel::updateSelectedTab,
        onTabByPageChanged = viewModel::updateTabByPage,
        onAnimationCompleted = viewModel::notifyAnimationCompleted,
        toReleaseReview = { product, type ->
            if (product.status == 0) {
                viewModel.toPage(HomeRoutes.ReleaseReviewScreen(product.id))
            } else {
                viewModel.toPage(HomeRoutes.ProductDetailsScreen(product.id, type))
            }

        },
        tabStateProvider = tabStateProvider
    )

    // 只要backStackEntry不为null就注册监听
    LaunchedEffect(resultStore) {
        viewModel.observeRefreshState(resultStore)
    }
}

/**
 * @param selectedTabIndex 当前选中的标签索引，默认为0
 * @param isAnimatingTabChange 是否正在执行标签切换动画，默认为false
 * @param onTabSelected 标签被选择时的回调，参数为选中的标签索引
 * @param onTabByPageChanged 通过页面滑动切换标签时的回调，参数为新的标签索引
 * @param onAnimationCompleted 标签切换动画完成时的回调
 * @param tabStateProvider 标签页状态提供者函数，根据索引返回对应标签页的状态
 */
@Composable
fun PersonalCenter(
    selectedTabIndex: Int = 0,
    isAnimatingTabChange: Boolean = false,
    onTabSelected: (Int) -> Unit = {},
    onTabByPageChanged: (Int) -> Unit = {},
    onAnimationCompleted: () -> Unit = {},
    toReleaseReview: (Product, Int) -> Unit = { _, _ -> },
    tabStateProvider: @Composable (Int) -> OrderTabState = { _ ->
        OrderTabState(
            uiState = BaseNetWorkListUiState.Loading,
            orderList = emptyList(),
            isRefreshing = false,
            loadMoreState = BaseLoadMoreState.PullToLoad,
            onRetry = {},
            onRefresh = {},
            onLoadMore = {},
            shouldTriggerLoadMore = { _, _ -> false }
        )
    }
) {

    Box(
        modifier = Modifier.background(color = Color(0xFFF7F7F7))
    ) {
        ImageDrawable(
            modifier = Modifier
                .fillMaxWidth(),
            id = R.drawable.ic_personal_center_top_bg,
            contentScale = ContentScale.FillWidth
        )

        PersonalCenterView(
            selectedTabIndex = selectedTabIndex,
            isAnimatingTabChange = isAnimatingTabChange,
            onTabSelected = onTabSelected,
            onTabByPageChanged = onTabByPageChanged,
            onAnimationCompleted = onAnimationCompleted,
            toReleaseReview = toReleaseReview,
            tabStateProvider = tabStateProvider
        )
    }
}

/**
 * 顶部导航栏
 * @param selectedIndex 当前tab
 * @param onTabSelected 选择tab回调
 */
@Composable
fun TopNavigationBar(
    selectedIndex: Int = 0,
    onTabSelected: (Int) -> Unit = {},
    tabs: List<PersonalCenterDestination>
) {
    LazyRow(
        modifier = Modifier
            .padding(top = 20.dp)
            .fillMaxWidth()
    ) {
        items(tabs.size) { index ->
            val destination = tabs[index]
            val selected = selectedIndex == index
            Column(
                modifier = Modifier
                    .padding(end = 17.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = {
                            tryAwaitRelease()
                        }, onTap = {
                            onTabSelected(index)
                        })
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = destination.titleTextId,
                    fontSize = 17.sp,
                    color = if (selected) Color.Black else Color(0xFF777777),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(7.dp))
                if (selected) {
                    ImageDrawable(id = R.drawable.ic_personal_center_tab_indicator)
                }
            }
        }
    }
}

/**
 * 主界面内容视图
 * @param selectedTabIndex 当前选中的标签索引，默认为0
 * @param isAnimatingTabChange 是否正在执行标签切换动画，默认为false
 * @param onTabSelected 标签被选择时的回调，参数为选中的标签索引
 * @param onTabByPageChanged 通过页面滑动切换标签时的回调，参数为新的标签索引
 * @param onAnimationCompleted 标签切换动画完成时的回调
 * @param tabStateProvider 标签页状态提供者函数，根据索引返回对应标签页的状态
 */
@Composable
private fun PersonalCenterView(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    isAnimatingTabChange: Boolean,
    onTabSelected: (Int) -> Unit,
    onTabByPageChanged: (Int) -> Unit,
    onAnimationCompleted: () -> Unit,
    toReleaseReview: (Product, Int) -> Unit,
    tabStateProvider: @Composable (Int) -> OrderTabState
) {
    // 协程作用域
    val scope = rememberCoroutineScope()
    // 创建分页器状态
    val pageState = rememberPagerState(
        initialPage = selectedTabIndex
    ) {
        PersonalCenterDestination.entries.size
    }

    // 处理页面状态变化
    HandlePageStateChanges(
        pageState = pageState,
        selectedTabIndex = selectedTabIndex,
        isAnimatingTabChange = isAnimatingTabChange,
        onTabByPageChanged = onTabByPageChanged,
        onAnimationCompleted = onAnimationCompleted
    )
    Column(
        modifier = Modifier
            .padding(horizontal = 13.dp)
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        TopNavigationBar(
            selectedIndex = selectedTabIndex,
            onTabSelected = { index ->
                // 通知选择了新的导航项
                onTabSelected(index)
                scope.launch {
                    pageState.scrollToPage(index)
                }
            },
            tabs = PersonalCenterDestination.entries
        )
        HorizontalPager(
            state = pageState,
            modifier = modifier.weight(1f)
        ) { page: Int ->
            // 获取当前标签页的状态
            val tabState = tabStateProvider(page)
            BaseNetWorkListView(
                uiState = tabState.uiState,
                onRetry = tabState.onRetry,
                customEmpty = {
                    Empty(
                        message = "暂无上架宝贝～",
                        icon = R.drawable.ic_home_empty_data
                    )
                }
            ) {
                CenterView(
                    orderList = tabState.orderList,
                    isRefreshing = tabState.isRefreshing,
                    loadMoreState = tabState.loadMoreState,
                    onRefresh = tabState.onRefresh,
                    onLoadMore = tabState.onLoadMore,
                    shouldTriggerLoadMore = tabState.shouldTriggerLoadMore,
                    toReleaseReview = toReleaseReview,
                    selectedTabIndex = selectedTabIndex
                )
            }
        }
    }


}

/**
 * 标签页内容
 *
 * @param orderList 订单列表数据
 * @param isRefreshing 是否正在刷新中
 * @param loadMoreState 加载更多的状态
 * @param onRefresh 刷新回调函数
 * @param onLoadMore 加载更多回调函数
 * @param shouldTriggerLoadMore 判断是否应触发加载更多的函数，参数为当前列表最后一项索引和总数
 * @author Joker.X
 */
@Composable
private fun CenterView(
    orderList: List<Product>,
    isRefreshing: Boolean,
    loadMoreState: BaseLoadMoreState,
    selectedTabIndex: Int,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    shouldTriggerLoadMore: (lastIndex: Int, totalCount: Int) -> Boolean,
    toReleaseReview: (Product, Int) -> Unit,
) {
    RefreshLayout(
        isRefreshing = isRefreshing,
        loadMoreState = loadMoreState,
        onRefresh = onRefresh,
        onLoadMore = onLoadMore,
        shouldTriggerLoadMore = shouldTriggerLoadMore,
        content = {
            items(orderList.size) { index ->
                val product = orderList[index]
                CenterViewItem(product, selectedTabIndex, toReleaseReview)
            }
        })

}

/**
 * 列表item
 *
 * @param toReleaseReview 临时跳转跳转到发布审核界面
 */
@Composable
fun CenterViewItem(
    product: Product,
    selectedTabIndex: Int,
    toReleaseReview: (Product, Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(7.dp))
            .clickable {
                toReleaseReview.invoke(product, selectedTabIndex)
            }
            .padding(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NetWorkImage(
            product.imgUrl.split(",")[0],
            size = 67.dp,
            cornerShape = RoundedCornerShape(7.dp)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "¥${product.price}",
                fontSize = 15.sp,
                color = Color(0xFFFF432F),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = product.goodName,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selectedTabIndex == 0) {
            Text(
                if (product.status == 0)
                    "审核中"
                else
                    "已发布",
                fontSize = 15.sp,
                color = if (product.status == 0)
                    Color(0xFFFF432F)
                else
                    Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


/**
 * 处理页面状态变化的副作用
 *
 * @param pageState 分页器状态，控制标签页的滑动
 * @param selectedTabIndex 当前选中的标签索引
 * @param isAnimatingTabChange 是否正在执行标签切换动画
 * @param onTabByPageChanged 通过页面滑动切换标签时的回调，参数为新的标签索引
 * @param onAnimationCompleted 标签切换动画完成时的回调
 */
@Composable
private fun HandlePageStateChanges(
    pageState: PagerState,
    selectedTabIndex: Int,
    isAnimatingTabChange: Boolean,
    onTabByPageChanged: (Int) -> Unit,
    onAnimationCompleted: () -> Unit
) {
    // 当标签选择变化时，自动滚动到相应页面
    LaunchedEffect(selectedTabIndex, isAnimatingTabChange) {
        if (isAnimatingTabChange && pageState.currentPage != selectedTabIndex) {
            pageState.animateScrollToPage(selectedTabIndex)
        }
    }

    // 监听分页器当前页面变化
    LaunchedEffect(pageState.currentPage) {
        // 当页面已经切换到新页面，立即更新导航状态
        if (!isAnimatingTabChange) {
            onTabByPageChanged(pageState.currentPage)
        }
    }

    // 监听滑动动画完成
    LaunchedEffect(pageState.isScrollInProgress) {
        if (!pageState.isScrollInProgress && isAnimatingTabChange) {
            // 当页面滑动动画结束，通知完成
            onAnimationCompleted()
        }
    }
}


/**
 * 个人中心标签页状态
 *
 * 用于封装每个标签页的状态数据和回调
 *
 * @param uiState UI网络状态
 * @param orderList 订单列表
 * @param isRefreshing 是否正在刷新
 * @param loadMoreState 加载更多状态
 * @param onRetry 重试回调
 * @param onRefresh 刷新回调
 * @param onLoadMore 加载更多回调
 * @param shouldTriggerLoadMore 是否应触发加载更多的判断函数
 * @author Joker.X
 */
data class OrderTabState(
    val uiState: BaseNetWorkListUiState,
    val orderList: List<Product>,
    val isRefreshing: Boolean,
    val loadMoreState: BaseLoadMoreState,
    val onRetry: () -> Unit,
    val onRefresh: () -> Unit,
    val onLoadMore: () -> Unit,
    val shouldTriggerLoadMore: (lastIndex: Int, totalCount: Int) -> Boolean
)

enum class PersonalCenterDestination(
    val titleTextId: String,
) {
    TAB1(titleTextId = "个人发布"),
    TAB2(titleTextId = "已购商品")
}

/**
 * tab标签预览
 */
@Preview(showBackground = true)
@Composable
fun TopNavigationBarPreview() {
    SecondhandTheme {
        TopNavigationBar(tabs = PersonalCenterDestination.entries)
    }
}

/**
 * 个人中心列表界面预览
 */
@Preview(showBackground = true)
@Composable
fun PersonalCenterPreview() {
    SecondhandTheme {
        PersonalCenter()
    }
}