package com.ashendepths.game.input

import com.ashendepths.game.core.M
import kotlin.math.min

/** Dynamic joystick: centre is fixed where the touch began, the knob follows the finger (max 76, deadzone 8). */
class VirtualJoystick {
    companion object {
        const val RADIUS = 76f
        const val DEADZONE = 8f
        const val KNOB_RADIUS = 29f
    }
    @JvmField var active = false
    @JvmField var pointerId = -1
    @JvmField var cx = 0f
    @JvmField var cy = 0f
    @JvmField var kx = 0f
    @JvmField var ky = 0f
    @JvmField var outX = 0f
    @JvmField var outY = 0f

    fun begin(id: Int, x: Float, y: Float) {
        active = true; pointerId = id; cx = x; cy = y; kx = x; ky = y; outX = 0f; outY = 0f
    }

    fun move(x: Float, y: Float) {
        var dx = x - cx
        var dy = y - cy
        val d = M.len(dx, dy)
        if (d > RADIUS) { dx *= RADIUS / d; dy *= RADIUS / d }
        kx = cx + dx; ky = cy + dy
        val dd = M.len(dx, dy)
        if (dd < DEADZONE) { outX = 0f; outY = 0f }
        else {
            // normalised direction scaled by analog displacement (always <= 1)
            val mag = min(1f, dd / RADIUS)
            outX = dx / dd * mag
            outY = dy / dd * mag
        }
    }

    fun end() { active = false; pointerId = -1; outX = 0f; outY = 0f }
}
