package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.entity.Product
import com.second.hand.routes.HomeRoutes
import com.second.hand.ui.dialog.LoadingDialog
import com.second.hand.ui.dialog.LoginDialog
import com.second.hand.ui.model.HomeViewModel
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable
import com.second.hand.util.NetWorkImage
import com.second.hand.util.RefreshLayout
import com.second.hand.util.TextOneLine
import com.second.hand.util.network.BaseLoadMoreState
import com.second.hand.util.network.BaseNetWorkListUiState
import com.second.hand.util.network.empty.Empty
import com.second.hand.util.network.view.BaseNetWorkListView
import kotlinx.coroutines.launch

/**
 * 首页
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    // 网络请求UI状态
    val uiState by viewModel.uiState.collectAsState()
    // 列表数据
    val listData by viewModel.listData.collectAsState()
    // 是否正在刷新
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    // 加载更多状态
    val loadMoreState by viewModel.loadMoreState.collectAsState()

    val phone by viewModel.phoneLogin.collectAsState()
    val code by viewModel.codeLogin.collectAsState()
    val visibleLogin by viewModel.visibleLogin.collectAsState()

    //加载弹窗状态
    val visibleLoading by viewModel.visibleLoading.collectAsState()
    val uiLoadingState by viewModel.uiLoadingState.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState, drawerContent = {
            DrawerSheet()
        }) {
        Scaffold(
            // 排除底部导航栏边距
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets.exclude(WindowInsets.navigationBars),
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color(0xFFF7F7F7))
            ) {
                Column {
                    HomeScreenTop(paddingValues = paddingValues, onDrawerScreen = {
                        scope.launch {
                            if (drawerState.isClosed) {
                                drawerState.open()
                            } else {
                                drawerState.close()
                            }
                        }
                    }, toReleaseProduct = {
                        viewModel.toPage(HomeRoutes.ReleaseProductScreen, isLoginRequired = true)
                    }, toSearch = {
                        viewModel.toPage(route = HomeRoutes.SearchScreen)
                    })
                    Spacer(modifier = Modifier.height(10.dp))
                    HomeScreenBottom(
                        uiState = uiState,
                        listData = listData,
                        isRefreshing = isRefreshing,
                        loadMoreState = loadMoreState,
                        onRefresh = viewModel::onRefresh,
                        onLoadMore = viewModel::onLoadMore,
                        shouldTriggerLoadMore = viewModel::shouldTriggerLoadMore,
                        onRetry = viewModel::retryRequest,
                        toProductDetails = {
                            viewModel.toPage(
                                HomeRoutes.ProductDetailsScreen(it, 2),
                                isLoginRequired = true
                            )
                        }
                    )
                }

                //登陆弹窗
                LoginDialog(
                    visible = visibleLogin,
                    onDismiss = viewModel::hideLogin,
                    phone = phone,
                    onPhoneChange = viewModel::updatePhone,
                    code = code,
                    onCodeChange = viewModel::updateCode,
                    onSendCode = viewModel::sendCode,
                    onLogin = viewModel::login
                )

                //登陆状态弹窗
                if (visibleLoading) {
                    LoadingDialog(
                        uiState = uiLoadingState,
                        onDismiss = viewModel::hideLoadingModal
                    )
                }
            }

        }
    }

}

/**
 * 顶部布局
 * @param paddingValues 内边距
 * @param onDrawerScreen 抽屉状态回调
 * @param toReleaseProduct 跳转到发布审核页
 * @param toSearch 跳转到搜索页
 */
@Composable
private fun HomeScreenTop(
    paddingValues: PaddingValues = PaddingValues(),
    onDrawerScreen: () -> Unit = {},
    toReleaseProduct: () -> Unit = {},
    toSearch: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
    ) {
        ImageDrawable(
            modifier = Modifier.fillMaxWidth(),
            id = R.drawable.ic_home_top_bg,
            contentScale = ContentScale.FillWidth
        )
        Column(
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 13.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageDrawable(modifier = Modifier.clickable {
                    onDrawerScreen.invoke()
                }, id = R.drawable.ic_home_top_setting)
                Spacer(modifier = Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(
                            color = Color(0xFFFFFFFF), shape = CircleShape
                        )
                        .border(
                            width = 1.33.dp, color = Color(0xFF333333), shape = CircleShape
                        )
                        .padding(start = 13.dp, end = 5.dp)
                        .clickable {
                            toSearch.invoke()
                        }, verticalAlignment = Alignment.CenterVertically

                ) {
                    ImageDrawable(id = R.drawable.ic_home_top_search)
                    Text(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .weight(1f),
                        text = "搜索宝贝",
                        fontSize = 13.sp,
                        color = Color(0xFFAAAAAA)
                    )
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(30.dp)
                            .background(color = Color(0xFFFF432F), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "搜索", fontSize = 13.sp, color = Color.White)
                    }

                }
            }
            Spacer(modifier = Modifier.height(13.dp))
            ImageDrawable(modifier = Modifier.clickable {
                toReleaseProduct.invoke()
            }, id = R.drawable.ic_home_top)

        }
    }
}

