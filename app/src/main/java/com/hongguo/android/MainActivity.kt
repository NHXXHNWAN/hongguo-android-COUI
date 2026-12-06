package com.hongguo.android

import androidx.compose.foundation.isSystemInDarkTheme
import android.content.res.Configuration
import android.os.Bundle
import android.widget.Toast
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
import com.hongguo.android.ui.coui.LocalPublishNavBackdrop
import com.hongguo.android.ui.coui.rememberMaterialBackdropProvider
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import com.hongguo.tv.TvMode
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (TvMode.redirectFromPhoneIfNeeded(this)) return
        applyThemeWindow(storedThemePalette())
        val startupPreferences = StartupLoginPreferences(this)
        setContent {
            val model: HongguoViewModel = viewModel()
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
            // The style picks each page's layout; the mode picks light or dark colors for it.
            val layout = state.themeStyle
            val dark = resolveDark(state.themeMode, layout, isSystemInDarkTheme())
            // 沉浸暗场's video feed stays dark in every mode, with its status bar and bottom bar.
            val feedDark = showMain && layout == AppThemeStyle.IMMERSIVE && state.tab == AppTab.HOME && state.selectedCard == null
            // A detail page's blurred header and the account page's cinema hero run behind the transparent status bar.
            var detailPictureUnderBar by remember(state.selectedCard?.id) { mutableStateOf(true) }
            var accountHeroUnderBar by remember(startupRoute, state.tab, state.accountPageVisit) { mutableStateOf(true) }
            val statusBarOverPicture = updateDarkWindow || (!isWideLayout() && when (startupRoute) {
                StartupLoginRoute.LOADING -> false
                StartupLoginRoute.LOGIN -> accountHeroUnderBar
                StartupLoginRoute.HOME -> if (state.selectedCard != null) detailPictureUnderBar
                    else state.tab == AppTab.ACCOUNT && accountHeroUnderBar
            })
            // The player owns the system bars while open; the theme re-applies them when it closes.
            HongguoTheme(layout, dark = dark, windowDark = dark || feedDark || updateDarkWindow, statusBarOverPicture = statusBarOverPicture, applyToWindow = !state.playerOpen) {
                CompositionLocalProvider(
                    LocalDetailPictureUnderBar provides { detailPictureUnderBar = it },
                    LocalAccountHeroUnderBar provides { accountHeroUnderBar = it },
                ) {
                val pageStates = rememberSaveableStateHolder()
                UpdateInstallLifecycle(updateState, updateModel, this@MainActivity, deferred = !showMain)
                val signedIn = accountState.sessionStatus == AccountSessionStatus.LOGGED_IN
                BackHandler(enabled = showMain && !updateCoversPage && (state.playerOpen || state.selectedCard != null || state.tab != AppTab.HOME)) {
                    when {
                        state.playerOpen -> model.closePlayer()
                        state.selectedCard != null -> model.closeDetail()
                        state.tab == AppTab.SEARCH -> model.closeSearch()
                        state.tab == AppTab.RANK -> model.closeRank()
                        state.tab == AppTab.ACCOUNT -> model.closeAccount()
                        state.tab == AppTab.SETTINGS -> model.closeSettings()
                        state.tab == AppTab.THEME_STYLE -> model.closeThemeStyle()
                        state.tab == AppTab.PLAYBACK_SETTINGS -> model.closePlaybackSettings()
                        state.tab == AppTab.ACCOUNT_SETTINGS -> model.closeAccountSettings()
                        state.tab == AppTab.STORAGE_SETTINGS -> model.closeStorageSettings()
                        state.tab in setOf(AppTab.HISTORY, AppTab.FAVORITES) -> model.closeLibrary()
                        state.tab in setOf(AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES) -> model.closeMyLibrary()
                        else -> model.selectTab(AppTab.HOME)
                    }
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
                            // The player rises over the detail page and fades away when closed.
                            AnimatedContent(targetState = state.playerOpen && state.detail != null, label = "player_transition",
                                transitionSpec = {
                                    // Full-screen tier of the shared spec (AppMotion): the same spring and the
                                    // same rise fraction in both directions — opening and closing mirror each
                                    // other instead of the old 300/260ms, 1/8 vs 1/10 pair. Opaque-first since
                                    // round 15: neither side fades. The player rises fully opaque over the
                                    // page, which simply stays put underneath (ExitTransition.None); closing
                                    // mirrors it — the page is already fully there (EnterTransition.None)
                                    // while the player sinks away. The old +fadeIn/+fadeOut pair made the
                                    // video and the page translucent over each other for the whole fade.
                                    if (targetState) slideInVertically(AppMotion.offsetSpring()) { it / AppMotion.OverlayRiseDivisor }
                                        .togetherWith(ExitTransition.None)
                                    else EnterTransition.None.togetherWith(slideOutVertically(AppMotion.offsetSpring()) { it / AppMotion.OverlayRiseDivisor })
                                }) { playerShown ->
                            // False as soon as the player starts closing (or the page starts leaving), not when the fade ends.
                            val playerActive = transition.targetState == EnterExitState.Visible
                            if (playerShown) {
                                HongguoTheme(layout, dark = true, applyToWindow = false) {
                                    EpisodePlayerScreen(state, model, accountModel, active = playerActive)
                                }
                            } else {
                                val showNav = state.selectedCard == null && state.tab.showsAppNavigation()
                                val wide = isWideLayout()
                                val floatingNav = showNav && !wide
                                val density = LocalDensity.current
                                val bottomSafe = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()
                                var capsuleHeight by remember(density) { mutableStateOf(0.dp) }
                                val navClearance = capsuleHeight.takeIf { it > 0.dp } ?: (72.dp + bottomSafe)
                                val screenKey = state.selectedCard?.let { "detail_${it.id}" } ?: "tab_${state.tab.name}"
                                // One shell-lifetime holder for the floating bar's backdrop (round 17).
                                // It used to be remembered per screenKey, and every leaving page's
                                // PublishNavBackdrop nulled it on dispose — so at the switch instant
                                // the bar's material provider collapsed to null (or rebound to the
                                // entering page's not-yet-recorded layer) and the capsule dropped
                                // out of material rendering into COUI's opaque bar fill for a frame:
                                // the black flash on tab switches. The holder now survives switches
                                // and a dispose can no longer blank it (null publishes are ignored):
                                // the bar keeps sampling the outgoing page's recording — cleared
                                // over the same backgroundWithCard as every page backdrop — until
                                // the entering page's first publish replaces it, which lands in
                                // that page's first composition, ahead of the frame in which its
                                // layerBackdrop node first records. This mirrors the COUI example
                                // shell, whose MainBottomBar receives a single backdrop for the
                                // pages under the bar rather than a per-page swap.
                                val navBackdrop = remember { mutableStateOf<LayerBackdrop?>(null) }
                                val publishNavBackdrop = remember(navBackdrop) {
                                    { layer: LayerBackdrop? -> if (layer != null) navBackdrop.value = layer }
                                }
                                Row(Modifier.fillMaxSize()) {
                                // The rail used to pop in and out with the page state; it now slides from
                                // the start edge on the shared spring, so the content column breathes
                                // with it instead of jumping (twelfth round, AppMotion).
                                val railSlideSign = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
                                AnimatedVisibility(
                                    visible = wide && showNav,
                                    enter = slideInHorizontally(AppMotion.offsetSpring()) { -railSlideSign * it } + fadeIn(AppMotion.fadeSpec()),
                                    exit = slideOutHorizontally(AppMotion.offsetSpring()) { -railSlideSign * it } + fadeOut(AppMotion.fadeSpec()),
                                ) {
                                    HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                                        AppNavigationRail(state.tab, model::selectTab, layout)
                                    }
                                }
                                Box(Modifier.weight(1f).fillMaxHeight()) {
                                Scaffold(
                                    containerColor = COUITheme.colorScheme.backgroundWithCard,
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
                                    AnimatedContent(targetState = screenKey, label = "page_transition", modifier = Modifier.fillMaxSize().clipToBounds(),
                                        transitionSpec = { pageTransition(initialState, targetState, direction) }) { key ->
                                    val pageActive = playerActive && transition.targetState == EnterExitState.Visible
                                    val keyTab = if (key.startsWith("detail_")) null else AppTab.valueOf(key.removePrefix("tab_"))
                                    // Keep the leaving page's inset until its transition finishes.
                                    val pageHasFloatingNav = !wide && keyTab?.showsAppNavigation() == true
                                    CompositionLocalProvider(
                                        LocalPageActive provides (pageActive && !updateCoversPage),
                                        LocalNavClearance provides if (pageHasFloatingNav) navClearance else 0.dp,
                                        LocalPublishNavBackdrop provides publishNavBackdrop.takeIf { floatingNav && pageActive && key == screenKey },
                                    ) {
                                    pageStates.SaveableStateProvider(key) {
                                    // COUI scaffolds own their insets. Full-bleed pages reserve only the bottom controls area here.
                                    val fullBleed = keyTab == null || keyTab == AppTab.ACCOUNT ||
                                        (layout == AppThemeStyle.IMMERSIVE && keyTab == AppTab.HOME)
                                    Box(Modifier.fillMaxSize().then(if (fullBleed && !pageHasFloatingNav) {
                                        Modifier.windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Bottom))
                                    } else Modifier)) {
                                    Column(Modifier.fillMaxSize().background(COUITheme.colorScheme.backgroundWithCard)) {
                                        // AnimatedContent can keep several outgoing details alive at once.
                                        val detailState = if (keyTab == null) {
                                            val snapshot = remember(key) { DetailSnapshot() }
                                            val current = state.takeIf { key == screenKey }
                                            if (current != null) SideEffect { snapshot.state = current }
                                            current ?: snapshot.state
                                        } else null
                                        if (detailState != null) when (layout) {
                                            AppThemeStyle.IMMERSIVE -> ImmersiveDetail(detailState, model, accountModel)
                                            AppThemeStyle.CARDS -> CardsDetail(detailState, model, accountModel)
                                            AppThemeStyle.WARM -> DetailScreen(detailState, model, accountModel)
                                        }
                                        else if (keyTab != null) {
                                        val tabState = if (state.tab == keyTab) state else state.copy(tab = keyTab)
                                        when (keyTab) {
                                            AppTab.HOME -> when (layout) {
                                                AppThemeStyle.IMMERSIVE -> HongguoTheme(layout, dark = true, applyToWindow = false) {
                                                    ImmersiveHome(state, model)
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
                                            AppTab.SEARCH -> SearchScreen(state, model,
                                                trending = if (layout == AppThemeStyle.CARDS) state.home.items.take(10) else emptyList())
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
                                                onBack = model::closeSettings)
                                            AppTab.THEME_STYLE -> ThemeStyleScreen(tabState, model, model::closeThemeStyle)
                                            AppTab.PLAYBACK_SETTINGS -> PlaybackSettingsScreen(tabState, model, model::closePlaybackSettings)
                                            AppTab.ACCOUNT_SETTINGS -> AccountSettingsScreen(accountModel,
                                                historyCount = state.history.size,
                                                favoriteCount = state.chaseFavorites.size,
                                                onOpenHistory = model::openPlayHistory,
                                                onOpenAccount = { model.selectTab(AppTab.ACCOUNT) },
                                                onBack = model::closeAccountSettings)
                                            AppTab.STORAGE_SETTINGS -> StorageSettingsScreen(updateState, updateModel, model::closeStorageSettings)
                                            AppTab.PLAY_HISTORY -> PlayHistoryScreen(tabState, model)
                                            AppTab.LOCAL_FAVORITES -> LocalFavoritesScreen(tabState, model)
                                        }
                                        }
                                    }
                                    // A leaving page still shows for a moment; block its outgoing overlay from taking taps.
                                    if (!pageActive) Box(Modifier.matchParentSize().pointerInput(Unit) {
                                        awaitPointerEventScope { while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() } }
                                    })
                                    }
                                    }
                                    }
                                    }
                                    // The floating bar used to vanish the instant a page started sliding
                                    // (audit: "the page is still sliding, the bar is already gone"). It now
                                    // sinks/rises over its own height on the shared spring + fade, in step
                                    // with the page transition it accompanies (twelfth round, AppMotion).
                                    // Fully qualified: this call sits deep inside the wide-layout Row's lambda,
                                    // so the plain name resolves to the RowScope overload whose implicit
                                    // receiver is out of scope here; the top-level function is the one meant.
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = floatingNav,
                                        modifier = Modifier.align(Alignment.BottomCenter),
                                        enter = slideInVertically(AppMotion.offsetSpring()) { it } + fadeIn(AppMotion.fadeSpec()),
                                        exit = slideOutVertically(AppMotion.offsetSpring()) { it } + fadeOut(AppMotion.fadeSpec()),
                                    ) {
                                        HongguoTheme(layout, dark = dark || feedDark, applyToWindow = false) {
                                            val material = rememberMaterialBackdropProvider(navBackdrop.value.takeIf { playerActive })
                                            CompositionLocalProvider(LocalMaterialBackdrop provides material) {
                                                AppNavigation(state.tab, model::selectTab,
                                                    Modifier.onSizeChanged {
                                                        capsuleHeight = with(density) { it.height.toDp() }
                                                    })
                                            }
                                        }
                                    }
                                    }
                                }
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
                        Toast.makeText(this@MainActivity, updateNotice, Toast.LENGTH_SHORT).show()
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
                if (showMain && !updateCoversPage) ReservationResultDialog(accountState.reservationResult, accountModel::consumeReservationResult)
                }
                }
            }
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

