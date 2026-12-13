package com.hongguo.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.IntentSlider
import io.github.suqi8.coui.kmp.basic.IntentSliderDefaults
import io.github.suqi8.coui.kmp.basic.IntentSliderPlaybackState
import io.github.suqi8.coui.kmp.basic.IntentSliderSize
import io.github.suqi8.coui.kmp.basic.Slider
import io.github.suqi8.coui.kmp.basic.SliderDefaults
import io.github.suqi8.coui.kmp.theme.COUITheme

internal val PlaybackSpeeds = listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f, 2.5f, 3f)

internal fun playbackSpeedLabel(speed: Float): String = "${speed.toString().removeSuffix(".0")}×"

internal val PlaybackQualities = listOf("", "480p", "720p", "1080p")

internal fun playbackQualityLabel(quality: String): String = quality.ifEmpty { "自动" }

/** Notice when a manually chosen quality had to fall back to a nearby available track. */
internal fun qualityFallbackNotice(requested: String, actualDefinition: String): String? {
    if (requested.isEmpty() || actualDefinition.isBlank()) return null
    val wantedPx = com.hongguo.api.service.AppSource.pixelsOf(requested)
    val actualPx = com.hongguo.api.service.AppSource.pixelsOf(actualDefinition)
    if (wantedPx <= 0 || actualPx <= 0 || kotlin.math.abs(actualPx - wantedPx) <= 48) return null
    val display = if (actualDefinition.matches(Regex("\\d+"))) "${actualDefinition}p" else actualDefinition
    return "本集无 $requested，已自动切换为 $display"
}

/**
 * 播放进度条（COUI Slider）。
 *
 * COUI Slider 没有自定义 thumb / track 的槽位，也没有缓冲层：进度用主题 primary，轨道与拇指用
 * labelOnColor（半透明）——进度条画在黑色视频面上，labelOnColor 在深浅主题下都是白色，所以
 * 不用 sliderBackground（浅色主题下它是深色，落在黑面上看不见）；拖动时轨道与拇指由 COUI 自己
 * 放大，带触觉反馈。拖动 / 松手 seek 的逻辑不变。
 *
 * 缓冲层（第十三轮补回，此前因 Slider 无槽位被拿掉）：在 Slider 之下垫一条同高（48dp 触摸
 * 区内垂直居中、4dp 厚）的轨道，已缓冲段用 labelOnColor .45 提亮——未播放区段的 Slider
 * 底色只有 .22 半透明，垫层的提亮段透出来就是缓冲进度；已播放段被 primary 前景盖住，
 * 不受影响。[bufferedFraction] 由调用点从播放器快照的 bufferedPositionMs 换算。
 */
@Composable
internal fun PlayerSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    bufferedFraction: Float = 0f,
    /**
     * 第二十六轮：竖屏改用 COUI 媒体进度条 [IntentSlider]（COUI 17 `COUIIntentSeekBar`），缓冲走它自带的
     * secondaryValue，不再垫自绘缓冲条。横屏暂不动（传 null 仍是下面的 Slider + 自绘缓冲层）。
     */
    mediaPlaybackState: IntentSliderPlaybackState? = null,
    /** IntentSlider 拖动时整条跟手的橡皮筋位移（像素），时间文字可随之移动（示例 MediaIntentSlider）。 */
    onDragHorizontalOffsetChange: ((Float) -> Unit)? = null,
) {
    if (mediaPlaybackState != null) {
        PlayerMediaSeekBar(value, onValueChange, onValueChangeFinished, enabled, modifier, bufferedFraction,
            mediaPlaybackState, onDragHorizontalOffsetChange)
        return
    }
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))) {
                Box(
                    Modifier.fillMaxWidth(bufferedFraction.coerceIn(0f, 1f)).fillMaxHeight()
                        .background(COUITheme.colorScheme.labelOnColor.copy(alpha = .45f)),
                )
            }
        }
        Slider(
        value = value.coerceIn(0f, 1f),
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics {
            if (!enabled) disabled()
            // The COUI accessibility action only changes the value. A player seek must commit too.
            setProgress { target ->
                if (!enabled) false
                else {
                    onValueChange(target.coerceIn(0f, 1f))
                    onValueChangeFinished()
                    true
                }
            }
        },
        colors = SliderDefaults.sliderColors(
            // 第二十三轮播放页重构：进度填充改白色（蓝色只表状态），未播放部分白 22%、缓冲白 45% 不变。
            foregroundColor = COUITheme.colorScheme.labelOnColor,
            disabledForegroundColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .3f),
            backgroundColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .22f),
            disabledBackgroundColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .22f),
            thumbColor = COUITheme.colorScheme.labelOnColor,
            disabledThumbColor = COUITheme.colorScheme.labelOnColor.copy(alpha = .35f),
        ),
        )
    }
}

/**
 * 竖屏播放进度条：COUI [IntentSlider]，写法照示例 app `IntentSliderDemo.kt` 的 MediaIntentSlider（:340–396）
 * 与 PausableIntentSlider（:296–315）：showThumb（暂停 / 触摸时冒出圆点）、followSystemTheme = false（视频上的
 * 固定白色配色 `fixedColors`）、size = Large（静止 6dp、按下 10dp）、playbackState、secondaryValue = 缓冲。
 * 没用 conicLight（锥光会把进度染成粉色并每帧画光，蓝 / 彩色只表状态的约定和流畅度红线都不允许），也没给
 * LocalMaterialBackdrop（把视频录进背景层要每帧多一次全屏绘制），所以背景是 COUI 的半透明白填充。
 *
 * IntentSlider 的轨道两端各内缩 [IntentSliderDefaults.HorizontalPadding]（14dp，圆点和橡皮筋会伸进去）；
 * 这里把整条向两边各撑出 14dp，让轨道起止与上方剧名、下方时间文字对齐。
 */
@Composable
private fun PlayerMediaSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    enabled: Boolean,
    modifier: Modifier,
    bufferedFraction: Float,
    playbackState: IntentSliderPlaybackState,
    onDragHorizontalOffsetChange: ((Float) -> Unit)?,
) {
    val inset = IntentSliderDefaults.HorizontalPadding
    IntentSlider(
        value = value.coerceIn(0f, 1f),
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        enabled = enabled,
        showThumb = true,
        followSystemTheme = false,
        playbackState = playbackState,
        secondaryValue = bufferedFraction.coerceIn(0f, 1f),
        onDragHorizontalOffsetChange = onDragHorizontalOffsetChange,
        size = IntentSliderSize.Large,
        modifier = modifier.fillMaxWidth()
            .layout { measurable, constraints ->
                val extra = (inset * 2).roundToPx()
                val width = if (constraints.hasBoundedWidth) constraints.maxWidth + extra else constraints.maxWidth
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                val outer = if (constraints.hasBoundedWidth) constraints.maxWidth else placeable.width
                layout(outer, placeable.height) { placeable.place(-(inset.roundToPx()), 0) }
            }
            .heightIn(min = 40.dp)
            .semantics {
                if (!enabled) disabled()
                // COUI 的无障碍 setProgress 只改值；播放器 seek 还要提交（同下方 Slider 版）。
                setProgress { target ->
                    if (!enabled) false
                    else {
                        onValueChange(target.coerceIn(0f, 1f))
                        onValueChangeFinished()
                        true
                    }
                }
            },
    )
}
