@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package com.second.hand.ui.view

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.gzuliyujiang.wheelpicker.entity.CityEntity
import com.github.gzuliyujiang.wheelpicker.entity.CountyEntity
import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity
import com.github.gzuliyujiang.wheelpicker.impl.AddressProvider
import com.github.gzuliyujiang.wheelpicker.impl.AssetAddressLoader
import com.github.gzuliyujiang.wheelpicker.utility.AddressJsonParser
import com.github.gzuliyujiang.wheelpicker.widget.LinkageWheelLayout
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.AppScaffold
import com.second.hand.util.ImageDrawable
import com.second.hand.util.SimpleInputField
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.rememberAsyncImagePainter
import com.second.hand.ui.dialog.LoadingDialog
import com.second.hand.ui.model.ReleaseProductViewModel
import com.second.hand.util.MoneyInputField
import java.io.File

/**
 * 发布商品页
 */
@Composable
fun ReleaseProductScreen(
    viewModel: ReleaseProductViewModel = viewModel()
) {
    //地址选择对话框显示状态
    val openBottomSheet = rememberSaveable { mutableStateOf(false) }
    val loadingVisible by viewModel.visibleLoading.collectAsState()
    val loadingUiState by viewModel.uiLoadingState.collectAsState()
    AppScaffold(
        titleText = "商品发布", onBackClick = viewModel::navigateBack
    ) {
        Box(modifier = Modifier.navigationBarsPadding()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ReleaseProductContent(
                    modifier = Modifier.weight(1f),
                    viewModel = viewModel,
                    imageUris = viewModel.imageUris,
                    onSelectImage = viewModel::onImageChange,
                    openAddressPicker = { openBottomSheet.value = !openBottomSheet.value })
                Spacer(modifier = Modifier.height(20.dp))
                Button(text = "发布", onClick = viewModel::uploadProductImage)
                Spacer(modifier = Modifier.height(23.dp))
            }

            //选择地址弹窗
            AddressPickerDialog(
                openBottomSheet = openBottomSheet,
                onSelectCity = viewModel::onCityChange
            )
            //发布状态弹窗
            if (loadingVisible) {
                LoadingDialog(
                    uiState = loadingUiState,
                    onDismiss = viewModel::hideLoadingModal
                )
            }

        }

    }
}

/**
 * 发布商品主内容
 * @param imageUris 图片列表
 * @param openAddressPicker 打开启城市选择器回调
 * @param onSelectImage 选择图片回调
 */
