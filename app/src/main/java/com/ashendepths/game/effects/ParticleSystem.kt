package com.ashendepths.game.effects

import com.ashendepths.game.core.ObjectPool
import com.ashendepths.game.core.Rng
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** Pooled particles (max 350). Lifetimes are in milliseconds, speeds in units/s. */
class ParticleSystem(val max: Int = 350) {
    val pool = ObjectPool(max) { Particle() }
    private val rng = Rng(98765L)
    /** When true decorative particle counts are halved (performance fallback). */
    @JvmField var reduce = false

    fun emit(x: Float, y: Float, count: Int, speedMin: Float, speedMax: Float, lifeMs: Float,
             c1: Int, c2: Int, size: Float = 2.5f) {
        val n = if (reduce) (count + 1) / 2 else count
        for (i in 0 until n) {
            val p = pool.obtain() ?: return
            val a = rng.nextFloat() * 6.2831853f
            val s = rng.range(speedMin, speedMax)
            p.x = x; p.y = y
            p.vx = cos(a) * s; p.vy = sin(a) * s
            p.maxLife = lifeMs * rng.range(0.8f, 1.2f)
            p.life = p.maxLife
            p.size = size * rng.range(0.7f, 1.3f)
            p.color = if (rng.nextFloat() < 0.5f) c1 else c2
        }
    }

    fun update(dt: Float) {
        val ms = dt * 1000f
        val drag = 0.92f.pow(dt * 60f)
        for (i in 0 until pool.capacity) {
            val p = pool.items[i]
            if (!p.active) continue
            p.life -= ms
            if (p.life <= 0f) { p.active = false; continue }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= drag
            p.vy *= drag
        }
    }
}
