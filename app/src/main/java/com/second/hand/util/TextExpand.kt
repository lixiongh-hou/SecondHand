package com.second.hand.util

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun TextOneLine(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = fontSize,
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        lineHeight = lineHeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * 默认输入框
 */
@Composable
fun SimpleInputField(
    value: String,
    onValueChange: (String) -> Unit,
    valueColor: Color = Color.Black,
    textSize: TextUnit = 16.sp,
    hint: String? = null,
    hintColor: Color = Color.Gray,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLength: Int? = null
) {
    BasicTextField(
        value = value,
        onValueChange = { new ->
            if (maxLength == null || new.length <= maxLength) {
                onValueChange(new)
            }
        },
        singleLine = singleLine,
        modifier = modifier.fillMaxWidth(),
        textStyle = LocalTextStyle.current.copy(fontSize = textSize, color = valueColor),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = hint ?: "",
                        color = hintColor,
                        fontSize = textSize
                    )
                }
                innerTextField()
            }
        }
    )
}

/**
 * 金额输入框
 */
@Composable
fun MoneyInputField(
    value: String,
    onValueChange: (String) -> Unit,
    valueColor: Color = Color.Black,
    hint: String? = null,
    hintColor: Color = Color.Gray,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLength: Int? = null,
    maxDecimal: Int = 2
) {
    var hasFocus by remember { mutableStateOf(false) }
    SimpleInputField(
        value = value,
        onValueChange = { input ->
            // 只允许数字和 .
            if (input.any { !it.isDigit() && it != '.' }) return@SimpleInputField
            // 不允许以 . 开头
            if (input.startsWith(".")) return@SimpleInputField
            // 只允许一个小数点
            if (input.count { it == '.' } > 1) return@SimpleInputField
            // 限制小数位数
            if (input.contains(".")) {
                val parts = input.split(".")
                if (parts.size > 1 && parts[1].length > maxDecimal) return@SimpleInputField
            }
            onValueChange(input)
        },
        valueColor = valueColor,
        hint = hint,
        hintColor = hintColor,
        modifier = modifier
            .onFocusChanged { state ->
                val nowFocus = state.isFocused
                if (hasFocus && !nowFocus) {
                    // 失焦自动补零
                    val fixed = fixMoney(value, maxDecimal)
                    if (fixed != value) onValueChange(fixed)
                }
            },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLength = maxLength
    )
}

/**
 * 自动补零逻辑：
 * 1. "1." → "1.00"
 * 2. "1.2" → "1.20"
 * 3. "1" → "1.00"
 */
private fun fixMoney(text: String, maxDecimal: Int): String {
    if (text.isEmpty()) return ""

    // 没有小数点 → 自动加 .00
    if (!text.contains(".")) {
        return text + "." + "0".repeat(maxDecimal)
    }

    val parts = text.split(".")
    val decimal = parts[1]

    // 刚好 "1." → 加零
    if (decimal.isEmpty()) {
        return parts[0] + "." + "0".repeat(maxDecimal)
    }

    // 小于 maxDecimal → 补零
    if (decimal.length < maxDecimal) {
        return parts[0] + "." + decimal.padEnd(maxDecimal, '0')
    }

    return text
}