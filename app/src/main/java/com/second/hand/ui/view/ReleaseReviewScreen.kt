package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.entity.Product
import com.second.hand.navigation.AppNavigator
import com.second.hand.routes.MainRoutes
import com.second.hand.ui.model.ReleaseReviewViewMode
import com.second.hand.util.AppScaffold
import com.second.hand.util.ImageDrawable
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.view.BaseNetWorkView
import kotlinx.coroutines.launch

/**
 * 发布审核
 */
@Composable
fun ReleaseReviewScreen(
    id: Int,
    viewModel: ReleaseReviewViewMode = viewModel(factory = ReleaseReviewViewMode.Factory(id))
) {
    // UI状态
    val uiState by viewModel.uiState.collectAsState()
    ReleaseReviewView(
        uiState = uiState,
        onRetry = viewModel::retryRequest,
        onBackClick = viewModel::navigateBack
    )
}

@Composable
fun ReleaseReviewView(
    uiState: BaseNetWorkUiState<Product> = BaseNetWorkUiState.Loading,
    onRetry: () -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    AppScaffold(
        titleText = "发布审核", onBackClick = onBackClick
    ) {
        BaseNetWorkView(
            padding = PaddingValues(horizontal = 13.dp, vertical = 10.dp),
            uiState = uiState,
            onRetry = onRetry
        ) { product ->
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White, shape = RoundedCornerShape(7.dp))
                        .padding(horizontal = 13.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ImageDrawable(id = R.drawable.ic_release_review)
                    Text(
                        text = "宝贝审核中......",
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(34.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(buildAnnotatedString {
                            append("卖家出价")
                            withStyle(style = SpanStyle(color = Color(0xFFFF2929))) {
                                append("*")
                            }
                        }, fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "¥${product.price}",
                            fontSize = 16.sp,
                            color = Color(0xFFFF2929),
                            fontWeight = FontWeight.Bold
                        )

                    }
                    Spacer(modifier = Modifier.height(13.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(buildAnnotatedString {
                            append("卖家城市")
                            withStyle(style = SpanStyle(color = Color(0xFFFF2929))) {
                                append("*")
                            }
                        }, fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = product.sellerCity,
                            fontSize = 16.sp,
                            color = Color(0xFF777777),
                            fontWeight = FontWeight.Bold
                        )

                    }
                    Spacer(modifier = Modifier.height(13.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(buildAnnotatedString {
                            append("卖家微信号")
                            withStyle(style = SpanStyle(color = Color(0xFFFF2929))) {
                                append("*")
                            }
                        }, fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = product.contactWx,
                            fontSize = 16.sp,
                            color = Color(0xFF777777),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                Button(text = "回到首页", onClick = {
                    scope.launch {
                        AppNavigator.navigateTo(MainRoutes.MainScreen, true)
                    }
                })
                Spacer(modifier = Modifier.height(23.dp))
            }
        }


    }
}