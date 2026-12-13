package com.hongguo.android

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import io.github.suqi8.coui.kmp.anim.COUIEaseEasing
import io.github.suqi8.coui.kmp.anim.COUIMoveEaseEasing
import io.github.suqi8.coui.kmp.anim.COUIOutEaseEasing
import io.github.suqi8.coui.kmp.anim.couiSpring
import io.github.suqi8.coui.kmp.utils.SinkFeedback
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.AppearFade
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.android.ui.coui.couiVerticalScroll
import com.hongguo.android.ui.coui.topBarGlow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Matrix
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.runtime.Stable
import androidx.compose.animation.core.spring
import androidx.compose.ui.platform.LocalContext
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.flow.first
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.hongguo.android.ui.coui.rememberMaterialBackdropProvider
import com.hongguo.android.ui.coui.rememberPageBackdrop
import com.hongguo.android.ui.coui.rememberPopupMaterialBlur
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.RollingNumber
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.ViewBlurStyle
import io.github.suqi8.coui.kmp.blur.couiViewBlur
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.blur.rememberLayerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ExpandLess
import io.github.suqi8.coui.kmp.icon.extended.More
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.utils.CouiHapticEffect
import io.github.suqi8.coui.kmp.utils.rememberCouiHaptic
import java.util.Locale
import kotlinx.coroutines.delay

/** One inline run of note text; [bold] comes from a `**…**` span in the source. */
internal data class ReleaseNoteSpan(val text: String, val bold: Boolean = false)

/** A structural block of a changelog section, parsed from the manifest's Markdown notes. */
internal sealed interface ReleaseNoteBlock {
    data class Paragraph(val spans: List<ReleaseNoteSpan>) : ReleaseNoteBlock
    data class Bullet(val spans: List<ReleaseNoteSpan>) : ReleaseNoteBlock

    /** A `---` rule in the source: rendered as a real divider, never as literal text. */
    data object Divider : ReleaseNoteBlock
}

internal data class ReleaseNoteSection(
    val title: String?,
    val blocks: List<ReleaseNoteBlock>,
)

/** Splits one line of note text into plain / bold runs at `**` markers. An unmatched marker stays literal. */
internal fun parseNoteSpans(text: String): List<ReleaseNoteSpan> {
    if (!text.contains("**")) return listOf(ReleaseNoteSpan(text))
    val spans = mutableListOf<ReleaseNoteSpan>()
    var index = 0
    var bold = false
    while (index < text.length) {
        val marker = text.indexOf("**", index)
        if (marker < 0) {
            spans += ReleaseNoteSpan(text.substring(index), bold)
            break
        }
        if (marker > index) spans += ReleaseNoteSpan(text.substring(index, marker), bold)
        bold = !bold
        index = marker + 2
    }
    // A trailing unmatched "**" opened a span that never closes: fold it back to plain text.
    if (bold && spans.isNotEmpty()) {
        val last = spans.last()
        spans[spans.lastIndex] = ReleaseNoteSpan("**" + last.text, bold = false)
    }
    return spans.filter { it.text.isNotEmpty() }.ifEmpty { listOf(ReleaseNoteSpan(text)) }
}

/**
 * Parses the manifest's Markdown changelog into structured sections: `#`/`##`/`###`
 * headings open sections (a heading with no blocks under it — the document's own
 * `# 标题` line — is dropped), `-`/`*`/`•` lines become bullets, a `---` rule becomes
 * a [ReleaseNoteBlock.Divider] instead of leaking into the page as literal dashes,
 * `**bold**` becomes bold runs, and every other line is a paragraph. Plain notes
 * without any Markdown still parse: one untitled section of paragraphs.
 */
internal fun parseUpdateNotes(raw: String): List<ReleaseNoteSection> {
    if (raw.isBlank()) return emptyList()
    val sections = mutableListOf<ReleaseNoteSection>()
    var currentTitle: String? = null
    val currentBlocks = mutableListOf<ReleaseNoteBlock>()

    fun flush() {
        if (currentBlocks.isNotEmpty()) {
            sections += ReleaseNoteSection(currentTitle, currentBlocks.toList())
            currentBlocks.clear()
        }
    }

    raw.lineSequence().forEach { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return@forEach
        when {
            trimmed.startsWith("#") -> {
                flush()
                currentTitle = trimmed.trimStart('#').trim().ifEmpty { null }
            }
            trimmed.length >= 3 && (trimmed.all { it == '-' } || trimmed.all { it == '*' } || trimmed.all { it == '_' }) ->
                currentBlocks += ReleaseNoteBlock.Divider
            trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") ->
                currentBlocks += ReleaseNoteBlock.Bullet(parseNoteSpans(trimmed.substring(2).trim()))
            else -> currentBlocks += ReleaseNoteBlock.Paragraph(parseNoteSpans(trimmed))
        }
    }
    flush()
    return sections
}

/** A background transfer can ask for installation even when the update page is closed. */
@Composable
internal fun UpdateInstallLifecycle(state: UpdateUiState, model: UpdateViewModel, activity: Activity, deferred: Boolean = false) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, model, activity, deferred) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && !deferred) model.onResume(activity)
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) && !deferred) model.onResume(activity)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state.pendingAutoInstall, state.downloadedFile, deferred) {
        if (!deferred && state.pendingAutoInstall && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            model.deliverPendingAutoInstall(activity)
        }
    }
}

// The updater artwork is deliberately dark in both themes. These colors belong to that artwork,
// its glass tint, its treatments and its blue download capsule; the rest of the page — including
// the 关于软件 content merged into it — keeps the app's usual COUI palette.
private val UpdateNight = Color(0xFF101023)
private val UpdatePanelTint = Color(0xFF161523)
private val UpdateButtonBlue = Color(0xFF0B77DF)
private val UpdateDigitWarm = Color(0xFFFFEFC9)
private val UpdatePanelShape = RoundedCornerShape(28.dp)
private val UpdatePanelBlur = ViewBlurStyle(
    blurRadiusPx = 30f,
    layer1 = UpdatePanelTint.copy(alpha = .53f), mode1 = BlendMode.SrcOver,
    layer2 = Color.Transparent, mode2 = BlendMode.SrcOver,
)
private val UpdateWidth = 540.dp

@Composable
internal fun UpdatePage(
    state: UpdateUiState,
    model: UpdateViewModel,
    activity: Activity,
    snackbarHostState: SnackbarHostState? = null,
    active: Boolean = true,
) {
    UpdatePageContent(state, model, activity, snackbarHostState, active, model::dismiss)
}

