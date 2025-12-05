package com.second.hand.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.second.hand.R
import com.second.hand.entity.Product
import com.second.hand.routes.HomeRoutes
import com.second.hand.ui.dialog.LoadingDialog
import com.second.hand.ui.model.ProductTradingViewModel
import com.second.hand.util.AppScaffold
import com.second.hand.util.NetWorkImage
import com.second.hand.util.network.BaseNetWorkUiState
import kotlinx.serialization.json.JsonObject

/**
 * 商品交易
 */
@Composable
fun ProductTradingScreen(
    product: Product,
    viewModel: ProductTradingViewModel = viewModel(factory = ProductTradingViewModel.Factory(product))
) {
    //地址选择对话框显示状态
    val openBottomSheet = rememberSaveable { mutableStateOf(false) }

    //加载弹窗状态
    val loadingVisible by viewModel.visibleLoading.collectAsState()
    val loadingUiState by viewModel.uiLoadingState.collectAsState()

    ProductTradingView(
        product = viewModel.product,
        city = viewModel.city,
        phone = viewModel.phone,
        loadingVisible = loadingVisible,
        loadingUiState = loadingUiState,
        openBottomSheet = openBottomSheet,
        onCityChange = viewModel::onCityChange,
        onPhoneChange = viewModel::onPhoneChange,
        onBackClick = viewModel::navigateBack,
        loadingDismiss = viewModel::hideLoadingModal,
        openAddressPicker = { openBottomSheet.value = !openBottomSheet.value },
        toProductTradingSuccess = {
            viewModel.transaction {
                viewModel.toPage(
                    HomeRoutes.ProductTradingSuccessScreen(
                        viewModel.product.price,
                        viewModel.phone,
                        viewModel.city
                    )
                )
            }
        }
    )

}

@Composable
private fun ProductTradingView(
    product: Product,
    city: String = "",
    phone: String = "",
    loadingVisible: Boolean = false,
    openBottomSheet: MutableState<Boolean> = mutableStateOf(false),
    loadingUiState: BaseNetWorkUiState<List<JsonObject>> = BaseNetWorkUiState.Loading,
    onCityChange: (String) -> Unit = {},
    onPhoneChange: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    loadingDismiss: () -> Unit = {},
    openAddressPicker: () -> Unit = {},
    toProductTradingSuccess: () -> Unit = {}
) {

    AppScaffold(
        titleText = "商品交易", onBackClick = onBackClick
    ) {
        Box(
            modifier = Modifier.navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .padding(13.dp)
                    .fillMaxSize(),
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
                        .padding(13.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            NetWorkImage(
                                model = product.imgUrl.split(",")[0],
                                size = 67.dp,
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
                                    .padding(horizontal = 2.dp)
                                    .align(Alignment.BottomEnd),
                                text = "共${product.imgUrl.split(",").size}张",
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        }
                        Column(modifier = Modifier.padding(start = 10.dp)) {
                            Text(
                                text = "¥${product.price}",
                                fontSize = 15.sp,
                                color = Color(0xFFFF432F)
                            )
                            Text(
                                text = product.goodName,
                                fontSize = 12.sp,
                                color = Color.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TextTitle(text = "卖家城市")
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = Color(0xFFF5F5F5), shape = RoundedCornerShape(7.dp))
                            .clickable {
                                openAddressPicker.invoke()
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)) {
                        if (city.isEmpty()) {
                            Text(
                                text = "请选择城市", color = Color.Gray, fontSize = 16.sp
                            )
                        } else {
                            Text(
                                text = city, color = Color.Black, fontSize = 16.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextTitle(text = "联系微信（请勿填写电话号码）")
                    Spacer(modifier = Modifier.height(3.dp))
                    TextEdit(
                        value = phone,
                        onValueChange = onPhoneChange,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))
                Button(
                    text = "下一步",
                    iconId = if (city.isNotEmpty() && phone.isNotEmpty()) R.drawable.ic_btn_true
                    else R.drawable.ic_btn_false
                ) {
                    if (city.isNotEmpty() && phone.isNotEmpty()) {
                        toProductTradingSuccess.invoke()
                    }
                }
                Spacer(modifier = Modifier.height(23.dp))
            }

            //选择地址弹窗
            AddressPickerDialog(
                openBottomSheet = openBottomSheet,
                onSelectCity = onCityChange
            )

            //发布状态弹窗
            if (loadingVisible) {
                LoadingDialog(
                    uiState = loadingUiState,
                    onDismiss = loadingDismiss,
                    successText = "交易成功",
                    errorText = "交易失败"
                )
            }
        }
    }
}