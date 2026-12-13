package com.hongguo.android

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import com.hongguo.android.ui.AnimatedIconSwap
import com.hongguo.android.ui.AnimatedLoadingSwap
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.android.ui.coui.CouiScreenHost
import com.hongguo.android.ui.coui.topBarColor
import com.hongguo.android.ui.coui.topBarGlow
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import com.hongguo.android.ui.coui.CouiLazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.hongguo.account.AccountViewModel
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ChipTabRow
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Image
import io.github.suqi8.coui.kmp.icon.extended.FavoritesFill
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Sort
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
internal fun DetailScreen(state: HongguoUiState, model: HongguoViewModel, accountModel: AccountViewModel) {
    CinemaDetailScreen(state = state, model = model, accountModel = accountModel, rootTag = "detail_screen")
}

/**
 * 详情页由柔焦背景、完整海报和右侧剧集资料组成；点击海报可查看原图。
 */
@Composable
internal fun CinemaDetailScreen(
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    rootTag: String = "detail_screen",
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // During rotation the new window bounds can arrive before the orientation changes.
        // A portrait-height measurement would clamp both landscape scroll positions.
        val wide = isWideLayout() && maxWidth >= maxHeight
        val posterWidth = if (wide) (maxHeight * .26f).coerceIn(92.dp, 124.dp) else 120.dp
        CinemaDetailContent(state, model, accountModel, rootTag, wide, posterWidth)
    }
}

/** Linear blend toward [other] by [fraction] (0 = this color, 1 = [other]). */
private fun Color.blendWith(other: Color, fraction: Float): Color = Color(
    red = red + (other.red - red) * fraction,
    green = green + (other.green - green) * fraction,
    blue = blue + (other.blue - blue) * fraction,
    alpha = alpha + (other.alpha - alpha) * fraction,
)

/**
 * The detail hero's ambient backdrop: gradient base, the cover blurred at
 * 28dp, and the vignette that melts it into the page background. Since round
 * 16 it has exactly one placement — inside the hero list item. Round 15's
 * second placement (a fixed copy behind the list in the info pane) was the
 * page's double-draw bug: the same cover painted twice from two anchors.
 * Pull-down continuity is now the hero item's own upward gradient extension,
 * which scrolls with the item. The blur itself is unchanged (28dp
 * RenderEffect, same scale headroom).
 */
@Composable
private fun DetailAmbientBackdrop(
    coverUrl: String,
    coverRequest: ImageRequest?,
    modifier: Modifier = Modifier,
) {
    Box(modifier.clip(RoundedCornerShape(0.dp))) {
        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.24f
                    scaleY = 1.24f
                }
                .blur(28.dp)
        } else {
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.18f
                    scaleY = 1.18f
                    alpha = 0.55f
                }
        }
        Box(
            Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
                COUITheme.colorScheme.containerRed,
                COUITheme.colorScheme.backgroundWithCard,
            ))),
        )
        if (coverUrl.isNotBlank()) {
            AsyncImage(
                model = coverRequest,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = blurModifier,
            )
        }
        // Soft ambient vignette & seamless bottom melt into the current theme background.
        // The vignette itself is pure black over the photo (a photo scrim, not UI chrome),
        // so it stays black in both themes; only its bottom stop follows the theme.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.36f),
                        0.48f to Color.Black.copy(alpha = 0.16f),
                        1.0f to COUITheme.colorScheme.backgroundWithCard,
                    ),
                ),
        )
    }
}

