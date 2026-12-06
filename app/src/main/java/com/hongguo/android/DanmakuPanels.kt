// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.couiVerticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hongguo.android.danmaku.DanmakuPrefs
import com.hongguo.android.danmaku.DanmakuSettings
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.SwitchDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme

/** 弹幕开关与设置的图标入口，尺寸刚好贴在倍速左边，横竖屏一致。 */
@Composable
internal fun DanmakuControl(enabled: Boolean, onToggle: () -> Unit, onSettings: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).clip(CircleShape)
            .clickable(onClickLabel = if (enabled) "关闭弹幕" else "开启弹幕", onClick = onToggle)
            .testTag("player_danmaku")
            .semantics { contentDescription = if (enabled) "关闭弹幕" else "开启弹幕" },
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(32.dp).clip(CircleShape)
                .background(if (enabled) COUITheme.colorScheme.primary.copy(alpha = .22f)
                    else COUITheme.colorScheme.labelOnColor.copy(alpha = .10f)), contentAlignment = Alignment.Center) {
                DanmakuGlyph(enabled = enabled,
                    tint = if (enabled) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelOnColor.copy(alpha = .6f),
                    modifier = Modifier.size(19.dp))
            }
        }
        Box(Modifier.size(48.dp).clip(CircleShape)
            .clickable(onClickLabel = "弹幕设置", onClick = onSettings)
            .testTag("player_danmaku_settings")
            .semantics { contentDescription = "弹幕设置" },
            contentAlignment = Alignment.Center) {
            DanmakuGlyph(enabled = true, tint = COUITheme.colorScheme.labelOnColor.copy(alpha = .82f), settings = true,
                modifier = Modifier.size(19.dp))
        }
    }
}

/** 弹幕设置在空间不足时换行，并在小屏幕上垂直滚动。 */
@Composable
internal fun DanmakuSettingsPanel(
    settings: DanmakuSettings,
    onChange: (DanmakuSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().couiVerticalScroll(rememberScrollState()).testTag("player_danmaku_panel"),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("弹幕",
                style = COUITheme.textStyles.headlineXS.copy(fontWeight = FontWeight.SemiBold),
                color = COUITheme.colorScheme.labelOnColor
            )
            val danmakuHaptics = rememberAppHaptics()
            Switch(checked = settings.enabled, onCheckedChange = { danmakuHaptics(AppHaptic.Toggle); onChange(settings.copy(enabled = it)) },
                modifier = Modifier.scale(.85f),
                // COUI Switch 没有边框颜色参数（无 uncheckedBorderColor）；四色走 COUI 槽位：
                // 拇指 labelOnColor、选中轨道 primary、未选中轨道半透明 labelOnColor（视频面常暗）。
                colors = SwitchDefaults.switchColors(checkedThumbColor = COUITheme.colorScheme.labelOnColor, checkedTrackColor = COUITheme.colorScheme.primary,
                    uncheckedThumbColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .8f),
                    uncheckedTrackColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .22f)))
        }
        DanmakuChoiceRow("屏幕占比", DanmakuPrefs.COVERAGE_LABELS, settings.coverage, settings.enabled) {
            onChange(settings.copy(coverage = it))
        }
        DanmakuChoiceRow("字体大小", DanmakuPrefs.FONT_LABELS, settings.font, settings.enabled) {
            onChange(settings.copy(font = it))
        }
        // 存的是百分比，按钮按下标排，这里把两者对上，才不会出现「一格都不亮」的情况。
        DanmakuChoiceRow("不透明度", DanmakuPrefs.OPACITY_LABELS, DanmakuPrefs.opacityIndex(settings.opacity),
            settings.enabled) {
            onChange(settings.copy(opacity = DanmakuPrefs.OPACITY_STEPS[it]))
        }
        DanmakuChoiceRow("文字效果", DanmakuPrefs.EFFECT_LABELS, settings.effect, settings.enabled) {
            onChange(settings.copy(effect = it))
        }
        DanmakuChoiceRow("弹幕密度", DanmakuPrefs.DENSITY_LABELS, settings.density, settings.enabled) {
            onChange(settings.copy(density = it))
        }
        DanmakuChoiceRow("移动速度", DanmakuPrefs.SPEED_LABELS, settings.speed, settings.enabled) {
            onChange(settings.copy(speed = it))
        }
        Box(
            Modifier.align(Alignment.End).heightIn(min = 48.dp).clip(CircleShape)
                .clickable(onClickLabel = "恢复弹幕默认设置") {
                    onChange(DanmakuSettings(enabled = settings.enabled))
                }
                .testTag("player_danmaku_reset").padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("恢复默认设置", style = COUITheme.textStyles.bodyXS,
                color = COUITheme.colorScheme.labelOnColor.copy(alpha = .7f))
        }
    }
}

