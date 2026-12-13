package com.hongguo.android

import com.hongguo.android.ui.AppMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.CouiLazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongguo.account.AccountViewModel
import com.hongguo.android.ui.coui.CouiPageScaffold
import com.hongguo.android.ui.coui.mergedWith
import com.hongguo.android.ui.coui.CouiTopBarStyle
import com.hongguo.android.ui.coui.isWideWindow
import com.hongguo.android.ui.coui.panelBlur
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.TabRow
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Edit
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Sort
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.cardListPositionOf
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.theme.COUITheme
import java.util.Locale

@Composable
internal fun LibraryScreen(state: HongguoUiState, model: HongguoViewModel, accountModel: AccountViewModel) {
    CinemaChaseScreen(state = state, model = model, accountModel = accountModel, rootTag = "library_screen")
}

@Composable
internal fun LibraryManageButton(managing: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.testTag("library_manage")) {
        Icon(
            imageVector = if (managing) COUIIcons.Ok else COUIIcons.Edit,
            contentDescription = if (managing) "完成管理" else "管理片单",
            tint = COUITheme.colorScheme.labelPrimary,
        )
    }
}

/**
 * 收藏和观看历史页。
 * [CouiPageScaffold] + SettingsHome 可折叠大标题，收藏 / 历史是 COUI [TabRow]，
 * 继续观看与海报墙是分组卡片。
 */
