package com.hongguo.android

import com.hongguo.android.ui.coui.CouiBackButton
import com.hongguo.android.ui.coui.topBarColor
import com.hongguo.android.ui.coui.topBarGlow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import com.hongguo.android.ui.coui.CouiScreenHost
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Refresh
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * 观看历史页（phase9 结构）：[CouiScreenHost] + 固定小顶栏，
 * 返回在顶栏导航位，管理 / 清空在顶栏 actions。
 */
@Composable
internal fun PlayHistoryScreen(state: HongguoUiState, model: HongguoViewModel) {
    var managing by rememberSaveable(state.historyOwnerId) { mutableStateOf(false) }
    var confirmClear by rememberSaveable(state.historyOwnerId) { mutableStateOf(false) }
    val canClear = state.history.isNotEmpty()
    LaunchedEffect(canClear) {
        if (!canClear) {
            managing = false
            confirmClear = false
        }
    }
    val scrollBehavior = COUIScrollBehavior()
    CouiScreenHost(
        modifier = Modifier.fillMaxSize().testTag("play_history_screen"),
        topBar = {
            SmallTopAppBar(
                title = "观看历史",
                color = topBarColor(),
                glow = topBarGlow(scrollBehavior),
                navigationIcon = {
                    CouiBackButton(onClick = model::closeMyLibrary, modifier = Modifier.testTag("play_history_back"))
                },
                actions = {
                    if (canClear) {
                        if (managing) TextButton("清空", onClick = { confirmClear = true }, modifier = Modifier.testTag("clear_history"))
                        LibraryManageButton(managing) { managing = !managing }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { hostPadding ->
        Box(Modifier.fillMaxSize()) {
            LocalLibraryList(state.history, true, managing, model,
                Modifier.fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                state.libraryError ?: state.historyError, hostPadding)
            // 放在 CouiScreenHost 内容里才能拿到页面 backdrop 做模糊。
            if (confirmClear && canClear) LocalClearDialog(true, model) { confirmClear = false }
        }
    }
}

/** 我的收藏 opened from 我的: unified favorites list across device and signed-in account. */
@Composable
internal fun LocalFavoritesScreen(state: HongguoUiState, model: HongguoViewModel) {
    var managing by rememberSaveable(state.historyOwnerId) { mutableStateOf(false) }
    var confirmClear by rememberSaveable(state.historyOwnerId) { mutableStateOf(false) }
    val entries = remember(state.chaseFavorites) { state.chaseFavorites.map { it.entry } }
    val canManage = entries.isNotEmpty()
    val canClear = state.historyOwnerId == null && state.favorites.isNotEmpty()
    LaunchedEffect(canManage) { if (!canManage) managing = false }
    LaunchedEffect(canClear) { if (!canClear) confirmClear = false }
    // 上游：登录后补全收藏里只有占位信息的条目，并提供手动刷新。
    LaunchedEffect(state.historyOwnerId) {
        model.backfillPlaceholderFavoritesIfNeeded()
    }
    val scrollBehavior = COUIScrollBehavior()
    CouiScreenHost(
        modifier = Modifier.fillMaxSize().testTag("local_favorites_screen"),
        topBar = {
            SmallTopAppBar(
                title = "我的收藏",
                color = topBarColor(),
                glow = topBarGlow(scrollBehavior),
                navigationIcon = {
                    CouiBackButton(onClick = model::closeMyLibrary, modifier = Modifier.testTag("local_favorites_back"))
                },
                actions = {
                    if (state.historyOwnerId != null) {
                        IconButton(onClick = model::reloadLibrary, modifier = Modifier.testTag("refresh_favorites")) {
                            Icon(COUIIcons.Refresh, "刷新收藏", tint = COUITheme.colorScheme.labelPrimary)
                        }
                    }
                    if (canManage) {
                        if (managing && canClear) TextButton("清空", onClick = { confirmClear = true }, modifier = Modifier.testTag("clear_favorites"))
                        LibraryManageButton(managing) { managing = !managing }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { hostPadding ->
        Box(Modifier.fillMaxSize()) {
            LocalLibraryList(entries, false, managing, model,
                Modifier.fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                state.libraryError ?: state.chaseFavoritesError, hostPadding)
            // 放在 CouiScreenHost 内容里才能拿到页面 backdrop 做模糊。
            if (confirmClear && canClear) LocalClearDialog(false, model) { confirmClear = false }
        }
    }
}
