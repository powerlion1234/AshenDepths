package com.ashendepths.game.bosses

import com.ashendepths.game.combat.Area
import com.ashendepths.game.combat.DamageSystem
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The Warden: slam, 3-part combo, charge (phase 2+). 900 HP. */
class Warden(x: Float, y: Float) : Boss("WARDEN", "THE WARDEN", 900f, x, y, 38f, 70f) {
    companion object {
        fun phaseOf(frac: Float): Int = if (frac < 0.25f) 3 else if (frac < 0.60f) 2 else 1
    }
    override fun phaseFor(frac: Float): Int = phaseOf(frac)
    override fun cooldownMul(): Float = if (phase >= 3) 0.8f else 1f
    private val speedMul: Float get() = if (phase >= 2) 1.2f else 1f

    override fun think(e: GameEngine, dt: Float) {
        val d = distPlayer(e)
        when (state) {
            0 -> {
                facing = toPlayer(e)
                if (d > 80f) walkToward(e, speed * speedMul, dt)
                if (cd <= 0f) {
                    val seq = if (phase >= 2) intArrayOf(1, 2, 3) else intArrayOf(1, 2)
                    val id = seq[cycle % seq.size]
                    cycle++
                    begin(e, id)
                    if (id == 3) lockAngle = toPlayer(e)
                }
            }
            1 -> { // heavy ground slam
                if (step == 0) { step = 1; e.spawnArea(Area.blast(x, y, 120f, 800f, 30f, true)) }
                telegraph = min(1f, stateT / 800f)
                if (stateT >= 1300f) finish(1800f)
            }
            2 -> { // three-part melee combo
                if (step < 3 && stateT >= step * 550f) {
                    facing = toPlayer(e)
                    e.room.move(this, cos(facing) * 30f, sin(facing) * 30f, false)
                    e.spawnArea(Area.sweep(x, y, 100f, 1.05f, facing, 380f, 18f))
                    step++
                }
                telegraph = if (step in 1..3) min(1f, (stateT - (step - 1) * 550f) / 380f) else 0f
                if (stateT >= 1800f) finish(1700f)
            }
            3 -> { // forward charge
                if (stateT < 700f) {
                    telegraph = stateT / 700f
                    facing = lockAngle
                } else if (stateT < 1400f && !hitDone) {
                    telegraph = 0f
                    val ox = x; val oy = y
                    e.room.move(this, cos(lockAngle) * 380f * dt, sin(lockAngle) * 380f * dt, false)
                    val p = e.player
                    if (Collision.circles(x, y, radius + 4f, p.x, p.y, p.radius)) {
                        DamageSystem.playerHit(e, 30f, x, y, 9f, 220f)
                    }
                    if (M.dist(ox, oy, x, y) < 380f * dt * 0.4f) {
                        hitDone = true
                        e.shake.trigger(9f, 220f)
                        stateT = 1400f
                    }
                } else if (stateT >= 1400f) {
                    state = 4; stateT = 0f; step = 0
                }
            }
            4 -> if (stateT >= 900f) finish(1200f) // stunned after the charge
        }
    }
}
