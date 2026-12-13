package com.hongguo.android

// 上游 #53 离线下载的全部界面（下载管理、缓存详情、下载设置、选集缓存弹窗）。
// COUI 第二十一轮：原 Material3 / 手绘控件全部改用 COUI 组件，功能、状态、回调、testTag 不变：
// - 整页：COUI Scaffold + 大标题折叠顶栏（TopAppBar / 宽屏 SmallTopAppBar，COUI 17 凝光，页面录进背景层
//   供对话框模糊），与 SettingsPage / CouiPageScaffold 同一套接线；返回键沿用各自的 testTag。
// - 选集缓存弹窗：ModalBottomSheet → WindowBottomSheet（播放器不在任何 COUI Scaffold 之内，与播放器其它弹窗同规则）。
// - 对话框：AlertDialog → OverlayDialog + DialogButtonBar（删除放 neutral 红色槽）。
// - Switch / RadioButton / 分段 / 进度条 / 按钮 / 提示条 / 空状态 → COUI 对应组件。

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.android.ui.coui.CouiLazyColumn
import com.hongguo.android.ui.coui.CouiLazyVerticalGrid
import com.hongguo.android.ui.coui.LocalPageBackdrop
import com.hongguo.android.ui.coui.PageContentPadding
import com.hongguo.android.ui.coui.couiVerticalScroll
import com.hongguo.android.ui.coui.isWideWindow
import com.hongguo.android.ui.coui.mergedWith
import com.hongguo.android.ui.coui.panelBlur
import com.hongguo.android.ui.coui.rememberMaterialBackdropProvider
import com.hongguo.android.ui.coui.rememberPageBackdrop
import com.hongguo.android.ui.coui.rememberPopupMaterialBlur
import com.hongguo.android.ui.coui.topBarColor
import com.hongguo.android.ui.coui.topBarGlow
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Checkbox
import io.github.suqi8.coui.kmp.basic.ChipTabRow
import io.github.suqi8.coui.kmp.basic.EmptyState
import io.github.suqi8.coui.kmp.basic.FloatingEditToolbar
import io.github.suqi8.coui.kmp.basic.FloatingEditToolbarDefaults
import io.github.suqi8.coui.kmp.basic.FloatingEditToolbarItem
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.LinearProgressIndicator
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SegmentButton
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.SuggestionChip
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.TopTips
import io.github.suqi8.coui.kmp.basic.TopTipsDefaults
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.Close
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Folder
import io.github.suqi8.coui.kmp.icon.extended.GridView
import io.github.suqi8.coui.kmp.icon.extended.ListView
import io.github.suqi8.coui.kmp.icon.extended.Pause
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.SelectAll
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.PagerFooterPreference
import io.github.suqi8.coui.kmp.preference.MarkPreference
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.preference.RadioButtonPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.window.WindowBottomSheet
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val DownloadQualityOptions = listOf("", "1080p", "720p", "480p")

private fun downloadQualityLabel(quality: String): String = when (quality.trim().lowercase(Locale.ROOT)) {
    "1080p" -> "1080P"
    "720p" -> "720P"
    "480p" -> "480P"
    else -> "自动"
}

/**
 * 选集缓存弹窗。
 *
 * 外壳是 COUI [WindowBottomSheet]：调用方有详情页（COUI Scaffold 内）、播放器（不在任何 COUI Scaffold 内）
 * 和缓存详情页，Overlay 变体在播放器里找不到弹窗宿主，所以与播放器其它弹窗一样用 Window 变体
 * （原 ModalBottomSheet 也是独立窗口）。收起时先播完 COUI 的下滑动画，再回调 [onDismiss]。
 *
 * @param onEnqueued 加入队列后的提示。宿主有 COUI SnackbarHost 时传进来（缓存详情页即如此）；
 *   为 null 时走 LocalAppNotice（所在宿主的 COUI Snackbar）。
 */
