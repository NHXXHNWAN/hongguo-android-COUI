package com.hongguo.android

import com.hongguo.android.ui.AnimatedLoadingSwap
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.rememberAppHaptics
import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.android.ui.coui.topBarGlow
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import com.hongguo.android.ui.coui.CouiLazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import io.github.suqi8.coui.kmp.basic.ScrollBehavior
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.More
import io.github.suqi8.coui.kmp.icon.extended.Recent
import io.github.suqi8.coui.kmp.icon.extended.RemoveContact
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.PreferenceCategory
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.theme.COUITheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.onSizeChanged
import com.hongguo.android.ui.coui.rememberPageBackdrop
import com.hongguo.android.ui.coui.rememberPopupMaterialBlur
import androidx.compose.runtime.CompositionLocalProvider
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalPopupMaterialBlur
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hongguo.account.AccountSection
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountState
import com.hongguo.account.AccountViewModel

/** Tells the window whether the account cinema hero is still behind the transparent status bar. */
internal val LocalAccountHeroUnderBar = compositionLocalOf<(Boolean) -> Unit> { {} }

@Composable
internal fun AccountScreen(
    accountModel: AccountViewModel,
    onBack: () -> Unit,
    onOpenLibrary: (LibraryEntry) -> Unit,
    onOpenHistory: () -> Unit,
    onRemoveFavorite: ((DramaCard) -> Unit)? = null,
    onAccountSettings: () -> Unit = {},
    accountPageVisit: Long = 0,
    latestHistory: LibraryEntry? = null,
    historyCount: Int = 0,
    startup: Boolean = false,
) {
    val state by accountModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val ownerKey = accountModel.ownerKey
    val sessionKey = accountModel.sessionKey
    val sessionStatus = state.sessionStatus
    val signedIn = sessionStatus == AccountSessionStatus.LOGGED_IN && state.profile != null
    var logoutRequested by remember(sessionKey, ownerKey, state.profile?.id, sessionStatus) { mutableStateOf(false) }
    var removeTarget by remember(ownerKey, state.profile?.id, sessionStatus) { mutableStateOf<LibraryEntry?>(null) }
    var diagnosticCopied by remember(state.loginDiagnostic) { mutableStateOf(false) }
    var localResetRequired by rememberSaveable { mutableStateOf(false) }
    // Keep the phone draft across lazy item disposal and layout changes, outside saved instance state.
    var phoneDraft by remember(accountPageVisit, sessionStatus) { mutableStateOf(TextFieldValue()) }

    LaunchedEffect(ownerKey, sessionStatus) {
        if (ownerKey != null && sessionStatus == AccountSessionStatus.LOGGED_IN && !state.busy) accountModel.refresh()
    }
    BackHandler(enabled = LocalPageActive.current) { accountModel.cancelLogin(); onBack() }
    DisposableEffect(accountModel) { onDispose { accountModel.cancelLogin() } }
    LaunchedEffect(state.message, state.sessionStatus, state.localClearFailed) {
        if (state.localClearFailed) {
            localResetRequired = true
        } else if (state.sessionStatus == AccountSessionStatus.LOGGED_IN ||
            state.sessionStatus == AccountSessionStatus.WEBSITE_ONLY || state.message?.startsWith("已退出账号") == true) {
            localResetRequired = false
        } else if (state.sessionStatus == AccountSessionStatus.SIGNED_OUT &&
            state.message?.let { "本机账号资料无法读取" in it || "本机清除保存失败" in it || "账号资料保存失败" in it } == true) {
            localResetRequired = true
        }
    }

    val hasNotice = state.message != null || state.loginDiagnostic != null
    val hasPendingNotice = signedIn && state.pendingProgressCount > 0
    // A reservation shortcut starts at the shelf. Returning from a detail or settings restores the list position.
    val atReservations = accountPageVisit > 0 && signedIn && state.selectedSection == AccountSection.RESERVATIONS
    val wide = isWideLayout()
    val portraitList = key(accountPageVisit, state.profile?.id) {
        val shelfStart = 1 + (if (hasNotice) 1 else 0) + (if (hasPendingNotice) 1 else 0)
        rememberLazyListState(initialFirstVisibleItemIndex = if (atReservations) shelfStart else 0)
    }

    val rightList = key(accountPageVisit, state.profile?.id) {
        // The history card and optional notices precede the shelf in the right column.
        val shelfStart = 1 + (if (hasNotice) 1 else 0) + (if (hasPendingNotice) 1 else 0)
        rememberLazyListState(initialFirstVisibleItemIndex = if (atReservations) shelfStart else 0)
    }
    val identityList = key(accountPageVisit, state.profile?.id) { rememberLazyListState() }
    val listState = if (wide) identityList else portraitList
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val heroCollapsePx = with(LocalDensity.current) { 116.dp.roundToPx() }
    val heroUnderBar by remember(listState, heroCollapsePx) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < heroCollapsePx
        }
    }
    val reportHeroUnderBar = LocalAccountHeroUnderBar.current
    val pageActive = LocalPageActive.current
    LaunchedEffect(heroUnderBar, pageActive, wide) {
        if (pageActive) reportHeroUnderBar(!wide && heroUnderBar)
    }

    val identityItems: LazyListScope.() -> Unit = {
        item(key = "account_hero") {
            when {
                signedIn -> AccountSignedInHero(state = state, onAccountSettings = onAccountSettings)
                sessionStatus == AccountSessionStatus.WEBSITE_ONLY -> AccountBrandHero(title = "官网已登录，账号待连接")
                else -> AccountBrandHero(
                    title = when (sessionStatus) {
                        AccountSessionStatus.NEEDS_VERIFICATION -> "账号需要重新验证"
                        AccountSessionStatus.RESTORING -> "正在确认已保存账号"
                        else -> "登录红果账号"
                    },
                )
            }
        }
    }
    val contentItems: LazyListScope.() -> Unit = {
        if (signedIn) {
            if (hasNotice) {
                item(key = "account_notice") {
                    AccountTopNoticeCard(
                        message = state.message,
                        diagnostic = state.loginDiagnostic,
                        diagnosticCopied = diagnosticCopied,
                        onCopyDiagnostic = { diagnostic ->
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText("红果登录诊断", diagnostic))
                                diagnosticCopied = true
                            }
                        },
                        onConsume = accountModel::consumeMessage,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp),
                    )
                }
            }
            // 账号设置组（ColorOS 设置样式：PreferenceCategory + Card +
            // CardListGroup；开关是 SwitchPreference，入口是 ArrowPreference，
            // 待确认进度是 BasicComponent 行）。同步开关与账号设置页
            // （AccountSettingsScreen）是同一份状态 accountModel::setSyncEnabled。
            item(key = "account_settings_group") {
                PreferenceCategory(title = "账号")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 14.dp),
                ) {
                    CardListGroup {
                        item {
                            SwitchPreference(
                                checked = state.syncEnabled,
                                onCheckedChange = accountModel::setSyncEnabled,
                                title = "观看进度同步",
                                summary = if (state.syncEnabled) "仅同步此后的观看进度"
                                else "开启后仅同步新进度",
                                enabled = !state.busy,
                                modifier = Modifier.testTag("account_sync_switch"),
                            )
                        }
                        item {
                            ArrowPreference(
                                title = "账号设置",
                                summary = "管理同步、上报与退出账号",
                                onClick = onAccountSettings,
                            )
                        }
                        if (hasPendingNotice) {
                            item {
                                BasicComponent(
                                    title = "待确认的观看进度",
                                    summary = "${state.pendingProgressCount} 条待确认",
                                    onClick = onAccountSettings,
                                    modifier = Modifier.testTag("account_pending_progress"),
                                )
                            }
                        }
                    }
                }
            }
            item(key = "account_history_spotlight") {
                AccountHistorySpotlightCard(
                    latest = latestHistory,
                    historyCount = historyCount,
                    onClick = onOpenHistory,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 14.dp),
                )
            }
            cloudLibraryItems(
                state = state,
                accountModel = accountModel,
                onOpenLibrary = onOpenLibrary,
                onRemove = { removeTarget = it },
                showHeaderRefresh = false,
                horizontalPadding = 16.dp,
            )
        } else if (sessionStatus == AccountSessionStatus.WEBSITE_ONLY) {
            if (hasNotice) {
                item(key = "account_notice") {
                    AccountTopNoticeCard(
                        message = state.message,
                        diagnostic = state.loginDiagnostic,
                        diagnosticCopied = diagnosticCopied,
                        onCopyDiagnostic = { diagnostic ->
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText("红果登录诊断", diagnostic))
                                diagnosticCopied = true
                            }
                        },
                        onConsume = accountModel::consumeMessage,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    )
                }
            }
            // 官网已登录卡片改成设置样式：Card + CardListGroup，身份、
            // 说明、重试、退出各是一行 BasicComponent（原来是 Surface 卡片
            // + 两个 Button）。
            item(key = "account_website_only_card") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                        .testTag("account_website_only"),
                ) {
                    CardListGroup {
                        state.websiteProfile?.takeIf { it.nickname != null || it.avatarUrl != null }?.let { website ->
                            item {
                                BasicComponent(
                                    title = website.nickname ?: "红果用户",
                                    summary = "官网会话有效 · 手机云账号待连接",
                                    startAction = {
                                        AccountAvatar(
                                            url = website.avatarUrl,
                                            size = 46.dp,
                                            initial = website.nickname?.trim()?.firstOrNull()?.toString(),
                                        )
                                    },
                                    modifier = Modifier.testTag("account_website_name"),
                                )
                            }
                        }
                        item {
                            BasicComponent(
                                title = "官网登录已保存",
                                summary = "可直接重试连接，无需重新验证",
                            )
                        }
                        item {
                            BasicComponent(
                                title = "重试连接账号",
                                summary = if (state.busy) "正在连接账号…" else null,
                                onClick = accountModel::retryWebsiteAccount,
                                enabled = !state.busy,
                                endActions = {
                                    if (state.busy) {
                                        CircularProgressIndicator(
                                            Modifier.size(18.dp), strokeWidth = 2.dp,
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("account_retry_website"),
                            )
                        }
                        item {
                            BasicComponent(
                                title = "退出已保存的官网登录",
                                onClick = { logoutRequested = true },
                                enabled = !state.busy,
                                modifier = Modifier.testTag("account_website_logout"),
                            )
                        }
                    }
                }
            }
        } else {
            if (hasNotice) {
                item(key = "account_notice") {
                    AccountTopNoticeCard(
                        message = state.message,
                        diagnostic = state.loginDiagnostic,
                        diagnosticCopied = diagnosticCopied,
                        onCopyDiagnostic = { diagnostic ->
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText("红果登录诊断", diagnostic))
                                diagnosticCopied = true
                            }
                        },
                        onConsume = accountModel::consumeMessage,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    )
                }
            }
            // 恢复卡片改成设置样式：Card + CardListGroup，身份、说明、
            // 重新验证、清除登录态各是一行 BasicComponent（原来是 Surface
            // 卡片 + 横排两个 Button）。
            if (sessionStatus == AccountSessionStatus.NEEDS_VERIFICATION || localResetRequired) {
                item(key = "account_recovery") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 10.dp),
                    ) {
                        CardListGroup {
                            item {
                                BasicComponent(
                                    title = if (localResetRequired) "恢复本机账号登录" else "已保存的账号等待验证",
                                    summary = state.profile?.let {
                                        "${it.nickname.ifBlank { "红果用户" }} · 账号 ${it.id}"
                                    },
                                    startAction = {
                                        AccountAvatar(
                                            url = state.profile?.avatarUrl,
                                            size = 44.dp,
                                            initial = state.profile?.nickname?.trim()?.firstOrNull()?.toString(),
                                        )
                                    },
                                )
                            }
                            item {
                                BasicComponent(
                                    title = if (sessionStatus == AccountSessionStatus.NEEDS_VERIFICATION) {
                                        "联网后重新验证，或退出后重新登录"
                                    } else {
                                        "登录信息无法读取，请清除登录态后重试"
                                    },
                                )
                            }
                            if (sessionStatus == AccountSessionStatus.NEEDS_VERIFICATION) {
                                item {
                                    BasicComponent(
                                        title = "重新验证已保存账号",
                                        onClick = accountModel::refresh,
                                        enabled = !state.busy,
                                        modifier = Modifier.testTag("account_verify_saved"),
                                    )
                                }
                            }
                            item {
                                BasicComponent(
                                    title = if (localResetRequired) "清除本机保存的登录态" else "退出已保存账号",
                                    onClick = { logoutRequested = true },
                                    enabled = !state.busy,
                                    modifier = Modifier.testTag("account_clear_saved"),
                                )
                            }
                        }
                    }
                }
            }
            // 确认中状态是一行 BasicComponent（原来是 Surface 卡片 + 横排
            // 进度圈与文案），放在 Card + CardListGroup 里。
            if (sessionStatus == AccountSessionStatus.RESTORING) {
                item(key = "account_restoring") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                    ) {
                        CardListGroup {
                            item {
                                BasicComponent(
                                    title = "正在确认账号…",
                                    startAction = {
                                        CircularProgressIndicator(
                                            Modifier.size(22.dp), strokeWidth = 2.dp,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "login_methods") {
                    Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
                        AccountLoginMethods(state, accountModel, phoneDraft) { phoneDraft = it }
                    }
                }
            }
        }
    }

    val backdrop = rememberPageBackdrop()
    val popupBlur = rememberPopupMaterialBlur(backdrop)
    // The top bar's scroll behavior, fed by whichever list is recorded under the
    // bar (the identity pane in the wide layout, the main list in portrait) — the
    // same one-behavior wiring every COUI bar uses, so the bar's glow tracks the
    // scroll instead of burning at a fixed offset.
    val accountScrollBehavior = COUIScrollBehavior()
    val density = LocalDensity.current
    var titleHeight by remember(statusTop) { mutableStateOf(statusTop + 62.dp) }
    val recordedPane = if (backdrop == null) Modifier else Modifier.layerBackdrop(backdrop)
    val titleBar: @Composable () -> Unit = {
        CompositionLocalProvider(LocalPopupMaterialBlur provides popupBlur) {
            AccountCinemaTopBar(
                statusTop = statusTop,
                overHero = !wide && heroUnderBar,
                signedIn = signedIn,
                busy = state.busy,
                onBack = { accountModel.cancelLogin(); onBack() },
                onRefresh = accountModel::refresh,
                onAccountSettings = onAccountSettings,
                onLogout = { logoutRequested = true },
                modifier = Modifier.onSizeChanged { titleHeight = with(density) { it.height.toDp() } },
                backdrop = backdrop,
                startup = startup,
                scrollBehavior = accountScrollBehavior,
            )
        }
    }
    Row(Modifier.fillMaxSize().background(COUITheme.colorScheme.backgroundWithCard)) {
        if (wide) {
            Box(Modifier.weight(1f).fillMaxHeight()) {
                AccountHeroBackdrop(titleHeight)
                CouiLazyColumn(
                    state = identityList,
                    modifier = Modifier.fillMaxSize().then(recordedPane)
                        .nestedScroll(accountScrollBehavior.nestedScrollConnection)
                        .testTag("account_wide_identity"),
                    contentPadding = PaddingValues(top = titleHeight),
                ) { identityItems() }
                titleBar()
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(COUITheme.colorScheme.divider))
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
            if (!wide) AccountHeroBackdrop(titleHeight)
            CouiLazyColumn(
                state = if (wide) rightList else portraitList,
                modifier = Modifier.fillMaxSize().then(if (wide) Modifier else recordedPane)
                    .then(if (wide) Modifier else Modifier.nestedScroll(accountScrollBehavior.nestedScrollConnection))
                    .testTag("account_screen"),
                contentPadding = PaddingValues(top = if (wide) statusTop else titleHeight, bottom = 28.dp),
            ) {
                if (!wide) identityItems()
                contentItems()
            }
            if (!wide) titleBar()
        }
    }

    AccountConfirmationDialogs(
        logoutRequested, { logoutRequested = false },
        {
            logoutRequested = false
            if (accountModel.sessionKey == sessionKey && accountModel.state.value.sessionStatus == sessionStatus) accountModel.logout()
        },
        removeTarget, { removeTarget = null },
        { entry ->
            removeTarget = null
            if (onRemoveFavorite != null) onRemoveFavorite(entry.card)
            else accountModel.setFavorite(entry.card, false, ownerKey)
        },
        accountLabel = if (state.sessionStatus == AccountSessionStatus.WEBSITE_ONLY)
            state.websiteProfile?.nickname?.let { "官网账号「$it」的本机登录会话" } ?: "本机保存的官网登录会话"
        else state.profile?.let { "${it.nickname.ifBlank { "红果用户" }}（账号 ${it.id}）" },
        localReset = localResetRequired,
    )
}

