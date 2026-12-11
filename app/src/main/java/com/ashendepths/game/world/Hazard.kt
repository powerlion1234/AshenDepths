package com.ashendepths.game.world

import com.ashendepths.game.combat.DamageSystem
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.M
import com.ashendepths.game.core.Rect
import com.ashendepths.game.engine.GameEngine

enum class HazardKind { VENT, PLANT, MOVER }

/**
 * VENT   : furnace vent, warning 700 ms, active 1200 ms, cooldown 1800 ms, damage 18 (circle or rectangular channel).
 * PLANT  : poison plant, 5 damage per second, 20% slow.
 * MOVER  : moving hazard travelling between two points (damage 15).
 */
class Hazard(val kind: HazardKind, @JvmField var x: Float, @JvmField var y: Float, @JvmField val r: Float) {
    @JvmField var rect: Rect? = null
    @JvmField var t = 0f
    @JvmField var ax = 0f
    @JvmField var ay = 0f
    @JvmField var bx = 0f
    @JvmField var by = 0f
    @JvmField var speed = 0f
    @JvmField var u = 0f
    @JvmField var dirU = 1f
    @JvmField var seed = 0f

    /** 0 = cooling down, 1 = warning, 2 = active (vents only). */
    val ventPhase: Int
        get() {
            val s = t % VENT_CYCLE
            return if (s < VENT_COOLDOWN) 0 else if (s < VENT_COOLDOWN + VENT_WARN) 1 else 2
        }

    companion object {
        const val VENT_COOLDOWN = 1800f
        const val VENT_WARN = 700f
        const val VENT_ACTIVE = 1200f
        const val VENT_CYCLE = VENT_COOLDOWN + VENT_WARN + VENT_ACTIVE

        fun mover(ax: Float, ay: Float, bx: Float, by: Float, speed: Float, r: Float, phase: Float = 0f): Hazard {
            val h = Hazard(HazardKind.MOVER, ax, ay, r)
            h.ax = ax; h.ay = ay; h.bx = bx; h.by = by; h.speed = speed; h.u = phase
            h.x = M.lerp(ax, bx, phase); h.y = M.lerp(ay, by, phase)
            return h
        }
        fun channel(x: Float, y: Float, w: Float, h: Float, offsetMs: Float): Hazard {
            val hz = Hazard(HazardKind.VENT, x + w / 2f, y + h / 2f, h / 2f)
            hz.rect = Rect(x, y, w, h)
            hz.t = offsetMs
            return hz
        }
    }

    fun overlapsCircle(cx: Float, cy: Float, cr: Float): Boolean {
        val rc = rect
        return if (rc != null) Collision.circleRect(cx, cy, cr, rc) else M.dist(x, y, cx, cy) <= r + cr
    }

    fun update(e: GameEngine, dt: Float) {
        val p = e.player
        val ms = dt * 1000f
        when (kind) {
            HazardKind.VENT -> {
                t += ms
                if (ventPhase == 2 && !p.dying && overlapsCircle(p.x, p.y, p.radius * 0.8f)) {
                    DamageSystem.playerHit(e, 18f, x, y, 5f, 150f)
                }
            }
            HazardKind.PLANT -> {
                t += ms
                if (!p.dying && overlapsCircle(p.x, p.y, p.radius * 0.6f)) {
                    DamageSystem.playerDot(e, 5f * dt)
                    p.slowT = 200f
                    p.slowFactor = 0.8f
                }
            }
            HazardKind.MOVER -> {
                t += ms
                val len = M.dist(ax, ay, bx, by)
                if (len > 1f) {
                    u += dirU * speed * dt / len
                    if (u >= 1f) { u = 1f; dirU = -1f } else if (u <= 0f) { u = 0f; dirU = 1f }
                }
                x = M.lerp(ax, bx, u)
                y = M.lerp(ay, by, u)
                if (!p.dying && M.dist(x, y, p.x, p.y) <= r + p.radius * 0.8f) {
                    DamageSystem.playerHit(e, 15f, x, y, 5f, 150f)
                }
            }
        }
    }
}
