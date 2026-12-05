// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import com.hongguo.android.ui.coui.couiVerticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.theme.COUITheme

/*
 * 横屏分栏的公共容器。
 *
 * 约定：
 * 1. 横屏时页面左右分栏，竖屏保持原来的一整列（所有分支都由 [isWideLayout] 判断）。
 * 2. 有顶栏的页面把安全边距传给分栏的滚动内容，滚动容器延伸到顶栏下方。
 */

/** 浏览页在横屏时改成左右分栏，竖屏仍是原来的单列。 */
@Composable
internal fun isWideLayout(): Boolean =
    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

/**
 * 顶部留白按状态栏高度的这个比例取。
 * 1f = 完全让开状态栏；0.6f 是正在试的收紧版本，觉得挤就调回 1f。
 */
private const val WarmTopInsetScale = 0.6f

/** 画到状态栏下面的页面（目前只有详情页）用它算顶部留白；普通页面用主界面的固定留白。 */
@Composable
internal fun warmStatusBarTop(): Dp =
    if (isWideLayout()) WindowInsets.statusBars.asPaddingValues().calculateTopPadding() * WarmTopInsetScale else 0.dp

/**
 * 左列固定可滚动、右列由页面决定是否滚动的两栏布局。
 *
 * 左侧适合放标题、筛选、Tab 这类入口；右侧放主内容（网格或列表），
 * 需要滚动的右列用 `rightScroll = true`，列表自己会滚的就传 false。
 * [dividerColor] 默认跟随当前主题。
 */
@Composable
internal fun WarmTwoPane(
    left: @Composable ColumnScope.() -> Unit,
    rightScroll: Boolean = false,
    dividerColor: Color = COUITheme.colorScheme.divider,
    contentPadding: PaddingValues = PaddingValues(),
    right: @Composable () -> Unit,
) {
    Row(Modifier.fillMaxSize().padding(HorizontalPagePadding(contentPadding))) {
        // Keep top and bottom clearance inside the scroll viewport so the header
        // can sample the content as it passes beneath it.
        val verticalPadding = Modifier.padding(VerticalPagePadding(contentPadding))
        Column(Modifier.weight(1f).fillMaxHeight().couiVerticalScroll(rememberScrollState()).then(verticalPadding)) {
            left()
        }
        Box(Modifier.width(1.dp).fillMaxHeight().then(verticalPadding).background(dividerColor))
        if (rightScroll) {
            Column(Modifier.weight(1f).fillMaxHeight().couiVerticalScroll(rememberScrollState()).then(verticalPadding)) {
                right()
            }
        } else {
            Box(Modifier.weight(1f).fillMaxHeight()) { right() }
        }
    }
}

private class HorizontalPagePadding(private val padding: PaddingValues) : PaddingValues by padding {
    override fun calculateTopPadding() = 0.dp
    override fun calculateBottomPadding() = 0.dp
}

internal class VerticalPagePadding(private val padding: PaddingValues) : PaddingValues by padding {
    override fun calculateLeftPadding(layoutDirection: LayoutDirection) = 0.dp
    override fun calculateRightPadding(layoutDirection: LayoutDirection) = 0.dp
}
