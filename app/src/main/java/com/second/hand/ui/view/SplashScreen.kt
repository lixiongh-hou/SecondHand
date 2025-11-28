package com.second.hand.ui.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.ui.model.SplashViewModel
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.Count
import com.second.hand.util.ImageDrawable
import com.second.hand.util.LocalStore

/**
 * 启动页
 *
 * @param isPrivacyPolicy 是否查看隐私政策
 * @param toMain 跳转主页回调
 * @param toExit 退出整个应用
 */
@Composable
fun SplashScreen(
    isPrivacyPolicy: Boolean = LocalStore.getBooleanSync(Count.IS_PRIVACY_POLICY),
    toMain: () -> Unit = {},
    toExit: () -> Unit = {},
    viewModel: SplashViewModel = viewModel()
) {
    //是否开启进度条
    val isStart = remember { mutableStateOf(isPrivacyPolicy) }
    //是否显示隐私政策对话框
    val openDialog = remember { mutableStateOf(!isPrivacyPolicy) }

    LaunchedEffect(Unit) {
        viewModel.toLogin()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundImage()
        ProgressBar(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 53.dp, start = 21.dp, end = 21.dp)
                .align(Alignment.BottomCenter),
            isStart = isStart.value,
            onFinished = toMain
        )

        PrivacyPolicy(openDialog, onConfirm = {
            isStart.value = true
            LocalStore.putBoolean(Count.IS_PRIVACY_POLICY, true)
        }, onCancel = toExit)
    }

}

/**
 * 启动开屏背景图片
 */
@Composable
private fun BackgroundImage() {
    Box(modifier = Modifier.fillMaxSize()) {
        ImageDrawable(
            modifier = Modifier.fillMaxSize(),
            id = R.drawable.welcome,
            contentScale = ContentScale.FillBounds
        )
    }

}

/**
 * 启动开屏进度条
 *
 * @param isStart 是否开启进度条
 * @param onFinished 动画完成回掉
 */
@Composable
private fun ProgressBar(
    modifier: Modifier = Modifier,
    isStart: Boolean = false,
    onFinished: () -> Unit = {}
) {
    //当前进度
    val progress = remember { Animatable(0f) }

    LaunchedEffect(isStart) {
        if (isStart) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(3000, easing = LinearEasing)
            )
            //动画完成时触发
            onFinished()
        }

    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("加载中...", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress.value },
            modifier = Modifier
                .fillMaxWidth()
                .height(17.dp)
                .background(color = Color(0x6BFFFFFF), shape = CircleShape),
            gapSize = 0.dp,
            color = Color.White,
            trackColor = Color.Transparent,
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {}
        )
    }
}

/**
 * 隐私政策对话框
 */
@Composable
private fun PrivacyPolicy(
    openDialog: MutableState<Boolean>,
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {},
) {
    if (openDialog.value) {
        Dialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(
                        width = 286.67.dp,
                        height = 366.67.dp
                    )
                ) {
                    ImageDrawable(id = R.drawable.ic_privacy_policy_bg)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(98.dp))
                        Text(
                            "标题标题标题",
                            fontSize = 16.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(5.dp))

                        LazyColumn(
                            modifier = Modifier
                                .padding(horizontal = 27.dp)
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            item {
                                Text(
                                    text = "内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容内容",
                                    fontSize = 13.sp,
                                    color = Color(0xFF777777),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(80.dp))
                    }
                    ImageDrawable(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                        id = R.drawable.ic_privacy_policy_mask
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(start = 27.dp, end = 27.dp, bottom = 20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val annotatedString = buildAnnotatedString {
                            append("查看完整版")
                            withStyle(style = SpanStyle(color = Color(0xFFFF432F))) {
                                append("《用户协议》")
                            }
                            append("及")
                            withStyle(style = SpanStyle(color = Color(0xFFFF432F))) {
                                append("《隐私政策》")
                            }
                        }
                        Text(annotatedString, fontSize = 11.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(7.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(41.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(color = Color(0xFFEFEFEF), shape = CircleShape)
                                    .clickable {
                                        onCancel.invoke()
                                        openDialog.value = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "不同意",
                                    fontSize = 16.sp,
                                    color = Color(0xFF777777),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .padding(start = 17.dp)
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(color = Color(0xFFFF432F), shape = CircleShape)
                                    .clickable {
                                        onConfirm.invoke()
                                        openDialog.value = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "同意并继续",
                                    fontSize = 16.sp,
                                    color = Color(0xFFFFFFFF),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                }
            }
        }
    }

}


/**
 * 启动页浅色主题预览
 *
 */
@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    SecondhandTheme(darkTheme = false) {
        SplashScreen(isPrivacyPolicy = true)
    }
}

/**
 * 启动开屏背景图浅色主题预览
 *
 */
@Preview(showBackground = true)
@Composable
private fun BackgroundImagePreview() {
    SecondhandTheme(darkTheme = true) {
        BackgroundImage()
    }
}

/**
 * 启动开屏进度条浅色主题预览
 *
 */
@Preview(showBackground = true)
@Composable
private fun ProgressBarPreview() {
    SecondhandTheme(darkTheme = false) {
        Box(modifier = Modifier.background(color = Color.Black)) {
            ProgressBar()
        }
    }
}

/**
 * 隐私政策对话框浅色主题预览
 *
 */
@Preview(showBackground = true)
@Composable
private fun PrivacyPolicyPreview() {
    SecondhandTheme(darkTheme = true) {
        PrivacyPolicy(openDialog = mutableStateOf(true))
    }
}