/**
 * The one page-transition language of the app: COUI's own page switch, adopted
 * wholesale in round 16 (the self-invented compositions of rounds 12–15 — fade
 * cross-dissolves, then 1/6-travel spring slides with a 0.98 scale settle and a
 * 90ms quick-fade — were rejected on device as double-exposure disasters).
 *
 * The reference is the COUI library itself: `NavTransitions.COUIDefault` in
 * coui-nav, whose geometry and timing are transcribed from `Animation.COUI.
 * Activity` (`coui_open_slide_*` / `coui_close_slide_*`), and the official
 * example app, which switches pages with exactly that preset (AppNavHost's
 * NavDisplay) and top-level tabs with a HorizontalPager (MainShell). Mapped
 * onto this AnimatedContent host:
 * - Push: the entering page slides the FULL width in from the trailing edge on
 *   [AppMotion.pageSpec] (350ms, the COUI curve); the covered page shifts
 *   [AppMotion.CoveredShiftFraction] (30%) toward the leading edge. Neither
 *   page ever changes alpha. (COUI additionally dims the covered page with a
 *   black scrim from its nav effects layer; this host has no scrim slot, so
 *   the covered page simply stays opaque — no substitute fade is introduced.)
 * - Pop: the exact mirror — the revealed page returns from the 30% shift
 *   underneath (zIndex -1) while the leaving page slides the full width out.
 * - Tab switch: the pager's geometry — the two pages sit side by side and
 *   slide a full width together in the direction of the tab order, both fully
 *   opaque, no scale, no fade.
 * Depth only decides which of the three shapes applies, never private numbers.
 */
