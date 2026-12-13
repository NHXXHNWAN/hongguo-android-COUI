// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountViewModel
import com.hongguo.android.ui.coui.CouiLazyColumn
import com.hongguo.android.ui.coui.CouiLazyVerticalGrid
import com.hongguo.android.ui.coui.CouiPageScaffold
import com.hongguo.android.ui.coui.isWideWindow
import com.hongguo.android.ui.coui.mergedWith
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.ChipTab
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.EmptyState
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import java.util.Calendar

// 入口按钮 NewDramaCalendarEntryButton 用 COUI 版本，定义在 RankScreen.kt。

private enum class CalendarTab(val label: String) {
    TODAY("今日上新"),
    RECENT_14("近 14 天"),
    UPCOMING("即将上线"),
}

internal fun calendarLoadAheadOffset(feed: FeedState, lastVisibleIndex: Int): Int? =
    feed.nextOffset.takeIf { it > 0 && lastVisibleIndex >= 0 && shouldLoadAhead(feed, feed.items.lastIndex - lastVisibleIndex) }

private data class TodayCalendarStamp(val monthLabel: String, val dayLabel: String, val weekdayLabel: String)

private fun currentCalendarStamp(): TodayCalendarStamp {
    val cal = Calendar.getInstance()
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val weekday = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "周日"
        Calendar.MONDAY -> "周一"
        Calendar.TUESDAY -> "周二"
        Calendar.WEDNESDAY -> "周三"
        Calendar.THURSDAY -> "周四"
        Calendar.FRIDAY -> "周五"
        else -> "周六"
    }
    return TodayCalendarStamp("${month}月", day.toString().padStart(2, '0'), weekday)
}

/**
 * 新剧上新日历（上游整页，第二十一轮改 COUI）：fork 统一的 [CouiPageScaffold]（大标题折叠顶栏 + 顶栏凝光/模糊），
 * 顶栏右侧 COUI [IconButton] 刷新；顶栏下方是 COUI [ChipTab] 三段切换和 COUI Chip 类型行。
 * 列表/网格从顶栏下方滚过（contentPadding 取自脚手架）。原上游的暖红渐变头图、撕页日期徽标和滑块胶囊删除。
 */
