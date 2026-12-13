package com.hongguo.android

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import io.github.suqi8.coui.kmp.anim.COUIMoveEaseEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import com.hongguo.android.comments.SeriesReviewFormat
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.hongguo.android.ui.AnimatedIconSwap
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.AppearFade
import com.hongguo.android.ui.PosterSkeletonGrid
import com.hongguo.android.ui.coui.CouiLazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import com.hongguo.android.ui.coui.CouiLazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.hongguo.android.ui.coui.couiVerticalScroll
import com.hongguo.android.ui.coui.CouiPageScaffold
import com.hongguo.android.ui.coui.CouiTopBarStyle
import com.hongguo.android.ui.coui.mergedWith
import com.hongguo.android.ui.coui.panelBlur
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Chip
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import androidx.compose.ui.semantics.clearAndSetSemantics
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.TabRow
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBarSearchBar
import io.github.suqi8.coui.kmp.basic.rememberTopAppBarSearchState
import io.github.suqi8.coui.kmp.basic.topAppBarSearchContent
import io.github.suqi8.coui.kmp.basic.topAppBarSearchResults
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.FavoritesFill
import io.github.suqi8.coui.kmp.icon.extended.GridView
import io.github.suqi8.coui.kmp.icon.extended.Messages
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Redo
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Search
import io.github.suqi8.coui.kmp.icon.extended.Tune
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.overlay.OverlayBottomSheet
import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountViewModel
import kotlinx.coroutines.CancellationException

/* ---------------------------------------------------------------------------------------------
 * B · 沉浸暗场: video-first, dark. Home is a vertical full-screen feed, 剧场 holds ranking and
 * filters, 追剧 shows continue-watching rails, details open on a full-bleed poster.
 *
 * COUI 视觉（对照示例 App 的 CatalogHomePage / SettingsPage）：
 * - 列表页（剧场）用 CouiPageScaffold + SettingsHome 大标题（116dp、40sp）+ TopAppBarSearchBar
 *   联动搜索，内容放分组卡片（Card 左右 16dp、下 16dp，圆角与分隔线由 CardListGroup 负责）。
 * - 颜色只读 COUITheme.colorScheme，文字只读 COUITheme.textStyles（.copy 只改字重/行高）。
 * - 视频流本身是全屏照片/视频内容：ImmersiveHome 不套脚手架（大标题会盖住视频），
 *   画面上的白字用 labelOnColor（COUI 在亮暗两套 scheme 里都是 #FFFFFF），
 *   上下渐变遮罩用 backgroundWithCard（本页强制深色主题，所以是近黑的 surface 槽位），
 *   只有直接压在照片/视频上的小徽标还用 Color.Black（见 RemoveBadge 注释）。
 * ------------------------------------------------------------------------------------------- */

private val Gold = Color(0xFFFFC56B)
private val CoralGlow = Color(0xFFFF805F)
private val WarmPeach = Color(0xFFFFD0B8)
private val FeedTextShadow = Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 2f), blurRadius = 8f)

