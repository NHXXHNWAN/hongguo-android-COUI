package com.hongguo.android

import io.github.suqi8.coui.kmp.anim.COUIMoveEaseEasing
import io.github.suqi8.coui.kmp.anim.COUIEaseEasing
import com.hongguo.android.ui.AnimatedIconSwap
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.account.AccountViewModel

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import com.hongguo.android.ui.coui.couiVerticalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import com.hongguo.android.ui.coui.CouiLazyVerticalGrid
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongguo.account.AccountSessionStatus
import com.hongguo.android.danmaku.DanmakuOverlay
import com.hongguo.android.danmaku.DanmakuPrefs
import androidx.media3.common.Player
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.SnackbarDuration
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.effect.LocalCOUIMaterialEffectEnabled
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.IntentSliderPlaybackState
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.Messages
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import io.github.suqi8.coui.kmp.icon.extended.Playlist
import io.github.suqi8.coui.kmp.icon.extended.Reply
import io.github.suqi8.coui.kmp.icon.extended.More
import io.github.suqi8.coui.kmp.icon.extended.Music
import io.github.suqi8.coui.kmp.icon.extended.Timer
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.FavoritesFill
import io.github.suqi8.coui.kmp.icon.extended.Lock
import io.github.suqi8.coui.kmp.icon.extended.Pause
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Redo
import io.github.suqi8.coui.kmp.icon.extended.Sidebar
import io.github.suqi8.coui.kmp.icon.extended.Unlock
import io.github.suqi8.coui.kmp.icon.extended.ZoomOut
import io.github.suqi8.coui.kmp.theme.LocalContentColor
import io.github.suqi8.coui.kmp.window.WindowBottomSheet
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/** 动画第六轮：播放器控件层显隐 180ms（COUI 无对应时长，保留）、曲线 COUIEaseEasing（coui-ui anim/COUIEaseInterpolators.kt:9）。 */
private val PlayerChromeFade = tween<Float>(180, easing = COUIEaseEasing)

@Composable
internal fun EpisodePlayerScreen(state: HongguoUiState, model: HongguoViewModel, accountModel: AccountViewModel? = null,
                                 active: Boolean = true, onCommentsLogin: () -> Unit = {},
                                 snackbarHostState: SnackbarHostState? = null) {
    val detail = state.detail ?: return
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val view = LocalView.current
    val activity = LocalActivity.current
    // Landscape hides all system bars; portrait hides ONLY the top status bar when portrait immersive is active
    // (keeping the bottom navigation bar untouched so swipe-to-next never fights system home gestures).
    val fullScreen = playerHidesSystemBars(LocalConfiguration.current.orientation)
    var portraitImmersive by rememberSaveable(state.portraitHideStatusBar) { mutableStateOf(state.portraitHideStatusBar) }
    val hideStatusBarOnly = !fullScreen && portraitImmersive
    val currentFullScreen by rememberUpdatedState(fullScreen)
    val currentHideStatusBarOnly by rememberUpdatedState(hideStatusBarOnly)
    // [active] is false while the closing player fades out: the bars and foreground state are handed back at once,
    // and taken again if the player is reopened before the fade ends.
    DisposableEffect(lifecycle, model, activity, view, active) {
        if (!active) return@DisposableEffect onDispose { }
        val controller = activity?.window?.let { WindowCompat.getInsetsController(it, view) }
        val lightStatus = controller?.isAppearanceLightStatusBars
        val lightNavigation = controller?.isAppearanceLightNavigationBars
        val barBehavior = controller?.systemBarsBehavior
        (activity as? ComponentActivity)?.applyPlayerBarStyle()
        controller?.let { applyPlayerSystemBars(it, currentFullScreen, currentHideStatusBarOnly) }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> model.onPlayerForeground(true)
                Lifecycle.Event.ON_RESUME -> controller?.let { applyPlayerSystemBars(it, currentFullScreen, currentHideStatusBarOnly) }
                Lifecycle.Event.ON_STOP -> model.onPlayerForeground(false)
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) model.onPlayerForeground(true)
        onDispose {
            lifecycle.removeObserver(observer)
            model.onPlayerForeground(false)
            controller?.let {
                it.show(WindowInsetsCompat.Type.systemBars())
                if (lightStatus != null) it.isAppearanceLightStatusBars = lightStatus
                if (lightNavigation != null) it.isAppearanceLightNavigationBars = lightNavigation
                if (barBehavior != null) it.systemBarsBehavior = barBehavior
            }
        }
    }
    LaunchedEffect(activity, view, fullScreen, hideStatusBarOnly, active) {
        if (active) activity?.window?.let {
            applyPlayerSystemBars(WindowCompat.getInsetsController(it, view), fullScreen, hideStatusBarOnly)
        }
    }
    // 全屏观看 locks the orientation; closing the player hands back whatever the app had before.
    DisposableEffect(activity, active) {
        if (!active || activity == null) return@DisposableEffect onDispose { }
        val original = activity.requestedOrientation
        onDispose { activity.requestedOrientation = original }
    }
    CompositionLocalProvider(LocalPageActive provides active) {
        key(detail.id, state.offlinePlayback) {
            EpisodePager(
                state = state,
                model = model,
                detail = detail,
                accountModel = accountModel,
                active = active,
                portraitImmersive = portraitImmersive,
                onPortraitImmersiveChange = { portraitImmersive = it },
                onCommentsLogin = onCommentsLogin,
                snackbarHostState = snackbarHostState,
            )
        }
    }
}

/** Landscape full screen hides both the status bar and the navigation bar. */
internal fun playerHidesSystemBars(orientation: Int): Boolean = orientation == Configuration.ORIENTATION_LANDSCAPE

private data class PagerMovement(val scrolling: Boolean, val settled: Int, val synchronizing: Int?)

private suspend fun PagerState.followLandscapeEpisodeDrag(
    startPage: Int,
    initialTranslation: Float,
    updates: ReceiveChannel<LandscapeEpisodeDrag>,
    canSelect: (Int) -> Boolean,
): Int {
    val pageSize = layoutInfo.pageSize.toFloat()
    if (pageSize <= 0f) return 0
    val minimum = if (startPage > 0) -pageSize else 0f
    val maximum = if (startPage + 1 < pageCount) pageSize else 0f
    var deferredDirection = 0
    scroll(MutatePriority.UserInput) {
        fun distance() = (currentPage - startPage + currentPageOffsetFraction) * pageSize
        fun follow(translation: Float) {
            scrollBy((-translation).coerceIn(minimum, maximum) - distance())
        }

        follow(initialTranslation)
        var target = startPage
        for (update in updates) {
            when (update) {
                is LandscapeEpisodeDrag.Move -> follow(update.translation)
                is LandscapeEpisodeDrag.Release -> {
                    follow(update.translation)
                    val candidate = startPage + update.direction
                    if (candidate in 0 until pageCount && canSelect(candidate)) target = candidate
                    else deferredDirection = update.direction
                    break
                }
                LandscapeEpisodeDrag.Cancel -> break
                is LandscapeEpisodeDrag.Start -> Unit
            }
        }
        val destination = (target - startPage) * pageSize
        val releaseDistance = distance()
        updateTargetPage(target)
        if (releaseDistance != destination) {
            animate(releaseDistance, destination, animationSpec = tween(EpisodeSlideMillis, easing = COUIMoveEaseEasing)) { value, _ ->
                scrollBy(value - distance())
            }
        }
        if (currentPage != target || currentPageOffsetFraction != 0f) updateCurrentPage(target)
    }
    return deferredDirection
}

