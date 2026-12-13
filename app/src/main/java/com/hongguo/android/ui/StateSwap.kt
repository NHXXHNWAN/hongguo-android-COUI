package com.hongguo.android.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * 状态切换的共享动画（第十三轮，动画工程第二轮）。
 *
 * 盘点第二部分的第一优先项：收藏、播放/暂停这类「图标 ↔ 图标」切换此前全 App 都是
 * 硬换，按钮加载态「图标 ↔ 转圈」三处还各行其是。本文件把换法收敛成一套规格——
 * 淡化走 [AppMotion.stateFadeSpec]、缩放走 [AppMotion.microSpringSpec]——所有落点
 * 共用，不许再各写一份 AnimatedContent 参数。
 */

/**
 * 布尔状态的图标互换：新图标淡入 + 从 0.7 弹簧放大，旧图标淡出 + 缩小。
 * [icon] 按当前状态绘制图标本体（含 tint / 尺寸 / 无障碍描述），切换的动画由本组件负责。
 */
@Composable
fun AnimatedIconSwap(
    state: Boolean,
    modifier: Modifier = Modifier,
    icon: @Composable (Boolean) -> Unit,
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(AppMotion.stateFadeSpec()) +
                scaleIn(initialScale = 0.7f, animationSpec = AppMotion.microSpringSpec()))
                .togetherWith(
                    fadeOut(AppMotion.stateFadeSpec()) +
                        scaleOut(targetScale = 0.7f, animationSpec = AppMotion.microSpringSpec())
                )
        },
        label = "animatedIconSwap",
    ) { current -> icon(current) }
}

/**
 * 按钮加载态互换：「图标 ↔ 转圈」用与 [AnimatedIconSwap] 完全同档的淡化 + 缩放，
 * 转圈组件本身仍由调用点传库的 CircularProgressIndicator，本组件只负责换法一致。
 */
@Composable
fun AnimatedLoadingSwap(
    loading: Boolean,
    modifier: Modifier = Modifier,
    spinner: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    AnimatedContent(
        targetState = loading,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(AppMotion.stateFadeSpec()) +
                scaleIn(initialScale = 0.7f, animationSpec = AppMotion.microSpringSpec()))
                .togetherWith(
                    fadeOut(AppMotion.stateFadeSpec()) +
                        scaleOut(targetScale = 0.7f, animationSpec = AppMotion.microSpringSpec())
                )
        },
        label = "animatedLoadingSwap",
    ) { isLoading -> if (isLoading) spinner() else content() }
}

/**
 * 条件渲染内容的出现淡入：空状态、错误卡、角标这类此前瞬现的元素，进组合时统一
 * 走 [AppMotion.fadeSpec] 淡入。只管「出现」这一档（消失仍随条件移除，与此前行为
 * 一致），不改变任何布局与信息。
 */
@Composable
fun AppearFade(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    AnimatedVisibility(
        visible = shown,
        modifier = modifier,
        enter = fadeIn(AppMotion.fadeSpec()),
        exit = fadeOut(AppMotion.fadeSpec()),
    ) { content() }
}