/** Pager position and open comments describe the feed owned by this ViewModel. */
@Composable
internal fun ImmersiveHome(
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel = viewModel(),
    railClearance: Dp = 0.dp,
    onVideoSurfaceVisible: ((Boolean) -> Unit)? = null,
    onCommentsVisibilityChanged: (Boolean) -> Unit = {},
    onCommentsLogin: () -> Unit = { model.selectTab(AppTab.ACCOUNT) },
) = key(model) {
    val items = state.home.items
    val wide = isWideLayout()
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val hostedVideo = items.isNotEmpty() && LocalImmersiveSurfaceHosted.current && model.immersivePlayback.surfaceHasFrame
    val previewEnabled = LocalPageActive.current && state.tab == AppTab.HOME && state.selectedCard == null && !state.playerOpen
    var commentsCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var commentsRequested by rememberSaveable { mutableStateOf(false) }
    val hasCommentsCard = previewEnabled && commentsCardId != null && items.any { it.id == commentsCardId }
    val drawerFraction by animateFloatAsState(
        targetValue = if (hasCommentsCard && commentsRequested) 1f else 0f,
        animationSpec = tween(260, easing = COUIMoveEaseEasing),
        label = "immersive_comments_reveal",
        finishedListener = { if (it == 0f && !commentsRequested) commentsCardId = null },
    )
    val commentsVisible = hasCommentsCard && (commentsRequested || drawerFraction > 0f)
    var topHolding by remember { mutableStateOf(false) }
    val reportCommentsVisibility by rememberUpdatedState(onCommentsVisibilityChanged)
    LaunchedEffect(previewEnabled) {
        if (!previewEnabled) {
            commentsRequested = false
            commentsCardId = null
        }
    }
    if (commentsVisible) {
        DisposableEffect(Unit) {
            reportCommentsVisibility(true)
            onDispose { reportCommentsVisibility(false) }
        }
    }
    val dismissComments = { commentsRequested = false }
    BackHandler(enabled = commentsVisible, onBack = dismissComments)

    BoxWithConstraints(
        Modifier.fillMaxSize().background(if (hostedVideo) Color.Transparent else Color.Black)
            .then(if (commentsVisible) Modifier.imePadding() else Modifier)
            .homeFeedSwipe(
                current = state.homeFeed,
                enabled = !commentsVisible && !topHolding,
                onSwitch = model::selectHomeFeed,
            )
            .clipToBounds()
            .testTag("immersive_home"),
    ) {
        val drawerHeight = episodeCommentsDrawerHeight(maxHeight)
        val revealHeight = if (commentsVisible) drawerHeight * drawerFraction else 0.dp
        val previewHeight = (maxHeight - revealHeight).coerceAtLeast(1.dp)
        when {
            items.isEmpty() && (state.home.loading || !state.home.loaded) -> Column(
                Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.history.firstOrNull()?.let { entry ->
                    // COUI 没有 OutlinedButton：暗场视频上用半透明按钮代替描边按钮（同「重新加载」）。
                    Button(onClick = {
                        val resume = model.immersiveHistoryFor(entry.card.id) ?: entry
                        val media = model.immersivePlayback.takeForFeed(entry.card.id, state.historyOwnerId, state.playbackQuality)
                        model.playFromPreview(entry.card, resume, media = media)
                    }, colors = ButtonDefaults.buttonColorsTransparent(),
                        modifier = Modifier.testTag("immersive_loading_continue")) {
                        Text("继续观看 · ${entry.card.title}", style = styles.buttonM, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(strokeWidth = 2.dp, size = 20.dp, colors = ProgressIndicatorDefaults.loadingViewColors(foregroundColor = colors.labelOnColor, backgroundColor = Color.Transparent))
                    val loadingLabel = if (state.homeFeed == HomeFeed.LIVE_ACTION) "正在加载真人剧…" else "正在查找新推荐…"
                    Text(loadingLabel, Modifier.padding(start = 12.dp), color = colors.labelOnColor.copy(alpha = .8f), style = styles.bodyM)
                }
            }
            items.isEmpty() -> Column(Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(state.home.error ?: "这一组暂时没有剧集", color = colors.labelOnColor, style = styles.bodyL)
                // COUI 没有 OutlinedButton：暗场视频上用半透明按钮代替描边按钮。
                Button(onClick = model::retryHome, colors = ButtonDefaults.buttonColorsTransparent(),
                    modifier = Modifier.testTag("immersive_retry")) {
                    Text("重新加载", style = styles.buttonM)
                }
            }
            else -> {
                // A saved page index belongs to the same recommendation list, including its first card.
                val pager = key(state.homeFeed, items.first().id) { rememberPagerState(pageCount = { items.size }) }
                val home = state.home
                val canLoadMore = previewEnabled && home.loaded && !home.loading && !home.loadingMore &&
                    home.hasMore && home.error == null
                LaunchedEffect(pager.currentPage, items.size, canLoadMore) {
                    if (canLoadMore && pager.currentPage >= items.size - 3) model.loadMoreHome()
                }
                CoverPreloadEffect(items, { pager.currentPage }, { items.size })
                // The settled page is the only feed card that can play or claim the returned player.
                val settledCard = items.getOrNull(pager.settledPage)
                LaunchedEffect(settledCard?.id) {
                    settledCard?.id?.let(model::onHomeCardViewed)
                }
                val feedKey = items.first().id
                val preview = rememberFeedPreview(settledCard, previewEnabled, state.historyOwnerId, state.playbackQuality, model,
                    feedKey = feedKey) {
                    previewEnabled && commentsCardId == null && !pager.isScrollInProgress &&
                        items.getOrNull(pager.currentPage)?.id == settledCard?.id && model.state.value.homeFeed == state.homeFeed
                }
                val app = LocalContext.current.applicationContext
                val frames = remember(feedKey, state.homeFeed, state.historyOwnerId, state.playbackQuality) {
                    if (state.homeFeed == HomeFeed.GUESS) RecentFeedFrames(cacheDir = { app.cacheDir }) else null
                }
                LifecycleEventEffect(Lifecycle.Event.ON_STOP) { frames?.clear() }
                DisposableEffect(frames) { onDispose { frames?.close() } }
                val nearPage = pager.currentPage
                LaunchedEffect(frames, nearPage, items, previewEnabled) {
                    if (previewEnabled) frames?.warm(listOf(nearPage, nearPage - 1, nearPage + 1, nearPage - 2, nearPage + 2)
                        .mapNotNull { items.getOrNull(it)?.id })
                }
                val dragging = pager.isScrollInProgress
                val playingEpisodeId = preview.episode?.id
                LaunchedEffect(frames, preview.player, preview.cardId, playingEpisodeId, preview.rendered, preview.failed, dragging) {
                    val id = preview.cardId ?: return@LaunchedEffect
                    if (preview.failed) {
                        frames?.forget(id)
                    } else if (preview.rendered && preview.player != null && playingEpisodeId != null) {
                        frames?.capture(model.immersivePlayback, preview.player, id, playingEpisodeId,
                            preview.detail, model.immersiveHistoryFor(id))
                    }
                }
                RecommendationPreloadEffect(state, model) {
                    val page = pager.settledPage
                    if (preview.rendered && !pager.isScrollInProgress && items.getOrNull(page)?.id == preview.cardId)
                        items.getOrNull(page + 1)
                    else null
                }
                val commentsCard = settledCard?.takeIf { commentsVisible && it.id == commentsCardId }
                LaunchedEffect(settledCard?.id, commentsCardId) {
                    if (commentsCardId != null && commentsCardId != settledCard?.id) {
                        commentsRequested = false
                        commentsCardId = null
                    }
                }
                topHolding = preview.holding
                if (onVideoSurfaceVisible != null && previewEnabled && preview.rendered && preview.player != null) {
                    DisposableEffect(onVideoSurfaceVisible) {
                        onVideoSurfaceVisible(true)
                        onDispose { onVideoSurfaceVisible(false) }
                    }
                }
                var pagerOriginInWindow by remember { mutableStateOf(Offset.Zero) }
                VerticalPager(state = pager, modifier = Modifier.fillMaxSize()
                    .onGloballyPositioned { pagerOriginInWindow = it.positionInWindow() }.testTag("immersive_feed"), userScrollEnabled = !commentsVisible,
                    key = { items.getOrNull(it)?.id ?: it }, beyondViewportPageCount = 1) { page ->
                    val card = items.getOrNull(page) ?: return@VerticalPager
                    val watched = model.immersiveHistoryFor(card.id)
                    val drawerOpen = commentsCard?.id == card.id
                    val visible by remember(pager, page) {
                        derivedStateOf { kotlin.math.abs(pager.currentPage - page + pager.currentPageOffsetFraction) < 1f }
                    }
                    // The pager retains its full page size; only the settled player's viewport is resized.
                    Box(Modifier.fillMaxSize()) {
                        ImmersiveFeedPage(card, page, state.chaseFavorites.any { it.entry.card.id == card.id }, watched, model,
                            preview.takeIf { it.cardId == card.id }, railClearance, drawerOpen,
                            frame = frames?.find(card, watched, playingEpisodeId.takeIf { preview.cardId == card.id }),
                            pagerOriginInWindow = pagerOriginInWindow,
                            visible = visible && previewEnabled,
                            openingPlayer = state.selectedCard?.id == card.id && !state.playerReturnsToDetail,
                            modifier = if (drawerOpen) Modifier.fillMaxWidth().height(previewHeight) else Modifier.fillMaxSize(),
                            onDismissComments = dismissComments,
                            onOpenComments = {
                                if (previewEnabled && pager.settledPage == page && !pager.isScrollInProgress) {
                                    preview.hold(false)
                                    commentsCardId = card.id
                                    commentsRequested = true
                                }
                            })
                    }
                }
                // On the last page, say why nothing follows instead of letting the swipe silently do nothing.
                if (!commentsVisible && !home.loading && pager.currentPage >= items.lastIndex) {
                    val (message, action, onAction) = when {
                        home.error != null -> Triple(home.error, "重试",
                            if (home.hasMore) model::loadMoreHome else model::retryHome)
                        home.loadingMore -> Triple("正在加载更多…", null, {})
                        !home.hasMore -> Triple("已经看到最后一部了", "刷新", model::refreshHome)
                        else -> Triple(null, null, {})
                    }
                    if (message != null) Row(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp, start = 24.dp + railClearance, end = 24.dp)
                        .clip(RoundedCornerShape(20.dp)).background(colors.cardBackground.copy(alpha = .8f))
                        .padding(start = 16.dp, end = if (action != null) 4.dp else 16.dp).heightIn(min = 40.dp)
                        .testTag("immersive_feed_end"), verticalAlignment = Alignment.CenterVertically) {
                        Text(message, color = colors.labelPrimary, style = styles.bodyS, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false).padding(vertical = 8.dp))
                        if (action != null) TextButton(text = action, onClick = onAction,
                            modifier = Modifier.testTag("immersive_feed_end_action"),
                            colors = ButtonDefaults.textButtonColorsBorderless(),
                            minWidth = 0.dp, minHeight = 0.dp)
                    }
                }
                if (commentsCard != null) {
                    ImmersiveEpisodeComments(
                        card = commentsCard,
                        previewDetail = preview.detail,
                        previewEpisodeId = preview.episode?.id,
                        model = model,
                        accountModel = accountModel,
                        onLogin = onCommentsLogin,
                        onDismiss = dismissComments,
                        modifier = Modifier.align(Alignment.BottomCenter).offset(y = drawerHeight - revealHeight)
                            .fillMaxWidth().height(drawerHeight),
                    )
                }
            }
        }
        if (commentsVisible) return@BoxWithConstraints
        val topBarAlpha by animateFloatAsState(if (topHolding) 0.14f else 1f, AppMotion.fadeSpec(), label = "immersive_top_alpha")
        // A single gradient covers the video behind both the status icons and the feed controls.
        Box(Modifier.fillMaxWidth().background(Brush.verticalGradient(
            0f to Color.Black.copy(alpha = .60f), .6f to Color.Black.copy(alpha = .32f), 1f to Color.Transparent,
        ))) {
            Row(Modifier.fillMaxWidth().alpha(topBarAlpha).statusBarsPadding().padding(start = 8.dp + railClearance, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = model::refreshHome, modifier = Modifier.testTag("immersive_refresh")) {
                    val refreshLabel = if (state.homeFeed == HomeFeed.LIVE_ACTION) "刷新真人剧" else "刷新推荐"
                    Icon(COUIIcons.Refresh, refreshLabel, tint = colors.labelOnColor)
                }
                // 竖屏保留 tab 下划线；横屏不画：下划线离文字太远，而且压在画面上显乱。
                // 视频上的 tab 仍用原来的滑动下划线（COUI TabRow 是为页面底色设计的，盖在视频上会带底色），
                // 颜色改走 labelOnColor 槽位。上游 #73 新增「真人剧」频道，四个频道按 HomeFeedOrder 排列。
                val tabs = rememberTabIndicator()
                Row(Modifier.weight(1f).then(if (wide) Modifier else Modifier.slidingIndicator(tabs, state.homeFeed, CoralGlow)),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom) {
                    HomeFeedOrder.forEach { feed ->
                        val label = when (feed) {
                            HomeFeed.LATEST -> "最新"
                            HomeFeed.LIVE_ACTION -> "真人剧"
                            HomeFeed.COMIC -> "漫剧"
                            else -> "推荐"
                        }
                        val selected = state.homeFeed == feed
                        val color by animatedTabColor(selected, Color.White, Color.White.copy(alpha = .72f))
                        Column(Modifier.tabAnchor(tabs, feed).quietSelectable(selected) { model.selectHomeFeed(feed) }
                            .heightIn(min = 48.dp).testTag("immersive_feed_${feed.name.lowercase()}").padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(label, color = color, fontSize = animatedTabSize(selected, 17.sp, 15.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                style = TextStyle(shadow = FeedTextShadow), maxLines = 1)
                            Spacer(Modifier.height(3.dp))
                        }
                    }
                }
                IconButton(onClick = { model.selectTab(AppTab.SEARCH) }, modifier = Modifier.testTag("immersive_search")) {
                    Icon(COUIIcons.Search, "搜索", tint = colors.labelOnColor)
                }
            }
        }
    }
}

@Composable
private fun ImmersiveEpisodeComments(
    card: DramaCard,
    previewDetail: DramaDetail?,
    previewEpisodeId: String?,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    onLogin: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier,
) {
    val currentDetail = previewDetail?.takeIf { it.id == card.id && it.episodes.isNotEmpty() }
    var fallbackDetail by remember(card.id) { mutableStateOf<DramaDetail?>(null) }
    var failed by remember(card.id) { mutableStateOf(false) }
    var attempt by remember(card.id) { mutableIntStateOf(0) }
    LaunchedEffect(card.id, currentDetail?.id, attempt) {
        if (currentDetail != null) return@LaunchedEffect
        failed = false
        try {
            val detail = model.previewCommentsDetail(card)
            fallbackDetail = detail.takeIf { it.id == card.id && it.episodes.isNotEmpty() }
            failed = fallbackDetail == null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }
    val detail = currentDetail ?: fallbackDetail
    val episode = detail?.episodes?.let { episodes ->
        episodes.firstOrNull { it.id == previewEpisodeId } ?: episodes.firstOrNull()
    }
    if (detail == null || episode == null) {
        EpisodeCommentsDrawerPlaceholder(
            message = if (failed) "未能读取试播分集" else "正在读取试播分集…",
            loading = !failed,
            onRetry = { failed = false; attempt++ },
            onDismiss = onDismiss,
            modifier = modifier,
        )
        return
    }
    val accountState by accountModel.state.collectAsStateWithLifecycle()
    val owner = model.episodeCommentOwner.takeIf { accountState.sessionStatus == AccountSessionStatus.LOGGED_IN }
    EpisodeCommentsDrawer(
        seriesId = detail.id,
        episodeId = episode.id,
        episodeNumber = episode.index.coerceAtLeast(1),
        accountKey = owner,
        onLogin = onLogin,
        onDismiss = onDismiss,
        modifier = modifier,
        loadPage = { cursor -> model.loadEpisodeComments(detail.id, episode.id, cursor, expectedOwner = owner) },
        sendComment = { text -> model.sendEpisodeComment(detail.id, episode.id, text, expectedOwner = owner) },
    )
}

@Composable
private fun ImmersiveFeedPage(card: DramaCard, page: Int, favorite: Boolean, watched: LibraryEntry?,
                              model: HongguoViewModel, preview: FeedPreviewUi?, railClearance: Dp,
                              commentsVisible: Boolean, frame: RecentFeedFrames.Frame?, pagerOriginInWindow: Offset, visible: Boolean,
                              openingPlayer: Boolean, modifier: Modifier,
                              onDismissComments: () -> Unit, onOpenComments: () -> Unit) {
    val playing = preview?.player
    val surfaceHosted = LocalImmersiveSurfaceHosted.current
    val sharedSurface = surfaceHosted && model.immersivePlayback.hasSurfaceFor(card.id)
    val sharedPicture = sharedSurface && model.immersivePlayback.surfaceHasFrame
    val viewport = if (sharedSurface && playing != null) {
        if (commentsVisible) Modifier.onGloballyPositioned {
            model.immersivePlayback.updateSurfaceViewport(playing, Rect(it.positionInRoot(), it.size.toSize()))
        } else {
            SideEffect { model.immersivePlayback.updateSurfaceViewport(playing, null) }
            Modifier
        }
    } else Modifier
    val wide = isWideLayout()
    val chromeAlpha by animateFloatAsState(if (preview?.holding == true) 0.14f else 1f, AppMotion.fadeSpec(), label = "immersive_chrome_alpha")
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    // 视频底色同 ImmersiveHome：播放器表面本身就是黑色。
    BoxWithConstraints(modifier.then(viewport).clipToBounds()
        .background(if (sharedPicture) Color.Transparent else Color.Black).testTag("immersive_page_$page")) {
        val roomy = maxHeight >= 520.dp
        val topScrim = if (wide) minOf(108.dp, maxHeight * .28f) else 108.dp
        val bottomScrim = if (wide) minOf(220.dp, maxHeight * .46f) else if (roomy) 236.dp else 196.dp
        // A prepared player may still have no visible frame. Reveal the shared surface only for this card.
        val showPoster = if (surfaceHosted) !sharedPicture
            else preview?.rendered != true && preview?.waitingForReturnedFrame != true
        if (!openingPlayer && showPoster) {
            if (frame != null && preview?.failed != true) {
                ReturnFeedFrame(frame, model.immersivePlayback.hostBoundsInWindow, pagerOriginInWindow, commentsVisible,
                    Modifier.fillMaxSize().testTag("immersive_return_frame_$page"))
                if (BuildConfig.DEBUG && visible) LaunchedEffect(card.id, frame.episodeId) {
                    Log.d("FeedPreload", "return_frame card=${card.id} episode=${frame.episodeId} page=$page")
                }
            } else {
                PosterImage(card.cover, Modifier.fillMaxSize().testTag("immersive_poster_$page"))
                if (BuildConfig.DEBUG && visible) LaunchedEffect(card.id) {
                    Log.d("FeedPreload", "poster_visible card=${card.id} page=$page")
                }
            }
        }
        if (!surfaceHosted && playing != null) VideoSurface(VideoPlaybackUi(player = playing, isPlaying = !preview.paused),
            Modifier.fillMaxSize().alpha(if (preview.rendered) 1f else 0f))
        if (commentsVisible) {
            Box(Modifier.fillMaxSize().testTag("immersive_comment_video")
                .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onDismissComments)
                .semantics { contentDescription = "关闭评论" })
            return@BoxWithConstraints
        }
        // Tap pauses / resumes and holding either side plays at 2×, as in the full player; the buttons drawn above
        // keep their own clicks and a vertical drag still belongs to the pager.
        if (playing != null) PlayerInteractionLayer(Modifier.fillMaxSize().testTag("immersive_preview_$page"),
            onTap = { preview.toggle() }, onHoldSpeedChange = preview.hold)
        // COUI 第二十二轮：原为 Compose 默认淡入淡出（FastOutSlowIn / 弹簧），改用 COUI 淡入淡出规范。
        AnimatedVisibility(preview?.holding == true, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp),
            enter = fadeIn(AppMotion.fadeSpec()), exit = fadeOut(AppMotion.fadeSpec())) {
            Row(Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = .58f))
                .border(0.75.dp, Color.White.copy(alpha = .18f), RoundedCornerShape(50))
                .padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(COUIIcons.Redo, null, Modifier.size(16.dp), tint = CoralGlow)
                Text(" 2× 临时加速中", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (playing != null && preview.paused && !preview.ended) {
            // 暂停角标：第十三轮补出现淡入（AppearFade），不再瞬现。
            AppearFade(Modifier.align(Alignment.Center)) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.42f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(COUIIcons.Play, "已暂停", Modifier.size(36.dp), tint = Color.White.copy(alpha = .94f))
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(topScrim).background(Brush.verticalGradient(
            listOf(Color.Black.copy(alpha = .52f), Color.Transparent))))
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(bottomScrim).background(Brush.verticalGradient(
            0f to Color.Transparent, 0.44f to Color.Black.copy(alpha = .18f), 1f to Color.Black.copy(alpha = .88f))))

        // Left column: status/heat badge + title + collapsible summary + play button with full-button progress sweep.
        // The action rail sits flush with the play button.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .alpha(chromeAlpha)
                .padding(start = 16.dp + railClearance, end = 10.dp, bottom = 16.dp + LocalNavClearance.current),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = if (wide) 560.dp else Dp.Unspecified),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    FeedStatusPill(card, preview, watched)
                    FeedTitle(card, page, roomy) { model.openDrama(card) }
                    FeedPlayButton(card, page, preview, watched, roomy, model, Modifier.fillMaxWidth().padding(top = 2.dp))
                }
                FeedActionRail(card, page, favorite, preview, model, spacing = if (roomy) 14.dp else 8.dp, onOpenComments = onOpenComments)
            }
        }
    }
}

