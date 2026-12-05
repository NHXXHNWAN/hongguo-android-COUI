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
import androidx.compose.ui.test.assertIsSelected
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

    @Test fun largeTextChoicesWrapInANarrowPanelAndCanStillBeSelected() {
        var settings by mutableStateOf(DanmakuSettings(enabled = true))
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                Box(Modifier.width(240.dp).height(300.dp)) {
                    DanmakuSettingsPanel(settings, onChange = { settings = it })
                }
            }
        }

        val first = compose.onNodeWithTag("player_danmaku_choice_屏幕占比_0").getUnclippedBoundsInRoot()
        val second = compose.onNodeWithTag("player_danmaku_choice_屏幕占比_1").getUnclippedBoundsInRoot()
        val third = compose.onNodeWithTag("player_danmaku_choice_屏幕占比_2").getUnclippedBoundsInRoot()
        assertEquals("The first two choices share a row", first.top.value, second.top.value, 1f)
        assertTrue("Choices wrap when growing the text leaves too little room", third.top >= first.bottom)
        assertTrue("Each choice has a usable tap area", first.height >= 47.dp && first.width >= 47.dp)

        compose.onNodeWithTag("player_danmaku_choice_屏幕占比_4")
            .performScrollTo().performTouchInput { click() }.assertIsSelected()
        compose.runOnIdle { assertEquals(4, settings.coverage) }
    }
}
