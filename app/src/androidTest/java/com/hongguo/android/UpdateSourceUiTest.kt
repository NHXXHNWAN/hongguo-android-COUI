package com.hongguo.android

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

/** Live public-manifest requests only: no APK downloads, installer launches, or permission changes. */
@RunWith(AndroidJUnit4::class)
class UpdateSourceUiTest {
    private val compose = createAndroidComposeRule<MainActivity>()
    private lateinit var preferences: SharedPreferences

    // Snapshot before Activity creation, so its normal startup check cannot change the baseline.
    private val preferenceGuard = object : TestRule {
        override fun apply(base: Statement, description: Description): Statement = object : Statement() {
            override fun evaluate() {
                val context = InstrumentationRegistry.getInstrumentation().targetContext
                preferences = context.getSharedPreferences("app_updates", Context.MODE_PRIVATE)
                val hadSource = preferences.contains("source")
                val originalSource = preferences.getString("source", null)
                val hadAttempt = preferences.contains("last_attempt")
                val originalAttempt = preferences.getLong("last_attempt", 0)
                val hadAutomatic = preferences.contains("automatic_checks")
                val originalAutomatic = preferences.getBoolean("automatic_checks", true)
                try {
                    assertTrue(preferences.edit().putString("source", UpdateSource.AUTO.name)
                        .putBoolean("automatic_checks", false).commit())
                    base.evaluate()
                } finally {
                    val restore = preferences.edit()
                    if (hadSource) restore.putString("source", originalSource) else restore.remove("source")
                    if (hadAttempt) restore.putLong("last_attempt", originalAttempt) else restore.remove("last_attempt")
                    if (hadAutomatic) restore.putBoolean("automatic_checks", originalAutomatic) else restore.remove("automatic_checks")
                    assertTrue("Restore update preferences after Activity/model teardown", restore.commit())
                }
            }
        }
    }

    @get:Rule val rules: TestRule = RuleChain.outerRule(preferenceGuard).around(startupLoginCompletedRule()).around(compose)

    @Test fun proxySelectionPersistsAndExistingPublicManifestRoutesWork() {
        lateinit var model: UpdateViewModel
        compose.runOnIdle { model = ViewModelProvider(compose.activity)[UpdateViewModel::class.java] }
        try {
            compose.onNodeWithTag("nav_mine").performClick()
            // The merged page's single entry is 关于软件 (round 5); it opens the
            // same merged page the old update_check entry opened.
            compose.onNodeWithTag("my_about").performScrollTo().performClick()
            compose.onNodeWithTag("update_page").assertExists()
            // 关于软件 is merged into this page now, so its about_screen section is part
            // of the update page by design; the old "about page is not showing" check is
            // gone with the standalone page.

            selectAndVerify(model, UpdateSource.PROXY_PRIMARY, checkLiveManifest = true)
            selectAndVerify(model, UpdateSource.PROXY_BACKUP, checkLiveManifest = true)
            // Check both choices in the UI and a fresh model without waiting for another live request.
            selectAndVerify(model, UpdateSource.PROXY_MONLOR, checkLiveManifest = false)
            selectAndVerify(model, UpdateSource.AUTO, checkLiveManifest = false)
        } finally {
            compose.runOnIdle { model.dismiss() }
        }
    }