@Composable
private fun FeedStatusPill(card: DramaCard, preview: FeedPreviewUi?, watched: LibraryEntry?) {
    val ended = preview?.ended == true
    val playing = preview?.player != null
    val totalEpisodes = preview?.detail?.episodes?.size?.takeIf { it > 0 } ?: card.episodeCount
    val statusText = when {
        ended -> "第 ${preview?.episode?.index ?: 1} 集已看完"
        watched != null -> "看至第 ${watched.episodeIndex} 集"
        playing -> "试播 · 第 ${preview?.episode?.index ?: 1} 集"
        totalEpisodes > 0 -> "全 $totalEpisodes 集"
        else -> "精选短剧"
    }
    val heat = preview?.detail?.let { detail ->
        when {
            detail.hotScore > 0L -> SeriesReviewFormat.compactWan(detail.hotScore)
            detail.heatText.isNotBlank() -> detail.heatText.removePrefix("红果热度值").removeSuffix("热度").trim()
            else -> ""
        }
    }.orEmpty()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.46f))
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(if (ended) Gold else CoralGlow))
        Text(statusText, color = Color.White.copy(alpha = 0.92f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (heat.isNotBlank()) {
            Text("|", color = Color.White.copy(alpha = 0.4f), fontSize = 10.sp)
            Text("${heat}热播", color = WarmPeach, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun FeedTitle(card: DramaCard, page: Int, roomy: Boolean, onOpenDetail: () -> Unit) {
    var summaryExpanded by rememberSaveable(card.id) { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClickLabel = "查看详情", onClick = onOpenDetail)
            .testTag("immersive_detail_$page")
            .padding(end = 2.dp, top = 1.dp, bottom = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = card.title,
            color = Color.White,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = FeedTextShadow),
            modifier = Modifier.weight(1f, fill = false),
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = .18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = COUIIcons.ChevronForward,
                contentDescription = null,
                tint = Color.White.copy(alpha = .95f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
    if (roomy && card.summary.isNotBlank()) {
        Text(
            text = card.summary,
            color = Color.White.copy(alpha = .82f),
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            maxLines = if (summaryExpanded) 3 else 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = FeedTextShadow),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { summaryExpanded = !summaryExpanded },
        )
    }
}

@Composable
private fun FeedActionRail(card: DramaCard, page: Int, favorite: Boolean, preview: FeedPreviewUi?, model: HongguoViewModel, spacing: Dp,
                           onOpenComments: () -> Unit) {
    val initialFavorite = remember(card.id) { favorite }
    val baseFavorites = preview?.detail?.favorites ?: 0L
    val favoriteDelta = when {
        favorite && !initialFavorite -> 1L
        !favorite && initialFavorite -> -1L
        else -> 0L
    }
    val favoriteCount = if (baseFavorites > 0L) (baseFavorites + favoriteDelta).coerceAtLeast(0L) else 0L
    val commentCount = preview?.episode?.commentCount?.takeIf { it > 0L } ?: card.commentCount
    Column(verticalArrangement = Arrangement.spacedBy(spacing), horizontalAlignment = Alignment.CenterHorizontally) {
        val railHaptics = rememberAppHaptics()
        RailAction(COUIIcons.Favorites, formatRailCount(favoriteCount, "收藏"),
            contentDescription = if (favorite) "取消收藏" else "收藏",
            tint = Color.White, tag = "immersive_favorite_$page",
            altIcon = COUIIcons.FavoritesFill, altLabel = formatRailCount(favoriteCount, "已收藏"), altTint = Gold, swapActive = favorite) {
            railHaptics(AppHaptic.Tap); model.toggleFavorite(card)
        }
        RailAction(COUIIcons.Messages, formatRailCount(commentCount, "评论"), contentDescription = "评论",
            tag = "immersive_comments_$page", onClick = onOpenComments)
        RailAction(COUIIcons.GridView, "选集", tag = "immersive_episodes_$page") { model.openDrama(card) }
    }
}

/** The button follows the current episode's preview progress. */
@Composable
private fun FeedPlayButton(card: DramaCard, page: Int, preview: FeedPreviewUi?, watched: LibraryEntry?, roomy: Boolean,
                           model: HongguoViewModel, modifier: Modifier) {
    val episodes = preview?.detail?.episodes.orEmpty()
    val totalEpisodes = episodes.size.takeIf { it > 0 } ?: card.episodeCount
    val resume = if (watched != null || preview?.ended == true) feedResume(card, preview, watched) else null
    val targetEpisode = resume?.let { entry ->
        val checkpoint = historyResume(episodes, entry)
        when {
            watched == null && (checkpoint == null || checkpoint.seriesEnded) -> null
            checkpoint != null -> episodes[checkpoint.episodePosition].index
            entry.completed && entry.episodeIndex < totalEpisodes -> entry.episodeIndex + 1
            else -> entry.episodeIndex
        }
    }
    val ended = preview?.ended == true
    val scale by animateFloatAsState(if (targetEpisode != null) 1.02f else 1f, AppMotion.microSpringSpec(), label = "immersive_play_scale")
    val targetProgress = preview?.progress?.coerceIn(0f, 1f) ?: 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        // COUI 第二十二轮：进度跟随统一走 AppMotion.progressSpec（COUI 进度条同款线性 300ms）。
        animationSpec = AppMotion.progressSpec(),
        label = "immersive_play_progress",
    )
    val shape = SquircleShape(16.dp)
    val height = if (roomy) 46.dp else 42.dp
    Surface(
        onClick = {
            val entry = feedResume(card, preview, model.immersiveHistoryFor(card.id))
            val checkpoint = entry?.let { historyResume(episodes, it) }
            val episodeId = if (checkpoint != null) episodes[checkpoint.episodePosition].id else {
                entry?.takeUnless { it.completed }?.episodeId
            }
            val media = episodeId?.let { preview?.takeMedia?.invoke(it) }
            model.playFromPreview(card, entry, preloadedDetail = preview?.detail, media = media)
        },
        shape = shape,
        color = if (ended) Orange else Color.White.copy(alpha = 0.16f),
        border = BorderStroke(0.75.dp, if (targetEpisode != null) Color(0xFFFFC58A).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.22f)),
        modifier = modifier
            .height(height)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .testTag("immersive_play_$page"),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (!ended && animatedProgress > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .fillMaxHeight()
                        .fillMaxWidth(animatedProgress)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFC94426).copy(alpha = 0.46f),
                                    CoralGlow.copy(alpha = 0.68f),
                                    Color(0xFFFFD099).copy(alpha = 0.76f),
                                )
                            )
                        ),
                )
            }
            AnimatedContent(targetEpisode, transitionSpec = {
                // COUI 第二十二轮：原为 Compose 默认弹簧 / 淡入，改用 COUI 弹簧（response 0.3）+ COUI 淡入淡出。
                (slideInVertically(AppMotion.offsetSpring()) { it } + fadeIn(AppMotion.fadeSpec()))
                    .togetherWith(slideOutVertically(AppMotion.offsetSpring()) { -it } + fadeOut(AppMotion.fadeSpec()))
            }, label = "immersive_play_label") { target ->
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(if (target != null) COUIIcons.ChevronForward else COUIIcons.Play, null, Modifier.size(18.dp), tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text(if (target != null) "继续播放" else "立即播放", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                    if (target != null) Text(" · 第 $target 集", fontSize = 13.sp, color = Color.White.copy(alpha = .88f))
                    else if (totalEpisodes > 0) Text(" · 全 $totalEpisodes 集", fontSize = 13.sp, color = Color.White.copy(alpha = .8f))
                }
            }
        }
    }
}

