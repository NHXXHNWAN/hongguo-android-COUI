package com.hongguo.android

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UpdatePageMotionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun shortUpdatePageFollowsDragThenSettlesWhileToolbarStaysFixed() {
        val activity = compose.activity
        val model = UpdateViewModel(
            activity.application,
            activity.getSharedPreferences("update_motion_fixture", 0).apply {
                edit().putBoolean("automatic_checks", false).apply()
            },
            checkManifest = { _, _ -> error("This test uses a short, offline update page") },
        )
        compose.setContent {
            HongguoTheme(applyToWindow = false) {
                AppOverlayHost { UpdatePage(UpdateUiState(), model, activity) }
            }
        }
        val hero = compose.onNodeWithTag("update_hero", useUnmergedTree = true)
        val toolbar = compose.onNodeWithTag("update_more")
        val rest = hero.getUnclippedBoundsInRoot().top
        val header = toolbar.getUnclippedBoundsInRoot().top
        hero.performTouchInput {
            down(center)
            repeat(6) { moveBy(Offset(0f, 12.dp.toPx())) }
        }
        assertTrue(hero.getUnclippedBoundsInRoot().top > rest + 6.dp)
        assertTrue(toolbar.getUnclippedBoundsInRoot().top == header)
        hero.performTouchInput { up() }
        compose.waitUntil(5_000) { hero.getUnclippedBoundsInRoot().top <= rest + 1.dp }
        assertTrue(hero.getUnclippedBoundsInRoot().top >= rest - 1.dp)
    }
}
