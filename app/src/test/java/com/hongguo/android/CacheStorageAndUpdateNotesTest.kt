package com.hongguo.android

import com.hongguo.account.AccountSessionStatus
import com.hongguo.account.AccountState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class CacheStorageAndUpdateNotesTest {
    @Test
    fun directorySizeAndDeleteChildrenOnlyClearContents() {
        val root = Files.createTempDirectory("hg-cache-test").toFile()
        try {
            val nested = File(root, "stream-cache").apply { mkdirs() }
            File(root, "a.bin").writeBytes(ByteArray(1200))
            File(nested, "b.mp4").writeBytes(ByteArray(3400))

            assertEquals(4600L, CacheStorage.directorySize(root))
            CacheStorage.deleteChildren(root)
            assertTrue("Cache root directory stays in place", root.isDirectory)
            assertEquals(0L, CacheStorage.directorySize(root))
            assertTrue(root.listFiles().orEmpty().isEmpty())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun formatBytesProducesReadableLabels() {
        assertEquals("0 B", CacheStorage.formatBytes(0))
        assertEquals("512 B", CacheStorage.formatBytes(512))
        assertEquals("2 KB", CacheStorage.formatBytes(2048))
        assertEquals("1.5 MB", CacheStorage.formatBytes((1.5 * 1024 * 1024).toLong()))
        assertEquals("1.25 GB", CacheStorage.formatBytes((1.25 * 1024 * 1024 * 1024).toLong()))
    }

    @Test
    fun parseUpdateNotesSplitsMarkdownSectionsAndPlainFallback() {
        val grouped = parseUpdateNotes(
            """
            ### 新增
            - 支持存储设置缓存清理
            - 优化「我的」页面布局

            ### 修复
            * 修复线路切换问题
            """.trimIndent(),
        )
        assertEquals(2, grouped.size)
        assertEquals("新增", grouped[0].title)
        assertEquals(
            listOf(
                ReleaseNoteBlock.Bullet(listOf(ReleaseNoteSpan("支持存储设置缓存清理"))),
                ReleaseNoteBlock.Bullet(listOf(ReleaseNoteSpan("优化「我的」页面布局"))),
            ),
            grouped[0].blocks,
        )
        assertEquals("修复", grouped[1].title)
        assertEquals(
            listOf(ReleaseNoteBlock.Bullet(listOf(ReleaseNoteSpan("修复线路切换问题")))),
            grouped[1].blocks,
        )

        val plain = parseUpdateNotes("第一条说明\n第二条说明")
        assertEquals(1, plain.size)
        assertEquals(null, plain[0].title)
        assertEquals(
            listOf(
                ReleaseNoteBlock.Paragraph(listOf(ReleaseNoteSpan("第一条说明"))),
                ReleaseNoteBlock.Paragraph(listOf(ReleaseNoteSpan("第二条说明"))),
            ),
            plain[0].blocks,
        )
    }

    @Test
    fun parseUpdateNotesParsesRealReleaseMarkdownWithoutLiteralRule() {
        // Structurally byte-faithful to the v0.8.8-COUI manifest notes
        // (docs/releases/v0.8.8-COUI.md), condensed to one bullet per section:
        // an H1 document title, ## sections, bullets, a **bold** run, and the
        // trailing --- rule + sign-off paragraph.
        val parsed = parseUpdateNotes(
            """
            # 红果独立版 COUI 更新日志

            ## 新增
            - 「关于软件」与「软件更新」合并为一页。

            ## 修复
            - 修复**状态胶囊**双层边框的问题。

            ## 优化
            - 全 App 顶栏按钮统一为 COUI 库默认尺寸。

            ---

            适用于 Android 13 及以上。
            """.trimIndent(),
        )
        assertEquals(listOf("新增", "修复", "优化"), parsed.map { it.title })
        val fixBullet = parsed[1].blocks.single() as ReleaseNoteBlock.Bullet
        assertEquals(
            listOf(ReleaseNoteSpan("修复"), ReleaseNoteSpan("状态胶囊", bold = true), ReleaseNoteSpan("双层边框的问题。")),
            fixBullet.spans,
        )
        val lastBlocks = parsed[2].blocks
        assertEquals(3, lastBlocks.size)
        assertEquals(ReleaseNoteBlock.Divider, lastBlocks[1])
        assertTrue(lastBlocks[2] is ReleaseNoteBlock.Paragraph)
        val allText = parsed.flatMap { it.blocks }.flatMap { block ->
            when (block) {
                is ReleaseNoteBlock.Paragraph -> block.spans
                is ReleaseNoteBlock.Bullet -> block.spans
                ReleaseNoteBlock.Divider -> emptyList()
            }
        }.joinToString("") { it.text }
        assertTrue("The --- rule must never survive as text", "---" !in allText && "——" !in allText)
    }

    @Test
    fun parseNoteSpansHandlesBoldAndUnmatchedMarkers() {
        assertEquals(listOf(ReleaseNoteSpan("abc")), parseNoteSpans("abc"))
        assertEquals(
            listOf(ReleaseNoteSpan("a "), ReleaseNoteSpan("b", bold = true), ReleaseNoteSpan(" c")),
            parseNoteSpans("a **b** c"),
        )
        assertEquals(
            listOf(ReleaseNoteSpan("a "), ReleaseNoteSpan("**b")),
            parseNoteSpans("a **b"),
        )
    }

    @Test
    fun accountSettingsStatusPillAndSyncTimestampReflectAccountState() {
        assertEquals("未登录", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.SIGNED_OUT)))
        assertEquals("需清理", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.SIGNED_OUT, localClearFailed = true)))
        assertEquals("确认中", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.RESTORING)))
        assertEquals("待连接", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.WEBSITE_ONLY)))
        assertEquals("待验证", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.NEEDS_VERIFICATION)))
        assertEquals("已登录", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.LOGGED_IN, syncEnabled = false)))
        assertEquals("同步已开", accountSettingsStatusPill(AccountState(sessionStatus = AccountSessionStatus.LOGGED_IN, syncEnabled = true)))

        assertEquals("", formatAccountSyncTime(0L))
        assertTrue(formatAccountSyncTime(1_700_000_000_000L).matches(Regex("\\d{2}-\\d{2} \\d{2}:\\d{2}")))
    }

    @Test
    fun playbackSpeedsIncludeTwoPointFiveAndThreeXWithCleanLabels() {
        assertEquals(listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f, 2.5f, 3f), PlaybackSpeeds)
        assertEquals("2.5×", playbackSpeedLabel(2.5f))
        assertEquals("3×", playbackSpeedLabel(3f))
    }

    @Test
    fun playbackQualitiesDefaultToAutoAndReportFallbackCleanly() {
        assertEquals(listOf("", "480p", "720p", "1080p"), PlaybackQualities)
        assertEquals("自动", playbackQualityLabel(""))
        assertEquals("720p", playbackQualityLabel("720p"))
        assertNull(qualityFallbackNotice("", "540p"))
        assertNull(qualityFallbackNotice("720p", "720p"))
        assertNull(qualityFallbackNotice("720p", "716p"))
        assertEquals("本集无 720p，已自动切换为 540p", qualityFallbackNotice("720p", "540p"))
        assertEquals("本集无 1080p，已自动切换为 网页 360P", qualityFallbackNotice("1080p", "网页 360P"))
    }
}
