package com.second.hand.ui.dialog

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.second.hand.R
import com.second.hand.ui.theme.SecondhandTheme
import com.second.hand.util.ImageDrawable
import com.second.hand.util.SimpleInputField
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginDialog(
    visible: Boolean = true,
    onDismiss: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState(),
    phone: String = "",
    code: String = "",
    onPhoneChange: (String) -> Unit = {},
    onCodeChange: (String) -> Unit = {},
    onSendCode: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    // 添加协程作用域用于动画控制
    val coroutineScope = rememberCoroutineScope()
    // 监听visible变化，处理关闭动画
    LaunchedEffect(visible) {
        if (!visible && sheetState.isVisible) {
            coroutineScope.launch {
                sheetState.hide()
            }
        }
    }
    if (visible || sheetState.isVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            shape = RoundedCornerShape(0),
            // 关闭系统默认的拖动指示器
            dragHandle = {}
        ) {

            LoginDialogView(
                onDismiss = onDismiss,
                phone = phone,
                code = code,
                onPhoneChange = onPhoneChange,
                onCodeChange = onCodeChange,
                onSendCode = onSendCode,
                onLogin = onLogin
            )
        }
    }

}

@Composable
private fun LoginDialogView(
    onDismiss: () -> Unit = {},
    phone: String = "",
    code: String = "",
    onPhoneChange: (String) -> Unit = {},
    onCodeChange: (String) -> Unit = {},
    onSendCode: () -> Unit = {},
    onLogin: () -> Unit = {}
) {
    var select by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(color = Color.White)
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(27.dp))
            Text(
                text = "手机号登录",
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(19.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 37.dp)
                    .fillMaxWidth()
                    .height(43.dp)
                    .background(
                        color = Color(0xFFF6F6F6),
                        shape = RoundedCornerShape(17.dp)
                    )
                    .padding(horizontal = 17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageDrawable(id = R.drawable.ic_login_phone)
                Spacer(modifier = Modifier.width(12.dp))
                SimpleInputField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    hint = "请输入手机号码",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    )

                )
            }
            Spacer(modifier = Modifier.height(17.dp))
            Row(
                modifier = Modifier
                    .padding(horizontal = 37.dp)
                    .fillMaxWidth()
                    .height(43.dp)
                    .background(
                        color = Color(0xFFF6F6F6),
                        shape = RoundedCornerShape(17.dp)
                    )
                    .padding(start = 17.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImageDrawable(id = R.drawable.ic_login_code)
                Spacer(modifier = Modifier.width(12.dp))
                SimpleInputField(
                    modifier = Modifier.weight(1f),
                    value = code,
                    onValueChange = onCodeChange,
                    hint = "请输入验证码",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(30.dp)
                        .background(color = Color(0xFFFF7B2F), shape = CircleShape)
                        .clickable {
                            onSendCode.invoke()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "获取验证码", fontSize = 13.sp, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(17.dp))
            Box(
                modifier = Modifier
                    .padding(horizontal = 37.dp)
                    .fillMaxWidth()
                    .height(47.dp)
                    .background(color = Color(0xFFFF7B2F), shape = CircleShape)
                    .clickable {
                        onLogin.invoke()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = "登录", fontSize = 18.sp, color = Color.White)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row {
                Row(modifier = Modifier.clickable {
                    select = !select
                }, verticalAlignment = Alignment.CenterVertically) {
                    if (select) {
                        ImageDrawable(id = R.drawable.ic_login_select)
                    } else {
                        Spacer(
                            modifier = Modifier
                                .size(11.67.dp)
                                .border(
                                    width = 0.67.dp,
                                    color = Color(0xFFC6C6C6),
                                    shape = CircleShape
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "我已阅读并同意",
                        fontSize = 11.sp,
                        color = Color(0xFF777777)
                    )
                }
                Text(text = buildAnnotatedString {
                    withLink(
                        link = LinkAnnotation.Url(
                            url = "https://earn-api.shengqu360.com/h5/userAgreement",
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = Color(
                                        0xFFFF7B2F
                                    )
                                )
                            )
                        )
                    ) {
                        append("《用户协议》")
                    }
                    append("、")
                    withLink(
                        link = LinkAnnotation.Url(
                            url = "https://earn-api.shengqu360.com/h5/privacyAgreement",
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = Color(
                                        0xFFFF7B2F
                                    )
                                )
                            )
                        )
                    ) {
                        append("《隐私政策》")
                    }
                }, fontSize = 11.sp, color = Color(0xFF777777))
            }

            Spacer(modifier = Modifier.height(17.dp))
        }

        IconButton(modifier = Modifier.align(Alignment.TopEnd), onClick = onDismiss) {
            ImageDrawable(id = R.drawable.ic_login_back)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun LoginDialogPreview() {
    SecondhandTheme {
        LoginDialogView()
    }
}