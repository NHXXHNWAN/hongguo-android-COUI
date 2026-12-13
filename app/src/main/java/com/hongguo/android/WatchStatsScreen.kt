// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.hongguo.android.ui.coui.CouiPageScaffold
import com.hongguo.android.ui.coui.couiVerticalScroll
import com.hongguo.android.ui.coui.isWideWindow
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ChevronBackward
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

/** Recheck on resume, at local midnight, and after clock or zone changes while the page stays open. */
@Composable
internal fun rememberWatchToday(store: WatchStatsStore): LocalDate {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val today by produceState(LocalDate.now(), lifecycle, store) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var lastDay: LocalDate? = null
            while (isActive) {
                val now = ZonedDateTime.now()
                val day = now.toLocalDate()
                if (lastDay != day) {
                    store.refresh(day)
                    value = day
                    lastDay = day
                }
                val midnight = day.plusDays(1).atStartOfDay(now.zone)
                delay(Duration.between(now, midnight).toMillis().coerceIn(1L, 60_000L))
            }
        }
    }
    return today
}

@Composable
internal fun WatchStatsScreen(store: WatchStatsStore, onBack: () -> Unit, television: Boolean = false) {
    val stats by store.state.collectAsStateWithLifecycle()
    WatchStatsContent(stats, rememberWatchToday(store), onBack, television)
}

/**
 * 观看统计（上游整页，第二十一轮改 COUI）。
 * 手机：fork 统一的 [CouiPageScaffold]（大标题折叠顶栏 + 返回键，内容从顶栏下方滚过）。
 * TV：保留上游的纯标题 + 遥控器交互（热力图整体一个焦点），只把组件和配色换成 COUI。
 */
@Composable
internal fun WatchStatsContent(
    stats: WatchStatsSnapshot,
    today: LocalDate,
    onBack: () -> Unit,
    television: Boolean = false,
) {
    val dates = remember(today) { watchHeatmapDates(today) }
    var picked by rememberSaveable(today) { mutableStateOf<Long?>(null) }
    val shown = picked?.let(LocalDate::ofEpochDay)?.takeIf { it in dates.first()..today } ?: today
    val onPick: (LocalDate) -> Unit = { picked = if (it == today) null else it.toEpochDay() }
    if (television) {
        Column(Modifier.fillMaxSize().background(COUITheme.colorScheme.background).testTag("watch_stats_screen")) {
            Text("观看统计", color = COUITheme.colorScheme.labelPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp))
            WatchStatsBody(stats, dates, today, shown, onPick, television = true, contentPadding = PaddingValues())
        }
    } else {
        CouiPageScaffold(
            title = "观看统计",
            modifier = Modifier.fillMaxSize().testTag("watch_stats_screen"),
            onBack = onBack,
            wide = isWideWindow(),
        ) { page ->
            WatchStatsBody(stats, dates, today, shown, onPick, television = false, contentPadding = page.contentPadding)
        }
    }
}

@Composable
private fun WatchStatsBody(
    stats: WatchStatsSnapshot,
    dates: List<LocalDate>,
    today: LocalDate,
    shown: LocalDate,
    onPick: (LocalDate) -> Unit,
    television: Boolean,
    contentPadding: PaddingValues,
) {
    val navClearance = LocalNavClearance.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val split = (television || isWideLayout()) && maxWidth >= 580.dp
        val padding = if (television) 22.dp else 16.dp
        // Reserve space for the header, legend and date controls above and below the seven rows.
        val gridWidth = if (split) {
            val cell = ((maxHeight - 188.dp) / 7f).coerceIn(14.dp, 28.dp)
            21.dp + cell * 16f
        } else 469.dp
        val heatmap: @Composable () -> Unit = {
            WatchHeatmap(stats, dates, today, shown, onPick, television, gridWidth)
        }
        if (split) {
            WarmTwoPane(
                left = {
                    Box(Modifier.padding(horizontal = padding, vertical = 8.dp)) {
                        WatchSummary(stats, today)
                    }
                },
                rightScroll = true,
                contentPadding = contentPadding,
                right = {
                    Box(Modifier.padding(start = padding, end = padding, top = 8.dp, bottom = 20.dp + navClearance)) {
                        heatmap()
                    }
                },
            )
        } else {
            Column(
                // 安全区属于滚动内容，顶栏可以在内容经过时模糊它。
                Modifier.fillMaxSize().couiVerticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .padding(start = padding, end = padding, top = 8.dp, bottom = 20.dp + navClearance),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                WatchSummary(stats, today)
                heatmap()
            }
        }
    }
}

private fun LocalDate.monthDay() = "${monthValue}月${dayOfMonth}日"
private fun LocalDate.weekday() = "周${"一二三四五六日"[dayOfWeek.value - 1]}"