/** Scoped to one drama by EpisodePager's key. The player attaches after the slide settles. */
@Composable
internal fun rememberEpisodeLoadingAllowed(
    episodeId: String, firstFrameRendered: Boolean, playbackFailed: Boolean, pageSettled: Boolean,
): Boolean {
    var lastRenderedEpisodeId by remember { mutableStateOf<String?>(null) }
    var switchFinished by remember(episodeId) {
        mutableStateOf(lastRenderedEpisodeId == null || lastRenderedEpisodeId == episodeId)
    }
    if (firstFrameRendered && lastRenderedEpisodeId != episodeId) {
        SideEffect { lastRenderedEpisodeId = episodeId }
    }
    if (switchFinished) return true
    if (playbackFailed || (!firstFrameRendered && lastRenderedEpisodeId == episodeId)) {
        SideEffect { switchFinished = true }
        return true
    }

    // The target page must settle before its decoder attaches. After it paints its first frame,
    // Media3 can still briefly go READY -> BUFFERING as it starts playing.
    var waitingForFrameTooLong by remember(episodeId, firstFrameRendered) { mutableStateOf(false) }
    val settled by rememberUpdatedState(pageSettled)
    LaunchedEffect(episodeId, firstFrameRendered) {
        if (!firstFrameRendered) snapshotFlow { settled }.first { it }
        delay(EpisodeSwitchLoadingDelayMillis)
        if (firstFrameRendered) switchFinished = true else waitingForFrameTooLong = true
    }
    return waitingForFrameTooLong
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EpisodePager(state: HongguoUiState, model: HongguoViewModel, detail: DramaDetail, accountModel: AccountViewModel?,
                         active: Boolean, portraitImmersive: Boolean, onPortraitImmersiveChange: (Boolean) -> Unit,
                         onCommentsLogin: () -> Unit, snackbarHostState: SnackbarHostState?) {
    if (detail.episodes.isEmpty()) return
    val selected = state.episodePosition.coerceIn(detail.episodes.indices)
    val pager = rememberPagerState(initialPage = selected, pageCount = { detail.episodes.size })
    val latestSelected = rememberUpdatedState(selected)
    val landscapeDragScope = rememberCoroutineScope()
    var landscapeDragJob by remember { mutableStateOf<Job?>(null) }
    var landscapeDragUpdates by remember { mutableStateOf<Channel<LandscapeEpisodeDrag>?>(null) }
    var scrollSyncing by remember { mutableStateOf<Int?>(null) }
    var showEpisodes by rememberSaveable(detail.id) { mutableStateOf(false) }
    var showSpeed by rememberSaveable(detail.id) { mutableStateOf(false) }
    var showQuality by rememberSaveable(detail.id) { mutableStateOf(false) }
    var showDanmaku by rememberSaveable(detail.id) { mutableStateOf(false) }
    var showComments by rememberSaveable(detail.id) { mutableStateOf(false) }
    val dismissComments = { showComments = false }
    var showMore by rememberSaveable(detail.id) { mutableStateOf(false) }
    var showDownloadPicker by rememberSaveable(detail.id) { mutableStateOf(false) }
    var moreSubview by rememberSaveable(detail.id) { mutableStateOf(PlayerMoreSubview.MAIN) }
    val allDownloads by model.downloadManager.downloads.collectAsStateWithLifecycle()
    val downloadedEpisodeIds = remember(detail.id, allDownloads) {
        allDownloads.filter { it.series.id == detail.id && it.state == DownloadState.COMPLETED }
            .mapTo(HashSet()) { it.episode.id }
    }
    val latestDownloadedEpisodeIds = rememberUpdatedState(downloadedEpisodeIds)
    var doubleSpeedHeld by remember(state.video?.requestId) { mutableStateOf(false) }
    var seeking by remember(state.video?.requestId) { mutableStateOf(false) }
    var seekFraction by remember(state.video?.requestId) { mutableStateOf<Float?>(null) }
    // 清屏: only the picture remains until a tap, an inward pinch or back brings the controls back.
    var cleanScreen by rememberSaveable(detail.id) { mutableStateOf(false) }
    // Where a sideways drag across the picture began; non-null while that drag moves the progress.
    var dragSeekFrom by remember(state.video?.requestId) { mutableStateOf<Long?>(null) }
    val brightnessController = rememberPlayerBrightnessController(active)
    val volumeController = rememberPlayerVolumeController()
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Full screen: the drama's details beside the title instead of leaving the player for its page.
    var showInfo by rememberSaveable(detail.id, landscape) { mutableStateOf(false) }
    var levelControl by remember(detail.id, landscape) { mutableStateOf<PlayerLevelControl?>(null) }
    var holdingLevelControl by remember(detail.id, landscape) { mutableStateOf<PlayerLevelControl?>(null) }
    var levelPressCount by remember(detail.id, landscape) { mutableIntStateOf(0) }
    var controlLevel by remember { mutableFloatStateOf(0f) }
    val gestureDensity = LocalDensity.current
    val maxVerticalGestureSpanPx = remember(gestureDensity) { with(gestureDensity) { 360.dp.toPx() } }
    var gestureHud by remember { mutableStateOf<Pair<LandscapeGestureKind, Float>?>(null) }
    var renderedGestureHud by remember { mutableStateOf<Pair<LandscapeGestureKind, Float>?>(null) }
    var verticalGestureActive by remember { mutableStateOf(false) }
    var verticalGestureStart by remember { mutableStateOf(0f) }
    var gestureHudToken by remember { mutableIntStateOf(0) }
    if (gestureHud != null) renderedGestureHud = gestureHud

    // Only finger drags move the surface. A picker jump must not slide the last frame
    // off screen or show intermediate pages while the new episode prepares.
    LaunchedEffect(selected, detail.id, state.episodeTransitionToken) {
        if (landscapeDragJob != null || pager.currentPage != selected || pager.settledPage != selected) {
            scrollSyncing = selected
            try {
                landscapeDragJob?.cancelAndJoin()
                pager.scrollToPage(selected)
            } finally {
                scrollSyncing = null
            }
        }
    }
    LaunchedEffect(pager, detail.id, landscape) {
        if (landscape) return@LaunchedEffect
        var userScrollArmed = false
        snapshotFlow { PagerMovement(pager.isScrollInProgress, pager.settledPage, scrollSyncing) }.collect { movement ->
            if (movement.scrolling && movement.synchronizing == null) userScrollArmed = true
            if (!movement.scrolling && userScrollArmed) {
                userScrollArmed = false
                if (movement.synchronizing == null && movement.settled != latestSelected.value)
                    model.playEpisode(movement.settled)
            }
        }
    }

    // The current episode stays attached while the user drags, so its picture slides away with the page instead of
    // vanishing at drag start. Automatic sequential transitions stay attached continuously without waiting on a slide.
    val selectedEpisodeId = detail.episodes[selected].id
    val surfaceHosted = LocalImmersiveSurfaceHosted.current
    val surfaceHandoff = model.immersivePlayback
    val sharedSurface = remember(surfaceHosted, surfaceHandoff, detail.id) {
        surfaceHosted && surfaceHandoff.isSurfaceRoute(detail.id)
    }
    val selectedPageSettled = state.lastTransitionAutomatic || pager.settledPage == selected
    val activeVideo = state.video?.takeIf { selectedPageSettled && it.episodeId == selectedEpisodeId }
    // A temporary drag disables the owner without discarding this request's pause/resume intent.
    val playerPanelOpen = showEpisodes || showSpeed || showQuality || (landscape && showInfo) || showDanmaku || showComments || showMore || showDownloadPicker
    val sheetOpen = playerPanelOpen || levelControl != null
    val holdActive = doubleSpeedHeld && activeVideo != null && !sheetOpen
    // 长按下滑锁定会话倍速，再次下滑解除。
    val speedLocked = state.sessionPlaybackSpeed != null
    val holdSpeed = state.holdPlaybackSpeed
    var lockHint by remember(detail.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(lockHint) {
        if (lockHint != null) {
            delay(1_600L)
            lockHint = null
        }
    }
    val playback = rememberVideoPlayback(
        video = activeVideo,
        initialPositionMs = state.resumePositionMs,
        initialPlayWhenReady = state.resumePlayWhenReady,
        model = model,
        enabled = active,
        playbackSpeed = if (holdActive) holdSpeed else state.effectivePlaybackSpeed,
        queuedNextVideo = if (activeVideo != null) state.queuedNextVideo else null,
        autoPlayNext = state.autoPlayNext && !state.sleepTimer.blocksAutoAdvance,
        keepAliveInBackground = state.backgroundPlayback,
        seeking = seeking,
    )
    val toggleSpeedLock: () -> Boolean = {
        if (active && doubleSpeedHeld && !sheetOpen && activeVideo != null &&
            playback.player?.isPlaying == true && model.state.value.video?.requestId == activeVideo.requestId
        ) {
            model.togglePlaybackSpeedLock(activeVideo.requestId)
            doubleSpeedHeld = false
            lockHint = if (speedLocked) "已取消倍速锁定" else "已锁定 ${playbackSpeedLabel(holdSpeed)}"
            true
        } else false
    }
    val loadingAllowed = rememberEpisodeLoadingAllowed(
        episodeId = selectedEpisodeId,
        firstFrameRendered = state.firstFrameRendered && state.video?.episodeId == selectedEpisodeId,
        playbackFailed = state.playbackError != null,
        pageSettled = selectedPageSettled && !pager.isScrollInProgress,
    )
    val playbackHaptics = rememberAppHaptics()
    var keepCleanOnPause by remember(activeVideo?.requestId, landscape) { mutableStateOf(false) }
    val togglePlayback = {
        playbackHaptics(AppHaptic.Tap)
        playback.player?.let {
            if (it.playbackState == Player.STATE_ENDED) { it.seekTo(0); it.play() }
            else if (it.playWhenReady) it.pause() else it.play()
        }
        Unit
    }
    val togglePlaybackFromVideo = {
        keepCleanOnPause = landscape && cleanScreen &&
            playback.player?.let { it.playWhenReady && it.playbackState != Player.STATE_ENDED } == true
        togglePlayback()
    }
    // As in the official app: drag sideways across the picture to move the progress, the time shows in the middle,
    // and the jump happens on release. It shares the seek bar's state, so the bar follows and the pager stays still.
    val seekDrag: (SeekDragPhase, Float) -> Boolean = drag@{ phase, fraction ->
        val duration = playback.durationMs
        when (phase) {
            SeekDragPhase.START -> {
                val player = playback.player ?: return@drag false
                if (activeVideo == null || seeking || !state.firstFrameRendered || duration <= 0 || state.playbackError != null)
                    return@drag false
                dragSeekFrom = player.currentPosition
                seeking = true
                seekFraction = (player.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
                true
            }
            SeekDragPhase.MOVE -> {
                val from = dragSeekFrom ?: return@drag false
                dragSeekTarget(from, duration, fraction)?.let { seekFraction = it.toFloat() / duration }
                true
            }
            SeekDragPhase.END, SeekDragPhase.CANCEL -> {
                val from = dragSeekFrom
                val video = activeVideo
                val target = if (phase == SeekDragPhase.END && from != null) dragSeekTarget(from, duration, fraction) else null
                if (target != null && video != null && kotlin.math.abs(target - from!!) > 200) {
                    playback.player?.seekTo(target)
                    model.savePosition(video.episodeId, target, video.requestId, duration)
                }
                dragSeekFrom = null
                seeking = false
                seekFraction = null
                true
            }
        }
    }
    val activity = LocalActivity.current
    // COUI 第二十轮（B7）：播放器里的提示改 COUI Snackbar，宿主就在播放器里（压在视频上可见、
    // 全屏横屏也在）；App 传入共用的宿主，让播放器打开时的其它提示（如更新提示）也显示在这里。
    val playerSnackbar = snackbarHostState ?: remember { SnackbarHostState() }
    val noticeScope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val compactControls = configuration.screenWidthDp < 360 || LocalDensity.current.fontScale > 1.2f
    var lockRequested by rememberSaveable(detail.id, landscape) { mutableStateOf(false) }
    val touchLocked = landscape && lockRequested
    val pip = rememberPlayerPictureInPicture(
        autoEnterEnabled = state.autoPictureInPicture && !state.backgroundPlayback && active && activeVideo != null && !sheetOpen,
        playing = playback.isPlaying, videoWidth = playback.videoWidth, videoHeight = playback.videoHeight,
        onTogglePlay = togglePlayback)
    // The small window shows only the picture.
    val inPip = pip.active
    SyncEpisodeBackgroundPlayback(model, active, playback.ui, pager.isScrollInProgress && scrollSyncing == null, togglePlayback)
    val controlsTimeout = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        FullScreenControlsMillis, containsIcons = true, containsText = true, containsControls = true,
    ) ?: FullScreenControlsMillis
    val chromeHidden = cleanScreen || holdActive || inPip || touchLocked || showComments
    val levelControlsVisible = landscape && active && !chromeHidden && !playerPanelOpen && !seeking && !verticalGestureActive
    LaunchedEffect(levelControlsVisible) {
        if (!levelControlsVisible) {
            levelControl = null
            holdingLevelControl = null
            levelPressCount = 0
        }
    }
    BackHandler(enabled = active && (cleanScreen || (!landscape && portraitImmersive && !state.portraitHideStatusBar))) {
        if (cleanScreen) {
            cleanScreen = false
            if (!landscape && portraitImmersive && !state.portraitHideStatusBar) {
                onPortraitImmersiveChange(false)
                model.showPlayerNotice("已退出竖屏沉浸")
            }
        } else {
            onPortraitImmersiveChange(false)
            model.showPlayerNotice("已退出竖屏沉浸")
        }
    }
    val onPlayerBack: () -> Unit = {
        if (landscape && backReturnsToPortrait(activity?.requestedOrientation)) {
            activity?.requestPlayerFullScreen(false)
        } else {
            model.closePlayer()
        }
    }
    BackHandler(enabled = active && landscape && !touchLocked, onBack = onPlayerBack)
    BackHandler(enabled = active && showComments && !inPip, onBack = dismissComments)
    BackHandler(enabled = active && levelControl != null) { levelControl = null }
    LaunchedEffect(landscape) { cleanScreen = false }
    LaunchedEffect(landscape, touchLocked, sheetOpen, inPip) {
        if (!landscape || touchLocked || sheetOpen || inPip) {
            verticalGestureActive = false
            gestureHud = null
        }
    }
    LaunchedEffect(verticalGestureActive, gestureHudToken) {
        if (!verticalGestureActive && gestureHud != null) {
            delay(750)
            gestureHud = null
        }
    }
    // In full screen the controls step aside after a few seconds of playback.
    val levelButtonPressing = levelPressCount > 0
    LaunchedEffect(landscape, cleanScreen, playback.isPlaying, seeking, verticalGestureActive, sheetOpen, levelButtonPressing, touchLocked, controlsTimeout) {
        if (landscape && !touchLocked && !cleanScreen && playback.isPlaying && !seeking && !verticalGestureActive && !sheetOpen && !levelButtonPressing) {
            delay(controlsTimeout)
            cleanScreen = true
        }
    }
    // Anything the viewer has to act on brings the controls back: an error, a pause they did not ask for, or an
    // ending with nothing playing next. Pinching while already paused stays clean, since this only runs on a change.
    val endedForGood = playback.ended && !(state.autoPlayNext && selected + 1 < detail.episodes.size)
    LaunchedEffect(playback.playWhenReady, endedForGood, state.playbackError) {
        if ((!playback.playWhenReady && !keepCleanOnPause) || endedForGood || state.playbackError != null) cleanScreen = false
        keepCleanOnPause = false
    }
    // 暂停与切集保留锁定，退出播放器时由 ViewModel 清理。
    LaunchedEffect(activeVideo?.requestId, playback.playWhenReady, playback.ended, sheetOpen) {
        if (activeVideo == null || !playback.playWhenReady || playback.ended || sheetOpen) doubleSpeedHeld = false
    }
    // Pause while a swipe is in progress (the episode must not end and autoplay mid-drag); a swipe that comes back to
    // the same episode resumes it, a swipe to another episode leaves the release to the settled page change.
    // The hold starts on the drag's first event (not a frame later) and never changes the user's pause intent.
    val hold = rememberUpdatedState(playback.holdForGesture)
    val landscapeEpisodeDrag: (LandscapeEpisodeDrag) -> Boolean = drag@{ event ->
        if (event !is LandscapeEpisodeDrag.Start) {
            return@drag landscapeDragUpdates?.trySend(event)?.isSuccess == true
        }
        if (!active || !landscape || touchLocked || sheetOpen || inPip || seeking || doubleSpeedHeld ||
            scrollSyncing != null || pager.isScrollInProgress || landscapeDragUpdates != null || pager.currentPage != selected
        ) return@drag false

        val updates = Channel<LandscapeEpisodeDrag>(Channel.CONFLATED)
        landscapeDragUpdates = updates
        hold.value(true)
        landscapeDragJob = landscapeDragScope.launch {
            try {
                val deferredDirection = pager.followLandscapeEpisodeDrag(selected, event.translation, updates) { page ->
                    !state.offlinePlayback || detail.episodes[page].id in latestDownloadedEpisodeIds.value
                }
                if (pager.settledPage != selected) model.playEpisode(pager.settledPage)
                else if (state.offlinePlayback) {
                    // Keep offline skipping and end-of-list notices when the adjacent episode is unavailable.
                    if (deferredDirection > 0) model.nextEpisode()
                    else if (deferredDirection < 0) model.previousEpisode()
                }
            } finally {
                updates.close()
                landscapeDragUpdates = null
                landscapeDragJob = null
                if (pager.settledPage == latestSelected.value) hold.value(false)
            }
        }
        true
    }
    LaunchedEffect(pager) {
        pager.interactionSource.interactions.collect { if (it is DragInteraction.Start) hold.value(true) }
    }
    val dragging = pager.isScrollInProgress && scrollSyncing == null
    LaunchedEffect(dragging, playback.player) {
        if (playback.player == null) return@LaunchedEffect
        if (dragging) hold.value(true)
        else if (pager.settledPage == latestSelected.value) hold.value(false)
    }
    // The shared preview may already have painted a frame before we receive the first request.
    val adoptedPicture = remember(detail.id) { sharedSurface && surfaceHandoff.surfaceHasFrame }
    var openingRequestId by remember(detail.id) { mutableStateOf(state.video?.requestId) }
    if (openingRequestId == null && state.video != null) openingRequestId = state.video.requestId
    val showingAdoptedPicture = adoptedPicture && openingRequestId == state.video?.requestId
    var previousEpisodeId by remember { mutableStateOf(selectedEpisodeId) }
    val changedEpisode = remember(selectedEpisodeId, state.episodeTransitionToken) { previousEpisodeId != selectedEpisodeId }
    var hasPicture by remember { mutableStateOf(adoptedPicture) }
    val frameReady = state.firstFrameRendered && state.video?.episodeId == selectedEpisodeId
    val failed = state.playbackError != null
    SideEffect {
        previousEpisodeId = selectedEpisodeId
        if (failed) hasPicture = false else if (frameReady) hasPicture = true
    }
    val waitingForEpisode = changedEpisode && !frameReady && !failed
    val switching = dragging || waitingForEpisode
    // 第二十五轮：手动切集不再保留上一集的画面（上游 #97）。滑动中新页是黑底 +「第 N 集」，松手后若露出上一集
    // 的最后一帧，这行字就叠在旧画面上直到新首帧出来，看起来像「视频出来了字还挂着」。改回 sync1 前的行为：
    // 手动切集保持黑底等首帧（首帧出来字立即消失、黑底按原 240ms 淡出）；自动连播仍保留上一帧无缝衔接。
    val keepPicture = showingAdoptedPicture || (hasPicture && state.lastTransitionAutomatic)
    val showBlackCover = failed || (!frameReady && !keepPicture)
    val pictureCover = animateFloatAsState(
        targetValue = if (showBlackCover) 1f else 0f,
        animationSpec = tween(if (showBlackCover || state.lastTransitionAutomatic) 0 else 240, easing = COUIEaseEasing),
        label = "first_frame_fade",
    )
    // Pin the picture to the visible page for the frame before scrollToPage catches up.
    val videoPage = if (dragging) selected else pager.currentPage
    val view = LocalView.current
    // A sheet owns another window and can reveal system bars or change their icons without resuming the Activity.
    // Orientation and portrait immersive changes are applied by EpisodePlayerScreen.
    var wasSheetOpen by remember(activity, view, active) { mutableStateOf(false) }
    LaunchedEffect(sheetOpen, activity, view, active) {
        val sheetClosed = wasSheetOpen && !sheetOpen
        wasSheetOpen = sheetOpen
        if (active && sheetClosed) activity?.window?.let {
            applyPlayerSystemBars(WindowCompat.getInsetsController(it, view), landscape, !landscape && portraitImmersive)
        }
    }
    val visibleIndex = (if (state.lastTransitionAutomatic && !pager.isScrollInProgress) selected else pager.currentPage)
        .coerceIn(detail.episodes.indices)
    val visibleEpisode = detail.episodes[visibleIndex]
    val favorite = state.chaseFavorites.any { it.entry.card.id == detail.id }
    val cloudState = accountModel?.state?.collectAsStateWithLifecycle()?.value
    LaunchedEffect(active, cloudState?.message) {
        val msg = cloudState?.message ?: return@LaunchedEffect
        if (active) {
            accountModel.consumeMessage()
            model.showPlayerNotice(msg)
        }
    }
    val favoriteBusy = cloudState?.favoriteBusyIds?.contains(detail.id) == true
    val anyFavorite = favorite || (cloudState?.let { account ->
        account.sessionStatus == AccountSessionStatus.LOGGED_IN && account.favorites.any { it.card.id == detail.id }
    } == true)
    val card = state.selectedCard ?: DramaCard(detail.id, detail.title, detail.cover, detail.episodes.size, detail.summary)
    // Both option lists open directly above the corresponding button.
    var playerOrigin by remember { mutableStateOf(Offset.Zero) }
    var pagerHeightPx by remember { mutableIntStateOf(0) }
    var topChromeHeightPx by remember(landscape) { mutableIntStateOf(0) }
    var bottomChromeHeightPx by remember(landscape) { mutableIntStateOf(0) }
    val landscapeVerticalDrag: (LandscapeGestureKind, LandscapeDragPhase, Float) -> Boolean = vertical@{ kind, phase, totalDy ->
        if (!landscape || touchLocked || sheetOpen || inPip) return@vertical false
        when (phase) {
            LandscapeDragPhase.START -> {
                if (seeking || doubleSpeedHeld) return@vertical false
                val start = when (kind) {
                    LandscapeGestureKind.BRIGHTNESS -> brightnessController.readLevel()
                    LandscapeGestureKind.VOLUME -> volumeController.readLevel()
                    LandscapeGestureKind.HORIZONTAL_SEEK, LandscapeGestureKind.SWITCH_EPISODE -> return@vertical false
                }
                verticalGestureStart = start
                verticalGestureActive = true
                gestureHud = kind to start
                true
            }
            LandscapeDragPhase.MOVE -> {
                if (!verticalGestureActive) return@vertical false
                val next = adjustedVerticalGestureLevel(
                    startLevel = verticalGestureStart,
                    totalDy = totalDy,
                    containerHeight = pagerHeightPx.coerceAtLeast(1).toFloat(),
                    maxSpanPx = maxVerticalGestureSpanPx,
                )
                val applied = when (kind) {
                    LandscapeGestureKind.BRIGHTNESS -> brightnessController.applyLevel(next)
                    LandscapeGestureKind.VOLUME -> volumeController.applyLevel(next)
                    LandscapeGestureKind.HORIZONTAL_SEEK, LandscapeGestureKind.SWITCH_EPISODE -> return@vertical false
                }
                gestureHud = kind to applied
                true
            }
            LandscapeDragPhase.END, LandscapeDragPhase.CANCEL -> {
                verticalGestureActive = false
                gestureHudToken++
                true
            }
        }
    }
    var speedAnchor by remember { mutableStateOf<Rect?>(null) }
    var qualityAnchor by remember { mutableStateOf<Rect?>(null) }
    var pendingQualityNotice by remember(detail.id) { mutableStateOf<Pair<Long, String>?>(null) }
    LaunchedEffect(activeVideo?.requestId) {
        val pending = pendingQualityNotice ?: return@LaunchedEffect
        val video = activeVideo ?: return@LaunchedEffect
        if (video.requestId != pending.first) {
            pendingQualityNotice = null
            qualityFallbackNotice(pending.second, video.qualityLabel)?.let {
                playerSnackbar.showSnackbar(it)
            }
        }
    }
    val applyQualitySelection: (String) -> Unit = { quality ->
        if (quality != state.playbackQuality) {
            val player = playback.player.takeIf { activeVideo != null }
            val ended = player?.playbackState == Player.STATE_ENDED
            val positionMs = when {
                player == null -> -1L
                ended -> 0L
                else -> player.currentPosition
            }
            val playWhenReady = when {
                player == null -> state.resumePlayWhenReady
                ended -> true
                else -> player.playWhenReady
            }
            pendingQualityNotice = if (quality.isNotEmpty()) (activeVideo?.requestId ?: -1L) to quality else null
            model.setPlaybackQuality(quality, positionMs, playWhenReady)
        }
    }
    val qualityButton: @Composable () -> Unit = {
        val currentQuality = playbackQualityLabel(state.playbackQuality)
        PlayerTextButton(
            onClick = { showQuality = !showQuality; if (showQuality) showSpeed = false },
            modifier = Modifier.testTag("player_quality")
                .onGloballyPositioned { qualityAnchor = it.boundsInRoot() }
                .semantics { contentDescription = "清晰度，当前$currentQuality" },
        ) {
            Text(currentQuality, style = PlayerTextButtonStyle, color = COUITheme.colorScheme.labelOnColor, maxLines = 1)
        }
    }

    val openMore: (PlayerMoreSubview) -> Unit = { subview -> moreSubview = subview; showMore = true }
    val dismissMore = { showMore = false; moreSubview = PlayerMoreSubview.MAIN }
    val enterPip = {
        if (!pip.enter()) noticeScope.launch {
            playerSnackbar.showSnackbar("系统未允许小窗播放，可在系统设置中为本应用开启画中画", duration = SnackbarDuration.Long)
        }
    }
    val togglePortraitImmersive = {
        if (portraitImmersive) {
            onPortraitImmersiveChange(false)
            cleanScreen = false
            model.showPlayerNotice("已退出竖屏沉浸")
        } else {
            onPortraitImmersiveChange(true)
            cleanScreen = true
            model.showPlayerNotice("已进入竖屏沉浸，双指捏合退出")
        }
    }
    // The player is a black video surface in both themes (letterboxing, scrims and the
    // picture cover stay pure black); only the controls on top of it use COUI theme slots,
    // with labelOnColor for text/icons over the black picture.
    // 上游 v0.9.3：外层换成 EpisodePlayerLayout，本集评论抽屉从底部推起时同一块画面跟着缩放。
    EpisodePlayerLayout(
        commentsVisible = showComments && active && !inPip,
        transparentVideoStage = sharedSurface,
        onDismissComments = dismissComments,
        modifier = Modifier.clipToBounds().testTag("player_video_stage")
            .onGloballyPositioned {
                playerOrigin = it.positionInRoot()
                pagerHeightPx = it.size.height
            }
            .playerPinch(active && !sheetOpen && !landscape && !inPip) { expand ->
                // 上游：双指张开进入竖屏沉浸（隐藏状态栏 + 清屏），捏合退出。
                if (expand) {
                    val entering = !portraitImmersive || !cleanScreen
                    onPortraitImmersiveChange(true)
                    cleanScreen = true
                    if (entering) model.showPlayerNotice("已进入竖屏沉浸，双指捏合退出")
                } else {
                    val wasImmersive = portraitImmersive
                    onPortraitImmersiveChange(false)
                    cleanScreen = false
                    if (wasImmersive) model.showPlayerNotice("已退出竖屏沉浸")
                }
            },
        drawer = { drawerModifier ->
            val episode = detail.episodes[selected]
            val commentAccount by model.episodeCommentAccount.collectAsStateWithLifecycle()
            val owner = model.episodeCommentOwner.takeIf { commentAccount.sessionStatus == AccountSessionStatus.LOGGED_IN }
            EpisodeCommentsDrawer(
                seriesId = detail.id,
                episodeId = episode.id,
                episodeNumber = episode.index,
                accountKey = owner,
                onLogin = onCommentsLogin,
                onDismiss = dismissComments,
                modifier = drawerModifier,
                loadPage = { cursor -> model.loadEpisodeComments(detail.id, episode.id, cursor, expectedOwner = owner) },
                sendComment = { text -> model.sendEpisodeComment(detail.id, episode.id, text, expectedOwner = owner) },
            )
        },
    ) { resizingForComments ->
        // One persistent surface across the drama; moves with the active page during manual drags and stays
        // completely untouched during automatic sequential连播.
        val viewportPlayer = playback.player
        // 第二十六轮：竖屏铺满（VideoPlayer.kt PortraitFillState）；横屏、评论缩小画面、小窗保持 FIT。
        val portraitFill = !landscape && !resizingForComments && !inPip
        if (sharedSurface) {
            SideEffect { if (active) surfaceHandoff.portraitFill = portraitFill }
            DisposableEffect(surfaceHandoff) { onDispose { surfaceHandoff.portraitFill = false } }
        }
        if (viewportPlayer != null) {
            val shouldTrackViewport = sharedSurface && active &&
                (resizingForComments || pager.isScrollInProgress || pager.currentPage != videoPage)
            if (sharedSurface && active && !shouldTrackViewport) {
                SideEffect { surfaceHandoff.updateSurfaceViewport(viewportPlayer, null) }
            }
            val placement = Modifier.fillMaxSize().offset {
                val offsetPages = if (dragging) (videoPage - pager.currentPage) - pager.currentPageOffsetFraction else 0f
                val y = if (pagerHeightPx > 0) (offsetPages * pagerHeightPx).roundToInt() else 0
                IntOffset(0, y)
            }.then(if (shouldTrackViewport) Modifier.onGloballyPositioned { coordinates ->
                val topLeft = coordinates.positionInRoot()
                val bottomRight = coordinates.localToRoot(Offset(coordinates.size.width.toFloat(), coordinates.size.height.toFloat()))
                surfaceHandoff.updateSurfaceViewport(viewportPlayer, Rect(topLeft, bottomRight))
            } else Modifier)
            Box(placement) {
                if (!sharedSurface) VideoSurface(playback.ui, Modifier.fillMaxSize(), keepContentOnReset = true, fill = portraitFill)
                Box(Modifier.fillMaxSize().graphicsLayer { alpha = pictureCover.value }.background(Color.Black))
            }
        }
        // Keep landscape touch coordinates fixed while the pager carries the active picture away.
        val landscapeInteraction = landscape && !showComments && !touchLocked && activeVideo != null && playback.player != null
        PlayerInteractionLayer(
            modifier = if (landscapeInteraction) Modifier.testTag("player_toggle") else Modifier,
            available = landscapeInteraction,
            enabled = active && !sheetOpen && !inPip,
            onTap = { cleanScreen = !cleanScreen },
            onDoubleTap = { togglePlaybackFromVideo() },
            onHoldSpeedChange = { holding -> doubleSpeedHeld = holding && playback.isPlaying && !sheetOpen },
            onHoldSwipeDown = toggleSpeedLock,
            tapLabel = if (playback.playWhenReady && !playback.ended) "暂停" else "播放",
            onAccessibilityClick = togglePlaybackFromVideo,
            accessibilityActions = listOf(
                (if (cleanScreen) "显示控制栏" else "隐藏控制栏") to { cleanScreen = !cleanScreen },
            ),
            onSeekDrag = seekDrag,
            landscapeGestures = state.playerGestures,
            onLandscapeVerticalDrag = landscapeVerticalDrag,
            onLandscapeEpisodeDrag = landscapeEpisodeDrag,
        ) {
            VerticalPager(state = pager, modifier = Modifier.fillMaxSize().testTag("episode_pager"),
                key = { detail.episodes[it].id }, beyondViewportPageCount = 1,
                userScrollEnabled = active && scrollSyncing == null && !sheetOpen && !seeking &&
                    !landscape && !inPip) { page ->
                val isVideoPage = page == videoPage
                Box(Modifier.fillMaxSize().then(if (isVideoPage) Modifier else Modifier.background(Color.Black))
                    .testTag("episode_page_$page"), Alignment.Center) {
                    if (isVideoPage && activeVideo != null && playback.player != null) {
                        // Keep comments below the top bar and above the footer in both orientations.
                        // Keep these measured limits when the chrome fades out so the lanes stay put.
                        // 离线播放没有弹幕；评论抽屉打开时画面缩小，弹幕带贴着状态栏铺满剩余画面。
                        if (!state.offlinePlayback && state.danmaku.enabled && !inPip) {
                            BoxWithConstraints(Modifier.fillMaxSize()) {
                                val density = LocalDensity.current
                                val top = when {
                                    showComments && !landscape ->
                                        WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding() + 5.dp
                                    else -> with(density) { topChromeHeightPx.toDp() }
                                        .takeIf { it > 0.dp } ?: if (landscape) 74.dp else 88.dp
                                }
                                val bottom = if (showComments) 0.dp else with(density) { bottomChromeHeightPx.toDp() }
                                    .takeIf { it > 0.dp } ?: if (landscape) 124.dp else 160.dp
                                // The renderer rounds its track count, so the last line can extend a
                                // little past the band. Set aside that space before applying coverage.
                                val slack = 18.dp * DanmakuPrefs.fontScale(state.danmaku.font) * 0.8f
                                val available = (maxHeight - top - bottom - slack).coerceAtLeast(0.dp)
                                val bandHeight = available * DanmakuPrefs.coverageFraction(state.danmaku.coverage)
                                if (bandHeight > 0.dp) {
                                    DanmakuOverlay(seriesId = detail.id, episodeId = selectedEpisodeId,
                                        // Duration comes from the low-frequency ui snapshot, not the
                                        // ticking progress state, so the pager page does not recompose per tick.
                                        durationMs = playback.ui.durationMs, player = playback.player, settings = state.danmaku,
                                        bandHeightPx = with(density) { bandHeight.toPx() },
                                        modifier = Modifier.fillMaxWidth().height(bandHeight + slack)
                                            .align(Alignment.TopCenter).offset(y = top).clipToBounds())
                                }
                            }
                        }
                        // Normal portrait swipes belong to the pager. Hold first to scrub the picture.
                        if (!landscape && !showComments && !touchLocked) PlayerInteractionLayer(modifier = Modifier.fillMaxSize().testTag("player_toggle"),
                            enabled = !sheetOpen && !inPip, onTap = { cleanScreen = !cleanScreen },
                            onDoubleTap = { togglePlaybackFromVideo() },
                            onHoldSpeedChange = { holding ->
                                // Holding a paused video must not resume it or change the saved speed.
                                doubleSpeedHeld = holding && playback.isPlaying && !sheetOpen
                            },
                            onHoldSwipeDown = toggleSpeedLock,
                            tapLabel = if (playback.playWhenReady && !playback.ended) "暂停" else "播放",
                            onAccessibilityClick = togglePlaybackFromVideo,
                            accessibilityActions = listOf(
                                (if (cleanScreen) "显示控制栏" else "隐藏控制栏") to { cleanScreen = !cleanScreen },
                            ), onSeekDrag = seekDrag)
                        // Just under a picture wider than tall, as in the official app; landscape is already full screen.
                        // A drag starting on this button must still reach the parent episode pager.
                        if (!landscape && !chromeHidden && state.firstFrameRendered && state.playbackError == null &&
                            !pager.isScrollInProgress && isLandscapeVideo(playback.videoWidth, playback.videoHeight)
                        ) BoxWithConstraints(Modifier.fillMaxSize()) {
                            val top = fullScreenButtonTop(maxWidth.value, maxHeight.value, playback.videoWidth, playback.videoHeight, 14f)
                            FullScreenWatchButton(onClick = { activity?.requestPlayerFullScreen(true) },
                                modifier = Modifier.align(Alignment.TopCenter).padding(top = top.dp))
                        }
                    }
                    when {
                        // The small window shows only the picture, or a small spinner while the next one loads.
                        inPip -> if (isVideoPage && loadingAllowed && (state.preparing || playback.player == null || (playback.isBuffering && playback.playWhenReady)))
                            CircularProgressIndicator(
                                colors = ProgressIndicatorDefaults.loadingViewColors(
                                    foregroundColor = COUITheme.colorScheme.labelOnColor, backgroundColor = Color.Transparent),
                                strokeWidth = 2.dp, size = 24.dp)
                        // While dragging, the incoming page has no decoder yet. Once settled, keep
                        // the previous frame and delay the spinner for fast switches (upstream e2557e7).
                        !isVideoPage -> if (dragging) EpisodePlaceholder(detail.episodes[page].index, detail.title)
                        // 集号只画在黑底上：与滑动中的新页一致，不因 loadingAllowed 的 300ms 延迟先消失再出现。
                        waitingForEpisode -> if (showBlackCover) EpisodePlaceholder(detail.episodes[page].index, detail.title)
                        dragging || seeking -> Unit
                        // Only the picture while it can show; loading with no picture and errors still appear.
                        chromeHidden && !state.preparing && activeVideo != null && playback.player != null && state.playbackError == null -> Unit
                        state.playbackError != null -> Column(Modifier.padding(horizontal = 34.dp), horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(state.playbackError,
                                style = COUITheme.textStyles.bodyM.copy(lineHeight = 23.sp),
                                color = COUITheme.colorScheme.labelOnColor,
                                modifier = Modifier.testTag("media_status")
                            )
                            if (!touchLocked) Button(onClick = model::retryPlayback, modifier = Modifier.testTag("retry_playback"),
                                colors = ButtonDefaults.buttonColorsPrimary(color = COUITheme.colorScheme.primary, contentColor = COUITheme.colorScheme.onPrimary),
                                // 第二十六轮：竖屏用 COUI 默认胶囊（不传圆角，示例 ButtonDemo.kt:516–535 SmallTextButton），
                                // 原 13dp 是方圆角；横屏保持原样。
                                cornerRadius = if (landscape) 13.dp else ButtonDefaults.CornerRadius, minWidth = ButtonDefaults.MinWidthSmall,
                                minHeight = ButtonDefaults.MinHeightSmall) {
                                Text("重新播放",
                                    style = COUITheme.textStyles.bodyM.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                        state.preparing || (activeVideo != null && playback.player == null) || (playback.isBuffering && playback.playWhenReady) -> if (loadingAllowed) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(13.dp)) {
                                CircularProgressIndicator(
                                    colors = ProgressIndicatorDefaults.loadingViewColors(
                                        foregroundColor = COUITheme.colorScheme.labelOnColor, backgroundColor = Color.Transparent),
                                    strokeWidth = 2.dp, size = 32.dp)
                                val loadingText = when {
                                    state.preparing && state.offlinePlayback -> "正在读取下载文件"
                                    state.preparing -> preparationLabel(state.preparationStage)
                                    else -> "正在缓冲"
                                }
                                Text(loadingText,
                                    style = COUITheme.textStyles.bodyXS,
                                    color = COUITheme.colorScheme.labelOnColor.copy(alpha = .85f),
                                    modifier = Modifier.testTag("media_status")
                                )
                                if (active && state.preparing && !touchLocked) PlayerTextButton(onClick = model::closePlayer) {
                                    Text(if (state.playerReturnsToDetail) "返回详情" else "返回",
                                        color = COUITheme.colorScheme.labelOnColor.copy(alpha = .75f))
                                }
                            }
                        }
                        activeVideo != null && playback.player != null && (!playback.playWhenReady || playback.ended) -> {
                            // 第二十三轮：与锁定、亮度、音量同一套半透明黑色圆底（PlayerRoundControlColor）。
                            IconButton(onClick = togglePlayback, modifier = Modifier.size(64.dp).testTag("player_resume")
                                .semantics { contentDescription = if (playback.ended) "重新播放" else "继续播放" },
                                backgroundColor = PlayerRoundControlColor, cornerRadius = 32.dp, minWidth = 64.dp, minHeight = 64.dp) {
                                Icon(COUIIcons.Play, null, tint = COUITheme.colorScheme.labelOnColor, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }

        val dragFrom = dragSeekFrom
        val uiDuration = playback.ui.durationMs
        // 第二十五轮：拖动值只在小作用域里读（lambda 传入），整页播放器不再随每个拖动事件重组。
        if (dragFrom != null && uiDuration > 0) {
            SeekDragBadgeHost({ seekFraction }, dragFrom, uiDuration, Modifier.align(Alignment.Center))
        }
        AnimatedVisibility(
            visible = gestureHud != null && landscape && !touchLocked && !inPip && dragFrom == null,
            modifier = Modifier.align(Alignment.Center),
            enter = fadeIn(tween(120, easing = COUIEaseEasing)),
            exit = fadeOut(tween(180, easing = COUIEaseEasing)),
        ) {
            renderedGestureHud?.let { (kind, level) -> PlayerGestureHud(kind, level) }
        }
        // Holding plays faster with the controls gone; the pill says so until release.
        // 上游 #85：长按中下滑锁定倍速，再次下滑解除；锁定切换后短暂提示。
        AnimatedVisibility(
            (doubleSpeedHeld || lockHint != null) && activeVideo != null && !sheetOpen,
            Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 8.dp),
            enter = fadeIn(PlayerChromeFade), exit = fadeOut(PlayerChromeFade),
        ) {
            Row(Modifier.clip(RoundedCornerShape(50)).background(PlayerPanelColor.copy(alpha = .85f))
                .padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(COUIIcons.Redo, null, Modifier.size(16.dp), tint = COUITheme.colorScheme.labelOnColor)
                val label = when {
                    doubleSpeedHeld && speedLocked -> "已锁定 ${playbackSpeedLabel(holdSpeed)}，下滑解除"
                    doubleSpeedHeld -> "${playbackSpeedLabel(holdSpeed)} 临时加速中 · 下滑锁定"
                    else -> lockHint.orEmpty()
                }
                Text(" $label",
                    style = COUITheme.textStyles.bodyXS.copy(fontWeight = FontWeight.Bold),
                    color = COUITheme.colorScheme.labelOnColor
                )
            }
        }
        // 上游：播放器内的短提示（进入/退出竖屏沉浸、定时关闭等）。
        val noticeText = state.playerNotice
        AnimatedVisibility(
            // 第二十三轮：短提示统一在顶部同一位置（与长按倍速提示同位），同一时间只显示一个——
            // 长按倍速 / 锁定提示优先（Snackbar 也在同一位置，长按时让位）。
            visible = !holdActive && lockHint == null && !inPip && noticeText != null,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 8.dp),
            enter = fadeIn(tween(160, easing = COUIEaseEasing)),
            exit = fadeOut(PlayerChromeFade),
        ) {
            if (noticeText != null) {
                Text(
                    noticeText,
                    style = COUITheme.textStyles.bodyXS.copy(fontWeight = FontWeight.Medium),
                    color = COUITheme.colorScheme.labelOnColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PlayerPanelColor.copy(alpha = .85f))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("player_notice"),
                )
            }
        }

        // The status icons still need contrast on bright frames when portrait playback hides its controls.
        if (!landscape && !inPip && !showComments) {
            AnimatedVisibility(chromeHidden, Modifier.align(Alignment.TopCenter), enter = fadeIn(PlayerChromeFade), exit = fadeOut(PlayerChromeFade)) {
                Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = .6f), .65f to Color.Black.copy(alpha = .38f), 1f to Color.Transparent,
                ))) {
                    Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars.union(WindowInsets.displayCutout)))
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
        if (!touchLocked) AnimatedVisibility(!chromeHidden, Modifier.align(Alignment.TopCenter), enter = fadeIn(PlayerChromeFade), exit = fadeOut(PlayerChromeFade)) {
            PlayerTopBar(episodeIndex = visibleEpisode.index.takeUnless { switching }, episodeCount = detail.episodes.size,
                modifier = Modifier.onSizeChanged { topChromeHeightPx = it.height },
                // Full screen hides the status bar; keeping its height there pushed the title down. A bar swiped in
                // for a moment draws over the top edge instead.
                statusBarInsets = if (landscape) WindowInsets(0, 0, 0, 0) else WindowInsets.statusBarsIgnoringVisibility,
                onBack = onPlayerBack,
                showBack = active,
                onShowEpisodes = { showEpisodes = true },
                // 第二十三轮播放页重构：选集竖屏在底部选集条、横屏在底栏右侧，顶栏不再放。
                showEpisodePicker = false,
                title = detail.title.takeIf { landscape },
                // Only the title's own words respond: they slide the drama's details in from the left.
                onTitle = if (landscape) ({ showInfo = true }) else null,
                // Full screen has no title row above the seek bar, so 收藏 moves up here, as on iOS.
                favorite = anyFavorite,
                onFavorites = if (landscape) ({ if (!favoriteBusy) model.toggleFavorite(card) }) else null,
                onPictureInPicture = if (landscape && pip.supported && activeVideo != null) enterPip else null,
                showSystemStatus = landscape,
                // 上游 PlayerMoreSheet：倍速 / 清晰度 / 定时关闭 / 后台播放 / 弹幕 / 下载 等都收在「更多」里。
                sleepBadge = state.sleepTimer.badgeText.takeIf { landscape },
                onSleepBadge = null,
                backgroundPlayback = false,
                onMore = { openMore(PlayerMoreSubview.MAIN) },
                flatButtons = !landscape)
        }

        // Portrait floating time preview while scrubbing the seek bar (upstream e2557e7).
        if (!landscape && seeking && dragFrom == null && uiDuration > 0) {
            SeekTimePreview({ seekFraction }, { playback.positionMs }, uiDuration, Modifier.align(Alignment.Center))
        }


        // Keep the middle and subtitle area clear. Controls occupy only the lower edge of the frame.
        if (!touchLocked) AnimatedVisibility(!chromeHidden, Modifier.align(Alignment.BottomCenter), enter = fadeIn(PlayerChromeFade), exit = fadeOut(PlayerChromeFade)) {
        Column(Modifier.fillMaxWidth()
            .onSizeChanged { bottomChromeHeightPx = it.height }
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = .62f))))
            // Full screen lines up with the top bar's edges and keeps clear of a camera cutout at either side.
            .then(if (landscape) Modifier.windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 6.dp)
                else Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp))) {
            // 第二十三轮播放页重构（竖屏，效果图 player-redesign/portrait-new.png）：右侧竖排操作栏
            // （收藏 / 评论带数 / 弹幕开关）→ 左下剧名 + 集数行 → 全宽选集条 → 进度条 + 时间 + 倍速胶囊。
            // 清晰度、弹幕设置收进「更多」。操作栏只有三个按钮格子，其余区域不接触摸，上下滑切集照旧落到下面的分页器。
            if (!landscape) {
                PortraitActionRail(
                    favorite = anyFavorite,
                    favoriteEnabled = !favoriteBusy,
                    onFavorite = { playbackHaptics(AppHaptic.Tap); model.toggleFavorite(card) },
                    commentCount = detail.episodes.getOrNull(selected)?.commentCount ?: 0L,
                    commentsEnabled = active && !sheetOpen && !pager.isScrollInProgress && visibleIndex == selected,
                    onComments = if (!state.offlinePlayback) ({ playbackHaptics(AppHaptic.Tap); showComments = true }) else null,
                    danmakuEnabled = state.danmaku.enabled,
                    onDanmaku = if (!state.offlinePlayback) ({ model.setDanmakuEnabled(!state.danmaku.enabled) }) else null,
                    modifier = Modifier.align(Alignment.End).padding(bottom = 4.dp),
                )
                // The title opens the drama's detail page, which the player covers; back there returns to this
                // episode. Only the words and the chevron respond.
                Row(Modifier.padding(end = 56.dp).heightIn(min = 36.dp).testTag("player_drama_title")
                    .clickable(onClickLabel = "打开短剧详情") { model.showDetailFromPlayer() },
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(detail.title, style = COUITheme.textStyles.headlineXS, modifier = Modifier.weight(1f, fill = false),
                        color = COUITheme.colorScheme.labelOnColor, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold)
                    Icon(COUIIcons.ChevronForward, null, tint = COUITheme.colorScheme.labelOnColor.copy(alpha = PlayerSecondaryAlpha),
                        modifier = Modifier.size(20.dp))
                }
                PlayerEpisodeInfoLine(
                    episodeIndex = visibleEpisode.index.takeUnless { switching },
                    episodeCount = detail.episodes.size,
                    sleepBadge = state.sleepTimer.badgeText,
                    backgroundPlayback = state.backgroundPlayback,
                    style = COUITheme.textStyles.bodyS,
                )
                Spacer(Modifier.height(12.dp))
                PortraitEpisodeStrip(
                    episodeCount = detail.episodes.size,
                    episodeIndex = visibleEpisode.index,
                    onClick = { showEpisodes = true },
                )
            }
            PlayerTransportControls(
                playback = playback,
                landscape = landscape,
                compactControls = compactControls,
                seekFractionProvider = { seekFraction },
                onSeekingChange = { seeking = it },
                onSeekFractionChange = { seekFraction = it },
                activeVideo = activeVideo,
                model = model,
                playbackError = state.playbackError,
                playbackSpeed = state.effectivePlaybackSpeed,
                danmakuEnabled = state.danmaku.enabled,
                offline = state.offlinePlayback,
                togglePlayback = togglePlayback,
                nextEnabled = selected + 1 < detail.episodes.size,
                onNextEpisode = { model.playEpisode(selected + 1) },
                qualityButton = qualityButton,
                onSpeedClick = { showSpeed = !showSpeed; if (showSpeed) showQuality = false },
                onSpeedAnchor = { speedAnchor = it },
                onComments = if (landscape && !state.offlinePlayback) ({ showComments = true }) else null,
                onShowEpisodes = { showEpisodes = true },
            )
        }
        }

        PlaybackOptionPicker(active && showSpeed && !chromeHidden, state.effectivePlaybackSpeed, PlaybackSpeeds.asReversed(),
            speedAnchor, playerOrigin, tag = "player_speed", label = ::playbackSpeedLabel,
            onSelect = { model.setPlaybackSpeed(it); showSpeed = false }, onDismiss = { showSpeed = false })
        run {
            PlaybackOptionPicker(active && showQuality && !chromeHidden, state.playbackQuality, PlaybackQualities,
                qualityAnchor, playerOrigin, tag = "player_quality", label = ::playbackQualityLabel,
                onSelect = { quality ->
                    applyQualitySelection(quality)
                    showQuality = false
                }, onDismiss = { showQuality = false })
        }

        PlayerSidePanel(visible = landscape && showEpisodes, onDismiss = { showEpisodes = false }, tag = "player_episode_panel") {
            EpisodeChooser(detail, selected, Modifier.weight(1f), downloadedEpisodeIds = downloadedEpisodeIds) { index ->
                showEpisodes = false
                model.playEpisode(index)
            }
        }
        PlayerSidePanel(visible = landscape && showInfo, onDismiss = { showInfo = false }, tag = "player_info_panel", fromStart = true) {
            DramaInfo(detail, selected, Modifier.weight(1f), onEpisodes = { showInfo = false; showEpisodes = true })
        }
        // 弹幕设置：右侧面板不压暗画面，改参数时还能看清弹幕本身的变化。
        PlayerSidePanel(visible = landscape && showDanmaku, onDismiss = { showDanmaku = false },
            tag = "player_danmaku_side", dim = false) {
            DanmakuSettingsPanel(state.danmaku, model::setDanmaku)
        }
        PlayerSidePanel(visible = landscape && showMore, onDismiss = dismissMore, tag = "player_more_side") {
            PlayerMoreContent(
                state = state,
                holdSpeed = holdSpeed,
                pipSupported = pip.supported && activeVideo != null,
                portraitImmersive = false,
                isPortrait = false,
                subview = moreSubview,
                onSubviewChange = { moreSubview = it },
                onSelectQuality = applyQualitySelection,
                onSelectSpeed = model::setPlaybackSpeed,
                onToggleBackgroundPlayback = { model.setBackgroundPlayback(!state.backgroundPlayback) },
                onToggleAutoPlayNext = { model.setAutoPlayNext(!state.autoPlayNext) },
                onEnterPiP = enterPip,
                onCleanScreen = { cleanScreen = true },
                onSleepTimerOff = { model.setSleepTimerOff() },
                onSleepTimerEndOfEpisode = { model.setSleepTimerEndOfEpisode() },
                onSleepTimerPreset = { model.setSleepTimerPresetMinutes(it) },
                onSleepTimerCustomDuration = { h, m -> model.setSleepTimerCustomDuration(h, m) },
                onSleepTimerCustomClock = { h, m -> model.setSleepTimerCustomClock(h, m) },
                onSleepTimerFinishEpisodeChange = { model.setSleepTimerFinishCurrentEpisode(it) },
                onChangeDanmaku = model::setDanmaku,
                downloadedCount = downloadedEpisodeIds.size,
                onOpenDownload = { showDownloadPicker = true },
                onDismiss = dismissMore,
            )
        }

        if (active && landscape && !inPip && touchLocked && !sheetOpen) {
            LockedPlayerOverlay(controlsTimeout, onUnlock = {
                lockRequested = false
                cleanScreen = false
            })
        }
        if (active && landscape && !inPip && !touchLocked) {
            AnimatedVisibility(
                visible = !chromeHidden && !seeking && !sheetOpen,
                modifier = Modifier.align(Alignment.CenterStart),
                enter = fadeIn(PlayerChromeFade) + scaleIn(tween(180, easing = COUIMoveEaseEasing), initialScale = 0.88f),
                exit = fadeOut(tween(140, easing = COUIEaseEasing)) + scaleOut(tween(140, easing = COUIMoveEaseEasing), targetScale = 0.88f),
            ) {
                PlayerLockButton(locked = false, modifier = Modifier, onClick = { lockRequested = true })
            }
        }
        // 上游 e2557e7：横屏右侧亮度 / 音量按钮，可点开滑杆或按住上下拖。
        if (active && landscape) {
            if (levelControlsVisible && levelControl != null) {
                Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { levelControl = null } })
            }
            AnimatedVisibility(
                visible = levelControlsVisible,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn(PlayerChromeFade),
                exit = fadeOut(PlayerChromeFade),
            ) {
                PlayerLevelControls(
                    openControl = levelControl,
                    level = controlLevel,
                    holdingControl = holdingLevelControl,
                    onToggle = { control ->
                        holdingLevelControl = null
                        if (levelControl == control) {
                            levelControl = null
                        } else {
                            controlLevel = when (control) {
                                PlayerLevelControl.BRIGHTNESS -> brightnessController.readLevel()
                                PlayerLevelControl.VOLUME -> volumeController.readLevel()
                            }
                            levelControl = control
                        }
                    },
                    onHoldStart = { control ->
                        val initial = when (control) {
                            PlayerLevelControl.BRIGHTNESS -> brightnessController.readLevel()
                            PlayerLevelControl.VOLUME -> volumeController.readLevel()
                        }
                        controlLevel = initial
                        levelControl = control
                        holdingLevelControl = control
                        initial
                    },
                    onLevelChange = { control, level ->
                        controlLevel = when (control) {
                            PlayerLevelControl.BRIGHTNESS -> brightnessController.applyLevel(level)
                            PlayerLevelControl.VOLUME -> volumeController.applyLevel(level)
                        }
                    },
                    onHoldEnd = { control, didDrag, wasOpenAtDown ->
                        if (holdingLevelControl == control) holdingLevelControl = null
                        if (didDrag) {
                            if (levelControl == control) levelControl = null
                        } else if (wasOpenAtDown && levelControl == control) {
                            levelControl = null
                        }
                    },
                    onPressingChange = { pressed ->
                        levelPressCount = (levelPressCount + if (pressed) 1 else -1).coerceAtLeast(0)
                    },
                )
            }
        }
        if (active && !inPip && !holdActive && lockHint == null) SnackbarHost(playerSnackbar, Modifier.align(Alignment.TopCenter).fillMaxWidth()
            .statusBarsPadding().padding(top = 8.dp).testTag("player_snackbar"))
    }

    // Portrait keeps bottom sheets; full screen uses the side panels above.
    // 播放器不在任何 COUI Scaffold 之内，OverlayBottomSheet 找不到弹窗宿主、不会显示；
    // 按技能的 Overlay/Window 规则用 WindowBottomSheet（自带窗口，与原来 ModalBottomSheet
    // 的窗口行为一致，包括会透出系统栏）。播放器也没有录进背景层的祖先，模糊接线退回
    // 不透明底色 PlayerPanelColor；Window 变体本来就不能用页面背景层模糊。
    WindowBottomSheet(show = active && showEpisodes && !landscape, onDismissRequest = { showEpisodes = false },
        showDragHandle = true) {
        CompositionLocalProvider(LocalContentColor provides COUITheme.colorScheme.labelOnColor) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).navigationBarsPadding()) {
                EpisodeChooser(detail, selected, maxGridHeight = (LocalConfiguration.current.screenHeightDp * .52f).dp,
                    downloadedEpisodeIds = downloadedEpisodeIds) { index ->
                    showEpisodes = false
                    model.playEpisode(index)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // 原来 scrimColor = Transparent：弹幕设置时画面不压暗。WindowBottomSheet 用 enableWindowDim = false 对应。
    WindowBottomSheet(show = active && showDanmaku && !landscape, onDismissRequest = { showDanmaku = false },
        enableWindowDim = false, showDragHandle = true) {
        CompositionLocalProvider(LocalContentColor provides COUITheme.colorScheme.labelOnColor) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).navigationBarsPadding()) {
                DanmakuSettingsPanel(state.danmaku, model::setDanmaku)
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // 「更多」面板（上游 PlayerMoreSheet 的内容，外壳用 COUI WindowBottomSheet；调弹幕时不压暗画面）。
    WindowBottomSheet(show = active && showMore && !landscape, onDismissRequest = dismissMore,
        enableWindowDim = moreSubview != PlayerMoreSubview.DANMAKU, showDragHandle = true) {
        CompositionLocalProvider(LocalContentColor provides COUITheme.colorScheme.labelOnColor) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).navigationBarsPadding()) {
                PlayerMoreContent(
                    state = state,
                    holdSpeed = holdSpeed,
                    pipSupported = pip.supported && activeVideo != null,
                    portraitImmersive = portraitImmersive,
                    isPortrait = true,
                    subview = moreSubview,
                    onSubviewChange = { moreSubview = it },
                    onSelectQuality = applyQualitySelection,
                    onSelectSpeed = model::setPlaybackSpeed,
                    onToggleBackgroundPlayback = { model.setBackgroundPlayback(!state.backgroundPlayback) },
                    onToggleAutoPlayNext = { model.setAutoPlayNext(!state.autoPlayNext) },
                    onEnterPiP = enterPip,
                    onCleanScreen = togglePortraitImmersive,
                    onSleepTimerOff = { model.setSleepTimerOff() },
                    onSleepTimerEndOfEpisode = { model.setSleepTimerEndOfEpisode() },
                    onSleepTimerPreset = { model.setSleepTimerPresetMinutes(it) },
                    onSleepTimerCustomDuration = { h, m -> model.setSleepTimerCustomDuration(h, m) },
                    onSleepTimerCustomClock = { h, m -> model.setSleepTimerCustomClock(h, m) },
                    onSleepTimerFinishEpisodeChange = { model.setSleepTimerFinishCurrentEpisode(it) },
                    onChangeDanmaku = model::setDanmaku,
                    downloadedCount = downloadedEpisodeIds.size,
                    onOpenDownload = { showDownloadPicker = true },
                    onDismiss = dismissMore,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDownloadPicker && active) {
        // 缓存结果提示显示在播放器自己的 COUI Snackbar 宿主里（主页宿主此时被播放器盖住）。
        val playerNotice: (String) -> Unit = remember(playerSnackbar) {
            { msg -> noticeScope.launch { playerSnackbar.showSnackbar(msg) } }
        }
        CompositionLocalProvider(LocalAppNotice provides playerNotice) {
            DownloadEpisodePicker(
                detail = detail,
                quality = state.playbackQuality,
                manager = model.downloadManager,
                currentEpisodeIndex = selected,
                onOpenManager = {
                    showDownloadPicker = false
                    model.closePlayer()
                    model.openDownloadManager()
                },
                onDismiss = { showDownloadPicker = false },
            )
        }
    }
}

@Composable
private fun SyncEpisodeBackgroundPlayback(
    model: HongguoViewModel,
    active: Boolean,
    playback: VideoPlaybackUi,
    holdingForSwipe: Boolean,
    onTogglePlayback: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestPlayback by rememberUpdatedState(playback)
    val latestHoldingForSwipe by rememberUpdatedState(holdingForSwipe)
    val latestTogglePlayback by rememberUpdatedState(onTogglePlayback)
    val playbackEvents = remember { MutableStateFlow(0L) }

    DisposableEffect(active, model) {
        if (!active) return@DisposableEffect onDispose {}
        BackgroundPlaybackBridge.attach(object : BackgroundPlaybackBridge.Listener {
            override fun onTogglePlay() {
                if (model.state.value.preparing) model.cancelPreparation() else latestTogglePlayback()
            }
            override fun onNextEpisode() = model.nextEpisode()
            override fun onPreviousEpisode() = model.previousEpisode()
            override fun onStopBackground() {
                if (model.state.value.preparing) model.cancelPreparation()
                latestPlayback.player?.pause()
                BackgroundPlaybackService.stop()
            }
        })
        onDispose {
            BackgroundPlaybackBridge.attach(null)
            BackgroundPlaybackService.stop()
        }
    }

    DisposableEffect(active, playback.player) {
        val player = playback.player
        if (!active || player == null) return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) { playbackEvents.update { it + 1L } }
        }
        player.addListener(listener)
        playbackEvents.update { it + 1L }
        onDispose {
            player.removeListener(listener)
            playbackEvents.update { it + 1L }
        }
    }

    LaunchedEffect(active, model, lifecycle, context) {
        if (!active) return@LaunchedEffect
        var notifiedSeriesId: String? = null
        var sleepTimerPauseToken = model.state.value.sleepTimerPauseToken
        var stoppingForTimer = false
        // The player and ViewModel keep updating after ON_STOP, when the screen's state collection is suspended.
        combine(model.state, playbackEvents, lifecycle.currentStateFlow) { _, _, _ -> Unit }.collect {
            val current = model.state.value
            val detail = current.detail
            val episode = detail?.episodes?.getOrNull(current.episodePosition)
            val player = latestPlayback.player
            if (current.sleepTimerPauseToken != sleepTimerPauseToken) {
                sleepTimerPauseToken = current.sleepTimerPauseToken
                stoppingForTimer = true
            }
            if (stoppingForTimer || !current.backgroundPlayback || !current.playerOpen || detail == null ||
                episode == null || current.playbackError != null) {
                notifiedSeriesId = null
                BackgroundPlaybackService.stop()
                if (player?.playWhenReady != true) stoppingForTimer = false
                return@collect
            }

            val foreground = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            val requestId = current.video?.requestId
            val currentMedia = requestId != null && latestPlayback.matchesRequest(requestId)
            val requestedPlaying = player?.playWhenReady == true ||
                (foreground && latestHoldingForSwipe && latestPlayback.playWhenReady)
            val playing = currentMedia && requestedPlaying && player != null && player.playerError == null &&
                (player.playbackState == Player.STATE_READY || player.playbackState == Player.STATE_BUFFERING)
            val pausedInBackground = !foreground && currentMedia && !requestedPlaying &&
                notifiedSeriesId == detail.id && player?.playbackState == Player.STATE_READY
            if (playing || pausedInBackground) {
                notifiedSeriesId = detail.id
                val sleepLabel = current.sleepTimer.badgeText?.let { " · 定时 $it" }.orEmpty()
                BackgroundPlaybackService.sync(
                    context = context,
                    title = detail.title,
                    subtitle = "第 ${episode.index} 集 / 共 ${detail.episodes.size} 集$sleepLabel",
                    playing = playing,
                    hasPrev = current.episodePosition > 0,
                    hasNext = current.episodePosition < detail.episodes.lastIndex,
                    canStart = foreground,
                )
            } else {
                // Keep the existing notification through the media handoff and change it when the next source is attached.
                val awaitingMedia = current.resumePlayWhenReady && (current.preparing || (requestId != null && !currentMedia))
                if (notifiedSeriesId != detail.id || !awaitingMedia) {
                    notifiedSeriesId = null
                    BackgroundPlaybackService.stop()
                }
            }
        }
    }
}

