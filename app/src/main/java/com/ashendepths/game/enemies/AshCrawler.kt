package com.ashendepths.game.enemies

import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Fast melee lunger. Telegraph 450 ms (direction locked), lunge 260 u/s for 180 ms. */
class AshCrawler(x: Float, y: Float) :
    Enemy(EnemyType.ASH_CRAWLER, x, y, 12f, 42f, 12f, 105f, 230f, 27f, 1400f) {

    override fun think(e: GameEngine, dt: Float) {
        val d = playerDist(e)
        telegraph = 0f
        when (state) {
            St.IDLE -> if (d <= aggro) setState(St.DETECT)
            St.DETECT -> {
                facing = angleToPlayer(e)
                if (stateT >= 350f) setState(St.CHASE)
            }
            St.CHASE -> {
                if (d > aggro * 1.8f) { setState(St.IDLE); return }
                chase(e, e.player.x, e.player.y, speedNow, dt)
                if (cd <= 0f && d <= attackRange + 47f) {
                    lockAngle = angleToPlayer(e)
                    hitDone = false
                    setState(St.PREPARE)
                }
            }
            St.PREPARE -> {
                telegraph = min(1f, stateT / 450f)
                facing = lockAngle
                if (stateT >= 450f) { setState(St.ATTACK); cd = cooldownMs }
            }
            St.ATTACK -> {
                moveBy(e, cos(lockAngle) * 260f * dt, sin(lockAngle) * 260f * dt)
                moving = true
                tryContact(e, 4f)
                if (stateT >= 180f) setState(St.RECOVER)
            }
            St.RECOVER -> if (stateT >= 600f) setState(St.CHASE)
        }
    }
}
