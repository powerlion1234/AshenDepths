package com.ashendepths.game.bosses

import com.ashendepths.game.combat.Area
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Projectile
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The Root Mother: root eruption, poison spores, thorn sweep. 1300 HP. */
class RootMother(x: Float, y: Float) : Boss("ROOT_MOTHER", "THE ROOT MOTHER", 1300f, x, y, 46f, 0f) {
    companion object {
        fun phaseOf(frac: Float): Int = if (frac < 0.5f) 2 else 1
    }
    override fun phaseFor(frac: Float): Int = phaseOf(frac)
    override fun cooldownMul(): Float = if (phase >= 2) 0.85f else 1f

    override fun think(e: GameEngine, dt: Float) {
        facing = toPlayer(e)
        when (state) {
            0 -> if (cd <= 0f) {
                val id = (cycle % 3) + 1
                cycle++
                begin(e, id)
            }
            1 -> { // root eruption: 4 roots around the player (+2 in phase 2)
                if (step == 0) {
                    step = 1
                    val n = if (phase >= 2) 6 else 4
                    val p = e.player
                    for (i in 0 until n) {
                        val a = i * (6.2831853f / n) + e.rng.range(0f, 0.5f)
                        val r = if (i == 0) 0f else e.rng.range(40f, 95f)
                        e.spawnArea(Area.blast(clampX(e, p.x + cos(a) * r), clampY(e, p.y + sin(a) * r), 44f, 700f, 22f, true))
                    }
                }
                telegraph = min(1f, stateT / 700f)
                if (stateT >= 1200f) finish(1900f)
            }
            2 -> { // poison spores: three projectiles
                telegraph = min(1f, stateT / 600f)
                if (stateT < 600f) lockAngle = facing
                if (step == 0 && stateT >= 600f) {
                    step = 1
                    for (i in -1..1) {
                        val a = lockAngle + i * 0.28f
                        e.spawnProjectile(x + cos(a) * 40f, y + sin(a) * 40f, a, 130f, 8f, 14f, 3500f,
                            Projectile.PK_SPORE, Projectile.FIELD_POISON)
                    }
                }
                if (stateT >= 1000f) finish(1900f)
            }
            3 -> { // thorn sweep
                if (step == 0) { step = 1; e.spawnArea(Area.sweep(x, y, 170f, 1.75f, facing, 800f, 24f)) }
                telegraph = min(1f, stateT / 800f)
                if (stateT >= 1300f) finish(1900f)
            }
        }
    }
}
