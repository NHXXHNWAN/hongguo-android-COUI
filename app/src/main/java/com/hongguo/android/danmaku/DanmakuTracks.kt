// SPDX-License-Identifier: GPL-3.0-only
package com.hongguo.android.danmaku

internal interface DanmakuTrackItem {
    val track: Int
    val anchorMs: Long
    val width: Float
}

/** Finds the first lane with enough spacing, starting at the caller's next lane. */
internal fun findDanmakuTrack(
    active: List<DanmakuTrackItem>,
    anchorMs: Long,
    width: Float,
    trackCount: Int,
    startTrack: Int,
    pxPerMs: Float,
    gapPx: Float,
): Int? {
    for (offset in 0 until trackCount) {
        val track = (startTrack + offset) % trackCount
        val blocked = active.any { item ->
            if (item.track != track) return@any false
            // All comments move at the same speed. Their anchors give the relative position
            // even when a late frame introduces a comment already inside the viewport.
            val otherLeft = (item.anchorMs - anchorMs) * pxPerMs
            otherLeft < width + gapPx && otherLeft + item.width + gapPx > 0f
        }
        if (!blocked) return track
    }
    return null
}