    private fun selectAndVerify(model: UpdateViewModel, source: UpdateSource, checkLiveManifest: Boolean) {
        val row = compose.menuRow(source.label)
        openRoutes()
        row.touchClick()
        openRoutes()
        row.assertIsSelected()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        assertEquals(source, model.state.value.source)
        // commit waits for preceding apply writes, so this also exercises durable preference writes.
        assertTrue(preferences.edit().commit())
        assertEquals(source.name, preferences.getString("source", null))

        if (checkLiveManifest) {
            compose.waitUntil(30_000) {
                val state = model.state.value
                !state.checking && state.activeSource == source
            }
            val checked = model.state.value
            assertNull("${source.label} must return a valid public update manifest", checked.error)
            assertEquals(source, checked.activeSource)
            assertFalse(checked.checking)
            assertFalse(checked.downloading)
            assertNull(checked.downloadedFile)
            // update may be null when the installed test build is newer than the public release.
        }

        val restoredStore = ViewModelStore()
        try {
            compose.runOnIdle {
                val application = compose.activity.application as Application
                val restored = ViewModelProvider(restoredStore,
                    ViewModelProvider.AndroidViewModelFactory(application))[UpdateViewModel::class.java]
                assertNotSame(model, restored)
                assertEquals(source, restored.state.value.source)
                restored.dismiss()
            }
        } finally {
            compose.runOnIdle { restoredStore.clear() }
        }
        if (!checkLiveManifest) {
            compose.onNodeWithTag("coui_back").performClick()
            compose.onNodeWithTag("update_page").assertDoesNotExist()
            compose.onNodeWithTag("my_screen").assertExists()
        }
    }

    private fun openRoutes() {
        compose.onNodeWithTag("update_more").performClick()
        compose.menuRow(compose.activity.getString(R.string.update_routes)).touchClick()
    }
}

@RunWith(AndroidJUnit4::class)
class UpdateSourcePickerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun updateMenuReturnsToTheErrorPageWhenDismissed() {
        val activity = compose.activity
        val model = compose.runOnIdle { ViewModelProvider(activity)[UpdateViewModel::class.java] }
        compose.setContent {
            HongguoTheme(applyToWindow = false) {
                UpdatePage(UpdateUiState(visible = true, error = "测试更新失败"), model, activity)
            }
        }

        val selectedSource = compose.menuRow(UpdateSource.AUTO.label)
        selectedSource.assertDoesNotExist()
        compose.onNodeWithTag("update_more").performClick()
        compose.menuRow(compose.activity.getString(R.string.update_routes)).touchClick()
        selectedSource.assertIsSelected()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        selectedSource.assertDoesNotExist()
        compose.onNodeWithTag("update_page").assertExists()
        compose.onNodeWithTag("update_retry").assertExists()
    }

    /**
     * Round-11 regression: both text rows of the ⋮ menu must answer a real
     * touch. 更新线路 swaps the popup to the source list; 检查更新 dismisses
     * the menu (it closes itself before the check starts). While every
     * DropdownImpl was wrapped in a test-tag Box, ListPopupColumn registered
     * the rows as neutral bands and both touches were silently swallowed —
     * the menu simply stayed open, which is what these assertions catch.
     */
    @Test fun updateMenuRowsAnswerTouch() {
        val activity = compose.activity
        val model = compose.runOnIdle { ViewModelProvider(activity)[UpdateViewModel::class.java] }
        compose.setContent {
            HongguoTheme(applyToWindow = false) {
                UpdatePage(UpdateUiState(visible = true, error = "测试更新失败"), model, activity)
            }
        }

        compose.onNodeWithTag("update_more").performClick()
        compose.menuRow(compose.activity.getString(R.string.update_routes)).touchClick()
        compose.menuRow(UpdateSource.AUTO.label).assertIsSelected()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }

        compose.onNodeWithTag("update_more").performClick()
        val checkRow = compose.menuRow(compose.activity.getString(R.string.update_check))
        checkRow.assertExists()
        checkRow.touchClick()
        checkRow.assertDoesNotExist()
    }
}

/**
 * Finds a COUI popup menu row by its label. DropdownImpl rows merge their
 * content into a single semantics node carrying the label text and the
 * RadioButton role; they accept no test tag, and wrapping one to hang a tag
 * on it breaks the row — ListPopupColumn registers only its direct children
 * as selectable rows (see UpdateMenu in UpdatePage.kt).
 */
internal fun SemanticsNodeInteractionsProvider.menuRow(text: String): SemanticsNodeInteraction =
    onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton) and hasText(text))

/**
 * Clicks through the real pointer pipeline. performClick would take the
 * semantics onClick shortcut, which kept working even while physical taps
 * on these rows were dead (round 11) — touch input is the honest path.
 */
internal fun SemanticsNodeInteraction.touchClick() {
    performTouchInput { click() }
}
