package com.second.hand.util

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme


@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    titleText: String? = null,
    titleTextColor: Color = Color.Black,
    topBarColor: Color = Color.White,
    backgroundColor: Color = Color(0XFFF9F9F9),
    @DrawableRes rightIcon: Int? = null,
    onBackClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Scaffold(
        modifier = modifier,
        content = { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
            ) {
                TitleBar(
                    modifier = Modifier
                        .background(color = topBarColor)
                        .padding(top = paddingValues.calculateTopPadding()),
                    titleText = titleText,
                    titleTextColor = titleTextColor,
                    rightIcon = rightIcon,
                    onBackClick = onBackClick,
                    onRightClick = onRightClick
                )
                content()
            }
        }
    )
}

@Composable
fun TitleBar(
    modifier: Modifier = Modifier,
    titleText: String? = null,
    titleTextColor: Color = Color.Black,
    onBackClick: () -> Unit = {},
    @DrawableRes rightIcon: Int? = null,
    onRightClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        IconButton(onBackClick) {
            ImageDrawable(id = R.drawable.ic_left)
        }
        titleText?.let {
            Text(
                modifier = Modifier.align(Alignment.Center),
                text = it,
                fontSize = 16.sp,
                color = titleTextColor,
                fontWeight = FontWeight.Bold
            )
        }

        rightIcon?.let {
            IconButton(
                modifier = Modifier.align(Alignment.CenterEnd),
                onClick = onRightClick
            ) {
                ImageDrawable(id = it)
            }
        }
    }
}


/**
 * 通用标题栏预览
 */
@Preview(showBackground = true)
@Composable
private fun TitleBarPreview() {
    SecondhandTheme {
        TitleBar(
            titleText = "标题",
            rightIcon = R.drawable.ic_product_details_delete
        )
    }
}