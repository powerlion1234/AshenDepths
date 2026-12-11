package com.ashendepths.game.effects

import com.ashendepths.game.core.Rng

/** Decaying random directional camera offset. Never touches gameplay coordinates. */
class ScreenShake {
    @JvmField var enabled = true
    @JvmField var ox = 0f
    @JvmField var oy = 0f
    private var strength = 0f
    private var dur = 0f
    private var t = 0f
    private val rng = Rng(4242L)

    fun trigger(str: Float, ms: Float) {
        if (!enabled) return
        val remaining = if (t < dur) strength * (1f - t / dur) else 0f
        if (str >= remaining) { strength = str; dur = ms; t = 0f }
    }

    fun update(dt: Float) {
        if (t < dur) {
            t += dt * 1000f
            val k = if (t >= dur) 0f else 1f - t / dur
            ox = (rng.nextFloat() * 2f - 1f) * strength * k
            oy = (rng.nextFloat() * 2f - 1f) * strength * k
        } else { ox = 0f; oy = 0f }
    }
}
