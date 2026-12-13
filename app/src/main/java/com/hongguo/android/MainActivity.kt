package com.hongguo.android

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.NavDisplayTransitionEffects
import com.hongguo.android.ui.rememberMainPagerState
import androidx.compose.foundation.isSystemInDarkTheme
import android.content.res.Configuration
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.SnackbarDuration
import io.github.suqi8.coui.kmp.basic.SnackbarResult
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.animation.togetherWith
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.launch
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.ProgressIndicatorDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountViewModel
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.coui.rememberPageBackdrop
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import com.hongguo.android.ui.coui.rememberMaterialBackdropProvider
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import com.hongguo.tv.TvMode
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private val pendingOpenDownloads = mutableStateOf(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(OfflineDownloadService.EXTRA_OPEN_DOWNLOADS, false)) {
            pendingOpenDownloads.value = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_Hongguo)
        super.onCreate(savedInstanceState)
        if (TvMode.redirectFromPhoneIfNeeded(this)) return
        OfflineDownloadManager.get(this)
        if (intent?.getBooleanExtra(OfflineDownloadService.EXTRA_OPEN_DOWNLOADS, false) == true) {
            pendingOpenDownloads.value = true
        }
        applyThemeWindow(storedThemePalette())
        val startupPreferences = StartupLoginPreferences(this)
        setContent {
            val model: HongguoViewModel = viewModel()
            LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                model.clearRecommendationPreloads(includeSelected = true)
            }
            LaunchedEffect(pendingOpenDownloads.value) {
                if (pendingOpenDownloads.value) {
                    pendingOpenDownloads.value = false
                    model.openDownloadManagerFromNotification()
                }
            }
            val state by model.state.collectAsStateWithLifecycle()
            val accountModel: AccountViewModel = viewModel()
            val accountState by accountModel.state.collectAsStateWithLifecycle()
            var startupCompleted by remember { mutableStateOf(startupPreferences.completed) }
            val startupRoute = startupLoginRoute(startupCompleted, accountState.sessionStatus, accountState.profile != null)
            val completeStartup = {
                startupPreferences.complete()
                startupCompleted = true
            }
            LaunchedEffect(startupRoute, startupCompleted) {
                if (startupRoute == StartupLoginRoute.HOME && !startupCompleted) completeStartup()
            }
            val showMain = startupRoute == StartupLoginRoute.HOME
            val updateModel: UpdateViewModel = viewModel()
            val updateState by updateModel.state.collectAsStateWithLifecycle()
            // Software update is a full page; defer it rather than recreating a running player.
            val showUpdate = showMain && !state.playerOpen && updateState.visible
            val updateTransition = updateTransition(showUpdate, label = "software_update")
            val updateCoversPage = showUpdate || updateTransition.currentState || updateTransition.isRunning
            // The merged update page paints the window dark only while it presents a release
            // (State 2's full-bleed aurora, a running download, or a downloaded package). Its
            // plain State 1 — and the 关于软件 content merged into it — keeps the app's window theme.
            val updateDarkWindow = updateCoversPage && (updateState.update != null || updateState.downloading ||
                updateState.downloadedFile != null ||
                updateState.publishedRelease?.isNewerThan(BuildConfig.VERSION_CODE.toLong()) == true)
            val snackbar = remember { SnackbarHostState() }
            // COUI 第二十轮（B7）：播放器打开时主页的 Snackbar 宿主被播放器盖住，提示改走播放器里的 COUI
            // Snackbar 宿主（原为系统 Toast）。
            val playerSnackbar = remember { SnackbarHostState() }
            // 上游新功能里的短提示（如离线缓存加入队列）同样走 COUI Snackbar；播放器内再覆盖为播放器宿主。
            val appNoticeScope = rememberCoroutineScope()
            val appNotice: (String) -> Unit = remember { { msg -> appNoticeScope.launch { snackbar.showSnackbar(msg) } } }
            // The style picks each page's layout; the mode picks light or dark colors for it.
            val layout = state.themeStyle
            val dark = resolveDark(state.themeMode, layout, isSystemInDarkTheme())
            // 沉浸暗场's video feed stays dark in every mode, with its status bar and bottom bar.
            // Upstream direct play: tapping a card can open the player without a detail page underneath it.
            val showDetailPage = state.selectedCard != null &&
                (state.playerReturnsToDetail || state.detailReturnsToPlayer || state.detailError != null)
            val feedDark = showMain && layout == AppThemeStyle.IMMERSIVE && state.tab == AppTab.HOME && !showDetailPage
            // A detail page's blurred header and the account page's cinema hero run behind the transparent status bar.
            var detailPictureUnderBar by remember(state.selectedCard?.id) { mutableStateOf(true) }
            var accountHeroUnderBar by remember(startupRoute, state.tab, state.accountPageVisit) { mutableStateOf(true) }
            val statusBarOverPicture = updateDarkWindow || (!isWideLayout() && when (startupRoute) {
                StartupLoginRoute.LOADING -> false
                StartupLoginRoute.LOGIN -> accountHeroUnderBar
                StartupLoginRoute.HOME -> if (showDetailPage) detailPictureUnderBar
                    else (state.tab == AppTab.ACCOUNT && accountHeroUnderBar) || state.tab == AppTab.NEW_DRAMA_CALENDAR
            })
            // The player owns the system bars while open; the theme re-applies them when it closes.
            // 第二十七轮：主题色在最外层提供一次，嵌套的 HongguoTheme（播放器、沉浸暗场、宽屏）都继承。
            val themeAccentFamily = rememberThemeAccentFamily(state.themeAccent)
            CompositionLocalProvider(LocalThemeAccent provides themeAccentFamily) {
            HongguoTheme(layout, dark = dark, windowDark = dark || feedDark || updateDarkWindow, statusBarOverPicture = statusBarOverPicture, applyToWindow = !state.playerOpen) {
                CompositionLocalProvider(
                    LocalDetailPictureUnderBar provides { detailPictureUnderBar = it },
                    LocalAccountHeroUnderBar provides { accountHeroUnderBar = it },
                    LocalAppNotice provides appNotice,
                ) {
                val pageStates = rememberSaveableStateHolder()
                UpdateInstallLifecycle(updateState, updateModel, this@MainActivity, deferred = !showMain)
                val signedIn = accountState.sessionStatus == AccountSessionStatus.LOGGED_IN
                var immersiveCommentsOpen by remember { mutableStateOf(false) }
                var commentLoginVisible by rememberSaveable { mutableStateOf(false) }
                val openCommentLogin: () -> Unit = { commentLoginVisible = true }
                val feedCommentsOpen = feedDark && immersiveCommentsOpen && !state.playerOpen
                LaunchedEffect(signedIn, commentLoginVisible) {
                    if (signedIn && commentLoginVisible) commentLoginVisible = false
                }
                // Account favorite/sync feedback on pages without an inline AccountNotice (upstream).
                val accountMessageInline = state.selectedCard == null && !state.playerOpen &&
                    state.tab in setOf(AppTab.ACCOUNT, AppTab.ACCOUNT_SETTINGS, AppTab.FAVORITES)
                LaunchedEffect(accountState.message, accountMessageInline, state.playerOpen, showMain) {
                    val msg = accountState.message ?: return@LaunchedEffect
                    if (showMain && !state.playerOpen && !accountMessageInline) {
                        accountModel.consumeMessage()
                        snackbar.showSnackbar(msg, duration = SnackbarDuration.Short)
                    }
                }
                // One back mapping for the whole app. The page stack's NavDisplay calls it for every pushed page
                // (sub-pages, details — with COUI's predictive-back preview); this handler covers the rest:
                // the player and the main shell's top-level tabs (round 24).
                fun handleAppBack() {
                when {
                    state.playerOpen -> model.closePlayer()
                    state.selectedCard != null -> model.closeDetail()
                    state.tab == AppTab.SEARCH -> model.closeSearch()
                    state.tab == AppTab.RANK -> model.closeRank()
                    state.tab == AppTab.NEW_DRAMA_CALENDAR -> model.closeNewDramaCalendar()
                    state.tab == AppTab.ACCOUNT -> { accountModel.cancelLogin(); model.closeAccount() }
                    state.tab == AppTab.SETTINGS -> model.closeSettings()
                    state.tab == AppTab.THEME_STYLE -> model.closeThemeStyle()
                    state.tab == AppTab.PLAYBACK_SETTINGS -> model.closePlaybackSettings()
                    state.tab == AppTab.ACCOUNT_SETTINGS -> model.closeAccountSettings()
                    state.tab == AppTab.STORAGE_SETTINGS -> model.closeStorageSettings()
                    state.tab == AppTab.DOWNLOAD_SETTINGS -> model.closeDownloadSettings()
                    state.tab == AppTab.DOWNLOADS -> model.closeDownloadManager()
                    state.tab == AppTab.WATCH_STATS -> model.closeWatchStats()
                    state.tab in setOf(AppTab.HISTORY, AppTab.FAVORITES) -> model.closeLibrary()
                    state.tab in setOf(AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES) -> model.closeMyLibrary()
                    else -> model.selectTab(AppTab.HOME)
                }
                }
                val pageStackDeep = showDetailPage || model.subPageChain(state.tab).isNotEmpty()
                BackHandler(enabled = showMain && !updateCoversPage && (state.playerOpen ||
                    (!pageStackDeep && (state.selectedCard != null || state.tab != AppTab.HOME)))) {
                    handleAppBack()
                }
                // This host outlives page/player transitions, and draws global dialogs above app navigation.
                AppOverlayHost {
                AnimatedContent(
                    targetState = startupRoute,
                    label = "startup_route",
                    transitionSpec = {
                        // The three startup states used to swap by conditional composition —
                        // a hard cut for the app's very first impression. They swap on the
                        // shared route tier (AppMotion), opaque-first since round 15: the
                        // incoming state stays fully opaque and only settles in with the
                        // slight scale; the outgoing one fades underneath it, visible
                        // only in the ~1% rim the scale leaves uncovered — never two
                        // translucent pages at once (the old fadeIn+fadeOut doubled).
                        scaleIn(AppMotion.routeSpec(), initialScale = AppMotion.RouteScaleFrom)
                            .togetherWith(fadeOut(AppMotion.routeSpec()))
                    },
                ) { route ->
                    when (route) {
                        StartupLoginRoute.LOGIN -> AccountScreen(
                            accountModel = accountModel,
                            onBack = completeStartup,
                            onOpenLibrary = {},
                            onOpenHistory = {},
                            startup = true,
                        )
                        StartupLoginRoute.LOADING -> Box(
                            Modifier.fillMaxSize().background(COUITheme.colorScheme.backgroundWithCard),
                            contentAlignment = Alignment.Center,
                        ) { CircularProgressIndicator(size = 24.dp) }
                        StartupLoginRoute.HOME -> {
                            Box(Modifier.fillMaxSize().clipToBounds()) {
                            Box(if (updateCoversPage) Modifier.fillMaxSize().clearAndSetSemantics { hideFromAccessibility() }
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                                    }
                                }
                                else Modifier.fillMaxSize()) {
                            // Upstream keeps the navigation tree mounted while the player overlays it, so returning to
                            // 沉浸暗场's feed resumes on the same card, and the feed's video surface can hand over to the
                            // player (ImmersiveVideoHost). The overlay keeps the fork's COUI motion: the player rises
                            // fully opaque on the shared full-screen spring and sinks away the same way.
                            val playerShown = state.playerOpen && state.detail != null
                            val directPlayLoading = state.selectedCard != null && !playerShown && !showDetailPage && state.loadingDetail
                            val immersivePlayback = model.immersivePlayback
                            val sharedPlayerShown = playerShown && state.detail?.id?.let(immersivePlayback::isSurfaceRoute) == true
                            val sharedFeedPicture = feedDark && immersivePlayback.surfacePlayer != null
                            val playerVisibility = remember { MutableTransitionState(false) }
                            playerVisibility.targetState = playerShown
                            // Once an opaque player fully covers the app, the tree underneath stays composed but stops
                            // drawing — no overdraw (and no backdrop recording) behind the video.
                            val playerCovers = playerVisibility.currentState && playerVisibility.isIdle
                            ImmersiveVideoHost(immersivePlayback) {
                            Box(Modifier.fillMaxSize()) {
                            val playerActive = !playerShown
                            Box(Modifier.fillMaxSize().then(
                                if (sharedPlayerShown || playerCovers) Modifier.alpha(0f).clearAndSetSemantics {} else Modifier)) {
                                val showNav = !showDetailPage && !feedCommentsOpen && state.tab.showsAppNavigation()
                                val wide = isWideLayout()
                                val floatingNav = showNav && !wide
                                val density = LocalDensity.current
                                val bottomSafe = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                                var capsuleHeight by remember(density) { mutableStateOf(0.dp) }
                                val navClearance = capsuleHeight.takeIf { it > 0.dp } ?: (72.dp + bottomSafe)
                                // Favorites and History share one page host (upstream), so switching them stays inside the library page.
                                var lastLibraryTab by remember { mutableStateOf(state.libraryTabOrder.defaultTab) }
                                SideEffect { if (state.tab == AppTab.FAVORITES || state.tab == AppTab.HISTORY) lastLibraryTab = state.tab }
                                // COUI 第二十四轮：页面栈照搬 COUI 官方示例 app（example/shared/.../app/AppNavHost.kt:100–117）：
                                // coui-navigation3-ui 的 NavDisplay，栈底是主壳（底栏 + 顶层 tab Pager，同 Route.Main → MainShell），
                                // 上面依次是子页、详情页。转场一律用库默认（推入/返回 350ms COUI 曲线、被盖页移 30%、
                                // 0.5 压暗、移动页屏幕圆角、转场中挡触摸、预测性返回跟手），红果不再自己拼。
                                // 栈由 ViewModel 状态推出：子页链取自各页的来源（HongguoViewModel.subPageChain）。
                                val navStack = remember(state.tab, showDetailPage, state.selectedCard?.id) {
                                    buildList {
                                        add(MainShellKey)
                                        model.subPageChain(state.tab).forEach { add("tab_${it.name}") }
                                        if (showDetailPage) add("detail_${state.selectedCard!!.id}")
                                    }
                                }
                                val mainOnTop = navStack.size == 1
                                val rootPage = mainPageOf(model.rootTab(state.tab))
                                // 顶层 tab：示例 app MainShell 的 HorizontalPager + MainPagerState（app/MainShell.kt:85–160）。
                                val mainPagerState = rememberMainPagerState(initialPage = rootPage, pageCount = MainTabs.size)
                                LaunchedEffect(rootPage, mainOnTop) {
                                    if (mainOnTop) mainPagerState.animateToPage(rootPage) else mainPagerState.snapToPage(rootPage)
                                }
                                // 示例 app：LaunchedEffect(currentPage) { syncPage() }（app/MainShell.kt:73–75）。
                                LaunchedEffect(mainPagerState.pagerState.currentPage) { mainPagerState.syncPage() }
                                val selectNavTab: (AppTab) -> Unit = { tab ->
                                    if (tab == AppTab.FAVORITES) model.openLibraryTab() else model.selectTab(tab)
                                }
                                val currentSelectNavTab by rememberUpdatedState(selectNavTab)
                                val currentRootPage by rememberUpdatedState(rootPage)
                                val currentMainOnTop by rememberUpdatedState(mainOnTop)
                                // 手指横滑翻到另一个 tab 并停稳后，把它同步回 ViewModel（示例 app 的 tab 只活在 Pager 里，
                                // 红果的 tab 还驱动数据加载与返回逻辑，所以停稳时补一次 selectTab）。
                                LaunchedEffect(mainPagerState) {
                                    snapshotFlow { mainPagerState.pagerState.settledPage to mainPagerState.isNavigating }
                                        .collect { (page, navigating) ->
                                            if (!navigating && currentMainOnTop && page != currentRootPage) currentSelectNavTab(MainTabs[page])
                                        }
                                }
                                val selectMainTab: (AppTab) -> Unit = { tab ->
                                    mainPagerState.animateToPage(mainPageOf(tab))
                                    selectNavTab(tab)
                                }
                                // The floating bar's backdrop is ONE shell-level recording (round 18, 6df3b98) — now exactly
                                // where the COUI example records it: around the main shell's pager (MainShell.kt:88/104),
                                // with the bar a sibling outside the recording (no self-sampling).
                                val navBackdrop = rememberPageBackdrop()
                                val keyboard = LocalSoftwareKeyboardController.current
                                val navBack: () -> Unit = { keyboard?.hide(); handleAppBack() }
                                Box(Modifier.fillMaxSize()) {
                                Scaffold(
                                    // The shared feed video sits underneath the whole shell; let it show through.
                                    containerColor = if (sharedFeedPicture) Color.Transparent else COUITheme.colorScheme.backgroundWithCard,
                                    // Snackbar's own Scaffold offset already includes the system navigation bar.
                                    snackbarHost = { if (!updateCoversPage) SnackbarHost(snackbar, Modifier.testTag("app_snackbar")
                                        .padding(bottom = if (floatingNav) (navClearance - bottomSafe).coerceAtLeast(0.dp) else 0.dp)) },
                                ) { insets ->
                                    val direction = LocalLayoutDirection.current
                                    val pagePadding = PaddingValues(
                                        start = insets.calculateStartPadding(direction),
                                        end = insets.calculateEndPadding(direction),
                                    )

                                    Box(Modifier.fillMaxSize().padding(pagePadding).consumeWindowInsets(pagePadding).semantics { testTagsAsResourceId = true }) {
                                    // One page of the app, by key: "tab_<AppTab>" or "detail_<id>".
                                    val pageBody: @Composable (String) -> Unit = { key ->
                                    val keyTab = if (key.startsWith("detail_")) null else AppTab.valueOf(key.removePrefix("tab_"))
                                    val pageHasFloatingNav = !wide && keyTab?.isTopLevelTab() == true
                                    // COUI scaffolds own their insets. Full-bleed pages reserve only the bottom controls area here.
                                    val fullBleed = keyTab == null || keyTab == AppTab.ACCOUNT ||
                                        (layout == AppThemeStyle.IMMERSIVE && keyTab == AppTab.HOME)
                                    Box(Modifier.fillMaxSize().then(if (fullBleed && !pageHasFloatingNav) {
                                        Modifier.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom))
                                    } else Modifier)) {
                                    val immersiveHomeKey = layout == AppThemeStyle.IMMERSIVE && keyTab == AppTab.HOME
                                    Column(Modifier.fillMaxSize().background(
                                        if (immersiveHomeKey && sharedFeedPicture) Color.Transparent else COUITheme.colorScheme.backgroundWithCard)) {
                                        // NavDisplay keeps an outgoing detail composed until its pop finishes.
                                        val detailState = if (keyTab == null) {
                                            val snapshot = remember(key) { DetailSnapshot() }
                                            val current = state.takeIf { key == navStack.last() && showDetailPage }
                                            if (current != null) SideEffect { snapshot.state = current }
                                            current ?: snapshot.state
                                        } else null
                                        if (detailState != null) when (layout) {
                                            AppThemeStyle.IMMERSIVE -> ImmersiveDetail(detailState, model, accountModel)
                                            AppThemeStyle.CARDS -> CardsDetail(detailState, model, accountModel)
                                            AppThemeStyle.WARM -> DetailScreen(detailState, model, accountModel)
                                        }
                                        else if (keyTab != null) {
                                        val resolvedTab = if (keyTab == AppTab.FAVORITES) {
                                            if (state.tab == AppTab.FAVORITES || state.tab == AppTab.HISTORY) state.tab else lastLibraryTab
                                        } else keyTab
                                        val tabState = if (state.tab == resolvedTab) state else state.copy(tab = resolvedTab)
                                        when (keyTab) {
                                            AppTab.HOME -> when (layout) {
                                                AppThemeStyle.IMMERSIVE -> HongguoTheme(layout, dark = true, applyToWindow = false) {
                                                    ImmersiveHome(state, model, accountModel,
                                                        onCommentsVisibilityChanged = { immersiveCommentsOpen = it },
                                                        onCommentsLogin = openCommentLogin)
                                                }
                                                AppThemeStyle.CARDS -> CardsHome(state, model)
                                                AppThemeStyle.WARM -> {
                                                    // 首页不再画品牌头：大标题就是 CouiPageScaffold 的“首页”
                                                    // 大标题，搜索胶囊挂在顶栏下方，导航/搜索功能都在 HomeScreen 里。
                                                    HomeScreen(state, model)
                                                }
                                            }
                                            AppTab.CATEGORY -> when (layout) {
                                                AppThemeStyle.IMMERSIVE -> ImmersiveTheater(state, model)
                                                AppThemeStyle.CARDS -> CardsDiscover(state, model)
                                                AppThemeStyle.WARM -> CategoryScreen(state, model)
                                            }
                                            AppTab.RANK -> RankScreen(state, model)
                                            AppTab.NEW_DRAMA_CALENDAR -> NewDramaCalendarScreen(model, accountModel)
                                            AppTab.SEARCH -> SearchScreen(state, model,
                                                trending = if (layout == AppThemeStyle.CARDS) state.home.items.ifEmpty { state.category.items }.take(10) else emptyList())
                                            AppTab.FAVORITES, AppTab.HISTORY -> when (layout) {
                                                AppThemeStyle.IMMERSIVE -> ImmersiveLibrary(tabState, model, accountModel)
                                                AppThemeStyle.CARDS -> CardsLibrary(tabState, model, accountModel)
                                                AppThemeStyle.WARM -> LibraryScreen(tabState, model, accountModel)
                                            }
                                            AppTab.MINE -> MyScreen(state, model, updateModel,
                                                accountName = if (accountState.sessionStatus == AccountSessionStatus.WEBSITE_ONLY)
                                                    accountState.websiteProfile?.nickname ?: "官网登录已保存" else accountState.profile?.nickname,
                                                accountAvatar = if (accountState.sessionStatus == AccountSessionStatus.WEBSITE_ONLY)
                                                    accountState.websiteProfile?.avatarUrl else accountState.profile?.avatarUrl,
                                                accountStatus = when (accountState.sessionStatus) {
                                                    AccountSessionStatus.WEBSITE_ONLY -> "官网已登录，手机云账号未接通"
                                                    AccountSessionStatus.LOGGED_IN -> if (accountState.syncEnabled) "观看进度同步已开启" else "观看进度同步已关闭"
                                                    AccountSessionStatus.NEEDS_VERIFICATION -> "已保存账号，等待重新验证"
                                                    else -> "登录后查看收藏、历史与预约"
                                                },
                                                accountSignedIn = signedIn,
                                                onOpenAccountSection = model::openAccountSection)
                                            AppTab.ACCOUNT -> AccountScreen(accountModel, onBack = model::closeAccount, accountPageVisit = state.accountPageVisit,
                                                handleSystemBack = false,
                                                onOpenHistory = model::openPlayHistory,
                                                onOpenLibrary = model::openLibrary,
                                                onRemoveFavorite = model::removeFavorite,
                                                onAccountSettings = { model.selectTab(AppTab.ACCOUNT_SETTINGS) },
                                                latestHistory = state.history.firstOrNull(),
                                                historyCount = state.history.size)
                                            AppTab.SETTINGS -> SystemSettingsScreen(tabState,
                                                accountState = accountState,
                                                onAppearance = { model.selectTab(AppTab.THEME_STYLE) },
                                                onPlayback = { model.selectTab(AppTab.PLAYBACK_SETTINGS) },
                                                onAccount = { model.selectTab(AppTab.ACCOUNT_SETTINGS) },
                                                onStorage = { model.selectTab(AppTab.STORAGE_SETTINGS) },
                                                onDownloads = model::openDownloadSettings,
                                                onBack = model::closeSettings)
                                            AppTab.THEME_STYLE -> ThemeStyleScreen(tabState, model, model::closeThemeStyle)
                                            AppTab.PLAYBACK_SETTINGS -> PlaybackSettingsScreen(tabState, model, model::closePlaybackSettings)
                                            AppTab.ACCOUNT_SETTINGS -> AccountSettingsScreen(accountModel,
                                                historyCount = state.history.size,
                                                favoriteCount = state.chaseFavorites.size,
                                                onOpenHistory = model::openPlayHistory,
                                                onOpenAccount = { model.selectTab(AppTab.ACCOUNT) },
                                                onBack = model::closeAccountSettings)
                                            AppTab.STORAGE_SETTINGS -> StorageSettingsScreen(updateState, updateModel, model, model::closeStorageSettings)
                                            // 下载两页已是 COUI 页面（自带 Scaffold 与状态栏内边距），不再由外壳垫状态栏。
                                            AppTab.DOWNLOADS -> DownloadManagerScreen(
                                                manager = model.downloadManager,
                                                activeDownloadId = state.activeDownloadId,
                                                onPlay = model::playDownload,
                                                onOpenSettings = model::openDownloadSettings,
                                                onBack = model::closeDownloadManager,
                                            )
                                            AppTab.DOWNLOAD_SETTINGS -> DownloadSettingsScreen(model.downloadManager, model::closeDownloadSettings)
                                            // COUI 第二十一轮：观看统计已改用 CouiPageScaffold，自管状态栏 inset，顶栏模糊延伸到状态栏后。
                                            AppTab.WATCH_STATS -> WatchStatsScreen(model.watchStats, model::closeWatchStats)
                                            AppTab.PLAY_HISTORY -> PlayHistoryScreen(tabState, model)
                                            AppTab.LOCAL_FAVORITES -> LocalFavoritesScreen(tabState, model)
                                        }
                                        }
                                    }
                                    }
                                    }
                                    val mainShell: @Composable (Boolean) -> Unit = { entryActive ->
                                        Row(Modifier.fillMaxSize()) {
                                            // Wide screens: the example's WideShell — NavigationRail beside the same pager (MainShell.kt:122–140).
                                            if (wide) HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                                                AppNavigationRail(MainTabs[mainPagerState.selectedPage], selectMainTab, layout)
                                            }
                                            Box(Modifier.weight(1f).fillMaxHeight()) {
                                                Box(Modifier.fillMaxSize().then(if (navBackdrop != null && !wide) Modifier.layerBackdrop(navBackdrop) else Modifier)) {
                                                    HorizontalPager(
                                                        state = mainPagerState.pagerState,
                                                        modifier = Modifier.fillMaxSize(),
                                                        verticalAlignment = Alignment.Top,
                                                        // Example MainPager (MainShell.kt:149–154): keep the neighbours composed for a smooth swipe.
                                                        beyondViewportPageCount = 1,
                                                    ) { page ->
                                                        val key = "tab_${MainTabs[page].name}"
                                                        CompositionLocalProvider(
                                                            LocalPageActive provides (entryActive && page == rootPage && playerActive && !updateCoversPage),
                                                            LocalNavClearance provides if (!wide && !feedCommentsOpen) navClearance else 0.dp,
                                                        ) {
                                                            pageStates.SaveableStateProvider(key) { pageBody(key) }
                                                        }
                                                    }
                                                }
                                                // Example CompactShell: the floating bar sits over the pager and samples its recording
                                                // (MainShell.kt:91–100, MainBottomBar.kt). Hiding it for the feed's comments uses the
                                                // bar's own COUI 17 show / hide springs (FloatingNavigationBar `visible`).
                                                if (!wide) Box(Modifier.align(Alignment.BottomCenter)) {
                                                    HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                                                        val material = rememberMaterialBackdropProvider(navBackdrop.takeIf { playerActive })
                                                        CompositionLocalProvider(LocalMaterialBackdrop provides material) {
                                                            AppNavigation(MainTabs[mainPagerState.selectedPage], selectMainTab,
                                                                Modifier.onSizeChanged {
                                                                    capsuleHeight = with(density) { it.height.toDp() }
                                                                }, visible = !feedCommentsOpen)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    val navPage: @Composable (String) -> Unit = { key ->
                                        // False while this entry is animating out, so its back handlers and taps stand down.
                                        val entryActive = LocalNavAnimatedContentScope.current.transition.targetState == EnterExitState.Visible
                                        if (key == MainShellKey) mainShell(entryActive)
                                        else CompositionLocalProvider(
                                            LocalPageActive provides (entryActive && playerActive && !updateCoversPage),
                                            LocalNavClearance provides 0.dp,
                                        ) { pageBody(key) }
                                    }
                                    val currentNavPage by rememberUpdatedState(navPage)
                                    val navEntries = rememberDecoratedNavEntries(
                                        backStack = navStack,
                                        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                                        entryProvider = { key -> NavEntry(key) { currentNavPage(key) } },
                                    )
                                    NavDisplay(
                                        entries = navEntries,
                                        onBack = navBack,
                                        transitionEffects = NavDisplayTransitionEffects(),
                                    )
                                    }
                                }
                                }
                            }
                            AnimatedVisibility(
                                visible = directPlayLoading,
                                enter = fadeIn(AppMotion.fadeSpec()),
                                exit = fadeOut(AppMotion.fadeSpec()),
                                modifier = Modifier.align(Alignment.Center),
                            ) {
                                // Direct play (upstream): a small scrim pill while the drama resolves, over the page it was opened from.
                                Row(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.72f))
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(strokeWidth = 2.dp, size = 18.dp,
                                        colors = ProgressIndicatorDefaults.loadingViewColors(foregroundColor = Color.White, backgroundColor = Color.Transparent))
                                    Text("正在打开剧集…", color = Color.White, style = COUITheme.textStyles.bodyS)
                                }
                            }
                            AnimatedVisibility(
                                visibleState = playerVisibility,
                                modifier = Modifier.fillMaxSize(),
                                // Full-screen tier of the shared spec (AppMotion), opaque-first: the player rises over the
                                // page, which stays put underneath; closing mirrors it.
                                enter = slideInVertically(AppMotion.offsetSpring()) { it / AppMotion.OverlayRiseDivisor },
                                exit = slideOutVertically(AppMotion.offsetSpring()) { it / AppMotion.OverlayRiseDivisor },
                            ) {
                                // False as soon as the player starts closing, not when the exit animation ends.
                                val playerOpenActive = transition.targetState == EnterExitState.Visible
                                // Registered after the page stack's NavDisplay, so Back on the player closes the player
                                // instead of driving the (covered) page stack's predictive back underneath it.
                                BackHandler(enabled = playerOpenActive && state.playerOpen) { model.closePlayer() }
                                HongguoTheme(layout, dark = true, applyToWindow = false) {
                                    EpisodePlayerScreen(state, model, accountModel, active = playerOpenActive,
                                        onCommentsLogin = openCommentLogin, snackbarHostState = playerSnackbar)
                                }
                            }
                            }
                            }
                            }
                            val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
                            // Keep a quick second Back from falling through to the Activity while the page exits.
                            BackHandler(enabled = updateCoversPage && !showUpdate) { }
                            updateTransition.AnimatedVisibility(
                                visible = { it },
                                // The COUI page switch, same as a pushed sub-page (round 16,
                                // NavTransitions.COUIDefault): full-width slide on the 350ms
                                // COUI tween, fully opaque, no fade on either side. Rounds 12–15
                                // ran this host on a 1/6-width StiffnessMediumLow spring slide,
                                // which took over a second each way with the two pages side by
                                // side on screen — the About page's "drawn twice" window in the
                                // round-15 acceptance recording.
                                enter = slideInHorizontally(AppMotion.pageSpec()) { direction * it },
                                exit = slideOutHorizontally(AppMotion.pageSpec()) { direction * it },
                            ) {
                                Box(Modifier.fillMaxSize()) {
                                    UpdatePage(updateState, updateModel, this@MainActivity,
                                        snackbarHostState = snackbar, active = transition.targetState == EnterExitState.Visible)
                                }
                            }
                            }
                        }
                    }
                }
                val updateNotice = updateState.notice.takeIf { showMain }
                LaunchedEffect(updateNotice, state.playerOpen) {
                    if (updateNotice == null) return@LaunchedEffect
                    val failed = updateState.error != null && !updateState.downloading
                    if (state.playerOpen) {
                        updateModel.consumeNotice()
                        playerSnackbar.showSnackbar(updateNotice)
                        return@LaunchedEffect
                    }
                    val result = snackbar.showSnackbar(
                        message = updateNotice,
                        actionLabel = if (failed) "查看" else null,
                        duration = if (failed) SnackbarDuration.Long else SnackbarDuration.Short,
                    )
                    updateModel.consumeNotice()
                    if (result == SnackbarResult.ActionPerformed) updateModel.showUpdateDialog()
                }
                if (showMain && commentLoginVisible && !signedIn) Dialog(onDismissRequest = { commentLoginVisible = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
                    CompositionLocalProvider(LocalAccountHeroUnderBar provides {}) {
                        Box(Modifier.fillMaxSize().background(COUITheme.colorScheme.backgroundWithCard)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) {
                            AccountScreen(accountModel, onBack = { commentLoginVisible = false },
                                onOpenLibrary = {}, onOpenHistory = {})
                        }
                    }
                }
                if (showMain && !updateCoversPage) ReservationResultDialog(accountState.reservationResult, accountModel::consumeReservationResult)
                }
                }
            }
            } // LocalThemeAccent
        }
    }
}

