package com.second.hand.util.network.empty

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme

/**
 * 暂无数据状态视图
 *
 * @param modifier 修饰符
 * @param onRetryClick 重试点击回调
 */
@Composable
fun EmptyData(
    modifier: Modifier = Modifier,
    onRetryClick: (() -> Unit)? = null
) {
    Empty(
        modifier = modifier,
        message = "暂无数据",
        subtitle = "暂时没有相关内容",
        icon = R.drawable.ic_empty_data,
        retryButtonText = "重新加载",
        onRetryClick = onRetryClick
    )
}

/**
 * 暂无数据状态预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
 private fun EmptyDataPreview() {
    SecondhandTheme() {
        Empty(
            message = "暂无数据",
            icon = R.drawable.ic_empty_data,
            retryButtonText = "重新加载",
        )
    }
}