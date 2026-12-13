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
import androidx.compose.foundation.layout.PaddingValues
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.basic.CardListPosition
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Messages
import io.github.suqi8.coui.kmp.icon.extended.Tune
import io.github.suqi8.coui.kmp.basic.SegmentButton
import io.github.suqi8.coui.kmp.basic.SegmentButtonDefaults
import io.github.suqi8.coui.kmp.preference.WindowDropdownPreference
import io.github.suqi8.coui.kmp.basic.TextButton
import androidx.compose.ui.semantics.clearAndSetSemantics
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.SwitchDefaults
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.Chip
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldDefaults
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.ImeAction

/** 弹幕开关与设置的图标入口，尺寸刚好贴在倍速左边，横竖屏一致。 */
@Composable
internal fun DanmakuControl(enabled: Boolean, onToggle: () -> Unit, onSettings: () -> Unit, modifier: Modifier = Modifier) {
    // COUI 第二十轮（B6）：两个入口改 COUI IconButton（扁平、无材质——COUI 默认的玻璃材质按页面底色
    // 设计，压在视频上会发灰）。开关的 32dp 圆底色沿用原值；外圈 48dp 只接住擦边点击，不画按压。
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        val toggleLabel = if (enabled) "关闭弹幕" else "开启弹幕"
        Box(Modifier.size(48.dp)
            .clickable(interactionSource = null, indication = null, onClickLabel = toggleLabel, role = Role.Button, onClick = onToggle)
            .testTag("player_danmaku")
            .semantics { contentDescription = toggleLabel },
            contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(32.dp).clearAndSetSemantics { },
                material = false,
                backgroundColor = if (enabled) COUITheme.colorScheme.primary.copy(alpha = .22f)
                    else COUITheme.colorScheme.labelOnColor.copy(alpha = .10f),
                cornerRadius = 16.dp,
                minWidth = 32.dp,
                minHeight = 32.dp,
            ) {
                // COUI 第二十二轮：自绘「弹」字气泡换成 COUI Messages；开 / 关仍由主题色底 + 图标色区分
                // （COUI 没有带斜杠的关闭态图标）。
                Icon(COUIIcons.Messages, contentDescription = null,
                    tint = if (enabled) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelOnColor.copy(alpha = .6f),
                    modifier = Modifier.size(19.dp))
            }
        }
        IconButton(
            onClick = onSettings,
            modifier = Modifier.size(48.dp)
                .testTag("player_danmaku_settings")
                .semantics { contentDescription = "弹幕设置" },
            material = false,
            cornerRadius = 24.dp,
            minWidth = 48.dp,
            minHeight = 48.dp,
        ) {
            Icon(COUIIcons.Tune, contentDescription = null, tint = COUITheme.colorScheme.labelOnColor.copy(alpha = .82f),
                modifier = Modifier.size(19.dp))
        }
    }
}

/** 弹幕设置：每行一个 COUI 分段按钮，空间不足时分段换到标题下方，在小屏幕上垂直滚动。 */
@Composable
internal fun DanmakuSettingsPanel(
    settings: DanmakuSettings,
    onChange: (DanmakuSettings) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    // 上游 v0.9.x：显示样式 / 屏蔽词两个分区；放进已经能纵向滚动的容器时传 scrollable = false。
    var blocklistTab by rememberSaveable { mutableStateOf(false) }
    val scroll = if (scrollable) Modifier.couiVerticalScroll(rememberScrollState()) else Modifier
    Column(modifier.fillMaxWidth().then(scroll).testTag("player_danmaku_panel"),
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip(selected = !blocklistTab, onClick = { blocklistTab = false }, label = "显示样式",
                modifier = Modifier.testTag("player_danmaku_tab_style"))
            Chip(selected = blocklistTab, onClick = { blocklistTab = true },
                label = if (settings.blockedWords.isEmpty()) "屏蔽词" else "屏蔽词 ${settings.blockedWords.size}",
                modifier = Modifier.testTag("player_danmaku_tab_block"))
        }
        if (blocklistTab) {
            DanmakuBlocklistSection(settings.blockedWords, settings.enabled) { onChange(settings.copy(blockedWords = it)) }
            return@Column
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
        // COUI 第十九轮：COUI 无底色 TextButton（面板在视频上，文字仍用白色 70%）；48dp 点击高度、内边距、字号沿用原值。
        TextButton(
            text = "恢复默认设置",
            // 只重置显示参数，开关和屏蔽词保持用户当前的选择（上游同款）。
            onClick = { onChange(DanmakuSettings(enabled = settings.enabled, blockedWords = settings.blockedWords)) },
            modifier = Modifier.align(Alignment.End).testTag("player_danmaku_reset"),
            minWidth = 0.dp,
            minHeight = 48.dp,
            colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .7f)),
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            textStyle = COUITheme.textStyles.bodyXS,
            materialBackdrop = false,
        )
    }
}

/**
 * COUI 第二十轮（B3）：一行设置 = 标题 + COUI [SegmentButton]（ColorOS 分段按钮，滑块拖动 / 按压形变 /
 * 触感都是库自带），取代手绘分段条。宽度按 COUI 分段最小宽度（[SegmentButtonDefaults.SegmentMinWidth]
 * 52dp，随字体缩放）判断：放得下标题 + 全部分段就同排；放不下就标题在上、分段整行；连整行都放
 * 不下（极窄窗口 / 超大字体）时不挤压截断，改用 COUI 下拉选择行 [WindowDropdownPreference]——用
 * Window 变体，因为竖屏时本面板在 WindowBottomSheet 自己的窗口里，Overlay 弹层会被压在它下面。
 * 播放器固定深色主题，分段用 COUI 默认深色配色；弹幕关闭时分段文字降到 disabled 色（COUI
 * SegmentButton 的 enabled=false 只拦触摸、不改外观）。
 */
