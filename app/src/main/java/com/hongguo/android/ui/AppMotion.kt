package com.hongguo.android.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.anim.COUIEaseEasing
import io.github.suqi8.coui.kmp.anim.COUIMoveEaseEasing
import io.github.suqi8.coui.kmp.anim.couiSpring

/**
 * 全 App 统一动效规格（第十二轮立规，动画工程第一轮）。
 *
 * 立规之前，全 App 的转场时长散落在 100–560ms 之间各写各的：主 tab 淡化 180ms、
 * 子页滑动 260ms、播放器升起进入 300ms / 退出 260ms 还不对称、更新页宿主 280ms 且
 * 行程 1/5 与子页的 1/6 都不同，曲线也是 tween 与 spring 两套混用。从这一轮起，
 * 页面级转场只从本文件取值，不许再在调用点写魔数。组件级微交互（动画盘点第二
 * 部分）留到下一轮，规格先在文件末尾预留。
 *
 * 曲线只有两个族：
 * - 主弹簧 [springSpec]：（动画第六轮起为 COUI couiSpring(0.3, 0)，原为 dampingRatio 0.9 + StiffnessMediumLow）即第十轮
 *   更新页展开/收起编排已在真机验收过的那一族。近临界阻尼：收尾带一点活气但不
 *   回弹过冲，且被打断时速度连续（快速连点、半路返回都不会跳）。页内「位移 /
 *   尺寸」类动画——全屏页升起、弹窗内容尺寸变化、底栏滑入、卡片形变——都用它；
 *   页面之间的切换是唯一的例外，自第十六轮起照 COUI 官方 tween（见文件末尾）。
 * - 淡化 tween [fadeSpec]：不透明度没有位移的物理感，弹簧无益，统一一条 200ms
 *   的 FastOutSlowIn 淡入淡出，进出同值、严格对称。
 *
 * 时长只出现在 tween 里（弹簧的时长由物理参数决定，不写时长）：淡化 200ms 一档、
 * 启动路由 300ms 一档（见 [routeSpec]）。页面切换自第十六轮起照 COUI 官方规格
 * （350ms + 官方曲线，见文件末尾的页面切换段），不再用本文件的弹簧/分母档。
 */
object AppMotion {

    // ---- 主弹簧：一切位移 / 尺寸动画 ----

    // 动画第六轮：主弹簧改用 COUI 的 COUISpringForce 参数化（[couiSpring]，stiffness = (2π/response)²、
    // damping = 1 − bounce）。取 response 0.3 / bounce 0：COUI 浮层收起弹簧
    // （coui-ui basic/ListPopup.kt:1432 `ListPopupDefaults.FractionExitAnimationSpec` = damping 1 /
    // stiffness 438.65）与开关拖动/状态弹簧（basic/Switch.kt:460/466 `TouchMotion.spring(0.3, 0)`）同档。
    // 与旧值（0.9 / 400）几乎同速，临界阻尼、不过冲，被打断时速度连续。
    const val SpringResponse: Float = 0.3f
    const val SpringBounce: Float = 0f

    /** 主弹簧。滑动（[IntOffset]）、尺寸变化（[IntSize]）与一般数值动画共用同一族。 */
    fun <T> springSpec(): SpringSpec<T> = couiSpring(response = SpringResponse, bounce = SpringBounce)

    /** 页面 / 覆盖层滑动的主弹簧（[springSpec] 的 IntOffset 便捷版）。 */
    fun offsetSpring(): SpringSpec<IntOffset> = springSpec()

    /** 尺寸变化（如弹窗内容切换）的主弹簧。 */
    fun sizeSpring(): SpringSpec<IntSize> = springSpec()

    // ---- 淡化：一切不透明度动画 ----

    /** 淡入淡出的统一时长：进出同值，保证转场镜像对称（旧代码常见进入 220 / 退出 190 的不对称，一律收敛到此）。 */
    const val FadeMillis: Int = 200
    /** 动画第六轮：COUI 通用缓动 `COUIEaseEasing`（0.33, 0, 0.67, 1；coui-ui anim/COUIEaseInterpolators.kt:9），取代 Material 的 FastOutSlowIn。 */
    val FadeEasing: Easing = COUIEaseEasing

    fun fadeSpec(): TweenSpec<Float> = tween(durationMillis = FadeMillis, easing = FadeEasing)

