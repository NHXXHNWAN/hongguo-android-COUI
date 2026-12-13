package com.hongguo.android

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CompletableDeferred
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Exercises the phone update page and the install lifecycle while the page is closed. */
@RunWith(AndroidJUnit4::class)
class BackgroundUpdateUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val stores = mutableListOf<ViewModelStore>()
    private val tempFiles = mutableListOf<File>()

    @After fun cleanup() {
        compose.runOnIdle { stores.forEach { it.clear() } }
        tempFiles.forEach { it.delete() }
    }

    @Test fun backgroundDownloadClosesPageAndCompletionReopensInstallPermission() {
        val downloadGate = CompletableDeferred<File>()
        val update = AppUpdate(
            versionCode = 999L,
            versionName = "9.9.9",
            apkUrl = "https://github.com/OOIUa/hongguo-android/releases/download/v9.9.9/app.apk",
            sha256 = "c".repeat(64),
            sizeBytes = 1024 * 1024,
            minSdk = 26,
            notes = "### 新增\n- 支持后台静默下载，下载完毕后自动安装",
        )
        val app = compose.activity.applicationContext as Application
        val prefs = app.getSharedPreferences("bg_update_ui_test", Context.MODE_PRIVATE).apply { edit().clear().commit() }
        val store = ViewModelStore().also(stores::add)
        val model = ViewModelProvider(
            store,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = UpdateViewModel(
                    application = app,
                    preferences = prefs,
                    checkManifest = { _, _ -> update },
                    installedVersionCode = 1L,
                    deviceSdk = 36,
                    downloadApk = { _, _, onSource, onProgress ->
                        onSource(UpdateSource.PROXY_PRIMARY)
                        onProgress(512 * 1024, 1024 * 1024)
                        downloadGate.await()
                    },
                    canInstallPackages = { false },
                    createInstallerIntent = { Intent(Intent.ACTION_VIEW) },
                    createPermissionIntent = { Intent(Intent.ACTION_VIEW) },
                ) as T
            },
        )[UpdateViewModel::class.java]

        compose.setContent {
            HongguoTheme(applyToWindow = false) {
                val state by model.state.collectAsState()
                AppOverlayHost {
                    UpdateInstallLifecycle(state, model, compose.activity)
                    if (state.visible) UpdatePage(state, model, compose.activity)
                }
            }
        }

        // An available update found at startup still opens the update UI.
        compose.waitUntil(5_000) { model.state.value.visible && model.state.value.update != null }
        compose.onNodeWithTag("update_page").assertIsDisplayed()
        compose.onNodeWithTag("update_version").assertIsDisplayed()
        compose.onNodeWithTag("update_notes").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("update_download").assertIsDisplayed()
        compose.onNodeWithTag("update_more").performClick()
        // The menu's 后台下载 row is a DropdownImpl: no test tag (see menuRow),
        // and it is clicked with real touch input like a finger would.
        val backgroundRow = compose.menuRow(compose.activity.getString(R.string.update_background))
        backgroundRow.assertIsDisplayed()

        // Silent download leaves the page immediately while the transfer keeps running.
        backgroundRow.touchClick()
        compose.waitUntil(5_000) { !model.state.value.visible && model.state.value.downloading }
        assertTrue(model.state.value.backgroundDownloading)
        compose.onNodeWithTag("update_page").assertDoesNotExist()

        // Reopening shows the existing transfer. System Back sends it to the background again.
        compose.waitUntil(5_000) { model.state.value.downloadProgress == 0.5f }
        compose.runOnIdle { model.checkForUpdates() }
        compose.onNodeWithTag("update_page").assertIsDisplayed()
        compose.onNodeWithTag("update_background").assertIsDisplayed()
        compose.onNodeWithTag("update_progress").assertIsDisplayed()
        compose.onNodeWithText("下载中 50% · 512 KB / 1.0 MB").assertIsDisplayed()
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        compose.waitUntil(5_000) { !model.state.value.visible && model.state.value.downloading }

        compose.onNodeWithTag("update_page").assertDoesNotExist()

        // Complete download while hidden (permission denied in fixture): auto-handoff reopens permission prompt.
        val fakeApk = File.createTempFile("hg-ui-test-", ".apk", app.cacheDir).also {
            it.writeBytes(byteArrayOf(0x50, 0x4b, 0x03, 0x04))
            tempFiles += it
        }
        downloadGate.complete(fakeApk)
        compose.waitUntil(5_000) {
            !model.state.value.downloading &&
                !model.state.value.pendingAutoInstall &&
                model.state.value.visible &&
                model.state.value.installPermissionRequired
        }
        assertFalse(model.state.value.backgroundDownloading)
        compose.onNodeWithTag("update_page").assertIsDisplayed()
        compose.onNodeWithTag("update_permission").assertIsDisplayed()
    }
}