@Composable
internal fun NewDramaCalendarScreen(
    model: HongguoViewModel,
    accountModel: AccountViewModel,
) {
    // COUI 第二十四轮：系统返回改由页面栈 NavDisplay 统一处理（预测性返回跟手），页内不再另挂 BackHandler。
    var tab by rememberSaveable { mutableStateOf(CalendarTab.TODAY) }
    var latestGenre by rememberSaveable { mutableStateOf("short_play") }
    var recentGenre by rememberSaveable { mutableStateOf("short_play") }
    val genre = if (tab == CalendarTab.RECENT_14) recentGenre else latestGenre
    val latestLabel = if (latestGenre == "short_play") CalendarTab.TODAY.label else "近 7 天上新"
    var feed by remember(tab, genre) { mutableStateOf(FeedState(loading = true)) }
    var loadJob by remember(tab, genre) { mutableStateOf<Job?>(null) }
    var loadGeneration by remember(tab, genre) { mutableIntStateOf(0) }
    val scope = key(tab, genre) { rememberCoroutineScope() }
    val gridState = key(tab, genre) { rememberLazyGridState() }
    val todayStamp = remember { currentCalendarStamp() }

    fun loadFeed(resumeOffset: Int? = null) {
        if (tab == CalendarTab.UPCOMING) return
        if (resumeOffset != null && (feed.loading || feed.loadingMore || resumeOffset != feed.nextOffset)) return
        val previous = if (resumeOffset == null) FeedState() else feed
        val offset = resumeOffset ?: 0
        val recent14 = tab == CalendarTab.RECENT_14
        if (resumeOffset == null) loadGeneration++
        loadJob?.cancel()
        feed = previous.copy(
            loading = previous.items.isEmpty(),
            loadingMore = previous.items.isNotEmpty(),
            error = null,
        )
        loadJob = scope.launch {
            try {
                val page = model.loadCalendarPage(genre, recent14, offset, previous.items.map { it.id })
                ensureActive()
                val merged = (previous.items + page.items).distinctBy { it.id }
                val hasNextPage = page.hasMore && page.nextOffset > offset && merged.size > previous.items.size
                val retry = page.retryNeeded || (page.hasMore && !hasNextPage)
                feed = FeedState(
                    items = merged,
                    hasMore = !retry && hasNextPage,
                    nextOffset = page.nextOffset.coerceAtLeast(offset),
                    error = if (retry) "暂时无法继续加载新剧，请重试" else null,
                    loaded = true,
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ensureActive()
                feed = feed.copy(loading = false, loadingMore = false, error = readableFailure(error, "加载新剧"))
            }
        }
    }

    LaunchedEffect(tab, genre) {
        loadFeed()
    }

    val colors = COUITheme.colorScheme
    val wideLayout = isWideLayout()
    val dayNumber = todayStamp.dayLabel.trimStart('0')
    CouiPageScaffold(
        title = "新剧上新日历",
        modifier = Modifier.fillMaxSize().testTag("new_drama_calendar_screen"),
        subtitle = "${todayStamp.monthLabel}${dayNumber}日 ${todayStamp.weekdayLabel} · 热剧排期抢先看",
        onBack = model::closeNewDramaCalendar,
        wide = isWideWindow(),
        actions = {
            if (tab != CalendarTab.UPCOMING) {
                IconButton(
                    onClick = { loadFeed() },
                    enabled = !feed.loading,
                    modifier = Modifier.testTag("calendar_refresh"),
                ) {
                    Icon(COUIIcons.Refresh, contentDescription = "刷新新剧", tint = colors.labelPrimary)
                }
            }
        },
        topBarBottomContent = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CalendarTab.entries.forEach { item ->
                        ChipTab(
                            selected = tab == item,
                            onClick = { tab = item },
                            label = if (item == CalendarTab.TODAY) latestLabel else item.label,
                            modifier = Modifier.testTag("calendar_tab_${item.name.lowercase()}"),
                        )
                    }
                }
                if (tab != CalendarTab.UPCOMING) {
                    Row(
                        modifier = Modifier.fillMaxWidth().selectableGroup(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DiscoverGenres.forEach { (key, label) ->
                            EditorialTagChip(label = label, selected = genre == key, tag = "calendar_genre_$key") {
                                if (tab == CalendarTab.TODAY) latestGenre = key else recentGenre = key
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        if (feed.items.isNotEmpty()) {
                            Text(
                                "已更新 ${feed.items.size} 部",
                                color = colors.labelSecondary,
                                style = COUITheme.textStyles.bodyXS,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        },
    ) { page ->
        if (tab == CalendarTab.UPCOMING) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                UpcomingCalendarContent(
                    model = model,
                    accountModel = accountModel,
                    modifier = Modifier.fillMaxSize().then(if (wideLayout) Modifier.widthIn(max = 780.dp) else Modifier),
                    contentPadding = page.contentPadding,
                )
            }
        } else {
            val columns = if (wideLayout) 5 else 3
            val showLead = tab == CalendarTab.TODAY && feed.items.isNotEmpty()
            val leadCard = if (showLead) feed.items.first() else null
            val gridCards = if (showLead) feed.items.drop(1) else feed.items

            LaunchedEffect(gridState, loadGeneration) {
                snapshotFlow {
                    val lastVisible = gridState.layoutInfo.visibleItemsInfo.maxOfOrNull { it.index } ?: -1
                    calendarLoadAheadOffset(feed, lastVisible)
                }.filterNotNull().distinctUntilChanged().collect { offset -> loadFeed(offset) }
            }
            CoverPreloadEffect(
                items = feed.items,
                lastVisibleIndex = { gridState.layoutInfo.visibleItemsInfo.maxOfOrNull { it.index } ?: -1 },
                totalItems = { gridState.layoutInfo.totalItemsCount },
            )
            CouiLazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                modifier = Modifier.fillMaxSize().testTag("calendar_grid"),
                contentPadding = page.contentPadding.mergedWith(PaddingValues(horizontal = 16.dp, vertical = 8.dp).plusNavClearance()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (feed.loading && feed.items.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), Alignment.Center) {
                            CircularProgressIndicator(size = 28.dp, strokeWidth = 2.5.dp)
                        }
                    }
                }
                if (!feed.loading && feed.error == null && feed.items.isEmpty() && feed.loaded) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyPrompt(
                            title = when {
                                tab == CalendarTab.RECENT_14 -> "近 14 天暂无新剧数据"
                                genre == "short_play" -> "今日暂未发现新上架短剧"
                                else -> "近 7 天暂无上新"
                            },
                            subtitle = "可以切换其他分类，或点击右上角刷新。",
                        )
                    }
                }
                if (leadCard != null) {
                    item(key = "calendar_lead_${leadCard.id}", span = { GridItemSpan(maxLineSpan) }) {
                        CalendarFeaturedLeadCard(
                            card = leadCard,
                            badge = if (genre == "short_play") "今日首推" else "近期首推",
                            onOpen = { model.openDrama(leadCard) },
                            onPlay = { model.playDrama(leadCard) },
                        )
                    }
                    if (gridCards.isNotEmpty()) {
                        item(key = "calendar_more_heading", span = { GridItemSpan(maxLineSpan) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = if (genre == "short_play") "更多新上架剧集" else "更多近期新剧",
                                    color = colors.labelPrimary,
                                    style = COUITheme.textStyles.bodyL,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                )
                                Text("按上新时间", color = colors.labelSecondary, style = COUITheme.textStyles.bodyXS)
                            }
                        }
                    }
                } else if (tab == CalendarTab.RECENT_14 && gridCards.isNotEmpty()) {
                    item(key = "calendar_recent_heading", span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            EditorialBadge("近 14 天热新", colors.primary.copy(alpha = 0.12f), contentColor = colors.primaryText)
                            HorizontalDivider(Modifier.weight(1f))
                        }
                    }
                }
                itemsIndexed(gridCards, key = { _, card -> card.id }) { index, card ->
                    EditorialPosterTile(
                        card = card,
                        tag = "calendar_item_${card.id}",
                        topBadge = if (tab == CalendarTab.TODAY && index < 3) "NEW" else null,
                    ) { model.openDrama(card) }
                }
                if (feed.loadingMore) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), Alignment.Center) {
                            CircularProgressIndicator(size = 22.dp, strokeWidth = 2.dp)
                        }
                    }
                }
                feed.error?.let { err ->
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        FailurePanel(err, onRetry = { loadFeed(feed.nextOffset) }, tag = "calendar_retry")
                    }
                }
                if (feed.loaded && feed.items.isNotEmpty() && !feed.hasMore && !feed.loadingMore && feed.error == null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            "已显示全部新剧",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).testTag("calendar_end"),
                            color = colors.labelSecondary,
                            style = COUITheme.textStyles.bodyXS,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/** 今日首推卡：可点 COUI [Card]，徽标是 COUI TagView，「立即看」是 COUI 主色 [Button]。 */
