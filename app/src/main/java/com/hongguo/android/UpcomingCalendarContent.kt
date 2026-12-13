package com.hongguo.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountViewModel
import com.hongguo.account.protocol.UpcomingRankEntry
import com.hongguo.android.ui.coui.CouiLazyColumn
import com.hongguo.android.ui.coui.mergedWith
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.ChipTab
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Pin
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class UpcomingBoardState(
    val entries: List<UpcomingRankEntry> = emptyList(),
    val page: Int = 0,
    val totalPages: Int = 0,
    val loading: Boolean = false,
    val error: String? = null,
    val failedPage: Int = 1,
) {
    val hasMore: Boolean get() = page > 0 && page < totalPages
}

private val MonthDayCnRegex = Regex("(\\d{1,2})\\s*月\\s*(\\d{1,2})\\s*[日号]?")
private val MonthDaySepRegex = Regex("(?:\\d{4}[-/.])?(\\d{1,2})[-/.](\\d{1,2})")
private val MonthOnlyRegex = Regex("(\\d{1,2})\\s*月")

/** Extracts a compact two-line tear-off calendar stamp from a schedule string. */
internal fun parseScheduleTearOff(text: String): Pair<String, String> {
    val trimmed = text.trim()
    if (trimmed.contains("明天") || trimmed.contains("明日")) return "即将" to "明日"
    if (trimmed.contains("今天") || trimmed.contains("今日")) return "即将" to "今日"
    if (trimmed.contains("后天")) return "即将" to "后天"
    MonthDayCnRegex.find(trimmed)?.let { m ->
        return "${m.groupValues[1].toIntOrNull() ?: m.groupValues[1]}月" to m.groupValues[2].padStart(2, '0')
    }
    MonthDaySepRegex.find(trimmed)?.let { m ->
        val month = m.groupValues[1].toIntOrNull()
        val day = m.groupValues[2].toIntOrNull()
        if (month != null && month in 1..12 && day != null && day in 1..31) {
            return "${month}月" to day.toString().padStart(2, '0')
        }
    }
    MonthOnlyRegex.find(trimmed)?.let { m ->
        return "${m.groupValues[1].toIntOrNull() ?: m.groupValues[1]}月" to "待定"
    }
    return "排期" to "待定"
}

/**
 * 日历撕页小徽标（COUI 没有对应组件，C 类自绘保留）：配色改用 COUI 主题——高亮（今日/明日）时
 * 页眉是主题主色、数字是 primaryText；平时页眉是 container8、描边是 divider。
 */
@Composable
internal fun ScheduleTearOffBadge(
    topLabel: String,
    bottomLabel: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = COUITheme.colorScheme
    Column(
        modifier = modifier
            .width(46.dp)
            .clip(TearOffShape)
            .border(1.dp, if (highlighted) colors.primary.copy(alpha = 0.45f) else colors.divider, TearOffShape)
            .background(colors.card),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (highlighted) colors.primary else colors.container8)
                .padding(vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = topLabel,
                color = if (highlighted) colors.onPrimary else colors.labelSecondary,
                style = COUITheme.textStyles.caption,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = bottomLabel,
                color = if (highlighted) colors.primaryText else colors.labelPrimary,
                style = COUITheme.textStyles.bodyM,
                fontWeight = FontWeight.Black,
                maxLines = 1,
            )
        }
    }
}

private val TearOffShape = RoundedCornerShape(12.dp)

/**
 * 「即将上线」页：官方预约榜 / 我的预约。两个列表都放进页面的 COUI 骨架里（[contentPadding] 来自
 * CouiPageScaffold，列表从顶栏下方滚过，顶栏可以模糊它），切换行作为列表首项。
 */
