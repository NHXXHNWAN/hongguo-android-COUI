package com.hongguo.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * 全 App 触感表（第十三轮立规，动画工程第二轮）。
 *
 * 立规之前，全 App 的触感只有三处孤点：更新页极光卡/胶囊（COUI 的
 * [io.github.suqi8.coui.kmp.utils.CouiHapticEffect.Switch]，与按压弹簧成对）、播放器
 * 手势层（拖动 TextHandleMove、长按 LongPress）、库自带（COUI Slider 拖动、
 * scrollEndHaptic 滚到尽头）。其余点按、开关、Chip、收藏、菜单、tab 切换一律无震动。
 * 从这一轮起，App 层触感只从本表取档，经 [rememberAppHaptics] 触发，不许在调用点
 * 直接写 performHapticFeedback 的裸类型（播放器手势层是历史既成且与手势引擎耦合，
 * 其 Drag/Boundary 两档只在本表登记对齐，不迁动）。
 *
 * 与库触感的协调（避免同一手势双重震动）：
 * - COUI Slider 自带拖动触感 → 播放进度条不叠加 App 层触感；
 * - scrollEndHaptic 由库与开关托管 → 列表不叠加 Boundary；
 * - 更新页胶囊已有 COUI Switch 档 → 胶囊点按不再叠加 Tap；
 * - COUI Switch / Chip / TabRow 本体经盘点确认无 App 可见的自带触感 → 由本表补齐。
 */
enum class AppHaptic(val type: HapticFeedbackType) {
    /** 轻点选择：收藏、底栏 tab、Chip、菜单行、选项行、播放/暂停等一切「点一下选一个」的操作。 */
    Tap(HapticFeedbackType.TextHandleMove),

    /** 状态切换：开关拨动（开与关同档，方向靠视觉区分）。 */
    Toggle(HapticFeedbackType.TextHandleMove),

    /** 拖动跟随：手势拖动中的连续刻度感。既有实现在播放器手势层（TextHandleMove），本档只作登记对齐。 */
    Drag(HapticFeedbackType.TextHandleMove),

    /** 到达边界 / 长按确认：既有实现为播放器手势层长按（LongPress）与库的滚到尽头，本档只作登记对齐。 */
    Boundary(HapticFeedbackType.LongPress),

    /** 操作成功：检查更新完成且有新版本、下载完成等正向收尾。 */
    Success(HapticFeedbackType.Confirm),

    /** 操作失败：检查更新失败等负向收尾。 */
    Failure(HapticFeedbackType.Reject),
}

/** 取一个稳定的触感触发器：`val haptics = rememberAppHaptics()` 后在点击回调里 `haptics(AppHaptic.Tap)`。 */
@Composable
fun rememberAppHaptics(): (AppHaptic) -> Unit {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { { haptic -> feedback.performHapticFeedback(haptic.type) } }
}
