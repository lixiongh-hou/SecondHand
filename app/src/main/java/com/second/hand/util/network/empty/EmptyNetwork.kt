package com.second.hand.util.network.empty

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme

/**
 * 网络连接失败状态视图
 *
 * @param modifier 修饰符
 * @param onRetryClick 重试点击回调
 * @author Joker.X
 */
@Composable
fun EmptyNetwork(
    modifier: Modifier = Modifier,
    onRetryClick: (() -> Unit)? = null
) {
    Empty(
        modifier = modifier,
        message = "网络连接失败",
        subtitle = "清检查网络后重试",
        icon = R.drawable.ic_empty_network,
        retryButtonText = "重新加载",
        onRetryClick = onRetryClick
    )
}

/**
 * 网络连接失败状态预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
 private fun EmptyNetworkPreview() {
    SecondhandTheme() {
        Empty(
            message = "网络连接失败",
            icon = R.drawable.ic_empty_network,
            retryButtonText = "重新加载"
        )
    }
}