@Composable
private fun DanmakuChoiceRow(label: String, labels: List<String>, selected: Int, enabled: Boolean, onSelect: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val labelWidth = 74.dp * fontScale
        val choiceWidth = 48.dp * fontScale + 1.dp
        val inline = maxWidth - labelWidth >= choiceWidth * labels.size
        val title: @Composable (Modifier) -> Unit = { modifier ->
            Text(label, style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.labelOnColor.copy(alpha = if (enabled) .9f else .45f),
                modifier = modifier)
        }
        if (inline) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                title(Modifier.width(labelWidth))
                Column(Modifier.weight(1f).selectableGroup()) {
                    DanmakuChoiceStrip(label, labels, labels.indices.toList(), selected, enabled, onSelect)
                }
            }
        } else {
            val columns = (maxWidth / choiceWidth).toInt().coerceIn(1, labels.size)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                title(Modifier)
                Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (indices in labels.indices.chunked(columns)) {
                        DanmakuChoiceStrip(label, labels, indices, selected, enabled, onSelect)
                    }
                }
            }
        }
    }
}

@Composable
private fun DanmakuChoiceStrip(
    label: String,
    labels: List<String>,
    indices: List<Int>,
    selected: Int,
    enabled: Boolean,
    onSelect: (Int) -> Unit,
) {
    val choiceHaptics = rememberAppHaptics()
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).height(IntrinsicSize.Min).clip(CircleShape)
        .background(COUITheme.colorScheme.labelOnColor.copy(alpha = .12f))) {
        for ((column, index) in indices.withIndex()) {
            if (column > 0) {
                Box(Modifier.width(1.dp).fillMaxHeight()
                    .background(COUITheme.colorScheme.labelOnColor.copy(alpha = .16f)))
            }
            val active = index == selected
            // 选中态过渡（第十三轮）：底色与字色走 AppMotion.colorSpec 补间，不再瞬变；
            // 目标色与此前完全一致，只是换法变了。
            val segmentColor by animateColorAsState(
                targetValue = if (active) COUITheme.colorScheme.primary.copy(alpha = .92f) else Color.Transparent,
                animationSpec = AppMotion.colorSpec(), label = "danmakuChoiceSegment",
            )
            val segmentTextColor by animateColorAsState(
                targetValue = when {
                    active -> COUITheme.colorScheme.onPrimary
                    enabled -> COUITheme.colorScheme.labelOnColor.copy(alpha = .72f)
                    else -> COUITheme.colorScheme.labelOnColor.copy(alpha = .32f)
                },
                animationSpec = AppMotion.colorSpec(), label = "danmakuChoiceText",
            )
            Box(Modifier.weight(1f).fillMaxHeight().testTag("player_danmaku_choice_${label}_$index")
                .background(segmentColor)
                .selectable(selected = active, enabled = enabled, role = Role.RadioButton) { choiceHaptics(AppHaptic.Tap); onSelect(index) }
                .padding(horizontal = 4.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                Text(labels[index], style = COUITheme.textStyles.bodyXS, color = segmentTextColor,
                    fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}
