package com.ashendepths.game.enemies

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.Projectile
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Flying ranged enemy: hovers at medium distance, telegraphs 500 ms, fires two shots 120 ms apart (175 u/s). */
class EmberDrone(x: Float, y: Float) :
    Enemy(EnemyType.EMBER_DRONE, x, y, 11f, 45f, 13f, 85f, 320f, 240f, 1600f, true) {

    override fun think(e: GameEngine, dt: Float) {
        val d = playerDist(e)
        telegraph = 0f
        when (state) {
            St.IDLE -> if (d <= aggro) setState(St.CHASE)
            St.CHASE -> {
                val p = e.player
                val dx = p.x - x
                val dy = p.y - y
                val dd = if (d < 1f) 1f else d
                val radial = M.clamp(d - 150f, -60f, 60f) * 1.2f
                var mx = dx / dd * radial + (-dy / dd) * orbitDir * speedNow * 0.7f
                var my = dy / dd * radial + (dx / dd) * orbitDir * speedNow * 0.7f
                val s = M.len(mx, my)
                if (s > speedNow) { mx *= speedNow / s; my *= speedNow / s }
                moveBy(e, mx * dt, my * dt)
                facing = angleToPlayer(e)
                moving = true
                if (stateT > 4000f) { orbitDir = -orbitDir; stateT = 0f }
                if (cd <= 0f && d <= attackRange) { shots = 0; setState(St.PREPARE) }
                if (d > aggro * 1.8f) setState(St.IDLE)
            }
            St.PREPARE -> {
                telegraph = min(1f, stateT / 500f)
                facing = angleToPlayer(e)
                if (stateT >= 500f) { setState(St.ATTACK); cd = cooldownMs }
            }
            St.ATTACK -> {
                facing = angleToPlayer(e)
                if (shots == 0 || (shots == 1 && stateT >= 120f)) {
                    shots++
                    e.spawnProjectile(x + cos(facing) * 10f, y + sin(facing) * 10f, facing, 175f, 5f,
                        damage * dmgScale, 2600f, Projectile.PK_DRONE, Projectile.FIELD_NONE)
                    e.audio.play(SoundId.ENEMY_HIT, 0.5f)
                }
                if (stateT >= 260f) setState(St.RECOVER)
            }
            St.RECOVER -> if (stateT >= 400f) setState(St.CHASE)
        }
    }
}
