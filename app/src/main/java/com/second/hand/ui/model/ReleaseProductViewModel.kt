package com.second.hand.ui.model

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.blankj.utilcode.util.ToastUtils
import com.second.hand.routes.HomeRoutes
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class ReleaseProductViewModel : BaseViewModel() {
    /**
     * 当前上传第几张图片
     */
    private var currentUploadIndex = 0

    /**
     * 上传完成的图片集合
     */
    private var pathList = mutableListOf<String>()

    var name by mutableStateOf("")
        private set
    var desc by mutableStateOf("")
        private set
    var price by mutableStateOf("")
        private set
    var city by mutableStateOf("")
        private set
    var phone by mutableStateOf("")
        private set
    var imageUris by mutableStateOf<List<File>>(emptyList())
        private set

    fun onNameChange(v: String) {
        name = v
    }

    fun onDescChange(v: String) {
        desc = v
    }

    fun onPriceChange(v: String) {
        price = v
    }

    fun onCityChange(v: String) {
        city = v
    }

    fun onPhoneChange(v: String) {
        phone = v
    }

    fun onImageChange(v: List<File>) {
        imageUris = v
    }

    fun uploadProductImage() {
        //拦截处理
        if (name.isBlank()) {
            ToastUtils.showShort("请输入宝贝名称")
            return
        }
        if (desc.isBlank()) {
            ToastUtils.showShort("请输入宝贝介绍")
            return
        }
        if (price.isBlank()) {
            ToastUtils.showShort("请输入宝贝价格")
            return
        }
        if (city.isBlank()) {
            ToastUtils.showShort("请选择买家城市")
            return
        }
        if (phone.isBlank()) {
            ToastUtils.showShort("请输入买家微信")
            return
        }
        if (imageUris.isEmpty()) {
            ToastUtils.showShort("请选择宝贝图片")
            return
        }
        showLoadingModal()
        if (currentUploadIndex < imageUris.size) {
            val productImage = imageUris[currentUploadIndex]
            Log.i("xxx---", "上传第${currentUploadIndex + 1}张：${productImage.absolutePath}")
            val multipartBody = MultipartBody.Builder()
                .apply {
                    setType(MultipartBody.FORM)
                    addFormDataPart(
                        "productImage", productImage.name,
                        productImage.asRequestBody("multipart/form-data".toMediaTypeOrNull())
                    )
                }
                .build()
            val result = flow {
                emit(NetworkModule.apiService.uploadProductImage(multipartBody))
            }.flowOn(Dispatchers.IO).asResult()

            ResultHandler.handleResult(
                showToast = true,
                scope = viewModelScope,
                flow = result,
                onLoading = { _uiLoadingState.value = BaseNetWorkUiState.Loading },
                onSuccess = { response ->
                    Log.i("xxx---", "path: ${response.data?.path}")
                    pathList.add(response.data?.path.toString())

                    // 上传下一张
                    currentUploadIndex++
                    if (currentUploadIndex < imageUris.size) {
                        //使用递归方式进行多张图片上传
                        uploadProductImage()
                    } else {
                        // 全部上传完成
                        publishProduct()
                    }
                },
                onError = { message, exception ->
                    _uiLoadingState.value = BaseNetWorkUiState.Error(message, exception)
                    viewModelScope.launch {
                        delay(500)
                        hideLoadingModal()
                    }
                }
            )
        }
    }

    /**
     * 商品发布
     */
    private fun publishProduct() {
        val map = HashMap<String, String>()
        map["goodName"] = name
        map["goodDesc"] = desc
        map["price"] = price
        map["city"] = city
        map["contactWx"] = phone
        map["imgUrl"] = pathList.joinToString(",")
        val result = flow {
            emit(
                NetworkModule.apiService.publishProduct(
                    Json.encodeToString(map)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO).asResult()
        ResultHandler.handleResult(
            showToast = true,
            scope = viewModelScope,
            flow = result,
            onSuccess = { response ->
                _uiLoadingState.value = BaseNetWorkUiState.Success(emptyList())
                viewModelScope.launch {
                    delay(500)
                    hideLoadingModal()
                    toPage(HomeRoutes.ReleaseReviewScreen(response.data?.goodId ?: 0))
                }
            },
            onError = { message, exception ->
                _uiLoadingState.value = BaseNetWorkUiState.Error(message, exception)
                viewModelScope.launch {
                    delay(500)
                    hideLoadingModal()
                }
            }
        )
    }

}