/** A stable host for overlays even when every page and the player are replaced. */
@Composable
internal fun AppOverlayHost(content: @Composable () -> Unit) {
    Scaffold(modifier = Modifier.fillMaxSize(), contentWindowInsets = WindowInsets(0, 0, 0, 0)) { content() }
}

/**
 * The saved theme, read before composition so the window and system bars match it from the first Compose frame.
 * The system's starting window (themes.xml) is drawn earlier and stays light; a dark splash would need a
 * separate starting theme.
 */
private fun ComponentActivity.storedThemePalette(): HongguoPalette {
    val preferences = getSharedPreferences(ThemePreferences.FILE, android.content.Context.MODE_PRIVATE)
    val systemDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    val mode = ThemeMode.stored(preferences.getString(ThemePreferences.MODE, null),
        preferences.getBoolean(ThemePreferences.DARK_FOLLOWS_SYSTEM, false))
    // COUI (phase9): the pre-Compose window paint uses the stored COUI palette. The layout no
    // longer forces dark — 沉浸暗场 opens on its always-dark feed through HongguoTheme instead.
    return storedCouiPalette(resolveDark(mode, systemDark))
}

private fun AppTab.showsAppNavigation(): Boolean = when (this) {
    AppTab.HOME, AppTab.CATEGORY, AppTab.FAVORITES, AppTab.HISTORY, AppTab.MINE -> true
    else -> false
}

