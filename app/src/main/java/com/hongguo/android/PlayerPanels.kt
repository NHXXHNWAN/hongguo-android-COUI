package com.hongguo.android

import io.github.suqi8.coui.kmp.anim.COUIMoveEaseEasing
import io.github.suqi8.coui.kmp.anim.COUIEaseEasing
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.getValue
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.couiVerticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hongguo.android.ui.coui.panelBlur
import androidx.compose.ui.unit.Constraints
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.theme.LocalContentColor
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.math.roundToInt

/**
 * 播放器侧边面板 / 浮层胶囊的底色。第二十五轮：取 COUI 的 surface（播放器固定深色主题下为不透明 #1E1E1E，
 * 与 BottomSheetDefaults.backgroundColor() 同一个槽位）。原来取 cardBackground——深色主题里它是
 * 0x1AFFFFFF（10% 白），直接用时几乎全透明，`.copy(alpha = .9f)` 又把它变成 90% 白，拖动预览、提示、
 * 横屏侧面板因此成了白底白字。
 */
internal val PlayerPopoverShape = SquircleShape(20.dp)
internal val PlayerPanelRadius = 24.dp

internal val PlayerPanelColor: Color
    @Composable get() = COUITheme.colorScheme.surface

/**
 * Full screen: 选集 and 收藏 slide in from the right edge over half the picture, and the drama's details from the
 * left ([fromStart]), next to the title that opens them. A bottom sheet there only had half the screen's height to
 * show. The rest of the picture dims; a tap on it or back closes the panel.
 * Drawn inside the player, not in its own window, so the hidden system bars stay hidden.
 * [contentColor] defaults to white: the panels sit over the black video in both themes, so
 * their default text/icons are labelOnColor-white, not the theme's labelPrimary.
 */
@Composable
internal fun PlayerSidePanel(visible: Boolean, onDismiss: () -> Unit, tag: String, fromStart: Boolean = false,
                             dim: Boolean = true, containerColor: Color = PlayerPanelColor.copy(alpha = .97f),
                             contentColor: Color = Color.White, content: @Composable ColumnScope.() -> Unit) {
    val presented = visible && LocalPageActive.current
    BackHandler(enabled = presented, onBack = onDismiss)
    // phase9 同款：面板用 COUI 17 底部弹窗材质模糊（CouiBlur.kt 接线）；播放器没有录进背景层的
    // 祖先时 panelBlur 返回 null，退回不透明底色，外观与原来一致。
    val blur = panelBlur(MaterialBlurDefaults::bottomSheet)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val panelWidth = maxOf(maxWidth * .5f, 340.dp).coerceAtMost(maxWidth)
        // dim = false keeps the picture at full brightness; the transparent layer still closes on a tap.
        // The dim itself is black over the video (a video scrim, not UI chrome), so it stays black
        // in both themes; only the panel behind it follows the theme / blur.
        AnimatedVisibility(presented, enter = fadeIn(tween(200, easing = COUIEaseEasing)), exit = fadeOut(tween(180, easing = COUIEaseEasing))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (dim) .38f else 0f))
                .testTag("${tag}_scrim")
                .pointerInput(onDismiss) { detectTapGestures { onDismiss() } })
        }
        val offscreen: (Int) -> Int = if (fromStart) { width -> -width } else { width -> width }
        AnimatedVisibility(presented, Modifier.align(if (fromStart) Alignment.CenterStart else Alignment.CenterEnd),
            enter = slideInHorizontally(tween(240, easing = COUIMoveEaseEasing), offscreen), exit = slideOutHorizontally(tween(200, easing = COUIMoveEaseEasing), offscreen)) {
            Column(Modifier.width(panelWidth).fillMaxHeight().testTag(tag)
                .clip(if (fromStart) RoundedCornerShape(topEnd = PlayerPanelRadius, bottomEnd = PlayerPanelRadius)
                    else RoundedCornerShape(topStart = PlayerPanelRadius, bottomStart = PlayerPanelRadius))
                .then(blur?.backgroundModifier ?: Modifier)
                .background(blur?.backgroundColor ?: containerColor)
                // Taps on the panel's own blank space must not reach the dimmed picture behind it.
                .pointerInput(Unit) { detectTapGestures { } }
                .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars)
                    .only((if (fromStart) WindowInsetsSides.Start else WindowInsetsSides.End) + WindowInsetsSides.Vertical))
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)) {
                CompositionLocalProvider(LocalContentColor provides contentColor) { content() }
            }
        }
    }
}

