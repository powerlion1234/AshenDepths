package com.ashendepths.game.enemies

import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Ambusher: stays still, closes in, circles, telegraphs 550 ms and leaps (300 u/s for 220 ms). */
class ThornStalker(x: Float, y: Float) :
    Enemy(EnemyType.THORN_STALKER, x, y, 13f, 65f, 20f, 145f, 250f, 30f, 1700f) {

    override fun think(e: GameEngine, dt: Float) {
        val d = playerDist(e)
        telegraph = 0f
        when (state) {
            St.IDLE -> if (d <= aggro) { orbitDir = if (e.rng.chance(0.5f)) 1f else -1f; setState(St.CHASE) }
            St.CHASE -> {
                chase(e, e.player.x, e.player.y, speedNow, dt)
                if (d <= 185f) setState(St.CIRCLE)
            }
            St.CIRCLE -> {
                val p = e.player
                val a = angleToPlayer(e)
                facing = a
                val tangent = a + 1.5707963f * orbitDir
                val radial = if (d > 165f) 0.6f else if (d < 140f) -0.6f else 0f
                moveBy(e, (cos(tangent) * 0.8f + cos(a) * radial) * speedNow * dt,
                    (sin(tangent) * 0.8f + sin(a) * radial) * speedNow * dt)
                moving = true
                if (cd <= 0f && d <= 200f) {
                    tx = p.x; ty = p.y
                    lockAngle = a
                    hitDone = false
                    setState(St.PREPARE)
                }
                if (d > aggro * 1.8f) setState(St.IDLE)
            }
            St.PREPARE -> {
                telegraph = min(1f, stateT / 550f)
                // aim stays locked to the player's last known position (updated until the final 150 ms)
                if (stateT < 400f) { tx = e.player.x; ty = e.player.y }
                lockAngle = com.ashendepths.game.core.M.angle(x, y, tx, ty)
                facing = lockAngle
                if (stateT >= 550f) { setState(St.ATTACK); cd = cooldownMs }
            }
            St.ATTACK -> {
                moveBy(e, cos(lockAngle) * 300f * dt, sin(lockAngle) * 300f * dt)
                moving = true
                tryContact(e, 5f)
                if (stateT >= 220f) setState(St.RECOVER)
            }
            St.RECOVER -> if (stateT >= 700f) { orbitDir = -orbitDir; setState(St.CIRCLE) }
        }
    }
}