private fun feedResume(card: DramaCard, preview: FeedPreviewUi?, saved: LibraryEntry?): LibraryEntry? {
    val episode = preview?.episode ?: return saved
    if (preview.player == null || (!preview.rendered && !preview.ended)) return saved
    if (saved != null) {
        val episodes = preview.detail?.episodes.orEmpty()
        val checkpoint = historyResume(episodes, saved)
        if (checkpoint != null) {
            if (checkpoint.seriesEnded || episodes[checkpoint.episodePosition].id != episode.id) return saved
        } else if (saved.completed || saved.episodeId != episode.id) return saved
    }
    val savedPosition = saved?.takeIf { !it.completed && it.episodeId == episode.id }?.positionMs ?: 0L
    return LibraryEntry(card, episode.id, episode.index, if (preview.ended) 0 else maxOf(savedPosition, preview.positionMs()),
        completed = preview.ended)
}

@Composable
private fun RailAction(icon: ImageVector, label: String, contentDescription: String = label,
                       tint: Color = COUITheme.colorScheme.labelOnColor,
                       tag: String, altIcon: ImageVector? = null, altLabel: String? = null,
                       altTint: Color = tint, swapActive: Boolean = false, onClick: () -> Unit) {
    // A rail action is an icon-over-label button: COUI's Button with a transparent
    // fill (the rail floats over the video), not a clickable Column assembled by
    // hand. The label keeps its shadow for legibility over the picture. The
    // Button's press scale stays ON (round 4 disabled it, which erased the felt
    // difference from the hand-drawn version; the scale is draw-time only and
    // does not move the rail's layout).
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(color = Color.Transparent, contentColor = tint),
        cornerRadius = 14.dp,
        minWidth = 48.dp,
        minHeight = ButtonDefaults.MinHeightSmall,
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        modifier = Modifier.semantics { this.contentDescription = contentDescription }.testTag(tag),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            if (altIcon != null) {
                // 双态动作（收藏）：图标走共享状态切换规格、文字同档淡化，不再硬换。
                AnimatedIconSwap(swapActive) { active ->
                    Icon(if (active) altIcon else icon, null, tint = if (active) altTint else tint, modifier = Modifier.size(30.dp))
                }
                AnimatedContent(
                    targetState = if (swapActive) altLabel ?: label else label,
                    transitionSpec = { fadeIn(AppMotion.stateFadeSpec()) togetherWith fadeOut(AppMotion.stateFadeSpec()) },
                    label = "railActionLabel",
                ) { text ->
                    Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, style = TextStyle(shadow = FeedTextShadow))
                }
            } else {
                Icon(icon, null, tint = tint, modifier = Modifier.size(30.dp))
                Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, style = TextStyle(shadow = FeedTextShadow))
            }
        }
    }
}

