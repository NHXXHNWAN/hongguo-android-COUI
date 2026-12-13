package com.hongguo.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.hongguo.android.ui.AppearFade
import com.hongguo.android.ui.coui.CouiLazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongguo.account.AccountSection
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountState
import com.hongguo.account.AccountViewModel
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.TabRow
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.CloudFill
import java.util.Locale

/** Cloud panel owns its scroll container; it never upgrades a website-only session to a cloud owner. */
@Composable
internal fun CloudLibraryContent(
    accountModel: AccountViewModel,
    onOpenLibrary: (LibraryEntry) -> Unit,
    onSignIn: () -> Unit,
) {
    val state by accountModel.state.collectAsStateWithLifecycle()
    val owner = accountModel.ownerKey
    LaunchedEffect(owner, state.sessionStatus) {
        if (owner != null && state.sessionStatus == AccountSessionStatus.LOGGED_IN && !state.busy) accountModel.refresh()
    }
    var removeTarget by remember(owner, state.sessionStatus) { mutableStateOf<LibraryEntry?>(null) }
    CouiLazyColumn(
        modifier = Modifier.fillMaxSize().testTag("cloud_library"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp).plusNavClearance(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.message?.let { message -> item { AccountNotice(message, "知道了", accountModel::consumeMessage, tag = "cloud_message") } }
        if (state.sessionStatus == AccountSessionStatus.LOGGED_IN && state.profile != null) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = state.profile?.nickname?.ifBlank { "红果账号" }.orEmpty(),
                        color = COUITheme.colorScheme.labelSecondary,
                        style = COUITheme.textStyles.bodyXS,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton("账号管理", onClick = onSignIn)
                }
            }
            cloudLibraryItems(state, accountModel, onOpenLibrary, { removeTarget = it }, showTitle = false)
        } else {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp).testTag("cloud_account_status"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // COUI 没有 CloudQueue 图标，用实心云图标代替。
                    Icon(COUIIcons.CloudFill, null, Modifier.size(36.dp), tint = COUITheme.colorScheme.labelSecondary)
                    Text(
                        text = when (state.sessionStatus) {
                            AccountSessionStatus.WEBSITE_ONLY -> "官网已登录，云片单待连接"
                            AccountSessionStatus.NEEDS_VERIFICATION -> "账号需要重新验证"
                            AccountSessionStatus.RESTORING -> "正在确认已保存账号"
                            else -> "连接红果账号，查看云片单"
                        },
                        color = COUITheme.colorScheme.labelPrimary,
                        fontWeight = FontWeight.SemiBold,
                        style = COUITheme.textStyles.headlineS,
                    )
                    Text(
                        text = when (state.sessionStatus) {
                            AccountSessionStatus.WEBSITE_ONLY -> "连接账号后可查看收藏、点赞和预约。"
                            AccountSessionStatus.NEEDS_VERIFICATION -> "已保留账号和上次读取的片单，验证完成后可继续使用。"
                            AccountSessionStatus.RESTORING -> "确认完成后会显示账号的收藏、点赞和预约。"
                            else -> "登录后可查看账号的收藏、点赞和预约。"
                        },
                        color = COUITheme.colorScheme.labelSecondary,
                        style = COUITheme.textStyles.bodyM,
                        lineHeight = 22.sp,
                    )
                    if (state.sessionStatus == AccountSessionStatus.RESTORING) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                    Button(onClick = onSignIn, modifier = Modifier.testTag("cloud_open_account"),
                        colors = ButtonDefaults.buttonColorsPrimary()) {
                        Text(if (state.sessionStatus == AccountSessionStatus.SIGNED_OUT) "登录红果账号" else "打开账号管理", style = COUITheme.textStyles.bodyM)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
    AccountConfirmationDialogs(false, {}, {}, removeTarget, { removeTarget = null }, { entry ->
        removeTarget = null
        accountModel.setFavorite(entry.card, false, owner)
    })
}

private val cloudLibrarySections = listOf(
    AccountSection.FAVORITES to "收藏",
    AccountSection.LIKES to "点赞",
    AccountSection.RESERVATIONS to "预约",
)

/** Shared account library entries, also embedded in the account page without nested scrolling. */
internal fun LazyListScope.cloudLibraryItems(
    state: AccountState,
    accountModel: AccountViewModel,
    onOpenLibrary: (LibraryEntry) -> Unit,
    onRemove: (LibraryEntry) -> Unit,
    showTitle: Boolean = true,
    showHeaderRefresh: Boolean = true,
    horizontalPadding: Dp = 0.dp,
) {
    val selectedIndex = cloudLibrarySections.indexOfFirst { it.first == state.selectedSection }.coerceAtLeast(0)
    val selectedSection = cloudLibrarySections[selectedIndex].first
    val counts = mapOf(
        AccountSection.FAVORITES to state.favorites.size,
        AccountSection.LIKES to state.likes.size,
        AccountSection.RESERVATIONS to state.reservations.size,
    )

    item(key = "cloud_shelf_tabs") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // COUI 第二十轮（B4）：收藏 / 点赞 / 预约改用 COUI TabRow（COUITabLayout：滑动指示条、
                // 按下即响应与触感都是库自带）。TabRow 只收文字，数量拼进标签（「收藏 12」）。
                val tabLabels = cloudLibrarySections.map { (section, title) -> "$title ${counts[section] ?: 0}" }
                TabRow(
                    tabs = tabLabels,
                    selectedTabIndex = selectedIndex,
                    onTabSelected = { accountModel.selectSection(cloudLibrarySections[it].first) },
                    modifier = Modifier.weight(1f).testTag("account_section_tabs"),
                    // 外层 Column 已按页面留了水平边距，不再叠 COUI 默认的 16dp 首尾边距。
                    horizontalMargin = 0.dp,
                )
                if (showHeaderRefresh) {
                    if (state.busy) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    TextButton("刷新", onClick = accountModel::refresh,
                        enabled = !state.busy,
                        modifier = Modifier.testTag("account_refresh"))
                } else if (showTitle) {
                    Text(
                        text = "我的记录",
                        color = COUITheme.colorScheme.labelSecondary,
                        style = COUITheme.textStyles.bodyXS,
                    )
                }
            }
            // COUI TabRow 自带底部轨道线与滑动指示条，不再另画分隔线。
            // The account page shows these in its hero header.
            if (!showTitle) {
                accountStatsLine(state)?.let {
                    Text(it, color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyXS, modifier = Modifier.padding(top = 10.dp).testTag("account_stats"))
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }

    val (rawEntries, error, emptyMessage) = when (selectedSection) {
        AccountSection.LIKES -> Triple(state.likes, state.likesError, "暂时没有读取到点赞作品")
        AccountSection.RESERVATIONS -> Triple(state.reservations, state.reservationsError, "暂时没有读取到预约作品")
        else -> Triple(state.favorites, state.favoritesError, "暂时没有读取到收藏作品")
    }
    val entries = if (selectedSection == AccountSection.RESERVATIONS) {
        rawEntries.sortedWith(
            compareBy<LibraryEntry>(
                { if (it.card.id in state.reservationOnlineIds) 1 else 0 },
                { if (it.updatedAt > 0L) 0 else 1 },
                { it.updatedAt },
            ),
        )
    } else rawEntries
    error?.let {
        item(key = "cloud_shelf_error") {
            Box(Modifier.padding(horizontal = horizontalPadding, vertical = 4.dp)) {
                AccountNotice(it, "重试", accountModel::refresh, !state.busy, "account_list_error")
            }
        }
    }
    if (entries.isEmpty() && error == null) {
        item(key = "cloud_shelf_empty") {
            Box(Modifier.padding(horizontal = horizontalPadding, vertical = 4.dp)) {
                AccountNotice(if (state.busy) "正在读取账号片单…" else emptyMessage, tag = "account_empty")
            }
        }
    }
    items(entries.chunked(3), key = { row -> selectedSection.name + ":" + row.first().card.id }) { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = horizontalPadding, end = horizontalPadding, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            row.forEach { entry ->
                Column(Modifier.weight(1f)) {
                    AccountLibraryCell(
                        entry = entry,
                        section = selectedSection,
                        canOpen = selectedSection != AccountSection.RESERVATIONS || entry.card.id in state.reservationOnlineIds,
                        uncertain = entry.card.id in state.favoriteUncertainIds,
                        favoriteBusy = entry.card.id in state.favoriteBusyIds,
                        modifier = Modifier.fillMaxWidth(),
                        onOpen = { onOpenLibrary(entry) },
                        onRemove = { onRemove(entry) },
                        onResolve = { accountModel.resolveFavorite(entry.card.id) },
                        releaseText = state.reservationReleaseTexts[entry.card.id].orEmpty(),
                    )
                    if (selectedSection == AccountSection.RESERVATIONS) {
                        CancelReservationButton(entry.card, state, accountModel)
                    }
                }
            }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** 红果号与平台计数；计数取不到时不显示。 */
internal fun accountStatsLine(state: AccountState): String? {
    val stats = state.stats
    return listOfNotNull(
        state.profile?.id?.takeIf { it.isNotBlank() }?.let { "红果号 $it" },
        stats?.follows?.let { "关注 $it" },
        stats?.fans?.let { "粉丝 $it" },
        stats?.likes?.let { "获赞 $it" },
    ).joinToString(" · ").ifEmpty { null }
}

@Composable
private fun AccountLibraryCell(
    entry: LibraryEntry,
    section: AccountSection,
    canOpen: Boolean,
    uncertain: Boolean,
    favoriteBusy: Boolean,
    modifier: Modifier,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    onResolve: () -> Unit,
    releaseText: String = "",
) {
    val epBadge = if (entry.card.episodeCount > 0) "全 ${entry.card.episodeCount} 集" else null
    val reservationCaption = if (section == AccountSection.RESERVATIONS) {
        if (canOpen) "已上线" else releaseLabel(releaseText, entry.updatedAt).ifEmpty { "上线时间暂未公布" }
    } else null

    Column(
        modifier = modifier
            .clickable(enabled = canOpen, role = Role.Button, onClick = onOpen)
            .testTag("account_entry_${entry.card.id}"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Cover(entry.card.cover, Modifier.fillMaxWidth().aspectRatio(DramaPosterRatio)) {
            if (section != AccountSection.RESERVATIONS && epBadge != null) {
                // 封面底部黑色渐变罩 + 半透明黑角标底：保证集数文字在任意封面上
                // 可读，是图片上的遮罩而非主题色，保留 Color.Black。
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(42.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.66f)))),
                )
                AppearFade(Modifier.align(Alignment.BottomStart)) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                    Text(
                        text = epBadge,
                        color = COUITheme.colorScheme.labelOnColor.copy(alpha = 0.94f),
                        style = COUITheme.textStyles.caption,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                    }
                }
            }
        }
        Text(
            text = entry.card.title,
            color = COUITheme.colorScheme.labelPrimary,
            style = COUITheme.textStyles.bodyS,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (reservationCaption != null) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (canOpen) COUITheme.colorScheme.success.copy(alpha = 0.12f) else COUITheme.colorScheme.containerRed)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = reservationCaption,
                    color = if (canOpen) COUITheme.colorScheme.success else COUITheme.colorScheme.primaryText,
                    style = COUITheme.textStyles.caption,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (section == AccountSection.FAVORITES) {
            if (favoriteBusy) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
            } else if (uncertain) {
                TextButton("核对状态", onClick = onResolve,
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .testTag("account_favorite_resolve_${entry.card.id}"),
                    insideMargin = PaddingValues(0.dp))
            } else {
                TextButton("取消收藏", onClick = onRemove,
                    modifier = Modifier
                        .padding(vertical = 2.dp)
                        .testTag("account_favorite_remove_${entry.card.id}"),
                    insideMargin = PaddingValues(0.dp))
            }
        }
    }
}

@Composable
internal fun AccountNotice(message: String, action: String? = null, onAction: () -> Unit = {}, enabled: Boolean = true, tag: String) {
    val shape = RoundedCornerShape(16.dp)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, COUITheme.colorScheme.divider, shape),
        cornerRadius = 16.dp,
        colors = CardDefaults.defaultColors(color = COUITheme.colorScheme.cardBackground),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp).testTag(tag),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(message, color = COUITheme.colorScheme.labelSecondary, style = COUITheme.textStyles.bodyM, lineHeight = 22.sp)
            if (action != null) TextButton(action, onClick = onAction, enabled = enabled)
        }
    }
}