@Composable
private fun EpisodePlayerLayout(
    commentsVisible: Boolean,
    transparentVideoStage: Boolean,
    onDismissComments: () -> Unit,
    modifier: Modifier,
    drawer: @Composable (Modifier) -> Unit,
    playback: @Composable BoxScope.(resizingForComments: Boolean) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().then(if (transparentVideoStage) Modifier else Modifier.background(Color.Black)).imePadding()
        .semantics { testTagsAsResourceId = true }) {
        val drawerHeight = episodeCommentsDrawerHeight(maxHeight)
        val commentsTransition = updateTransition(commentsVisible, label = "episode_comments")
        val resizingForComments = commentsVisible || commentsTransition.currentState || commentsTransition.isRunning
        Column(Modifier.fillMaxSize()) {
            // Resize the same video surface while the drawer opens and closes.
            Box(Modifier.weight(1f).fillMaxWidth().then(modifier)) {
                playback(resizingForComments)
                if (resizingForComments) {
                    Box(Modifier.matchParentSize().testTag("player_comment_video")
                        .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onDismissComments)
                        .semantics { contentDescription = "关闭评论" })
                }
            }
            commentsTransition.AnimatedVisibility(
                visible = { it },
                enter = expandVertically(expandFrom = Alignment.Top, animationSpec = tween(260, easing = COUIMoveEaseEasing)),
                exit = shrinkVertically(shrinkTowards = Alignment.Top, animationSpec = tween(220, easing = COUIMoveEaseEasing)),
            ) {
                Column(Modifier.fillMaxWidth().height(drawerHeight)) {
                    drawer(Modifier.weight(1f).fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars).only(WindowInsetsSides.Horizontal)))
                    Spacer(Modifier.fillMaxWidth().background(EpisodeCommentsFooterColor)
                        .windowInsetsBottomHeight(WindowInsets.navigationBars))
                }
            }
        }
    }
}

