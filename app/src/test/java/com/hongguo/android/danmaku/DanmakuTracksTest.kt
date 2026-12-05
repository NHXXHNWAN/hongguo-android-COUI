// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android.danmaku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DanmakuTracksTest {
    private data class Comment(
        override val track: Int,
        override val anchorMs: Long,
        override val width: Float,
    ) : DanmakuTrackItem

    @Test fun lateCommentSkipsTrackItWouldOverlap() {
        // At 2000 ms on a 600 px viewport the earlier comment ends at 550, but
        // the incoming comment starts at 540, even though it has only just been emitted.
        val active = listOf(Comment(track = 0, anchorMs = 1_000, width = 150f))
        assertEquals(1, chooseTrack(active, anchorMs = 1_700))
        assertNull(chooseTrack(active, anchorMs = 1_700, tracks = 1))
    }

    @Test fun widerCommentCanBlockTheTrackEvenWhenAnotherCommentStartsFartherRight() {
        val active = listOf(
            Comment(track = 0, anchorMs = 800, width = 200f),
            Comment(track = 0, anchorMs = 2_000, width = 20f),
        )
        assertNull(chooseTrack(active, anchorMs = 1_850, width = 5f, tracks = 1))
        // A narrow comment can fit between the two when both edges have enough clearance.
        assertEquals(0, chooseTrack(active, anchorMs = 1_900, width = 12f, tracks = 1, gap = 8f))
    }

    @Test fun allowsTheExactConfiguredGapAndKeepsRoundRobinOrder() {
        val active = listOf(Comment(track = 1, anchorMs = 1_000, width = 100f))
        assertEquals(1, chooseTrack(active, anchorMs = 1_640, startTrack = 1, gap = 28f))
        assertEquals(0, chooseTrack(active, anchorMs = 1_640, startTrack = 1, gap = 29f))
    }

    private fun chooseTrack(
        active: List<DanmakuTrackItem>,
        anchorMs: Long,
        width: Float = 100f,
        tracks: Int = 2,
        startTrack: Int = 0,
        gap: Float = 24f,
    ): Int? = findDanmakuTrack(active, anchorMs, width, tracks, startTrack, pxPerMs = .2f, gapPx = gap)
}
