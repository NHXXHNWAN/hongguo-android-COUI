// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hongguo.android.ui.coui.couiVerticalScroll
import io.github.suqi8.coui.kmp.basic.Badge
import io.github.suqi8.coui.kmp.basic.BadgeDefaults
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Chip
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Stepper
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Redo
import io.github.suqi8.coui.kmp.icon.extended.Hide
import io.github.suqi8.coui.kmp.icon.extended.Messages
import io.github.suqi8.coui.kmp.icon.extended.Music
import io.github.suqi8.coui.kmp.icon.extended.Timer
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.RadioButtonLocation
import io.github.suqi8.coui.kmp.preference.RadioButtonPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import java.util.Locale

/*
 * COUI 第二十一轮：播放器「更多」面板（上游 PlayerMoreSheet）改用 COUI 组件。
 *
 * 面板只出现在播放器里：竖屏是 WindowBottomSheet，横屏全屏是 PlayerSidePanel，两者都在
 * HongguoTheme(dark = true) 之下，所以这里一律用 COUI 主题色槽（labelPrimary / labelSecondary /
 * primary / card…），在视频上的深色面板里自然是 COUI 深色值；不再写死橙色和白色透明度。
 * 结构照 ColorOS 底部面板：标题行（返回 / 标题 / 关闭）+ 圆角卡片分组 + Preference 行。
 */

internal enum class PlayerMoreSubview {
    MAIN,
    TIMER,
    TIMER_CUSTOM,
    DANMAKU,
}

private val MoreQualityOrder = listOf("", "1080p", "720p", "480p")

private fun moreQualityHint(quality: String): String = when (quality.lowercase(Locale.ROOT)) {
    "1080p" -> "超清画质 · 细节更锐利"
    "720p" -> "高清均衡 · 兼顾流量"
    "480p" -> "标清省流 · 弱网更稳"
    else -> "智能匹配当前网络"
}

private fun moreQualityShortLabel(quality: String): String =
    if (quality.isEmpty()) "自动" else quality.uppercase(Locale.ROOT)

@Composable
internal fun PlayerMoreContent(
    state: HongguoUiState,
    holdSpeed: Float,
    pipSupported: Boolean,
    portraitImmersive: Boolean = false,
    isPortrait: Boolean = true,
    subview: PlayerMoreSubview,
    onSubviewChange: (PlayerMoreSubview) -> Unit,
    onSelectQuality: (String) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleBackgroundPlayback: () -> Unit,
    onToggleAutoPlayNext: () -> Unit,
    onEnterPiP: () -> Unit,
    onCleanScreen: () -> Unit,
    onSleepTimerOff: () -> Unit,
    onSleepTimerEndOfEpisode: () -> Unit,
    onSleepTimerPreset: (Int) -> Unit,
    onSleepTimerCustomDuration: (Int, Int) -> Unit,
    onSleepTimerCustomClock: (Int, Int) -> Unit,
    onSleepTimerFinishEpisodeChange: (Boolean) -> Unit,
    onChangeDanmaku: (com.hongguo.android.danmaku.DanmakuSettings) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    downloadedCount: Int = 0,
    onOpenDownload: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // COUI 滚动：COUI 惯性 + 短内容回弹（与弹幕面板同一套 couiVerticalScroll）。
            .couiVerticalScroll(rememberScrollState())
            .testTag("player_more_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (subview) {
            PlayerMoreSubview.MAIN -> MoreMainView(
                state = state,
                holdSpeed = holdSpeed,
                pipSupported = pipSupported,
                portraitImmersive = portraitImmersive,
                isPortrait = isPortrait,
                onOpenTimer = { onSubviewChange(PlayerMoreSubview.TIMER) },
                onOpenDanmaku = { onSubviewChange(PlayerMoreSubview.DANMAKU) },
                onSelectQuality = onSelectQuality,
                onSelectSpeed = onSelectSpeed,
                onToggleBackgroundPlayback = onToggleBackgroundPlayback,
                onToggleAutoPlayNext = onToggleAutoPlayNext,
                onEnterPiP = onEnterPiP,
                onCleanScreen = onCleanScreen,
                downloadedCount = downloadedCount,
                onOpenDownload = onOpenDownload,
                onDismiss = onDismiss,
            )
            PlayerMoreSubview.TIMER -> MoreTimerView(
                sleepTimer = state.sleepTimer,
                onBack = { onSubviewChange(PlayerMoreSubview.MAIN) },
                onOff = onSleepTimerOff,
                onEndOfEpisode = onSleepTimerEndOfEpisode,
                onPreset = onSleepTimerPreset,
                onOpenCustom = { onSubviewChange(PlayerMoreSubview.TIMER_CUSTOM) },
                onFinishEpisodeChange = onSleepTimerFinishEpisodeChange,
            )
            PlayerMoreSubview.TIMER_CUSTOM -> MoreTimerCustomView(
                onBack = { onSubviewChange(PlayerMoreSubview.TIMER) },
                onApplyDuration = { h, m ->
                    onSleepTimerCustomDuration(h, m)
                    onSubviewChange(PlayerMoreSubview.TIMER)
                },
                onApplyClock = { h, m ->
                    onSleepTimerCustomClock(h, m)
                    onSubviewChange(PlayerMoreSubview.TIMER)
                },
            )
            PlayerMoreSubview.DANMAKU -> MoreDanmakuView(
                settings = state.danmaku,
                onBack = { onSubviewChange(PlayerMoreSubview.MAIN) },
                onChange = onChangeDanmaku,
                onDismiss = onDismiss,
            )
        }
    }
}