/** COUI 第二十四轮：页面栈栈底（主壳）的 key，同示例 app 的 Route.Main。 */
internal const val MainShellKey = "main"

/** 主壳 Pager 的页序 = 底栏 / 侧栏顺序：首页、发现、片单（收藏 / 历史共用一页）、我的。 */
internal val MainTabs = listOf(AppTab.HOME, AppTab.CATEGORY, AppTab.FAVORITES, AppTab.MINE)

internal fun mainPageOf(tab: AppTab): Int = when (tab) {
    AppTab.CATEGORY -> 1
    AppTab.FAVORITES, AppTab.HISTORY -> 2
    AppTab.MINE -> 3
    else -> 0
}

/** False while a page is animating out, so its back handlers and taps stand down. */
internal val LocalPageActive = compositionLocalOf { true }

/**
 * COUI 第二十轮（B7 延伸）：页面里的一次性短提示交给所在宿主的 COUI Snackbar（原为系统 Toast）。
 * App 根部提供主页宿主，播放器内覆盖为播放器自己的宿主。值是 remember 过的稳定 lambda。
 */
internal val LocalAppNotice = staticCompositionLocalOf<(String) -> Unit> { {} }

/** Holds the last successfully composed state of a single detail destination during its exit. */
private class DetailSnapshot {
    var state: HongguoUiState? = null
}
