package com.hongguo.android

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.WeakHashMap

/** Guest and account histories have separate snapshots. Each snapshot has one observable state across store instances. */
class LibraryStore internal constructor(
    private val preferences: SharedPreferences,
    private val snapshotKey: String = SNAPSHOT_KEY,
    loadImmediately: Boolean = true,
) {
    constructor(context: Context) : this(context, loadImmediately = true)
    internal constructor(context: Context, loadImmediately: Boolean) : this(
        context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE),
        loadImmediately = loadImmediately,
    )
    private val mutableState: MutableStateFlow<LibrarySnapshot>
    val state: StateFlow<LibrarySnapshot>
    private val accountStores = mutableMapOf<String, LibraryStore>()
    @Volatile private var loaded = false

    init {
        synchronized(LOCK) {
            mutableState = STATES.getOrPut(preferences) { mutableMapOf() }
                .getOrPut(snapshotKey) { MutableStateFlow(LibrarySnapshot()) }
        }
        state = mutableState.asStateFlow()
        if (loadImmediately) reload()
    }

    fun reload() = synchronized(LOCK) {
        // A deferred write still outstanding means memory is ahead of disk; reading disk now
        // would roll the shared state back to a stale snapshot. The writer converges disk to
        // the in-memory state on its own, so there is nothing to reload.
        if (writeOutstandingLocked()) return@synchronized
        reloadLocked()
    }

    private fun reloadLocked() {
        try { mutableState.value = LibraryCodec.decodeChecked(preferences.getString(snapshotKey, null)) }
        catch (_: Exception) {
            mutableState.value = mutableState.value.copy(storageError = "本机片单读取失败，原数据已保留，已暂停写入。请稍后重试读取。")
        } finally {
            loaded = true
        }
    }

    /** Called on the device store with a stable profile ID, independently of the session's upload generation. */
    fun forHistoryOwner(ownerId: String?): LibraryStore {
        if (ownerId == null) return this
        return synchronized(LOCK) {
            accountStores.getOrPut(ownerId) { LibraryStore(preferences, "account_history_$ownerId") }
        }
    }

    fun toggleFavorite(card: DramaCard) = change { LibraryCodec.toggleFavorite(it, card, System.currentTimeMillis()) }
    fun removeFavorite(id: String) = change { snapshot ->
        snapshot.copy(favorites = snapshot.favorites.filterNot { it.card.id == id })
    }

    /** Call only after a real rendered first frame, never after selecting/preparing an episode. */
    fun recordPlayback(card: DramaCard, episodeId: String, episodeIndex: Int, positionMs: Long) =
        change { LibraryCodec.recordPlayback(it, card, episodeId, episodeIndex, positionMs, System.currentTimeMillis()) }

    /**
     * Updates only matching existing episodes; does not resurrect a deleted history entry.
     * Defaults to a synchronous save (the pre-perf behavior), so a caller that does not opt in —
     * tests included — never leaves a write queued behind its own cleanup.
     * Periodic saves (the player's 2 s tick) pass [immediatePersist] = false so the full-snapshot
     * encode runs on the IO writer instead of the calling (main) thread; the in-memory state
     * still updates synchronously. Key moments — a completion, or the caller passing
     * [immediatePersist] = true (pause / episode switch / release) — keep the old synchronous
     * encode + apply, so their on-disk timing is unchanged.
     */
    fun updatePosition(card: DramaCard, episodeId: String, episodeIndex: Int, positionMs: Long, completed: Boolean = false,
                       immediatePersist: Boolean = true) =
        change({ LibraryCodec.updatePosition(it, card, episodeId, episodeIndex, positionMs, System.currentTimeMillis(), completed) },
            immediatePersist = immediatePersist || completed)

    fun deleteHistory(id: String) = change { LibraryCodec.deleteHistory(it, id) }
    fun clearHistory() = change(LibraryCodec::clearHistory)
    fun deleteHistory(entry: LibraryEntry) = change {
        if (snapshotKey == SNAPSHOT_KEY) LibraryCodec.deleteHistory(it, entry.card.id)
        else LibraryCodec.hideHistory(it, entry, System.currentTimeMillis())
    }
    fun clearHistory(visible: List<LibraryEntry>) = change {
        if (snapshotKey == SNAPSHOT_KEY) LibraryCodec.clearHistory(it)
        else LibraryCodec.hideAllHistory(it, visible, System.currentTimeMillis())
    }
    fun clearFavorites() = change(LibraryCodec::clearFavorites)
    fun refreshCard(card: DramaCard) = change { LibraryCodec.refreshCard(it, card) }

    private fun change(transform: (LibrarySnapshot) -> LibrarySnapshot) = change(transform, immediatePersist = true)

    private fun change(transform: (LibrarySnapshot) -> LibrarySnapshot, immediatePersist: Boolean) {
        synchronized(LOCK) {
            if (!loaded) reloadLocked()
            val current = mutableState.value
            if (current.storageError != null) return
            val next = transform(current)
            if (next == current) return
            if (immediatePersist) {
                // One preference value commits both lists together; apply updates its memory synchronously.
                // Encoding first keeps a (theoretical) encode failure from touching state or versions.
                val encoded = LibraryCodec.encodeNormalized(next)
                val version = bumpVersionLocked()
                // A synchronous write supersedes any deferred snapshot still queued for this key.
                pendingLocked().remove(snapshotKey)
                preferences.edit().putString(snapshotKey, encoded).apply()
                writtenLocked()[snapshotKey] = version
            } else {
                bumpVersionLocked()
                // Coalescing: only the newest queued snapshot per key is ever written; ticks
                // arriving while the writer is busy replace it instead of queueing up encodes.
                pendingLocked()[snapshotKey] = next
                ensureWriterLocked()
            }
            mutableState.value = next
        }
    }

    /** True while the newest issued snapshot for this key has not reached SharedPreferences yet. Call only under LOCK. */
    private fun writeOutstandingLocked(): Boolean =
        (VERSIONS.get(preferences)?.get(snapshotKey) ?: 0L) != (WRITTEN.get(preferences)?.get(snapshotKey) ?: 0L)

    private fun bumpVersionLocked(): Long {
        val versions = VERSIONS.getOrPut(preferences) { mutableMapOf() }
        val version = (versions[snapshotKey] ?: 0L) + 1L
        versions[snapshotKey] = version
        return version
    }

    private fun pendingLocked(): MutableMap<String, LibrarySnapshot> = PENDING.getOrPut(preferences) { mutableMapOf() }

    private fun writtenLocked(): MutableMap<String, Long> = WRITTEN.getOrPut(preferences) { mutableMapOf() }

    /** Starts the per-key IO writer if none is running. Call only under LOCK. */
    private fun ensureWriterLocked() {
        val writers = WRITERS.getOrPut(preferences) { mutableMapOf() }
        if (writers.containsKey(snapshotKey)) return
        writers[snapshotKey] = persistScope.launch { drainDeferredWrites(preferences, snapshotKey) }
    }

    companion object {
        internal const val PREFERENCES = "hongguo_library"
        internal const val SNAPSHOT_KEY = "snapshot"
        private val LOCK = Any()
        private val STATES = WeakHashMap<SharedPreferences, MutableMap<String, MutableStateFlow<LibrarySnapshot>>>()
        // Deferred-persistence bookkeeping, keyed exactly like STATES so every store instance
        // sharing a snapshot also shares one writer and one write order for it.
        private val PENDING = WeakHashMap<SharedPreferences, MutableMap<String, LibrarySnapshot>>()
        private val VERSIONS = WeakHashMap<SharedPreferences, MutableMap<String, Long>>()
        private val WRITTEN = WeakHashMap<SharedPreferences, MutableMap<String, Long>>()
        private val WRITERS = WeakHashMap<SharedPreferences, MutableMap<String, Job>>()
        private val persistScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        /**
         * Writes queued snapshots for one key, newest first-class: each pass takes the latest
         * queued snapshot, encodes it off the calling thread, and applies it only if no newer
         * change was issued meanwhile — disk content therefore never moves backwards, and a
         * synchronous write always wins over an in-flight deferred one.
         */
        private fun drainDeferredWrites(preferences: SharedPreferences, snapshotKey: String) {
            while (true) {
                val (snapshot, version) = synchronized(LOCK) {
                    val pending = PENDING.get(preferences)?.remove(snapshotKey)
                    if (pending == null) {
                        WRITERS.get(preferences)?.remove(snapshotKey)
                        return
                    }
                    pending to (VERSIONS.get(preferences)?.get(snapshotKey) ?: 0L)
                }
                // Snapshots are whole values, so a failed encode loses nothing: the next change
                // re-queues the full current state.
                val encoded = runCatching { LibraryCodec.encodeNormalized(snapshot) }.getOrNull() ?: continue
                synchronized(LOCK) {
                    if ((VERSIONS.get(preferences)?.get(snapshotKey) ?: 0L) == version) {
                        preferences.edit().putString(snapshotKey, encoded).apply()
                        WRITTEN.getOrPut(preferences) { mutableMapOf() }[snapshotKey] = version
                    }
                }
            }
        }
    }
}
