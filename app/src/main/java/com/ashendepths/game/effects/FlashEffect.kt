package com.ashendepths.game.effects

/** Full-screen colour flash with linear fade. */
class FlashEffect {
    @JvmField var color = 0xFFFFFF
    private var maxAlpha = 0
    private var dur = 1f
    private var t = 1f

    fun trigger(rgb: Int, alpha: Int, ms: Float) {
        color = rgb; maxAlpha = alpha; dur = ms; t = 0f
    }
    fun update(dt: Float) { if (t < dur) t += dt * 1000f }
    fun alpha(): Int = if (t >= dur) 0 else (maxAlpha * (1f - t / dur)).toInt()
}

/** Expanding ring effect (ability bursts, shockwaves). */
class Ring(@JvmField val x: Float, @JvmField val y: Float, @JvmField val maxR: Float,
           @JvmField val durMs: Float, @JvmField val color: Int) {
    @JvmField var t = 0f
    val done: Boolean get() = t >= durMs
}