@Composable
private fun UpdatePageContent(
    state: UpdateUiState,
    model: UpdateViewModel,
    activity: Activity,
    snackbarHostState: SnackbarHostState?,
    active: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    // 成败触感（第十三轮，触感表 Success / Failure 两档）：检查结束且发现新版本、
    // 或下载完成 → Success；检查以错误收尾 → Failure。只在状态沿上触发一次，
    // 页面打开时若已在检查中不补震。
    val outcomeHaptics = rememberAppHaptics()
    var wasChecking by remember { mutableStateOf(false) }
    LaunchedEffect(state.checking) {
        if (wasChecking && !state.checking) {
            when {
                state.error != null -> outcomeHaptics(AppHaptic.Failure)
                state.update != null -> outcomeHaptics(AppHaptic.Success)
            }
        }
        wasChecking = state.checking
    }
    var wasDownloading by remember { mutableStateOf(false) }
    LaunchedEffect(state.downloading) {
        if (wasDownloading && !state.downloading && state.downloadedFile != null) {
            outcomeHaptics(AppHaptic.Success)
        }
        wasDownloading = state.downloading
    }
    val readOnlyRelease = state.publishedRelease?.takeUnless { state.canInstallOfficialUpdates }
    val displayedRelease = state.update ?: readOnlyRelease
    val sections = remember(displayedRelease?.notes) { parseUpdateNotes(displayedRelease?.notes.orEmpty()) }
    // The release State 2 presents: an installable update, or — for preview builds that
    // cannot install — a newer published release shown read-only. Every value the morph
    // animates between comes from this state or from BuildConfig, never from a constant.
    val target = state.update ?: readOnlyRelease?.takeIf { it.isNewerThan(BuildConfig.VERSION_CODE.toLong()) }
    val scroll = rememberScrollState()
    // One COUIScrollBehavior, created the way the COUI example app creates it
    // (example/shared/src/commonMain/kotlin/ui/AppPage.kt: AppPageScaffold makes a
    // plain COUIScrollBehavior(), hands it to the bar and connects the scrolling
    // content to it). Since round 15 the bar is the collapsible large-title
    // TopAppBar (see the topBar slot below), which drives the behavior's
    // heightOffset for real: the title collapses as the page scrolls, and the
    // behavior still reports the scrolled distance the bar's glow reads. (The
    // SmallTopAppBar this page used before clamps heightOffsetLimit to 0, which
    // is exactly why its title never moved on scroll while every sibling
    // subpage's title did.)
    val scrollBehavior = COUIScrollBehavior()
    var footerHeight by remember { mutableStateOf(0) }
    var showMenu by rememberSaveable { mutableStateOf(false) }
    var showRoutes by rememberSaveable { mutableStateOf(false) }
    val artwork = rememberPageBackdrop()
    val page = rememberPageBackdrop()
    val popupMaterial = rememberPopupMaterialBlur(page)
    // COUI 第二十四轮：卡片的极光图 + 代码扫光换成一段 4s 视频（res/raw/update_hero.mp4），每次进入页面静音播一次。
    // 首帧 / 尾帧图只解码一次，卡片里的占位、播完后的定格和全屏背景共用同一份。
    val heroVideo = remember { HeroVideoState() }
    val firstFrame = painterResource(R.drawable.update_hero_first_frame)
    val lastFrame = painterResource(R.drawable.update_hero_last_frame)
    // 卡片里的视频层放大到整页时要知道“整页”在哪：记下页面容器的坐标（非状态，只在放置阶段读）。
    val pageCoords = remember { arrayOfNulls<LayoutCoordinates>(1) }

    // Presentation phases (round 24, the user's rule: a found update waits in the card
    // until it is tapped):
    // 0 = State 1 (card, checking / up-to-date), 1 = the card rests on the found release
    // (digits turned to the new version, pill reads 发现新版本，点按查看), 2 = the card has
    // been tapped and grows to full screen while the hero video keeps playing, 3 = the
    // video has finished: the changelog card and the bottom action come in. A page reopened
    // with a download already running or finished skips straight to the settled presentation.
    var phase by remember { mutableIntStateOf(0) }
    // True once the user taps the found-update card (or a download is already under way);
    // back / collapse clears it and the phases run in reverse to the card (phase 1).
    var expandRequested by remember { mutableStateOf(false) }
    LaunchedEffect(state.checking) { if (state.checking) expandRequested = false }
    LaunchedEffect(Unit) {
        if (state.downloading || state.downloadedFile != null) {
            heroVideo.finish()
            expandRequested = true
        }
    }
    val expansionAnim = animateFloatAsState(
        if (phase >= 2) 1f else 0f,
        AppMotion.springSpec(), label = "update expansion",
    )
    val videoDone = heroVideo.status == HeroVideoStatus.Done
    LaunchedEffect(target?.versionCode, expandRequested, videoDone) {
        when {
            target == null -> {
                phase = 0
                expandRequested = false
            }
            !expandRequested -> {
                // The expansion, reversed stage by stage, ending on the card (phase 1),
                // which keeps showing the found release and its last video frame.
                if (phase >= 3) {
                    phase = 2
                    delay(360)
                }
                if (phase >= 2) phase = 1
                if (phase == 0) phase = 1
            }
            (state.downloading || state.downloadedFile != null) && phase == 0 -> phase = 3
            else -> {
                if (phase < 1) {
                    phase = 1
                    delay(720)
                }
                if (phase < 2) phase = 2
                // The update content waits for the video: it comes in only once the card has
                // reached full screen AND the video has played out (or was already done).
                if (videoDone && phase == 2) {
                    snapshotFlow { expansionAnim.value }.first { it >= .995f }
                    phase = 3
                }
            }
        }
    }
    val expanded = phase >= 2
    // The morph's motion language (round 10): every size/position value the
    // expansion drives — the full-bleed settle, the hero's height, inset,
    // radius and shift, the panel's rise — runs on one spring family
    // (stiffness MediumLow, damping .9: a lively, near-critical settle with no
    // visible bounce) instead of matched-duration tweens all ending on the
    // same frame, which is what made the recorded transition read as two
    // pictures dissolving through each other. The phases above sequence WHEN
    // each stage starts; the springs decide HOW each stage moves, in both
    // directions — the collapse reuses the same values, so it settles with
    // the same physics instead of rewinding a tween.
    val expansion by expansionAnim
    val showFooter = !state.checking && (state.error != null || state.downloading || state.downloadedFile != null ||
        state.installPermissionRequired || (phase >= 3 && state.update != null))
    val topInsets = WindowInsets.statusBars.union(WindowInsets.displayCutout)
    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
    val horizontalInsets = topInsets.union(bottomInsets).only(WindowInsetsSides.Horizontal)
    val density = LocalDensity.current

    fun closeMenu() {
        showMenu = false
        showRoutes = false
    }
    // Back is staged (round 10): an open menu closes first, then the expanded
    // presentation collapses back to State 1, and only State 1's back leaves
    // the page. The system back gesture and the toolbar's back button share
    // this one handler, so both affordances behave identically.
    fun handleBack() {
        when {
            showMenu -> closeMenu()
            phase >= 2 -> expandRequested = false
            else -> onDismiss()
        }
    }
    BackHandler(enabled = active) { handleBack() }
    val barTint by animateColorAsState(
        if (expanded) Color.White else colors.labelPrimary,
        tween(420, easing = COUIEaseEasing), label = "update bar tint",
    )
    // The chrome is the COUI example app's architecture, not a hand-rolled toolbar:
    // a real TopAppBar in the Scaffold's topBar slot — since round 15 the
    // collapsible large-title variant with the exact SettingsHome parameters
    // AppPageTopBar gives every sibling subpage (settings home, appearance,
    // playback, storage…), so this page's title scrolls and collapses with the
    // content like theirs instead of sitting pinned — hosting TopAppBarGlow in
    // its glow slot through the shared topBarGlow wiring. The Scaffold keeps
    // its default containerColor
    // (backgroundWithCard — the color the backdrop is cleared with and the glow's
    // base), so the bar band and the page are one color in both themes; the earlier
    // hand-rolled bar sat over a Scaffold painted `background` (pure white in the
    // light scheme) while its glow painted backgroundWithCard (0xFFF0F1F2), which
    // is the gray band the page showed at the top. State 2's bar floats over the
    // night artwork, so its glow base and no-backdrop fallback are UpdateNight.
    Scaffold(
        modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }.testTag("update_page"),
        topBar = {
            // No LocalMaterialBackdrop around the bar: the COUI example app
            // (AppPageScaffold) provides that only to its bottom chrome, never to
            // the top bar, and the IconButton material panel never reads it (it
            // blends its two filter layers with the canvas beneath the button).
            // The bar's buttons run the panel like the example's
            // BackNavigationIcon — on by default, at the library-default
            // 40dp size whose 20dp radius makes the panel a true circle — so
            // the artwork scrolling beneath the transparent bar shows through
            // the glass and the touch spotlight answers the finger.
            TopAppBar(
                title = stringResource(R.string.update_title),
                color = if (page != null) Color.Transparent
                    else if (expanded) UpdateNight else colors.backgroundWithCard,
                titleColor = barTint,
                largeTitleColor = barTint,
                // CouiTopBarStyle.SettingsHome's numbers, copied from
                // CouiPageTopBar: expanded height 116dp, 40sp large title,
                // 24dp title padding, 18dp large-title bottom margin.
                expandedHeight = 116.dp,
                largeTitleFontSize = 40.sp,
                titlePadding = 24.dp,
                largeTitleBottomMargin = 18.dp,
                glow = topBarGlow(
                    scrollBehavior, page,
                    baseColor = if (expanded) UpdateNight else colors.backgroundWithCard,
                    dark = expanded || colors.isDark,
                ),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    CouiBackButton(
                        onClick = ::handleBack,
                        modifier = Modifier.testTag("coui_back"),
                        tint = barTint,
                        description = stringResource(R.string.update_back),
                    )
                },
                actions = {
                    Box {
                        // Open-only, like the COUI demo's popup anchors and this
                        // app's account menu: closing is the popup's own job (its
                        // full-screen outside-tap catcher, item selection, back).
                        // A toggle here races the popup's dismiss on the same tap
                        // and reopens the menu the tap was meant to close.
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.testTag("update_more"),
                        ) {
                            Icon(COUIIcons.More, stringResource(R.string.update_more), Modifier.size(24.dp), tint = barTint)
                        }
                        CompositionLocalProvider(LocalPopupMaterialBlur provides popupMaterial) {
                            UpdateMenu(state, model, showMenu, showRoutes, { showRoutes = true }, ::closeMenu)
                        }
                    }
                },
            )
        },
        snackbarHost = { snackbarHostState?.let { SnackbarHost(it) } },
    ) { innerPadding ->
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // The Scaffold's own measure of the bar band (status inset + bar height):
            // the scrolling column starts below it, while the recorded backdrop and
            // the full-bleed aurora still extend underneath the transparent bar.
            val headerSpace = innerPadding.calculateTopPadding()
            val heroExpandedHeight = (maxHeight * .44f).coerceIn(250.dp, 430.dp)
            val pageSize = IntSize(constraints.maxWidth, constraints.maxHeight)
            val heroHeight by animateDpAsState(
                if (expanded) heroExpandedHeight else 300.dp,
                AppMotion.springSpec(), label = "update hero height",
            )
            val heroInset by animateDpAsState(
                if (expanded) 0.dp else 16.dp,
                AppMotion.springSpec(), label = "update hero inset",
            )
            val heroRadius by animateDpAsState(
                if (expanded) 0.dp else 28.dp,
                AppMotion.springSpec(), label = "update hero radius",
            )
            val heroShift by animateDpAsState(
                if (phase >= 3) (-16).dp else 0.dp,
                AppMotion.springSpec(), label = "update hero shift",
            )
            val blurHeightLimit = with(density) { maxHeight.roundToPx() }
            // Round 15: the floor must cover the footer's own composed height by
            // construction, not just when footerHeight has been measured. The
            // single-button footer (UpdateActions) composes to 93dp — 20dp top
            // pad + 48dp button + 25dp bottom pad — before any nav inset, but
            // the old 84dp floor sat BELOW that: in the frames where the
            // measured height was still 0/stale (footer just appeared, branch
            // changed), the guaranteed clearance was 84+14=98dp against a 93dp
            // footer plus its full-height gradient scrim, and the round-13
            // recording shows the scrim swallowing half the 开源信息 title with
            // the last section never fully clearing the footer even scrolled
            // to the bottom. Floor 100dp guarantees ≥114dp of bottom padding
            // for that footer; the measured height still wins when larger.
            // Footer style and behavior are untouched — padding only.
            val bottomSpace = if (showFooter) with(density) { footerHeight.toDp() }.coerceAtLeast(100.dp)
                else bottomInsets.asPaddingValues().calculateBottomPadding()

            // The page backdrop records from the first frame, not only once the page is
            // scrolled or the menu opens: the toolbar glow and the menu's popup blur both
            // sample it, and a layer that starts recording late shows an empty first frame.
            Box(Modifier.fillMaxSize().onPlaced { pageCoords[0] = it }.then(if (page != null) Modifier.layerBackdrop(page) else Modifier)) {
                // Round 24: once the video has played out at full screen (phase 3), its last
                // frame takes over as the page's static full-bleed background — the same
                // crop the card's video layer ends on, so the handover is invisible. It also
                // feeds the frosted changelog card's view blur. Kept composed (alpha 0) so the
                // switch never waits on a decode.
                val fullBleedStill = phase >= 3 && videoDone
                Image(
                    lastFrame, contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(if (fullBleedStill) 1f else 0f)
                        .then(if (artwork != null && fullBleedStill) Modifier.layerBackdrop(artwork) else Modifier),
                )
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxSize().windowInsetsPadding(horizontalInsets)
                        // The nested-scroll variant also receives drags when the page fits entirely.
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .couiVerticalScroll(scroll)
                        .padding(top = headerSpace, bottom = bottomSpace + 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    UpdateHeroCard(
                        state, target, phase, expansion, heroHeight, heroInset, heroRadius, heroShift,
                        heroVideo, firstFrame, lastFrame, active,
                        { pageCoords[0] }, pageSize,
                        model::checkForUpdates, { expandRequested = true },
                    )
                    AnimatedVisibility(
                        visible = phase <= 1,
                        enter = fadeIn(tween(200, easing = COUIEaseEasing)),
                        exit = fadeOut(tween(260, easing = COUIEaseEasing)),
                    ) {
                        UpdateStateOneDetails(state, target, phase, readOnlyRelease, model)
                    }
                    AnimatedVisibility(
                        visible = phase >= 3 && displayedRelease != null,
                        // 第二十四轮：更新内容在视频播完后出场，照 COUI 示例 app 的写法
                        // （example/.../demo/preference/SwitchPreferenceDemo.kt:155–156：fadeIn() + expandVertically()，库默认参数）。
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Box(Modifier.offset(y = (-16).dp)) {
                            UpdateInfoPanel(state, displayedRelease, sections, model, artwork, blurHeightLimit)
                        }
                    }
                    // The merged 关于软件 content closes State 1 only (round 10):
                    // the identity block and its open-source group belong to the
                    // resting About page, not to the found-update presentation.
                    // It is sequenced out during phase 1 — the in-card morph's
                    // 720ms dwell is longer than its 260ms fade, so it is fully
                    // gone before the card starts expanding at phase 2 instead
                    // of crossfading against the rising changelog card (one of
                    // the ghost layers in the user's recording), and in the
                    // settled expanded state it is not composed at all: no
                    // leftover sheet, no blank rounded block.
                    AnimatedVisibility(
                        visible = phase <= 1,
                        enter = fadeIn(tween(200, easing = COUIEaseEasing)),
                        exit = fadeOut(tween(260, easing = COUIEaseEasing)),
                    ) {
                        Box(
                            Modifier.fillMaxWidth().padding(top = 26.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            AboutSoftwareSection(Modifier.widthIn(max = UpdateWidth).fillMaxWidth())
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showFooter,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(AppMotion.offsetSpring()) { it } + fadeIn(tween(240, easing = COUIEaseEasing)),
                exit = slideOutVertically(AppMotion.offsetSpring()) { it } + fadeOut(tween(140, easing = COUIEaseEasing)),
            ) {
                UpdateActions(
                    state, model, activity,
                    Modifier.onSizeChanged { footerHeight = it.height }
                        .windowInsetsPadding(bottomInsets.only(WindowInsetsSides.Bottom))
                        .windowInsetsPadding(horizontalInsets),
                )
            }
        }
    }
}

/**
 * The hero number is the app's own base version, derived from the version name it is
 * given: "0.8.7-COUI-ui-preview.7" -> "0.8.7". Callers pass the installed build's
 * [BuildConfig.VERSION_NAME] or the manifest's version name; the page never carries a
 * version number of its own, so the next real release morphs to whatever it is.
 */
internal fun updateHeroVersion(versionName: String = BuildConfig.VERSION_NAME): String =
    versionName.takeWhile { it.isDigit() || it == '.' }.trimEnd('.').ifEmpty { versionName }

@Composable
private fun UpdateHeroCard(
    state: UpdateUiState,
    target: AppUpdate?,
    phase: Int,
    expansion: Float,
    height: Dp,
    inset: Dp,
    radius: Dp,
    shift: Dp,
    video: HeroVideoState,
    firstFrame: Painter,
    lastFrame: Painter,
    pageActive: Boolean,
    pageCoords: () -> LayoutCoordinates?,
    pageSize: IntSize,
    onCheck: () -> Unit,
    onExpand: () -> Unit,
) {
    // The morph's two ends are both data: the installed version while State 1 rests, the
    // found release's version from phase 1 on — flipped inside the still-inset card.
    val heroVersion = if (phase >= 1 && target != null) updateHeroVersion(target.versionName) else updateHeroVersion()
    val treatment by animateFloatAsState(
        if (phase >= 1) 1f else 0f,
        AppMotion.springSpec(), label = "update artwork treatment",
    )
    val digitColor by animateColorAsState(
        if (phase >= 1) Color.White else UpdateDigitWarm,
        tween(460, easing = COUIEaseEasing), label = "update digit color",
    )
    val digitSize by animateFloatAsState(
        if (phase >= 2) 56f else 64f,
        AppMotion.springSpec(), label = "update digit size",
    )
    // In State 1 the inset card is the page's check-for-updates surface: tapping it
    // runs the same check as the menu's 重新检查更新 item, with COUI haptic feedback.
    // Round 24: once a release is found the card rests (phase 1) and a tap opens the
    // full-screen presentation instead — never on its own. While checking, or once the
    // card has started expanding, it is inert.
    val cardAction: (() -> Unit)? = when {
        state.checking -> null
        phase == 0 -> onCheck
        phase == 1 && target != null -> onExpand
        else -> null
    }
    val haptic = rememberCouiHaptic()
    val pressSource = remember { MutableInteractionSource() }
    val pressed by pressSource.collectIsPressedAsState()
    // The press response is motion, never a flash: the whole card settles a breath
    // smaller on a spring, and the aurora's light swells once under the finger and
    // dies back down on the bloom layer below. (Round 4's flat white wash at 0.14
    // alpha read as a cheap blink; nothing in this path paints a flat overlay.)
    // COUI 第二十二轮：按压下沉不再自写 animateFloatAsState，直接用 COUI 的 SinkFeedback 指示（同一 spring(0.8, 600)，
    // 下沉深度保持原来的 0.985，见下方 clickable）；缩放在放置层里读取，按压过程不触发重组。
    val pressBloom by animateFloatAsState(
        if (pressed) 1f else 0f,
        // 光晕弹簧改写成 COUI 弹簧参数（response 0.45 / bounce 0.4，≈ 原 dampingRatio 0.58、StiffnessLow 的手感）。
        couiSpring(response = .45f, bounce = .4f), label = "update hero press bloom",
    )
    // The video layer follows the card's press sink (SinkFeedback's own spring(0.8, 600) and
    // depth), since it now sits behind the card instead of inside its scaled clip.
    val mediaSink by animateFloatAsState(if (pressed) .985f else 1f, spring(.8f, 600f), label = "update hero media sink")
    Box(
        Modifier.widthIn(max = UpdateWidth).fillMaxWidth().padding(horizontal = inset).padding(top = 6.dp),
    ) {
        // Round 24: the card's picture is the hero video. It is laid out as a sibling BEHIND
        // the card (outside the card's clip) so that, when the card is tapped, the very same
        // TextureView simply grows from the card's bounds to the whole page — no second
        // player, no new Surface, no jump back to the first frame.
        HeroMedia(
            video = video,
            firstFrame = firstFrame,
            lastFrame = lastFrame,
            canPlay = pageActive,
            // At phase 3 with the video done the page's full-bleed still has taken over.
            hidden = phase >= 3 && video.status == HeroVideoStatus.Done,
            modifier = Modifier
                .heroMediaBounds(height, expansion, pageCoords, pageSize)
                .graphicsLayer {
                    scaleX = mediaSink
                    scaleY = mediaSink
                    shape = RoundedCornerShape(radius)
                    clip = true
                },
        )
        Box(
            Modifier.fillMaxWidth().height(height)
                // clickable 放在 clip 之前：SinkFeedback 缩放的是它之后的整张卡（含圆角裁剪），与原 graphicsLayer 位置一致。
                .clickable(
                    interactionSource = pressSource,
                    indication = HeroSinkFeedback,
                    role = Role.Button,
                    enabled = cardAction != null,
                ) {
                    haptic(CouiHapticEffect.Switch)
                    cardAction?.invoke()
                }
                .clip(RoundedCornerShape(radius)),
        ) {
            // Readability washes over the video: the installed version's warm wash at the
            // top crossfades into the found release's night wash at the bottom (behind the
            // digits and the pill). Both fade out as the card reaches full screen.
            Box(
                Modifier.fillMaxSize().alpha(1f - expansion).background(
                    Brush.verticalGradient(
                        listOf(UpdateDigitWarm.copy(alpha = .16f * (1f - treatment)), Color.Transparent),
                    ),
                ),
            )
            Box(
                Modifier.fillMaxSize().alpha(1f - expansion).background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, UpdateNight.copy(alpha = .34f * treatment)),
                    ),
                ),
            )
            // The press bloom: a warm swell of light that grows out of the artwork
            // while the finger is down and settles back as it lifts — the second
            // half of the press response, paired with the card's spring scale. The
            // bloom value is read only inside the graphicsLayer block (layer phase),
            // so the press animation never recomposes the card.
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    alpha = (1f - expansion) * pressBloom
                    val swell = 1f + .18f * pressBloom
                    scaleX = swell
                    scaleY = swell
                }.background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, UpdateDigitWarm.copy(alpha = .30f), Color.Transparent),
                    ),
                ),
            )
            Column(
                Modifier.fillMaxSize().offset(y = shift),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                MorphVersionText(heroVersion, digitSize.sp, digitColor, Modifier.testTag("update_hero"))
                Text(
                    stringResource(R.string.update_hero_app),
                    style = COUITheme.textStyles.description.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = digitColor.copy(alpha = .92f),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            AnimatedVisibility(
                visible = phase <= 1,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
                enter = fadeIn(tween(200, easing = COUIEaseEasing)), exit = fadeOut(tween(180, easing = COUIEaseEasing)),
            ) {
                // The pill is its own component with its own tap target (see
                // UpdateStatusPill): it acts on the state it displays, and its
                // taps are consumed there, never reaching the card's tap-to-check
                // underneath. The action follows the displayed state: a found
                // release starts the download flow (the same call the State 2
                // bottom button makes); every other resting state re-checks;
                // while checking, or once the morph has started, it is inert.
                // Round 24: the pill acts like the card (check, or open the found release).
                // The picture under it is now a TextureView, which a Compose backdrop
                // recording cannot sample, so the pill runs COUI's own non-blur
                // transparent fill instead of the backdrop glass (provider cleared
                // explicitly so no outer recording is picked up).
                CompositionLocalProvider(LocalMaterialBackdrop provides null) {
                    UpdateStatusPill(state, target != null, cardAction)
                }
            }
        }
    }
}

