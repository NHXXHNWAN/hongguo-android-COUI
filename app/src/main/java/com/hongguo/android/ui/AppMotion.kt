package com.hongguo.android.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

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
 * - 主弹簧 [springSpec]：dampingRatio 0.9 + [Spring.StiffnessMediumLow]，即第十轮
 *   更新页展开/收起编排已在真机验收过的那一族。近临界阻尼：收尾带一点活气但不
 *   回弹过冲，且被打断时速度连续（快速连点、半路返回都不会跳）。一切「位移 /
 *   尺寸」类动画——页面滑动、全屏页升起、弹窗内容尺寸变化、底栏滑入——都用它，
 *   全 App 的移动手感因此是同一个物理模型。
 * - 淡化 tween [fadeSpec]：不透明度没有位移的物理感，弹簧无益，统一一条 200ms
 *   的 FastOutSlowIn 淡入淡出，进出同值、严格对称。
 *
 * 时长只出现在 tween 里（弹簧的时长由物理参数决定，不写时长）：淡化 200ms 一档、
 * 启动路由 300ms 一档（见 [routeSpec]）。滑动距离按层级分档，见下方三个分母常量。
 */
object AppMotion {

    // ---- 主弹簧：一切位移 / 尺寸动画 ----

    const val SpringDampingRatio: Float = 0.9f
    val SpringStiffness: Float = Spring.StiffnessMediumLow

    /** 主弹簧。滑动（[IntOffset]）、尺寸变化（[IntSize]）与一般数值动画共用同一族。 */
    fun <T> springSpec(): SpringSpec<T> =
        spring(dampingRatio = SpringDampingRatio, stiffness = SpringStiffness)

    /** 页面 / 覆盖层滑动的主弹簧（[springSpec] 的 IntOffset 便捷版）。 */
    fun offsetSpring(): SpringSpec<IntOffset> = springSpec()

    /** 尺寸变化（如弹窗内容切换）的主弹簧。 */
    fun sizeSpring(): SpringSpec<IntSize> = springSpec()

    // ---- 淡化：一切不透明度动画 ----

    /** 淡入淡出的统一时长：进出同值，保证转场镜像对称（旧代码常见进入 220 / 退出 190 的不对称，一律收敛到此）。 */
    const val FadeMillis: Int = 200
    val FadeEasing = FastOutSlowInEasing

    fun fadeSpec(): TweenSpec<Float> = tween(durationMillis = FadeMillis, easing = FadeEasing)

    /**
     * 颜色版的淡化档：与 [fadeSpec] 同 millis、同 easing，只是类型换成 Color
     * （animateColorAsState 需要 AnimationSpec<Color>，不能拿 Float 的 TweenSpec 顶）。
     * 选中态底色/字色这类颜色补间从这里取，视觉与不透明度淡化严格同档。
     */
    fun colorSpec(): AnimationSpec<Color> = tween(durationMillis = FadeMillis, easing = FadeEasing)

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

    /** 子页与全屏页水平推入的行程：屏宽的 1/6。子页与更新页宿主共用此档，不再一个 1/5 一个 1/6。 */
    const val PageSlideDivisor: Int = 6

    /** 被覆盖页的视差行程：屏宽的 1/18，恰为推入行程的 1/3，只作衬底微移。 */
    const val PageParallaxDivisor: Int = 18

    /** 全屏覆盖层（播放器）竖直升起的行程：屏高的 1/8，进出同值（旧代码进 1/8、出 1/10，已统一）。 */
    const val OverlayRiseDivisor: Int = 8

    /** 弹窗内内容切换（主菜单 ↔ 子列表）的轻滑行程，方向随导航方向（前进/后退）翻转。 */
    val MenuSwapSlide: Dp = 12.dp

    // ---- 组件微交互（动画工程第二轮，第十三轮启用）----
    // 盘点第二部分的状态切换（收藏 / 播放暂停图标互换、按钮加载态）与数值平滑从这里取。
    // 共享实现见 StateSwap.kt（AnimatedIconSwap / AnimatedLoadingSwap），不许各处自写一份。