@Composable
private fun CinemaDetailContent(
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    rootTag: String,
    wide: Boolean,
    posterWidth: Dp,
) {
    val card = state.selectedCard ?: return
    val detail = state.detail
    val pageActive = LocalPageActive.current
    LaunchedEffect(card.id, detail?.id, pageActive) {
        if (pageActive && detail?.id == card.id) model.preloadReviewSummary(card.id)
    }
    val coverCandidates = remember(detail?.cover, card.cover) {
        listOfNotNull(detail?.cover, card.cover).map(String::trim).filter(String::isNotEmpty).distinct()
    }
    var failedCoverUrls by remember(card.id, coverCandidates) { mutableStateOf(emptySet<String>()) }
    val coverUrl = coverCandidates.firstOrNull { it !in failedCoverUrls }.orEmpty()
    val coverContext = LocalContext.current
    val coverRequest = remember(coverContext, coverUrl) {
        coverUrl.takeIf(String::isNotEmpty)?.let { ImageRequest.Builder(coverContext).data(it).crossfade(AppMotion.ImageCrossfadeMillis).build() }
    }
    var posterLoaded by remember(card.id, coverUrl) { mutableStateOf(false) }
    val title = detail?.title?.takeIf { it.isNotBlank() } ?: card.title
    val totalEpisodes = detail?.episodes?.size ?: card.episodeCount
    val favorite = state.chaseFavorites.any { it.entry.card.id == card.id }

    var range by rememberSaveable(card.id) { mutableIntStateOf(-1) }
    var reverseOrder by rememberSaveable(card.id) { mutableStateOf(false) }
    var summaryExpanded by rememberSaveable(card.id) { mutableStateOf(false) }
    var posterPreviewOpen by rememberSaveable(card.id) { mutableStateOf(false) }
    var reviewsOpen by rememberSaveable(card.id) { mutableStateOf(false) }
    var downloadPickerOpen by rememberSaveable(card.id) { mutableStateOf(false) }
    // The hero geometry is frozen at the project's fixed 3:4 poster ratio. The loaded poster's
    // intrinsic ratio must not resize the hero (and with it the backdrop height and the list's
    // scroll anchor) once content is on screen; the poster itself is fitted inside the box.
    val posterRatio = 0.75f

    val portraitList = rememberLazyListState()
    val wideInfoList = rememberLazyListState()
    val wideEpisodeList = rememberLazyListState()
    val infoList = if (wide) wideInfoList else portraitList
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val posterTop = statusTop + 52.dp
    val posterHeight = posterWidth / posterRatio
    // Exactly the foreground hero row's height (posterTop + posterHeight + its 4.dp bottom
    // padding), so the ambient backdrop and the foreground never disagree about the hero's size.
    val backdropHeight = posterTop + posterHeight + 4.dp
    // One scroll behaviour for the whole page: it consumes the lists' nested scroll (so the
    // COUI overscroll bounce has somewhere to go) and drives the top bar's progressive glow.
    val scrollBehavior = COUIScrollBehavior()
    val episodeLabel = detail?.episodes?.getOrNull(state.episodePosition)?.index
        ?: detail?.episodes?.firstOrNull()?.index

    val allDownloads by model.downloadManager.downloads.collectAsStateWithLifecycle()
    val downloadedEpisodeIds = remember(card.id, allDownloads) {
        allDownloads.filter { it.series.id == card.id && it.state == DownloadState.COMPLETED }
            .mapTo(HashSet()) { it.episode.id }
    }
    val activeDownloadCount = remember(card.id, allDownloads) {
        allDownloads.count { it.series.id == card.id && it.state in setOf(DownloadState.QUEUED, DownloadState.DOWNLOADING) }
    }

    val episodes: LazyListScope.() -> Unit = {
        if (detail != null) {
            detailEpisodes(
                detail = detail,
                episodePosition = state.episodePosition,
                range = range,
                reverseOrder = reverseOrder,
                downloadedEpisodeIds = downloadedEpisodeIds,
                activeDownloadCount = activeDownloadCount,
                onRange = { range = it },
                onToggleSort = {
                    reverseOrder = !reverseOrder
                    range = -1
                },
                onPlay = model::playEpisode,
                onDownload = { downloadPickerOpen = true },
            )
        }
    }
    val infoPane: @Composable () -> Unit = {
        // No private backdrop here: the surrounding CouiScreenHost records the page and
        // publishes it through LocalPageBackdrop, so the top bar's glow and in-page panel
        // blurs sample the host's layer. Recording this scrolling column into a backdrop
        // nobody consumed made pull-downs surface blank frames instead of the page.
        Box(Modifier.fillMaxSize().background(COUITheme.colorScheme.backgroundWithCard)) {
            // Round 15's fixed copy of DetailAmbientBackdrop behind this list was
            // removed in round 16: it was the detail page's "drawn twice" bug —
            // the same blurred cover painted twice from two different anchors
            // (frame-proven in the round-15 acceptance recording: the cover
            // appears twice with a hard seam during pull-down, and the fixed
            // photo layer shows through the list's transparent areas while
            // scrolling). Pull-down continuity now comes from a gradient strip
            // inside the hero item itself (see the hero item below), which
            // scrolls with the item and can never duplicate the backdrop.
            CouiLazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .then(if (wide) Modifier else Modifier.testTag(rootTag)),
                state = infoList,
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Full-bleed backdrop, uncut poster and adjacent detail information
                item(key = "hero") {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Upward gradient extension (round 16): a strip drawn
                        // inside this item, above the backdrop's top edge, in
                        // the backdrop's own top tones (its base containerRed
                        // darkened by the same black vignette stops the
                        // backdrop itself applies — 0.52 at the far end easing
                        // to the backdrop's 0.36 top tone at the junction). At
                        // rest it sits above the list's top edge and is never
                        // visible, so the resting hero — blur strength and
                        // extent included — is untouched; on a pull-down it
                        // covers the exposed strip with a gradient continuous
                        // with the backdrop instead of the pane's light
                        // background. It is part of the item, so it scrolls
                        // with the hero and can never paint a second copy of
                        // the cover (the round-15 fixed-layer bug). 240dp
                        // covers any realistic overscroll displacement.
                        val heroTopTone = COUITheme.colorScheme.containerRed
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .offset(y = (-240).dp)
                                .background(
                                    Brush.verticalGradient(
                                        0f to heroTopTone.blendWith(Color.Black, 0.52f),
                                        1f to heroTopTone.blendWith(Color.Black, 0.36f),
                                    ),
                                ),
                        )
                        // Ambient blurred backdrop running edge-to-edge under the transparent status bar
                        DetailAmbientBackdrop(
                            coverUrl = coverUrl,
                            coverRequest = coverRequest,
                            modifier = Modifier.fillMaxWidth().height(backdropHeight),
                        )

                        // Foreground A1 Hero: Left uncut vertical poster + Right title, single-line meta & 2+1 stats bento
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = posterTop, bottom = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            val posterShape = DramaPosterShape
                            Box(
                                modifier = Modifier
                                    .width(posterWidth)
                                    .aspectRatio(posterRatio)
                                    .shadow(
                                        elevation = 16.dp,
                                        shape = posterShape,
                                        ambientColor = Color.Black.copy(alpha = 0.42f),
                                        spotColor = Color.Black.copy(alpha = 0.42f),
                                    )
                                    .clip(posterShape)
                                    // Poster placeholder behind the image: neutral COUI container, not a fixed dark hex.
                                    .background(COUITheme.colorScheme.containerSolid)
                                    .border(1.dp, COUITheme.colorScheme.labelOnColor.copy(alpha = 0.24f), posterShape)
                                    .testTag("detail_poster")
                                    .clickable(enabled = posterLoaded) { posterPreviewOpen = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!posterLoaded) {
                                    Icon(
                                        imageVector = COUIIcons.Image,
                                        contentDescription = if (coverUrl.isEmpty()) "$title 海报不可用" else null,
                                        modifier = Modifier.size(28.dp),
                                        tint = COUITheme.colorScheme.labelSecondary.copy(alpha = 0.45f),
                                    )
                                }
                                if (coverUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = coverRequest,
                                        contentDescription = "$title 完整海报",
                                        contentScale = ContentScale.Fit,
                                        onError = { failedCoverUrls = failedCoverUrls + coverUrl },
                                        onSuccess = { posterLoaded = true },
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                if (posterLoaded) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.54f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp),
                                    ) {
                                        Text(text = "看原图",
                                            style = COUITheme.textStyles.tag,
                                            color = COUITheme.colorScheme.labelOnColor.copy(alpha = 0.92f),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = posterHeight),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text(
                                        text = title,
                                        color = COUITheme.colorScheme.labelPrimary,
                                        style = COUITheme.textStyles.headlineXS.copy(
                                            fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Black,
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = when {
                                                totalEpisodes > 0 -> "全 $totalEpisodes 集"
                                                state.loadingDetail -> "正在读取剧集"
                                                else -> "短剧详情"
                                            },
                                            color = COUITheme.colorScheme.labelSecondary,
                                            style = COUITheme.textStyles.bodyXS,
                                            maxLines = 1,
                                        )
                                        if (episodeLabel != null) {
                                            Text("·", color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyXS)
                                            Text(
                                                text = "看至第 $episodeLabel 集",
                                                color = AccentInk,
                                                style = COUITheme.textStyles.bodyXS,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                if (detail?.id == card.id) {
                                    SeriesReviewStats(
                                        detail = detail,
                                        reviewCount = state.reviewCount,
                                        onReviews = { reviewsOpen = true },
                                        modifier = Modifier.padding(top = 10.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Primary Action Row cleanly below the Hero
                item(key = "title_and_actions") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        DetailActions(card, detail, favorite, episodeLabel, state.loadingDetail, model, accountModel)
                    }
                }

                if (!wide) detailLoadState(state, model)

                if (detail != null) {
                    // Section appearance (round 15): these sections materialize
                    // asynchronously when the detail payload lands — 相关作品
                    // used to pop in within one frame and shove the episode
                    // grid down mid-scroll, which the round-13 recording reads
                    // as the detail page's internal "ghosting". They now fade
                    // in on the shared fade tier (a single translucent layer
                    // over the opaque page background — never two contents in
                    // the same pixels) while the items below glide to their
                    // new positions on the shared placement spring instead of
                    // being shoved. Items present at first composition do not
                    // animate; only later arrivals do.
                    if (detail.summary.isNotBlank()) {
                        item(key = "summary") {
                            DetailSummary(
                                detail.summary, summaryExpanded, { summaryExpanded = !summaryExpanded },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = AppMotion.fadeSpec(),
                                    placementSpec = AppMotion.springSpec(),
                                    fadeOutSpec = AppMotion.fadeSpec(),
                                ).padding(horizontal = 16.dp),
                            )
                        }
                    }

                    if (state.related.isNotEmpty()) {
                        item(key = "related") {
                            Box(
                                Modifier.animateItem(
                                    fadeInSpec = AppMotion.fadeSpec(),
                                    placementSpec = AppMotion.springSpec(),
                                    fadeOutSpec = AppMotion.fadeSpec(),
                                ),
                            ) {
                                RelatedWorksSection(state, model, accountModel, horizontalPadding = 16)
                            }
                        }
                    }

                    if (detail.cast.isNotEmpty()) {
                        item(key = "cast") {
                            Box(
                                Modifier.animateItem(
                                    fadeInSpec = AppMotion.fadeSpec(),
                                    placementSpec = AppMotion.springSpec(),
                                    fadeOutSpec = AppMotion.fadeSpec(),
                                ).padding(horizontal = 16.dp),
                            ) {
                                CastSection(detail.cast)
                            }
                        }
                    }

                    if (!wide) episodes()
                }
            }

            // Portrait gets its back button from the host's top bar; the wide layout has no
            // top bar, so it keeps the floating button over the info pane.
            if (wide) {
                Box(Modifier.align(Alignment.TopStart)
                    .padding(horizontal = 10.dp, vertical = 6.dp)) {
                    CouiBackButton(
                        onClick = model::closeDetail,
                        modifier = Modifier.testTag("detail_back"),
                        tint = COUITheme.colorScheme.labelOnColor,
                    )
                }
            }

            // Keep light status-bar icons while the blurred backdrop or landscape poster lightbox is behind the bar.
            DetailStatusBar(infoList, backdropHeight - 48.dp, forceUnderBar = wide && posterPreviewOpen)
        }
    }

    // The page lives in CouiScreenHost like the other full pages: the host records the
    // content into the page backdrop (consumed by the top bar glow below and by panel
    // blurs inside the page) and the portrait top bar is a real COUI bar — transparent
    // over the hero, with the progressive TopAppBarGlow taking over as the list scrolls.
    // The wide layout keeps its floating back button and gets no top bar.
    CouiScreenHost(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (!wide) {
                SmallTopAppBar(
                    title = "",
                    color = topBarColor(),
                    glow = topBarGlow(scrollBehavior),
                    navigationIcon = {
                        CouiBackButton(
                            onClick = model::closeDetail,
                            modifier = Modifier.testTag("detail_back"),
                            tint = COUITheme.colorScheme.labelOnColor,
                        )
                    },
                    scrollBehavior = scrollBehavior,
                )
            }
        },
    ) { _ ->
        if (wide) {
            Row(Modifier.fillMaxSize().background(COUITheme.colorScheme.backgroundWithCard).testTag(rootTag).statusBarsPadding()) {
                Box(Modifier.weight(1f).fillMaxHeight()) { infoPane() }
                Box(Modifier.width(1.dp).fillMaxHeight().background(COUITheme.colorScheme.divider))
                CouiLazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    state = wideEpisodeList,
                    contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    detailLoadState(state, model)
                    episodes()
                }
            }
        } else {
            infoPane()
        }
    }

    if (detail != null && detail.id == card.id) {
        SeriesReviewsOverlay(
            seriesId = detail.id, seriesTitle = title, landscape = wide, visible = reviewsOpen && pageActive,
            initialPage = state.reviewFirstPage, onDismiss = { reviewsOpen = false },
            pageLoader = { offset -> model.loadSeriesReviews(card.id, offset) },
        )
        if (downloadPickerOpen && pageActive && detail.episodes.isNotEmpty()) {
            val downloadDetail = if (detail.cover == coverUrl) detail else detail.copy(cover = coverUrl)
            DownloadEpisodePicker(
                detail = downloadDetail,
                quality = state.playbackQuality,
                manager = model.downloadManager,
                currentEpisodeIndex = state.episodePosition.coerceAtLeast(0),
                onOpenManager = {
                    downloadPickerOpen = false
                    model.closeDetail()
                    model.openDownloadManager()
                },
                onDismiss = { downloadPickerOpen = false },
            )
        }
    }

    if (posterPreviewOpen && posterLoaded) {
        DetailPosterLightbox(
            url = coverUrl,
            title = title,
            wide = wide,
            onDismiss = { posterPreviewOpen = false },
        )
    }
}

private fun LazyListScope.detailLoadState(state: HongguoUiState, model: HongguoViewModel) {
    if (state.loadingDetail) {
        item(key = "loading") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // COUI 圆形进度条没有 color 参数，用 loadingViewColors 指定弧线颜色；轨道透明，与原来一致。
                CircularProgressIndicator(
                    colors = ProgressIndicatorDefaults.loadingViewColors(
                        foregroundColor = COUITheme.colorScheme.primaryText, backgroundColor = Color.Transparent),
                    strokeWidth = 2.dp, size = 20.dp)
                Text("正在获取完整选集…",
                    style = COUITheme.textStyles.bodyM,
                    modifier = Modifier.padding(start = 10.dp),
                    color = COUITheme.colorScheme.labelSecondary
                )
            }
        }
    }

    state.detailError?.let { error ->
        item(key = "error") {
            Box(Modifier.padding(horizontal = 16.dp)) { FailurePanel(error, model::retryDetails) }
        }
    }
}

