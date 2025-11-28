package com.second.hand.util.network.empty

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable

/**
 * 页面状态视图
 *
 * @param modifier 修饰符
 * @param message 消息文本
 * @param subtitle 副标题文本
 * @param retryButtonText 重试按钮文本资源ID
 * @param icon 图标
 * @param onRetryClick 重试点击回调
 */
@Composable
fun Empty(
    modifier: Modifier = Modifier,
    message: String = "加载失败",
    subtitle: String? = null,
    retryButtonText: String = "重新加载",
    icon: Int = R.drawable.ic_empty_error,
    onRetryClick: (() -> Unit)? = null
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        ImageDrawable(
            modifier = Modifier.size(120.dp),
            id = icon,
        )

        Spacer(modifier = Modifier.height(13.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium
        )

        subtitle?.let {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF8D8D8D)
            )
        }

        // 如果没有传递重试方法，则不显示重试按钮
        if (onRetryClick != null) {
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedButton(
                onClick = onRetryClick,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .padding(horizontal = 50.dp)
                    .widthIn(200.dp)
            ) {
                Text(
                    text = retryButtonText
                )
            }
        }
    }
}

/**
 * 页面状态视图预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
private fun EmptyPreview() {
    SecondhandTheme {
        Empty()
    }
}