/**
 * 剧场：示例 App CatalogHomePage 的结构——CouiPageScaffold + SettingsHome 大标题，
 * 搜索胶囊长在顶栏里（TopAppBarSearchBar + rememberTopAppBarSearchState），
 * 内容是分组卡片。搜到的本地结果用结果列表；按键盘搜索则带着词去真正的搜索页。
 */
@Composable
internal fun ImmersiveTheater(state: HongguoUiState, model: HongguoViewModel) {
    var showFilters by rememberSaveable { mutableStateOf(false) }
    val items = state.category.items
    val ranked = remember(items) { items.take(3) }
    val grid = rememberLazyGridState()
    val wide = isWideLayout()
    val colors = COUITheme.colorScheme
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val searchState = rememberTopAppBarSearchState(active = searching)
    val searchResults = rememberLazyListState()
    val matches = remember(query, items) {
        if (query.isBlank()) emptyList() else items.filter { it.title.contains(query, ignoreCase = true) }
    }
    CouiPageScaffold(
        title = "剧场",
        topBarStyle = CouiTopBarStyle.SettingsHome,
        wide = wide,
        actions = { NewDramaCalendarEntryButton(model, "theater_calendar"); RankEntryButton(model, "theater_rank") },
        topBarSearchState = searchState,
        topBarBottomContent = {
            TopAppBarSearchBar(
                query = query,
                onQueryChange = { query = it },
                expanded = searching,
                onExpandedChange = { active -> searching = active; if (!active) query = "" },
                cancelText = "取消",
                modifier = Modifier.testTag("theater_search"),
                onSearch = { text -> if (text.isNotBlank()) { model.updateQuery(text); model.search() } },
                label = "搜索剧名或关键词",
            )
        },
    ) { scope ->
        Box(Modifier.fillMaxSize()) {
            if (searchState.isContentVisible) {
                Box(Modifier.fillMaxSize().topAppBarSearchContent(searchState)) {
                    if (wide) {
                        Box(Modifier.fillMaxSize().padding(scope.contentPadding)) {
                            WarmTwoPane(
                                left = {
                                    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                        TheaterGenres(state, model)
                                        TheaterFilters(state, model, stacked = true) { showFilters = true }
                                        if (ranked.isNotEmpty()) TheaterRanking(ranked, model, compact = true)
                                    }
                                },
                                dividerColor = colors.divider,
                                right = {
                                    TheaterGrid(state, model, grid, ranked, headerInLeft = true,
                                        PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp).plusNavClearance()) { showFilters = true }
                                },
                            )
                        }
                    } else {
                        TheaterGrid(state, model, grid, ranked, headerInLeft = false,
                            scope.contentPadding.mergedWith(PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)).plusNavClearance()) { showFilters = true }
                    }
                }
            }
            if (searchState.isResultsVisible) {
                CouiLazyColumn(
                    modifier = Modifier.fillMaxSize().topAppBarSearchResults(searchState),
                    state = searchResults,
                    contentPadding = scope.contentPadding.mergedWith(PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp)).plusNavClearance(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (matches.isEmpty()) {
                        item { EmptyPrompt("没有找到相关剧集", "试试缩短关键词，或换个剧名再搜索。") }
                    } else {
                        itemsIndexed(matches, key = { _, card -> card.id }) { index, card ->
                            DramaResult(card, index, tag = "theater_search_$index") { model.openDrama(card) }
                        }
                    }
                }
            }
            // Swiping the sheet away discards unapplied choices; otherwise auto-loading and retry would be blocked by a hidden draft.
            // COUI 底部弹窗画在根 Scaffold 的弹窗层里（MainActivity 已换成 COUI Scaffold）；
            // 模糊按 CouiBlur.kt 接 panelBlur，没有页面背景层时退回不透明底色。
            val sheetBlur = panelBlur(MaterialBlurDefaults::bottomSheet)
            OverlayBottomSheet(
                show = showFilters,
                onDismissRequest = { model.discardBrowseDraft(); showFilters = false },
                backgroundModifier = sheetBlur?.backgroundModifier ?: Modifier,
                backgroundColor = sheetBlur?.backgroundColor ?: colors.cardBackground,
                materialStroke = sheetBlur != null,
            ) {
                FilterSheetContent(state, model) { showFilters = false }
            }
        }
    }
}