// ---- 共用的 COUI 小件 ----

/** 面板里的圆形图标按钮：COUI IconButton，不开玻璃材质（播放器没有背景层可采样，开了会在视频上发灰）。 */
@Composable
private fun MoreIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = description },
        material = false,
        backgroundColor = COUITheme.colorScheme.container8,
        minWidth = 36.dp,
        minHeight = 36.dp,
        cornerRadius = 18.dp,
    ) {
        Icon(icon, contentDescription = null, tint = COUITheme.colorScheme.labelSecondary, modifier = Modifier.size(18.dp))
    }
}

/**
 * 二级视图的标题行，照 COUI 底部面板标题栏：左返回、标题居中、右侧放状态或操作。
 * 左右两侧等宽占位，标题始终在正中。
 */
@Composable
private fun MoreSubviewHeader(
    title: String,
    onBack: () -> Unit,
    end: @Composable () -> Unit = { Spacer(Modifier.width(36.dp)) },
) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        MoreIconButton(COUIIcons.Back, "返回", onBack, Modifier.align(Alignment.CenterStart))
        Text(
            title,
            style = COUITheme.textStyles.headlineXS,
            color = COUITheme.colorScheme.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 96.dp),
        )
        Box(Modifier.align(Alignment.CenterEnd)) { end() }
    }
}

/** 选择类胶囊：COUI Chip（可选中、按压缩放、选中色补间都由库负责），等分整行宽度。 */
@Composable
private fun MoreChoiceChip(
    text: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Chip(
        selected = selected,
        onClick = onClick,
        label = text,
        modifier = modifier.testTag(tag),
        minWidth = 0.dp,
        insideMargin = PaddingValues(horizontal = 4.dp),
    )
}

/** 卡片里「标题 + 右侧说明」一行。 */
@Composable
private fun MoreCardTitle(title: String, hint: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = COUITheme.textStyles.bodyM, fontWeight = FontWeight.Medium, color = COUITheme.colorScheme.labelPrimary)
        Text(hint, style = COUITheme.textStyles.bodyXS, color = COUITheme.colorScheme.labelSecondary,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp))
    }
}

private val MoreCardPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

// ---- 主视图 ----