internal enum class HeroVideoStatus { Waiting, Playing, Done }

/**
 * Round 24: the update card's hero video, played once per visit to the page. [status] goes
 * Waiting → Playing → Done and never back; Done covers played out, paused / left mid-play,
 * and failed — every one of them rests on the last frame.
 */
@Stable
internal class HeroVideoState {
    var status by mutableStateOf(HeroVideoStatus.Waiting)
    /** True from the player's first rendered frame (MEDIA_INFO_VIDEO_RENDERING_START). */
    var renderingStarted by mutableStateOf(false)

    fun finish() {
        status = HeroVideoStatus.Done
    }
}

/**
 * Sizes and places the hero media between the card's own bounds (expansion 0) and the whole
 * page (expansion 1). The node itself still reports the card's size to the column, so
 * nothing around the card moves; the child is measured larger and placed back by the card's
 * offset inside the page, read from the placement scope's coordinates.
 */
private fun Modifier.heroMediaBounds(
    cardHeight: Dp,
    expansion: Float,
    pageCoords: () -> LayoutCoordinates?,
    pageSize: IntSize,
): Modifier = layout { measurable, constraints ->
    val cardW = constraints.maxWidth
    val cardH = cardHeight.roundToPx()
    val e = expansion.coerceIn(0f, 1f)
    val w = (cardW + (pageSize.width - cardW) * e).roundToInt().coerceAtLeast(1)
    val h = (cardH + (pageSize.height - cardH) * e).roundToInt().coerceAtLeast(1)
    val placeable = measurable.measure(Constraints.fixed(w, h))
    layout(cardW, cardH) {
        val page = pageCoords()
        val self = coordinates
        val origin = if (e > 0f && page != null && self != null && page.isAttached && self.isAttached) {
            page.localPositionOf(self, Offset.Zero)
        } else Offset.Zero
        placeable.place((-origin.x * e).roundToInt(), (-origin.y * e).roundToInt())
    }
}