/** Full screen 剧集详情: cover, title, episode count and the story, with a way on to 选集. */
@Composable
private fun DramaInfo(detail: DramaDetail, selected: Int, modifier: Modifier = Modifier, onEpisodes: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Cover(detail.cover, Modifier.width(84.dp).aspectRatio(DramaPosterRatio))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(detail.title,
                style = COUITheme.textStyles.headlineM.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
                modifier = Modifier.testTag("player_info_title"),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Text("共 ${detail.episodes.size} 集 · 正在看第 ${detail.episodes[selected].index} 集",
                style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.labelOnColor.copy(alpha = .62f)
            )
        }
    }
    Spacer(Modifier.height(18.dp))
    Column(modifier.fillMaxWidth().couiVerticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("故事简介", style = COUITheme.textStyles.headlineXS.copy(fontWeight = FontWeight.SemiBold))
        Text(detail.summary.ifBlank { "暂无简介" },
            style = COUITheme.textStyles.bodyM.copy(lineHeight = 23.sp),
            modifier = Modifier.testTag("player_info_summary"),
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .72f)
        )
    }
    PlayerTextButton(onClick = onEpisodes, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("player_info_episodes")) {
        Text("选集 · 全 ${detail.episodes.size} 集",
            style = COUITheme.textStyles.bodyM,
            color = COUITheme.colorScheme.labelOnColor
        )
        Icon(COUIIcons.ChevronForward, null, tint = COUITheme.colorScheme.labelOnColor.copy(alpha = .8f), modifier = Modifier.size(20.dp))
    }
}

