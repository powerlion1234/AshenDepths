package com.ashendepths.game.bosses

import com.ashendepths.game.combat.Area
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Projectile
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The Forge Titan: double slam, furnace shot, moving shockwave, rotating flame sweep. 1700 HP. */
class ForgeTitan(x: Float, y: Float) : Boss("FORGE_TITAN", "THE FORGE TITAN", 1700f, x, y, 52f, 40f) {
    companion object {
        fun phaseOf(frac: Float): Int = if (frac < 0.6f) 2 else 1
    }
    override fun phaseFor(frac: Float): Int = phaseOf(frac)
    override val lightRadius: Float get() = 140f

    override fun onPhase(e: GameEngine) {
        e.room.addHeatChannels()
        e.toast("The foundry heats up!")
    }

    override fun think(e: GameEngine, dt: Float) {
        when (state) {
            0 -> {
                facing = toPlayer(e)
                if (distPlayer(e) > 130f) walkToward(e, speed, dt)
                if (cd <= 0f) { begin(e, (cycle % 4) + 1); cycle++ }
            }
            1 -> { // double arm slam
                val perp = facing + 1.5707963f
                if (step == 0) {
                    step = 1
                    e.spawnArea(Area.blast(x + cos(facing) * 60f + cos(perp) * 70f, y + sin(facing) * 60f + sin(perp) * 70f, 75f, 700f, 28f, true))
                }
                if (step == 1 && stateT >= 450f) {
                    step = 2
                    e.spawnArea(Area.blast(x + cos(facing) * 60f - cos(perp) * 70f, y + sin(facing) * 60f - sin(perp) * 70f, 75f, 700f, 28f, true))
                }
                telegraph = min(1f, stateT / 700f)
                if (stateT >= 1400f) finish(1800f)
            }
            2 -> { // furnace projectile
                telegraph = min(1f, stateT / 600f)
                if (stateT < 600f) lockAngle = toPlayer(e)
                facing = lockAngle
                if (step == 0 && stateT >= 600f) {
                    step = 1
                    e.spawnProjectile(x + cos(facing) * 50f, y + sin(facing) * 50f, facing, 190f, 12f, 24f, 3500f,
                        Projectile.PK_FURNACE, Projectile.FIELD_FIRE)
                }
                if (stateT >= 900f) finish(1800f)
            }
            3 -> { // moving shockwave
                if (step == 0) { step = 1; e.spawnArea(Area.wave(x, y, 340f, 210f, 26f, 18f, 800f, true)) }
                telegraph = min(1f, stateT / 800f)
                if (stateT >= 1800f) finish(1800f)
            }
            4 -> { // rotating flame sweep
                if (step == 0) {
                    step = 1
                    val dir = if (e.rng.chance(0.5f)) 1f else -1f
                    e.spawnArea(Area.beam(x, y, 320f, 34f, 900f, 3200f, toPlayer(e), 1.3f * dir, 16f))
                }
                telegraph = min(1f, stateT / 900f)
                if (stateT >= 4300f) finish(1800f)
            }
        }
    }
}