/** 剧场网格：竖屏时顶部是剧种 tab、筛选与热播榜；横屏时它们在左栏，网格里不再画一遍。 */
@Composable
private fun TheaterGrid(state: HongguoUiState, model: HongguoViewModel, grid: androidx.compose.foundation.lazy.grid.LazyGridState,
                        ranked: List<DramaCard>,
                        headerInLeft: Boolean, contentPadding: PaddingValues, onShowFilters: () -> Unit) {
    val feed = state.category
    val items = feed.items
    val canLoadMore = state.browseDraft == state.browseApplied
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    LoadAheadEffect(feed, { grid.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 },
        { grid.layoutInfo.totalItemsCount }, canLoadMore, model::loadMoreBrowse)
    CouiLazyVerticalGrid(columns = GridCells.Fixed(3), state = grid,
        modifier = Modifier.fillMaxSize().testTag("theater_results"),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!headerInLeft) {
            item(span = { GridItemSpan(maxLineSpan) }) { TheaterGenres(state, model) }
            item(span = { GridItemSpan(maxLineSpan) }) { TheaterFilters(state, model, stacked = false, onMore = onShowFilters) }
            if (ranked.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { TheaterRanking(ranked, model, compact = false) }
        }
        if (feed.loading && items.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { PosterSkeletonGrid("正在读取剧场…") }
        if (feed.loaded && !feed.loading && items.isEmpty() && feed.error == null)
            item(span = { GridItemSpan(maxLineSpan) }) { EmptyPrompt("没有符合条件的剧集", "试试减少筛选条件，或切换类型。") }
        val featuredCount = ranked.size
        if (featuredCount > 0 && items.size > featuredCount) item(span = { GridItemSpan(maxLineSpan) }) {
            Text("全部剧集", color = colors.labelPrimary, style = styles.headlineS.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 4.dp))
        }
        itemsIndexed(items.subList(featuredCount, items.size), key = { _, card -> card.id }) { index, card ->
            Column(Modifier.animateItem(fadeInSpec = AppMotion.fadeSpec(), placementSpec = AppMotion.offsetSpring(), fadeOutSpec = AppMotion.fadeSpec()).clickable(role = Role.Button) { model.openDrama(card) }.testTag("theater_result_${index + featuredCount}"),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Cover(card.cover, Modifier.fillMaxWidth().aspectRatio(DramaPosterRatio))
                Text(card.title, color = colors.labelPrimary, style = styles.bodyS,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        feed.error?.let { error -> item(span = { GridItemSpan(maxLineSpan) }) {
            FailurePanel(error, if (canLoadMore && items.isNotEmpty() && feed.hasMore) model::loadMoreBrowse else model::applyBrowse, "theater_retry")
        } }
        if (feed.hasMore && items.isNotEmpty() && feed.error == null) item(span = { GridItemSpan(maxLineSpan) }) {
            if (canLoadMore) LoadAheadFooter("theater_load_more")
            else Text("请先应用新的筛选条件", Modifier.fillMaxWidth().padding(vertical = 8.dp),
                color = colors.labelSecondary, style = styles.bodyXS)
        }
        if (!feed.loading && !feed.hasMore && items.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
            Text("已经到底了", Modifier.fillMaxWidth().padding(vertical = 8.dp), color = colors.labelTertiary, style = styles.bodyXS)
        }
    }
}

/** 剧场剧种 tab：COUI TabRow（原来是手写的大字 tab + 滑动下划线）。筛选入口原来在这里的 IconButton 已移到顶栏 actions（榜单）与搜索胶囊。 */
@Composable
private fun TheaterGenres(state: HongguoUiState, model: HongguoViewModel) {
    val genres = listOf("short_play" to "短剧", "comic_series" to "漫剧", "ai_series" to "AI 剧")
    val tabHaptics = rememberAppHaptics()
    TabRow(
        tabs = genres.map { it.second },
        selectedTabIndex = genres.indexOfFirst { it.first == state.browseDraft.genre }.coerceAtLeast(0),
        onTabSelected = { index -> tabHaptics(AppHaptic.Tap); model.changeGenre(genres[index].first) },
        modifier = Modifier.fillMaxWidth().testTag("theater_genres"),
    )
}

/** 筛选与排序 chip；半宽左栏里横向滚动看不全，改成换行。 */
@Composable
private fun TheaterFilters(state: HongguoUiState, model: HongguoViewModel, stacked: Boolean, onMore: () -> Unit) {
    val selected = state.browseApplied.options.values.count { it.isNotBlank() }

    @Composable
    fun Chips() {
        DarkChip(if (selected > 0) "筛选 · $selected" else "筛选", selected > 0, "theater_filters", COUIIcons.Tune, onMore)
        state.filterGroups.firstOrNull { it.key == "sort" }?.options?.filter { it.id.isNotBlank() }?.forEach { option ->
            val on = state.browseApplied.options["sort"] == option.id
            DarkChip(option.label, on, "theater_sort_${option.id}") {
                model.selectFilter("sort", option.id)
                model.applyBrowse()
            }
        }
    }
    if (stacked) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) { Chips() }
    } else {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) { Chips() }
    }
}

