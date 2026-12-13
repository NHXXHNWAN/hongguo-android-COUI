package com.hongguo.android

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.lifecycle.ViewModelProvider
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hongguo.account.AccountSection
import com.hongguo.account.AccountViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationFlowTest {
    @get:Rule(order = 0) val startup = startupLoginCompletedRule()
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()

    @Test fun fullScreenSearchAndAccountReturnToTheirOriginalTabs() {
        lateinit var model: HongguoViewModel
        compose.runOnIdle { model = ViewModelProvider(compose.activity)[HongguoViewModel::class.java] }
        val originalStyle = model.state.value.themeStyle
        try {
            compose.runOnIdle { model.setThemeStyle(AppThemeStyle.WARM) }
            compose.onNodeWithTag("nav_search").assertDoesNotExist()
            compose.onNodeWithTag("nav_category").performClick()
            compose.onNodeWithTag("category_search").performClick()
            compose.onNodeWithTag("search_input").assertExists()
            compose.onNodeWithTag("nav_home").assertDoesNotExist()
            compose.runOnIdle { model.selectTab(AppTab.ACCOUNT) }
            compose.onNodeWithTag("account_back").performScrollTo().performClick()
            compose.runOnIdle { assertEquals(AppTab.SEARCH, model.state.value.tab) }
            pressBack()
            compose.runOnIdle { assertEquals(AppTab.CATEGORY, model.state.value.tab) }
            compose.onNodeWithTag("nav_favorites").performClick()
            compose.onNodeWithTag("favorites_list").assertExists()
            compose.runOnIdle { model.selectTab(AppTab.ACCOUNT) }
            compose.onNodeWithTag("account_back").performScrollTo().performClick()
            compose.onNodeWithTag("favorites_list").assertExists()
            compose.onNodeWithText("云片单").assertDoesNotExist()
            openLibraryHistory()
            compose.onNodeWithTag("history_list").assertExists()
            compose.onNodeWithTag("cloud_library").assertDoesNotExist()
            pressBack()
            compose.runOnIdle { assertEquals(AppTab.CATEGORY, model.state.value.tab) }
            compose.onNodeWithTag("nav_home").performClick()
            compose.onNodeWithTag("home_search").performClick()
            pressBack()
            compose.runOnIdle { assertEquals(AppTab.HOME, model.state.value.tab) }
        } finally {
            compose.runOnIdle { model.setThemeStyle(originalStyle) }
        }
    }

    @Test fun floatingBarOpensFavoritesOnReselectAndOnReturn() {
        compose.onNodeWithTag("nav_mine").performClick()
        compose.onNodeWithTag("nav_favorites").performClick()
        compose.onNodeWithTag("favorites_list").assertExists()
        openLibraryHistory()
        compose.onNodeWithTag("history_list").assertExists()
        compose.onNodeWithTag("nav_favorites").performClick()
        compose.onNodeWithTag("favorites_list").assertExists()
        openLibraryHistory()
        compose.onNodeWithTag("nav_mine").performClick()
        compose.onNodeWithTag("nav_favorites").performClick()
        compose.onNodeWithTag("favorites_list").assertExists()
    }

    @Test fun onlyActiveAccountPageShowsBackDuringTransition() {
        val model = ViewModelProvider(compose.activity)[HongguoViewModel::class.java]
        compose.runOnIdle { model.selectTab(AppTab.ACCOUNT) }
        compose.onNodeWithTag("account_back").assertExists()

        compose.mainClock.autoAdvance = false
        try {
            compose.runOnIdle { model.selectTab(AppTab.ACCOUNT_SETTINGS) }
            compose.mainClock.advanceTimeBy(96)
            compose.onNodeWithTag("account_screen").assertExists()
            compose.onNodeWithTag("account_settings_screen").assertExists()
            compose.onAllNodes(hasTestTag("account_back") or hasTestTag("coui_back")).assertCountEquals(1)
            compose.onNodeWithTag("coui_back").assertExists()
        } finally {
            compose.mainClock.autoAdvance = true
        }
    }

    private fun openLibraryHistory() {
        compose.onNode(hasText("历史") and hasAnyAncestor(hasTestTag("library_tabs"))).performClick()
    }

    @Test fun accountSectionsUseOnePageAndReturnToMine() {
        lateinit var model: HongguoViewModel
        lateinit var account: AccountViewModel
        compose.runOnIdle {
            val provider = ViewModelProvider(compose.activity)
            model = provider[HongguoViewModel::class.java]
            account = provider[AccountViewModel::class.java]
        }
        compose.onNodeWithTag("nav_mine").performClick()
        compose.runOnIdle { model.openAccountSection(AccountSection.RESERVATIONS) }
        compose.onNodeWithTag("account_screen").assertExists()
        compose.onNodeWithTag("cloud_library").assertDoesNotExist()
        compose.onNodeWithTag("nav_favorites").assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(AppTab.ACCOUNT, model.state.value.tab)
            assertEquals(AccountSection.RESERVATIONS, account.state.value.selectedSection)
        }
        pressBack()
        compose.onNodeWithTag("my_screen").assertExists()
        compose.onNodeWithTag("my_account_card").performScrollTo().performClick()
        compose.onNodeWithTag("account_screen").assertExists()
        compose.runOnIdle { assertEquals(AccountSection.FAVORITES, account.state.value.selectedSection) }
        compose.onNodeWithTag("account_back").performScrollTo().performClick()
        compose.onNodeWithTag("my_screen").assertExists()
    }

    @Test fun librarySupportsHorizontalSwipeAndCustomTabOrder() {
        val model = compose.runOnIdle { ViewModelProvider(compose.activity)[HongguoViewModel::class.java] }
        val originalOrder = model.state.value.libraryTabOrder
        try {
            compose.runOnIdle { model.setLibraryTabOrder(LibraryTabOrder.FAVORITES_FIRST) }
            compose.onNodeWithTag("nav_favorites").performClick()
            compose.onNodeWithTag("favorites_list").assertExists()

            // Swipe left moves from 收藏 to 历史; swipe right returns to 收藏.
            compose.onNodeWithTag("library_pager").performTouchInput { swipeLeft() }
            compose.onNodeWithTag("history_list").assertExists()
            compose.runOnIdle { assertEquals(AppTab.HISTORY, model.state.value.tab) }

            compose.onNodeWithTag("library_pager").performTouchInput { swipeRight() }
            compose.onNodeWithTag("favorites_list").assertExists()
            compose.runOnIdle { assertEquals(AppTab.FAVORITES, model.state.value.tab) }

            // Reorder tabs to put 历史 first via the top-right entry.
            compose.onNodeWithTag("library_tab_order").performClick()
            compose.onNodeWithTag("library_order_history_first").performClick()
            compose.runOnIdle {
                assertEquals(LibraryTabOrder.HISTORY_FIRST, model.state.value.libraryTabOrder)
                assertEquals(AppTab.FAVORITES, model.state.value.tab)
            }
            compose.onNodeWithTag("favorites_list").assertExists()

            // Re-entering 片单 now defaults to 历史, and swiping left moves to 收藏.
            compose.onNodeWithTag("nav_mine").performClick()
            compose.onNodeWithTag("nav_favorites").performClick()
            compose.onNodeWithTag("history_list").assertExists()
            compose.runOnIdle { assertEquals(AppTab.HISTORY, model.state.value.tab) }

            compose.onNodeWithTag("library_pager").performTouchInput { swipeLeft() }
            compose.onNodeWithTag("favorites_list").assertExists()
            compose.runOnIdle { assertEquals(AppTab.FAVORITES, model.state.value.tab) }
        } finally {
            compose.runOnIdle { model.setLibraryTabOrder(originalOrder) }
        }
    }
}
