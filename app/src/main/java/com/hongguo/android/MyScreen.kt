package com.hongguo.android

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.couiVerticalScroll
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.CardListGroupScope
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.ArrowRight
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Months
import io.github.suqi8.coui.kmp.layout.DialogButtonBar
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.layout.DialogDefaults
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.blur.MaterialBlurDefaults
import com.hongguo.android.ui.coui.panelBlur
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.suqi8.coui.kmp.icon.extended.Favorites
import io.github.suqi8.coui.kmp.icon.extended.Folder
import io.github.suqi8.coui.kmp.icon.extended.Info
import io.github.suqi8.coui.kmp.icon.extended.Ok
import io.github.suqi8.coui.kmp.icon.extended.Play
import io.github.suqi8.coui.kmp.icon.extended.Recent
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.icon.extended.Theme
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.PagerFooterPreference
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.preference.ButtonPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.hongguo.account.AccountSection
import com.hongguo.account.AccountState
import com.hongguo.android.ui.coui.CouiPageScaffold
import com.hongguo.android.ui.coui.CouiTopBarStyle
import com.hongguo.android.ui.coui.isWideWindow
import com.hongguo.tv.DisplayMode
import com.hongguo.tv.TvMode
import com.hongguo.tv.findActivity
import kotlinx.coroutines.launch

@Composable
internal fun MyScreen(
    state: HongguoUiState,
    model: HongguoViewModel,
    updateModel: UpdateViewModel,
    onOpenAccountSection: (AccountSection) -> Unit,
    accountName: String? = null,
    accountStatus: String = "登录后查看收藏、历史与预约",
    accountAvatar: String? = null,
    accountSignedIn: Boolean = false,
) {
    val openSettings = { model.selectTab(AppTab.SETTINGS) }
    // 关于软件 and 软件更新 are one merged page; its single entry in the menu below
    // is 关于软件, opening that page (the update flow lives on the page itself).
    val openAbout = { updateModel.showUpdateDialog() }
    val openLocalFavorites = { model.selectTab(AppTab.LOCAL_FAVORITES) }

    val navClearance = LocalNavClearance.current
    val accountCard: @Composable () -> Unit = {
        RefinedAccountCard(
            accountName = accountName,
            accountStatus = accountStatus,
            accountAvatar = accountAvatar,
            signedIn = accountSignedIn,
            onAccount = { onOpenAccountSection(AccountSection.FAVORITES) },
            onOpenAccountSection = onOpenAccountSection,
        )
    }
    val bento: @Composable () -> Unit = {
        MyBentoSection(
            latest = state.history.firstOrNull(),
            favoriteCount = state.chaseFavorites.size,
            historyCount = state.history.size,
            onContinue = { entry ->
                if (entry != null) model.openLibrary(entry) else model.selectTab(AppTab.HOME)
            },
            onFavorites = openLocalFavorites,
            onHistory = model::openPlayHistory,
        )
    }
    val downloadSummary by model.downloadManager.summary.collectAsStateWithLifecycle()
    val downloadStatus = when {
        downloadSummary.inProgressCount > 0 -> "下载中 ${downloadSummary.inProgressCount}"
        downloadSummary.pausedCount > 0 -> "已暂停 ${downloadSummary.pausedCount}"
        downloadSummary.completedCount > 0 -> "已下 ${downloadSummary.completedCount} 集"
        else -> null
    }
    val menu: @Composable (Modifier) -> Unit = { menuModifier ->
        MyMainMenuCard(
            watchStats = model.watchStats,
            onWatchStats = model::openWatchStats,
            downloadStatus = downloadStatus,
            onDownloads = model::openDownloadManager,
            onSettings = openSettings,
            onAbout = openAbout,
            modifier = menuModifier,
        )
    }

    // 卡片自己提供页边距；宽屏使用独立的账号栏和设置栏。
    CouiPageScaffold(
        title = "我的",
        topBarStyle = CouiTopBarStyle.Section,
        wide = isWideWindow(),
        modifier = Modifier.testTag("my_screen"),
    ) { scope ->
        // 横屏：账号卡与快捷数据在左，设置菜单在右；竖屏仍是原来的一整列。
        if (isWideLayout()) {
            val density = LocalDensity.current
            // 右栏只有一张菜单卡，跟左栏的账号卡保持同高。
            var accountCardHeight by remember { mutableStateOf(0.dp) }
            WarmTwoPane(
                contentPadding = scope.contentPadding,
                left = {
                    Column(
                        modifier = Modifier.padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(Modifier.onSizeChanged { accountCardHeight = with(density) { it.height.toDp() } }) {
                            accountCard()
                        }
                        PreferenceCategory(title = "继续观看")
                        bento()
                    }
                },
                rightScroll = true,
                right = {
                    Column(
                        modifier = Modifier.padding(bottom = 24.dp + navClearance),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        PreferenceCategory(title = "设置与关于")
                        menu(if (accountCardHeight > 0.dp) Modifier.heightIn(min = accountCardHeight) else Modifier)
                    }
                },
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .couiVerticalScroll(rememberScrollState())
                    .padding(scope.contentPadding)
                    .padding(bottom = 24.dp + navClearance),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                accountCard()
                PreferenceCategory(title = "继续观看")
                bento()
                PreferenceCategory(title = "设置与关于")
                menu(Modifier)
            }
        }
    }
}