/**
 * The blue continuity field behind the account page's lists (round 15).
 *
 * Root cause of the white crack in the round-13 acceptance recording: the top
 * bar is a fixed overlay, but the blue brand hero is an item INSIDE the
 * scrollable list. Anything that displaces the list's content downward — the
 * COUI overscroll bounce on this short page, an IME-driven relayout, a scroll
 * restoration — moves the hero's top edge away from the bar's bottom edge, and
 * the strip between them showed the page's light background: a white crack
 * between two blue blocks, widening and closing as the displacement changed
 * (about 100px, closed, then about 210px within t=4–8s of the recording),
 * with the hero and the card below visibly jumping along.
 *
 * This field is painted behind the list, anchored to the page top: solid
 * primary through the bar's band, then the hero's own gradient family
 * (primary → primaryText → page background) across the hero's resting span
 * plus a generous displacement allowance below it. At rest the hero covers
 * it exactly and it is invisible; the moment the hero is displaced, the
 * exposed strip shows this field — blue continuous with the bar above and
 * the hero below — instead of white. Scroll, overscroll and IME can no
 * longer crack the page open. Placed in both list containers (portrait and
 * the wide identity pane), which share the same hero-in-list structure.
 */
@Composable
private fun AccountHeroBackdrop(topInset: Dp) {
    val colors = COUITheme.colorScheme
    // The hero's resting span below the bar plus the displacement allowance.
    // The tail of the gradient is covered by the hero and the login card at
    // rest, so only the blue family in the upper span is ever seen.
    val heroSpan = 300.dp
    val span = topInset + heroSpan
    val brush = remember(colors.primary, colors.primaryText, colors.backgroundWithCard, topInset) {
        Brush.verticalGradient(
            0f to colors.primary,
            (topInset / span).coerceIn(0f, 1f) to colors.primary,
            ((topInset + 150.dp) / span).coerceIn(0f, 1f) to colors.primaryText,
            1f to colors.backgroundWithCard,
        )
    }
    Box(Modifier.fillMaxWidth().height(span).background(brush))
}

