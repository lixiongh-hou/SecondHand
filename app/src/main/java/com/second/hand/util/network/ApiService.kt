package com.second.hand.util.network

import com.second.hand.entity.Login
import com.second.hand.entity.Product
import com.second.hand.entity.ProductImage
import kotlinx.serialization.json.JsonObject
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    /**
     * 登录
     */
    @POST("v1/login/submit")
    suspend fun toLogin(): NetworkResponse<Login>

    /**
     * 绑定登录接口
     */
    @POST("v1/privatePlayer/bindPhone")
    fun bindPhone(@Body body: RequestBody): NetworkResponse<List<String>>

    /**
     * 发送验证码
     */
    @POST("v1/privatePlayer/sendPhoneCode")
    fun sendCode(@Body body: RequestBody): NetworkResponse<List<JsonObject>>

    /**
     * 商品列表
     */
    @POST("v1/secondHand/productList")
    suspend fun productList(@Body body: RequestBody): NetworkResponse<NetworkPageData<Product>>

    /**
     * 商品图片上传
     */
    @POST("v1/secondHand/uploadProductImage")
    suspend fun uploadProductImage(@Body body: RequestBody): NetworkResponse<ProductImage>

    /**
     * 上传商品
     */
    @POST("v1/secondHand/publishProduct")
    suspend fun publishProduct(@Body body: RequestBody): NetworkResponse<Product>

    /**
     * 我的发布/已购商品
     */
    @POST("v1/secondHand/myPublishList")
    suspend fun publishList(@Body body: RequestBody): NetworkResponse<NetworkPageData<Product>>

    /**
     * 搜索历史 / 清除搜索历史
     */
    @POST("v1/secondHand/searchHistory")
    suspend fun searchHistory(@Body body: RequestBody): NetworkResponse<List<String>>

    /**
     * 商品详情
     */
    @POST("v1/secondHand/productDetail")
    suspend fun productDetail(@Body body: RequestBody): NetworkResponse<Product>

    /**
     * 删除商品
     */
    @POST("v1/secondHand/deleteProduct")
    suspend fun deleteProduct(@Body body: RequestBody): NetworkResponse<List<JsonObject>>

    /**
     * 申请交易接口
     */
    @POST("v1/secondHand/applyTrade")
    suspend fun applyTrade(@Body body: RequestBody): NetworkResponse<List<JsonObject>>
}