@Composable
private fun RefinedAccountCard(
    accountName: String?,
    accountStatus: String,
    accountAvatar: String?,
    signedIn: Boolean,
    onAccount: () -> Unit,
    onOpenAccountSection: (AccountSection) -> Unit,
) {
    val shape = SquircleShape(22.dp)
    // 品牌渐变卡：渐变两端只走 COUI 槽位（cardBackground → container4），光晕是
    // primary 的低透明度，没有写死 hex；COUI Card 没有渐变背景槽位，所以这里
    // 保留自定义 Box 而不用 Card，描边已去掉、只留卡片本身的圆角。
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(COUITheme.colorScheme.cardBackground, COUITheme.colorScheme.container4))),
    ) {
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.TopEnd) {
            Box(
                Modifier.offset(x = 28.dp, y = (-32).dp).size(136.dp)
                    .background(Brush.radialGradient(listOf(COUITheme.colorScheme.primary.copy(alpha = 0.10f), Color.Transparent))),
            )
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.offset(x = 12.dp, y = (-12).dp).size(84.dp).alpha(0.05f),
            )
        }

        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("my_account_card")
                    .clickable(onClick = onAccount)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (signedIn) COUITheme.colorScheme.containerRed else COUITheme.colorScheme.container4),
                    contentAlignment = Alignment.Center,
                ) {
                    if (signedIn) {
                        val initial = accountName?.trim()?.firstOrNull()?.toString() ?: "果"
                        Text(initial, color = COUITheme.colorScheme.primaryText, style = COUITheme.textStyles.headlineS, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(COUIIcons.Contacts, null, Modifier.size(24.dp), tint = COUITheme.colorScheme.labelSecondary)
                    }
                    AccountAvatarImage(accountAvatar)
                }

                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = accountName ?: "登录红果账号",
                        color = COUITheme.colorScheme.labelPrimary,
                        style = COUITheme.textStyles.headlineXS,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (signedIn) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(COUITheme.colorScheme.success))
                        }
                        Text(
                            text = accountStatus,
                            color = COUITheme.colorScheme.labelSecondary,
                            style = COUITheme.textStyles.bodyXS,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (signedIn) COUITheme.colorScheme.container4 else COUITheme.colorScheme.containerRed,
                ) {
                    Text(
                        text = if (signedIn) "我的账号" else "去登录",
                        color = if (signedIn) COUITheme.colorScheme.labelPrimary else COUITheme.colorScheme.primaryText,
                        style = COUITheme.textStyles.bodyXS,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            if (signedIn) {
                // 品牌渐变卡内的分隔线不是设置行分隔线，用 COUI 自己的
                // HorizontalDivider（卡组之外的分隔线正应用它），不手绘 1dp Box。
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                AccountShortcut("我的预约", Modifier.fillMaxWidth().padding(horizontal = 4.dp).testTag("my_reservations")) {
                    onOpenAccountSection(AccountSection.RESERVATIONS)
                }
            }
        }
    }
}

@Composable
private fun AccountShortcut(label: String, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, modifier = Modifier.weight(1f), color = COUITheme.colorScheme.labelPrimary, style = COUITheme.textStyles.bodyM, fontWeight = FontWeight.Medium)
        Icon(COUIIcons.ChevronForward, null, modifier = Modifier.size(16.dp), tint = COUITheme.colorScheme.labelSecondary)
    }
}