private const val PlayerEpisodeRangeSize = 30

/** Jump within the continuous grid without changing the playing episode. */
@Composable
private fun PlayerEpisodeRanges(episodes: List<Episode>, selected: Int, grid: LazyGridState) {
    val scope = rememberCoroutineScope()
    val tabs = rememberLazyListState(initialFirstVisibleItemIndex = selected / PlayerEpisodeRangeSize)
    var target by remember(grid) { mutableIntStateOf(selected) }
    val activeRange by remember(grid, episodes.size) {
        derivedStateOf {
            val first = grid.firstVisibleItemIndex
            // A short final range cannot always scroll to the top. Keep an explicit jump highlighted there.
            val anchor = when {
                grid.canScrollForward -> first
                target >= first -> target
                else -> episodes.lastIndex
            }
            anchor / PlayerEpisodeRangeSize
        }
    }
    LaunchedEffect(activeRange) {
        val layout = tabs.layoutInfo
        if (layout.visibleItemsInfo.none {
                it.index == activeRange && it.offset >= layout.viewportStartOffset && it.offset + it.size <= layout.viewportEndOffset
            }) tabs.scrollToItem(activeRange)
    }
    LazyRow(Modifier.fillMaxWidth().testTag("player_episode_ranges"), state = tabs,
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(episodes.lastIndex / PlayerEpisodeRangeSize + 1) { range ->
            val start = range * PlayerEpisodeRangeSize
            val end = minOf(start + PlayerEpisodeRangeSize - 1, episodes.lastIndex)
            val active = range == activeRange
            Box(
                Modifier.testTag("player_episode_range_$range")
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) COUITheme.colorScheme.primary else Color.Transparent)
                    .quietSelectable(active) {
                        target = start
                        scope.launch { grid.scrollToItem(start) }
                    }
                    .heightIn(min = 36.dp).padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("${episodes[start].index}-${episodes[end].index}",
                    style = COUITheme.textStyles.bodyS.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                    color = COUITheme.colorScheme.labelOnColor.copy(alpha = if (active) 1f else .75f), maxLines = 1)
            }
        }
    }
}

