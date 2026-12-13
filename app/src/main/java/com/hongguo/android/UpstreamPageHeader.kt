package com.hongguo.android

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hongguo.android.ui.coui.CouiBackButton
import io.github.suqi8.coui.kmp.basic.Text

/**
 * 上游整页（下载管理、下载设置、观看统计）用的页头。fork 的「我的」页已改为 COUI 页面框架，
 * 上游的 PageHeader 随之删除；这里给这些暂未转换的 Material3 页面补一个最小页头，
 * 返回键用 COUI 的 CouiBackButton，标题配色沿用上游页面自身的 Ink（页面整体转 COUI 时一并替换）。
 */
@Composable
internal fun PageHeader(title: String, backLabel: String, backTag: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiBackButton(onClick = onBack, modifier = Modifier.testTag(backTag), tint = Ink, description = backLabel)
        Text(title, Modifier.padding(start = 8.dp), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}
