package com.ashendepths.game.bosses

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Entity
import kotlin.math.cos
import kotlin.math.sin

/**
 * Base class for the five bosses. States: 0 = move/reposition, >0 = attack id.
 * Each attack script runs on [stateT] (ms) and ends with [finish].
 */
abstract class Boss(
    @JvmField val key: String,
    @JvmField val title: String,
    @JvmField val maxHp: Float,
    x: Float, y: Float, radius: Float,
    @JvmField val baseSpeed: Float
) : Entity(x, y, radius) {

    companion object { const val DEATH_MS = 1500f }

    @JvmField var hp = maxHp
    @JvmField var phase = 1
    @JvmField var state = 0
    @JvmField var stateT = 0f
    @JvmField var cd = 1500f
    @JvmField var facing = 0f
    @JvmField var animT = 0f
    @JvmField var flashT = 0f
    @JvmField var deathT = -1f
    @JvmField var slowT = 0f
    @JvmField var step = 0
    @JvmField var cycle = 0
    @JvmField var telegraph = 0f
    @JvmField var untargetable = false
    @JvmField var hitDone = false
    @JvmField var lockAngle = 0f
    @JvmField var tx = 0f
    @JvmField var ty = 0f

    val dying: Boolean get() = deathT >= 0f
    open val lightRadius: Float get() = 120f

    abstract fun phaseFor(frac: Float): Int
    abstract fun think(e: GameEngine, dt: Float)
    open fun onPhase(e: GameEngine) {}
    /** Multiplier on attack cooldown (phase scaling). */
    open fun cooldownMul(): Float = 1f

    val speed: Float get() = baseSpeed * (if (slowT > 0f) 0.7f else 1f)

    fun update(e: GameEngine, dt: Float) {
        val ms = dt * 1000f
        savePrev()
        animT += ms
        if (flashT > 0f) flashT -= ms
        if (slowT > 0f) slowT -= ms
        if (dying) {
            deathT += ms
            if (((deathT / 60f).toInt() % 3) == 0) {
                e.particles.emit(x + e.rng.range(-radius, radius), y + e.rng.range(-radius, radius), 2, 40f, 160f, 600f,
                    com.ashendepths.game.rendering.Palette.PARTICLE_A, com.ashendepths.game.rendering.Palette.PARTICLE_B, 3f)
            }
            if (deathT >= DEATH_MS) alive = false
            return
        }
        stateT += ms
        if (cd > 0f) cd -= ms
        think(e, dt)
    }

    fun hurt(e: GameEngine, dmg: Float, dx: Float, dy: Float) {
        if (dying) return
        hp -= dmg
        flashT = 100f
        if (hp <= 0f) {
            hp = 0f
            deathT = 0f
            telegraph = 0f
            untargetable = false
            e.onBossKilled(this)
            return
        }
        val np = phaseFor(hp / maxHp)
        if (np > phase) { phase = np; onPhase(e) }
    }

    // ------------------------------------------------------------ helpers
    protected fun toPlayer(e: GameEngine): Float = M.angle(x, y, e.player.x, e.player.y)
    protected fun distPlayer(e: GameEngine): Float = M.dist(x, y, e.player.x, e.player.y)
    protected fun walkToward(e: GameEngine, spd: Float, dt: Float) {
        val a = toPlayer(e)
        facing = a
        e.room.move(this, cos(a) * spd * dt, sin(a) * spd * dt, false)
    }
    protected fun begin(e: GameEngine, id: Int) {
        state = id; stateT = 0f; step = 0; hitDone = false; telegraph = 0f
        e.audio.play(SoundId.BOSS_WARNING)
    }
    protected fun finish(ms: Float) {
        state = 0; stateT = 0f; step = 0; telegraph = 0f; cd = ms * cooldownMul()
    }
    protected fun clampX(e: GameEngine, v: Float): Float = M.clamp(v, 70f, e.room.width - 70f)
    protected fun clampY(e: GameEngine, v: Float): Float = M.clamp(v, 70f, e.room.height - 70f)
}
