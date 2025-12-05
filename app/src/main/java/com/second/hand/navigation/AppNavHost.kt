package com.second.hand.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.second.hand.routes.HomeRoutes
import com.second.hand.routes.LaunchRoutes
import com.second.hand.routes.MainRoutes
import com.second.hand.ui.view.MainScreen
import com.second.hand.ui.view.ProductDetailsScreen
import com.second.hand.ui.view.ProductTradingScreen
import com.second.hand.ui.view.ProductTradingSuccessScreen
import com.second.hand.ui.view.ReleaseProductScreen
import com.second.hand.ui.view.ReleaseReviewScreen
import com.second.hand.ui.view.SearchResultsScreen
import com.second.hand.ui.view.SearchScreen
import com.second.hand.ui.view.SplashScreen
import com.second.hand.util.LocalResultStore
import com.second.hand.util.rememberResultStore
import kotlinx.coroutines.flow.collectLatest

/**
 * @param toExit 退出整个应用
 */
@PreviewScreenSizes
@Composable
fun AppNavHost(toExit: () -> Unit = {}) {
    val resultStore = rememberResultStore()
    CompositionLocalProvider(LocalResultStore.provides(resultStore)) {
        val backStack = rememberNavBackStack(LaunchRoutes.SplashScreen)
        // 监听导航事件
        LaunchedEffect(backStack) {
            AppNavigator.navigationEvents.collectLatest { event ->
                backStack.handleNavigationEvent(event)
            }
        }
        NavDisplay(
            backStack = backStack,
            onBack = { if (backStack[backStack.size - 1] == MainRoutes.MainScreen) toExit.invoke() else backStack.removeLastOrNull() },
            entryDecorators = listOf(
                /**
                 * 保持页面内 rememberSaveable 状态
                 * 返回页面时 Compose 状态也会恢复
                 */
                rememberSaveableStateHolderNavEntryDecorator(),
                /**
                 * 给每个页面条目提供独立 ViewModelStore
                 * 页面退出时 ViewModel 自动销毁
                 */
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                /**
                 * 启动页
                 */
                entry<LaunchRoutes.SplashScreen> {
                    SplashScreen(toMain = {
                        //跳转主页
                        backStack.add(MainRoutes.MainScreen)
                    }, toExit = toExit)
                }
                /**
                 * 主页
                 */
                entry<MainRoutes.MainScreen> {
                    MainScreen()
                }
                /**
                 * 商品发布页
                 */
                entry<HomeRoutes.ReleaseProductScreen> {
                    ReleaseProductScreen()
                }
                /**
                 * 商品审核页
                 */
                entry<HomeRoutes.ReleaseReviewScreen> {
                    ReleaseReviewScreen(it.id)
                }
                /**
                 * 搜索页
                 */
                entry<HomeRoutes.SearchScreen> {
                    SearchScreen()
                }
                /**
                 * 搜索结果页
                 */
                entry<HomeRoutes.SearchResultsScreen> {
                    SearchResultsScreen(it.keyword)
                }
                /**
                 * 商品详情页
                 */
                entry<HomeRoutes.ProductDetailsScreen> {
                    ProductDetailsScreen(it.id, it.type)
                }
                /**
                 * 商品交易页
                 */
                entry<HomeRoutes.ProductTradingScreen> {
                    ProductTradingScreen(it.product)
                }
                /**
                 * 商品交易成功页
                 */
                entry<HomeRoutes.ProductTradingSuccessScreen> {
                    ProductTradingSuccessScreen(
                        it.price,
                        it.buyContactWx,
                        it.cityInfo
                    )
                }
            },
            transitionSpec = {
                // Slide in from right when navigating forward
                slideInHorizontally(
                    initialOffsetX = { it }, animationSpec = tween(700)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it }, animationSpec = tween(700)
                )
            },
            popTransitionSpec = {
                // Slide in from left when navigating back
                slideInHorizontally(
                    initialOffsetX = { -it }, animationSpec = tween(1000)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it }, animationSpec = tween(1000)
                )
            },
        )
    }

}