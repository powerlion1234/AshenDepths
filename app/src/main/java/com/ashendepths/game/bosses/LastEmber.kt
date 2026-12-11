package com.ashendepths.game.bosses

import com.ashendepths.game.combat.Area
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.Projectile
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The Last Ember (final boss): radial waves, aimed shots, targeted explosions, rotating beam, summons. 3000 HP. */
class LastEmber(x: Float, y: Float) : Boss("LAST_EMBER", "THE LAST EMBER", 3000f, x, y, 34f, 0f) {
    companion object {
        fun phaseOf(frac: Float): Int = if (frac < 0.30f) 3 else if (frac < 0.65f) 2 else 1
        const val CX = 400f
        const val CY = 400f
    }
    private var orbit = -1.5707963f
    private var orbitDir = 1f
    override fun phaseFor(frac: Float): Int = phaseOf(frac)
    override fun cooldownMul(): Float = if (phase >= 3) 0.8f else 1f
    override val lightRadius: Float get() = 150f

    private val seq1 = intArrayOf(2, 1, 2, 1, 5)
    private val seq2 = intArrayOf(2, 3, 1, 4, 3, 5)

    override fun think(e: GameEngine, dt: Float) {
        // slow orbit around the central core
        orbit += 0.35f * dt * orbitDir
        x = CX + cos(orbit) * 175f
        y = CY + sin(orbit) * 175f
        facing = toPlayer(e)
        when (state) {
            0 -> if (cd <= 0f) {
                val s = if (phase >= 2) seq2 else seq1
                begin(e, s[cycle % s.size])
                cycle++
                if (cycle % 5 == 0) orbitDir = -orbitDir
            }
            1 -> { // expanding radial energy wave
                if (step == 0) { step = 1; e.spawnArea(Area.wave(x, y, 420f, 190f, 22f, 18f, 800f, true)) }
                telegraph = min(1f, stateT / 800f)
                if (stateT >= 1700f) finish(1800f)
            }
            2 -> { // three aimed projectiles
                telegraph = min(1f, stateT / 600f)
                if (stateT < 600f) lockAngle = toPlayer(e)
                if (step == 0 && stateT >= 600f) {
                    step = 1
                    for (i in -1..1) {
                        val a = lockAngle + i * 0.25f
                        e.spawnProjectile(x + cos(a) * 30f, y + sin(a) * 30f, a, 190f, 7f, 16f, 3500f,
                            Projectile.PK_EMBER, Projectile.FIELD_NONE)
                    }
                }
                if (stateT >= 900f) finish(1800f)
            }
            3 -> { // ground-targeted energy explosions
                if (step < 3 && stateT >= step * 350f) {
                    e.spawnArea(Area.blast(e.player.x, e.player.y, 70f, 900f, 28f, true))
                    step++
                }
                telegraph = min(1f, stateT / 900f)
                if (stateT >= 1900f) finish(1800f)
            }
            4 -> { // rotating beam
                if (step == 0) {
                    step = 1
                    val dir = if (e.rng.chance(0.5f)) 1f else -1f
                    e.spawnArea(Area.beam(x, y, 430f, 30f, 900f, 3600f, toPlayer(e), 0.96f * dir, 18f))
                }
                telegraph = min(1f, stateT / 900f)
                if (stateT >= 4700f) finish(1800f)
            }
            5 -> { // summon ash creatures
                telegraph = min(1f, stateT / 500f)
                if (step == 0 && stateT >= 500f) {
                    step = 1
                    var alive = 0
                    for (en in e.enemies) if (en.type == EnemyType.ASH_CRAWLER && en.state != St.DEAD) alive++
                    var made = 0
                    var tries = 0
                    while (made < 2 && alive + made < 3 && tries < 20) {
                        tries++
                        val a = e.rng.range(0f, 6.2831853f)
                        val cx = CX + cos(a) * 230f
                        val cy = CY + sin(a) * 230f
                        if (e.room.spotFree(cx, cy, 14f) && com.ashendepths.game.core.M.dist(cx, cy, e.player.x, e.player.y) > 120f) {
                            e.addEnemy(EnemyType.ASH_CRAWLER, cx, cy, false)?.summoned = true
                            made++
                        }
                    }
                }
                if (stateT >= 1100f) finish(1800f)
            }
        }
    }
}