@Composable
internal fun CinemaChaseScreen(
    state: HongguoUiState,
    model: HongguoViewModel,
    accountModel: AccountViewModel,
    rootTag: String = "library_screen",
) {
    val history = state.tab == AppTab.HISTORY
    val kind = if (history) "history" else "favorites"
    val activeEntries = if (history) state.history else remember(state.chaseFavorites) { state.chaseFavorites.map { it.entry } }
    val canManage = activeEntries.isNotEmpty() || (!history && state.history.isNotEmpty())
    val canClear = if (history) activeEntries.isNotEmpty() else state.historyOwnerId == null && state.favorites.isNotEmpty()

    var managing by rememberSaveable(state.tab, state.historyOwnerId) { mutableStateOf(false) }
    // 上游 1565f23：收藏 / 历史的标签顺序可调，排在首位的是进入片单时的默认页。
    val order = state.libraryTabOrder
    var showTabOrder by rememberSaveable { mutableStateOf(false) }
    var confirmClear by rememberSaveable(kind, state.historyOwnerId) { mutableStateOf(false) }
    val account by accountModel.state.collectAsStateWithLifecycle()
    val owner = accountModel.ownerKey
    var accountAction by rememberSaveable(state.tab) { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(canManage) { if (!canManage) managing = false }
    LaunchedEffect(canClear) { if (!canClear) confirmClear = false }
    LaunchedEffect(owner) {
        if (accountAction?.first != owner) accountAction = null
    }

    val historyById = remember(state.history) { state.history.associateBy { it.card.id } }
    val wide = isWideLayout()
    val columns = if (wide) 6 else 3

    CouiPageScaffold(
        title = "片单",
        modifier = Modifier.fillMaxSize().testTag(rootTag),
        topBarStyle = CouiTopBarStyle.Section,
        wide = isWideWindow(),
        actions = {
            if (!managing) IconButton(onClick = { showTabOrder = true }, modifier = Modifier.testTag("library_tab_order")) {
                Icon(COUIIcons.Sort, "调整标签顺序", tint = COUITheme.colorScheme.labelPrimary)
            }
            if (canManage) LibraryManageButton(managing) { managing = !managing }
        },
        topBarBottomContent = {
            Column(Modifier.fillMaxWidth()) {
                val tabHaptics = rememberAppHaptics()
                TabRow(
                    tabs = order.tabs.map { if (it == AppTab.HISTORY) "历史" else "收藏" },
                    selectedTabIndex = order.indexOf(if (history) AppTab.HISTORY else AppTab.FAVORITES),
                    onTabSelected = { tabHaptics(AppHaptic.Tap); model.selectTab(order.tabAt(it)) },
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 4.dp)
                        .testTag("library_tabs"),
                )
                if (managing && canClear) {
                    TextButton(
                        text = if (history) "清空历史" else "清空收藏",
                        onClick = { confirmClear = true },
                        minHeight = 44.dp,
                        modifier = Modifier.align(Alignment.End).padding(end = 16.dp).testTag("clear_$kind"),
                    )
                }
                accountAction?.takeIf { it.first == owner }?.let { (actionOwner, id) ->
                    val busy = id in account.favoriteBusyIds
                    val uncertain = id in account.favoriteUncertainIds
                    val message = when {
                        busy -> "正在同步收藏…"
                        uncertain -> account.message ?: "本次收藏变更尚未确认。"
                        else -> account.message
                    }
                    if (message != null) {
                        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            AccountNotice(message, when {
                                busy -> null
                                uncertain -> "核对状态"
                                else -> "知道了"
                            }, onAction = {
                                if (actionOwner == accountModel.ownerKey) {
                                    if (uncertain) {
                                        accountModel.resolveFavorite(id)
                                    } else {
                                        accountAction = null
                                        accountModel.consumeMessage()
                                    }
                                }
                            }, enabled = !busy, tag = "chase_favorite_feedback")
                        }
                    }
                }
            }
        },
    ) { scope ->
        val itemPrefix = if (history) "history" else "favorite"
        val error = state.libraryError ?: if (history) state.historyError else state.chaseFavoritesError
        CouiLazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("${kind}_list"),
            contentPadding = scope.contentPadding.mergedWith(PaddingValues(bottom = 24.dp)).plusNavClearance(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (error != null) {
                item(key = "storage_error") {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        FailurePanel(error, model::reloadLibrary, "${kind}_storage_retry")
                    }
                }
            }

            // Continue-watching carousel on the favorites tab
            if (!history && state.history.isNotEmpty()) {
                item(key = "resume_header") {
                    PreferenceCategory(title = "继续观看")
                }
                item(key = "resume_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.history.take(8), key = { "resume_${it.card.id}" }) { entry ->
                            TheaterResumeCard(
                                entry = entry,
                                managing = managing,
                                onOpen = { model.openLibrary(entry) },
                                onRemove = { model.removeHistory(entry.card.id) },
                            )
                        }
                    }
                }
            }

            // Section header for the poster wall
            item(key = "wall_header") {
                PreferenceCategory(
                    title = if (history) "全部看过（${activeEntries.size}）" else "全部收藏（${activeEntries.size}）",
                    endWidget = {
                        if (managing && history) {
                            Text("从本设备移除", color = COUITheme.colorScheme.primaryText,
                                style = COUITheme.textStyles.tag)
                        }
                    },
                )
            }

            if (activeEntries.isEmpty() && error == null) {
                item(key = "empty") {
                    if (!history && account.busy && state.historyOwnerId != null) {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            AccountNotice("正在同步收藏…", tag = "chase_favorites_loading")
                        }
                    } else if (!history && state.history.isNotEmpty()) {
                        // Compact refined card when user already has continue-watching items above
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            cornerRadius = 18.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(COUITheme.colorScheme.containerRed),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(COUIIcons.Favorites, null, Modifier.size(20.dp), tint = COUITheme.colorScheme.primary)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("还没有收藏的剧集", color = COUITheme.colorScheme.labelPrimary,
                                        style = COUITheme.textStyles.bodyM, fontWeight = FontWeight.SemiBold)
                                    Text("在短剧详情页点星标收藏，喜欢的故事会留在海报墙中。",
                                        color = COUITheme.colorScheme.labelSecondary,
                                        style = COUITheme.textStyles.bodyXS)
                                }
                            }
                        }
                    } else {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            EmptyPrompt(
                                title = if (history) "还没有观看记录" else "还没有收藏的剧集",
                                subtitle = if (history) "开始播放后，这里会记住集数和进度。"
                                else "在剧集详情或播放器中点收藏，喜欢的故事就会留在这里。",
                            )
                        }
                    }
                }
            }

            // Three posters per row in portrait, six in landscape.
            itemsIndexed(activeEntries.chunked(columns), key = { _, row -> "${kind}_row_${row.first().card.id}" }) { rowIndex, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem(fadeInSpec = AppMotion.fadeSpec(), placementSpec = AppMotion.offsetSpring(), fadeOutSpec = AppMotion.fadeSpec())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEachIndexed { column, entry ->
                        val index = rowIndex * columns + column
                        val favorite = if (history) null else state.chaseFavorites[index]
                        val progressEntry = if (history) entry else historyById[entry.card.id] ?: entry
                        CinemaPosterTile(
                            entry = entry,
                            progressEntry = progressEntry,
                            isHistory = history,
                            managing = managing,
                            itemTag = "${itemPrefix}_item_$index",
                            removeTag = "${itemPrefix}_remove_$index",
                            modifier = Modifier.weight(1f),
                            onOpen = { model.openLibrary(entry) },
                            onRemove = {
                                if (favorite == null) {
                                    model.removeHistory(entry.card.id)
                                } else if (owner == accountModel.ownerKey) {
                                    if (favorite.inAccount && owner != null) {
                                        accountModel.consumeMessage()
                                        accountAction = owner to entry.card.id
                                    }
                                    model.removeFavorite(entry.card)
                                }
                            },
                        )
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        if (confirmClear && canClear) LocalClearDialog(history, model) { confirmClear = false }
        if (showTabOrder) LibraryTabOrderDialog(order, onDismiss = { showTabOrder = false }) { next ->
            showTabOrder = false
            if (next != order) model.setLibraryTabOrder(next)
        }
    }
}