/** 热播榜前三：分组卡片 + CardListGroup 行；[compact] 是半宽左栏用的窄版本，播放按钮只剩图标。 */
@Composable
private fun TheaterRanking(ranked: List<DramaCard>, model: HongguoViewModel, compact: Boolean) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("热播榜", color = colors.labelPrimary, style = styles.headlineS.copy(fontWeight = FontWeight.Bold))
        Card(modifier = Modifier.fillMaxWidth().testTag("theater_ranking")) {
            CardListGroup {
                ranked.forEachIndexed { index, card ->
                    item(key = card.id) {
                        BasicComponent(
                            title = card.title,
                            summary = card.episodeCount.takeIf { it > 0 }?.let { "全 $it 集" },
                            startAction = {
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)) {
                                    Text("${index + 1}",
                                        color = listOf(colors.primary, colors.orange, colors.yellow)[index],
                                        style = styles.displayXS.copy(fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic),
                                        modifier = Modifier.width(if (compact) 20.dp else 22.dp))
                                    Cover(card.cover, Modifier.width(if (compact) 40.dp else 48.dp).height(if (compact) 54.dp else 64.dp))
                                }
                            },
                            endActions = {
                                Button(onClick = { model.playDrama(card) }, cornerRadius = 50.dp,
                                    colors = ButtonDefaults.buttonColors(),
                                    modifier = Modifier.heightIn(min = 36.dp).testTag("theater_rank_play_$index")) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(COUIIcons.Play, null, modifier = Modifier.size(16.dp))
                                        if (!compact) Text("播放", style = styles.buttonS)
                                    }
                                }
                            },
                            onClick = { model.openDrama(card) },
                            modifier = Modifier.testTag("theater_rank_$index"),
                        )
                    }
                }
            }
        }
    }
}

