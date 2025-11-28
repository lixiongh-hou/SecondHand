package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.second.hand.R
import com.second.hand.navigation.TopLevelDestination
import com.second.hand.ui.model.MainViewModel
import com.second.hand.util.ImageDrawable
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    // 当前导航目的地
    val currentDestination by viewModel.currentDestination.collectAsState()
    // 当前页面索引
    val currentPageIndex by viewModel.currentPageIndex.collectAsState()

    Main(
        currentDestination = currentDestination,
        currentPageIndex = currentPageIndex,
        onPageChanged = viewModel::updatePageIndex,
        onNavigationItemSelected = viewModel::updateDestination
    )
}

/**
 * @param currentDestination 当前目的地
 * @param currentPageIndex 当前页码
 * @param onPageChanged 页面切换回调
 * @param currentDestination 当前目的地
 */
@Composable
private fun Main(
    currentDestination: NavKey = TopLevelDestination.HOME.route,
    currentPageIndex: Int = 0,
    onPageChanged: (Int) -> Unit = {},
    onNavigationItemSelected: (Int) -> Unit = {}
) {
    // 协程作用域
    val scope = rememberCoroutineScope()

    // 创建分页器状态
    val pageState = rememberPagerState(
        initialPage = currentPageIndex
    ) {
        TopLevelDestination.entries.size
    }

    // 监听分页器当前页面变化
    LaunchedEffect(pageState.currentPage) {
        onPageChanged(pageState.currentPage)
    }

    Scaffold(
        // 排除顶部导航栏边距
        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.statusBars),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                MainScreenContentView(
                    pageState = pageState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                BottomNavigationBar(
                    destinations = TopLevelDestination.entries,
                    onNavigateToDestination = { index ->
                        // 通知选择了新的导航项
                        onNavigationItemSelected(index)
                        scope.launch {
                            pageState.scrollToPage(index)
                        }
                    },
                    currentDestination = currentDestination,
                    modifier = Modifier.height(67.dp)
                )
            }
            ImageDrawable(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 23.dp)
                    .clickable {
                        onNavigationItemSelected(4)
                        scope.launch {
                            pageState.scrollToPage(4)
                        }
                    },
                id = R.drawable.ic_start
            )
        }


    }
}

/**
 * 主界面内容视图
 *
 * @param pageState 分页器状态
 *
 */
@Composable
private fun MainScreenContentView(
    pageState: PagerState,
    modifier: Modifier = Modifier
) {
    HorizontalPager(
        state = pageState,
        modifier = modifier,
        userScrollEnabled = false
    ) { page: Int ->
        when (page) {
            0 -> HomeScreen()
            1 -> ExpressScreen()
            2 -> ConsultingScreen()
            3 -> MineScreen()
            4 -> PersonalCenterScreen()
        }
    }
}

/**
 * 底部导航栏
 * @param destinations 导航目的地集合
 * @param onNavigateToDestination 导航到指定目的地回调
 * @param currentDestination 当前目的地
 */
@Composable
private fun BottomNavigationBar(
    destinations: List<TopLevelDestination>,
    onNavigateToDestination: (Int) -> Unit,
    currentDestination: NavKey,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.White)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.33.dp)
                .background(color = Color(0x40868686))
        )
        Row {
            (0..4).forEach { index ->
                if (transformation(index = index) == -1) {
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    val destination = destinations[transformation(index = index)]
                    val selected = destination.route == currentDestination
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        tryAwaitRelease()
                                    },
                                    onTap = {
                                        onNavigateToDestination(transformation(index = index))
                                    }
                                )
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        ImageDrawable(id = if (selected) destination.selectResId else destination.unSelectResId)

                        Text(
                            text = destination.titleTextId,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) Color(0xFF333333) else Color(0xFFACA8A7)
                        )
                    }
                }

            }
        }
    }
}

private fun transformation(index: Int): Int {
    return when (index) {
        0 -> 0
        1 -> 1
        3 -> 2
        4 -> 3
        else -> -1
    }
}