@Composable
private fun MoreMainView(
    state: HongguoUiState,
    holdSpeed: Float,
    pipSupported: Boolean,
    portraitImmersive: Boolean,
    isPortrait: Boolean,
    onOpenTimer: () -> Unit,
    onOpenDanmaku: () -> Unit,
    onSelectQuality: (String) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleBackgroundPlayback: () -> Unit,
    onToggleAutoPlayNext: () -> Unit,
    onEnterPiP: () -> Unit,
    onCleanScreen: () -> Unit,
    downloadedCount: Int,
    onOpenDownload: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val summary = buildString {
        append(if (state.offlinePlayback) "离线播放" else moreQualityShortLabel(state.playbackQuality))
        append(" · ")
        append(playbackSpeedLabel(state.effectivePlaybackSpeed))
        if (state.sleepTimer.isActive) append(" · 定时")
    }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("更多设置", style = COUITheme.textStyles.headlineXS, color = COUITheme.colorScheme.labelPrimary)
            Text(summary, style = COUITheme.textStyles.bodyXS, color = COUITheme.colorScheme.labelSecondary, maxLines = 1)
        }
        MoreIconButton(COUIIcons.Close, "关闭更多设置", onDismiss)
    }

    // 3×2 快捷开关：COUI Button（胶囊、COUI 按压遮罩与缩放）；开启态用主题色半透明底 + 主题色字。
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MoreActionTile(
                icon = COUIIcons.Timer,
                label = state.sleepTimer.badgeText ?: "定时关闭",
                active = state.sleepTimer.isActive,
                tag = "player_more_sleep_timer",
                modifier = Modifier.weight(1f),
                onClick = onOpenTimer,
            )
            MoreActionTile(
                icon = COUIIcons.Music,
                label = if (state.backgroundPlayback) "后台已开" else "后台播放",
                active = state.backgroundPlayback,
                tag = "player_more_background_playback",
                modifier = Modifier.weight(1f),
                onClick = onToggleBackgroundPlayback,
            )
            MoreActionTile(
                icon = AppIcons.PictureInPicture, // COUI 2.1.0 没有画中画图标，保留
                label = "小窗播放",
                active = false,
                enabled = pipSupported,
                tag = "player_more_pip",
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onEnterPiP() },
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MoreActionTile(
                icon = COUIIcons.Messages,
                label = "弹幕设置",
                active = false,
                showDot = state.danmaku.enabled,
                tag = "player_more_danmaku_settings",
                modifier = Modifier.weight(1f),
                onClick = onOpenDanmaku,
            )
            MoreActionTile(
                icon = COUIIcons.Hide,
                label = if (isPortrait) (if (portraitImmersive) "退出沉浸" else "竖屏沉浸") else "清屏播放",
                active = isPortrait && portraitImmersive,
                tag = "player_more_clean_screen",
                modifier = Modifier.weight(1f),
                onClick = { onDismiss(); onCleanScreen() },
            )
            MoreActionTile(
                icon = COUIIcons.Redo,
                label = if (state.autoPlayNext) "自动连播" else "连播已关",
                active = state.autoPlayNext,
                tag = "player_more_auto_next",
                modifier = Modifier.weight(1f),
                onClick = onToggleAutoPlayNext,
            )
        }
    }

    // 离线缓存入口：COUI 卡片 + ArrowPreference（右侧数值、COUI 箭头）。
    if (onOpenDownload != null && !state.offlinePlayback) {
        Card(Modifier.fillMaxWidth()) {
            ArrowPreference(
                title = "离线缓存剧集",
                modifier = Modifier.testTag("player_more_download"),
                startAction = {
                    Icon(COUIIcons.Download, contentDescription = null, tint = COUITheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp))
                },
                endActions = {
                    Text(
                        if (downloadedCount > 0) "已缓存 $downloadedCount 集" else "选择剧集下载",
                        style = COUITheme.textStyles.bodyS,
                        color = if (downloadedCount > 0) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelSecondary,
                    )
                },
                onClick = {
                    onDismiss()
                    onOpenDownload()
                },
            )
        }
    }

    // 清晰度：COUI 卡片 + 一排 COUI Chip。
    if (!state.offlinePlayback) Card(Modifier.fillMaxWidth(), insideMargin = MoreCardPadding) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MoreCardTitle("清晰度", moreQualityHint(state.playbackQuality))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MoreQualityOrder.forEach { quality ->
                    MoreChoiceChip(
                        text = moreQualityShortLabel(quality),
                        selected = state.playbackQuality == quality,
                        tag = "player_more_quality_${quality.ifEmpty { "auto" }}",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectQuality(quality) },
                    )
                }
            }
        }
    }

    // 倍速：COUI 卡片 + 4×2 COUI Chip，覆盖全部 8 档。
    Card(Modifier.fillMaxWidth(), insideMargin = MoreCardPadding) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MoreCardTitle("播放倍速", "长按画面临时 ${playbackSpeedLabel(holdSpeed)}")
            PlaybackSpeeds.chunked(4).forEach { rowSpeeds ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowSpeeds.forEach { speed ->
                        MoreChoiceChip(
                            text = playbackSpeedLabel(speed),
                            selected = state.effectivePlaybackSpeed == speed,
                            tag = "player_more_speed_${playbackSpeedLabel(speed)}",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectSpeed(speed) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDot: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val buttonColors = if (active) {
        ButtonDefaults.buttonColors(color = colors.containerThemeHalftone, contentColor = colors.primaryText)
    } else {
        ButtonDefaults.buttonColors(color = colors.container8, contentColor = colors.labelPrimary)
    }
    Box(modifier) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().testTag(tag),
            enabled = enabled,
            minWidth = 0.dp,
            minHeight = 44.dp,
            colors = buttonColors,
            insideMargin = PaddingValues(horizontal = 6.dp),
            material = ButtonMaterial.None,
            materialBackdrop = false,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = COUITheme.textStyles.bodyXS, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // 弹幕开启的提示点：COUI 点状 Badge（主题色，代替手绘圆点）。
        Badge(
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 10.dp),
            visible = showDot,
            colors = BadgeDefaults.badgeColors(containerColor = colors.primary),
        )
    }
}