    /**
     * 颜色版的淡化档：与 [fadeSpec] 同 millis、同 easing，只是类型换成 Color
     * （animateColorAsState 需要 AnimationSpec<Color>，不能拿 Float 的 TweenSpec 顶）。
     * 选中态底色/字色这类颜色补间从这里取，视觉与不透明度淡化严格同档。
     */
    fun colorSpec(): AnimationSpec<Color> = tween(durationMillis = FadeMillis, easing = FadeEasing)

    /**
     * 动画第六轮：选中态字色/底色的 COUI 规格——COUI TabRow 的文字颜色补间 300ms
     * `COUIMoveEaseEasing`（0.3, 0, 0.1, 1；出处 coui-ui basic/TabRow.kt 文字色动画，曲线公开于
     * anim/COUIEaseInterpolators.kt:15）。tab / 分段类的颜色切换用这一档。
     */
    const val SelectColorMillis: Int = 300

    fun selectColorSpec(): AnimationSpec<Color> = tween(durationMillis = SelectColorMillis, easing = COUIMoveEaseEasing)

    // ---- 启动路由（加载 → 首启登录 → 首页）----

    /**
     * 启动三态互换比普通页面转场慢一档：它是整个 App 的第一印象，且三态内容形态
     * 差异大（转圈 / 登录页 / 首页），300ms 的淡化加轻微缩放能压掉硬切感，又不至
     * 于让老用户每次冷启动都等动画。缩放起点见 [RouteScaleFrom]。
     */
    const val RouteMillis: Int = 300
    const val RouteScaleFrom: Float = 0.98f

    fun routeSpec(): TweenSpec<Float> = tween(durationMillis = RouteMillis, easing = FadeEasing)

    // ---- 距离分档（滑动起始偏移的分母，值越大行程越短）----

    /** 全屏覆盖层（播放器）竖直升起的行程：屏高的 1/8，进出同值（旧代码进 1/8、出 1/10，已统一）。 */
    const val OverlayRiseDivisor: Int = 8

    /** 弹窗内内容切换（主菜单 ↔ 子列表）的轻滑行程，方向随导航方向（前进/后退）翻转。 */
    val MenuSwapSlide: Dp = 12.dp

    // ---- 组件微交互（动画工程第二轮，第十三轮启用）----
    // 盘点第二部分的状态切换（收藏 / 播放暂停图标互换、按钮加载态）与数值平滑从这里取。
    // 共享实现见 StateSwap.kt（AnimatedIconSwap / AnimatedLoadingSwap），不许各处自写一份。

    /** 状态图标互换的淡化时长：比页面淡化短一档，手指高频碰到的切换要更利落。 */
    const val StateFadeMillis: Int = 180 // COUI 无「图标互换」专用时长，保留 180ms；曲线随 [FadeEasing] 换成 COUI

    fun stateFadeSpec(): TweenSpec<Float> = tween(durationMillis = StateFadeMillis, easing = FadeEasing)

    /**
     * 小元素状态切换的弹簧，用于图标缩放回弹与手势 HUD 数值追随。动画第六轮：改 COUI
     * 小元素弹簧 response 0.35 / bounce 0.2（[couiSpring]；COUI 浮层弹出的路径/缩放弹簧同族，
     * coui-ui basic/ListPopup.kt:1445–1448 `PathEnter` 0.29/0.13、`ScaleEnter` 0.4/0.2，开关吸附
     * basic/Switch.kt:463 `AttachSpring` 0.4/0.2）。比旧值（0.8 / 1500）略柔，仍带一点回弹。
     */
    fun <T> microSpringSpec(): SpringSpec<T> = couiSpring(response = 0.35f, bounce = 0.2f)

    /**
     * 动画第六轮：跟手数值追随（手势 HUD）的 COUI 弹簧 response 0.2 / bounce 0——COUI 悬浮底栏
     * 显隐的 alpha 弹簧（coui-ui basic/FloatingNavigationBar.kt:485，stiffness ≈ 987、临界阻尼）。
     * 跟手值不能过冲（百分比会冲过 100% 再回落），所以不用带回弹的 [microSpringSpec]。
     */
    fun <T> followSpringSpec(): SpringSpec<T> = couiSpring(response = 0.2f, bounce = 0f)

    /**
     * 进度数值平滑：播放位置、下载进度这类「数据源跳格、眼睛要连续」的值统一过这一档
     * 线性补间。时长与数据源的更新间隔同量级（播放位置约每 300ms 轮询一次），线性曲线
     * 保证匀速追赶、不积压；用户拖动时调用点必须绕开本档直接跟手（红线，见 PlayerControls）。
     */
    const val ProgressMillis: Int = 300

