package com.hongguo.android

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupLoginFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test fun signedOutStartCanBeSkippedAndDoesNotPromptAgain() = withStartupLoginPreference(null) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        (context.applicationContext as HongguoApplication).accountRepository.logout()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNodeWithTag("startup_login_skip").assertExists()
            compose.onNodeWithTag("nav_home").assertDoesNotExist()
            compose.onNodeWithTag("startup_login_skip").performClick()
            compose.onNodeWithTag("nav_home").assertExists()
            scenario.recreate()
            compose.onNodeWithTag("startup_login_skip").assertDoesNotExist()
            compose.onNodeWithTag("nav_home").assertExists()
        }
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNodeWithTag("startup_login_skip").assertDoesNotExist()
            compose.onNodeWithTag("nav_home").assertExists()
        }
    }
}
