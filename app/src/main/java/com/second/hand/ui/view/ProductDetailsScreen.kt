package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.entity.Product
import com.second.hand.routes.HomeRoutes
import com.second.hand.ui.dialog.DeleteDialog
import com.second.hand.ui.dialog.LoadingDialog
import com.second.hand.ui.model.ProductDetailsViewModel
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.AppScaffold
import com.second.hand.util.LocalResultStore
import com.second.hand.util.NetWorkImage
import com.second.hand.util.ResultStore
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.view.BaseNetWorkView
import kotlinx.serialization.json.JsonObject

/**
 * 商品详情
 */
@Composable
fun ProductDetailsScreen(
    id: Int, type: Int,
    resultStore: ResultStore = LocalResultStore.current,
    viewModel: ProductDetailsViewModel = viewModel(
        factory = ProductDetailsViewModel.Factory(
            id, type, resultStore
        )
    )
) {
    // UI状态
    val uiState by viewModel.uiState.collectAsState()
    //删除弹窗状态
    val deleteVisible by viewModel.deleteVisible.collectAsState()
    //加载弹窗状态
    val loadingVisible by viewModel.visibleLoading.collectAsState()
    val loadingUiState by viewModel.uiLoadingState.collectAsState()
    ProductDetailsView(
        deleteVisible = deleteVisible,
        type = viewModel.type,
        uiState = uiState,
        onRetry = viewModel::retryRequest,
        onBackClick = viewModel::navigateBack,
        onRightClick = viewModel::showDelete,
        deleteDismiss = viewModel::hideDelete,
        loadingVisible = loadingVisible,
        loadingUiState = loadingUiState,
        loadingDismiss = viewModel::hideLoadingModal,
        onDeleteProduct = viewModel::deleteProduct,
        toProductTrading = {
            viewModel.toPage(HomeRoutes.ProductTradingScreen(it))
        }
    )
}

/**
 * @param type 类型 0暂时无人下单 1交易已完成 2申请交易
 */
@Composable
private fun ProductDetailsView(
    deleteVisible: Boolean = false,
    loadingVisible: Boolean = false,
    type: Int = 0,
    uiState: BaseNetWorkUiState<Product> = BaseNetWorkUiState.Loading,
    loadingUiState: BaseNetWorkUiState<List<JsonObject>> = BaseNetWorkUiState.Loading,
    onRetry: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onRightClick: () -> Unit = {},
    deleteDismiss: () -> Unit = {},
    loadingDismiss: () -> Unit = {},
    onDeleteProduct: () -> Unit = {},
    toProductTrading: (Product) -> Unit = {}
) {
    AppScaffold(
        titleText = "商品详情",
        onBackClick = onBackClick,
        rightIcon = if (type == 0) R.drawable.ic_product_details_delete else null,
        onRightClick = onRightClick
    ) {
        Box(
            modifier = Modifier.navigationBarsPadding()
        ) {
            BaseNetWorkView(
                padding = PaddingValues(13.dp),
                uiState = uiState,
                onRetry = onRetry
            ) { product ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = Color.White, shape = RoundedCornerShape(7.dp))
                            .padding(13.dp), verticalAlignment = Alignment.CenterVertically
                    ) {
                        NetWorkImage(
                            model = product.uinfo?.avatar,
                            size = 53.dp,
                            cornerShape = CircleShape,
                        )
                        Column(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .weight(1f)
                        ) {
                            Text(
                                text = product.uinfo?.phone.toString(),
                                fontSize = 15.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = product.sellerCity,
                                fontSize = 12.sp,
                                color = Color(0xFFACA8A7),
                            )
                        }
                    }


                    Column(
                        modifier = Modifier
                            .padding(top = 13.dp)
                            .fillMaxWidth()
                            .background(color = Color.White, shape = RoundedCornerShape(7.dp))
                            .padding(13.dp), horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "价格",
                                fontSize = 15.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "¥${product.price}",
                                fontSize = 29.sp,
                                color = Color(0xFFFF432F),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(27.dp))
                        Text(
                            text = product.goodName,
                            fontSize = 15.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box {
                            NetWorkImage(
                                model = product.imgUrl.split(",")[0],
                                size = 163.dp,
                                backgroundColor = Color(0xEDEDED),
                                cornerShape = RoundedCornerShape(7.dp),
                            )
                            Text(
                                modifier = Modifier
                                    .background(
                                        color = Color(0x70000000), shape = RoundedCornerShape(
                                            topStart = 7.dp, bottomEnd = 7.dp
                                        )
                                    )
                                    .padding(horizontal = 8.dp, vertical = 1.dp)
                                    .align(Alignment.BottomEnd),
                                text = "共${product.imgUrl.split(",").size}张",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(27.dp))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        when (type) {
                            0 -> "暂时无人下单～"
                            1 -> "交易已完成"
                            else -> "申请交易"
                        }, iconId = if (type == 2) R.drawable.ic_btn_true
                        else R.drawable.ic_btn_false
                    ) {
                        if (type == 2) {
                            toProductTrading.invoke(product)
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            //删除弹窗
            if (deleteVisible) {
                DeleteDialog(
                    initialText = "确定这个商品吗？删除后不可恢复",
                    onDismiss = deleteDismiss,
                    onConfirm = onDeleteProduct
                )
            }
            //发布状态弹窗
            if (loadingVisible) {
                LoadingDialog(
                    uiState = loadingUiState,
                    onDismiss = loadingDismiss
                )
            }
        }


    }
}

/**
 * 商品详情预览
 */
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProductDetailsPreview() {
    SecondhandTheme {
        ProductDetailsView()
    }
}