    fun progressSpec(): TweenSpec<Float> = tween(durationMillis = ProgressMillis, easing = LinearEasing)

    /** 海报 / 头像图片加载淡入的统一时长（Coil crossfade），此前各处 crossfade(true) 用库默认 300ms 但不可见、不可调，收敛到此常量。 */
    const val ImageCrossfadeMillis: Int = 300

    // ---- 页面切换：照 COUI 官方规格（第十六轮，不再自创合成参数）----
    //
    // 第十五轮的自创档位（tab 缩放沉降 + 90ms 快淡、子页 1/6 行程弹簧、被盖页
    // 1/18 视差、页内互换时序错开淡化）真机验收被判「灾难级别」：tab 切换仍有
    // 两页叠帧、关于页进出是秒级弹簧滑行、登录互换叠字。本轮起页面级切换一律
    // 照 COUI 库自己的规格——出处：coui-nav 的
    // `io.github.suqi8.coui.kmp.nav.transition.NavTransitions`（COUIDefault 预设，
    // 其注释注明几何与时长逐项来自 `Animation.COUI.Activity` 的官方窗口动画
    // `coui_open_slide_*` / `coui_close_slide_*` 与 ColorOS 壳的 `oplus_*` 孪生
    // 动画），以及官方示例 App 的用法（example 的 AppNavHost 用 NavDisplay +
    // COUIDefault 切换页面、MainShell 用 HorizontalPager 切换顶层 tab、
    // FloatingToolbarDemo 用「无淡化 + SizeTransform」做原地内容互换）。
    //
    // COUI 页面切换的要点（本 App 的 AnimatedContent 宿主逐项对齐）：
    // - 时长 350ms、曲线 cubic-bezier(0.3, 0.1, 0.3, 1) 的 tween（[pageSpec]），
    //   不是弹簧——官方四个 translate 曲线彼此相差不到 0.04，共用这一条驱动。
    // - 进入页全程不透明、整幅宽滑入；被盖页只平移 [CoveredShiftFraction]
    //   （30% 幅宽）的视差，同样不透明。**任何一页都不做 alpha 淡化**：官方对
    //   被盖页的「淡到 0.5」是用一层黑色 scrim 压暗实现的（NavDisplay 的
    //   dimAmount 效果层），不是页面自身的 alpha——本 App 的 AnimatedContent
    //   宿主没有 scrim 槽位，故只对齐几何/时长/不透明三项，不引入假淡化。
    // - 顶层 tab 互换照示例 App 的 Pager 几何：两页左右相邻、整幅宽同向滑过，
    //   全程不透明、无缩放、无淡化。
    // - 页内原地内容互换照 FloatingToolbarDemo：EnterTransition.None +
    //   ExitTransition.None + SizeTransform——内容瞬时替换、只有尺寸动，
    //   任一时刻只有一份内容存在（登录方式互换，见 AccountLoginMethods）。

    /**
     * COUI 页面切换时长：`Animation.COUI.Activity` 全部条目统一 350ms。动画第六轮核对：与 coui-nav
     * `nav/transition/NavTransitions.kt:37 COUI_PAGE_DURATION_MILLIS = 350` 一致。coui-nav 未作为依赖引入
     * （会带进 navigationevent / serialization 等，release 未开 R8，包会变大），故保留本地同值常量。
     */
    const val PageSwitchMillis: Int = 350

    /** COUI 页面切换曲线：`coui_open_slide_enter_translate_interpolator`，cubic-bezier(0.3, 0.1, 0.3, 1)（= coui-nav NavTransitions.kt:60 `COUIPageEasing`）。 */
    val PageEasing: Easing = CubicBezierEasing(0.3f, 0.1f, 0.3f, 1f)

    /** 页面水平切换（推入 / 返回 / tab 互换 / 更新页宿主）的统一 tween。 */
    fun pageSpec(): TweenSpec<IntOffset> = tween(durationMillis = PageSwitchMillis, easing = PageEasing)

    /** 被盖页的视差行程：幅宽的 30%（官方 `coui_open_slide_exit` 的 -29.999996%；= coui-nav NavTransitions.kt:44 `COUI_COVERED_SHIFT_FRACTION`）。 */
    const val CoveredShiftFraction: Float = 0.3f
}