private fun pageTransition(from: String, to: String, direction: LayoutDirection): ContentTransform {
    fun depth(key: String) = when {
        key.startsWith("detail_") -> 3
        key == "tab_${AppTab.THEME_STYLE.name}" || key == "tab_${AppTab.PLAYBACK_SETTINGS.name}" ||
            key == "tab_${AppTab.ACCOUNT_SETTINGS.name}" || key == "tab_${AppTab.STORAGE_SETTINGS.name}" ||
            key == "tab_${AppTab.ACCOUNT.name}" -> 2
        key == "tab_${AppTab.SEARCH.name}" || key == "tab_${AppTab.RANK.name}" ||
            key == "tab_${AppTab.SETTINGS.name}" ||
            key == "tab_${AppTab.PLAY_HISTORY.name}" || key == "tab_${AppTab.LOCAL_FAVORITES.name}" -> 1
        else -> 0
    }
    // Bottom-bar order (AppNavigation's AppNavTabs); HISTORY shares FAVORITES'
    // bar slot, exactly as the bar itself maps it.
    fun tabOrder(key: String) = when (key.removePrefix("tab_")) {
        AppTab.HOME.name -> 0
        AppTab.CATEGORY.name -> 1
        AppTab.FAVORITES.name, AppTab.HISTORY.name -> 2
        AppTab.MINE.name -> 3
        else -> 0
    }
    val depthChange = depth(to) - depth(from)
    val end = if (direction == LayoutDirection.Ltr) 1 else -1
    val spec = AppMotion.pageSpec()
    return when {
        // Push (COUI coui_open_slide_*): full-width opaque slide-in; the covered
        // page only parallax-shifts 30% underneath, equally opaque.
        depthChange > 0 -> slideInHorizontally(spec) { end * it }
            .togetherWith(slideOutHorizontally(spec) { -end * (it * AppMotion.CoveredShiftFraction).roundToInt() })
        // Pop (COUI coui_close_slide_*), the exact mirror: the revealed page
        // slides back from the 30% covered shift underneath (zIndex -1) while
        // the leaving page slides the full width out over it.
        depthChange < 0 -> slideInHorizontally(spec) { -end * (it * AppMotion.CoveredShiftFraction).roundToInt() }
            .togetherWith(slideOutHorizontally(spec) { end * it })
            .apply { targetContentZIndex = -1f }
        // Tab switch: the COUI example shell's pager geometry — adjacent pages,
        // one full-width slide in the tab-order direction, both pages opaque
        // from the first frame to the last, no scale settle, no fade.
        else -> {
            val side = if (tabOrder(to) >= tabOrder(from)) end else -end
            slideInHorizontally(spec) { side * it }
                .togetherWith(slideOutHorizontally(spec) { -side * it })
        }
    }
}

/** False while a page is animating out, so its back handlers and taps stand down. */
internal val LocalPageActive = compositionLocalOf { true }

/** Holds the last successfully composed state of a single detail destination during its exit. */
private class DetailSnapshot {
    var state: HongguoUiState? = null
}