@Composable
private fun DanmakuChoiceRow(label: String, labels: List<String>, selected: Int, enabled: Boolean, onSelect: (Int) -> Unit) {
    val choiceHaptics = rememberAppHaptics()
    val select: (Int) -> Unit = { index -> if (index != selected) { choiceHaptics(AppHaptic.Tap); onSelect(index) } }
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("player_danmaku_choice_$label")) {
        val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val labelWidth = 74.dp * fontScale
        val segmentsWidth = SegmentButtonDefaults.SegmentMinWidth * fontScale * labels.size + SegmentButtonDefaults.Padding * 2
        val titleColor = COUITheme.colorScheme.labelOnColor.copy(alpha = if (enabled) .9f else .45f)
        val title: @Composable (Modifier) -> Unit = { modifier ->
            Text(label, style = COUITheme.textStyles.bodyS, color = titleColor, modifier = modifier)
        }
        val segments: @Composable (Modifier) -> Unit = { modifier ->
            val textColor = if (enabled) COUITheme.colorScheme.labelPrimary else COUITheme.colorScheme.disabledNeutral
            SegmentButton(
                items = labels,
                selectedIndex = selected,
                onSelectedIndexChange = select,
                modifier = modifier,
                enabled = enabled,
                hapticFeedbackEnabled = false,
                responsiveWidthEnabled = false,
                colors = SegmentButtonDefaults.segmentButtonColors(selectedTextColor = textColor, unselectedTextColor = textColor),
            )
        }
        when {
            maxWidth - labelWidth >= segmentsWidth -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                title(Modifier.width(labelWidth))
                segments(Modifier.weight(1f))
            }
            maxWidth >= segmentsWidth -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                title(Modifier)
                segments(Modifier.fillMaxWidth())
            }
            else -> WindowDropdownPreference(
                items = labels,
                selectedIndex = selected,
                title = label,
                titleColor = BasicComponentDefaults.titleColor(color = titleColor),
                insideMargin = PaddingValues(vertical = 10.dp),
                cardListPosition = CardListPosition.None,
                enabled = enabled,
                onSelectedIndexChange = select,
            )
        }
    }
}

/**
 * 弹幕屏蔽词（上游 DanmakuBlocklistTab 的 COUI 版）：COUI 线框输入框 + 无底色「添加」按钮，
 * 已添加的词是可单个关闭的 COUI Chip。解析、去重和上限都走上游 [DanmakuPrefs]。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DanmakuBlocklistSection(words: List<String>, enabled: Boolean, onChange: (List<String>) -> Unit) {
    val onColor = COUITheme.colorScheme.labelOnColor
    val input = rememberTextFieldState()
    val canAdd = input.text.isNotBlank() && words.size < DanmakuPrefs.MAX_BLOCKED_WORDS
    val add = {
        val parsed = DanmakuPrefs.parseBlockedInput(input.text.toString())
        if (parsed.isNotEmpty()) {
            onChange(DanmakuPrefs.normalizeBlockedWords(words + parsed))
            input.clearText()
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(
                state = input,
                modifier = Modifier.weight(1f).testTag("player_danmaku_block_input"),
                backgroundMode = TextFieldMode.Line,
                colors = TextFieldDefaults.textFieldColors(labelColor = onColor.copy(alpha = .5f),
                    unfocusedBorderColor = onColor.copy(alpha = .24f)),
                label = "输入关键词，逗号分隔可批量添加",
                inputTransformation = androidx.compose.foundation.text.input.InputTransformation.maxLength(120),
                textStyle = COUITheme.textStyles.bodyS.copy(color = onColor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = { add() },
                lineLimits = TextFieldLineLimits.SingleLine,
            )
            TextButton(
                text = "添加",
                onClick = add,
                enabled = canAdd,
                modifier = Modifier.testTag("player_danmaku_block_add"),
                minWidth = 0.dp,
                minHeight = 40.dp,
                colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.primary),
                insideMargin = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                textStyle = COUITheme.textStyles.bodyS,
                materialBackdrop = false,
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("已添加 ${words.size}/${DanmakuPrefs.MAX_BLOCKED_WORDS}", Modifier.weight(1f),
                color = onColor.copy(alpha = if (enabled) .7f else .45f), style = COUITheme.textStyles.bodyXS)
            if (words.isNotEmpty()) TextButton(
                text = "清空",
                onClick = { onChange(emptyList()) },
                modifier = Modifier.testTag("player_danmaku_block_clear"),
                minWidth = 0.dp,
                minHeight = 36.dp,
                colors = ButtonDefaults.textButtonColorsBorderless(textColor = onColor.copy(alpha = .7f)),
                insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                textStyle = COUITheme.textStyles.bodyXS,
                materialBackdrop = false,
            )
        }
        if (words.isEmpty()) {
            Text("包含屏蔽词的弹幕会自动隐藏，不区分大小写，最多 ${DanmakuPrefs.MAX_BLOCKED_WORDS} 条。",
                color = onColor.copy(alpha = .5f), style = COUITheme.textStyles.bodyXS)
        } else {
            FlowRow(Modifier.fillMaxWidth().testTag("player_danmaku_block_list"),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                words.forEach { word ->
                    Chip(selected = false, onClick = { onChange(words.filterNot { it == word }) }, label = word,
                        onClose = { onChange(words.filterNot { it == word }) })
                }
            }
        }
    }
}
