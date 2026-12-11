package com.ashendepths.game.engine

import kotlin.math.min

/** Fixed-timestep accumulator: 1/60 s steps, 0.25 s max frame time, max 5 catch-up updates. */
class GameClock {
    companion object {
        const val STEP = 1f / 60f
        const val MAX_FRAME = 0.25f
        const val MAX_UPDATES = 5
    }
    private var acc = 0f
    /** Interpolation factor for rendering between the previous and current simulation state. */
    @JvmField var alpha = 0f

    fun advance(frameSeconds: Float): Int {
        acc += min(frameSeconds, MAX_FRAME)
        var n = 0
        while (acc >= STEP && n < MAX_UPDATES) { acc -= STEP; n++ }
        if (acc >= STEP) acc = 0f // drop backlog so the simulation stays stable
        alpha = acc / STEP
        return n
    }
}