@Composable
private fun CalendarFeaturedLeadCard(
    card: DramaCard,
    badge: String,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(12.dp),
        onClick = onOpen,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Cover(card.cover, Modifier.width(86.dp).aspectRatio(DramaPosterRatio), ContentScale.Crop) {
                EditorialBadge(badge, colors.primary, Modifier.align(Alignment.TopStart).padding(6.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (card.episodeCount > 0) {
                    EditorialBadge("全 ${card.episodeCount} 集", colors.primary.copy(alpha = 0.12f), contentColor = colors.primaryText)
                }
                Text(
                    text = card.title,
                    color = colors.labelPrimary,
                    style = COUITheme.textStyles.bodyL,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (card.summary.isNotBlank()) {
                    Text(
                        text = card.summary,
                        color = colors.labelSecondary,
                        style = COUITheme.textStyles.bodyXS,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = onPlay,
                    modifier = Modifier.padding(top = 2.dp),
                    minWidth = 0.dp,
                    minHeight = 34.dp,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    materialBackdrop = false,
                ) {
                    Icon(COUIIcons.Play, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(14.dp))
                    Text(
                        "立即看",
                        modifier = Modifier.padding(start = 4.dp),
                        color = colors.onPrimary,
                        style = COUITheme.textStyles.buttonM,
                    )
                }
            }
        }
    }
}

/**
 * 「我的预约」排期列表：COUI 列表 + COUI [Card]。未登录时是 COUI [EmptyState]（带「登录红果账号」动作）。
 * [header] 放在列表首项（即将上线页的切换行），[contentPadding] 是页面骨架给的安全区。
 */
@Composable
internal fun UpcomingScheduleList(
    account: com.hongguo.account.AccountState,
    accountModel: AccountViewModel,
    onOpenDrama: (DramaCard) -> Unit,
    onOpenAccount: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    header: LazyListScope.() -> Unit = {},
) {
    val colors = COUITheme.colorScheme
    val signedIn = account.sessionStatus == AccountSessionStatus.LOGGED_IN
    val upcoming = if (!signedIn) emptyList() else account.reservations
        .filter { it.card.id !in account.reservationOnlineIds }
        .sortedWith(compareBy<LibraryEntry>({ if (it.updatedAt > 0L) 0 else 1 }, { it.updatedAt }))
    val online = if (!signedIn) emptyList() else account.reservations.filter { it.card.id in account.reservationOnlineIds }
    val grouped = upcoming.groupBy { entry ->
        releaseDateHeading(account.reservationReleaseTexts[entry.card.id].orEmpty(), entry.updatedAt)
    }

    CouiLazyColumn(
        modifier = modifier.fillMaxWidth().testTag(if (signedIn) "calendar_upcoming_list" else "calendar_upcoming_signed_out"),
        contentPadding = contentPadding.mergedWith(PaddingValues(horizontal = 16.dp, vertical = 8.dp).plusNavClearance()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        header()
        if (!signedIn) {
            item(key = "signed_out") {
                EmptyState(
                    title = "登录后查看预约上线排期",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 32.dp),
                    subtitle = "连接红果账号后，将自动同步你在官方和本机预约的待上线新剧及预计上线日期。",
                    actionText = "登录红果账号",
                    onActionClick = onOpenAccount,
                )
            }
            return@CouiLazyColumn
        }
        account.reservationsError?.let { err ->
            item { AccountNotice(err, "重试", onRefresh, !account.busy, "calendar_upcoming_error") }
        }
        if (upcoming.isEmpty() && online.isEmpty() && account.reservationsError == null) {
            item {
                EmptyPrompt(
                    title = if (account.busy) "正在同步预约排期…" else "暂无预约中的新剧",
                    subtitle = "在剧集详情页的相关待上线作品中预约后，这里会按上线时间自动排期展示。",
                )
            }
        }
        if (online.isNotEmpty()) {
            item(key = "heading_online") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(8.dp).background(colors.success, CircleShape))
                    Text(
                        "已上线 · 可立即观看",
                        color = colors.labelPrimary,
                        style = COUITheme.textStyles.bodyL,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    EditorialBadge("${online.size} 部", colors.success.copy(alpha = 0.14f), contentColor = colors.success)
                }
            }
            items(online, key = { "online_${it.card.id}" }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(10.dp),
                    onClick = { onOpenDrama(entry.card) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Cover(entry.card.cover, Modifier.width(56.dp).aspectRatio(DramaPosterRatio), ContentScale.Crop)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                entry.card.title,
                                color = colors.labelPrimary,
                                style = COUITheme.textStyles.bodyM,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (entry.card.episodeCount > 0) {
                                Text("全 ${entry.card.episodeCount} 集", color = colors.labelSecondary, style = COUITheme.textStyles.caption)
                            }
                            Text(
                                "已上线 · 点击立即观看",
                                color = colors.success,
                                style = COUITheme.textStyles.bodyXS,
                                fontWeight = FontWeight.SemiBold,
                            )
                            CancelReservationButton(entry.card, account, accountModel)
                        }
                        TextButton(
                            text = "去观看",
                            onClick = { onOpenDrama(entry.card) },
                            minWidth = 0.dp,
                            minHeight = 32.dp,
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            textStyle = COUITheme.textStyles.buttonM,
                            materialBackdrop = false,
                        )
                    }
                }
            }
        }
        grouped.forEach { (heading, entries) ->
            item(key = "heading_$heading") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(8.dp).background(colors.primary, CircleShape))
                    Text(
                        heading,
                        color = colors.labelPrimary,
                        style = COUITheme.textStyles.bodyL,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text("${entries.size} 部", color = colors.labelSecondary, style = COUITheme.textStyles.bodyXS)
                }
            }
            items(entries, key = { "upcoming_${heading}_${it.card.id}" }) { entry ->
                val label = releaseLabel(account.reservationReleaseTexts[entry.card.id].orEmpty(), entry.updatedAt)
                    .ifEmpty { "待公布上线时间" }
                val (topStamp, bottomStamp) = parseScheduleTearOff(label)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    insideMargin = PaddingValues(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ScheduleTearOffBadge(topLabel = topStamp, bottomLabel = bottomStamp, highlighted = bottomStamp == "明日" || bottomStamp == "今日")
                        Cover(entry.card.cover, Modifier.width(52.dp).aspectRatio(DramaPosterRatio), ContentScale.Crop)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                entry.card.title,
                                color = colors.labelPrimary,
                                style = COUITheme.textStyles.bodyM,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                label,
                                color = colors.primaryText,
                                style = COUITheme.textStyles.bodyXS,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            CancelReservationButton(entry.card, account, accountModel)
                        }
                    }
                }
            }
        }
    }
}