/** Filter groups in a sheet; shared by 剧场 (B) and 发现 (C). Applying closes the sheet. */
@Composable
internal fun FilterSheetContent(state: HongguoUiState, model: HongguoViewModel, onDone: () -> Unit) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).padding(horizontal = 20.dp)
        .couiVerticalScroll(rememberScrollState()).testTag("filter_sheet"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("筛选", color = colors.labelPrimary, style = styles.headlineS.copy(fontWeight = FontWeight.Bold))
        if (state.filtersLoading) DarkLoading("正在读取可选条件…")
        state.filtersError?.let { FailurePanel(it, model::reloadFilters, "retry_filters") }
        state.filterGroups.forEach { group ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(group.label, color = colors.labelSecondary, style = styles.bodyS)
                val selected = state.browseDraft.options[group.key].orEmpty()
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    group.options.forEach { option ->
                        DarkChip(option.label, if (option.id.isBlank()) selected.isBlank() else selected == option.id,
                            "sheet_filter_${group.key}_${option.id}") { model.selectFilter(group.key, option.id) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // COUI 没有 OutlinedButton：重置用次要按钮，查看结果用主按钮。
            Button(onClick = { model.resetBrowse(); onDone() },
                colors = ButtonDefaults.buttonColors(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sheet_reset")) { Text("重置", style = styles.buttonM) }
            Button(onClick = { model.applyBrowse(); onDone() },
                colors = ButtonDefaults.buttonColorsPrimary(),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("sheet_apply")) { Text("查看结果", style = styles.buttonM) }
        }
    }
}

@Composable
internal fun DarkChip(label: String, selected: Boolean, tag: String,
                      icon: ImageVector? = null, onClick: () -> Unit) {
    val chipHaptics = rememberAppHaptics()
    Chip(
        selected = selected,
        onClick = { chipHaptics(AppHaptic.Tap); onClick() },
        label = label,
        modifier = Modifier.semantics { this.selected = selected }.testTag(tag),
        icon = icon?.let { { Icon(it, null, Modifier.size(16.dp)) } },
    )
}

@Composable
private fun DarkLoading(label: String) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(strokeWidth = 2.dp, size = 20.dp)
        Text(label, Modifier.padding(start = 12.dp), color = colors.labelSecondary, style = styles.bodyM)
    }
}

@Composable
internal fun ImmersiveLibrary(state: HongguoUiState, model: HongguoViewModel, accountModel: AccountViewModel) {
    CinemaChaseScreen(state = state, model = model, accountModel = accountModel, rootTag = "immersive_library")
}
@Composable
internal fun RemoveBadge(description: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = COUITheme.colorScheme
    // 48dp touch target around a 32dp badge, so a near miss does not open (and auto-play) the poster underneath.
    // 第十三轮：管理模式出现时补淡入（AppearFade），调用点的位置 modifier 挂在淡入容器上。
    AppearFade(modifier) {
    // COUI 第二十轮（B8）：徽标本体改 COUI IconButton（扁平、无材质）。徽标压在海报照片上：主题
    // surface 在浅色下是白底，白图标会看不见，所以底色仍传黑色半透明——它是照片上的阴影，不是
    // UI 配色。外圈 48dp 只负责接住擦边点击（不画按压），32dp 徽标本身有 COUI 按压反馈。
    Box(Modifier.size(48.dp).clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
        .semantics { contentDescription = description },
        contentAlignment = Alignment.Center) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(32.dp).clearAndSetSemantics { },
            material = false,
            backgroundColor = Color.Black.copy(alpha = .6f),
            cornerRadius = 16.dp,
            minWidth = 32.dp,
            minHeight = 32.dp,
        ) {
            Icon(COUIIcons.Close, null, tint = colors.labelOnColor, modifier = Modifier.size(18.dp))
        }
    }
    }
}

@Composable
internal fun ImmersiveDetail(state: HongguoUiState, model: HongguoViewModel, accountModel: AccountViewModel) {
    CinemaDetailScreen(state = state, model = model, accountModel = accountModel, rootTag = "immersive_detail")
}
