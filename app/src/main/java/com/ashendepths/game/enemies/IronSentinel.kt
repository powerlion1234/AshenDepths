package com.ashendepths.game.enemies

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.combat.Area
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Heavy guardian: slow approach, both arms raised for 900 ms, ground slam with a dodgeable shockwave (r 95, 260 u/s). */
class IronSentinel(x: Float, y: Float) :
    Enemy(EnemyType.IRON_SENTINEL, x, y, 19f, 180f, 24f, 52f, 300f, 48f, 2600f) {

    override val heavy: Boolean get() = true
    override val knockScale: Float get() = 0.35f

    override fun think(e: GameEngine, dt: Float) {
        val d = playerDist(e)
        telegraph = 0f
        when (state) {
            St.IDLE -> if (d <= aggro) setState(St.CHASE)
            St.CHASE -> {
                val a = angleToPlayer(e)
                facing = a
                moveBy(e, cos(a) * speedNow * dt, sin(a) * speedNow * dt)
                moving = true
                if (cd <= 0f && d <= attackRange + 12f) setState(St.PREPARE)
                if (d > aggro * 1.8f) setState(St.IDLE)
            }
            St.PREPARE -> {
                telegraph = min(1f, stateT / 900f)
                if (stateT >= 900f) {
                    setState(St.ATTACK)
                    cd = cooldownMs
                    e.spawnArea(Area.wave(x, y, 95f, 260f, damage * dmgScale, 16f))
                    e.shake.trigger(7f, 180f)
                    e.audio.play(SoundId.BOSS_WARNING, 0.5f)
                    e.particles.emit(x, y + 8f, 10, 40f, 140f, 320f, com.ashendepths.game.rendering.Palette.ASH,
                        com.ashendepths.game.rendering.Palette.WALL_HI, 3f)
                }
            }
            St.ATTACK -> if (stateT >= 250f) setState(St.RECOVER)
            St.RECOVER -> if (stateT >= 900f) setState(St.CHASE)
        }
    }
}
