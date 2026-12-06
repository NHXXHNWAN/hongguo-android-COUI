package com.hongguo.android

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import com.hongguo.android.ui.AppHaptic
import com.hongguo.android.ui.AppMotion
import com.hongguo.android.ui.rememberAppHaptics
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.NavigationRail
import io.github.suqi8.coui.kmp.basic.NavigationRailItem
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Contacts
import io.github.suqi8.coui.kmp.icon.extended.GridView
import io.github.suqi8.coui.kmp.icon.extended.Home
import io.github.suqi8.coui.kmp.icon.extended.Playlist
import java.util.Locale

@Composable
internal fun AppNavigation(selected: AppTab, onSelect: (AppTab) -> Unit, modifier: Modifier = Modifier) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val active = when (selected) {
        AppTab.HISTORY -> AppTab.FAVORITES
        AppTab.ACCOUNT, AppTab.SETTINGS, AppTab.THEME_STYLE, AppTab.PLAYBACK_SETTINGS, AppTab.ACCOUNT_SETTINGS, AppTab.STORAGE_SETTINGS, AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES -> AppTab.MINE
        else -> selected
    }
    val navHaptics = rememberAppHaptics()
    fun select(tab: AppTab) {
        keyboard?.hide()
        focus.clearFocus()
        navHaptics(AppHaptic.Tap)
        onSelect(tab)
    }
    FloatingNavigationBar(modifier = modifier) {
        appNavTabs.forEach { item ->
            val isSelected = active == item.tab
            FloatingNavigationBarItem(
                selected = isSelected,
                onClick = { select(item.tab) },
                icon = if (isSelected) item.selectedIcon else item.icon,
                label = item.label,
                modifier = Modifier.testTag("nav_${item.tab.name.lowercase(Locale.ROOT)}").navItemEmphasis(isSelected),
            )
        }
    }
}

private val appNavTabs = listOf(
    AppNavTab(AppTab.HOME, "首页", COUIIcons.Home, COUIIcons.Home),
    AppNavTab(AppTab.CATEGORY, "发现", COUIIcons.GridView, COUIIcons.GridView),
    AppNavTab(AppTab.FAVORITES, "片单", COUIIcons.Playlist, COUIIcons.Playlist),
    AppNavTab(AppTab.MINE, "我的", COUIIcons.Contacts, COUIIcons.Contacts),
)

/** Wide screens use COUI's side rail with the same destinations as the floating bar. */
@Composable
internal fun AppNavigationRail(selected: AppTab, onSelect: (AppTab) -> Unit, style: AppThemeStyle,
                               modifier: Modifier = Modifier) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val active = when (selected) {
        AppTab.HISTORY -> AppTab.FAVORITES
        AppTab.ACCOUNT, AppTab.SETTINGS, AppTab.THEME_STYLE, AppTab.PLAYBACK_SETTINGS, AppTab.ACCOUNT_SETTINGS,
        AppTab.STORAGE_SETTINGS, AppTab.PLAY_HISTORY, AppTab.LOCAL_FAVORITES -> AppTab.MINE
        else -> selected
    }
    val railHaptics = rememberAppHaptics()
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        color = if (style == AppThemeStyle.CARDS) COUITheme.colorScheme.cardBackground else COUITheme.colorScheme.backgroundWithCard,
        showDivider = false,
        minWidth = 84.dp,
    ) {
        appNavTabs.forEach { item ->
            val isSelected = active == item.tab
            NavigationRailItem(
                selected = isSelected,
                onClick = {
                    keyboard?.hide()
                    focus.clearFocus()
                    railHaptics(AppHaptic.Tap)
                    onSelect(item.tab)
                },
                icon = if (isSelected) item.selectedIcon else item.icon,
                label = item.label,
                modifier = Modifier.testTag("nav_rail_${item.tab.name.lowercase(Locale.ROOT)}").navItemEmphasis(isSelected),
            )
        }
    }
}

private data class AppNavTab(val tab: AppTab, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

/**
 * 底栏 / 侧栏选中强调（第十三轮）：COUI 的 FloatingNavigationBarItem /
 * NavigationRailItem 的 icon 只收 ImageVector、没有 composable 图标槽（官方文档
 * 确认），App 层无法单独缩放图标；退而在 item 的 modifier 层做整项缩放强调——
 * 选中项以 AppMotion.microSpringSpec 放大到 1.12，库内的滑选与配色不变。
 */
@Composable
private fun Modifier.navItemEmphasis(selected: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = AppMotion.microSpringSpec(),
        label = "navItemEmphasis",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}
