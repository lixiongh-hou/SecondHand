package com.second.hand.util.network.loading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.second.hand.ui.theme.SecondhandTheme

/**
 * 页面加载中
 *
 * @param modifier 可选修饰符
 */
@Composable
fun PageLoading(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(13.dp))
        Text(text = "加载中...", style = MaterialTheme.typography.titleLarge)
    }
}

/**
 * 页面加载中状态预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
fun EmptyNetworkPreview() {
    SecondhandTheme {
        PageLoading()
    }
}

