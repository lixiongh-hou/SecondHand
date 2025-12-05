package com.second.hand.ui.view

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.ui.model.ProductTradingSuccessViewModel
import com.second.hand.util.AppScaffold
import com.second.hand.util.ImageDrawable
import kotlinx.coroutines.launch

/**
 * 商品交易成功页
 */
@Composable
fun ProductTradingSuccessScreen(
    price: String,
    buyContactWx: String,
    cityInfo: String,
    viewModel: ProductTradingSuccessViewModel = viewModel(
        factory = ProductTradingSuccessViewModel.Factory(
            price,
            buyContactWx,
            cityInfo
        )
    )
) {
    ProductTradingSuccessView(viewModel = viewModel, onBackClick = viewModel::navigateBack)
}

@Composable
private fun ProductTradingSuccessView(
    viewModel: ProductTradingSuccessViewModel,
    onBackClick: () -> Unit = {},
) {
    val clipboardManager = LocalClipboard.current
    val scope = rememberCoroutineScope()
    AppScaffold(
        titleText = "商品交易",
        onBackClick = onBackClick,
    ) {
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .padding(13.dp)
                    .fillMaxWidth()
                    .background(color = Color.White, shape = RoundedCornerShape(7.dp))
                    .padding(13.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ImageDrawable(id = R.drawable.ic_success)
                Text(
                    text = "申请交易成功",
                    fontSize = 16.sp,
                    color = Color(0xFF333333),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = "快去联系卖家吧~",
                    fontSize = 14.sp,
                    color = Color(0xFF777777),
                )
                Spacer(modifier = Modifier.height(13.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(buildAnnotatedString {
                        append("卖家出价")
                        withStyle(style = SpanStyle(color = Color(0xFFFF432F))) {
                            append("*")
                        }
                    }, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "¥${viewModel.price}",
                        fontSize = 15.sp,
                        color = Color(0xFFFF432F),
                    )
                }

                Spacer(modifier = Modifier.height(13.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(buildAnnotatedString {
                        append("卖家城市")
                        withStyle(style = SpanStyle(color = Color(0xFFFF432F))) {
                            append("*")
                        }
                    }, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = viewModel.cityInfo,
                        fontSize = 15.sp,
                        color = Color(0xFF777777),
                    )
                }

                Spacer(modifier = Modifier.height(13.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(buildAnnotatedString {
                        append("卖家微信号")
                        withStyle(style = SpanStyle(color = Color(0xFFFF432F))) {
                            append("*")
                        }
                    }, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = viewModel.buyContactWx,
                        fontSize = 15.sp,
                        color = Color(0xFF777777),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.Center
            ) {
                Box(modifier = Modifier.clickable {
                    scope.launch {
                        clipboardManager.nativeClipboard.text
                    }
                }, contentAlignment = Alignment.Center) {
                    ImageDrawable(id = R.drawable.ic_copy_btn)
                    Text(text = "复制卖家微信", fontSize = 16.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Box(modifier = Modifier.clickable {
                    onBackClick.invoke()
                }, contentAlignment = Alignment.Center) {
                    ImageDrawable(id = R.drawable.ic_complete_btn)
                    Text(text = "完成", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}