package com.ashendepths.game.enemies

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.Projectile
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Ranged area control. Keeps distance, telegraphs 800 ms, fires a slow spore (115 u/s) that leaves poison. */
class SporeCaster(x: Float, y: Float) :
    Enemy(EnemyType.SPORE_CASTER, x, y, 12f, 55f, 14f, 48f, 310f, 220f, 2200f) {

    override fun think(e: GameEngine, dt: Float) {
        val d = playerDist(e)
        telegraph = 0f
        when (state) {
            St.IDLE -> if (d <= aggro) setState(St.CHASE)
            St.CHASE -> {
                val a = angleToPlayer(e)
                facing = a
                val s = speedNow
                if (d < 150f) {
                    moveBy(e, -cos(a) * s * 1.3f * dt, -sin(a) * s * 1.3f * dt)
                } else if (d > 205f) {
                    moveBy(e, cos(a) * s * dt, sin(a) * s * dt)
                } else {
                    val t = a + 1.5707963f * orbitDir
                    moveBy(e, cos(t) * s * 0.5f * dt, sin(t) * s * 0.5f * dt)
                    if (stateT > 3000f) { orbitDir = -orbitDir; stateT = 0f }
                }
                moving = true
                if (cd <= 0f && d <= attackRange && e.room.segmentClear(x, y, e.player.x, e.player.y)) {
                    setState(St.PREPARE)
                }
                if (d > aggro * 1.8f) setState(St.IDLE)
            }
            St.PREPARE -> {
                telegraph = min(1f, stateT / 800f)
                if (stateT < 600f) lockAngle = angleToPlayer(e)
                facing = lockAngle
                if (stateT >= 800f) {
                    setState(St.ATTACK)
                    cd = cooldownMs
                    e.spawnProjectile(x + cos(lockAngle) * 12f, y + sin(lockAngle) * 12f, lockAngle, 115f, 7f,
                        damage * dmgScale, 3000f, Projectile.PK_SPORE, Projectile.FIELD_POISON)
                    e.audio.play(SoundId.ENEMY_HIT, 0.6f)
                }
            }
            St.ATTACK -> if (stateT >= 150f) setState(St.RECOVER)
            St.RECOVER -> if (stateT >= 500f) setState(St.CHASE)
        }
    }
}
