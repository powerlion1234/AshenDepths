package com.ashendepths.game.effects

import kotlin.math.max

/** Freezes gameplay simulation for a few milliseconds on impacts. */
class HitStop {
    @JvmField var remaining = 0f
    fun trigger(ms: Float) { remaining = max(remaining, ms) }
    /** Returns true when the simulation must stay frozen this tick. */
    fun consume(dt: Float): Boolean {
        if (remaining > 0f) { remaining -= dt * 1000f; return true }
        return false
    }
    val active: Boolean get() = remaining > 0f
}