/**
 * 原 Material TextButton 的位置：无底色的紧凑文字 / 图文按钮。COUI TextButton 只有纯文字签名，
 * 带图标的沿用 COUI Button（RowScope 内容）；透明底色 + labelOnColor 内容色（视频面常暗）+
 * 0 最小尺寸 + 8dp/4dp 内边距，贴近原来 TextButton 的尺寸（COUI Button 默认最小 132×44dp
 * 会把播放器里的小按钮撑大）。
 */
@Composable
private fun PlayerTextButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                             content: @Composable RowScope.() -> Unit) {
    Button(onClick = onClick, modifier = modifier, enabled = enabled,
        colors = ButtonDefaults.buttonColors(color = Color.Transparent, contentColor = COUITheme.colorScheme.labelOnColor),
        minWidth = 48.dp, minHeight = 48.dp,
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        content = content)
}

/**
 * The episode grid, current episode highlighted and scrolled into view. The grid stops at [maxGridHeight], or without
 * one fills whatever height [modifier] gives the chooser.
 */
@Composable
internal fun EpisodeChooser(detail: DramaDetail, selected: Int, modifier: Modifier = Modifier, maxGridHeight: Dp? = null,
                           downloadedEpisodeIds: Set<String> = emptySet(),
                           onChoose: (Int) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text(detail.title,
            style = COUITheme.textStyles.headlineM.copy(fontWeight = FontWeight.Bold),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        val cachedNote = if (downloadedEpisodeIds.isNotEmpty()) " · 已缓存 ${downloadedEpisodeIds.size} 集" else ""
        Text("共 ${detail.episodes.size} 集 · 当前第 ${detail.episodes[selected].index} 集$cachedNote",
            style = COUITheme.textStyles.bodyXS,
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .65f)
        )
        val grid = key(detail.id, selected) { rememberLazyGridState(initialFirstVisibleItemIndex = (selected / 5) * 5) }
        // 上游：超过 30 集时顶部加「1-30 / 31-60 …」分段，点按只滚动网格、不切集。
        if (detail.episodes.size > PlayerEpisodeRangeSize) PlayerEpisodeRanges(detail.episodes, selected, grid)
        CouiLazyVerticalGrid(columns = GridCells.Fixed(5), state = grid,
            modifier = (if (maxGridHeight != null) Modifier.heightIn(max = maxGridHeight) else Modifier.weight(1f, fill = false))
                .fillMaxWidth().testTag("player_episode_list"),
            horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            itemsIndexed(detail.episodes, key = { _, episode -> episode.id }) { index, episode ->
                val isCached = episode.id in downloadedEpisodeIds
                val playing = index == selected
                Surface(onClick = { onChoose(index) },
                    color = if (playing) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelOnColor.copy(alpha = .08f), shape = CircleShape,
                    modifier = Modifier.height(44.dp).testTag("player_episode_$index")
                        .semantics {
                            this.selected = playing
                            if (isCached) stateDescription = "已缓存"
                        }) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("${episode.index}",
                            style = COUITheme.textStyles.bodyM,
                            color = COUITheme.colorScheme.labelOnColor
                        )
                        // 已下载的集：右上角一个小圆点（上游同款语义，颜色走 COUI）。
                        if (isCached) Box(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 10.dp).size(6.dp)
                            .clip(CircleShape).background(if (playing) COUITheme.colorScheme.labelOnColor else COUITheme.colorScheme.primary))
                    }
                }
            }
        }
    }
}