/** 今日观看摘要：COUI [Card]（原来是带暖色渐变和描边的 Material Surface），分隔线是 COUI [HorizontalDivider]。 */
@Composable
private fun WatchSummary(stats: WatchStatsSnapshot, today: LocalDate) {
    val colors = COUITheme.colorScheme
    val todayMillis = stats.millisOn(today)
    val duration = if (todayMillis in 1_000L until 60_000L) "${todayMillis / 1_000}秒" else formatWatchDuration(todayMillis)
    val metrics = listOf(
        "本周" to formatWatchDuration(stats.weekMillis(today)),
        "连续观看" to "${stats.streakDays(today)} 天",
        "近 730 天" to formatWatchDuration(stats.totalMillis),
    )
    Card(modifier = Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("今日观看", Modifier.weight(1f), color = colors.labelPrimary, style = COUITheme.textStyles.bodyM,
                fontWeight = FontWeight.Medium)
            Text("${today.monthDay()} · ${today.weekday()}", color = colors.labelSecondary, style = COUITheme.textStyles.bodyXS)
        }
        Text(
            buildAnnotatedString {
                append(duration)
                for (match in Regex("[0-9]+").findAll(duration)) {
                    addStyle(SpanStyle(fontSize = 38.sp, fontWeight = FontWeight.Bold, color = colors.primaryText),
                        match.range.first, match.range.last + 1)
                }
            },
            modifier = Modifier.padding(top = 5.dp, bottom = 14.dp).testTag("watch_stats_today"),
            color = colors.labelPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 44.sp,
        )
        HorizontalDivider()
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 12.dp)) {
            if (maxWidth < 244.dp * LocalDensity.current.fontScale) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    metrics.forEach { (label, value) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, Modifier.weight(1f), color = colors.labelSecondary, style = COUITheme.textStyles.bodyXS)
                            Text(value, color = colors.labelPrimary, style = COUITheme.textStyles.bodyM, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    metrics.forEachIndexed { index, (label, value) ->
                        Column(Modifier.weight(if (index == 2) 1.35f else 1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(label, color = colors.labelSecondary, style = COUITheme.textStyles.bodyXS)
                            Text(value, color = colors.labelPrimary, style = COUITheme.textStyles.bodyM, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 观看热力图：方格本身是 COUI 没有的可视化（自绘保留），色阶取 COUI 主题主色的 5 档透明度，
 * 空格用 COUI container8；外层是 COUI [Card]，「回到今天」是 COUI 无底色 [TextButton]，
 * 前一天/后一天是 COUI [IconButton]。TV 获得焦点时卡片描 2dp 主题主色边。
 */
@Composable
private fun WatchHeatmap(
    stats: WatchStatsSnapshot,
    dates: List<LocalDate>,
    today: LocalDate,
    shown: LocalDate,
    onPick: (LocalDate) -> Unit,
    television: Boolean,
    gridWidth: Dp,
) {
    val scheme = COUITheme.colorScheme
    val accent = scheme.primary
    val empty = scheme.container8
    val colors = remember(accent, empty) {
        listOf(empty, accent.copy(alpha = .24f), accent.copy(alpha = .46f), accent.copy(alpha = .72f), accent)
    }
    // On TV the calendar is one focus target. The cursor moves by week horizontally and by day vertically.
    val focus = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    val remote = if (!television) Modifier else Modifier.focusRequester(focus)
        .onFocusChanged { focused = it.isFocused }
        .onPreviewKeyEvent {
            val event = it.nativeKeyEvent
            val target = when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> shown.minusWeeks(1)
                KeyEvent.KEYCODE_DPAD_RIGHT -> shown.plusWeeks(1)
                KeyEvent.KEYCODE_DPAD_UP -> shown.minusDays(1)
                KeyEvent.KEYCODE_DPAD_DOWN -> shown.plusDays(1)
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> today
                else -> return@onPreviewKeyEvent false
            }
            if (target < dates.first() && event.keyCode == KeyEvent.KEYCODE_DPAD_LEFT) return@onPreviewKeyEvent false
            if (event.action == KeyEvent.ACTION_DOWN && target in dates.first()..today) onPick(target)
            true
        }.focusable()
    val controls = if (television) Modifier.focusProperties { canFocus = false } else Modifier
    val focusRing = if (focused) Modifier.border(2.dp, accent, HeatmapCardShape) else Modifier
    Card(
        modifier = Modifier.fillMaxWidth().testTag("my_watch_heatmap").then(remote).then(focusRing),
        cornerRadius = HeatmapCardCorner,
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("观看热力图", Modifier.weight(1f), color = scheme.labelPrimary, style = COUITheme.textStyles.bodyL,
                fontWeight = FontWeight.SemiBold)
            if (shown == today) {
                Text("近 16 周", color = scheme.labelSecondary, style = COUITheme.textStyles.bodyXS)
            } else {
                TextButton(
                    text = "回到今天",
                    onClick = { onPick(today) },
                    modifier = controls.testTag("my_watch_heatmap_today"),
                    minWidth = 0.dp,
                    minHeight = 40.dp,
                    colors = ButtonDefaults.textButtonColorsBorderless(textColor = scheme.primaryText),
                    insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    textStyle = COUITheme.textStyles.buttonM,
                    materialBackdrop = false,
                )
            }
        }
        Column(Modifier.align(Alignment.CenterHorizontally).widthIn(max = gridWidth)) {
            HeatmapGrid(stats, dates, today, shown, colors, onPick, controls)
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${dates.first().monthDay()} – ${today.monthDay()}", Modifier.weight(1f), color = scheme.labelSecondary,
                style = COUITheme.textStyles.caption)
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("少", color = scheme.labelSecondary, style = COUITheme.textStyles.caption)
                colors.forEach { Box(Modifier.size(10.dp).background(it, RoundedCornerShape(2.dp))) }
                Text("多", color = scheme.labelSecondary, style = COUITheme.textStyles.caption)
            }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            val previous = shown > dates.first()
            val next = shown < today
            IconButton(
                onClick = { onPick(shown.minusDays(1)) }, enabled = previous,
                modifier = controls.testTag("my_watch_heatmap_previous"),
                material = false,
            ) {
                Icon(COUIIcons.ChevronBackward, "前一天",
                    tint = if (previous) scheme.labelSecondary else scheme.labelSecondary.copy(alpha = .3f))
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                val label = when (shown) {
                    today -> "今天"
                    today.minusDays(1) -> "昨天"
                    else -> shown.weekday()
                }
                Text("$label · ${shown.monthDay()}", color = scheme.labelSecondary, style = COUITheme.textStyles.bodyXS,
                    textAlign = TextAlign.Center)
                val millis = stats.millisOn(shown)
                Text(if (millis > 0L) formatWatchDuration(millis) else "未观看",
                    Modifier.testTag("my_watch_heatmap_day"), color = scheme.labelPrimary, fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold)
            }
            IconButton(
                onClick = { onPick(shown.plusDays(1)) }, enabled = next,
                modifier = controls.testTag("my_watch_heatmap_next"),
                material = false,
            ) {
                Icon(COUIIcons.ChevronForward, "后一天",
                    tint = if (next) scheme.labelSecondary else scheme.labelSecondary.copy(alpha = .3f))
            }
        }
    }
    LaunchedEffect(television) { if (television) focus.requestFocus() }
}

private val HeatmapCardCorner = 22.dp
private val HeatmapCardShape = RoundedCornerShape(HeatmapCardCorner)

@Composable
private fun HeatmapGrid(
    stats: WatchStatsSnapshot,
    dates: List<LocalDate>,
    today: LocalDate,
    shown: LocalDate,
    colors: List<Color>,
    onPick: (LocalDate) -> Unit,
    modifier: Modifier,
) {
    val scheme = COUITheme.colorScheme
    val weeks = dates.size / 7
    val labelWidth = 21.dp * LocalDensity.current.fontScale
    val months = remember(dates, today) { dates.withIndex().filter { it.value.dayOfMonth == 1 && it.value <= today } }
    // Anchor every label to the same column as the 1st. Clamp the last one to the right edge.
    Layout(
        modifier = Modifier.fillMaxWidth().padding(start = labelWidth, bottom = 5.dp),
        content = { months.forEach { Text("${it.value.monthValue}月", color = scheme.labelSecondary, style = COUITheme.textStyles.caption) } },
    ) { measurables, constraints ->
        val labels = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val width = constraints.maxWidth
        layout(width, labels.maxOfOrNull { it.height } ?: 0) {
            var edge = 0
            labels.forEachIndexed { index, label ->
                val x = (months[index].index / 7 * width / weeks).coerceAtMost(width - label.width)
                if (x >= edge) {
                    label.placeRelative(x, 0)
                    edge = x + label.width
                }
            }
        }
    }
    for (row in 0..6) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(labelWidth)) {
                if (row % 2 == 0) Text("一二三四五六日"[row].toString(), color = scheme.labelSecondary, style = COUITheme.textStyles.caption, lineHeight = 12.sp)
            }
            for (column in 0 until weeks) {
                val index = column * 7 + row
                val date = dates[index]
                val cell = Modifier.weight(1f).aspectRatio(1f).testTag("my_watch_heatmap_cell_$index")
                if (date > today) {
                    Spacer(cell)
                } else {
                    val millis = stats.millisOn(date)
                    val mark = if (date == shown) Modifier.border(1.3.dp, scheme.labelPrimary, RoundedCornerShape(5.dp)) else Modifier
                    Box(cell.then(modifier).clickable(role = Role.Button) { onPick(date) }
                        .semantics {
                            selected = date == shown
                            contentDescription = date.monthDay() + "，" +
                                if (millis > 0L) "观看${formatWatchDuration(millis)}" else "未观看"
                        }
                        .then(mark).padding(if (date == shown) 2.5.dp else 1.5.dp)
                        .background(colors[watchHeatLevel(millis)], RoundedCornerShape(3.dp)))
                }
            }
        }
    }
}
