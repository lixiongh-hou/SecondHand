package com.second.hand.ui.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.second.hand.ui.theme.SecondhandTheme

/**
 * 删除弹窗
 */
@Composable
fun DeleteDialog(
    initialText: String = "确定要删除搜索历史吗？",
    onDismiss: () -> Unit = {},
    onConfirm: () -> Unit = {},

    ) {
    Dialog(
        onDismissRequest = onDismiss, properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(7.dp))
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "删除",
                fontSize = 21.sp,
                color = Color(0xFFFF5959),
                fontWeight = FontWeight.Bold
            )
            Text(
                modifier = Modifier
                    .padding(top = 20.dp, bottom = 31.dp)
                    .fillMaxWidth(),
                text = initialText,
                fontSize = 16.sp,
                color = Color(0xFF666666),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .border(width = 0.67.dp, color = Color(0xFFAAAAAA), shape = CircleShape)
                        .background(color = Color(0xFFEFEFEF), shape = CircleShape)
                        .clickable {
                            onDismiss.invoke()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "取消",
                        fontSize = 16.sp,
                        color = Color(0xFF818181),
                        fontWeight = FontWeight.Bold,
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(start = 13.dp)
                        .weight(1f)
                        .fillMaxHeight()
                        .background(color = Color(0xFFFF5959), shape = CircleShape)
                        .clickable {
                            onConfirm.invoke()
                            onDismiss.invoke()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "确定",
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * 删除弹窗预览
 */
@Preview(showBackground = true)
@Composable
private fun DeleteDialogPreview() {
    SecondhandTheme {
        DeleteDialog()
    }
}