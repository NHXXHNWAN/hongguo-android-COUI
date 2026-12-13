package com.hongguo.android.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import io.github.suqi8.coui.kmp.anim.COUIEaseEasing
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 海报网格骨架屏（第十三轮，动画工程第二轮）。
 *
 * 此前全 App 没有骨架屏：约 20 处加载全是转圈 + 内容到达后整块硬换。本组件是第一块
 * 共享骨架——海报比例（7:10，与 DramaPosterRatio 同值）占位块 + 标题条，整体以呼吸
 * 脉动提示「正在加载」，原有的文字标签保留在下方（信息不减）。已套用到首页 / 发现 /
 * 片库类网格的首屏加载行（CardsLoading / CatalogLoading 委托至此）；其余转圈落点
 * （详情、搜索、账号等）尚未套用，清单见第十三轮报告，不要默认全 App 已覆盖。
 */
@Composable
fun PosterSkeletonGrid(
    label: String,
    modifier: Modifier = Modifier,
    columns: Int = 3,
    rows: Int = 2,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val pulse = rememberInfiniteTransition(label = "skeletonPulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        // COUI 第二十二轮：COUI 没有骨架屏组件，呼吸节奏保留 900ms，曲线由 Compose 默认的 FastOutSlowIn 换成 COUIEase。
        animationSpec = infiniteRepeatable(tween(durationMillis = 900, easing = COUIEaseEasing), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().graphicsLayer { this.alpha = alpha },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(rows) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(columns) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                Modifier.fillMaxWidth().aspectRatio(7f / 10f)
                                    .clip(RoundedCornerShape(8.dp)).background(colors.container4),
                            )
                            Box(
                                Modifier.fillMaxWidth(0.8f).height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)).background(colors.container4),
                            )
                            Box(
                                Modifier.fillMaxWidth(0.5f).height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)).background(colors.container4),
                            )
                        }
                    }
                }
            }
        }
        Text(label, color = colors.labelSecondary, style = styles.bodyM)
    }
}
