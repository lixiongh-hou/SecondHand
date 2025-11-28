package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.routes.HomeRoutes
import com.second.hand.ui.dialog.DeleteDialog
import com.second.hand.ui.model.SearchViewModel
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable
import com.second.hand.util.SimpleInputField
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.empty.Empty
import com.second.hand.util.network.view.BaseNetWorkView

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = viewModel()
) {
    // UI状态
    val uiState by viewModel.uiState.collectAsState()
    val loadingVisible by viewModel.deleteVisible.collectAsState()
    SearchView(
        deleteVisible = loadingVisible,
        uiState = uiState,
        onBackClick = viewModel::navigateBack,
        onDelete = viewModel::showDelete,
        onRetry = viewModel::retryRequest,
        deleteDismiss = viewModel::hideDelete,
        onClearHistory = viewModel::clearHistory,
        onSearchHistoryClick = {
            viewModel.toPage(HomeRoutes.SearchResultsScreen(it))
        },
        onSearch = {
            viewModel.toPage(HomeRoutes.SearchResultsScreen(it))
        },
    )
}

/**
 * @param deleteVisible 删除弹窗状态
 * @param onBackClick 返回上一页回调
 * @param onDelete 删除历史记录回调
 * @param uiState UI状态
 * @param onRetry 重试请求回调
 * @param onSearch 搜索按钮点击回调
 * @param onSearchHistoryClick 搜索历史点击回调
 * @param deleteDismiss 删除弹窗关闭回调
 * @param onClearHistory 删除弹窗确定回调
 */
@Composable
private fun SearchView(
    deleteVisible: Boolean = false,
    uiState: BaseNetWorkUiState<List<String>> = BaseNetWorkUiState.Loading,
    onBackClick: () -> Unit = {},
    onDelete: () -> Unit = {},
    onRetry: () -> Unit = {},
    deleteDismiss: () -> Unit = {},
    onClearHistory: () -> Unit = {},
    onSearch: (String) -> Unit = {},
    onSearchHistoryClick: (String) -> Unit = {},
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
                    modifier = Modifier.padding(paddingValues),
                    onSearch = onSearch,
                    onBackClick = onBackClick
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(13.dp))
                    Text(text = "搜索历史", fontSize = 16.sp, color = Color.Black)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onDelete) {
                        ImageDrawable(id = R.drawable.ic_search_delete)
                    }
                }
                SearchContent(
                    uiState = uiState,
                    onRetry = onRetry,
                    onSearchHistoryClick = onSearchHistoryClick
                )
            }


            if (deleteVisible) {
                DeleteDialog(
                    initialText = "确定要删除搜索历史吗？",
                    onDismiss = deleteDismiss,
                    onConfirm = onClearHistory
                )
            }
        }
    }
}

/**
 * 顶部搜索栏
 * @param onSearch 搜索按钮点击回调
 * @param onBackClick 返回上一页回调
 *
 * 搜索结果页有用到
 * @sample com.second.hand.ui.view.SearchResultsView
 */
@Composable
fun TopSearchBar(
    modifier: Modifier = Modifier,
    initialSearchText: String = "",
    onSearch: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    var searchText by rememberSaveable { mutableStateOf(initialSearchText) }
    val focusManager = LocalFocusManager.current
    val performSearch = {
        onSearch(searchText)
        focusManager.clearFocus()
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onBackClick) {
            ImageDrawable(id = R.drawable.ic_left)
        }
        Row(
            modifier = Modifier
                .padding(end = 13.dp)
                .weight(1f)
                .height(40.dp)
                .border(width = 1.33.dp, color = Color(0xFF333333), shape = CircleShape)
                .background(color = Color.White, shape = CircleShape)
                .padding(start = 13.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImageDrawable(id = R.drawable.ic_home_top_search)
            SimpleInputField(
                modifier = Modifier
                    .padding(horizontal = 7.dp)
                    .weight(1f)
                    .fillMaxHeight(),
                value = searchText,
                onValueChange = { searchText = it },
                textSize = 13.sp,
                hint = "搜索宝贝",
                hintColor = Color(0xFFAAAAAA),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { performSearch() }
                ),
            )
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(30.dp)
                    .background(color = Color(0xFFFF432F), shape = CircleShape)
                    .clickable {
                        performSearch()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "搜索", fontSize = 13.sp, color = Color.White)
            }
        }
    }
}

/**
 * 搜索历史
 *
 * @param uiState UI状态
 * @param onRetry 重试请求回调
 * @param onSearchHistoryClick 搜索历史点击回调
 */
@Composable
private fun SearchContent(
    uiState: BaseNetWorkUiState<List<String>> = BaseNetWorkUiState.Loading,
    onRetry: () -> Unit = {},
    onSearchHistoryClick: (String) -> Unit = {},
) {
    BaseNetWorkView(
        padding = PaddingValues(horizontal = 13.dp, vertical = 10.dp),
        uiState = uiState,
        onRetry = onRetry,
        customEmpty = {
            Empty(
                message = "这里什么都没，去搜索吧～", icon = R.drawable.ic_search_empty1
            )
        }
    ) { searchHistoryList ->
        // 搜索历史标签
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            searchHistoryList.forEach { searchHistory ->
                SearchHistoryTag(
                    text = searchHistory,
                    onClick = { onSearchHistoryClick(searchHistory) }
                )
            }
        }
    }
}

/**
 * 搜索历史标签
 *
 * @param text 标签文本
 * @param onClick 点击回调
 * @author Joker.X
 */
@Composable
private fun SearchHistoryTag(
    text: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color = Color(0xFFFBADA4))
            .clickable { onClick() }
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            color = Color.White,
            modifier = Modifier.padding(
                horizontal = 13.dp,
                vertical = 5.dp
            )
        )
    }
}

/**
 * 搜索页预览
 */
@Preview(showBackground = true)
@Composable
private fun SearchPreview() {
    SecondhandTheme {
        SearchView(
            uiState = BaseNetWorkUiState.Success(listOf("李", "李雄", "李雄厚"))
        )
    }
}