@Composable
internal fun DownloadEpisodePicker(
    detail: DramaDetail,
    quality: String,
    manager: OfflineDownloadManager,
    currentEpisodeIndex: Int = 0,
    onOpenManager: (() -> Unit)? = null,
    onEnqueued: ((String) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // COUI 第二十轮（B7 延伸）：结果提示走所在宿主的 COUI Snackbar（原为系统 Toast）。
    val notice = LocalAppNotice.current
    val settings by manager.settings.collectAsStateWithLifecycle()
    val downloads by manager.downloads.collectAsStateWithLifecycle()
    val summary by manager.summary.collectAsStateWithLifecycle()
    val availableBytes = remember { availableDeviceStorageBytes(context) }
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles

    val existingByEpisode = remember(detail.id, downloads, settings.format) {
        downloads.filter { it.series.id == detail.id && it.format == settings.format }
            .associateBy { it.episode.id }
    }
    val lockedStates = remember { setOf(DownloadState.QUEUED, DownloadState.DOWNLOADING, DownloadState.COMPLETED) }
    val selectableEpisodes = remember(detail.episodes, existingByEpisode) {
        detail.episodes.filter { existingByEpisode[it.id]?.state !in lockedStates }
    }

    var chosenQuality by rememberSaveable(detail.id) {
        mutableStateOf(settings.defaultQuality.ifBlank { quality }.trim().lowercase(Locale.ROOT))
    }
    var selectedIds by rememberSaveable(detail.id) { mutableStateOf<List<String>>(emptyList()) }
    var activeRange by rememberSaveable(detail.id) { mutableIntStateOf(0) }
    var submitting by remember { mutableStateOf(false) }
    var awaitingPermission by rememberSaveable(detail.id) { mutableStateOf(false) }
    var error by rememberSaveable(detail.id) { mutableStateOf<String?>(null) }
    // 弹窗自身的显隐：置 false 播放 COUI 收起动画，动画结束（onDismissFinished）再通知调用方移除。
    var visible by remember { mutableStateOf(true) }

    val selection = selectableEpisodes.filter { it.id in selectedIds }
    val busy = submitting || awaitingPermission
    val ranges = remember(detail.episodes) { detail.episodes.chunked(30) }
    val safeRange = activeRange.coerceIn(0, (ranges.size - 1).coerceAtLeast(0))
    val displayedEpisodes = ranges.getOrElse(safeRange) { detail.episodes }

    fun enqueueSelection() {
        submitting = true
        error = null
        scope.launch {
            try {
                val count = manager.enqueue(detail, selection, chosenQuality)
                val message = if (count > 0) "已将 $count 集加入离线缓存" else "所选剧集已在缓存队列或已完成"
                if (onEnqueued != null) onEnqueued(message) else notice(message)
                visible = false
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (storage: DownloadStorageException) {
                error = storage.localizedMessage ?: "无法访问下载目录，请检查权限或选择其他文件夹。"
            } catch (_: Exception) {
                error = "无法保存下载任务，请检查设备存储空间后重试。"
            } finally {
                submitting = false
            }
        }
    }

    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (!awaitingPermission) return@rememberLauncherForActivityResult
        awaitingPermission = false
        if (grants.isNotEmpty() && hasLegacyDownloadStoragePermission(context)) {
            enqueueSelection()
        } else {
            error = "请在系统应用权限中允许存储访问，或前往「下载设置」选择其他文件夹。"
        }
    }

    WindowBottomSheet(
        show = visible,
        title = "离线缓存",
        endAction = {
            IconButton(onClick = { visible = false }, enabled = !busy, material = false) {
                Icon(COUIIcons.Close, contentDescription = "关闭", tint = colors.labelSecondary)
            }
        },
        allowDismiss = !busy,
        onDismissRequest = { if (!busy) visible = false },
        onDismissFinished = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 14.dp)
                .testTag("download_picker_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val freeLabel = availableBytes?.let { " · 可用 ${CacheStorage.formatBytes(it)}" }.orEmpty()
            Text(
                "${settings.format.label} · ${settings.directoryName}$freeLabel",
                modifier = Modifier.fillMaxWidth(),
                style = styles.bodyS,
                color = colors.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // 画质：原手绘分段条 → COUI SegmentButton。
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("画质", style = styles.bodyS, color = colors.labelSecondary)
                SegmentButton(
                    items = DownloadQualityOptions.map(::downloadQualityLabel),
                    selectedIndex = DownloadQualityOptions.indexOf(chosenQuality).coerceAtLeast(0),
                    onSelectedIndexChange = { chosenQuality = DownloadQualityOptions[it] },
                    modifier = Modifier.weight(1f).testTag("download_picker_quality"),
                    enabled = !busy,
                )
            }

            error?.let { Text(it, style = styles.bodyS, color = colors.error) }

            // 选集范围（COUI ChipTabRow）+ 快捷选择（COUI TextButton）。
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    if (ranges.size > 1) {
                        ChipTabRow(
                            tabs = ranges.map { chunk -> "${chunk.first().index}-${chunk.last().index}" },
                            selectedTabIndex = safeRange,
                            onTabSelected = { activeRange = it },
                            horizontalPadding = 0.dp,
                        )
                    } else {
                        Text("共 ${detail.episodes.size} 集", style = styles.bodyS, color = colors.labelSecondary)
                    }
                }
                if (selectableEpisodes.isNotEmpty()) {
                    val nextBatch = remember(detail.episodes, currentEpisodeIndex, existingByEpisode) {
                        val start = currentEpisodeIndex.coerceIn(0, (detail.episodes.size - 1).coerceAtLeast(0))
                        detail.episodes.drop(start)
                            .filter { existingByEpisode[it.id]?.state !in lockedStates }
                            .take(10)
                    }
                    if (nextBatch.isNotEmpty() && selectableEpisodes.size > 10) {
                        PickerTextButton(
                            text = "后10集",
                            enabled = !busy,
                            modifier = Modifier.testTag("download_select_next10"),
                            onClick = { selectedIds = (selectedIds + nextBatch.map(Episode::id)).distinct() },
                        )
                    }
                    val allSelected = selection.size == selectableEpisodes.size
                    PickerTextButton(
                        text = if (allSelected) "清空" else "全选",
                        enabled = !busy,
                        modifier = Modifier.testTag("download_select_all"),
                        onClick = { selectedIds = if (allSelected) emptyList() else selectableEpisodes.map(Episode::id) },
                    )
                }
            }

            if (selectableEpisodes.isEmpty()) {
                Text("本剧所有剧集均已缓存或在下载队列中。", style = styles.bodyM, color = colors.labelSecondary)
            }

            // 选集宫格：COUI 没有选集宫格组件，沿用 fork 选集面板（EpisodeChooser）的写法——COUI Surface + 主题色，
            // 选中语义仍是 toggleable(Role.Checkbox)。
            val maxGridHeight = (LocalConfiguration.current.screenHeightDp * 0.38f).dp.coerceIn(180.dp, 320.dp)
            CouiLazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.fillMaxWidth().heightIn(max = maxGridHeight),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                gridItems(displayedEpisodes, key = Episode::id) { episode ->
                    val task = existingByEpisode[episode.id]
                    val locked = task != null && task.state in lockedStates
                    val selected = !locked && episode.id in selectedIds
                    PickerEpisodeTile(
                        episode = episode,
                        state = task?.state,
                        locked = locked,
                        selected = selected,
                        enabled = !locked && !busy,
                        onToggle = { checked ->
                            selectedIds = if (checked) (selectedIds + episode.id).distinct() else selectedIds - episode.id
                        },
                    )
                }
            }

            HorizontalDivider()
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onOpenManager != null) {
                    val badge = summary.inProgressCount + summary.completedCount
                    TextButton(
                        text = if (badge > 0) "查看缓存($badge)" else "缓存管理",
                        onClick = onOpenManager,
                        enabled = !busy,
                        modifier = Modifier.testTag("download_picker_open_manager"),
                        minWidth = 0.dp,
                        colors = ButtonDefaults.textButtonColorsBorderless(textColor = colors.labelPrimary),
                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        textStyle = styles.bodyM,
                        materialBackdrop = false,
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    text = if (selection.isEmpty()) "请选择剧集" else "开始缓存 (${selection.size} 集)",
                    onClick = {
                        if (settings.directoryUri == null && !hasLegacyDownloadStoragePermission(context)) {
                            error = null
                            awaitingPermission = true
                            permissionRequest.launch(legacyDownloadStoragePermissions)
                        } else {
                            enqueueSelection()
                        }
                    },
                    enabled = selection.isNotEmpty() && !busy,
                    modifier = Modifier.testTag("download_enqueue"),
                    minWidth = ButtonDefaults.MinWidthSmall,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    materialBackdrop = false,
                )
            }
        }
    }
}

@Composable
private fun PickerTextButton(text: String, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    TextButton(
        text = text,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        minWidth = 0.dp,
        minHeight = 36.dp,
        colors = ButtonDefaults.textButtonColorsBorderless(textColor = COUITheme.colorScheme.primaryText),
        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        textStyle = COUITheme.textStyles.bodyS,
        materialBackdrop = false,
    )
}

@Composable
private fun PickerEpisodeTile(
    episode: Episode,
    state: DownloadState?,
    locked: Boolean,
    selected: Boolean,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val shape = SquircleShape(12.dp)
    val completed = state == DownloadState.COMPLETED
    val background = when {
        selected -> colors.primary
        completed -> colors.containerGreen
        locked -> colors.containerTheme
        else -> colors.container4
    }
    val failedBorder = state == DownloadState.FAILED && !selected
    Surface(
        shape = shape,
        color = background,
        border = if (failedBorder) androidx.compose.foundation.BorderStroke(1.dp, colors.error.copy(alpha = 0.55f)) else null,
        modifier = Modifier
            .testTag("download_select_episode_${episode.index}")
            .clip(shape)
            .toggleable(value = selected, enabled = enabled, role = Role.Checkbox, onValueChange = onToggle)
            .semantics { contentDescription = "第 ${episode.index} 集" },
    ) {
        Box(Modifier.heightIn(min = 48.dp).padding(vertical = 6.dp, horizontal = 2.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    episode.index.toString(),
                    style = styles.bodyL,
                    color = when {
                        selected -> colors.onPrimary
                        completed -> colors.success
                        locked -> colors.primaryText
                        else -> colors.labelPrimary
                    },
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
                val note = when (state) {
                    DownloadState.DOWNLOADING -> "下载中" to colors.primaryText
                    DownloadState.QUEUED -> "排队中" to colors.primaryText
                    DownloadState.PAUSED -> "已暂停" to (if (selected) colors.onPrimary else colors.labelSecondary)
                    DownloadState.FAILED -> "重下" to (if (selected) colors.onPrimary else colors.error)
                    else -> null
                }
                if (completed) {
                    Icon(COUIIcons.Ok, null, Modifier.size(11.dp), tint = colors.success)
                } else if (note != null) {
                    Text(note.first, style = styles.caption, color = note.second, maxLines = 1)
                }
            }
        }
    }
}

/**
 * 下载管理 / 缓存详情 / 下载设置共用的 COUI 页面骨架：与 [com.hongguo.android.ui.coui.CouiPageScaffold]
 * 同一套接线（COUI Scaffold、大标题折叠顶栏 + COUI 17 凝光、页面录进背景层供对话框模糊、
 * 底栏槽拿到材质背景），只是返回键保留上游页面各自的 testTag 与读屏文案
 * （CouiPageScaffold 的返回键固定为 `coui_back`）。
 */
@Composable
private fun DownloadPageScaffold(
    title: String,
    backLabel: String,
    backTag: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = rememberPageBackdrop()
    val overlayNav = LocalNavClearance.current > 0.dp
    val scrollBehavior = COUIScrollBehavior()
    val materialBackdrop = rememberMaterialBackdropProvider(backdrop)
    val popupBlur = rememberPopupMaterialBlur(backdrop)
    val wide = isWideWindow()
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout).let {
            if (overlayNav) it.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal) else it
        },
        topBar = {
            val navigationIcon: @Composable () -> Unit = {
                CouiBackButton(onClick = onBack, modifier = Modifier.testTag(backTag), description = backLabel)
            }
            val barColor = topBarColor(backdrop)
            val glow = topBarGlow(scrollBehavior, backdrop)
            if (wide) {
                SmallTopAppBar(
                    title = title,
                    color = barColor,
                    glow = glow,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = navigationIcon,
                    actions = actions,
                )
            } else {
                TopAppBar(
                    title = title,
                    color = barColor,
                    glow = glow,
                    scrollBehavior = scrollBehavior,
                    navigationIcon = navigationIcon,
                    actions = actions,
                )
            }
        },
        bottomBar = {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
                LocalMaterialBackdrop provides materialBackdrop,
            ) { bottomBar() }
        },
        snackbarHost = { if (snackbarHostState != null) SnackbarHost(state = snackbarHostState) },
    ) { innerPadding ->
        val navBottom = if (overlayNav) 0.dp else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val padding = remember(innerPadding, navBottom) { PageContentPadding(innerPadding, navBottom) }
        Box(
            Modifier.fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            CompositionLocalProvider(
                LocalPageBackdrop provides backdrop,
                LocalMaterialBackdrop provides null,
                LocalPopupMaterialBlur provides popupBlur,
            ) { content(padding) }
        }
    }
}

