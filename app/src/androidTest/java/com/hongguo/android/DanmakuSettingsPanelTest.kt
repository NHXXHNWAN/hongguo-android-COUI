// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hongguo.android.danmaku.DanmakuSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DanmakuSettingsPanelTest {
    @get:Rule val compose = createComposeRule()

    /** 一段分段按钮（COUI SegmentButton 的段是 Role.Tab），在某一设置行内按文字找。 */
    private fun segment(row: String, label: String) = compose.onNode(
        SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab) and
            (hasText(label) or hasAnyDescendant(hasText(label))) and
            hasAnyAncestor(hasTestTag("player_danmaku_choice_$row")),
    )

    @Test fun choicesAreCouiSegmentsAndCanBeSelected() {
        var settings by mutableStateOf(DanmakuSettings(enabled = true))
        compose.setContent {
            Box(Modifier.width(420.dp).height(600.dp)) {
                DanmakuSettingsPanel(settings, onChange = { settings = it })
            }
        }
        val first = segment("屏幕占比", "1/6").getUnclippedBoundsInRoot()
        val last = segment("屏幕占比", "全屏").getUnclippedBoundsInRoot()
        assertEquals("All coverage segments share one row", first.top.value, last.top.value, 1f)
        assertTrue("Each segment keeps COUI's minimum width", first.width >= 51.dp)
        segment("屏幕占比", "全屏").performScrollTo().performTouchInput { click() }
        compose.runOnIdle { assertEquals(4, settings.coverage) }
        segment("屏幕占比", "全屏").assertIsSelected()
    }

    @Test fun largeTextInANarrowPanelFallsBackToADropdownInsteadOfSqueezing() {
        var settings by mutableStateOf(DanmakuSettings(enabled = true))
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                Box(Modifier.width(240.dp).height(300.dp)) {
                    DanmakuSettingsPanel(settings, onChange = { settings = it })
                }
            }
        }
        // 52dp x 2 (字体缩放) x 5 段放不进 240dp：不画被挤压的分段，改为 COUI 下拉选择行。
        segment("屏幕占比", "全屏").assertDoesNotExist()
        compose.onNodeWithTag("player_danmaku_choice_屏幕占比").performScrollTo()
        compose.onNode(hasText("屏幕占比") and hasAnyAncestor(hasTestTag("player_danmaku_choice_屏幕占比")),
            useUnmergedTree = true).assertExists()
    }
}