    /** 状态图标互换的淡化时长：比页面淡化短一档，手指高频碰到的切换要更利落。 */
    const val StateFadeMillis: Int = 180

    fun stateFadeSpec(): TweenSpec<Float> = tween(durationMillis = StateFadeMillis, easing = FadeEasing)

    /** 小元素状态切换的弹簧：比主弹簧跟手（刚度高一档、阻尼略低），用于图标缩放回弹与手势 HUD 数值追随。 */
    fun <T> microSpringSpec(): SpringSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)

    /**
     * 进度数值平滑：播放位置、下载进度这类「数据源跳格、眼睛要连续」的值统一过这一档
     * 线性补间。时长与数据源的更新间隔同量级（播放位置约每 300ms 轮询一次），线性曲线
     * 保证匀速追赶、不积压；用户拖动时调用点必须绕开本档直接跟手（红线，见 PlayerControls）。
     */
    const val ProgressMillis: Int = 300

    fun progressSpec(): TweenSpec<Float> = tween(durationMillis = ProgressMillis, easing = LinearEasing)

    /** 海报 / 头像图片加载淡入的统一时长（Coil crossfade），此前各处 crossfade(true) 用库默认 300ms 但不可见、不可调，收敛到此常量。 */
    const val ImageCrossfadeMillis: Int = 300

    // ---- 不透明优先的页面合成（第十五轮：转场重影修复）----
    //
    // 第十三轮验收录屏逐帧可见：第十二轮统一后的转场在全 App 双重曝光——根源是
    // 「进入页 fadeIn + 退出页 fadeOut」的合成方式：两页在整个 200ms 里同时半透明，
    // 底下那页的文字透过上面那页，文字密集页（首页排行）满屏双影。本轮立新规：
    //
    // **任意时刻最多一页处于半透明，且半透明的只能是正在离场的那一页。**
    //
    // 落地方式按场景分三档：
    // - 有位移的转场（子页推入/返回、全屏页升起、更新页宿主）：进入页全程不透明、
    //   只滑动；退出页只滑动（子页被覆盖时只作视差微移），不淡出到透明。两层都是
    //   不透明的，物理上不可能叠出双影，压暗也不需要——退出页是被盖住，不是变淡。
    // - 无位移的原地互换（主 tab、启动路由）：进入页保持不透明、只做 [TabScaleFrom]
    //   的轻微缩放沉降，画在上层；退出页在它下层淡出，只在缩放边缘的约 1% 宽的环带
    //   里可见，所以淡出时长用 [QuickFadeMillis] 的快档，环带 90ms 内清干净。
    // - 页内原地内容互换（登录方式切换这类没有上层覆盖的互换）：没有不透明层可借，
    //   改时序错开——退出先用 [swapExitSpec] 90ms 淡完，进入再用 [swapEnterSpec]
    //   延迟 90ms 后 160ms 淡入，全程只有一层在变透明，总时长 250ms 与旧 crossfade
    //   同量级，不拖慢。

    /** 原地互换（tab / 启动路由）进入页的缩放起点：与 [RouteScaleFrom] 同值，沉降感统一。 */
    const val TabScaleFrom: Float = 0.98f

    /** 快淡档：只用于「上层已被不透明页覆盖、仅边缘环带可见」的退出淡化与页内互换的退出段。 */
    const val QuickFadeMillis: Int = 90

    fun quickFadeSpec(): TweenSpec<Float> = tween(durationMillis = QuickFadeMillis, easing = FadeEasing)

    /** 页内原地互换的进入段时长（不含 [QuickFadeMillis] 的延迟）。 */
    const val SwapEnterMillis: Int = 160

    /** 页内原地互换退出段：90ms 淡完即止，与进入段严格错开。 */
    fun swapExitSpec(): TweenSpec<Float> = quickFadeSpec()

    /** 页内原地互换进入段：等退出段淡完（延迟 [QuickFadeMillis]）再用 160ms 淡入。 */
    fun swapEnterSpec(): TweenSpec<Float> =
        tween(durationMillis = SwapEnterMillis, delayMillis = QuickFadeMillis, easing = FadeEasing)
}
