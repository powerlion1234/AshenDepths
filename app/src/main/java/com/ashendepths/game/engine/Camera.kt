package com.ashendepths.game.engine

import com.ashendepths.game.core.M

/** Smoothed follow camera (0.12), player target at screen (480, 285), clamped to the room. */
class Camera {
    companion object {
        const val VIEW_W = 960f
        const val VIEW_H = 540f
        const val SMOOTH = 0.12f
        const val TARGET_X = 480f
        const val TARGET_Y = 285f
    }
    @JvmField var x = 0f
    @JvmField var y = 0f
    private var roomW = 800f
    private var roomH = 800f

    fun setRoom(w: Float, h: Float) { roomW = w; roomH = h }

    private fun clampX(v: Float): Float =
        if (roomW <= VIEW_W) (roomW - VIEW_W) / 2f else M.clamp(v, 0f, roomW - VIEW_W)
    private fun clampY(v: Float): Float =
        if (roomH <= VIEW_H) (roomH - VIEW_H) / 2f else M.clamp(v, 0f, roomH - VIEW_H)

    fun snapTo(px: Float, py: Float) { x = clampX(px - TARGET_X); y = clampY(py - TARGET_Y) }

    fun update(px: Float, py: Float) {
        val tx = clampX(px - TARGET_X)
        val ty = clampY(py - TARGET_Y)
        x += (tx - x) * SMOOTH
        y += (ty - y) * SMOOTH
    }
}