// ---- 定时关闭 ----

@Composable
private fun MoreTimerView(
    sleepTimer: SleepTimerUiState,
    onBack: () -> Unit,
    onOff: () -> Unit,
    onEndOfEpisode: () -> Unit,
    onPreset: (Int) -> Unit,
    onOpenCustom: () -> Unit,
    onFinishEpisodeChange: (Boolean) -> Unit,
) {
    MoreSubviewHeader("定时关闭", onBack) {
        Text(
            sleepTimer.detailedStatusText,
            style = COUITheme.textStyles.bodyXS,
            color = if (sleepTimer.isActive) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelSecondary,
            fontWeight = if (sleepTimer.isActive) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.width(92.dp),
        )
    }

    // 单选列表：COUI Card + CardListGroup + RadioButtonPreference（单选钮在右，分隔线由库画）。
    Card(Modifier.fillMaxWidth()) {
        CardListGroup {
            item {
                TimerOptionRow("不开启", "持续播放，不自动暂停", sleepTimer.mode == SleepTimerMode.Off, onOff)
            }
            item {
                TimerOptionRow("播完本集关闭", "当前集播放结束后自动暂停", sleepTimer.mode == SleepTimerMode.EndOfEpisode, onEndOfEpisode)
            }
            SleepTimerRules.PRESET_MINUTES.forEach { mins ->
                item {
                    val desc = when (mins) {
                        15 -> "适合午休或睡前小听一会"
                        30 -> "睡前推荐时长"
                        else -> "完整连播约 20～30 集"
                    }
                    TimerOptionRow("$mins 分钟", desc, sleepTimer.activePresetMinutes == mins) { onPreset(mins) }
                }
            }
            item {
                val customActive = sleepTimer.customLabel != null
                val accent = COUITheme.colorScheme.primary
                ArrowPreference(
                    title = "自定义关闭时间",
                    modifier = Modifier.testTag("player_sleep_timer_custom"),
                    titleColor = if (customActive) BasicComponentDefaults.titleColor(color = accent) else BasicComponentDefaults.titleColor(),
                    summary = if (customActive) {
                        "已设定：${sleepTimer.customLabel}（剩余 ${SleepTimerRules.formatCountdown(sleepTimer.remainingSeconds)}）"
                    } else {
                        "自由选择倒计时长或指定时刻"
                    },
                    summaryColor = if (customActive) BasicComponentDefaults.summaryColor(color = accent) else BasicComponentDefaults.summaryColor(),
                    endActions = {
                        Text(
                            if (customActive) sleepTimer.customLabel.orEmpty() else "去设置",
                            style = COUITheme.textStyles.bodyS,
                            color = if (customActive) accent else COUITheme.colorScheme.labelSecondary,
                        )
                    },
                    onClick = onOpenCustom,
                )
            }
        }
    }

    // 「计时结束播完当前集再关闭」：COUI SwitchPreference。选了「播完本集关闭」时照旧淡化但仍可切换（行为不变）。
    val isEndOfEp = sleepTimer.mode == SleepTimerMode.EndOfEpisode
    Card(Modifier.fillMaxWidth().alpha(if (isEndOfEp) 0.45f else 1f)) {
        SwitchPreference(
            checked = sleepTimer.finishCurrentEpisodeAfterCountdown,
            onCheckedChange = onFinishEpisodeChange,
            title = "计时结束播完当前集再关闭",
            modifier = Modifier.testTag("player_sleep_timer_finish_episode"),
            summary = when {
                isEndOfEp -> "当前已选「播完本集关闭」，无需叠加"
                sleepTimer.finishCurrentEpisodeAfterCountdown -> "倒计时归零后，等该集播完再自动暂停"
                else -> "倒计时归零后立即暂停播放"
            },
        )
    }

    Text(
        "到时或播完本集后自动暂停并保存当前进度；若开启了「后台播放」会同步停止音频。",
        style = COUITheme.textStyles.bodyXS,
        color = COUITheme.colorScheme.labelTertiary,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun TimerOptionRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    RadioButtonPreference(
        title = title,
        selected = selected,
        onClick = onClick,
        summary = subtitle,
        radioButtonLocation = RadioButtonLocation.End,
    )
}

// ---- 自定义关闭时间 ----

@Composable
private fun MoreTimerCustomView(
    onBack: () -> Unit,
    onApplyDuration: (Int, Int) -> Unit,
    onApplyClock: (Int, Int) -> Unit,
) {
    var useClock by remember { mutableStateOf(false) }
    var durHours by remember { mutableIntStateOf(0) }
    var durMinutes by remember { mutableIntStateOf(45) }
    var clockHour by remember { mutableIntStateOf(23) }
    var clockMinute by remember { mutableIntStateOf(30) }

    MoreSubviewHeader("自定义关闭时间", onBack)

    // 方式切换：两枚 COUI Chip 等分（保留各自 testTag）。
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MoreChoiceChip("按倒计时长", !useClock, "player_custom_timer_duration", Modifier.weight(1f)) { useClock = false }
        MoreChoiceChip("按指定时刻", useClock, "player_custom_timer_clock", Modifier.weight(1f)) { useClock = true }
    }

    val durClamped = SleepTimerRules.clampCustomDuration(durHours, durMinutes)
    val clockPreview = SleepTimerRules.clockDeadline(
        nowWallMs = System.currentTimeMillis(),
        nowElapsedMs = 0L,
        hour = clockHour,
        minute = clockMinute,
    )
    val clockRemMins = (clockPreview.remainingSeconds / 60).coerceAtLeast(1)
    val clockRemStr = if (clockRemMins >= 60) "${clockRemMins / 60} 小时 ${clockRemMins % 60} 分钟" else "$clockRemMins 分钟"

    if (!useClock) {
        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // COUI Stepper。边界照旧：小时 0–5，5 小时时分钟归零，0 小时 0 分时补到 5 分。
                    MoreStepper(
                        label = "小时",
                        value = durHours,
                        minValue = 0,
                        maxValue = 5,
                        onValueChange = { next ->
                            durHours = next
                            if (durHours == 0 && durMinutes == 0) durMinutes = 5
                            if (durHours == 5) durMinutes = 0
                        },
                        modifier = Modifier.weight(1f),
                    )
                    // 分钟按 5 分一档，越界时由 clampCustomDuration 进位/借位（与原来的 ± 逻辑一致），
                    // 所以 Stepper 自己的上下限放宽一档，按钮不会提前变灰。
                    MoreStepper(
                        label = "分钟",
                        value = durMinutes,
                        minValue = -5,
                        maxValue = 60,
                        step = 5,
                        onValueChange = { next ->
                            val clamped = SleepTimerRules.clampCustomDuration(durHours, durMinutes + (if (next < durMinutes) -5 else 5))
                            durHours = clamped.hours; durMinutes = clamped.minutes
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Triple(0, 20, "20分"), Triple(0, 45, "45分"), Triple(1, 30, "1.5小时"), Triple(2, 0, "2小时")).forEach { (h, m, label) ->
                        MoreChoiceChip(label, durHours == h && durMinutes == m, "player_custom_timer_quick_${h}_$m", Modifier.weight(1f)) {
                            durHours = h; durMinutes = m
                        }
                    }
                }
            }
        }
    } else {
        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // 时、分都循环（23 → 0、55 → 下一小时），上下限各放宽一档，按钮始终可点。
                    MoreStepper(
                        label = "时",
                        value = clockHour,
                        minValue = -1,
                        maxValue = 24,
                        onValueChange = { next -> clockHour = (next + 24) % 24 },
                        modifier = Modifier.weight(1f),
                    )
                    MoreStepper(
                        label = "分",
                        value = clockMinute,
                        minValue = -5,
                        maxValue = 60,
                        step = 5,
                        onValueChange = { next ->
                            val total = (clockHour * 60 + clockMinute + (if (next < clockMinute) -5 else 5) + 1440) % 1440
                            clockHour = total / 60; clockMinute = total % 60
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    "将在 ${clockPreview.label} 暂停（约 ${clockRemStr}后）",
                    style = COUITheme.textStyles.bodyXS,
                    color = COUITheme.colorScheme.labelSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    val durText = if (durClamped.hours > 0) {
        "${durClamped.hours} 小时${if (durClamped.minutes > 0) " ${durClamped.minutes} 分钟" else ""}"
    } else {
        "${durClamped.totalMinutes} 分钟"
    }
    // 确认：COUI 主色实心大按钮（代替手绘渐变条）。
    TextButton(
        text = if (!useClock) "确认开启（${durText}后关闭）" else "确认开启（${clockPreview.label} 关闭）",
        onClick = {
            if (!useClock) onApplyDuration(durHours, durMinutes)
            else onApplyClock(clockHour, clockMinute)
        },
        modifier = Modifier.fillMaxWidth().testTag("player_sleep_timer_custom_confirm"),
        minWidth = 0.dp,
        colors = ButtonDefaults.textButtonColorsPrimary(),
        material = ButtonMaterial.None,
        materialBackdrop = false,
    )
}

/** 标签 + COUI Stepper，居中竖排。 */
@Composable
private fun MoreStepper(
    label: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = COUITheme.textStyles.bodyXS, color = COUITheme.colorScheme.labelSecondary)
        Stepper(value = value, onValueChange = onValueChange, minValue = minValue, maxValue = maxValue, step = step)
    }
}

// ---- 弹幕设置 ----

@Composable
private fun MoreDanmakuView(
    settings: com.hongguo.android.danmaku.DanmakuSettings,
    onBack: () -> Unit,
    onChange: (com.hongguo.android.danmaku.DanmakuSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    MoreSubviewHeader("弹幕设置", onBack) {
        TextButton(
            text = "完成",
            onClick = onDismiss,
            minWidth = 0.dp,
            minHeight = 36.dp,
            colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.primary),
            insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            textStyle = COUITheme.textStyles.bodyM,
            material = ButtonMaterial.None,
            materialBackdrop = false,
        )
    }
    DanmakuSettingsPanel(settings, onChange, scrollable = false)
}