/**
 * 影院风继续观看卡：深色底板是刻意保留的品牌深色（亮 / 暗主题下都保持深色，
 * 才能衬出海报上的白字），不是主题色——因此底色 hex 0xFF2B1814 保留；
 * 卡内的白字 / 白色半透明遮罩、黑色半透明遮罩同样是海报上的可读性遮罩，
 * 不是 UI 主题色，保留 Color.White / Color.Black 的 alpha 用法。
 */
@Composable
private fun TheaterResumeCard(
    entry: LibraryEntry,
    managing: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val ep = entry.episodeIndex.coerceAtLeast(1)
    val pct = if (entry.card.episodeCount > 0) {
        ((ep.toFloat() / entry.card.episodeCount).coerceIn(0.01f, 1f) * 100).toInt()
    } else null
    val colors = COUITheme.colorScheme
    Card(
        modifier = Modifier.width(264.dp).testTag("chase_resume_${entry.card.id}"),
        insideMargin = PaddingValues(10.dp),
        onClick = onOpen,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Cover(entry.card.cover, Modifier.width(80.dp).aspectRatio(DramaPosterRatio))
            Column(
                modifier = Modifier.weight(1f).heightIn(min = 112.dp).padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.container4)
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = entry.completedCaption ?: "接着看 · 第 $ep 集",
                            color = colors.labelPrimary,
                            style = COUITheme.textStyles.tag,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (managing) {
                        // COUI 第二十轮（B8）：管理模式的移除钮改 COUI IconButton（扁平、无材质，底色沿用
                        // containerSolid，26dp 圆与 15dp 图标不变；按压反馈换成 COUI 的）。
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .size(26.dp)
                                .semantics { contentDescription = "从本设备移除《${entry.card.title}》的观看记录" },
                            material = false,
                            backgroundColor = colors.containerSolid,
                            cornerRadius = 13.dp,
                            minWidth = 26.dp,
                            minHeight = 26.dp,
                        ) {
                            Icon(COUIIcons.Close, null, Modifier.size(15.dp), tint = colors.labelSecondary)
                        }
                    } else if (pct != null) {
                        Text(
                            text = "$pct%",
                            color = colors.labelSecondary,
                            style = COUITheme.textStyles.tag,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = entry.card.title,
                            color = colors.labelPrimary,
                            style = COUITheme.textStyles.bodyL,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(COUIIcons.Play, null, Modifier.size(18.dp), tint = colors.onPrimary)
                        }
                    }
                    WatchProgress(
                        entry = entry,
                        track = colors.container12,
                        fill = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CinemaPosterTile(
    entry: LibraryEntry,
    progressEntry: LibraryEntry,
    isHistory: Boolean,
    managing: Boolean,
    itemTag: String,
    removeTag: String,
    modifier: Modifier,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val badgeText = progressEntry.completedCaption ?: when {
        progressEntry.episodeIndex > 0 && entry.card.episodeCount > 0 ->
            "看至 ${progressEntry.episodeIndex}/${entry.card.episodeCount} 集"
        progressEntry.episodeIndex > 0 ->
            "第 ${progressEntry.episodeIndex} 集 · ${libraryPositionLabel(progressEntry.positionMs)}"
        entry.card.episodeCount > 0 ->
            "全 ${entry.card.episodeCount} 集"
        else -> "查看剧集"
    }
    val showBar = isHistory || progressEntry.episodeIndex > 0

    Column(
        modifier = modifier
            .clickable(role = Role.Button, onClick = onOpen)
            .testTag(itemTag),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Cover(entry.card.cover, Modifier.fillMaxWidth().aspectRatio(DramaPosterRatio)) {
            // 海报底部渐变遮罩：保证白字在任何海报上都可读，是图片上的遮罩不是 UI 主题色，保留黑色 alpha。
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)))),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 6.dp, end = 6.dp, bottom = if (showBar) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeText,
                    color = Color.White.copy(alpha = 0.94f),
                    style = COUITheme.textStyles.tag,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (showBar) {
                WatchProgress(
                    entry = progressEntry,
                    track = Color.White.copy(alpha = 0.3f),
                    fill = COUITheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
            if (managing) {
                RemoveBadge(
                    description = if (isHistory) "从本设备移除《${entry.card.title}》的观看记录" else "取消收藏《${entry.card.title}》",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag(removeTag),
                    onClick = onRemove,
                )
            }
        }
        Text(
            text = entry.card.title,
            color = COUITheme.colorScheme.labelPrimary,
            style = COUITheme.textStyles.bodyS,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal val LibraryEntry.completedCaption: String?
    get() = when {
        seriesCompleted -> "已看完"
        completed && episodeIndex in 1 until card.episodeCount -> "接着看第 ${episodeIndex + 1} 集"
        completed && episodeIndex > 0 -> "第 $episodeIndex 集已看完"
        else -> null
    }

private fun entryCaption(entry: LibraryEntry) = entry.completedCaption ?: when {
    entry.episodeIndex > 0 -> "第${entry.episodeIndex}集 · ${libraryPositionLabel(entry.positionMs)}"
    entry.card.episodeCount > 0 -> "${entry.card.episodeCount} 集"
    else -> "查看剧集"
}

/** One poster of the three-across library grid, shared by cloud lists and sub-pages. */
@Composable
internal fun LibraryPosterCell(
    entry: LibraryEntry,
    caption: String?,
    tag: String,
    modifier: Modifier,
    enabled: Boolean = true,
    showProgress: Boolean = false,
    onOpen: () -> Unit,
    badge: @Composable BoxScope.() -> Unit = {},
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier
            .clickable(enabled = enabled, role = Role.Button, onClick = onOpen)
            .testTag(tag),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Cover(entry.card.cover, Modifier.fillMaxWidth().aspectRatio(DramaPosterRatio)) {
            // 海报底部进度条：轨道是海报上的白色半透明，填充用 COUI primary。
            if (showProgress) WatchProgress(entry, track = Color.White.copy(alpha = .3f),
                fill = COUITheme.colorScheme.primary, modifier = Modifier.align(Alignment.BottomCenter))
            badge()
        }
        Text(entry.card.title, color = COUITheme.colorScheme.labelPrimary, style = COUITheme.textStyles.bodyS,
            fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (caption != null) Text(caption, color = COUITheme.colorScheme.labelSecondary,
            style = COUITheme.textStyles.bodyXS, maxLines = 1, overflow = TextOverflow.Ellipsis)
        footer()
    }
}

internal fun libraryPositionLabel(positionMs: Long): String {
    val seconds = positionMs.coerceAtLeast(0) / 1000
    return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
}

/** The unified history and local favorites pages share this three-column grid. */
@Composable
internal fun LocalLibraryList(
    entries: List<LibraryEntry>,
    history: Boolean,
    managing: Boolean,
    model: HongguoViewModel,
    modifier: Modifier,
    error: String?,
    hostPadding: PaddingValues,
) {
    val kind = if (history) "history" else "favorites"
    val itemPrefix = if (history) "history" else "favorite"
    // 横屏一行 6 个，竖屏仍是 3 个。
    val columns = if (isWideLayout()) 6 else 3
    CouiLazyColumn(
        modifier.testTag("${kind}_list"),
        contentPadding = hostPadding.mergedWith(PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp)),
    ) {
        if (error != null) item { FailurePanel(error, model::reloadLibrary, "${kind}_storage_retry") }
        if (history && managing && entries.isNotEmpty()) item {
            Text("从本设备移除", color = COUITheme.colorScheme.labelSecondary,
                style = COUITheme.textStyles.bodyXS, modifier = Modifier.padding(bottom = 8.dp))
        }
        if (entries.isEmpty() && error == null) item {
            EmptyPrompt(
                if (history) "还没有观看记录" else "还没有收藏的剧集",
                if (history) "开始播放后，这里会记住集数和进度。" else "在剧集详情或播放器中收藏，喜欢的故事就会留在这里。",
            )
        }
        itemsIndexed(entries.chunked(columns), key = { _, row -> row.first().card.id }) { rowIndex, row ->
            Row(Modifier.fillMaxWidth().animateItem(fadeInSpec = AppMotion.fadeSpec(), placementSpec = AppMotion.offsetSpring(), fadeOutSpec = AppMotion.fadeSpec()).padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { column, entry ->
                    val index = rowIndex * columns + column
                    LibraryPosterCell(
                        entry = entry,
                        caption = entryCaption(entry),
                        tag = "${itemPrefix}_item_$index",
                        modifier = Modifier.weight(1f),
                        showProgress = history,
                        onOpen = { model.openLibrary(entry) },
                        badge = {
                            if (managing) RemoveBadge(
                                if (history) "从本设备移除《${entry.card.title}》的观看记录" else "取消收藏${entry.card.title}",
                                Modifier.align(Alignment.TopEnd).testTag("${itemPrefix}_remove_$index"),
                            ) {
                                if (history) model.removeHistory(entry.card.id) else model.removeFavorite(entry.card)
                            }
                        },
                    )
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun LocalClearDialog(history: Boolean, model: HongguoViewModel, onDismiss: () -> Unit) {
    val kind = if (history) "history" else "favorites"
    val blur = panelBlur(MaterialBlurDefaults::dialog)
    OverlayDialog(
        show = true,
        title = if (history) "清空观看历史？" else "清空全部收藏？",
        summary = if (history) "从本设备移除当前列表中的全部观看记录，账号云端记录仍会保留。" else "将移除当前列表中的全部收藏。",
        backgroundModifier = blur?.backgroundModifier ?: Modifier,
        backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
        materialStroke = blur != null,
        onDismissRequest = onDismiss,
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction("取消", onClick = onDismiss),
            positive = null,
            // COUI 第二十轮（B9）：清空是破坏性操作，按 COUI 规范放 neutral 槽（库画成错误红色），
            // 不再用主色实心的 recommended 按钮。两个按钮仍并排。
            neutral = DialogButtonBarAction("确认清空") {
                onDismiss()
                if (history) model.clearHistory() else model.clearFavorites()
            },
            // DialogButtonBar 没有单按钮 testTag，确认按钮的 tag 落在按钮栏上。
            modifier = Modifier.testTag("confirm_clear_$kind"),
        )
    }
}

/** 调整片单标签顺序（上游 LibraryTabOrderSheet 的 COUI 版）：对话框里一组可选行，选中即生效。 */
@Composable
private fun LibraryTabOrderDialog(current: LibraryTabOrder, onDismiss: () -> Unit, onSelect: (LibraryTabOrder) -> Unit) {
    val blur = panelBlur(MaterialBlurDefaults::dialog)
    val options = LibraryTabOrder.entries
    OverlayDialog(
        show = true,
        title = "调整标签顺序",
        modifier = Modifier.testTag("library_tab_order_dialog"),
        backgroundModifier = blur?.backgroundModifier ?: Modifier,
        backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
        materialStroke = blur != null,
        onDismissRequest = onDismiss,
        customContent = {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("排在首位的标签是进入片单时的默认页面。", modifier = Modifier.padding(horizontal = 8.dp),
                    color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyS)
                Card(Modifier.fillMaxWidth()) {
                    options.forEachIndexed { index, option ->
                        BasicComponent(
                            title = option.tabs.joinToString("  ·  ") { if (it == AppTab.HISTORY) "历史" else "收藏" },
                            summary = if (option == LibraryTabOrder.FAVORITES_FIRST) "默认打开收藏" else "默认打开历史",
                            endActions = {
                                if (option == current) Icon(COUIIcons.Ok, null, tint = COUITheme.colorScheme.primary)
                            },
                            cardListPosition = cardListPositionOf(index, options.size),
                            selected = option == current,
                            onClick = { onSelect(option) },
                            modifier = Modifier.testTag("library_tab_order_${option.key}"),
                        )
                    }
                }
            }
        },
    ) {
        DialogButtonBar(negative = DialogButtonBarAction(text = "取消", onClick = onDismiss), positive = null)
    }
}