@Composable
private fun DetailActions(
    card: DramaCard,
    detail: DramaDetail?,
    favorite: Boolean,
    episodeLabel: Int?,
    loading: Boolean,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Button(
            onClick = model::openPlayer,
            enabled = detail != null && detail.episodes.isNotEmpty(),
            colors = ButtonDefaults.buttonColorsPrimary(color = COUITheme.colorScheme.primary, contentColor = COUITheme.colorScheme.onPrimary),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("open_player"),
        ) {
            Icon(COUIIcons.Play, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(text = when {
                    episodeLabel != null -> "立即播放 第 $episodeLabel 集"
                    detail != null -> "暂无可播放剧集"
                    loading -> "正在读取选集…"
                    else -> "暂时无法播放"
                },
                style = COUITheme.textStyles.bodyL.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        val accountState by accountModel.state.collectAsStateWithLifecycle()
        val busy = card.id in accountState.favoriteBusyIds
        val uncertain = card.id in accountState.favoriteUncertainIds
        val favoriteLabel = when {
            busy -> "正在同步收藏"
            uncertain -> "核对收藏状态"
            favorite -> "取消收藏"
            else -> "加入收藏"
        }
        val favoriteColor = if (favorite) COUITheme.colorScheme.primaryText else COUITheme.colorScheme.labelPrimary
        // The favorite toggle is one of the page's primary actions, so it is COUI's
        // Button (the library component for the ColorOS control), not a clickable
        // Surface: same fills, busy spinner and label; the 1.dp outline the Surface
        // carried is kept as a border over the Button's capsule.
        val favoriteHaptics = rememberAppHaptics()
        Button(
            onClick = { favoriteHaptics(AppHaptic.Tap); model.toggleFavorite(card) },
            enabled = !busy,
            colors = ButtonDefaults.buttonColors(
                color = if (favorite) COUITheme.colorScheme.containerRed else COUITheme.colorScheme.cardBackground,
                contentColor = favoriteColor,
            ),
            minWidth = ButtonDefaults.MinWidthSmall,
            minHeight = 48.dp,
            insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            modifier = Modifier
                .border(1.dp, COUITheme.colorScheme.divider, CircleShape)
                .testTag("favorite_toggle")
                .semantics { contentDescription = favoriteLabel },
        ) {
            // 图标 ↔ 转圈与收藏状态互换都走第十三轮的共享状态切换规格（StateSwap.kt），
            // 不再硬换；文字标签同档淡化。忙碌 / 核对 / 收藏三态与文案一字未动。
            AnimatedLoadingSwap(
                loading = busy,
                spinner = {
                    CircularProgressIndicator(
                        colors = ProgressIndicatorDefaults.loadingViewColors(
                            foregroundColor = favoriteColor, backgroundColor = Color.Transparent,
                        ),
                        strokeWidth = 2.dp,
                        size = 18.dp,
                    )
                },
                content = {
                    AnimatedIconSwap(favorite) { fav ->
                        Icon(
                            imageVector = if (fav) COUIIcons.FavoritesFill else COUIIcons.Favorites,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = if (fav) COUITheme.colorScheme.primaryText else COUITheme.colorScheme.labelPrimary,
                        )
                    }
                },
            )
            Spacer(Modifier.width(5.dp))
            AnimatedContent(
                targetState = if (uncertain) "核对" else if (favorite) "已收藏" else "收藏",
                transitionSpec = { fadeIn(AppMotion.stateFadeSpec()) togetherWith fadeOut(AppMotion.stateFadeSpec()) },
                label = "favoriteToggleLabel",
            ) { label ->
                Text(
                    text = label,
                    color = favoriteColor,
                    style = COUITheme.textStyles.bodyM,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/** 简介：三行折叠，超过 68 字给「展开 / 收起」。 */
@Composable
private fun DetailSummary(
    summary: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("简介",
                style = COUITheme.textStyles.headlineXS.copy(fontWeight = FontWeight.Bold),
                color = COUITheme.colorScheme.labelPrimary
            )
            if (summary.length > 68) {
                // COUI 第十九轮：COUI 无底色 TextButton，尺寸、内边距、字号、颜色沿用原手绘版本。
                TextButton(
                    text = if (expanded) "收起" else "展开",
                    onClick = onToggle,
                    modifier = Modifier.testTag("detail_summary_toggle"),
                    minWidth = 0.dp,
                    minHeight = 0.dp,
                    colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.primaryText),
                    insideMargin = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    textStyle = COUITheme.textStyles.bodyXS.copy(fontWeight = FontWeight.Medium),
                    materialBackdrop = false,
                )
            }
        }
        Text(text = summary,
            style = COUITheme.textStyles.bodyM.copy(lineHeight = 22.sp),
            color = COUITheme.colorScheme.labelSecondary,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 选集：范围 Tab、正序 / 倒序与 6 列网格。竖屏作为主列表的分节，横屏放进右栏列表，
 * 两种布局共用这一份实现（避免复制两份选集网格）。
 */
private fun LazyListScope.detailEpisodes(
    detail: DramaDetail,
    episodePosition: Int,
    range: Int,
    reverseOrder: Boolean,
    downloadedEpisodeIds: Set<String>,
    activeDownloadCount: Int,
    onRange: (Int) -> Unit,
    onToggleSort: () -> Unit,
    onPlay: (Int) -> Unit,
    onDownload: () -> Unit,
) {
    if (detail.episodes.isEmpty()) return
    val orderedIndices = if (reverseOrder) detail.episodes.indices.reversed() else detail.episodes.indices.toList()
    val ranges = orderedIndices.chunked(30)
    val currentRange = if (range in ranges.indices) range
    else ranges.indexOfFirst { episodePosition in it }.coerceAtLeast(0)

    item(key = "episode_header") {
        Row(
            // Placement spring only, no fades (round 15): the header and the
            // grid glide when a section appears above them, but a range/sort
            // switch swaps the rows' content hard — fading rows out and in at
            // the same grid slots would cross-fade two episode grids in the
            // same pixels, the exact double-exposure this round removes.
            modifier = Modifier.animateItem(
                fadeInSpec = null,
                placementSpec = AppMotion.springSpec(),
                fadeOutSpec = null,
            ).fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("选集",
                style = COUITheme.textStyles.headlineS.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                color = COUITheme.colorScheme.labelPrimary
            )
            // COUI 第二十轮（B5）：选集范围改用 COUI ChipTabRow（COUIChipTabLayout 胶囊 tab，自带横向
            // 滚动、边缘渐隐、点选被截断的胶囊会自动滚入视野）。只有一段时不显示，与原来一致。
            if (ranges.size > 1) {
                val rangeLabels = ranges.map { indices ->
                    "${detail.episodes[indices.first()].index}-${detail.episodes[indices.last()].index}"
                }
                ChipTabRow(
                    tabs = rangeLabels,
                    selectedTabIndex = currentRange,
                    onTabSelected = onRange,
                    modifier = Modifier.weight(1f).testTag("episode_ranges"),
                    // 头部行已有 16dp 页边距，胶囊不再叠库默认的 16dp 内缩。
                    horizontalPadding = 0.dp,
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
            if (detail.episodes.size > 1) {
                // COUI 第十九轮：COUI 无底色 Button（内容 lambda 放图标 + 文字），尺寸、间距、颜色沿用原值。
                Button(
                    onClick = onToggleSort,
                    modifier = Modifier.testTag("detail_episode_sort"),
                    minWidth = 0.dp,
                    minHeight = 0.dp,
                    colors = ButtonDefaults.buttonColors(color = Color.Transparent, disabledColor = Color.Transparent,
                        contentColor = COUITheme.colorScheme.labelSecondary),
                    insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    materialBackdrop = false,
                ) {
                    Icon(COUIIcons.Sort, null, Modifier.size(14.dp), tint = COUITheme.colorScheme.labelSecondary)
                    Spacer(Modifier.width(3.dp))
                    Text(if (reverseOrder) "倒序" else "正序",
                        style = COUITheme.textStyles.bodyXS,
                        color = COUITheme.colorScheme.labelSecondary
                    )
                }
            }
            val downloadLabel = when {
                activeDownloadCount > 0 -> "缓存中"
                downloadedEpisodeIds.isNotEmpty() -> "已下${downloadedEpisodeIds.size}"
                else -> "下载"
            }
            // 上游 #53 下载入口：与「正序/倒序」同一种 COUI 无底色按钮，主题色图标与文字。
            Button(
                onClick = onDownload,
                modifier = Modifier.testTag("detail_download"),
                minWidth = 0.dp,
                minHeight = 0.dp,
                colors = ButtonDefaults.buttonColors(color = Color.Transparent, disabledColor = Color.Transparent,
                    contentColor = COUITheme.colorScheme.primaryText),
                insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                materialBackdrop = false,
            ) {
                Icon(COUIIcons.Download, null, Modifier.size(14.dp), tint = COUITheme.colorScheme.primaryText)
                Spacer(Modifier.width(3.dp))
                Text(downloadLabel, style = COUITheme.textStyles.bodyXS, color = COUITheme.colorScheme.primaryText, maxLines = 1)
            }
        }
    }

    val activeIndices = ranges.getOrElse(currentRange) { emptyList() }
    items(activeIndices.chunked(6), key = { "ep_row_${it.first()}_$reverseOrder" }) { row ->
        Row(
            modifier = Modifier.animateItem(
                fadeInSpec = null,
                placementSpec = AppMotion.springSpec(),
                fadeOutSpec = null,
            ).fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            row.forEach { index ->
                val selected = episodePosition == index
                val cached = detail.episodes[index].id in downloadedEpisodeIds
                Surface(
                    onClick = { onPlay(index) },
                    shape = CircleShape,
                    color = if (selected) COUITheme.colorScheme.primary else COUITheme.colorScheme.container4,
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("episode_$index"),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "${detail.episodes[index].index}",
                            style = COUITheme.textStyles.bodyM,
                            color = if (selected) COUITheme.colorScheme.onPrimary else COUITheme.colorScheme.labelPrimary,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(vertical = 10.dp),
                        )
                        if (cached) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) OnOrange else StatusOk)
                            )
                        }
                    }
                }
            }
            repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/**
 * 海报原图全屏查看。COUI 没有全屏图片查看器：OverlayDialog / WindowDialog 都是带标题、
 * 摘要与按钮栏的定宽提示框（DialogDefaults.MaxWidth），装不下全屏原图，所以这里保留
 * androidx Dialog 只做全屏窗口宿主，窗口内的关闭按钮与文字已是 COUI 组件与 COUI 颜色；
 * 背景是盖在照片上的纯黑遮罩（照片面常暗，深浅主题下都保持黑色），不是 UI 配色。
 */
@Composable
private fun DetailPosterLightbox(url: String, title: String, wide: Boolean, onDismiss: () -> Unit) {
    // 上游：旋转时按横竖屏重建 Dialog，否则 window 的 decorFitsSystemWindows 不会跟着变。
    key(wide) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                // 横屏让遮罩铺到状态栏区域；竖屏保持原来的窗口内边距。
                decorFitsSystemWindows = !wide,
            ),
        ) {
            if (wide) {
                // 上游横屏：原图铺满、0.36 透黑底与状态栏压图一致，点任意位置关闭。
                val view = LocalView.current
                LaunchedEffect(Unit) {
                    (view.parent as? DialogWindowProvider)?.window?.setDimAmount(0f)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (wide) 0.36f else 0.92f))
                    .clickable(onClick = onDismiss)
                    .testTag("detail_poster_lightbox"),
                contentAlignment = Alignment.Center,
            ) {
                if (wide) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(AppMotion.ImageCrossfadeMillis).build(),
                        contentDescription = "$title 原图海报",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(AppMotion.ImageCrossfadeMillis).build(),
                            contentDescription = "$title 原图海报",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .clip(DramaPosterShape),
                        )
                        Text(text = "完整海报 · 点击任意位置关闭",
                            style = COUITheme.textStyles.bodyXS,
                            color = COUITheme.colorScheme.labelOnColor.copy(alpha = 0.72f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        material = false,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(16.dp)
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(COUITheme.colorScheme.labelOnColor.copy(alpha = 0.14f)),
                    ) {
                        Icon(COUIIcons.Close, contentDescription = "关闭原图", tint = COUITheme.colorScheme.labelOnColor)
                    }
                }
            }
        }
    }
}
/** 演员表: 横向头像行，点击演员展开简介；上游未返回数据时隐藏。 */
@Composable
internal fun CastSection(cast: List<CastMember>) {
    var expandedId by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("演员表",
            style = COUITheme.textStyles.headlineXS.copy(fontWeight = FontWeight.Bold),
            color = COUITheme.colorScheme.labelPrimary
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(cast, key = { it.id }) { member ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .width(68.dp)
                        .clickable(enabled = member.intro.isNotBlank()) {
                            expandedId = if (expandedId == member.id) null else member.id
                        },
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(COUITheme.colorScheme.container4)
                            .border(1.dp, COUITheme.colorScheme.divider, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (member.avatar.isNotBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current).data(member.avatar).crossfade(AppMotion.ImageCrossfadeMillis).build(),
                                contentDescription = member.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                            )
                        } else {
                            Text(member.name.take(1),
                                style = COUITheme.textStyles.headlineS.copy(fontWeight = FontWeight.SemiBold),
                                color = COUITheme.colorScheme.labelPrimary
                            )
                        }
                    }
                    Text(text = member.name,
                        style = COUITheme.textStyles.bodyXS.copy(fontWeight = FontWeight.SemiBold),
                        color = COUITheme.colorScheme.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(text = if (member.role.isBlank()) "演员" else "饰 ${member.role}",
                        style = COUITheme.textStyles.bodyXS.copy(fontSize = 11.sp),
                        color = COUITheme.colorScheme.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        val selected = cast.firstOrNull { it.id == expandedId }
        if (selected != null && selected.intro.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = COUITheme.colorScheme.cardBackground,
                border = BorderStroke(1.dp, COUITheme.colorScheme.divider),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(selected.name,
                        style = COUITheme.textStyles.bodyXS.copy(fontWeight = FontWeight.SemiBold),
                        color = COUITheme.colorScheme.primaryText
                    )
                    Text(selected.intro,
                        style = COUITheme.textStyles.bodyXS.copy(lineHeight = 19.sp),
                        color = COUITheme.colorScheme.labelSecondary
                    )
                }
            }
        }
    }
}
