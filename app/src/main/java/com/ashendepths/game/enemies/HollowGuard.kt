package com.ashendepths.game.enemies

import com.ashendepths.game.combat.DamageSystem
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.St
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.min

/** Slow shielded soldier. Shield blocks 65% from the front; telegraph 650 ms. */
class HollowGuard(x: Float, y: Float) :
    Enemy(EnemyType.HOLLOW_GUARD, x, y, 15f, 100f, 18f, 65f, 270f, 34f, 1900f) {

    override val heavy: Boolean get() = true
    override val knockScale: Float get() = 0.7f

    val shieldUp: Boolean get() = state != St.ATTACK && state != St.RECOVER && state != St.DEAD

    override fun damageFactor(fromX: Float, fromY: Float): Float {
        if (state == St.DEAD) return 1f
        val a = atan2(fromY - y, fromX - x)
        return if (abs(M.angDiff(facing, a)) <= 70f * M.DEG && shieldUp) 0.35f else 1f
    }

    override fun think(e: GameEngine, dt: Float) {
        val d = playerDist(e)
        telegraph = 0f
        when (state) {
            St.IDLE -> if (d <= aggro) { facing = angleToPlayer(e); setState(St.CHASE) }
            St.CHASE -> {
                turnToward(angleToPlayer(e), 150f * M.DEG * dt)
                val a = angleToPlayer(e)
                moveBy(e, kotlin.math.cos(a) * speedNow * dt, kotlin.math.sin(a) * speedNow * dt)
                moving = true
                if (cd <= 0f && d <= attackRange + 8f) { hitDone = false; setState(St.PREPARE) }
            }
            St.PREPARE -> {
                telegraph = min(1f, stateT / 650f)
                turnToward(angleToPlayer(e), 55f * M.DEG * dt)
                if (stateT >= 650f) { setState(St.ATTACK); cd = cooldownMs }
            }
            St.ATTACK -> {
                if (!hitDone) {
                    hitDone = true
                    val p = e.player
                    val a = angleToPlayer(e)
                    if (!p.dying && d <= attackRange + p.radius + 6f && abs(M.angDiff(facing, a)) <= 55f * M.DEG) {
                        DamageSystem.playerHit(e, damage * dmgScale, x, y, 6f, 160f)
                    }
                    e.shake.trigger(2f, 80f)
                }
                if (stateT >= 160f) setState(St.RECOVER)
            }
            St.RECOVER -> if (stateT >= 700f) setState(St.CHASE)
        }
    }
}
