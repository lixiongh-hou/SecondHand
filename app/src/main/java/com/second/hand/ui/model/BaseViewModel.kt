package com.second.hand.ui.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.hjq.toast.Toaster
import com.second.hand.navigation.AppNavigator
import com.second.hand.util.Count
import com.second.hand.util.LocalStore
import com.second.hand.util.ValidationUtil
import com.second.hand.util.network.BaseNetWorkUiState
import com.second.hand.util.network.NetworkModule
import com.second.hand.util.network.result.ResultHandler
import com.second.hand.util.network.result.asResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

open class BaseViewModel : ViewModel() {

    /**
     * 手机号码输入
     */
    private val _phoneLogin = MutableStateFlow("")
    val phoneLogin: StateFlow<String> = _phoneLogin

    /**
     * 验证码输入
     */
    private val _codeLogin = MutableStateFlow("")
    val codeLogin: StateFlow<String> = _codeLogin

    /**
     * 是否登陆
     */
    private val _visibleLogin = MutableStateFlow(false)
    val visibleLogin: StateFlow<Boolean> = _visibleLogin


    /**
     * 显示隐藏弹窗的显示状态
     */
    val _visibleLoading = MutableStateFlow(false)
    val visibleLoading: StateFlow<Boolean> = _visibleLoading.asStateFlow()

    /**
     * 通用网络请求UI状态
     * 初始为加载中状态
     */
    val _uiLoadingState: MutableStateFlow<BaseNetWorkUiState<List<JsonObject>>> =
        MutableStateFlow(BaseNetWorkUiState.Loading)
    val uiLoadingState: StateFlow<BaseNetWorkUiState<List<JsonObject>>> =
        _uiLoadingState.asStateFlow()


    /**
     * 检查是否登陆
     */
    fun checkLogin(): Boolean {
        val b = LocalStore.getBooleanSync(Count.IS_LOGIN, false)
        if (!b) {
            showLogin()
            return false
        }
        return true
    }

    /**
     * 执行登录操作
     */
    fun login() {
        // 验证手机号
        if (!ValidationUtil.isValidPhone(_phoneLogin.value)) {
            Toaster.showShort("请输入正确的手机号码")
            return
        }
        // 验证密码
        if (!ValidationUtil.isValidSmsCode(_codeLogin.value)) {
            Toaster.showShort("请输入正确的验证码")
            return
        }
        showLoadingModal()
        val requestMap = mapOf(
            "phone" to phoneLogin.value,
            "code" to codeLogin.value
        )
        val result = flow {
            emit(
                NetworkModule.apiService.bindPhone(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)

        ResultHandler.handleResultWithData(
            scope = viewModelScope,
            onLoading = { _uiLoadingState.value = BaseNetWorkUiState.Loading },
            flow = result.asResult(),
            onData = { _ ->
                _uiLoadingState.value = BaseNetWorkUiState.Success(emptyList())
                viewModelScope.launch {
                    delay(500)
                    loginSuccess()
                    hideLoadingModal()
                    hideLogin()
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

    /**
     * 执行发送验证码操作
     */
    fun sendCode() {
        // 验证手机号
        if (!ValidationUtil.isValidPhone(_phoneLogin.value)) {
            Toaster.showShort("请输入正确的手机号码")
            return
        }
        showLoadingModal()
        val requestMap = mapOf(
            "phone" to phoneLogin.value,
        )
        val result = flow {
            emit(
                NetworkModule.apiService.sendCode(
                    Json.encodeToString(requestMap)
                        .toRequestBody("application/json;charset=utf-8".toMediaType())
                )
            )
        }.flowOn(Dispatchers.IO)
        ResultHandler.handleResultWithData(
            scope = viewModelScope,
            onLoading = { _uiLoadingState.value = BaseNetWorkUiState.Loading },
            flow = result.asResult(),
            onData = { _ ->
                _uiLoadingState.value = BaseNetWorkUiState.Success(emptyList())
                viewModelScope.launch {
                    delay(500)
                    hideLoadingModal()
                    Toaster.showShort("验证码已发送到您的手机")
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


    /**
     * 登录成功
     *
     */
    private fun loginSuccess() {
        LocalStore.putBoolean(Count.IS_LOGIN, true)
    }

    /**
     * 更新手机号码输入
     *
     * @param value 手机号码值
     */
    fun updatePhone(value: String) {
        _phoneLogin.value = value
    }

    /**
     * 更新验证码输入
     *
     * @param value 验证码值
     */
    fun updateCode(value: String) {
        _codeLogin.value = value

    }

    /**
     * 显示登录弹窗
     */
    fun showLogin() {
        _visibleLogin.value = true
    }

    /**
     * 隐藏登录弹窗
     */
    fun hideLogin() {
        _visibleLogin.value = false
    }

    /**
     * 显示加载弹窗
     *
     */
    fun showLoadingModal() {
        _visibleLoading.value = true
    }

    /**
     * 隐藏加载弹窗
     *
     */
    fun hideLoadingModal() {
        _visibleLoading.value = false
    }


    /**
     * 导航回上一页
     *
     */
    fun navigateBack() {
        viewModelScope.launch {
            AppNavigator.navigateBack()
        }
    }

    /**
     * 导航到指定路由
     * 自动处理登录拦截逻辑
     *
     * @param route 目标路由
     * @param isLoginRequired 是否需要执行登陆操作
     */
    fun toPage(route: NavKey, isLoginRequired: Boolean = false) {
//        //判断是否需要登陆
//        if (isLoginRequired && checkLogin()) {
//            viewModelScope.launch {
//                AppNavigator.navigateTo(route)
//            }
//        }
        viewModelScope.launch {
            AppNavigator.navigateTo(route)
        }

    }
}