@Composable
internal fun UpcomingCalendarContent(
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var showMine by rememberSaveable { mutableStateOf(false) }
    var board by remember { mutableStateOf(UpcomingBoardState()) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val account by accountModel.state.collectAsStateWithLifecycle()
    val signedIn = account.sessionStatus == AccountSessionStatus.LOGGED_IN

    fun load(page: Int) {
        if (board.loading) return
        val previous = board
        board = previous.copy(loading = true, error = null)
        scope.launch {
            try {
                val result = model.loadCalendarUpcoming(page)
                val entries = if (page == 1) result.entries else previous.entries + result.entries
                board = UpcomingBoardState(entries.distinctBy { it.series.id }, result.page, result.totalPages)
                if (page == 1) listState.scrollToItem(0)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                board = previous.copy(loading = false, error = readableFailure(error, "加载预约榜"), failedPage = page)
            }
        }
    }

    LaunchedEffect(showMine) {
        if (!showMine && board.page == 0 && board.error == null) load(1)
    }
    LaunchedEffect(showMine, signedIn) {
        if (showMine && signedIn && !account.busy) accountModel.refresh()
    }

    val header: LazyListScope.() -> Unit = {
        item(key = "upcoming_board_tabs") {
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChipTab(
                    selected = !showMine,
                    onClick = { showMine = false },
                    label = "官方预约榜",
                    modifier = Modifier.testTag("calendar_official_upcoming"),
                    materialEffect = false,
                )
                val myCount = account.reservations.size
                ChipTab(
                    selected = showMine,
                    onClick = { showMine = true },
                    label = if (signedIn && myCount > 0) "我的预约 ($myCount)" else "我的预约",
                    modifier = Modifier.testTag("calendar_my_upcoming"),
                    materialEffect = false,
                )
                Spacer(Modifier.weight(1f))
                if (!showMine) {
                    IconButton(
                        onClick = { load(1) },
                        enabled = !board.loading,
                        modifier = Modifier.testTag("calendar_refresh_official_upcoming"),
                        material = false,
                    ) {
                        Icon(
                            COUIIcons.Refresh,
                            "刷新官方预约榜",
                            tint = COUITheme.colorScheme.labelSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else if (signedIn) {
                    TextButton(
                        text = if (account.busy) "同步中…" else "同步预约",
                        onClick = accountModel::refresh,
                        enabled = !account.busy,
                        modifier = Modifier.testTag("calendar_sync_reservations"),
                        minWidth = 0.dp,
                        minHeight = 36.dp,
                        colors = ButtonDefaults.textButtonColorsBorderless(),
                        insideMargin = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        textStyle = COUITheme.textStyles.buttonM,
                        materialBackdrop = false,
                    )
                }
            }
        }
    }

    Box(modifier.fillMaxWidth()) {
        if (showMine) {
            UpcomingScheduleList(
                account = account,
                accountModel = accountModel,
                onOpenDrama = model::openDrama,
                onOpenAccount = { model.selectTab(AppTab.ACCOUNT) },
                onRefresh = accountModel::refresh,
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
                header = header,
            )
        } else {
            CouiLazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().testTag("calendar_official_upcoming_list"),
                contentPadding = contentPadding.mergedWith(PaddingValues(horizontal = 16.dp, vertical = 8.dp).plusNavClearance()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                header()
                itemsIndexed(board.entries, key = { _, entry -> entry.series.id }) { index, entry ->
                    OfficialUpcomingRow(
                        entry = entry,
                        showConnector = index < board.entries.lastIndex,
                        reservationAction = {
                            if (signedIn) account.reservationCard(entry.series.id)?.let {
                                CancelReservationButton(it, account, accountModel)
                            }
                        },
                    )
                }
                when {
                    board.loading -> item { LoadAheadFooter("calendar_official_upcoming_loading") }
                    board.error != null -> item(key = "retry") {
                        board.error?.let { FailurePanel(it, onRetry = { load(board.failedPage) }) }
                    }
                    board.hasMore -> item(key = "next_page") {
                        LaunchedEffect(board.page) { load(board.page + 1) }
                        LoadAheadFooter("calendar_official_upcoming_loading_more")
                    }
                    board.page > 0 && board.entries.isEmpty() -> item {
                        EmptyPrompt("暂无待上线作品", "可以刷新榜单或稍后查看。")
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialUpcomingRow(
    entry: UpcomingRankEntry,
    showConnector: Boolean,
    reservationAction: @Composable () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val series = entry.series
    val publishText = entry.expectedPublishText.ifBlank { "待公布上线时间" }
    val (topStamp, bottomStamp) = parseScheduleTearOff(publishText)
    val highlighted = bottomStamp == "明日" || bottomStamp == "今日"
    val tagTokens = series.tags
        .split("·", "/", "、", ",", "，", " ")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .take(2)

    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 左侧撕页日期 + 时间轴连线（自绘，颜色取 COUI divider）
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScheduleTearOffBadge(topLabel = topStamp, bottomLabel = bottomStamp, highlighted = highlighted)
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .weight(1f)
                        .padding(top = 6.dp)
                        .clip(CircleShape)
                        .background(colors.divider),
                )
            }
        }

        // 右侧排期卡：COUI Card
        Card(
            modifier = Modifier.weight(1f),
            cornerRadius = 16.dp,
            insideMargin = PaddingValues(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Cover(series.cover, Modifier.width(62.dp).aspectRatio(DramaPosterRatio), ContentScale.Crop) {
                    if (entry.rank in 1..3) {
                        EditorialBadge(
                            "TOP${entry.rank}",
                            editorialRankMedalColor(entry.rank),
                            Modifier.align(Alignment.TopStart).padding(4.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = series.title,
                        color = colors.labelPrimary,
                        style = COUITheme.textStyles.bodyM,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (tagTokens.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            tagTokens.forEach { token ->
                                EditorialBadge(token, colors.container8, contentColor = colors.labelSecondary)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = publishText,
                            color = colors.primaryText,
                            style = COUITheme.textStyles.bodyXS,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (entry.subscribeText.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(COUIIcons.Pin, contentDescription = null, tint = colors.labelSecondary, modifier = Modifier.size(12.dp))
                                Text(
                                    entry.subscribeText,
                                    color = colors.labelSecondary,
                                    style = COUITheme.textStyles.caption,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    reservationAction()
                }
            }
        }
    }
}