@Composable
internal fun AccountStatGrid(
    count: Int,
    minCellWidth: Dp,
    modifier: Modifier = Modifier,
    content: @Composable (index: Int, modifier: Modifier) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val widthPerStat = minCellWidth * LocalDensity.current.fontScale
        val columns = when {
            maxWidth >= widthPerStat * count -> count
            maxWidth >= widthPerStat * 2 -> 2
            else -> 1
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (0 until count).chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    row.forEach { index -> content(index, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
internal fun AccountQuickStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = COUITheme.colorScheme.labelPrimary,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(SquircleShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Text(value, color = valueColor, style = COUITheme.textStyles.bodyXL, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(label, color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyXS, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MyBentoSection(
    latest: LibraryEntry?,
    favoriteCount: Int,
    historyCount: Int,
    onContinue: (LibraryEntry?) -> Unit,
    onFavorites: () -> Unit,
    onHistory: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        val posterWidth = minOf((maxWidth - 10.dp) * 7f / 12f, 168.dp)
        val titleLines = if (posterWidth < 132.dp * LocalDensity.current.fontScale) 3 else 2
        Row(Modifier.fillMaxWidth().height(posterWidth / DramaPosterRatio), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ContinueWatchingCard(latest, titleLines, Modifier.width(posterWidth), onClick = { onContinue(latest) })
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BentoStatTile(
                    label = "我的收藏",
                    count = favoriteCount,
                    icon = COUIIcons.Favorites,
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("my_favorites"),
                    onClick = onFavorites,
                )
                BentoStatTile(
                    label = "观看历史",
                    count = historyCount,
                    icon = COUIIcons.Recent,
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("my_history"),
                    onClick = onHistory,
                )
            }
        }
    }
}

@Composable
private fun ContinueWatchingCard(latest: LibraryEntry?, titleLines: Int, modifier: Modifier, onClick: () -> Unit) {
    val colors = COUITheme.colorScheme
    val hasPoster = latest != null && latest.card.cover.isNotBlank()
    val captionColor = if (hasPoster) Color.White else colors.labelPrimary
    val secondaryColor = if (hasPoster) Color.White.copy(alpha = .9f) else colors.labelSecondary
    val progress = latest?.completedCaption ?: when {
        latest == null -> "去首页找部好剧"
        latest.episodeIndex > 0 && latest.card.episodeCount > 0 -> {
            val percent = (100L * latest.episodeIndex / latest.card.episodeCount).coerceIn(1L, 100L)
            "第 ${latest.episodeIndex} 集 · 已看 $percent%"
        }
        latest.episodeIndex > 0 -> "第 ${latest.episodeIndex} 集 · ${libraryPositionLabel(latest.positionMs)}"
        latest.positionMs > 0 -> "看到 ${libraryPositionLabel(latest.positionMs)}"
        else -> "查看剧集"
    }
    Box(
        modifier.fillMaxHeight().clip(DramaPosterShape)
            .background(if (hasPoster) colors.container4 else colors.cardBackground)
            .testTag("my_continue_watching")
            .clickable(role = Role.Button, onClickLabel = if (latest == null) "前往首页" else "打开剧集详情", onClick = onClick),
    ) {
        if (hasPoster) {
            PosterArtwork(latest.card.cover, Modifier.matchParentSize().testTag("my_continue_poster"))
        } else {
            Box(Modifier.matchParentSize().padding(bottom = 48.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(52.dp).background(colors.containerRed, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(COUIIcons.Play, null, modifier = Modifier.size(26.dp), tint = colors.primaryText)
                }
            }
        }
        val scrim = if (hasPoster) Modifier.background(
            Brush.verticalGradient(
                0f to Color.Transparent,
                .25f to Color.Black.copy(alpha = .68f),
                1f to Color.Black.copy(alpha = .91f),
            ),
        ) else Modifier
        Column(
            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().then(scrim)
                .padding(start = 11.dp, end = 11.dp, top = if (hasPoster) 32.dp else 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            PosterCaption("继续追剧", 10.sp, 12.sp, secondaryColor, FontWeight.SemiBold)
            PosterCaption(
                latest?.card?.title ?: "还没有观看记录", 13.sp, 20.sp, captionColor, FontWeight.Bold,
                maxLines = titleLines, modifier = Modifier.weight(1f, fill = false),
            )
            PosterCaption(progress, 10.sp, 12.sp, secondaryColor)
            if (latest != null) WatchProgress(latest, Modifier.padding(top = 3.dp),
                track = if (hasPoster) Color.White.copy(alpha = .32f) else colors.container12, fill = colors.primary)
        }
    }
}

@Composable
private fun PosterCaption(
    text: String, minSize: TextUnit, maxSize: TextUnit, color: Color,
    weight: FontWeight = FontWeight.Normal, maxLines: Int = 1, modifier: Modifier = Modifier,
) {
    BasicText(
        text, modifier,
        style = COUITheme.textStyles.bodyM.copy(color = color, fontWeight = weight, lineHeight = 1.18.em, letterSpacing = 0.sp),
        autoSize = TextAutoSize.StepBased(minSize, maxSize, 1.sp),
        maxLines = maxLines, overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun BentoStatTile(
    label: String,
    count: Int,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                // COUI 第二十三轮：与设置行同一套官方图标用法（24dp COUI 图标、强调色），
                // 原来两张卡各配一色（primaryText / tips）是自定的；右侧箭头换成 COUI
                // ArrowPreference 跳转箭头本身（COUIIcons.Basic.ArrowRight，12×24dp，labelTertiary）。
                Icon(icon, null, Modifier.size(24.dp), tint = COUITheme.colorScheme.primary)
                Image(
                    imageVector = COUIIcons.Basic.ArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(width = 12.dp, height = 24.dp),
                    colorFilter = ColorFilter.tint(COUITheme.colorScheme.labelTertiary),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(label, color = COUITheme.colorScheme.labelPrimary, style = COUITheme.textStyles.bodyXL, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$count 部", color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyXS, maxLines = 1)
        }
    }
}

@Composable
private fun MyMainMenuCard(
    watchStats: WatchStatsStore,
    onWatchStats: () -> Unit,
    downloadStatus: String?,
    onDownloads: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 第二十三轮：照 ColorOS 分组习惯拆成两张卡——功能（观看统计、下载管理）/ 设置与关于。
    Column(modifier) {
    SettingsGroup {
        item {
            // 上游 #94 观看统计：本机记录，近 16 周热力图；右侧是今天的观看时长。
            val today = rememberWatchToday(watchStats)
            val stats by watchStats.state.collectAsStateWithLifecycle()
            val watched = stats.millisOn(today)
            SettingsEntry(
                title = "观看统计",
                summary = "本机记录 · 近 16 周",
                icon = COUIIcons.Months,
                value = if (watched > 0) "今日 ${formatWatchDuration(watched)}" else "今日未看",
                tag = "my_watch_stats",
                onClick = onWatchStats,
            )
        }
        item {
            // 上游 #53 离线下载：下载进度与离线视频。
            SettingsEntry(
                title = "下载管理",
                summary = "下载进度 · 离线视频",
                icon = COUIIcons.Download,
                value = downloadStatus,
                tag = "my_downloads",
                onClick = onDownloads,
            )
        }
    }
    SettingsGroup {
        item {
            SettingsEntry(
                title = stringResource(R.string.settings_title),
                icon = COUIIcons.Settings,
                tag = "my_settings",
                onClick = onSettings,
            )
        }
        item {
            // The merged page's single entry is 关于软件 (round 5 reversal: round 4
            // kept the 软件更新 entry and dropped this one). The entry opens the
            // merged 关于/更新 page — titled 关于软件, with the whole update flow
            // on it — and the update-available snackbar still deep-links to the
            // same page. The old 软件更新 row (with its status badge) is gone, so
            // the page has exactly one door, named after what the page is called.
            SettingsEntry(
                title = stringResource(R.string.settings_about),
                icon = COUIIcons.Info,
                value = "v${BuildConfig.VERSION_NAME}",
                tag = "my_about",
                onClick = onAbout,
            )
        }
    }
    }
}

@Composable
internal fun SettingsPage(
    title: String,
    onBack: () -> Unit,
    tag: String,
    topBarStyle: CouiTopBarStyle = CouiTopBarStyle.Large,
    content: @Composable () -> Unit,
) {
    val scrollState = rememberScrollState()
    val navClearance = LocalNavClearance.current
    CouiPageScaffold(
        title = title,
        onBack = onBack,
        wide = isWideWindow(),
        topBarStyle = topBarStyle,
        modifier = Modifier.testTag(tag),
    ) { scope ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                // The safe area belongs to the scroll content so the header can blur it as it passes underneath.
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()
                    .couiVerticalScroll(scrollState)
                    .padding(scope.contentPadding)
                    .padding(bottom = 24.dp + navClearance),
            ) { content() }
        }
    }
}

@Composable
/**
 * 设置分组：COUI example 设置页的分组写法（example/shared/.../page/SettingsPage.kt:115–128）——
 * 可选 [PreferenceCategory] 标题 + 左右 16dp、组间 16dp 的 [Card] + [CardListGroup]。
 * 第二十三轮：组间距 12→16dp，与 example（SettingsPage.kt:123）和 ColorOS 16/17 实拍（卡片间 16dp）一致。
 * [footer] 是 ColorOS 卡片下方的灰色说明，用 COUI [PagerFooterPreference]（不带页底额外边距）。
 */
internal fun SettingsGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    rows: CardListGroupScope.() -> Unit,
) {
    if (title != null) PreferenceCategory(title = title)
    Card(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = if (footer != null) 0.dp else 16.dp)) {
        CardListGroup(content = rows)
    }
    if (footer != null) PagerFooterPreference(summary = footer, withExtraMarginBottom = false)
}

/**
 * 设置行右侧的值文本。字号照 COUI example `PreferenceEndText`（PreferenceDemoParts.kt:216–226，bodyM 14sp）；
 * 颜色以 ColorOS 16/17 实拍为准（值文本 #666–#727272 ≈ labelSecondary），example 用的是更浅的 labelTertiary。
 */
@Composable
internal fun SettingsValueText(text: String, enabled: Boolean = true) {
    Text(
        text = text,
        style = COUITheme.textStyles.bodyM,
        color = if (enabled) COUITheme.colorScheme.labelSecondary else COUITheme.colorScheme.disabledNeutral,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun SettingsFooter(summary: String) {
    PagerFooterPreference(summary = summary)
}

@Composable
internal fun SystemSettingsScreen(
    state: HongguoUiState,
    accountState: AccountState = AccountState(),
    onAppearance: () -> Unit,
    onPlayback: () -> Unit,
    onAccount: () -> Unit,
    onStorage: () -> Unit,
    onDownloads: () -> Unit = {},
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var cacheBytes by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(Unit) { cacheBytes = CacheStorage.measure(context).totalBytes }

    SettingsPage(
        title = stringResource(R.string.settings_title),
        onBack = onBack,
        tag = "settings_screen",
        topBarStyle = CouiTopBarStyle.SettingsHome,
    ) {
        // 第二十三轮：ColorOS 16/17 设置首页不用分组标题，只靠卡片分组（实拍见
        // repos/coloros17-settings-ref），账号单独一张卡放最上面。分组：账号 / 外观·播放 / 下载·存储。
        SettingsGroup {
            item {
                SettingsEntry(
                    title = stringResource(R.string.settings_account),
                    summary = stringResource(R.string.settings_account_summary),
                    value = accountSettingsStatusPill(accountState),
                    icon = COUIIcons.Contacts,
                    tag = "settings_account",
                    onClick = onAccount,
                )
            }
        }
        SettingsGroup {
            item {
                SettingsEntry(
                    title = stringResource(R.string.settings_appearance),
                    summary = stringResource(R.string.settings_appearance_summary),
                    value = state.themeMode.orDefaultFor(state.themeStyle).label,
                    icon = COUIIcons.Theme,
                    tag = "settings_theme",
                    onClick = onAppearance,
                )
            }
            item {
                SettingsEntry(
                    title = stringResource(R.string.settings_playback),
                    summary = stringResource(R.string.settings_playback_summary),
                    value = playbackSpeedLabel(state.playbackSpeed),
                    icon = COUIIcons.Play,
                    tag = "settings_playback",
                    onClick = onPlayback,
                )
            }
        }
        SettingsGroup {
            item {
                SettingsEntry(
                    title = "下载设置",
                    summary = "仅 Wi-Fi、并发数、默认画质与保存目录",
                    icon = COUIIcons.Download,
                    tag = "settings_downloads",
                    onClick = onDownloads,
                )
            }
            item {
                SettingsEntry(
                    title = stringResource(R.string.settings_storage),
                    summary = stringResource(R.string.settings_storage_summary),
                    value = cacheBytes?.let(CacheStorage::formatBytes) ?: stringResource(R.string.settings_measure_pending),
                    icon = COUIIcons.Folder,
                    tag = "settings_storage",
                    onClick = onStorage,
                )
            }
        }
    }
}

@Composable
private fun SettingsEntry(
    title: String,
    icon: ImageVector,
    tag: String,
    summary: String? = null,
    value: String? = null,
    onClick: () -> Unit,
) {
    ArrowPreference(
        title = title,
        summary = summary,
        modifier = Modifier.testTag(tag),
        startAction = { SettingsGlyph(icon) },
        endActions = { if (value != null) SettingsValueText(value) },
        onClick = onClick,
    )
}

/**
 * COUI 第二十三轮：设置行的图标照 COUI 官方用法放进 ArrowPreference 的 startAction 槽位——
 * 一枚 24dp 的 COUI 图标、主题强调色着色，不加底块（COUI example `CatalogPages.CategoryRow` /
 * `labEntry`：`Icon(..., tint = COUITheme.colorScheme.primary, modifier = Modifier.size(24.dp))`）。
 * 图标与文字的 16dp 间距由 BasicComponent 自带（`BasicComponentDefaults.StartActionSpacing`）。
 * 原来的 34dp 彩色半透明圆角底块 + 每项自配颜色是自绘的，已去掉。
 */
@Composable
private fun SettingsGlyph(icon: ImageVector) {
    Icon(icon, null, Modifier.size(24.dp), tint = COUITheme.colorScheme.primary)
}

@Composable
internal fun ThemeStyleScreen(state: HongguoUiState, model: HongguoViewModel, onBack: () -> Unit) {
    SettingsPage(stringResource(R.string.settings_appearance), onBack, "theme_screen") {
        SettingsGroup(title = stringResource(R.string.settings_display_appearance)) {
            item {
                OverlayDropdownPreference(
                    items = ThemeMode.entries.map { it.label },
                    selectedIndex = state.themeMode.orDefaultFor(state.themeStyle).ordinal,
                    title = stringResource(R.string.settings_color_mode),
                    modifier = Modifier.testTag("theme_mode"),
                    onSelectedIndexChange = { model.setThemeMode(ThemeMode.entries[it]) },
                )
            }
            // 第二十七轮：主题色。照 COUI 官方示例 app 设置页「Key color」的写法用 OverlayDropdownPreference
            // （coui-src example/shared/.../page/SettingsPage.kt:146–163），选中即全应用生效并持久化。
            item {
                OverlayDropdownPreference(
                    items = ThemeAccent.entries.map { it.label },
                    selectedIndex = state.themeAccent.ordinal,
                    title = stringResource(R.string.settings_theme_accent),
                    summary = stringResource(R.string.settings_theme_accent_summary),
                    modifier = Modifier.testTag("theme_accent"),
                    onSelectedIndexChange = { model.setThemeAccent(ThemeAccent.entries[it]) },
                )
            }
            item {
                OverlayDropdownPreference(
                    items = AppThemeStyle.entries.map { it.label },
                    selectedIndex = state.themeStyle.ordinal,
                    title = stringResource(R.string.settings_page_layout),
                    modifier = Modifier.testTag("settings_theme_style"),
                    onSelectedIndexChange = { model.setThemeStyle(AppThemeStyle.entries[it]) },
                )
            }
        }
        SettingsGroup(title = stringResource(R.string.settings_display_device)) {
            item { DisplayModeSetting() }
        }
    }
}

@Composable
private fun DisplayModeSetting() {
    val context = LocalContext.current
    var mode by remember(context) { mutableStateOf(TvMode.read(context)) }
    OverlayDropdownPreference(
        items = DisplayMode.entries.map { it.label },
        selectedIndex = mode.ordinal,
        title = "界面模式",
        modifier = Modifier.testTag("settings_display_mode"),
        summary = "自动识别电视与机顶盒",
        onSelectedIndexChange = { index ->
            val option = DisplayMode.entries[index]
            if (option != mode) {
                mode = option
                val activity = context.findActivity()
                if (activity != null) TvMode.applySelectionFromPhone(activity, option)
                else TvMode.write(context, option)
            }
        },
    )
}

@Composable
internal fun PlaybackSettingsScreen(state: HongguoUiState, model: HongguoViewModel, onBack: () -> Unit) {
    SettingsPage(
        title = stringResource(R.string.settings_playback),
        onBack = onBack,
        tag = "playback_screen",
    ) {
        // 第二十三轮：原「播放」一组 8 项照 ColorOS 设置的分组习惯拆开：连播与预加载 / 默认画质与倍速 /
        // 后台与画中画 / 播放界面（竖屏状态栏 + 弹幕）。设置项与行为不变。
        SettingsGroup(title = "连播与预加载") {
            item {
                SettingSwitch(
                    title = "自动连播下一集",
                    subtitle = "本集结束后自动切集",
                    checked = state.autoPlayNext,
                    tag = "settings_autoplay",
                    onChange = model::setAutoPlayNext,
                )
            }
            item {
                SettingSwitch(
                    title = "下一集预加载",
                    subtitle = "关闭可节省流量",
                    checked = state.preloadNext,
                    tag = "settings_preload",
                    onChange = model::setPreloadNext,
                )
            }
            item {
                SettingSwitch(
                    title = "推荐预加载",
                    subtitle = "提前准备下一部的续播集",
                    checked = state.preloadRecommend,
                    tag = "settings_preload_recommend",
                    onChange = model::setPreloadRecommend,
                )
            }
        }
        SettingsGroup(title = "默认画质与倍速", footer = "所选清晰度不可用时自动匹配相近档位。") {
            item {
                OverlayDropdownPreference(
                    items = PlaybackQualities.map(::playbackQualityLabel),
                    selectedIndex = PlaybackQualities.indexOf(state.playbackQuality).coerceAtLeast(0),
                    title = "默认播放清晰度",
                    modifier = Modifier.testTag("settings_quality"),
                    onSelectedIndexChange = { model.setDefaultPlaybackQuality(PlaybackQualities[it]) },
                )
            }
            item {
                OverlayDropdownPreference(
                    items = PlaybackSpeeds.map(::playbackSpeedLabel),
                    selectedIndex = PlaybackSpeeds.indexOf(state.playbackSpeed).coerceAtLeast(0),
                    title = "默认播放倍速",
                    modifier = Modifier.testTag("settings_speed"),
                    onSelectedIndexChange = { model.setPlaybackSpeed(PlaybackSpeeds[it]) },
                )
            }
        }
        SettingsGroup(title = "后台与画中画") {
            item {
                SettingSwitch(
                    title = "自动进入画中画",
                    subtitle = "返回桌面时继续播放",
                    checked = state.autoPictureInPicture,
                    tag = "settings_auto_pip",
                    onChange = model::setAutoPictureInPicture,
                )
            }
            item {
                SettingSwitch(
                    title = "后台播放",
                    subtitle = "切出应用或锁屏时继续播放音频，并显示播控通知",
                    checked = state.backgroundPlayback,
                    tag = "settings_background_playback",
                    onChange = model::setBackgroundPlayback,
                )
            }
        }
        SettingsGroup(title = "播放界面", footer = "弹幕显示样式可在播放页调整。") {
            item {
                SettingSwitch(
                    title = "竖屏默认隐藏状态栏",
                    subtitle = "也可在播放页双指缩放切换",
                    checked = state.portraitHideStatusBar,
                    tag = "settings_portrait_hide_status_bar",
                    onChange = model::setPortraitHideStatusBar,
                )
            }
            item {
                SettingSwitch(
                    title = "默认开启官方弹幕",
                    subtitle = "进入播放页时显示官方弹幕",
                    checked = state.danmaku.enabled,
                    tag = "settings_danmaku",
                    onChange = model::setDanmakuEnabled,
                )
            }
        }
        SettingsGroup(
            modifier = Modifier.testTag("settings_gestures_card"),
            title = "横屏手势",
            footer = "长按画面可临时加速；长按后下滑锁定倍速，再次长按下滑解除。",
        ) {
            item {
                OverlayDropdownPreference(
                    items = LandscapeVerticalGesture.entries.map { it.label },
                    selectedIndex = state.playerGestures.leftVertical.ordinal,
                    title = "左侧上下滑动",
                    modifier = Modifier.testTag("settings_gesture_left"),
                    onSelectedIndexChange = { model.setLandscapeLeftGesture(LandscapeVerticalGesture.entries[it]) },
                )
            }
            item {
                OverlayDropdownPreference(
                    items = LandscapeVerticalGesture.entries.map { it.label },
                    selectedIndex = state.playerGestures.middleVertical.ordinal,
                    title = "中间上下滑动",
                    summary = "设为切换剧集后，上滑下一集、下滑上一集",
                    modifier = Modifier.testTag("settings_gesture_middle"),
                    onSelectedIndexChange = { model.setLandscapeMiddleGesture(LandscapeVerticalGesture.entries[it]) },
                )
            }
            item {
                OverlayDropdownPreference(
                    items = LandscapeVerticalGesture.entries.map { it.label },
                    selectedIndex = state.playerGestures.rightVertical.ordinal,
                    title = "右侧上下滑动",
                    modifier = Modifier.testTag("settings_gesture_right"),
                    onSelectedIndexChange = { model.setLandscapeRightGesture(LandscapeVerticalGesture.entries[it]) },
                )
            }
            item {
                OverlayDropdownPreference(
                    items = LandscapeHorizontalGesture.entries.map { it.label },
                    selectedIndex = state.playerGestures.horizontal.ordinal,
                    title = "左右滑动",
                    modifier = Modifier.testTag("settings_gesture_horizontal"),
                    onSelectedIndexChange = { model.setLandscapeHorizontalGesture(LandscapeHorizontalGesture.entries[it]) },
                )
            }
        }
    }
}

/** 存储设置: 实时展示视频/封面/更新包缓存占用并支持单项与一键清理. */
@Composable
internal fun StorageSettingsScreen(
    updateState: UpdateUiState,
    updateModel: UpdateViewModel,
    model: HongguoViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var snapshot by remember { mutableStateOf(CacheSnapshot()) }
    var loading by remember { mutableStateOf(true) }
    var clearing by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        snapshot = CacheStorage.measure(context)
        loading = false
    }

    fun clearSingle(category: CacheCategory, label: String) {
        if (clearing) return
        if (category == CacheCategory.UPDATES && updateState.downloading) {
            feedback = "更新包正在下载中，暂不可清理"
            return
        }
        val before = when (category) {
            CacheCategory.MEDIA -> snapshot.mediaBytes
            CacheCategory.IMAGE -> snapshot.imageBytes
            CacheCategory.UPDATES -> snapshot.updatesBytes
        }
        if (before <= 0L) return
        clearing = true
        scope.launch {
            snapshot = CacheStorage.clear(context, category, allowUpdatesCleanup = !updateState.downloading)
            if (category == CacheCategory.UPDATES && !updateState.downloading) {
                updateModel.clearDownloadedFile()
            }
            feedback = "已清理$label（释放 ${CacheStorage.formatBytes(before)}）"
            clearing = false
        }
    }

    fun clearAll() {
        if (clearing || snapshot.totalBytes <= 0L) return
        val before = snapshot.totalBytes
        clearing = true
        scope.launch {
            val allowUpdates = !updateState.downloading
            snapshot = CacheStorage.clearAll(context, allowUpdatesCleanup = allowUpdates)
            if (allowUpdates) updateModel.clearDownloadedFile()
            val freed = (before - snapshot.totalBytes).coerceAtLeast(0L)
            feedback = if (allowUpdates) "已清理全部缓存（释放 ${CacheStorage.formatBytes(freed)}）"
            else "已清理视频与图片缓存，正在下载的更新包已跳过"
            clearing = false
        }
    }

    SettingsPage(
        title = stringResource(R.string.settings_storage),
        onBack = onBack,
        tag = "storage_screen",
    ) {
        // 第二十三轮：原自绘的大号占用数字、三段占比条、图例圆点、胶囊标签、绿色提示条和彩色圆点行
        // 全部换成 COUI 设置行（ColorOS「存储空间 / 清除缓存」的列表写法）：占用是带值文本的行，
        // 一键清理是蓝色文字按钮行，分项清理用 COUI ButtonPreference（行尾官方小按钮，
        // coui-preference/.../ButtonPreference.kt:56–76，参数全默认）。
        val canClearAll = !loading && !clearing && snapshot.totalBytes > 0L
        SettingsGroup(title = "缓存占用", footer = feedback) {
            item {
                BasicComponent(
                    title = "当前缓存占用",
                    summary = if (loading) null else "视频 ${CacheStorage.formatBytes(snapshot.mediaBytes)} · 图片 ${CacheStorage.formatBytes(snapshot.imageBytes)} · 安装包 ${CacheStorage.formatBytes(snapshot.updatesBytes)}",
                    endActions = { SettingsValueText(if (loading) "计算中…" else CacheStorage.formatBytes(snapshot.totalBytes)) },
                )
            }
            item {
                BasicComponent(
                    title = when {
                        clearing -> "正在清理缓存…"
                        canClearAll -> "一键清理全部缓存"
                        else -> "缓存已清空"
                    },
                    titleColor = BasicComponentDefaults.titleColor(color = COUITheme.colorScheme.primaryText),
                    modifier = Modifier.testTag("storage_clear_all"),
                    enabled = canClearAll,
                    role = Role.Button,
                    onClick = ::clearAll,
                )
            }
        }
        SettingsGroup(title = "分项清理") {
            item {
                CacheItemRow(
                    title = "视频播放缓存",
                    subtitle = "剧集分段缓冲与预加载文件",
                    bytes = snapshot.mediaBytes,
                    enabled = !loading && !clearing && snapshot.mediaBytes > 0L,
                    tag = "storage_clear_media",
                    onClear = { clearSingle(CacheCategory.MEDIA, "视频播放缓存") },
                )
            }
            item {
                CacheItemRow(
                    title = "封面图片缓存",
                    subtitle = "首页、榜单与收藏剧集封面",
                    bytes = snapshot.imageBytes,
                    enabled = !loading && !clearing && snapshot.imageBytes > 0L,
                    tag = "storage_clear_image",
                    onClear = { clearSingle(CacheCategory.IMAGE, "封面图片缓存") },
                )
            }
            item {
                CacheItemRow(
                    title = "更新安装包",
                    subtitle = if (updateState.downloading) "正在下载更新包，暂不可清理" else "已下载待安装或残留的 APK",
                    bytes = snapshot.updatesBytes,
                    enabled = !loading && !clearing && !updateState.downloading && snapshot.updatesBytes > 0L,
                    tag = "storage_clear_updates",
                    onClear = { clearSingle(CacheCategory.UPDATES, "更新安装包") },
                )
            }
        }
        val watchStatsState by model.watchStats.state.collectAsStateWithLifecycle()
        SettingsGroup(title = "观看统计") {
            item { ClearWatchStatsRow(enabled = watchStatsState.dayMillis.isNotEmpty()) { model.watchTimeTracker.clear() } }
        }
        SettingsFooter(summary = stringResource(R.string.settings_storage_privacy))
    }
}

/** 清空本机观看统计（上游 #94）；观看历史和续播进度不受影响。 */
@Composable
internal fun ClearWatchStatsRow(enabled: Boolean, onClear: () -> Unit) {
    var confirming by remember { mutableStateOf(false) }
    ArrowPreference(
        title = "清空观看统计",
        summary = if (enabled) "删除本机观看时长与热力图数据" else "暂无记录",
        enabled = enabled,
        modifier = Modifier.testTag("storage_clear_watch_stats"),
        onClick = { confirming = true },
    )
    if (confirming) {
        val blur = panelBlur(MaterialBlurDefaults::dialog)
        OverlayDialog(
            show = true,
            title = "清空观看统计？",
            backgroundModifier = blur?.backgroundModifier ?: Modifier,
            backgroundColor = blur?.backgroundColor ?: DialogDefaults.backgroundColor(),
            materialStroke = blur != null,
            onDismissRequest = { confirming = false },
            customContent = {
                Text(
                    "将永久删除本机所有观看时长和热力图数据。观看历史和续播进度会保留。",
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = COUITheme.textStyles.bodyM,
                )
            },
        ) {
            DialogButtonBar(
                negative = DialogButtonBarAction(text = "取消", onClick = { confirming = false }),
                positive = null,
                neutral = DialogButtonBarAction(text = "确认清空", onClick = { confirming = false; onClear() }),
            )
        }
    }
}

/** 分项清理行：COUI ButtonPreference，摘要带占用大小，行尾官方小按钮（参数全默认）。 */
@Composable
private fun CacheItemRow(
    title: String,
    subtitle: String,
    bytes: Long,
    enabled: Boolean,
    tag: String,
    onClear: () -> Unit,
) {
    ButtonPreference(
        title = title,
        summary = "$subtitle · ${CacheStorage.formatBytes(bytes)}",
        buttonText = if (bytes > 0L) "清理" else "已清",
        onButtonClick = onClear,
        modifier = Modifier.testTag(tag),
        enabled = enabled,
    )
}

/**
 * The 关于软件 content, hosted at the bottom of the merged 关于软件 page since the
 * two pages merged: the app identity block and the 开源信息 group, unchanged in
 * entries and behaviour. The "about_screen" tag moved with the content so
 * existing tests keep finding it.
 */
@Composable
internal fun AboutSoftwareSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val colors = COUITheme.colorScheme
    val styles = COUITheme.textStyles
    Column(modifier = modifier.testTag("about_screen")) {
        // The identity block: app name over version, centered — the ColorOS about
        // header's arrangement, composed for a section in the middle of a page
        // rather than the top of a standalone about page. It deliberately does
        // not use AppInfoPreference: that component's icon-less mode still
        // reserves the removed icon's 42.dp top margin (its IconTopMargin is
        // applied to the name when no icon is passed), which is exactly the
        // orphaned gap this section was left with when the app icon came out in
        // round 4. The block keeps the component's own text styles and colors
        // (headlineM name over bodyXS version, labelPrimary / labelSecondary —
        // AppInfoPreferenceDefaults' palette) with spacing chosen for this
        // section: 24.dp above the name, 4.dp between name and version, 20.dp
        // below before the first group, so the block reads as a designed header
        // in the page's rhythm instead of text floating in the icon's hole.
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 20.dp).testTag("about_app_info"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.settings_about_app_name),
                style = styles.headlineM,
                color = colors.labelPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = styles.bodyXS,
                color = colors.labelSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        SettingsGroup(title = stringResource(R.string.settings_about_open_source)) {
            item {
                ArrowPreference(
                    title = stringResource(R.string.settings_about_repository),
                    summary = BuildConfig.UPDATE_REPOSITORY,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/${BuildConfig.UPDATE_REPOSITORY}")),
                            )
                        }
                    },
                )
            }
            item {
                BasicComponent(
                    title = stringResource(R.string.settings_about_license),
                    endActions = {
                        Text("GPL-3.0-only", color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyS)
                    },
                )
            }
        }
    }
}

@Composable
internal fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    val switchHaptics = rememberAppHaptics()
    SwitchPreference(
        checked = checked,
        onCheckedChange = { switchHaptics(AppHaptic.Toggle); onChange(it) },
        title = title,
        summary = subtitle,
        modifier = Modifier.testTag(tag),
        enabled = enabled,
    )
}

/** Account avatar over its placeholder; the placeholder stays while loading, without an avatar, or when the image fails. */
@Composable
internal fun AccountAvatarImage(url: String?) {
    if (url.isNullOrBlank()) return
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current).data(url).crossfade(AppMotion.ImageCrossfadeMillis).build(),
        contentDescription = "账号头像",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
}