/**
 * 倍速 / 清晰度选择（COUI 第二十轮 B2）：COUI [OverlayListPopup] + [ListPopupColumn] + [DropdownImpl] 行，
 * 与关于软件页 ⋮ 菜单同一套（ColorOS 17 `COUIPopupListWindow`：重力路径弹出、整列按压滑选、选中行
 * 打勾、点外面关闭，开合动画全是库自带的弹簧）。
 *
 * 锚定：[anchor] 是按钮在根坐标里的边界、[origin] 是播放器左上角。这里在播放器里按锚点放一个
 * 与按钮同位同大的空 Box 作为弹层父节点——OverlayListPopup 以父节点的 `positionInWindow` 为锚，
 * 弹层画在根 Scaffold（MainActivity 的 AppOverlayHost）铺满整窗的宿主里，可用区域按当下可见的
 * 系统栏计算（`rememberListPopupLayoutInfo` 用 `WindowInsets.statusBars / navigationBars`），全屏
 * 沉浸时系统栏隐藏、可用区域就是整窗，所以横屏全屏下同样贴着按钮、放不下时翻到上方。
 * 始终组合、只切 [show]，库的收起动画才能播完。
 */
@Composable
internal fun <T : Any> PlaybackOptionPicker(
    show: Boolean, current: T, options: List<T>, anchor: Rect?, origin: Offset, tag: String,
    label: (T) -> String, onSelect: (T) -> Unit, onDismiss: () -> Unit,
) {
    if (anchor == null) return
    val pickerHaptics = rememberAppHaptics()
    BackHandler(enabled = show, onBack = onDismiss)
    Box(Modifier.layout { measurable, _ ->
        val width = anchor.width.roundToInt().coerceAtLeast(0)
        val height = anchor.height.roundToInt().coerceAtLeast(0)
        val placeable = measurable.measure(Constraints.fixed(width, height))
        layout(0, 0) {
            placeable.place((anchor.left - origin.x).roundToInt(), (anchor.top - origin.y).roundToInt())
        }
    }) {
        // 第二十五轮：弹层画在根 Scaffold（浅色主题 HongguoTheme）的宿主里，播放器的深色 COUITheme 传不过去，
        // 行文字成了浅色主题的深灰；根宿主又把 LocalPopupMaterialBlur 置空，材质模糊退成半透明浅灰底。
        // 改为：底色在播放器这里取（ListPopupDefaults.backgroundColor() = 深色 backgroundTop，不透明），
        // materialBlur = false 即示例 app ListPopupDemo「不透明弹层」写法；行内容包回播放器的深色配色。
        val playerColors = COUITheme.colorScheme
        val rows: @Composable () -> Unit = {
            COUITheme(colors = playerColors) {
                ListPopupColumn {
                    options.forEachIndexed { index, option ->
                        DropdownImpl(
                            text = label(option),
                            optionSize = options.size,
                            isSelected = current == option,
                            index = index,
                            onSelectedIndexChange = { pickerHaptics(AppHaptic.Tap); onSelect(options[it]) },
                        )
                    }
                }
            }
        }
        OverlayListPopup(
            show = show,
            popupModifier = Modifier.testTag("${tag}_list"),
            onDismissRequest = onDismiss,
            materialBlur = false,
            content = rows,
        )
    }
}
