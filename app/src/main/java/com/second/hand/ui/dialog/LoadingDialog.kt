package com.second.hand.ui.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.loading.PageLoading

/**
 * 加载弹窗
 */
@Composable
fun <T> LoadingDialog(
    uiState: BaseNetWorkUiState<T> = BaseNetWorkUiState.Loading,
    onDismiss: () -> Unit,
    successText: String = "加载成功～",
    errorText: String = "加载失败！",
) {
    Dialog(
        onDismissRequest = onDismiss, properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color = Color.White),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = uiState, transitionSpec = {
                    // 定义进入和退出动画
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(
                        animationSpec = tween(
                            300
                        )
                    )
                }, label = "LoadingDialogAnimation"
            ) { state ->
                when (state) {
                    is BaseNetWorkUiState.Loading -> {
                        PageLoading()
                    }

                    is BaseNetWorkUiState.Error -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ImageDrawable(id = R.drawable.ic_loading_error)
                            Spacer(modifier = Modifier.height(13.dp))

                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                    }

                    is BaseNetWorkUiState.Success -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ImageDrawable(id = R.drawable.ic_loading_success)
                            Spacer(modifier = Modifier.height(13.dp))
                            Text(
                                text = successText,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }

            }
        }
    }

}

/**
 * 加载成功弹窗 预览
 */
@Preview(showBackground = true)
@Composable
private fun LoadingDialogSuccessPreview() {
    SecondhandTheme {
        LoadingDialog(uiState = BaseNetWorkUiState.Success(""), onDismiss = {})
    }
}

/**
 * 加载失败弹窗预览
 */
@Preview(showBackground = true)
@Composable
private fun LoadingDialogErrorPreview() {
    SecondhandTheme {
        LoadingDialog(uiState = BaseNetWorkUiState.Error(null, null), onDismiss = {})
    }
}

/**
 * 加载中弹窗预览
 */
@Preview(showBackground = true)
@Composable
private fun LoadingDialogPreview() {
    SecondhandTheme {
        LoadingDialog<String>(onDismiss = {})
    }
}