@Composable
private fun AccountCinemaTopBar(
    // No longer read inside the bar: the real SmallTopAppBar applies the status-bar
    // inset itself (defaultWindowInsetsPadding). Kept in the signature because the
    // caller still derives its initial bar-height estimate from it.
    statusTop: Dp,
    overHero: Boolean,
    signedIn: Boolean,
    busy: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAccountSettings: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: LayerBackdrop? = null,
    startup: Boolean = false,
    scrollBehavior: ScrollBehavior? = null,
) {
    val barBg by animateColorAsState(if (overHero) COUITheme.colorScheme.primary else COUITheme.colorScheme.backgroundWithCard, tween(200), label = "account_bar_bg")
    val titleColor by animateColorAsState(if (overHero) COUITheme.colorScheme.labelOnColor else COUITheme.colorScheme.labelPrimary, tween(200), label = "account_bar_fg")
    var menuOpen by remember { mutableStateOf(false) }
    val menuHaptics = rememberAppHaptics()

    // The bar is a real COUI SmallTopAppBar — the same pinned bar every other page
    // uses — not the hand-rolled Box + Row it replaces, whose glow was hand-placed
    // at a fixed 30dp offset (fully frosted at rest, whatever the scroll) and whose
    // refresh / menu buttons were hand-drawn circles (clip + background + border +
    // clickable). The glow now sits in the bar's glow slot through the shared
    // topBarGlow wiring, driven by the page's COUIScrollBehavior; over the cinema
    // hero the bar keeps its animated solid primary and no glow, as before. The
    // bar's buttons are the library's glass capsules in BOTH states since round
    // 15 — the app-wide standard construction (CouiBackButton / IconButton with
    // their defaults: material panel on, no fill disc, library 40dp size) — the
    // same treatment the detail page's back button gets over its hero. The
    // earlier over-hero exception (animated backgroundColor discs with the
    // panel off) made this bar's back button the only non-capsule one in the
    // app and was removed on the user's instruction.
    SmallTopAppBar(
        title = if (startup) stringResource(R.string.startup_login_title) else "我的账号",
        modifier = modifier,
        color = if (!overHero && backdrop != null) Color.Transparent else barBg,
        titleColor = titleColor,
        glow = if (!overHero && scrollBehavior != null) topBarGlow(scrollBehavior, backdrop) else null,
        navigationIcon = {
            if (!startup) {
                CouiBackButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("account_back"),
                    tint = titleColor,
                )
            }
        },
        actions = {
            if (startup) {
                TextButton(
                    text = stringResource(R.string.startup_login_skip),
                    onClick = onBack,
                    colors = ButtonDefaults.textButtonColorsBorderless(textColor = titleColor),
                    materialBackdrop = false,
                    modifier = Modifier.testTag("startup_login_skip"),
                )
            } else if (signedIn) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !busy,
                    modifier = Modifier.testTag("account_refresh"),
                ) {
                    AnimatedLoadingSwap(
                        loading = busy,
                        spinner = {
                            CircularProgressIndicator(
                                Modifier.size(16.dp), strokeWidth = 2.dp,
                                colors = ProgressIndicatorDefaults.loadingViewColors(foregroundColor = titleColor),
                            )
                        },
                        content = { Icon(COUIIcons.Refresh, "刷新账号数据", tint = titleColor) },
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuOpen = true },
                        modifier = Modifier.testTag("account_menu"),
                    ) {
                        Icon(COUIIcons.More, "账号操作", tint = titleColor)
                    }
                    // OverlayListPopup 与锚点按钮共用一个 Box（skill 要求），菜单渲染在根 Scaffold 的 popup host 里。
                    OverlayListPopup(
                        show = menuOpen,
                        alignment = PopupPositionProvider.Align.TopEnd,
                        onDismissRequest = { menuOpen = false },
                    ) {
                        ListPopupColumn {
                            val menuItems = listOf(
                                DropdownItem(
                                    text = "账号设置",
                                    icon = { iconModifier -> Icon(COUIIcons.Settings, null, iconModifier) },
                                ),
                                DropdownItem(
                                    text = "退出账号",
                                    // COUI has no dedicated sign-out glyph; RemoveContact is ColorOS Settings' own person-remove icon.
                                    icon = { iconModifier -> Icon(COUIIcons.RemoveContact, null, iconModifier) },
                                ),
                            )
                            menuItems.forEachIndexed { index, item ->
                                DropdownImpl(
                                    item = item,
                                    optionSize = menuItems.size,
                                    isSelected = false,
                                    index = index,
                                    reserveIconSlot = true,
                                    onSelectedIndexChange = { selected ->
                                        menuHaptics(AppHaptic.Tap)
                                        menuOpen = false
                                        if (selected == 0) onAccountSettings() else onLogout()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun AccountSignedInHero(
    state: AccountState,
    onAccountSettings: () -> Unit,
) {
    val profile = state.profile ?: return
    val displayName = profile.nickname.ifBlank { "红果用户" }
    val stats = state.stats?.takeIf { it.follows != null || it.fans != null || it.likes != null }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to COUITheme.colorScheme.primary,
                    0.76f to COUITheme.colorScheme.primaryText,
                    1.0f to COUITheme.colorScheme.backgroundWithCard,
                ),
            ),
    ) {
        // Warm glow & subtle brand watermark, kept below the top edge so the pinned title blends seamlessly
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
            Box(
                Modifier
                    .offset(x = 24.dp, y = (-4).dp)
                    .size(164.dp)
                    .background(Brush.radialGradient(listOf(COUITheme.colorScheme.primary.copy(alpha = 0.25f), Color.Transparent))),
            )
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 16.dp, y = 8.dp)
                    .size(96.dp)
                    .alpha(0.08f),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(26.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, COUITheme.colorScheme.backgroundWithCard))),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(COUITheme.colorScheme.orange, COUITheme.colorScheme.primary)))
                        .border(2.5.dp, COUITheme.colorScheme.labelOnColor.copy(alpha = 0.52f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = displayName.trim().firstOrNull()?.toString() ?: "果",
                        color = COUITheme.colorScheme.labelOnColor,
                        style = COUITheme.textStyles.displayXS,
                        fontWeight = FontWeight.Bold,
                    )
                    AccountAvatarImage(profile.avatarUrl)
                }

                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = displayName,
                        color = COUITheme.colorScheme.labelOnColor,
                        style = COUITheme.textStyles.headlineM,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("account_profile"),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.22f),
                        ) {
                            Text(
                                text = "红果号 ${profile.id}",
                                color = COUITheme.colorScheme.labelOnColor.copy(alpha = 0.9f),
                                style = COUITheme.textStyles.description,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (state.syncEnabled) COUITheme.colorScheme.success.copy(alpha = 0.34f) else COUITheme.colorScheme.labelOnColor.copy(alpha = 0.16f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .border(
                                    1.dp,
                                    if (state.syncEnabled) COUITheme.colorScheme.success.copy(alpha = 0.45f) else COUITheme.colorScheme.labelOnColor.copy(alpha = 0.26f),
                                    CircleShape,
                                )
                                .clickable(role = Role.Button, onClick = onAccountSettings),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (state.syncEnabled) COUITheme.colorScheme.success else COUITheme.colorScheme.labelOnColor.copy(alpha = 0.65f)),
                                )
                                Text(
                                    text = if (state.syncEnabled) "同步已开启" else "同步已关闭",
                                    color = COUITheme.colorScheme.labelOnColor,
                                    style = COUITheme.textStyles.description,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            if (stats != null) {
                val statsShape = RoundedCornerShape(16.dp)
                val items = listOf("关注" to stats.follows, "粉丝" to stats.fans, "获赞" to stats.likes)
                AccountStatGrid(
                    count = items.size,
                    minCellWidth = 82.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(statsShape)
                        .background(COUITheme.colorScheme.labelOnColor.copy(alpha = 0.14f))
                        .border(1.dp, COUITheme.colorScheme.labelOnColor.copy(alpha = 0.22f), statsShape)
                        .padding(vertical = 11.dp)
                        .testTag("account_stats"),
                ) { index, cell ->
                    val (label, value) = items[index]
                    Column(
                        modifier = cell.padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = value?.toString() ?: "–",
                            color = COUITheme.colorScheme.labelOnColor,
                            style = COUITheme.textStyles.headlineXS,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(label, color = COUITheme.colorScheme.labelOnColor.copy(alpha = 0.84f), style = COUITheme.textStyles.description)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountBrandHero(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to COUITheme.colorScheme.primary,
                    0.78f to COUITheme.colorScheme.primaryText,
                    1.0f to COUITheme.colorScheme.backgroundWithCard,
                ),
            ),
    ) {
        Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
            Box(
                Modifier
                    .offset(x = 24.dp, y = (-4).dp)
                    .size(164.dp)
                    .background(Brush.radialGradient(listOf(COUITheme.colorScheme.primary.copy(alpha = 0.25f), Color.Transparent))),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(26.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, COUITheme.colorScheme.backgroundWithCard))),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val badgeShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(12.dp, badgeShape, ambientColor = Color.Black.copy(alpha = 0.25f))
                    .clip(badgeShape)
                    .background(COUITheme.colorScheme.labelOnColor.copy(alpha = 0.96f)),
                contentAlignment = Alignment.Center,
            ) {
                Image(painterResource(R.drawable.ic_logo), contentDescription = null, modifier = Modifier.size(44.dp))
            }
            Text(
                text = title,
                color = COUITheme.colorScheme.labelOnColor,
                style = COUITheme.textStyles.headlineM,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 观看历史入口：设置样式的 Card + CardListGroup + ArrowPreference 行（原来是深色影院卡片 + 自绘进度条）。封面放在 startAction，进度条放在 bottomAction，百分比放在 endActions。 */
@Composable
private fun AccountHistorySpotlightCard(
    latest: LibraryEntry?,
    historyCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = COUITheme.colorScheme
    Card(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        CardListGroup {
            item {
                if (latest != null) {
                    val ep = latest.episodeIndex.coerceAtLeast(1)
                    val pct = if (latest.card.episodeCount > 0) {
                        ((ep.toFloat() / latest.card.episodeCount).coerceIn(0.01f, 1f) * 100).toInt()
                    } else null
                    ArrowPreference(
                        title = latest.card.title,
                        summary = latest.completedCaption ?: "第 $ep 集 · ${libraryPositionLabel(latest.positionMs)}",
                        startAction = {
                            Cover(
                                url = latest.card.cover,
                                modifier = Modifier
                                    .width(48.dp)
                                    .aspectRatio(DramaPosterRatio),
                            )
                        },
                        endActions = {
                            if (pct != null) {
                                Text(
                                    text = "$pct%",
                                    style = COUITheme.textStyles.bodyXS,
                                    color = colors.labelSecondary,
                                )
                            }
                        },
                        bottomAction = {
                            WatchProgress(
                                entry = latest,
                                modifier = Modifier.fillMaxWidth(),
                                track = colors.container12,
                                fill = colors.primary,
                            )
                        },
                        onClick = onClick,
                        modifier = Modifier.testTag("account_open_history"),
                    )
                } else {
                    ArrowPreference(
                        title = "观看历史",
                        summary = "观看过的短剧会统一记录在这里",
                        startAction = {
                            Icon(COUIIcons.Recent, null, Modifier.size(20.dp), tint = colors.primaryText)
                        },
                        onClick = onClick,
                        modifier = Modifier.testTag("account_open_history"),
                    )
                }
            }
        }
    }
}

// 待确认进度不再是单独卡片：已并入账号设置组的 BasicComponent 行（见
// AccountScreen 的 account_settings_group）。

/** 顶部提示改成设置样式：Card + CardListGroup，消息、复制诊断、知道了各是一行 BasicComponent（原来是 Surface 卡片 + TextButton）。 */
@Composable
private fun AccountTopNoticeCard(
    message: String?,
    diagnostic: String?,
    diagnosticCopied: Boolean,
    onCopyDiagnostic: (String) -> Unit,
    onConsume: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        CardListGroup {
            message?.let { text ->
                item {
                    BasicComponent(
                        title = text,
                        modifier = Modifier.testTag("account_message"),
                    )
                }
            }
            diagnostic?.let { info ->
                item {
                    BasicComponent(
                        title = "复制诊断信息",
                        onClick = { onCopyDiagnostic(info) },
                        endActions = {
                            if (diagnosticCopied) {
                                Text(
                                    "诊断信息已复制",
                                    style = COUITheme.textStyles.bodyXS,
                                    color = COUITheme.colorScheme.labelSecondary,
                                    modifier = Modifier.testTag("account_diagnostic_copied"),
                                )
                            }
                        },
                        modifier = Modifier.testTag("account_copy_diagnostic"),
                    )
                }
            }
            if (message != null) {
                item {
                    BasicComponent(
                        title = "知道了",
                        onClick = onConsume,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountAvatar(url: String?, size: Dp, initial: String? = null) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(if (initial != null) COUITheme.colorScheme.containerRed else COUITheme.colorScheme.container4)
            .border(1.dp, if (initial != null) COUITheme.colorScheme.containerSolid else COUITheme.colorScheme.divider, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!initial.isNullOrBlank()) {
            Text(initial, color = COUITheme.colorScheme.primaryText,
                // 头像首字母字号随头像尺寸缩放（size * 0.38），没有固定字号 token
                // 可用，保留计算值。
                fontSize = (size.value * 0.38f).sp, fontWeight = FontWeight.Bold)
        } else {
            Icon(COUIIcons.Contacts, null, Modifier.size(size * 0.56f), tint = COUITheme.colorScheme.labelSecondary)
        }
        AccountAvatarImage(url)
    }
}

internal fun decodeAccountQr(bytes: ByteArray?): androidx.compose.ui.graphics.ImageBitmap? {
    if (bytes == null || bytes.size > 1024 * 1024) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth !in 1..2048 || bounds.outHeight !in 1..2048) return null
    return runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
}