/**
 * The hero picture: first frame until the video's first frame renders, the playing video,
 * then its last frame. Played muted, once, only while the page is active and RESUMED.
 */
@Composable
private fun HeroMedia(
    video: HeroVideoState,
    firstFrame: Painter,
    lastFrame: Painter,
    canPlay: Boolean,
    hidden: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier.alpha(if (hidden) 0f else 1f).background(UpdateNight)) {
        if (video.status != HeroVideoStatus.Done) {
            HeroVideoSurface(video, canPlay, Modifier.fillMaxSize())
            if (!video.renderingStarted) {
                Image(firstFrame, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
        } else {
            Image(lastFrame, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun HeroVideoSurface(video: HeroVideoState, canPlay: Boolean, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { owner, _ ->
            resumed = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var surface by remember { mutableStateOf<Surface?>(null) }
    val play = surface != null && resumed && canPlay && video.status != HeroVideoStatus.Done
    // One player for the whole visit. It is created when the surface, the RESUMED state and
    // the page's activity all line up, and released when any of them goes away: paused,
    // leaving the page or a lost surface all end the play on the last frame (no replay).
    DisposableEffect(play) {
        if (!play || video.status != HeroVideoStatus.Waiting) return@DisposableEffect onDispose { }
        val target = surface!!
        val player = MediaPlayer()
        var released = false
        fun release() {
            if (released) return
            released = true
            runCatching { player.release() }
        }
        try {
            context.resources.openRawResourceFd(R.raw.update_hero).use { afd ->
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            player.setSurface(target)
            player.setVolume(0f, 0f)
            player.isLooping = false
            player.setOnInfoListener { _, what, _ ->
                if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) video.renderingStarted = true
                false
            }
            player.setOnCompletionListener {
                video.finish()
                release()
            }
            player.setOnErrorListener { _, _, _ ->
                video.finish()
                release()
                true
            }
            player.setOnPreparedListener { if (!released) it.start() }
            video.status = HeroVideoStatus.Playing
            player.prepareAsync()
        } catch (_: Exception) {
            video.finish()
            release()
        }
        onDispose {
            if (video.status == HeroVideoStatus.Playing) video.finish()
            release()
        }
    }
    AndroidView(
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = false
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
                        applyHeroCrop(this@apply, width, height)
                        surface = Surface(texture)
                    }

                    override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {
                        applyHeroCrop(this@apply, width, height)
                    }

                    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                        surface?.release()
                        surface = null
                        return true
                    }

                    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                }
            }
        },
        modifier = modifier,
    )
}

/** Centre-crop the square 1080² video into the view, matching ContentScale.Crop on the stills. */
private fun applyHeroCrop(view: TextureView, width: Int, height: Int) {
    if (width <= 0 || height <= 0) return
    val videoW = HeroVideoSize
    val videoH = HeroVideoSize
    val scale = max(width / videoW, height / videoH)
    val matrix = Matrix()
    matrix.setScale(videoW * scale / width, videoH * scale / height, width / 2f, height / 2f)
    view.setTransform(matrix)
}

private const val HeroVideoSize = 1080f

/**
 * The glass pill inside the hero card: checking, found, up-to-date — the State 1
 * status, and the page's single source of it (no second status line exists under
 * the card). The pill is COUI's own Button, built exactly like the COUI example
 * app's About hero action (a COUI button with the transparent factory over
 * artwork), and it is a two-layer glass capsule:
 *
 * - Base layer: the Button's backdrop blur. The caller provides a
 *   [LocalMaterialBackdrop] fed by a recording of the card's artwork stack
 *   alone, and the transparent preset (25px blur, overlay + luminosity tints)
 *   replaces the fill — the glass IS the picture beneath the pill, in the
 *   artwork's current Ken Burns frame, so the capsule looks carved into the
 *   artwork at rest, mid-scroll, mid-press and mid-morph. With no provider
 *   (blur off / no runtime shaders) the Button keeps the transparent factory's
 *   translucent white fill — COUI's own non-blur fallback.
 * - Sheen layer: the library material layer over the base — edge lighting and
 *   inner shadow, plus the touch spotlight that glows up under the finger,
 *   follows it while it drags across the pill, and spreads and fades as it
 *   lifts (the same `COUISpotLightEffect` the example's capsule runs).
 *
 * The pill has exactly ONE outline: the Button's own capsule. The pre-round-6
 * hand-rolled pill's border ring (`Modifier.border` with a RoundedCornerShape)
 * is deleted: it sat OUTSIDE the Button's touch-motion layer, so the Button's
 * capsule slid inside a static ring on every press/drag — the doubled border
 * at rest and the detached pale twin in the user's recording.
 *
 * It is its own tap target, separate from the card underneath: the Button's
 * click consumes the tap, so a press on the pill never falls through to the
 * card's tap-to-check. [onAction] is the primary action for the state the pill
 * displays (the caller maps: found → download, resting states → check), or
 * null while a check is running or the morph has started, when the pill is
 * disabled — the transparent factory's disabled colors equal its enabled ones,
 * so the inert pill looks exactly like the live one.
 */
@Composable
private fun UpdateStatusPill(state: UpdateUiState, hasTarget: Boolean, onAction: (() -> Unit)?) {
    val text = when {
        state.checking -> stringResource(R.string.update_detecting)
        hasTarget -> stringResource(R.string.update_found_tap)
        state.error != null -> stringResource(R.string.update_failed)
        state.publishedRelease != null -> stringResource(R.string.update_latest)
        else -> stringResource(R.string.update_not_checked)
    }
    val haptic = rememberCouiHaptic()
    Button(
        onClick = {
            haptic(CouiHapticEffect.Switch)
            onAction?.invoke()
        },
        enabled = onAction != null,
        minWidth = 0.dp,
        minHeight = 32.dp,
        cornerRadius = 16.dp,
        colors = ButtonDefaults.buttonColorsTransparent(),
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (state.checking) {
                CircularProgressIndicator(
                    size = 13.dp, strokeWidth = 2.dp,
                    colors = ProgressIndicatorDefaults.loadingViewColors(foregroundColor = Color.White),
                )
            }
            AnimatedContent(
                targetState = text,
                transitionSpec = { fadeIn(tween(240, easing = COUIEaseEasing)) togetherWith fadeOut(tween(160, easing = COUIEaseEasing)) },
                label = "update pill text",
            ) { value ->
                Text(value, color = Color.White, style = COUITheme.textStyles.bodyS, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/**
 * 主卡上的版本号。COUI 第二十二轮：原来逐位自绘的「翻牌」（rotationX ±86°）+ 整体液态脉动（放大 + 模糊）
 * 换成 COUI 的 RollingNumber（相机连拍计数 RollingNumView 的移植：变化的数位 200ms 滚动、倾斜 45° 淡出淡入，
 * 每位等宽不跳宽）。版本号按「.」分段，每段一个 RollingNumber，点号是静态文字；段数变化（如 0.9 → 0.9.1）时
 * 新段直接出现。解析不出纯数字段（理论上 updateHeroVersion 已只留数字和点）时退回普通文字。
 */
@Composable
private fun MorphVersionText(version: String, fontSize: TextUnit, color: Color, modifier: Modifier = Modifier) {
    val style = COUITheme.textStyles.headlineL.copy(
        fontSize = fontSize, lineHeight = fontSize * 1.12f, fontWeight = FontWeight.Bold,
    )
    val segments = remember(version) { version.split('.').map { it.length to it.toIntOrNull() } }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (segments.any { it.second == null }) {
            Text(version, style = style, color = color, maxLines = 1)
        } else {
            segments.forEachIndexed { index, (digits, value) ->
                if (index > 0) Text(".", style = style, color = color)
                RollingNumber(value = value!!, rollOnesDigit = true, minDigits = digits, color = color, style = style)
            }
        }
    }
}

/** State 1's below-card block: the 软件版本 line, the status caption, and the error / read-only cards. */
@Composable
private fun UpdateStateOneDetails(
    state: UpdateUiState,
    target: AppUpdate?,
    phase: Int,
    readOnlyRelease: AppUpdate?,
    model: UpdateViewModel,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    // The full version string turns over in step with the digits (same tween family,
    // synchronized to the in-card morph): the installed build's string at rest, the
    // manifest's string once a release is found. No shortening — the full strings.
    val versionValue = if (phase >= 1 && target != null) target.versionName else BuildConfig.VERSION_NAME
    Column(
        Modifier.widthIn(max = UpdateWidth).fillMaxWidth().padding(horizontal = 30.dp, vertical = 18.dp),
    ) {
        Text(stringResource(R.string.update_software_version), style = styles.bodyS, color = colors.labelSecondary)
        AnimatedContent(
            targetState = versionValue,
            transitionSpec = {
                (fadeIn(tween(300, easing = COUIEaseEasing)) + slideInVertically(tween(300, easing = COUIMoveEaseEasing)) { it / 3 }) togetherWith
                    (fadeOut(tween(180, easing = COUIEaseEasing)) + slideOutVertically(tween(180, easing = COUIOutEaseEasing)) { -it / 3 })
            },
            label = "update version string",
        ) { value ->
            Text(
                value, Modifier.padding(top = 3.dp).testTag("update_version"),
                style = styles.bodyM, color = colors.labelPrimary,
            )
        }
        // No status line under the version string: the glass pill inside the hero
        // card is the single source of update status on this page (checking /
        // found / up-to-date / failed). This block used to repeat state.status
        // here, so the same state showed twice on one screen.
        if (state.error != null) {
            // The error card follows the page theme (round 10): it used to keep
            // its night styling unconditionally, which in the light theme put a
            // solid black block on State 1's plain background. The dark theme
            // keeps the night tint; the light theme gets the theme's card
            // surface with themed text and buttons. (The copy of this block in
            // State 2's panel floats over the aurora and stays night — see
            // UpdateInfoPanel, which passes dark = true explicitly.)
            val darkCard = colors.isDark
            AppearFade {
                Box(
                    Modifier.fillMaxWidth().padding(top = 16.dp).clip(UpdatePanelShape)
                        .background(if (darkCard) UpdatePanelTint else colors.cardBackground)
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                ) { UpdateError(state, model, dark = darkCard) }
            }
        } else if (readOnlyRelease != null && target == null) {
            Text(
                stringResource(R.string.update_published_version) + "：" + readOnlyRelease.versionName,
                Modifier.padding(top = 12.dp), style = styles.bodyS, color = colors.labelPrimary,
            )
            Text(
                stringResource(R.string.update_published_preview_notice, BuildConfig.VERSION_NAME),
                Modifier.padding(top = 6.dp), style = styles.description, color = colors.labelSecondary,
            )
        }
    }
}

@Composable
private fun UpdateInfoPanel(
    state: UpdateUiState,
    release: AppUpdate?,
    sections: List<ReleaseNoteSection>,
    model: UpdateViewModel,
    artwork: LayerBackdrop?,
    blurHeightLimit: Int,
) {
    var panelHeight by remember { mutableStateOf(0) }
    // A long changelog must not allocate a blur layer taller than the window.
    val panel = if (artwork != null && panelHeight in 1..blurHeightLimit) {
        Modifier.couiViewBlur(artwork, UpdatePanelBlur, UpdatePanelShape)
    } else {
        Modifier.background(UpdatePanelTint.copy(alpha = .72f), UpdatePanelShape)
    }
    val styles = COUITheme.textStyles
    Column(
        Modifier.widthIn(max = UpdateWidth).fillMaxWidth().padding(horizontal = 18.dp)
            .onSizeChanged { panelHeight = it.height }.clip(UpdatePanelShape).then(panel).border(1.dp, Color.White.copy(alpha = .11f), UpdatePanelShape)
            .padding(horizontal = 18.dp, vertical = 18.dp),
    ) {
        Text(stringResource(if (state.canInstallOfficialUpdates || release == null) R.string.update_software_version else R.string.update_published_version),
            style = styles.bodyL.copy(fontSize = 20.sp), color = Color.White,
            fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
        val size = release?.sizeBytes?.takeIf { it > 0 }?.let(::updateSize)
        val versionLine = listOfNotNull(release?.versionName ?: BuildConfig.VERSION_NAME, size).joinToString(" | ")
        AnimatedContent(
            targetState = versionLine,
            transitionSpec = {
                (fadeIn(tween(300, easing = COUIEaseEasing)) + slideInVertically(tween(300, easing = COUIMoveEaseEasing)) { it / 3 }) togetherWith
                    (fadeOut(tween(180, easing = COUIEaseEasing)) + slideOutVertically(tween(180, easing = COUIOutEaseEasing)) { -it / 3 })
            },
            label = "update panel version",
            modifier = Modifier.padding(top = 4.dp).testTag("update_version"),
        ) { value ->
            Text(value, style = styles.bodyS.copy(fontSize = 16.sp), color = Color.White.copy(alpha = .9f))
        }
        if (!state.canInstallOfficialUpdates && release != null) {
            Text(stringResource(R.string.update_published_preview_notice, BuildConfig.VERSION_NAME),
                modifier = Modifier.padding(top = 8.dp), style = styles.description,
                color = Color.White.copy(alpha = .78f))
        }
        if (state.installPermissionRequired || state.downloadedFile != null || state.error != null) {
            Spacer(Modifier.height(14.dp))
            when {
                state.installPermissionRequired -> Text(stringResource(R.string.update_permission_hint), style = styles.bodyS, color = Color.White)
                state.error != null -> AppearFade { UpdateError(state, model, dark = true) }
                else -> Text(state.status, style = styles.bodyS, color = Color.White)
            }
        }
        if (release != null && sections.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = .12f))
            Text(
                stringResource(R.string.update_notes), style = styles.bodyL.copy(fontSize = 20.sp),
                color = Color.White, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() },
            )
            Column(
                Modifier.fillMaxWidth().padding(top = 6.dp).testTag("update_notes"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                sections.forEachIndexed { index, section ->
                    UpdateNoteSection(section, initiallyExpanded = index == 0)
                }
            }
        }
    }
}

/**
 * One changelog section in the reference's structure: a collapsible header (title +
 * chevron), a bold headline (the section's first line) and full body paragraphs. The
 * notes' own order is preserved, so a closing 注意事项 section stays last.
 */
@Composable
private fun UpdateNoteSection(section: ReleaseNoteSection, initiallyExpanded: Boolean) {
    val styles = COUITheme.textStyles
    var expanded by rememberSaveable(section.title, initiallyExpanded) { mutableStateOf(initiallyExpanded) }
    Column(Modifier.fillMaxWidth()) {
        if (section.title != null) {
            val notesState = stringResource(if (expanded) R.string.update_expanded else R.string.update_collapsed)
            Row(
                Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    section.title, style = styles.bodyM.copy(fontSize = 17.sp),
                    color = Color.White, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(
                    onClick = { expanded = !expanded }, modifier = Modifier.size(40.dp)
                        .semantics { stateDescription = notesState },
                    material = false,
                ) {
                    Box(Modifier.size(34.dp).background(Color.White.copy(alpha = .08f), CircleShape), contentAlignment = Alignment.Center) {
                        UpdateChevron(if (expanded) stringResource(R.string.update_collapse_notes) else stringResource(R.string.update_expand_notes), expanded)
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = section.title == null || expanded,
            // 动画第六轮：照 COUI ExpandableGroup 的展开/收起（coui-ui basic/ExpandableGroup.kt:197/252/258：
            // 400ms、MoveEase 0.3,0,0.1,1 = 公开的 COUIMoveEaseEasing）；淡化时长保留、曲线换 COUIEase。
            enter = expandVertically(tween(400, easing = COUIMoveEaseEasing)) + fadeIn(tween(180, easing = COUIEaseEasing)),
            exit = shrinkVertically(tween(400, easing = COUIMoveEaseEasing)) + fadeOut(tween(110, easing = COUIEaseEasing)),
        ) {
            Column(Modifier.padding(top = 4.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                section.blocks.forEachIndexed { index, block ->
                    when (block) {
                        // The notes' own first line keeps the headline treatment the
                        // plain-text format was designed around; in Markdown sections
                        // the first block is a bullet, so nothing changes there —
                        // emphasis inside Markdown comes from its **bold** runs.
                        is ReleaseNoteBlock.Paragraph -> Text(
                            annotatedNoteText(block.spans, headline = index == 0),
                            style = if (index == 0) styles.bodyM.copy(fontSize = 16.sp, lineHeight = 24.sp)
                                else styles.bodyS.copy(fontSize = 15.sp, lineHeight = 23.sp),
                            color = if (index == 0) Color.White else Color.White.copy(alpha = .86f),
                            fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        is ReleaseNoteBlock.Bullet -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("•", style = styles.bodyS.copy(fontSize = 15.sp, lineHeight = 23.sp),
                                color = Color.White.copy(alpha = .6f))
                            Text(
                                annotatedNoteText(block.spans, headline = false),
                                style = styles.bodyS.copy(fontSize = 15.sp, lineHeight = 23.sp),
                                color = Color.White.copy(alpha = .86f),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        ReleaseNoteBlock.Divider -> HorizontalDivider(
                            color = Color.White.copy(alpha = .12f),
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Builds the annotated string for one note block: bold runs (and a headline block's whole text) get the semibold span. */
private fun annotatedNoteText(spans: List<ReleaseNoteSpan>, headline: Boolean): AnnotatedString =
    buildAnnotatedString {
        spans.forEach { span ->
            if (span.bold || headline) {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(span.text) }
            } else {
                append(span.text)
            }
        }
    }

/** COUI ExpandableGroup 的箭头旋转曲线（coui-ui basic/ExpandableGroup.kt:261 `RotateEase`，库内 private）。 */
/** 更新页主卡的 COUI 按压下沉：库默认 spring(0.8, 600)，深度沿用原来的 0.985（大卡片沉 6% 太重）。 */
private val HeroSinkFeedback = SinkFeedback(sinkAmount = .985f)

private val CouiRotateEase = CubicBezierEasing(0.133f, 0f, 0.3f, 1f)

@Composable
private fun UpdateChevron(label: String, expanded: Boolean) {
    // 动画第六轮：照 COUI ExpandableGroup 箭头（basic/ExpandableGroup.kt:151/252/261：400ms、RotateEase 0.133,0,0.3,1；
    // 该曲线在库里是 private，这里按同值写出）。
    val rotation by animateFloatAsState(if (expanded) 0f else 180f, tween(400, easing = CouiRotateEase), label = "release notes chevron")
    Icon(
        COUIIcons.ExpandLess, contentDescription = label, tint = Color.White,
        modifier = Modifier.size(18.dp).rotate(rotation),
    )
}

@Composable
private fun UpdateMenu(
    state: UpdateUiState,
    model: UpdateViewModel,
    show: Boolean,
    routes: Boolean,
    onOpenRoutes: () -> Unit,
    onClose: () -> Unit,
) {
    val menuHaptics = rememberAppHaptics()
    // Dismissal follows the COUI demo / this app's account menu exactly: default
    // renderInRootScaffold (the popup registers in the root Scaffold's host) and
    // NO popupModifier. ListPopupLayout applies popupModifier to the popup's
    // full-screen outside-tap catcher Box before fillMaxSize, so the previous
    // widthIn(max = 260.dp) shrank the catcher to a 260dp strip — taps on the
    // right side of the screen, the ⋮ anchor included, never reached the dismiss
    // detector and the menu felt impossible to close. The menu's own width is
    // governed by minWidth and the layout's available-width measurement.
    OverlayListPopup(
        show = show, alignment = PopupPositionProvider.Align.End, onDismissRequest = onClose,
        minWidth = 176.dp,
    ) {
        // Content-switch transition (twelfth round): the main menu and the route
        // list used to swap instantly. The transition lives on this wrapper
        // OUTSIDE ListPopupColumn — animateContentSize springs the panel to the
        // new content size while the graphicsLayer replays a short fade plus a
        // directional slide (AppMotion.MenuSwapSlide) on every switch, forward
        // into the route list and mirrored on the way back. The rows inside the
        // column are untouched and stay its direct children; wrapping THEM was
        // the round-11 bug (see the note on the rows below). The popup's own
        // open/close animation is the library's — ListPopupLayout drives it
        // with its internal spring waves and this call site passes no
        // animation overrides, exactly like the account menu.
        val swapProgress = remember { Animatable(1f) }
        var swapArmed by remember { mutableStateOf(false) }
        val swapSign = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
        LaunchedEffect(routes) {
            if (!swapArmed) {
                // First composition is the opening itself; the library's enter
                // animation covers it, so only arm the swap transition here.
                swapArmed = true
                return@LaunchedEffect
            }
            swapProgress.snapTo(0f)
            swapProgress.animateTo(1f, AppMotion.springSpec())
        }
        Box(
            Modifier
                .animateContentSize(AppMotion.sizeSpring())
                .clipToBounds()
                .graphicsLayer {
                    val progress = swapProgress.value
                    alpha = 0.3f + 0.7f * progress.coerceIn(0f, 1f)
                    translationX = (1f - progress) * swapSign * (if (routes) 1f else -1f) *
                        AppMotion.MenuSwapSlide.toPx()
                },
        ) {
        ListPopupColumn {
            // The rows are the popup's own row component — DropdownImpl, the row
            // the COUI example app builds its ListPopupColumn menus from
            // (demo/menus/ListPopupDemo.kt, ListPopupRows) — not a hand-rolled
            // Surface row. Each DropdownImpl MUST stay a direct child of
            // ListPopupColumn: the column is a custom Layout whose measure
            // policy reads each direct child's PopupListItemParentData (the
            // parent data Modifier.popupListItem attaches inside DropdownImpl)
            // to build the gesture host's selectable-row table, and the
            // column's single pointer handler is the only path from a physical
            // tap to a row's onClick (the row's own semantics onClick serves
            // accessibility actions only). Any wrapper in between — this code
            // used to wrap every row in a Box carrying its test tag — leaves
            // the direct child's parent data null, so the row is registered as
            // a neutral band: it renders, but gets no press mask and taps on it
            // select nothing. That is the round-11 device bug: the text rows
            // were dead to touch while the switch row below, which carries its
            // own toggleable, kept working. DropdownImpl takes no modifier, so
            // the rows carry no test tags; tests address them by text + the
            // RadioButton role and click them with real touch input.
            if (routes) {
                val entries = UpdateSource.entries
                entries.forEachIndexed { index, source ->
                    DropdownImpl(
                        item = DropdownItem(text = source.label),
                        optionSize = entries.size,
                        isSelected = state.source == source,
                        index = index,
                        enabled = !state.downloading,
                        onSelectedIndexChange = {
                            menuHaptics(AppHaptic.Tap)
                            model.selectSource(source)
                            onClose()
                        },
                    )
                }
            } else {
                val menuActions = buildList {
                    if (!state.downloading) {
                        add(stringResource(R.string.update_routes) to { onOpenRoutes() })
                        if (!state.checking) {
                            add(stringResource(R.string.update_check) to {
                                onClose()
                                model.checkForUpdates()
                            })
                        }
                        if (!state.checking && state.update != null && state.downloadedFile == null) {
                            add(stringResource(R.string.update_background) to {
                                onClose()
                                model.downloadUpdateInBackground()
                            })
                        }
                    } else {
                        add(stringResource(R.string.update_background) to {
                            onClose()
                            model.minimizeToBackground()
                        })
                        add(stringResource(R.string.update_cancel) to {
                            onClose()
                            model.cancelDownload()
                        })
                    }
                }
                menuActions.forEachIndexed { index, (label, action) ->
                    DropdownImpl(
                        text = label,
                        optionSize = menuActions.size,
                        isSelected = false,
                        index = index,
                        onSelectedIndexChange = { menuHaptics(AppHaptic.Tap); action() },
                    )
                }
                // The automatic-checks row is a layout row, not a menu action:
                // DropdownItem has no trailing-control slot, and the control it
                // carries is COUI's own Switch.
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.update_automatic), Modifier.weight(1f), style = COUITheme.textStyles.bodyS)
                    Switch(state.automaticChecksEnabled, { menuHaptics(AppHaptic.Toggle); model.setAutomaticChecksEnabled(it) }, Modifier.testTag("settings_auto_update"))
                }
                // 上游 v0.9.3：参与 Beta 版本更新（检查更新时把预发布版也算进来）。
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("参与 Beta 版本更新", Modifier.weight(1f), style = COUITheme.textStyles.bodyS)
                    Switch(state.betaUpdatesEnabled, { menuHaptics(AppHaptic.Toggle); model.setBetaUpdatesEnabled(it) }, Modifier.testTag("settings_beta_updates"))
                }
            }
        }
        }
    }
}

@Composable
private fun UpdateError(state: UpdateUiState, model: UpdateViewModel, dark: Boolean = true) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val message = state.error ?: return
    var showDetails by rememberSaveable(message) { mutableStateOf(false) }
    val fallback = UpdateSources.nextProxy(state.source)
    // Text colors are parameterized by the surface the block sits on (round 10):
    // white on the night surfaces (State 2's aurora panel, State 1 in dark
    // theme), theme labels on State 1's light card. Nothing here is hard-coded
    // white any more, so the light card never renders white-on-white.
    val titleColor = if (dark) Color.White else colors.labelPrimary
    val detailColor = if (dark) Color.White.copy(alpha = .85f) else colors.labelSecondary
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(state.status.ifBlank { stringResource(R.string.update_failed) }, style = styles.bodyS, color = titleColor)
        if (showDetails) Text(message, style = styles.bodyS, color = detailColor)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // The label is the user's chosen short form ("更新线路", round 10) so
            // it sits evenly next to 查看详情 instead of wrapping to two lines.
            // The behaviour is unchanged: selectSource switches the route and —
            // because an error state has no update yet — immediately re-runs
            // the check on the new route (see UpdateViewModel.selectSource);
            // with an update already found it retries the download instead.
            UpdateButton(stringResource(R.string.update_fallback), "update_switch_route", Modifier.weight(1f), primary = false, dark = dark) {
                model.selectSource(fallback)
                if (state.update != null) model.downloadUpdate()
            }
            UpdateButton(stringResource(if (showDetails) R.string.update_hide_details else R.string.update_view_details),
                "update_error_details", Modifier.weight(1f), primary = false, dark = dark) { showDetails = !showDetails }
        }
    }
}

@Composable
private fun UpdateActions(state: UpdateUiState, model: UpdateViewModel, activity: Activity, modifier: Modifier) {
    Box(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .91f))))
            .then(modifier),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = UpdateWidth).fillMaxWidth().padding(horizontal = 35.dp)
                .padding(top = 20.dp, bottom = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // 底部操作区按状态分支互换（下载按钮 ↔ 进度行 ↔ 安装/重试）：第十三轮起走
            // 共享状态切换规格——同档淡化 + 主弹簧尺寸过渡，不再整行硬换；分支与文案不变。
            AnimatedContent(
                targetState = when {
                    state.downloading -> 0
                    state.installPermissionRequired -> 1
                    state.downloadedFile != null -> 2
                    state.error != null -> 3
                    state.update != null -> 4
                    else -> 5
                },
                transitionSpec = {
                    fadeIn(AppMotion.stateFadeSpec()) togetherWith fadeOut(AppMotion.stateFadeSpec()) using
                        SizeTransform(clip = false) { _, _ -> AppMotion.springSpec() }
                },
                label = "updateActions",
            ) { branch ->
                when (branch) {
                    0 -> UpdateDownloadActions(state, model)
                    1 -> UpdateButton(stringResource(R.string.update_allow_install), "update_permission") { model.openInstaller(activity) }
                    2 -> UpdateButton(stringResource(R.string.update_install), "update_install") { model.openInstaller(activity) }
                    3 -> UpdateButton(stringResource(if (state.update != null) R.string.update_redownload else R.string.update_retry), "update_retry") {
                        if (state.update != null) model.downloadUpdate() else model.checkForUpdates()
                    }
                    4 -> UpdateButton(stringResource(R.string.update_download_install), "update_download") {
                        model.downloadUpdate()
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateDownloadActions(state: UpdateUiState, model: UpdateViewModel) {
    val styles = COUITheme.textStyles
    // 下载进度平滑（第十三轮）：网络分片回来的进度是跳格的，百分比文字、已下载大小
    // 与进度条共用同一份 AppMotion.progressSpec 补间值，读数与条长始终一致；
    // 进度未知（null）时维持原来的不确定态，不参与补间。
    val rawProgress = state.downloadProgress?.coerceIn(0f, 1f)
    val smoothProgress by animateFloatAsState(
        targetValue = rawProgress ?: 0f,
        animationSpec = AppMotion.progressSpec(),
        label = "downloadProgressSmooth",
    )
    val progress = if (rawProgress == null) null else smoothProgress.coerceIn(0f, 1f)
    val size = state.update?.sizeBytes?.takeIf { it > 0 }
    val progressLabel = if (progress == null) stringResource(R.string.update_downloading)
        else stringResource(R.string.update_downloading_percent, (progress * 100).toInt())
    val sizeLabel = if (size != null && progress != null) "${updateSize((size * progress).toLong())} / ${updateSize(size)}" else null
    Text(listOfNotNull(progressLabel, sizeLabel).joinToString(" · "), style = styles.bodyS, color = Color.White, textAlign = TextAlign.Center)
    LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().testTag("update_progress"))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        UpdateButton(stringResource(R.string.update_background), "update_background", Modifier.weight(1f), onClick = model::minimizeToBackground)
        UpdateButton(stringResource(R.string.update_cancel), "update_cancel", Modifier.weight(1f), primary = false, onClick = model::cancelDownload)
    }
}

@Composable
private fun UpdateButton(label: String, tag: String, modifier: Modifier = Modifier, primary: Boolean = true, dark: Boolean = true, onClick: () -> Unit) {
    // The capsule is COUI's own Button end to end (the library component for the
    // ColorOS control): the primary keeps the update page's blue through the primary
    // color factory, the secondary is COUI's transparent button — the variant COUI
    // defines for buttons laid over dark backdrops. The hand-painted gradient fill,
    // border and the material opt-out that used to fake the capsule are gone; the
    // COUI press scale / material layer now provide the press feedback.
    // On a light surface (dark = false, State 1's themed error card) the
    // transparent-over-dark variant would be invisible, so the secondary takes
    // the theme's neutral container fill and label color instead (round 10).
    val colors = COUITheme.colorScheme
    Button(
        onClick = onClick,
        minHeight = 48.dp,
        colors = if (primary) {
            // 第二十七轮：默认蓝时保持原来的更新按钮蓝；选了别的主题色就跟主题色走。
            ButtonDefaults.buttonColorsPrimary(color = if (LocalThemeAccent.current == null) UpdateButtonBlue else colors.primary, contentColor = Color.White)
        } else if (dark) {
            ButtonDefaults.buttonColorsTransparent()
        } else {
            ButtonDefaults.buttonColors(color = colors.container4, contentColor = colors.labelPrimary)
        },
        modifier = modifier.fillMaxWidth().testTag(tag),
    ) {
        Text(label, style = COUITheme.textStyles.bodyM.copy(fontSize = if (primary) 17.sp else 14.sp),
            color = if (primary || dark) Color.White else colors.labelPrimary,
            fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

private fun updateSize(size: Long): String = when {
    size >= 1024L * 1024 * 1024 -> String.format(Locale.ROOT, "%.2f GB", size / (1024.0 * 1024 * 1024))
    size >= 1024L * 1024 -> String.format(Locale.ROOT, "%.1f MB", size / (1024.0 * 1024))
    else -> "${size / 1024} KB"
}