/** Stable safe area: transient system bars must never move these controls into the status bar. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PlayerTopBar(
    episodeIndex: Int?,
    episodeCount: Int,
    onBack: () -> Unit,
    onShowEpisodes: () -> Unit,
    modifier: Modifier = Modifier,
    statusBarInsets: WindowInsets = WindowInsets.statusBarsIgnoringVisibility,
    cutoutInsets: WindowInsets = WindowInsets.displayCutout,
    /** Shown in full screen, where the drama title is otherwise out of sight. */
    title: String? = null,
    /** 小窗播放; null where the device has no picture-in-picture. */
    onPictureInPicture: (() -> Unit)? = null,
    /** Whether the drama is in either favorites list; drives the star shown with [onFavorites]. */
    favorite: Boolean = false,
    /** 收藏选项; only full screen passes it, portrait keeps 收藏 beside the title above the seek bar. */
    onFavorites: (() -> Unit)? = null,
    /** Opens the drama's detail page from [title]; only the title's words and chevron respond. */
    onTitle: (() -> Unit)? = null,
    /** Shows live system clock and battery in landscape full screen while the system status bar is hidden. */
    showSystemStatus: Boolean = false,
    showBack: Boolean = true,
    /** Opens the More settings panel (upstream PlayerMoreSheet). */
    onMore: (() -> Unit)? = null,
    /** 定时关闭剩余时间；null 时不显示徽标。 */
    sleepBadge: String? = null,
    onSleepBadge: (() -> Unit)? = null,
    /** 后台播放开启时在集数旁显示一个小标记。 */
    backgroundPlayback: Boolean = false,
    /** 顶栏的「选集」按钮；第二十三轮起播放页传 false（竖屏选集条 / 横屏底栏「选集」）。 */
    showEpisodePicker: Boolean = true,
    /** 第二十六轮：竖屏顶栏图标按钮扁平叠在视频上（material = false）；横屏保持原样。 */
    flatButtons: Boolean = false,
) {
    val safeInsets = statusBarInsets.union(cutoutInsets).only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    // 第二十三轮播放页重构：顶部渐变减轻到 .42→0（只为状态栏和返回键可读）。竖屏只留返回 + 更多；
    // 横屏左上剧名 + 集数行，右上时间电量 → 收藏 / 小窗 / 更多（效果图 player-redesign/landscape-new.png）。
    Column(modifier.fillMaxWidth().testTag("player_top_bar")
        .background(Brush.verticalGradient(0f to Color.Black.copy(alpha = .42f), 1f to Color.Transparent))
        .windowInsetsPadding(safeInsets).padding(start = 8.dp, end = 12.dp, top = 2.dp, bottom = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CouiBackButton(
                onClick = onBack,
                modifier = Modifier.testTag("player_back"),
                tint = COUITheme.colorScheme.labelOnColor,
                description = if (title != null) "退出全屏" else "返回详情",
                visible = showBack,
                // Immersive video chrome, not a top bar: the bare arrow over the
                // gradient scrim is the documented player divergence — no
                // material panel, no drag-follow over playing video.
                material = false,
            )
            Column(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                if (title != null) {
                    Row(Modifier.heightIn(min = 30.dp).testTag("player_top_title")
                        .then(if (onTitle != null) Modifier.clickable(onClickLabel = "打开短剧详情", onClick = onTitle) else Modifier),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text(title, style = COUITheme.textStyles.headlineXS, modifier = Modifier.weight(1f, fill = false),
                            color = COUITheme.colorScheme.labelOnColor, fontWeight = FontWeight.SemiBold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (onTitle != null) Icon(COUIIcons.ChevronForward, null,
                            tint = COUITheme.colorScheme.labelOnColor.copy(alpha = PlayerSecondaryAlpha), modifier = Modifier.size(18.dp))
                    }
                    PlayerEpisodeInfoLine(episodeIndex, episodeCount, sleepBadge, backgroundPlayback, COUITheme.textStyles.bodyXS)
                } else if (showEpisodePicker) {
                    // 旧用法（测试夹具）：竖屏顶栏仍显示集数。
                    PlayerEpisodeInfoLine(episodeIndex, episodeCount, sleepBadge, backgroundPlayback, COUITheme.textStyles.bodyM)
                }
            }
            if (showSystemStatus) {
                PlayerSystemStatusIndicator()
                Spacer(Modifier.width(12.dp))
            }
            val topBarHaptics = rememberAppHaptics()
            if (onFavorites != null) IconButton(onClick = { topBarHaptics(AppHaptic.Tap); onFavorites() },
                modifier = Modifier.testTag("player_favorite_options").semantics { contentDescription = if (favorite) "取消收藏" else "收藏" }) {
                AnimatedIconSwap(favorite) { fav ->
                    Icon(if (fav) COUIIcons.FavoritesFill else COUIIcons.Favorites, null,
                        tint = if (fav) COUITheme.colorScheme.primary else COUITheme.colorScheme.labelOnColor, modifier = Modifier.size(PlayerIconSize))
                }
            }
            if (onPictureInPicture != null) IconButton(onClick = onPictureInPicture,
                modifier = Modifier.testTag("player_pip").semantics { contentDescription = "小窗播放" }) {
                Icon(COUIIcons.Sidebar, null, tint = COUITheme.colorScheme.labelOnColor, modifier = Modifier.size(PlayerIconSize))
            }
            if (showEpisodePicker) Box(Modifier.testTag("player_chapters")) {
                PlayerTextButton(onClick = onShowEpisodes, modifier = Modifier.testTag("player_episode_picker")) {
                    Text("选集", style = COUITheme.textStyles.bodyM.copy(fontWeight = FontWeight.Medium),
                        color = COUITheme.colorScheme.labelOnColor)
                }
            }
            if (onMore != null) IconButton(
                onClick = onMore,
                material = if (flatButtons) false else LocalCOUIMaterialEffectEnabled.current,
                modifier = Modifier.testTag("player_more").semantics { contentDescription = "更多设置" },
            ) {
                Icon(COUIIcons.More, null, tint = COUITheme.colorScheme.labelOnColor, modifier = Modifier.size(PlayerIconSize))
            }
        }
    }
}

/**
 * 集数行：「第 N 集 · 共 M 集」，定时关闭开着时接「⏱ 剩余」，后台播放开着时接音符。只显示状态，
 * 设置入口都在「更多」（一个功能只一个快捷入口）。切集过程中（上游 e2557e7）不显示旧集数。
 */
@Composable
private fun PlayerEpisodeInfoLine(
    episodeIndex: Int?,
    episodeCount: Int,
    sleepBadge: String?,
    backgroundPlayback: Boolean,
    style: TextStyle,
) {
    val tint = COUITheme.colorScheme.labelOnColor.copy(alpha = PlayerSecondaryAlpha)
    Row(Modifier.testTag("player_episode_label"), verticalAlignment = Alignment.CenterVertically) {
        if (episodeIndex != null) Text("第 $episodeIndex 集 · 共 $episodeCount 集", style = style, color = tint,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (sleepBadge != null) Row(Modifier.padding(start = 10.dp).testTag("player_sleep_badge"),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(COUIIcons.Timer, "定时关闭", tint = tint, modifier = Modifier.size(PlayerInlineIconSize))
            Text(" $sleepBadge", style = style, color = tint, maxLines = 1)
        }
        if (backgroundPlayback) Icon(COUIIcons.Music, "后台播放已开启",
            tint = tint, modifier = Modifier.padding(start = 10.dp).size(PlayerInlineIconSize).testTag("player_background_badge"))
    }
}

/**
 * 竖屏右侧竖排操作栏：收藏 / 评论（下方评论数）/ 弹幕开关。28dp COUI 图标 + 12sp 说明；蓝色只表示状态
 * （已收藏、弹幕开）。每格是一个 COUI IconButton 加说明文字，只接点击；格子之外不接触摸，
 * 上下滑切集落到下面的分页器（需真机确认右缘上滑仍顺）。
 */
@Composable
private fun PortraitActionRail(
    favorite: Boolean,
    favoriteEnabled: Boolean,
    onFavorite: () -> Unit,
    commentCount: Long,
    commentsEnabled: Boolean,
    onComments: (() -> Unit)?,
    danmakuEnabled: Boolean,
    onDanmaku: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val onColor = COUITheme.colorScheme.labelOnColor
    val primary = COUITheme.colorScheme.primary
    Column(modifier.width(56.dp).testTag("player_action_rail"), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        RailItem(label = if (favorite) "已收藏" else "收藏", tag = "player_favorite_options", enabled = favoriteEnabled,
            description = if (favorite) "取消收藏" else "收藏", onClick = onFavorite) {
            AnimatedIconSwap(favorite) { fav ->
                Icon(if (fav) COUIIcons.FavoritesFill else COUIIcons.Favorites, null,
                    tint = if (fav) primary else onColor, modifier = Modifier.size(PlayerRailIconSize))
            }
        }
        if (onComments != null) RailItem(label = formatRailCount(commentCount, "评论"), tag = "player_episode_comments",
            enabled = commentsEnabled, description = "本集评论，${formatRailCount(commentCount, "暂无评论")}", onClick = onComments) {
            Icon(COUIIcons.Reply, null, tint = onColor, modifier = Modifier.size(PlayerRailIconSize))
        }
        if (onDanmaku != null) RailItem(label = "弹幕", tag = "player_danmaku", enabled = true,
            description = if (danmakuEnabled) "关闭弹幕" else "开启弹幕", onClick = onDanmaku, labelColor = if (danmakuEnabled) primary else onColor) {
            Icon(COUIIcons.Messages, null, tint = if (danmakuEnabled) primary else onColor, modifier = Modifier.size(PlayerRailIconSize))
        }
    }
}

@Composable
private fun RailItem(
    label: String,
    tag: String,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit,
    labelColor: Color = COUITheme.colorScheme.labelOnColor,
    icon: @Composable () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // 第二十六轮：叠在视频上的扁平图标按钮（COUI IconButton material = false，示例 SearchBarDemo.kt:233–241）。
        // 原先默认 material 面板在视频上没有背景可模糊，退成深色方圆块；48dp 正方 + 24dp 圆角 = 圆形触摸区，只有按压反馈。
        IconButton(onClick = onClick, enabled = enabled, material = false,
            minWidth = 48.dp, minHeight = 48.dp, cornerRadius = 24.dp,
            modifier = Modifier.testTag(tag).semantics { contentDescription = description }) { icon() }
        Text(label, style = COUITheme.textStyles.bodyXS, color = labelColor, maxLines = 1,
            modifier = Modifier.clearAndSetSemantics { })
    }
}

/** 竖屏全宽选集条：「≡ 选集 · 全 N 集 …… 第 n 集 >」，点开现有选集弹层。半透明填充，与倍速胶囊同一种按钮样式。 */
@Composable
private fun PortraitEpisodeStrip(episodeCount: Int, episodeIndex: Int, onClick: () -> Unit) {
    val onColor = COUITheme.colorScheme.labelOnColor
    Box(Modifier.fillMaxWidth().testTag("player_chapters")) {
        Button(onClick = onClick,
            modifier = Modifier.fillMaxWidth().testTag("player_episode_picker").semantics { contentDescription = "选集，当前第 $episodeIndex 集" },
            // 第二十六轮：COUI 叠在图片 / 视频上的透明按钮（buttonColorsTransparent + ButtonMaterial.Transparent，
            // 示例 ButtonDemo.kt:395–400、AboutPage.kt:239–246）；圆角用 COUI 默认胶囊（不再传 12dp 方圆角）。
            colors = ButtonDefaults.buttonColorsTransparent(), material = ButtonMaterial.Transparent,
            materialBackdrop = false, pressScaleEnabled = false,
            minWidth = 0.dp, minHeight = ButtonDefaults.MinHeight, insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            Icon(COUIIcons.Playlist, null, tint = onColor, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text("选集 · 全 $episodeCount 集", style = COUITheme.textStyles.bodyM, color = onColor, maxLines = 1,
                modifier = Modifier.weight(1f))
            Text("第 $episodeIndex 集", style = COUITheme.textStyles.bodyS, color = onColor.copy(alpha = PlayerSecondaryAlpha), maxLines = 1)
            Icon(COUIIcons.ChevronForward, null, tint = onColor.copy(alpha = PlayerSecondaryAlpha), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SeekDragBadgeHost(fraction: () -> Float?, dragFrom: Long, durationMs: Long, modifier: Modifier = Modifier) {
    val value = fraction() ?: return
    val target = (durationMs * value).toLong()
    SeekDragBadge(target, durationMs, target - dragFrom, modifier)
}

/** 竖屏拖进度条时画面中央的时间预览（上游 e2557e7）。深色 surface 胶囊 + 白字（第二十五轮）。 */
@Composable
private fun SeekTimePreview(fraction: () -> Float?, position: () -> Long, durationMs: Long, modifier: Modifier = Modifier) {
    val previewPos = fraction()?.let { (durationMs * it).toLong() } ?: position()
    Row(
        modifier
            .clip(PlayerPopoverShape)
            .background(PlayerPanelColor.copy(alpha = .9f))
            .padding(horizontal = 16.dp, vertical = 9.dp)
            .testTag("player_seek_preview"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(playerTime(previewPos), style = COUITheme.textStyles.headlineXS.copy(fontWeight = FontWeight.SemiBold),
            color = COUITheme.colorScheme.labelOnColor)
        Text(" / ${playerTime(durationMs)}", style = COUITheme.textStyles.bodyS,
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .55f))
    }
}

@Composable
private fun SeekDragBadge(targetMs: Long, durationMs: Long, deltaMs: Long, modifier: Modifier = Modifier) {
    Column(modifier.clip(PlayerPopoverShape).background(PlayerPanelColor.copy(alpha = .9f))
        .padding(horizontal = 20.dp, vertical = 12.dp).testTag("player_drag_seek"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("${playerTime(targetMs)} / ${playerTime(durationMs)}",
            style = COUITheme.textStyles.headlineS.copy(fontWeight = FontWeight.SemiBold),
            color = COUITheme.colorScheme.labelOnColor
        )
        val seconds = kotlin.math.abs(deltaMs) / 1000
        Text(if (deltaMs >= 0) "快进 $seconds 秒" else "快退 $seconds 秒",
            style = COUITheme.textStyles.bodyXS,
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .75f)
        )
    }
}

private fun applyPlayerSystemBars(
    controller: WindowInsetsControllerCompat,
    fullScreen: Boolean,
    hideStatusBarOnly: Boolean,
) {
    controller.isAppearanceLightStatusBars = false
    controller.isAppearanceLightNavigationBars = false
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    when {
        fullScreen -> controller.hide(WindowInsetsCompat.Type.systemBars())
        hideStatusBarOnly -> {
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.show(WindowInsetsCompat.Type.navigationBars())
        }
        else -> controller.show(WindowInsetsCompat.Type.systemBars())
    }
}

/**
 * Transparent bars with light icons over the black player, including the API 26-28 / three-button navigation
 * bar, which would otherwise keep the light theme's white scrim. The app theme re-applies its own style when the
 * player closes (HongguoTheme regains the window).
 */
private fun ComponentActivity.applyPlayerBarStyle() {
    val transparent = android.graphics.Color.TRANSPARENT
    enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(transparent), navigationBarStyle = SystemBarStyle.dark(transparent))
}

/** While locked, tapping the video or pressing Back reveals the one control that can unlock it. */
@Composable
private fun LockedPlayerOverlay(timeout: Long, onUnlock: () -> Unit) {
    var revealCount by remember { mutableIntStateOf(0) }
    var showUnlock by remember(revealCount) { mutableStateOf(true) }
    LaunchedEffect(revealCount, timeout) {
        delay(timeout)
        showUnlock = false
    }
    BackHandler { revealCount++ }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.matchParentSize().testTag("player_locked_surface").clickable(
            interactionSource = null,
            indication = null,
            onClickLabel = "显示解锁按钮",
            onClick = { revealCount++ },
        ))
        if (showUnlock) {
            PlayerLockButton(locked = true, modifier = Modifier.align(Alignment.CenterStart), onClick = onUnlock)
        }
    }
}

@Composable
private fun PlayerLockButton(locked: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val label = if (locked) "解锁" else "锁屏"
    // The lock toggle is a button, so it is COUI's Button (the library component for
    // the ColorOS control), not a clickable Surface: same panel fill, 14.dp corners
    // and 48×54 footprint, with the icon-over-label column as its content — and the
    // Button's full press treatment (press scale + material layer) left ON. Round 4
    // passed pressScaleEnabled = false here, which made the swap from the
    // hand-drawn Surface imperceptible; the scale is a draw-time transform, so the
    // fixed rail cell's layout is not disturbed by it.
    // 第二十三轮：锁定改成与亮度 / 音量同一套半透明黑色圆底（位置不变），只留图标。
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(color = PlayerRoundControlColor, contentColor = COUITheme.colorScheme.labelOnColor),
        cornerRadius = 24.dp,
        minWidth = 48.dp,
        minHeight = 48.dp,
        insideMargin = PaddingValues(0.dp),
        modifier = modifier
            .windowInsetsPadding(WindowInsets.displayCutout.union(WindowInsets.navigationBars).only(WindowInsetsSides.Horizontal))
            .padding(start = 12.dp)
            .testTag(if (locked) "player_touch_unlock" else "player_touch_lock")
            .semantics { contentDescription = label },
    ) {
        Icon(if (locked) COUIIcons.Lock else COUIIcons.Unlock, null, Modifier.size(PlayerIconSize))
    }
}

private const val EpisodeSlideMillis = 320
private const val EpisodeSwitchLoadingDelayMillis = 300L
private const val FullScreenControlsMillis = 4_000L

@Composable
private fun EpisodePlaceholder(index: Int, title: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(horizontal = 40.dp).testTag("episode_placeholder_$index")) {
        Text("第 $index 集",
            style = COUITheme.textStyles.headlineM.copy(fontWeight = FontWeight.SemiBold),
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .78f)
        )
        Text(title,
            style = COUITheme.textStyles.bodyS,
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .45f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun playerTime(positionMs: Long): String {
    val seconds = positionMs.coerceAtLeast(0) / 1000
    return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
}

internal fun preparationLabel(stage: String): String = when {
    stage.contains("download", true) || stage.contains("下载") -> "正在缓冲本集视频"
    stage.contains("decrypt", true) || stage == "processing" || stage.contains("解密") -> "正在准备画面"
    stage.contains("remux", true) || stage.contains("strip", true) || stage.contains("封装") -> "即将开始播放"
    stage == "ready" || stage == "cached" -> "即将开始播放"
    else -> "正在加载视频"
}

/**
 * 底部传输控制（第十四轮 #3 抽出的叶子组件）：进度条、双侧时间文本与按钮行。
 * 全 App 唯一在组合期读 [VideoPlaybackHandle.progress] 的地方——350 ms 的进度 tick 只让
 * 本组件重组，不再牵动整个播放器页；第十三轮的 progressSpec 补间也随之收在本组件内，
 * 与进度条共用同一平滑值。拖动时 seekFraction 非空、直接跟手，补间被完全绕开（红线不变）。
 */
@Composable
private fun PlayerTransportControls(
    playback: VideoPlaybackHandle,
    landscape: Boolean,
    compactControls: Boolean,
    seekFractionProvider: () -> Float?,
    onSeekingChange: (Boolean) -> Unit,
    onSeekFractionChange: (Float?) -> Unit,
    activeVideo: PreparedVideo?,
    model: HongguoViewModel,
    playbackError: String?,
    playbackSpeed: Float,
    danmakuEnabled: Boolean,
    /** 离线播放（上游 #53）：没有弹幕和清晰度可选。 */
    offline: Boolean,
    togglePlayback: () -> Unit,
    nextEnabled: Boolean,
    onNextEpisode: () -> Unit,
    qualityButton: @Composable () -> Unit,
    onSpeedClick: () -> Unit,
    onSpeedAnchor: (Rect) -> Unit,
    /** 横屏的本集评论入口；竖屏评论在右侧操作栏。 */
    onComments: (() -> Unit)?,
    /** 横屏底栏「选集」。 */
    onShowEpisodes: () -> Unit,
) {
    val duration = playback.durationMs
    // 播放位置平滑（第十三轮）：positionMs 由播放器轮询跳格更新，进度条与时间
    // 文本共用同一份 AppMotion.progressSpec 补间值，两者始终对得上；拖动时
    // seekFraction 非空、直接跟手，补间被完全绕开（红线）。
    val smoothPositionMs by animateFloatAsState(
        targetValue = playback.positionMs.toFloat(),
        animationSpec = AppMotion.progressSpec(),
        label = "playerPositionSmooth",
    )
    val seekFraction = seekFractionProvider()
    val fraction = seekFraction ?: if (duration > 0) (smoothPositionMs / duration).coerceIn(0f, 1f) else 0f
    val displayedPosition = seekFraction?.let { (duration * it).toLong() }
        ?: smoothPositionMs.roundToLong().coerceIn(0, duration.coerceAtLeast(0))
    val bufferedFraction = if (duration > 0) (playback.bufferedPositionMs.toFloat() / duration).coerceIn(0f, 1f) else 0f
    // 上游 #89：拖动进度条时画面跟手预览——Media3 的 scrubbing 模式合并连续 seek、拖动期间静音，
    // 松手才落定并保存进度。进度条丢失（旋转、小窗、换集、退到后台）时必须退出 scrubbing 模式。
    val player = playback.player
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestSeekingChange by rememberUpdatedState(onSeekingChange)
    val latestSeekFractionChange by rememberUpdatedState(onSeekFractionChange)
    DisposableEffect(player, activeVideo?.requestId, landscape, lifecycle) {
        fun cancelScrub() {
            if (player != null && !player.isReleased && player.isScrubbingModeEnabled) {
                player.setScrubbingModeEnabled(false)
                latestSeekingChange(false)
                latestSeekFractionChange(null)
            }
        }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_PAUSE) cancelScrub() }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            cancelScrub()
        }
    }
    // 第二十六轮：竖屏进度条换 COUI IntentSlider（媒体进度条），播放状态驱动它的圆点 / 缓冲扫光；横屏不变。
    val mediaState = if (landscape) null else when {
        playback.isBuffering && playback.playWhenReady -> IntentSliderPlaybackState.LoadingBuffering
        playback.playWhenReady && !playback.ended -> IntentSliderPlaybackState.Playing
        else -> IntentSliderPlaybackState.Paused
    }
    // 拖动时整条进度条的橡皮筋位移，时间文字跟着走（示例 MediaIntentSlider 的 label）；只在 graphicsLayer 里读，不触发重组。
    val dragOffset = remember { mutableFloatStateOf(0f) }
    val seekBar: @Composable (Modifier) -> Unit = { barModifier -> PlayerSeekBar(value = fraction, bufferedFraction = bufferedFraction,
        mediaPlaybackState = mediaState,
        onDragHorizontalOffsetChange = if (landscape) null else ({ dragOffset.floatValue = it }),
        onValueChange = { value ->
            onSeekingChange(true); onSeekFractionChange(value)
            if (player != null && activeVideo != null && duration > 0 && playback.matchesRequest(activeVideo.requestId)) {
                if (!player.isScrubbingModeEnabled) player.setScrubbingModeEnabled(true)
                // Let the end-of-episode action run only on release, never during a drag past the end.
                player.seekTo((value * duration).toLong().coerceIn(0L, (duration - 1).coerceAtLeast(0)))
            }
        },
        onValueChangeFinished = {
            val video = activeVideo
            if (player != null && !player.isReleased && player.isScrubbingModeEnabled) player.setScrubbingModeEnabled(false)
            if (video != null && duration > 0 && playback.matchesRequest(video.requestId)) {
                val target = ((seekFractionProvider() ?: fraction) * duration).toLong().coerceIn(0, duration)
                playback.player?.seekTo(target)
                model.savePosition(video.episodeId, target, video.requestId, duration)
            }
            onSeekingChange(false); onSeekFractionChange(null)
        }, enabled = duration > 0 && activeVideo != null && playbackError == null,
        modifier = barModifier.testTag("player_seek").semantics { contentDescription = "播放进度" }) }
    val durationLabel = if (duration > 0) playerTime(duration) else "--:--"
    // Full screen, as on iOS: elapsed time and length either side of the bar, the buttons right under it.
    if (landscape) Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(playerTime(displayedPosition),
            style = COUITheme.textStyles.bodyXS,
            modifier = Modifier.widthIn(min = 40.dp).testTag("player_time"),
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .9f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        seekBar(Modifier.weight(1f).padding(horizontal = 10.dp))
        Text(durationLabel,
            style = COUITheme.textStyles.bodyXS,
            modifier = Modifier.widthIn(min = 40.dp),
            color = COUITheme.colorScheme.labelOnColor.copy(alpha = .62f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    } else seekBar(Modifier)
    // 第二十三轮播放页重构：横屏底栏左组 播放 / 下一集 / 弹幕开关 / 评论（24dp 图标），右组「倍速」「清晰度」「选集」
    // 三个同样式文字按钮；去掉弹幕设置（→ 更多）和退出全屏（左上返回已覆盖）。竖屏这一行只有时间 + 倍速胶囊。
    val onColor = COUITheme.colorScheme.labelOnColor
    Row(Modifier.fillMaxWidth().then(if (landscape) Modifier.offset(y = (-4).dp) else Modifier),
        verticalAlignment = Alignment.CenterVertically) {
        if (landscape) {
            IconButton(onClick = togglePlayback, enabled = activeVideo != null && playback.player != null, modifier = Modifier.testTag("player_play_pause")
                .semantics { contentDescription = if (playback.playWhenReady && !playback.ended) "暂停" else "播放" }) {
                AnimatedIconSwap(playback.playWhenReady && !playback.ended) { playing ->
                    Icon(if (playing) COUIIcons.Pause else COUIIcons.Play, null, tint = onColor, modifier = Modifier.size(PlayerIconSize))
                }
            }
            IconButton(onClick = onNextEpisode, enabled = nextEnabled,
                modifier = Modifier.testTag("player_next").semantics { contentDescription = "下一集" }) {
                Icon(AppIcons.SkipNext, null, tint = onColor.copy(alpha = if (nextEnabled) 1f else PlayerDisabledAlpha),
                    modifier = Modifier.size(PlayerIconSize))
            }
            if (!offline) IconButton(onClick = { model.setDanmakuEnabled(!danmakuEnabled) },
                modifier = Modifier.testTag("player_danmaku").semantics { contentDescription = if (danmakuEnabled) "关闭弹幕" else "开启弹幕" }) {
                Icon(COUIIcons.Messages, null, tint = if (danmakuEnabled) COUITheme.colorScheme.primary else onColor,
                    modifier = Modifier.size(PlayerIconSize))
            }
            if (onComments != null) IconButton(onClick = onComments,
                modifier = Modifier.testTag("player_episode_comments").semantics { contentDescription = "本集评论" }) {
                Icon(COUIIcons.Reply, null, tint = onColor, modifier = Modifier.size(PlayerIconSize))
            }
            Spacer(Modifier.weight(1f))
            PlayerTextButton(onClick = onSpeedClick, modifier = Modifier.testTag("player_speed")
                .onGloballyPositioned { onSpeedAnchor(it.boundsInRoot()) }
                .semantics { contentDescription = "播放速度，当前${playbackSpeedLabel(playbackSpeed)}" }) {
                Text(if (playbackSpeed == 1f) "倍速" else playbackSpeedLabel(playbackSpeed),
                    style = PlayerTextButtonStyle, color = onColor, maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            if (!offline) qualityButton()
            Spacer(Modifier.width(8.dp))
            PlayerTextButton(onClick = onShowEpisodes, modifier = Modifier.testTag("player_episode_picker")) {
                Text("选集", style = PlayerTextButtonStyle, color = onColor, maxLines = 1)
            }
        } else {
            Text("${playerTime(displayedPosition)} / $durationLabel",
                style = COUITheme.textStyles.bodyXS,
                modifier = Modifier.weight(1f).padding(end = 4.dp).graphicsLayer { translationX = dragOffset.floatValue }
                    .testTag("player_time"),
                color = onColor.copy(alpha = PlayerSecondaryAlpha),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            // 倍速：第二十六轮改 COUI 小号透明按钮（SmallTextButton 尺寸档 + buttonColorsTransparent，
            // 示例 ButtonDemo.kt:395–400 / 516–535），默认胶囊圆角，不再是 16dp 方圆块。
            Button(onClick = onSpeedClick, modifier = Modifier.testTag("player_speed")
                .onGloballyPositioned { onSpeedAnchor(it.boundsInRoot()) }
                .semantics { contentDescription = "播放速度，当前${playbackSpeedLabel(playbackSpeed)}" },
                colors = ButtonDefaults.buttonColorsTransparent(), material = ButtonMaterial.Transparent,
                materialBackdrop = false,
                minWidth = ButtonDefaults.MinWidthSmall, minHeight = ButtonDefaults.MinHeightSmall,
                insideMargin = ButtonDefaults.InsideMarginSmall) {
                Text(playbackSpeedLabel(playbackSpeed), style = ButtonDefaults.textStyleSmall(),
                    color = COUITheme.colorScheme.onTransparentButton, maxLines = 1)
            }
        }
    }
}

// 第二十三轮播放页重构：统一的尺寸 / 透明度 / 按钮样式。按钮只有两种：裸图标或文字（PlayerTextButton / IconButton），
// 以及半透明填充（选集条、倍速胶囊、圆底控件）。第二十六轮起选集条 / 倍速改 COUI 透明按钮（buttonColorsTransparent）。
private val PlayerIconSize = 24.dp
private val PlayerRailIconSize = 28.dp
private val PlayerInlineIconSize = 14.dp
private const val PlayerSecondaryAlpha = .7f
private const val PlayerDisabledAlpha = .4f
private val PlayerTextButtonStyle: TextStyle
    @Composable get() = COUITheme.textStyles.bodyM.copy(fontWeight = FontWeight.Medium)
/** 画面上的圆底控件（暂停时播放键、锁定）：与亮度 / 音量收起态同一黑色 .56（PlayerGestures backgroundAlpha）。 */
internal val PlayerRoundControlColor = Color.Black.copy(alpha = .56f)