/**
 * 底部布局
 *
 * @param toProductDetails 导航到商品详情页
 */
@Composable
private fun HomeScreenBottom(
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
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .padding(horizontal = 13.dp, vertical = 10.dp)
    ) {
        Text("宝贝列表", fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        BaseNetWorkListView(
            uiState = uiState, onRetry = onRetry, customEmpty = {
                Empty(
                    message = "暂无上架商品～", icon = R.drawable.ic_home_empty_data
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
                        HomeScreenItem(product = it, toProductDetails = toProductDetails)
                    }
                })
        }
    }
}

/**
 * 列表item
 *
 * @param toProductDetails 导航到商品详情页
 *
 * 搜索页有用到
 * @sample com.second.hand.ui.view.SearchResultsView
 */
@Composable
fun HomeScreenItem(
    product: Product,
    toProductDetails: (Int) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(5.dp))
            .border(width = 0.33.dp, color = Color(0xFFFF432F), shape = RoundedCornerShape(5.dp))
            .clickable {
                toProductDetails.invoke(product.id)
            }
    ) {
        //加载网络图片
        NetWorkImage(
            model = product.imgUrl.split(",")[0],
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(topEnd = 5.dp, topStart = 5.dp))
        )
        Column(modifier = Modifier.padding(7.dp)) {
            TextOneLine(
                text = product.goodDesc, fontSize = 13.sp, color = Color.Black, lineHeight = 13.sp
            )
            Text(
                text = product.sellerCity,
                fontSize = 11.sp,
                color = Color(0xFFACA8A7),
                lineHeight = 11.sp
            )
            Text(text = buildAnnotatedString {
                append("¥")
                withStyle(style = SpanStyle(fontSize = 20.sp)) {
                    append(product.price)
                }
            }, fontSize = 13.sp, color = Color(0xFFFF2929), fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
            ) {
                NetWorkImage(
                    model = product.uinfo?.avatar,
                    size = 20.dp,
                    cornerShape = CircleShape,
                )
                Spacer(modifier = Modifier.width(3.dp))
                TextOneLine(
                    text = product.uinfo?.name ?: "未知",
                    fontSize = 13.sp,
                    color = Color(0xFFAAAAAA),
                )
            }
        }
    }
}

/**
 * 抽屉布局
 */
@Composable
private fun DrawerSheet() {
    DismissibleDrawerSheet(
        modifier = Modifier
            .width(250.dp)
            .background(color = Color.White)
            .padding(horizontal = 15.dp),
        drawerContainerColor = Color.White,
        drawerTonalElevation = 2.dp
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(
                modifier = Modifier
                    .size(67.dp)
                    .clip(shape = CircleShape), id = R.mipmap.icon
            )
            Spacer(modifier = Modifier.width(7.dp))
            Column {
                Text(
                    text = "立即登录",
                    fontSize = 20.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "ID：111111111111",
                    fontSize = 16.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(id = R.drawable.ic_mine1)
            Spacer(modifier = Modifier.width(7.dp))
            Text(text = "用户协议")
            Spacer(modifier = Modifier.weight(1f))
            ImageDrawable(id = R.drawable.ic_mine_back)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(id = R.drawable.ic_mine2)
            Spacer(modifier = Modifier.width(7.dp))
            Text(text = "关于我们")
            Spacer(modifier = Modifier.weight(1f))
            ImageDrawable(id = R.drawable.ic_mine_back)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(id = R.drawable.ic_mine3)
            Spacer(modifier = Modifier.width(7.dp))
            Text(text = "隐私政策")
            Spacer(modifier = Modifier.weight(1f))
            ImageDrawable(id = R.drawable.ic_mine_back)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(id = R.drawable.ic_mine4)
            Spacer(modifier = Modifier.width(7.dp))
            Text(text = "意见反馈")
            Spacer(modifier = Modifier.weight(1f))
            ImageDrawable(id = R.drawable.ic_mine_back)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(id = R.drawable.ic_mine5)
            Spacer(modifier = Modifier.width(7.dp))
            Text(text = "设置")
            Spacer(modifier = Modifier.weight(1f))
            ImageDrawable(id = R.drawable.ic_mine_back)
        }
    }
}

/**
 * 首页顶部预览
 *
 */
@Preview(showBackground = true)
@Composable
private fun HomeScreenTopPreview() {
    SecondhandTheme {
        HomeScreenTop()
    }
}

/**
 * 首页底部部预览
 *
 */
@Preview(showBackground = true)
@Composable
private fun HomeScreenBottomPreview() {
    SecondhandTheme {
        HomeScreenBottom(
            uiState = BaseNetWorkListUiState.Empty
        )
    }
}

/**
 * 首页抽屉预览
 */
@Preview(showBackground = true)
@Composable
private fun DrawerSheetPreview() {
    SecondhandTheme {
        DrawerSheet()
    }
}



