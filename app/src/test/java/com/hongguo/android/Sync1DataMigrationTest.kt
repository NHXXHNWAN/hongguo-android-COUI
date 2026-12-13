package com.hongguo.android

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 上游同步（sync1）覆盖安装检查：新代码必须能读出旧预览版（fork b853be8，0.8.8-COUI-perf2）写下的本机片单。
 *
 * 下面的 JSON 按 fork b853be8 的 LibraryCodec.encode 逐字段写出（version=1；card 的 id/title/cover/
 * episode_count/summary；episode_id/episode_index/position_ms/updated_at；completed 只在为 true 时写；
 * 根上可选 history_hidden_through / history_cleared_through），包括 ID 用字符串保存的超长数字。
 */
class Sync1DataMigrationTest {
    private val forkSnapshotJson = """
        {"version":1,
         "favorites":[
           {"card":{"id":"7300000000000000001","title":"红果 \"故事\" 🍊","cover":"https://example.invalid/a.jpg","episode_count":80,"summary":"简介 A"},
            "episode_id":"7300000000000000101","episode_index":3,"position_ms":45210,"updated_at":1765500000000}
         ],
         "history":[
           {"card":{"id":"7300000000000000002","title":"第二部","cover":"https://example.invalid/b.jpg","episode_count":60,"summary":""},
            "episode_id":"90071992547409939999999999","episode_index":60,"position_ms":0,"updated_at":1765600000000,"completed":true},
           {"card":{"id":"7300000000000000001","title":"红果 \"故事\" 🍊","cover":"https://example.invalid/a.jpg","episode_count":80,"summary":"简介 A"},
            "episode_id":"7300000000000000101","episode_index":3,"position_ms":45210,"updated_at":1765500000000}
         ],
         "history_hidden_through":{"7300000000000000003":1765400000000},
         "history_cleared_through":1765000000000}
    """.trimIndent()

    @Test fun forkLibrarySnapshotDecodesStrictlyWithNoLoss() {
        val snapshot = LibraryCodec.decodeChecked(forkSnapshotJson)
        assertNull(snapshot.storageError)
        assertEquals(1, snapshot.favorites.size)
        assertEquals(2, snapshot.history.size)
        val favorite = snapshot.favorites.single()
        assertEquals("7300000000000000001", favorite.card.id)
        assertEquals("红果 \"故事\" 🍊", favorite.card.title)
        assertEquals(80, favorite.card.episodeCount)
        assertEquals("7300000000000000101", favorite.episodeId)
        assertEquals(3, favorite.episodeIndex)
        assertEquals(45210L, favorite.positionMs)
        // 最新的在前；完结标记与超长字符串 ID 原样保留。
        val newest = snapshot.history.first()
        assertEquals("7300000000000000002", newest.card.id)
        assertEquals("90071992547409939999999999", newest.episodeId)
        assertTrue(newest.completed)
        assertTrue(newest.seriesCompleted)
        assertEquals(mapOf("7300000000000000003" to 1765400000000L), snapshot.historyHiddenThrough)
        assertEquals(1765000000000L, snapshot.historyClearedThrough)
    }

    @Test fun forkSnapshotSurvivesNewEncoderRoundTrip() {
        val snapshot = LibraryCodec.decodeChecked(forkSnapshotJson)
        assertEquals(snapshot, LibraryCodec.decodeChecked(LibraryCodec.encode(snapshot)))
    }

    @Test fun forkStoreDataIsReadThroughLibraryStoreUnchanged() {
        // fork 与上游的 LibraryStore 用同一个 SharedPreferences 文件与键（SNAPSHOT_KEY），这里直接喂旧数据。
        val prefs = MemoryPreferences(mapOf(LibraryStore.SNAPSHOT_KEY to forkSnapshotJson))
        val loaded = LibraryStore(prefs).state.value
        assertNull(loaded.storageError)
        val expected = LibraryCodec.decodeChecked(forkSnapshotJson)
        assertEquals(expected.favorites, loaded.favorites)
        assertEquals(expected.history, loaded.history)
        // 只读不写：旧数据原样保留在磁盘上。
        assertEquals(forkSnapshotJson, prefs.getString(LibraryStore.SNAPSHOT_KEY, null))
    }

    @Test fun progressUpdateWithoutChangeKeepsTheSameSnapshotInstance() {
        // 上游 e8a7dd2：进度未变时直接返回当前快照，不改动任何字段。
        val snapshot = LibraryCodec.decodeChecked(forkSnapshotJson)
        val favorite = snapshot.favorites.single()
        val same = LibraryCodec.updatePosition(snapshot, favorite.card, favorite.episodeId, favorite.episodeIndex,
            favorite.positionMs)
        assertEquals(snapshot, same)
    }

    private class MemoryPreferences(initial: Map<String, String>) : SharedPreferences {
        private val values = initial.toMutableMap<String, String?>()
        override fun getString(key: String?, defValue: String?) = values[key] ?: defValue
        override fun getAll(): MutableMap<String, *> = values.toMutableMap()
        override fun contains(key: String?) = values[key] != null
        override fun getStringSet(key: String?, defValues: MutableSet<String>?) = defValues
        override fun getInt(key: String?, defValue: Int) = defValue
        override fun getLong(key: String?, defValue: Long) = defValue
        override fun getFloat(key: String?, defValue: Float) = defValue
        override fun getBoolean(key: String?, defValue: Boolean) = defValue
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) { }
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) { }
        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, String?>()
            override fun putString(key: String?, value: String?) = apply { pending[requireNotNull(key)] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = this
            override fun putInt(key: String?, value: Int) = this
            override fun putLong(key: String?, value: Long) = this
            override fun putFloat(key: String?, value: Float) = this
            override fun putBoolean(key: String?, value: Boolean) = this
            override fun remove(key: String?) = putString(key, null)
            override fun clear() = this
            override fun commit(): Boolean { values.putAll(pending); return true }
            override fun apply() { commit() }
        }
    }
}