/** COUI 卡片的页面边距（技能规范：左右 16dp，卡片间 12dp 与 fork 的 SettingsGroup 一致）。 */
// 第二十三轮：组间距 12→16dp，同 COUI example 设置页（page/SettingsPage.kt:123）与 ColorOS 实拍。
private val CardInset = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)

@Composable
internal fun DownloadManagerScreen(
    manager: OfflineDownloadManager,
    activeDownloadId: String?,
    onPlay: (OfflineDownload) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val downloads by manager.downloads.collectAsStateWithLifecycle()
    val settings by manager.settings.collectAsStateWithLifecycle()
    val summary by manager.summary.collectAsStateWithLifecycle()
    val errorNotice by manager.errorNotice.collectAsStateWithLifecycle()
    val navClearance = LocalNavClearance.current
    val availableBytes = remember(downloads.size, summary.totalCompletedBytes) { availableDeviceStorageBytes(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val dramas = remember(downloads) {
        downloads.groupBy { it.series.id }
            .map { (id, tasks) -> DramaDownloads(id, tasks) }
            .sortedWith(
                compareByDescending<DramaDownloads> { it.activeCount > 0 || it.queuedCount > 0 }
                    .thenByDescending { it.latestCreatedAt }
            )
    }

    val dramaListState = rememberLazyListState()
    var selectedDramaId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedDrama = dramas.firstOrNull { it.id == selectedDramaId }

    var editing by rememberSaveable(selectedDramaId) { mutableStateOf(false) }
    var gridView by rememberSaveable(selectedDramaId) { mutableStateOf(false) }
    var selectedSeriesIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var selectedTaskIds by rememberSaveable(selectedDramaId) { mutableStateOf<List<String>>(emptyList()) }

    var deleteTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteSeriesConfirmId by rememberSaveable { mutableStateOf<String?>(null) }
    var batchDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var morePickerOpen by rememberSaveable(selectedDramaId) { mutableStateOf(false) }
    var pendingRetryId by rememberSaveable { mutableStateOf<String?>(null) }
    var permissionError by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = (editing || selectedDrama != null) && LocalPageActive.current) {
        if (editing) {
            editing = false
            selectedSeriesIds = emptyList()
            selectedTaskIds = emptyList()
        } else {
            selectedDramaId = null
        }
    }

    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val id = pendingRetryId ?: return@rememberLauncherForActivityResult
        pendingRetryId = null
        if (grants.isNotEmpty() && hasLegacyDownloadStoragePermission(context)) {
            manager.retry(id)
        } else {
            permissionError = "请在系统的应用权限中允许存储访问，再重试这个下载。更改下载目录只会影响新任务。"
        }
    }

    val seriesLevel = selectedDrama == null
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles

    // 两级各自一份顶栏状态：进入缓存详情时大标题从展开态开始。
    key(seriesLevel) {
        DownloadPageScaffold(
            title = if (seriesLevel) "下载管理" else "缓存详情",
            backLabel = if (seriesLevel) "返回我的" else "返回下载管理",
            backTag = if (seriesLevel) "downloads_back" else "download_series_back",
            onBack = {
                if (seriesLevel) {
                    selectedDramaId = null
                    onBack()
                } else {
                    editing = false
                    selectedTaskIds = emptyList()
                    selectedDramaId = null
                }
            },
            modifier = Modifier.testTag("downloads_screen"),
            snackbarHostState = snackbarHostState,
            actions = {
                if (dramas.isNotEmpty()) {
                    // 原手绘「管理 / 完成」胶囊 → COUI TextButton（顶栏文字按钮）。
                    TextButton(
                        text = if (editing) "完成" else "管理",
                        onClick = {
                            editing = !editing
                            if (!editing) {
                                selectedSeriesIds = emptyList()
                                selectedTaskIds = emptyList()
                            }
                        },
                        modifier = Modifier.testTag("downloads_edit_toggle"),
                        minWidth = 0.dp,
                        minHeight = 40.dp,
                        colors = ButtonDefaults.textButtonColorsBorderless(textColor = colors.primaryText),
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        textStyle = styles.buttonM,
                        materialBackdrop = false,
                    )
                }
                if (seriesLevel && onOpenSettings != null && !editing) {
                    // 原手绘 34dp 圆钮 → COUI 顶栏 IconButton（与返回键同款材质）。
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("downloads_open_settings")) {
                        Icon(COUIIcons.Settings, contentDescription = "下载设置", tint = colors.labelPrimary)
                    }
                }
            },
            bottomBar = {
                // 原手绘批量删除底栏 → COUI FloatingEditToolbar（ColorOS 编辑态底部悬浮工具栏）。
                if (editing && (selectedDrama != null || dramas.isNotEmpty())) {
                    val allIds = selectedDrama?.tasks?.map(OfflineDownload::id)
                    val selectedCount = if (allIds == null) selectedSeriesIds.size else selectedTaskIds.size
                    val allSelected = if (allIds == null) {
                        selectedSeriesIds.size == dramas.size
                    } else {
                        selectedTaskIds.size == allIds.size && allIds.isNotEmpty()
                    }
                    BatchEditToolbar(
                        selectedCount = selectedCount,
                        allSelected = allSelected,
                        unitLabel = if (allIds == null) "部剧" else "集",
                        bottomClearance = navClearance,
                        onToggleAll = {
                            if (allIds == null) {
                                selectedSeriesIds = if (selectedSeriesIds.size == dramas.size) emptyList() else dramas.map(DramaDownloads::id)
                            } else {
                                selectedTaskIds = if (selectedTaskIds.size == allIds.size) emptyList() else allIds
                            }
                        },
                        onDelete = { if (selectedCount > 0) batchDeleteConfirm = true },
                    )
                }
            },
        ) { padding ->
            val listPadding = if (editing) padding else padding.mergedWith(PaddingValues(bottom = navClearance))
            Box(Modifier.fillMaxSize()) {
                if (seriesLevel) {
                    CouiLazyColumn(
                        state = dramaListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = listPadding,
                    ) {
                        managerNotices(
                            message = permissionError ?: errorNotice,
                            waitingForWifi = summary.waitingForWifi,
                            onCloseMessage = { if (permissionError != null) permissionError = null else manager.clearErrorNotice() },
                            onAllowCellular = manager::allowCellularOnce,
                        )
                        if (dramas.isEmpty()) {
                            item(key = "empty") {
                                // 原手绘空状态（圆底图标 + 两行字）→ COUI EmptyState。
                                Box(Modifier.fillParentMaxHeight(0.7f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    EmptyState(
                                        title = "暂无离线缓存",
                                        subtitle = "在剧集详情页或播放器的「更多设置」中即可离线缓存",
                                    )
                                }
                            }
                        } else {
                            if (summary.inProgressCount > 0 || summary.pausedCount > 0 || summary.failedCount > 0) {
                                item(key = "transfer") {
                                    GlobalTransferBar(
                                        summary = summary,
                                        onPauseAll = manager::pauseAll,
                                        onResumeAll = manager::resumeAll,
                                        onRetryFailed = { manager.retryAllFailed() },
                                    )
                                }
                            }
                            items(dramas, key = DramaDownloads::id) { drama ->
                                val checked = drama.id in selectedSeriesIds
                                DownloadDramaCard(
                                    drama = drama,
                                    editing = editing,
                                    checked = checked,
                                    modifier = Modifier.testTag("download_series_${drama.id}"),
                                    onOpen = {
                                        if (editing) {
                                            selectedSeriesIds = if (checked) selectedSeriesIds - drama.id else selectedSeriesIds + drama.id
                                        } else {
                                            selectedDramaId = drama.id
                                        }
                                    },
                                )
                            }
                            if (!editing) {
                                item(key = "storage") { StorageSummaryFooter(summary.totalCompletedBytes, availableBytes) }
                            }
                        }
                    }
                } else if (selectedDrama != null) {
                    val inProgressTasks = remember(selectedDrama.tasks) {
                        selectedDrama.tasks.filter { it.state != DownloadState.COMPLETED }
                    }
                    val completedTasks = remember(selectedDrama.tasks) {
                        selectedDrama.tasks.filter { it.state == DownloadState.COMPLETED }
                    }
                    val firstPlayable = completedTasks.firstOrNull { it.id == activeDownloadId } ?: completedTasks.firstOrNull()

                    CouiLazyColumn(
                        modifier = Modifier.fillMaxSize().testTag("download_episode_list"),
                        contentPadding = listPadding,
                    ) {
                        managerNotices(
                            message = permissionError ?: errorNotice,
                            waitingForWifi = summary.waitingForWifi,
                            onCloseMessage = { if (permissionError != null) permissionError = null else manager.clearErrorNotice() },
                            onAllowCellular = manager::allowCellularOnce,
                        )
                        item(key = "series_header") {
                            SeriesDetailHeroCard(
                                drama = selectedDrama,
                                firstPlayable = firstPlayable,
                                onPlayFirst = { firstPlayable?.let(onPlay) },
                                onDownloadMore = { morePickerOpen = true },
                                onPauseSeries = { manager.pauseSeries(selectedDrama.id) },
                                onResumeSeries = { manager.resumeSeries(selectedDrama.id) },
                                onRetryFailed = { manager.retryAllFailed(selectedDrama.id) },
                                onDeleteSeries = { deleteSeriesConfirmId = selectedDrama.id },
                            )
                        }

                        if (inProgressTasks.isNotEmpty()) {
                            item(key = "section_active") {
                                PreferenceCategory(
                                    title = "缓存任务 (${inProgressTasks.size})",
                                    endWidget = {
                                        val activeSpeed = formatDownloadSpeed(selectedDrama.totalSpeedBytesPerSec)
                                        if (activeSpeed.isNotEmpty()) {
                                            Text(activeSpeed, style = styles.bodyS, color = colors.primaryText)
                                        }
                                    },
                                )
                            }
                            items(inProgressTasks, key = OfflineDownload::id) { item ->
                                val checked = item.id in selectedTaskIds
                                ActiveDownloadTaskRow(
                                    item = item,
                                    editing = editing,
                                    checked = checked,
                                    onToggleSelect = {
                                        selectedTaskIds = if (checked) selectedTaskIds - item.id else selectedTaskIds + item.id
                                    },
                                    onPause = { manager.pause(item.id) },
                                    onResume = { manager.resume(item.id) },
                                    onRetry = {
                                        if (pendingRetryId == null) {
                                            permissionError = null
                                            if (item.sharedDownloads && !hasLegacyDownloadStoragePermission(context)) {
                                                pendingRetryId = item.id
                                                permissionRequest.launch(legacyDownloadStoragePermissions)
                                            } else {
                                                manager.retry(item.id)
                                            }
                                        }
                                    },
                                    onCancel = { manager.cancel(item.id) },
                                    onDelete = { deleteTaskId = item.id },
                                )
                            }
                        }

                        if (completedTasks.isNotEmpty()) {
                            item(key = "section_completed") {
                                PreferenceCategory(
                                    title = "已缓存剧集",
                                    endWidget = {
                                        Text(
                                            "${completedTasks.size} 集 · ${CacheStorage.formatBytes(selectedDrama.completedBytes)}",
                                            style = styles.bodyS,
                                            color = colors.labelSecondary,
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        ViewModeButton(
                                            icon = COUIIcons.ListView,
                                            selected = !gridView,
                                            contentDescription = "列表视图",
                                            tag = "download_view_list",
                                            onClick = { gridView = false },
                                        )
                                        ViewModeButton(
                                            icon = COUIIcons.GridView,
                                            selected = gridView,
                                            contentDescription = "网格视图",
                                            tag = "download_view_grid",
                                            onClick = { gridView = true },
                                        )
                                    },
                                )
                            }

                            if (gridView) {
                                val rows = completedTasks.chunked(4)
                                items(rows, key = { "grid_${it.first().id}" }) { rowItems ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowItems.forEach { item ->
                                            val checked = item.id in selectedTaskIds
                                            CompletedEpisodeGridTile(
                                                item = item,
                                                isPlaying = item.id == activeDownloadId,
                                                editing = editing,
                                                checked = checked,
                                                modifier = Modifier.weight(1f),
                                                onClick = {
                                                    if (editing) {
                                                        selectedTaskIds = if (checked) selectedTaskIds - item.id else selectedTaskIds + item.id
                                                    } else if (item.id != activeDownloadId) {
                                                        onPlay(item)
                                                    }
                                                },
                                            )
                                        }
                                        repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                                    }
                                }
                            } else {
                                item(key = "completed_grouped_card") {
                                    // 原 Surface + 手绘分隔线 → COUI Card + CardListGroup（分隔线由库按行位置画）。
                                    Card(CardInset) {
                                        CardListGroup {
                                            completedTasks.forEach { item ->
                                                item(key = item.id) {
                                                    val checked = item.id in selectedTaskIds
                                                    CompletedEpisodeRow(
                                                        item = item,
                                                        isPlaying = item.id == activeDownloadId,
                                                        editing = editing,
                                                        checked = checked,
                                                        onToggleSelect = {
                                                            selectedTaskIds = if (checked) selectedTaskIds - item.id else selectedTaskIds + item.id
                                                        },
                                                        onPlay = { onPlay(item) },
                                                        onDelete = { deleteTaskId = item.id },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ---- 弹窗（放在列表旁，不放在 lazy item 里）----

                if (morePickerOpen && selectedDrama != null) {
                    DownloadEpisodePicker(
                        detail = selectedDrama.latestDetail,
                        quality = settings.defaultQuality,
                        manager = manager,
                        onEnqueued = { message -> scope.launch { snackbarHostState.showSnackbar(message) } },
                        onDismiss = { morePickerOpen = false },
                    )
                }

                val pendingDelete = downloads.firstOrNull { it.id == deleteTaskId && it.id != activeDownloadId }
                if (pendingDelete != null) {
                    val completed = pendingDelete.state == DownloadState.COMPLETED
                    DownloadConfirmDialog(
                        title = if (completed) "删除缓存视频？" else "移除下载记录？",
                        message = "《${pendingDelete.series.title}》第 ${pendingDelete.episode.index} 集",
                        confirmText = "删除",
                        onDismiss = { deleteTaskId = null },
                        onConfirm = {
                            manager.delete(pendingDelete.id)
                            deleteTaskId = null
                        },
                    )
                }

                val pendingSeries = dramas.firstOrNull { it.id == deleteSeriesConfirmId }
                if (pendingSeries != null) {
                    DownloadConfirmDialog(
                        title = "删除整部剧缓存？",
                        message = "将删除《${pendingSeries.title}》全部 ${pendingSeries.tasks.size} 条记录与已缓存视频，不可恢复。",
                        confirmText = "全部删除",
                        tag = "confirm_delete_series",
                        onDismiss = { deleteSeriesConfirmId = null },
                        onConfirm = {
                            manager.deleteSeries(pendingSeries.id)
                            deleteSeriesConfirmId = null
                            selectedDramaId = null
                        },
                    )
                }

                if (batchDeleteConfirm) {
                    val count = if (seriesLevel) selectedSeriesIds.size else selectedTaskIds.size
                    DownloadConfirmDialog(
                        title = if (seriesLevel) "批量删除缓存剧集？" else "批量删除所选剧集？",
                        message = if (seriesLevel) "将删除所选 $count 部剧的全部缓存视频与下载记录。" else "将删除所选 $count 集缓存视频与下载记录。",
                        confirmText = "确认删除",
                        tag = "confirm_batch_delete",
                        onDismiss = { batchDeleteConfirm = false },
                        onConfirm = {
                            if (seriesLevel) {
                                val ids = downloads.filter { it.series.id in selectedSeriesIds }.map { it.id }
                                manager.deleteMany(ids)
                                selectedSeriesIds = emptyList()
                            } else {
                                manager.deleteMany(selectedTaskIds)
                                selectedTaskIds = emptyList()
                            }
                            editing = false
                            batchDeleteConfirm = false
                        },
                    )
                }
            }
        }
    }
}

/** 错误与「等待 Wi-Fi」提示：原手绘提示条 → COUI TopTips。 */
private fun androidx.compose.foundation.lazy.LazyListScope.managerNotices(
    message: String?,
    waitingForWifi: Boolean,
    onCloseMessage: () -> Unit,
    onAllowCellular: () -> Unit,
) {
    if (message != null) {
        item(key = "notice_error") {
            TopTips(
                text = message,
                modifier = CardInset.testTag("download_manager_error"),
                onClose = onCloseMessage,
                colors = TopTipsDefaults.topTipsColors(contentColor = COUITheme.colorScheme.error),
            )
        }
    }
    if (waitingForWifi) {
        item(key = "notice_wifi") {
            TopTips(
                text = "当前为移动网络，已按设置暂停下载",
                modifier = CardInset.testTag("downloads_allow_cellular"),
                startIcon = { Icon(AppIcons.Wifi, null, Modifier.size(18.dp), tint = COUITheme.colorScheme.primaryText) },
                actionText = "流量继续",
                onAction = onAllowCellular,
            )
        }
    }
}

/** 删除确认：原 AlertDialog → COUI OverlayDialog；删除放 DialogButtonBar 的 neutral（红色）槽。 */
@Composable
private fun DownloadConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    tag: String? = null,
) {
    val blur = panelBlur(MaterialBlurDefaults::dialog)
    OverlayDialog(
        show = true,
        modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
        title = title,
        backgroundModifier = blur?.backgroundModifier ?: Modifier,
        backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
        materialStroke = blur != null,
        onDismissRequest = onDismiss,
        customContent = {
            Text(message, modifier = Modifier.padding(horizontal = 24.dp), style = COUITheme.textStyles.bodyM)
        },
    ) {
        DialogButtonBar(
            negative = DialogButtonBarAction(text = "取消", onClick = onDismiss),
            positive = null,
            neutral = DialogButtonBarAction(text = confirmText, onClick = onConfirm),
        )
    }
}

/** 全局传输状态：原手绘描边条 → COUI Card + BasicComponent，操作是 COUI TextButton。 */
@Composable
private fun GlobalTransferBar(
    summary: DownloadSummary,
    onPauseAll: () -> Unit,
    onResumeAll: () -> Unit,
    onRetryFailed: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val speedLabel = formatDownloadSpeed(summary.totalSpeedBytesPerSec)
    val headline = when {
        summary.activeCount > 0 -> buildString {
            append("正在下载 ${summary.activeCount} 集")
            if (speedLabel.isNotEmpty()) append(" · $speedLabel")
            if (summary.queuedCount > 0) append(" · 排队 ${summary.queuedCount}")
        }
        summary.queuedCount > 0 -> "排队等待 ${summary.queuedCount} 集"
        summary.pausedCount > 0 -> "已暂停 ${summary.pausedCount} 集"
        else -> "有 ${summary.failedCount} 集下载失败"
    }
    Card(CardInset) {
        BasicComponent(
            startAction = { Icon(COUIIcons.Download, null, Modifier.size(24.dp), tint = colors.primary) },
            endActions = {
                if (summary.inProgressCount > 0) {
                    RowTextButton("全部暂停", colors.primaryText, "downloads_pause_all", onPauseAll)
                } else if (summary.pausedCount > 0) {
                    RowTextButton("全部继续", colors.primaryText, "downloads_resume_all", onResumeAll)
                }
                if (summary.failedCount > 0) {
                    RowTextButton("重试失败", colors.error, "downloads_retry_all", onRetryFailed)
                }
            },
        ) {
            Text(headline, style = COUITheme.textStyles.bodyM, color = colors.labelPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RowTextButton(text: String, color: Color, tag: String, onClick: () -> Unit) {
    TextButton(
        text = text,
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        minWidth = 0.dp,
        minHeight = 36.dp,
        colors = ButtonDefaults.textButtonColorsBorderless(textColor = color),
        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        textStyle = COUITheme.textStyles.bodyS,
        materialBackdrop = false,
    )
}

/** 缓存详情头卡：原 Surface + 渐变底 → COUI Card；按钮 / 进度条 / 快捷操作都换 COUI 组件。 */
@Composable
private fun SeriesDetailHeroCard(
    drama: DramaDownloads,
    firstPlayable: OfflineDownload?,
    onPlayFirst: () -> Unit,
    onDownloadMore: () -> Unit,
    onPauseSeries: () -> Unit,
    onResumeSeries: () -> Unit,
    onRetryFailed: () -> Unit,
    onDeleteSeries: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val completionRatio = if (drama.episodeCount > 0) {
        (drama.completedCount.toFloat() / drama.episodeCount.toFloat()).coerceIn(0f, 1f)
    } else 0f
    Card(CardInset) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Cover(
                    drama.cover,
                    drama.title,
                    Modifier
                        .width(72.dp)
                        .aspectRatio(DramaPosterRatio)
                        .clip(SquircleShape(12.dp))
                        .testTag("download_cover_${drama.id}"),
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        drama.title,
                        style = styles.headlineXS,
                        color = colors.labelPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val sizeLabel = if (drama.completedBytes > 0L) " · ${CacheStorage.formatBytes(drama.completedBytes)}" else ""
                    Text(
                        "已缓存 ${drama.completedCount}/${drama.episodeCount} 集$sizeLabel",
                        style = styles.bodyS,
                        color = colors.labelSecondary,
                    )
                    LinearProgressIndicator(
                        progress = drama.aggregateProgress ?: completionRatio,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ProgressIndicatorDefaults.progressIndicatorColors(
                            foregroundColor = if (drama.activeCount > 0) colors.primary else colors.success,
                        ),
                        height = 5.dp,
                    )
                    if (drama.status.isNotEmpty()) {
                        Text(
                            drama.status,
                            style = styles.bodyXS,
                            color = when {
                                drama.hasFailures -> colors.error
                                drama.activeCount > 0 -> colors.primaryText
                                else -> colors.labelSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (firstPlayable != null) {
                    Button(
                        onClick = onPlayFirst,
                        modifier = Modifier.weight(1.15f).testTag("download_series_play_first"),
                        minWidth = 0.dp,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        materialBackdrop = false,
                    ) {
                        Icon(COUIIcons.Play, null, Modifier.size(16.dp), tint = colors.onPrimary)
                        Spacer(Modifier.width(5.dp))
                        Text("播放第 ${firstPlayable.episode.index} 集", style = styles.buttonM, color = colors.onPrimary, maxLines = 1)
                    }
                }
                Button(
                    onClick = onDownloadMore,
                    modifier = Modifier.weight(1f).testTag("download_series_more"),
                    minWidth = 0.dp,
                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    materialBackdrop = false,
                ) {
                    Icon(COUIIcons.Add, null, Modifier.size(16.dp), tint = colors.primaryText)
                    Spacer(Modifier.width(4.dp))
                    Text("缓存更多", style = styles.buttonM, color = colors.primaryText, maxLines = 1)
                }
                IconButton(
                    onClick = onDeleteSeries,
                    modifier = Modifier.testTag("download_series_delete"),
                    material = false,
                    backgroundColor = colors.secondaryButton,
                    minWidth = 44.dp,
                    minHeight = 44.dp,
                    cornerRadius = 22.dp,
                ) {
                    Icon(COUIIcons.Delete, contentDescription = "删除整剧", tint = colors.error, modifier = Modifier.size(20.dp))
                }
            }

            if (drama.activeCount > 0 || drama.queuedCount > 0 || drama.pausedCount > 0 || drama.failedCount > 0) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (drama.activeCount > 0 || drama.queuedCount > 0) {
                        QuickActionChip("暂停本剧", COUIIcons.Pause, colors.labelPrimary, "download_series_pause", onPauseSeries)
                    } else if (drama.pausedCount > 0) {
                        QuickActionChip("继续本剧", COUIIcons.Play, colors.primaryText, "download_series_resume", onResumeSeries)
                    }
                    if (drama.failedCount > 0) {
                        QuickActionChip("重试失败(${drama.failedCount})", COUIIcons.Refresh, colors.error, "download_series_retry", onRetryFailed)
                    }
                }
            }
        }
    }
}

/** 列表 / 网格切换：原手绘 28dp 圆钮 → COUI IconButton。 */
@Composable
private fun ViewModeButton(
    icon: ImageVector,
    selected: Boolean,
    contentDescription: String,
    tag: String,
    onClick: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        material = false,
        backgroundColor = if (selected) colors.container8 else Color.Transparent,
        minWidth = 32.dp,
        minHeight = 32.dp,
        cornerRadius = 16.dp,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = if (selected) colors.primaryText else colors.labelSecondary, modifier = Modifier.size(18.dp))
    }
}

/** 快捷操作：原手绘描边胶囊 → COUI SuggestionChip。 */
@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit,
) {
    SuggestionChip(
        onClick = onClick,
        label = label,
        modifier = Modifier.testTag(tag),
        icon = { Icon(icon, null, Modifier.size(14.dp), tint = tint) },
    )
}

/** 存储占用：原手绘描边卡 → COUI Card + BasicComponent，占比条用 COUI LinearProgressIndicator。 */
@Composable
private fun StorageSummaryFooter(
    cachedBytes: Long,
    availableBytes: Long?,
) {
    val colors = COUITheme.colorScheme
    val ratio = if (availableBytes != null && availableBytes + cachedBytes > 0L) {
        (cachedBytes.toDouble() / (availableBytes + cachedBytes).toDouble()).toFloat().coerceIn(0.015f, 1f)
    } else null
    val label = buildString {
        append("已缓存 ${CacheStorage.formatBytes(cachedBytes)}")
        if (availableBytes != null) append("  ·  手机可用 ${CacheStorage.formatBytes(availableBytes)}")
    }
    Card(CardInset) {
        BasicComponent(
            title = label,
            startAction = { Icon(COUIIcons.Folder, null, Modifier.size(24.dp), tint = colors.labelSecondary) },
            bottomAction = if (ratio != null && cachedBytes > 0L) {
                { LinearProgressIndicator(progress = ratio, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) }
            } else null,
        )
    }
}

/** 编辑态底栏：原手绘卡片 + Material Button → COUI FloatingEditToolbar（全选 / 删除）。 */
@Composable
private fun BatchEditToolbar(
    selectedCount: Int,
    allSelected: Boolean,
    unitLabel: String,
    bottomClearance: androidx.compose.ui.unit.Dp,
    onToggleAll: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    FloatingEditToolbar(modifier = Modifier.padding(bottom = bottomClearance)) {
        FloatingEditToolbarItem(
            onClick = onToggleAll,
            icon = COUIIcons.SelectAll,
            label = if (allSelected) "取消全选" else "全选",
            modifier = Modifier.testTag("downloads_batch_select_all"),
        )
        FloatingEditToolbarItem(
            onClick = onDelete,
            icon = COUIIcons.Delete,
            label = if (selectedCount > 0) "删除 $selectedCount $unitLabel" else "删除",
            modifier = Modifier.testTag("downloads_batch_delete"),
            enabled = selectedCount > 0,
            colors = FloatingEditToolbarDefaults.itemColors(contentColor = colors.error),
        )
    }
}

private class DramaDownloads(val id: String, tasks: List<OfflineDownload>) {
    val latestDetail: DramaDetail = tasks.last().series
    val title = latestDetail.title
    val cover = tasks.lastOrNull { it.series.cover.isNotBlank() }?.series?.cover.orEmpty()
    val tasks = tasks.sortedBy { it.episode.index }
    val episodeCount = (latestDetail.episodes + tasks.map(OfflineDownload::episode)).distinctBy(Episode::id).size
    val completedCount = tasks.filter { it.state == DownloadState.COMPLETED }.distinctBy { it.episode.id }.size
    val completedBytes = tasks.filter { it.state == DownloadState.COMPLETED }.sumOf { it.bytes }
    val activeCount = tasks.count { it.state == DownloadState.DOWNLOADING }
    val queuedCount = tasks.count { it.state == DownloadState.QUEUED }
    val pausedCount = tasks.count { it.state == DownloadState.PAUSED }
    val failedCount = tasks.count { it.state == DownloadState.FAILED }
    val totalSpeedBytesPerSec = tasks.filter { it.state == DownloadState.DOWNLOADING }.sumOf { it.speedBytesPerSec }
    val latestCreatedAt = tasks.maxOfOrNull { it.createdAt } ?: 0L
    val aggregateProgress: Float? = if (activeCount == 0 && queuedCount == 0) null else {
        val total = tasks.size.coerceAtLeast(1)
        val doneWeight = tasks.sumOf {
            when (it.state) {
                DownloadState.COMPLETED -> 1.0
                DownloadState.DOWNLOADING -> (it.progress ?: 0f).toDouble().coerceIn(0.0, 1.0)
                else -> 0.0
            }
        }
        (doneWeight / total).toFloat().coerceIn(0f, 1f)
    }

    private val stateCounts = tasks.groupingBy(OfflineDownload::state).eachCount()
    val hasFailures = failedCount > 0
    val status = buildString {
        val parts = listOf(
            DownloadState.DOWNLOADING,
            DownloadState.QUEUED,
            DownloadState.PAUSED,
            DownloadState.FAILED,
            DownloadState.CANCELLED,
        ).mapNotNull { state -> stateCounts[state]?.let { "${state.title()} $it" } }
        append(parts.joinToString(" · "))
        val speed = formatDownloadSpeed(totalSpeedBytesPerSec)
        if (speed.isNotEmpty()) {
            if (isNotEmpty()) append(" · ")
            append(speed)
        }
    }
}

/** 剧集卡：原 Surface + clickable + 描边 → COUI 可点 Card（自带 COUI 按压反馈）。 */
@Composable
private fun DownloadDramaCard(
    drama: DramaDownloads,
    editing: Boolean,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onOpen: (() -> Unit)? = null,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    // clickable 放在外层 modifier 上，让 testTag 节点合并卡内文字（原 Surface 语义一致，
    // androidTest 用 assertTextContains 查「已下载 n/m 集」）；按压由 holdDownState 驱动 COUI 卡片按压色。
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Card(
        modifier = CardInset.then(modifier).then(
            if (onOpen != null) {
                Modifier.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onOpen)
            } else {
                Modifier
            },
        ),
        holdDownState = pressed,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (editing) SelectionBox(checked)
            Cover(
                drama.cover,
                drama.title,
                Modifier
                    .width(64.dp)
                    .aspectRatio(DramaPosterRatio)
                    .clip(SquircleShape(11.dp))
                    .testTag("download_cover_${drama.id}"),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    drama.title,
                    style = styles.bodyL,
                    color = colors.labelPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val sizeLabel = if (drama.completedBytes > 0L) " · ${CacheStorage.formatBytes(drama.completedBytes)}" else ""
                Text("已下载 ${drama.completedCount}/${drama.episodeCount} 集$sizeLabel", style = styles.bodyS, color = colors.labelSecondary)
                val ratio = drama.aggregateProgress ?: if (drama.episodeCount > 0) {
                    (drama.completedCount.toFloat() / drama.episodeCount.toFloat()).coerceIn(0f, 1f)
                } else 0f
                LinearProgressIndicator(
                    progress = ratio,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        foregroundColor = if (drama.activeCount > 0) colors.primary else colors.success,
                    ),
                )
                if (drama.status.isNotEmpty()) {
                    Text(
                        drama.status,
                        style = styles.bodyXS,
                        color = when {
                            drama.hasFailures -> colors.error
                            drama.activeCount > 0 -> colors.primaryText
                            else -> colors.labelSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (onOpen != null && !editing) {
                Icon(COUIIcons.ChevronForward, contentDescription = null, tint = colors.labelTertiary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** 编辑态勾选：原手绘圆圈 → COUI Checkbox（点击由所在行 / 卡片处理）。 */
@Composable
private fun SelectionBox(checked: Boolean) {
    Checkbox(state = if (checked) ToggleableState.On else ToggleableState.Off, onClick = null)
}

/** 已缓存的一集：原手绘行 → COUI BasicComponent（放在 CardListGroup 里，分隔线由库画）。 */
@Composable
private fun CompletedEpisodeRow(
    item: OfflineDownload,
    isPlaying: Boolean,
    editing: Boolean,
    checked: Boolean,
    onToggleSelect: () -> Unit,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val onClick: (() -> Unit)? = when {
        editing -> onToggleSelect
        !isPlaying -> onPlay
        else -> null
    }
    BasicComponent(
        modifier = Modifier.testTag("download_task_${item.id}"),
        onClick = onClick,
        role = if (editing) null else Role.Button,
        selected = isPlaying,
        startAction = {
            if (editing) {
                SelectionBox(checked)
            } else {
                EpisodeBadge(
                    background = if (isPlaying) colors.primary else colors.container4,
                ) {
                    if (isPlaying) {
                        Icon(COUIIcons.Play, contentDescription = "正在播放", tint = colors.onPrimary, modifier = Modifier.size(18.dp))
                    } else {
                        Text(item.episode.index.toString().padStart(2, '0'), style = styles.bodyM, color = colors.labelPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        endActions = {
            if (!editing && !isPlaying) {
                RoundIconButton(COUIIcons.Delete, "删除", "删除第 ${item.episode.index} 集", colors.labelSecondary, colors.container4, onDelete)
                Spacer(Modifier.width(6.dp))
                RoundIconButton(COUIIcons.Play, "播放", "播放第 ${item.episode.index} 集", colors.primaryText, colors.containerTheme, onPlay)
            }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "第 ${item.episode.index} 集",
                style = styles.bodyL,
                color = if (isPlaying) colors.primaryText else colors.labelPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            if (isPlaying) TagView("播放中")
        }
        Row(
            Modifier.padding(top = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (item.quality.isNotBlank()) TagView(downloadQualityLabel(item.quality))
            TagView(item.format.label)
            if (item.bytes > 0L) Text(CacheStorage.formatBytes(item.bytes), style = styles.bodyS, color = colors.labelSecondary)
        }
    }
}

@Composable
private fun EpisodeBadge(background: Color, content: @Composable () -> Unit) {
    Box(
        Modifier.size(38.dp).background(background, SquircleShape(11.dp)),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** 32dp 圆形操作钮：原手绘 Box + clickable → COUI IconButton（非材质，保留原底色）。 */
@Composable
private fun RoundIconButton(
    icon: ImageVector,
    description: String,
    clickLabel: String,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = clickLabel },
        material = false,
        backgroundColor = background,
        minWidth = 32.dp,
        minHeight = 32.dp,
        cornerRadius = 16.dp,
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(16.dp))
    }
}

/** 网格视图的一集：原 Surface + clickable + 描边 → COUI 可点 Card。 */
@Composable
private fun CompletedEpisodeGridTile(
    item: OfflineDownload,
    isPlaying: Boolean,
    editing: Boolean,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val highlighted = isPlaying || (editing && checked)
    Card(
        modifier = modifier.testTag("download_task_${item.id}").semantics { role = Role.Button },
        cornerRadius = 14.dp,
        colors = if (highlighted) {
            io.github.suqi8.coui.kmp.basic.CardDefaults.defaultColors(color = colors.containerTheme)
        } else {
            io.github.suqi8.coui.kmp.basic.CardDefaults.defaultColors()
        },
        onClick = onClick,
    ) {
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "第 ${item.episode.index} 集",
                    style = styles.bodyM,
                    color = if (highlighted) colors.primaryText else colors.labelPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    if (isPlaying) "播放中" else if (item.bytes > 0L) CacheStorage.formatBytes(item.bytes) else item.format.label,
                    style = styles.caption,
                    color = if (isPlaying) colors.primaryText else colors.labelSecondary,
                    maxLines = 1,
                )
            }
            if (editing) {
                Box(Modifier.align(Alignment.TopEnd)) { SelectionBox(checked) }
            }
        }
    }
}

/** 进行中的一集：原 Surface + 手绘行 → COUI Card + BasicComponent，进度条放 bottomAction。 */
@Composable
private fun ActiveDownloadTaskRow(
    item: OfflineDownload,
    editing: Boolean,
    checked: Boolean,
    onToggleSelect: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    val active = item.state == DownloadState.DOWNLOADING
    val failed = item.state == DownloadState.FAILED
    val progress = item.progress?.takeIf(Float::isFinite)?.coerceIn(0f, 1f)
    Card(CardInset) {
        BasicComponent(
            modifier = Modifier.testTag("download_task_${item.id}"),
            onClick = if (editing) onToggleSelect else null,
            startAction = {
                if (editing) {
                    SelectionBox(checked)
                } else {
                    EpisodeBadge(background = if (failed) colors.containerRed else colors.containerTheme) {
                        Text(
                            item.episode.index.toString().padStart(2, '0'),
                            style = styles.bodyM,
                            color = if (failed) colors.error else colors.primaryText,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            },
            endActions = {
                if (!editing) {
                    when (item.state) {
                        DownloadState.QUEUED, DownloadState.DOWNLOADING -> {
                            RoundIconButton(COUIIcons.Pause, "暂停", "暂停", colors.primaryText, colors.containerTheme, onPause)
                            Spacer(Modifier.width(6.dp))
                            RoundIconButton(COUIIcons.Close, "取消", "取消", colors.labelSecondary, colors.container4, onCancel)
                        }
                        DownloadState.PAUSED -> {
                            RoundIconButton(COUIIcons.Play, "继续", "继续", colors.primaryText, colors.containerTheme, onResume)
                            Spacer(Modifier.width(6.dp))
                            RoundIconButton(COUIIcons.Delete, "移除", "移除", colors.labelSecondary, colors.container4, onDelete)
                        }
                        DownloadState.FAILED, DownloadState.CANCELLED -> {
                            RoundIconButton(COUIIcons.Refresh, "重试", "重试", colors.primaryText, colors.containerTheme, onRetry)
                            Spacer(Modifier.width(6.dp))
                            RoundIconButton(COUIIcons.Delete, "移除", "移除", colors.labelSecondary, colors.container4, onDelete)
                        }
                        DownloadState.COMPLETED -> {}
                    }
                }
            },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("第 ${item.episode.index} 集", style = styles.bodyL, color = colors.labelPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                val statusLabel = when {
                    active && progress != null -> "${item.stage.ifEmpty { "下载中" }} ${(progress * 100).roundToInt()}%"
                    active -> item.stage.ifEmpty { "准备中" }
                    else -> item.state.title()
                }
                Text(
                    statusLabel,
                    style = styles.bodyS,
                    color = when (item.state) {
                        DownloadState.FAILED -> colors.error
                        DownloadState.PAUSED, DownloadState.CANCELLED -> colors.labelSecondary
                        else -> colors.primaryText
                    },
                )
            }
            if (active) {
                // progress == null 时为 COUI 不定进度动画（原 Material 不定进度条）。
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
            }
            val metaParts = buildList {
                if (item.quality.isNotBlank()) add(downloadQualityLabel(item.quality))
                add(item.format.label)
                if (active && item.totalBytes > 0L) {
                    add("${CacheStorage.formatBytes(item.downloadedBytes)} / ${CacheStorage.formatBytes(item.totalBytes)}")
                }
                if (active && item.speedBytesPerSec > 0L) add(formatDownloadSpeed(item.speedBytesPerSec))
            }
            Text(
                metaParts.joinToString(" · "),
                modifier = Modifier.padding(top = 4.dp),
                style = styles.bodyXS,
                color = colors.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val feedback = item.error ?: if (failed) "下载失败，请重试。" else null
            feedback?.let { Text(it, modifier = Modifier.padding(top = 2.dp), style = styles.bodyXS, color = colors.error) }
        }
    }
}

/**
 * 下载设置：原手绘卡片 + Material Switch / 分段 / TextButton / AlertDialog →
 * COUI 设置页写法（PreferenceCategory + Card + CardListGroup + Preference 行）。
 */
@Composable
internal fun DownloadSettingsScreen(manager: OfflineDownloadManager, onBack: () -> Unit) {
    val context = LocalContext.current
    val settings by manager.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val navClearance = LocalNavClearance.current
    val availableBytes = remember { availableDeviceStorageBytes(context) }
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles

    var formatOpen by rememberSaveable { mutableStateOf(false) }
    var formatPending by remember { mutableStateOf(false) }
    var formatError by rememberSaveable { mutableStateOf<String?>(null) }
    var directoryPending by remember { mutableStateOf(false) }
    var directoryError by rememberSaveable { mutableStateOf<String?>(null) }

    fun changeDirectory(uri: Uri?) {
        directoryPending = true
        directoryError = null
        scope.launch {
            try {
                manager.setDirectory(uri)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                directoryError = error.localizedMessage ?: "无法写入此目录，请选择其他文件夹。"
            } finally {
                directoryPending = false
            }
        }
    }
    val directoryPicker = rememberLauncherForActivityResult(OpenLocalDownloadDirectory) { uri ->
        if (uri != null) changeDirectory(uri)
    }

    DownloadPageScaffold(
        title = "下载设置",
        backLabel = "返回软件设置",
        backTag = "download_settings_back",
        onBack = onBack,
        modifier = Modifier.testTag("download_settings_screen"),
    ) { padding ->
        val scrollState = rememberScrollState()
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()
                    .couiVerticalScroll(scrollState)
                    .padding(padding)
                    .padding(bottom = 24.dp + navClearance),
            ) {
                PreferenceCategory(title = "网络与并发")
                Card(CardInset) {
                    CardListGroup {
                        item {
                            SwitchPreference(
                                checked = settings.wifiOnly,
                                onCheckedChange = { checked -> scope.launch { runCatching { manager.setWifiOnly(checked) } } },
                                title = "仅 Wi-Fi 下载",
                                modifier = Modifier.testTag("download_wifi_only"),
                                summary = "使用移动网络时自动暂停任务，避免消耗流量",
                            )
                        }
                    }
                }

                PreferenceCategory(title = "同时下载任务数")
                Card(CardInset) {
                    CardListGroup {
                        listOf(1 to "1 集", 2 to "2 集（推荐）", 3 to "3 集").forEach { (count, label) ->
                            item {
                                MarkPreference(
                                    title = label,
                                    checked = settings.maxConcurrent == count,
                                    onClick = { scope.launch { runCatching { manager.setMaxConcurrent(count) } } },
                                    modifier = Modifier.testTag("download_concurrent_$count"),
                                )
                            }
                        }
                    }
                }

                PreferenceCategory(title = "默认下载画质")
                Card(Modifier.padding(horizontal = 16.dp)) {
                    CardListGroup {
                        DownloadQualityOptions.forEach { option ->
                            item {
                                MarkPreference(
                                    title = downloadQualityLabel(option),
                                    checked = settings.defaultQuality == option,
                                    onClick = { scope.launch { runCatching { manager.setDefaultQuality(option) } } },
                                    modifier = Modifier.testTag("download_quality_${option.ifEmpty { "auto" }}"),
                                )
                            }
                        }
                    }
                }
                // 卡片下方说明：COUI 页脚说明样式，不再自定字号/边距。
                PagerFooterPreference(summary = "选集缓存时默认选用该画质，也可在选集面板临时调整", withExtraMarginBottom = false)

                PreferenceCategory(title = "保存目录")
                Card(CardInset) {
                    CardListGroup {
                        item {
                            val spaceText = availableBytes?.let { "按剧名自动建子文件夹保存 · 手机剩余可用 ${CacheStorage.formatBytes(it)}" }
                                ?: "按剧名自动建子文件夹保存"
                            BasicComponent(
                                title = settings.directoryName,
                                summary = spaceText,
                                modifier = Modifier.testTag("download_directory_name"),
                            )
                        }
                        item {
                            BasicComponent(
                                title = if (directoryPending) "正在校验目录…" else "选择文件夹",
                                titleColor = io.github.suqi8.coui.kmp.basic.BasicComponentDefaults.titleColor(color = colors.primaryText),
                                summary = directoryError,
                                summaryColor = io.github.suqi8.coui.kmp.basic.BasicComponentDefaults.summaryColor(color = colors.error),
                                modifier = Modifier.testTag("download_change_directory"),
                                enabled = !directoryPending,
                                role = Role.Button,
                                onClick = {
                                    directoryError = null
                                    try {
                                        directoryPicker.launch(settings.directoryUri?.let(Uri::parse))
                                    } catch (_: ActivityNotFoundException) {
                                        directoryError = "当前设备没有可用的文件夹选择器。"
                                    }
                                },
                            )
                        }
                        if (settings.directoryUri != null) {
                            item {
                                BasicComponent(
                                    title = "恢复默认",
                                    enabled = !directoryPending,
                                    role = Role.Button,
                                    onClick = { changeDirectory(null) },
                                )
                            }
                        }
                    }
                }

                PreferenceCategory(title = "封装格式")
                Card(CardInset) {
                    CardListGroup {
                        item {
                            // 弹窗选择用带值文本的 ArrowPreference（COUI ArrowPreferenceDemo 的 dialog 变体）。
                            ArrowPreference(
                                title = "封装格式",
                                summary = "推荐使用 MP4，兼容全部画质与设备播放器",
                                modifier = Modifier.testTag("download_choose_format"),
                                endActions = { SettingsValueText(settings.format.label) },
                                onClick = { formatError = null; formatOpen = true },
                            )
                        }
                    }
                }

                // 原底部说明文字 → COUI 页脚说明（同 fork SettingsFooter）。
                SettingsFooter("修改目录、画质或格式后，新加入的下载任务会使用新的设置。")
            }
        }

        if (formatOpen) {
            val blur = panelBlur(MaterialBlurDefaults::dialog)
            OverlayDialog(
                show = true,
                title = "选择封装格式",
                backgroundModifier = blur?.backgroundModifier ?: Modifier,
                backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
                materialStroke = blur != null,
                onDismissRequest = { if (!formatPending) formatOpen = false },
                customContent = {
                    Column(Modifier.fillMaxWidth().selectableGroup()) {
                        formatError?.let {
                            Text(it, modifier = Modifier.padding(horizontal = 24.dp), style = styles.bodyS, color = colors.error)
                        }
                        DownloadFormat.entries.forEach { format ->
                            RadioButtonPreference(
                                title = format.label,
                                selected = settings.format == format,
                                summary = if (format == DownloadFormat.MP4) "推荐 · 原画直出，支持 H.264 与 H.265"
                                else "兼容旧设备 · 仅支持 H.264 片源",
                                modifier = Modifier.testTag("download_format_${format.name}"),
                                enabled = !formatPending,
                                onClick = {
                                    formatPending = true
                                    formatError = null
                                    scope.launch {
                                        try {
                                            manager.setFormat(format)
                                            formatOpen = false
                                        } catch (cancelled: CancellationException) {
                                            throw cancelled
                                        } catch (_: Exception) {
                                            formatError = "无法保存文件格式，请重试。"
                                        } finally {
                                            formatPending = false
                                        }
                                    }
                                },
                            )
                        }
                    }
                },
            ) {
                DialogButtonBar(
                    negative = DialogButtonBarAction(text = "取消", enabled = !formatPending, onClick = { formatOpen = false }),
                    positive = null,
                )
            }
        }
    }
}

private object OpenLocalDownloadDirectory : ActivityResultContracts.OpenDocumentTree() {
    override fun createIntent(context: Context, input: Uri?): Intent =
        super.createIntent(context, input).putExtra(Intent.EXTRA_LOCAL_ONLY, true)
}

private fun DownloadState.title(): String = when (this) {
    DownloadState.QUEUED -> "排队中"
    DownloadState.DOWNLOADING -> "下载中"
    DownloadState.PAUSED -> "已暂停"
    DownloadState.COMPLETED -> "已完成"
    DownloadState.FAILED -> "下载失败"
    DownloadState.CANCELLED -> "已取消"
}