@Composable
private fun ReleaseProductContent(
    modifier: Modifier = Modifier,
    viewModel: ReleaseProductViewModel,
    imageUris: List<File> = emptyList(),
    openAddressPicker: () -> Unit = {},
    onSelectImage: (List<File>) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier
    ) {
        item {
            Column(
                modifier = Modifier
                    .padding(13.dp)
                    .fillMaxWidth()
                    .background(color = Color.White, shape = RoundedCornerShape(7.dp))
                    .padding(13.dp)
            ) {
                TextTitle(text = "宝贝名称")
                Spacer(modifier = Modifier.height(3.dp))
                TextEdit(
                    value = viewModel.name,
                    onValueChange = viewModel::onNameChange,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextTitle(text = "宝贝介绍")
                Spacer(modifier = Modifier.height(3.dp))
                TextEdit(
                    value = viewModel.desc,
                    onValueChange = viewModel::onDescChange,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextTitle(text = "出价(元)")
                Spacer(modifier = Modifier.height(3.dp))
                MoneyTextEdit(
                    value = viewModel.price,
                    onValueChange = viewModel::onPriceChange,
                    valueColor = Color(0xFFFF432F),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                        keyboardType = KeyboardType.Decimal
                    )
                )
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
                    if (viewModel.city.isEmpty()) {
                        Text(
                            text = "请选择城市", color = Color.Gray, fontSize = 16.sp
                        )
                    } else {
                        Text(
                            text = viewModel.city, color = Color.Black, fontSize = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                TextTitle(text = "联系微信（请勿填写电话号码）")
                Spacer(modifier = Modifier.height(3.dp))
                TextEdit(
                    value = viewModel.phone,
                    onValueChange = viewModel::onPhoneChange,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
                Spacer(modifier = Modifier.height(10.dp))
                TextTitle(text = "宝贝图片")
                Spacer(modifier = Modifier.height(3.dp))
                Images(imageUris = imageUris, onSelectImage = onSelectImage)
            }
        }
    }
}

/**
 * 文本框
 *
 * 以下页面有做使用
 * @sample com.second.hand.ui.view.ProductTradingView
 */
@Composable
fun TextTitle(text: String = "") {
    Row(verticalAlignment = Alignment.Top) {
        Text(text = text, fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Bold)
        Text(text = "*", fontSize = 16.sp, color = Color(0xFFFF2929), fontWeight = FontWeight.Bold)
    }
}

/**
 * 默认输入框
 * @param value 输入框值
 * @param keyboardOptions 控制软件盘按钮下一步操作
 * @param onValueChange 输入框返回的值
 *
 * 以下页面有做使用
 * @sample com.second.hand.ui.view.ProductTradingView
 */
@Composable
fun TextEdit(
    value: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit = {},
) {
    SimpleInputField(
        value = value,
        onValueChange = onValueChange,
        hint = "请输入～",
        keyboardOptions = keyboardOptions,
        modifier = Modifier
            .background(color = Color(0xFFF5F5F5), shape = RoundedCornerShape(7.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

/**
 * 金额输入框
 * @param value 输入框值
 * @param valueColor 输入框颜色
 * @param keyboardOptions 控制软件盘按钮下一步操作
 * @param onValueChange 输入框返回的值
 */
@Composable
private fun MoneyTextEdit(
    value: String = "",
    valueColor: Color = Color.Black,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onValueChange: (String) -> Unit = {},
) {
    MoneyInputField(
        value = value,
        onValueChange = onValueChange,
        valueColor = valueColor,
        hint = "请输入～",
        keyboardOptions = keyboardOptions,
        modifier = Modifier
            .background(color = Color(0xFFF5F5F5), shape = RoundedCornerShape(7.dp))
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

/**
 * 宝贝图片
 * @param imageUris 图片列表
 * @param maxImages 最大选择图片数量
 * @param onSelectImage 选择图片回调
 */
@Composable
private fun Images(
    imageUris: List<File> = emptyList(),
    maxImages: Int = 9,
    onSelectImage: (List<File>) -> Unit = {}
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxImages),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                val newList = (imageUris + urisToFiles(context, uris)).take(maxImages)
                onSelectImage(newList)
            }
        }
    )

    // 计算每个格子的宽度： (总宽度 - 间距*6) / 3
    // 固定 3 列，格子宽度按屏幕动态算，但不随图片数量变化
    val spacing = 13.dp
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val itemSize = (screenWidth - spacing * 6) / 3  //左右外边距 左右内边距 + 中间 2 个间隔 = 6 个 spacing

    // 所有图片 + 添加按钮组成列表
    val items = imageUris.toMutableList<File?>()
    if (imageUris.size < maxImages) items.add(null) // null 表示“添加图片”

    // 按 3 个一行分割
    val rows = items.chunked(3)

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        rows.forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { uri ->
                    Box(
                        modifier = Modifier
                            .size(itemSize)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0xFFF5F5F5))
                            .clickable(enabled = uri == null) {
                                launcher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uri != null) {
                            Image(
                                painter = rememberAsyncImagePainter(uri),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ImageDrawable(id = R.drawable.ic_release_product_add)
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "添加图片",
                                    fontSize = 13.sp,
                                    color = Color(0xFFACA8A7)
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
 * 发布按钮
 */
@Composable
fun Button(
    text: String,
    @DrawableRes iconId: Int = R.drawable.ic_btn_true,
    onClick: () -> Unit = {}
) {
    Box(modifier = Modifier.clickable {
        onClick.invoke()
    }, contentAlignment = Alignment.Center) {
        ImageDrawable(id = iconId)
        Text(text = text, fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

/**
 * 城市选择器
 * @param openBottomSheet 是否开启城市选择对话框
 * @param onSelectCity 选择城市回调 city 城市拼接起来 浙江省 杭州市 余杭区
 *
 * 以下页面有做使用
 * @sample com.second.hand.ui.view.ProductTradingView
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressPickerDialog(
    openBottomSheet: MutableState<Boolean> = mutableStateOf(false),
    onSelectCity: (city: String) -> Unit = { }
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var wheelLayoutRef by remember { mutableStateOf<LinkageWheelLayout?>(null) }
    if (openBottomSheet.value) {
        ModalBottomSheet(
            onDismissRequest = { openBottomSheet.value = false },
            sheetState = bottomSheetState,
            containerColor = Color.White,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = Color(0xFFFF432F)
                )
            }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(color = Color.White),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "城市选择",
                    fontSize = 16.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(20.dp))
                AndroidView(
                    factory = {
                        val view = LinkageWheelLayout(it).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                        }
                        view.firstWheelView.indicatorColor = "#FFFF432F".toColorInt()
                        view.firstWheelView.selectedTextColor = "#FFFF432F".toColorInt()
                        view.secondWheelView.indicatorColor = "#FFFF432F".toColorInt()
                        view.secondWheelView.selectedTextColor = "#FFFF432F".toColorInt()
                        view.thirdWheelView.indicatorColor = "#FFFF432F".toColorInt()
                        view.thirdWheelView.selectedTextColor = "#FFFF432F".toColorInt()
                        view.setDefaultValue("浙江省", "杭州市", "余杭区")
                        wheelLayoutRef = view // 保存引用
                        view
                    }, update = { wheelLayout ->
                        val loader =
                            AssetAddressLoader(wheelLayout.context, "china_address.json")
                        val parser = AddressJsonParser()
                        wheelLayout.showLoading()
                        loader.loadJson({ data ->
                            wheelLayout.hideLoading()
                            wheelLayout.setData(AddressProvider(data, 0))
                        }, parser)

                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .height(47.dp)
                        .background(color = Color(0xFFFF432F), shape = CircleShape)
                        .clickable {
                            wheelLayoutRef?.let { wheelLayout ->
                                val province: ProvinceEntity =
                                    wheelLayout.firstWheelView.getCurrentItem()
                                val city: CityEntity =
                                    wheelLayout.secondWheelView.getCurrentItem()
                                val county: CountyEntity =
                                    wheelLayout.thirdWheelView.getCurrentItem()
                                onSelectCity.invoke("${province.name} ${city.name} ${county.name}")
                                openBottomSheet.value = false
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "完成",
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

}

/**
 * 商品发布页预览
 */
@Preview(showBackground = true)
@Composable
private fun ReleaseProductScreenPreview() {
    SecondhandTheme {
        ReleaseProductScreen()
    }
}

/**
 * Uri 转 File
 */
private fun urisToFiles(context: Context, uris: List<Uri>): List<File> {
    return uris.map { uri ->
        // 取最后的文件名，如果获取不到就用临时名
        val fileName = uri.lastPathSegment ?: "temp_file_${System.currentTimeMillis()}"
        val tempFile = File(context.cacheDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        tempFile
    }
}