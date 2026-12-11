package com.ashendepths.game.bosses

import com.ashendepths.game.combat.Area
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.Projectile
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The Hollow King: crystal spread, teleport strike, energy wave, summons two Hollow Guards. 2200 HP. */
class HollowKing(x: Float, y: Float) : Boss("HOLLOW_KING", "THE HOLLOW KING", 2200f, x, y, 36f, 60f) {
    companion object {
        fun phaseOf(frac: Float): Int = if (frac < 0.2f) 3 else if (frac < 0.5f) 2 else 1
    }
    override fun phaseFor(frac: Float): Int = phaseOf(frac)
    override fun cooldownMul(): Float = if (phase >= 2) 0.7f else 1f

    private fun nextAttack(e: GameEngine): Int {
        if (phase >= 3) { val id = if (cycle % 2 == 0) 2 else 3; cycle++; return id }
        var id = (cycle % 4) + 1
        cycle++
        if (id == 4 && guardsAlive(e) >= 2) id = 1
        return id
    }
    private fun guardsAlive(e: GameEngine): Int {
        var n = 0
        for (en in e.enemies) if (en.type == EnemyType.HOLLOW_GUARD && en.state != St.DEAD) n++
        return n
    }

    override fun think(e: GameEngine, dt: Float) {
        when (state) {
            0 -> {
                facing = toPlayer(e)
                val d = distPlayer(e)
                val a = facing
                if (d < 150f) e.room.move(this, -cos(a) * speed * dt, -sin(a) * speed * dt, true)
                else if (d > 260f) e.room.move(this, cos(a) * speed * dt, sin(a) * speed * dt, true)
                if (cd <= 0f) begin(e, nextAttack(e))
            }
            1 -> { // crystal projectile spread
                telegraph = min(1f, stateT / 500f)
                if (stateT < 500f) lockAngle = toPlayer(e)
                if (step == 0 && stateT >= 500f) {
                    step = 1
                    val n = if (phase >= 2) 9 else 7
                    for (i in 0 until n) {
                        val a = lockAngle + (i - (n - 1) / 2f) * (1.4f / (n - 1))
                        e.spawnProjectile(x + cos(a) * 30f, y + sin(a) * 30f, a, 175f, 7f, 14f, 3000f,
                            Projectile.PK_CRYSTAL, Projectile.FIELD_NONE)
                    }
                }
                if (stateT >= 800f) finish(1500f)
            }
            2 -> { // teleport strike
                if (step == 0) {
                    step = 1
                    val p = e.player
                    var dx = p.x; var dy = p.y
                    for (i in 0 until 10) {
                        val a = e.rng.range(0f, 6.2831853f)
                        val cx = clampX(e, p.x + cos(a) * 110f)
                        val cy = clampY(e, p.y + sin(a) * 110f)
                        if (e.room.spotFree(cx, cy, radius)) { dx = cx; dy = cy; break }
                    }
                    tx = dx; ty = dy
                    untargetable = true
                    e.spawnArea(Area.blast(tx, ty, 60f, 600f, 22f, true))
                }
                if (step == 1 && stateT >= 500f) {
                    step = 2
                    x = tx; y = ty; px = x; py = y
                    untargetable = false
                    facing = toPlayer(e)
                    e.spawnArea(Area.sweep(x, y, 110f, 1.2f, facing, 450f, 26f))
                }
                telegraph = if (step == 2) min(1f, (stateT - 500f) / 450f) else 0f
                if (stateT >= 1300f) finish(1500f)
            }
            3 -> { // energy wave
                if (step == 0) { step = 1; e.spawnArea(Area.wave(x, y, 340f, 220f, 20f, 16f, 700f, true)) }
                telegraph = min(1f, stateT / 700f)
                if (stateT >= 1400f) finish(1500f)
            }
            4 -> { // summon two Hollow Guards
                telegraph = min(1f, stateT / 600f)
                if (step == 0 && stateT >= 600f) {
                    step = 1
                    val perp = toPlayer(e) + 1.5707963f
                    for (i in 0 until 2) {
                        val s = if (i == 0) 1f else -1f
                        val cx = clampX(e, x + cos(perp) * 90f * s)
                        val cy = clampY(e, y + sin(perp) * 90f * s)
                        if (e.room.spotFree(cx, cy, 16f)) {
                            val g = e.addEnemy(EnemyType.HOLLOW_GUARD, cx, cy, false)
                            if (g != null) { g.summoned = true; e.particles.emit(cx, cy, 8, 30f, 90f, 400f,
                                com.ashendepths.game.rendering.Palette.CRYSTAL, com.ashendepths.game.rendering.Palette.WHITE, 3f) }
                        }
                    }
                }
                if (stateT >= 1200f) finish(1500f)
            }
        }
    }
}
