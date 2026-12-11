package com.ashendepths.game.entities

import com.ashendepths.game.combat.DamageSystem
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.enemies.AshCrawler
import com.ashendepths.game.enemies.EmberDrone
import com.ashendepths.game.enemies.HollowGuard
import com.ashendepths.game.enemies.IronSentinel
import com.ashendepths.game.enemies.SporeCaster
import com.ashendepths.game.enemies.ThornStalker
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

enum class EnemyType(val label: String, val dropChance: Float) {
    ASH_CRAWLER("Ash Crawler", 0.70f),
    HOLLOW_GUARD("Hollow Guard", 0.90f),
    THORN_STALKER("Thorn Stalker", 0.80f),
    SPORE_CASTER("Spore Caster", 0.75f),
    IRON_SENTINEL("Iron Sentinel", 1.00f),
    EMBER_DRONE("Ember Drone", 0.85f)
}

/** AI state ids shared by all enemies. */
object St {
    const val IDLE = 0
    const val DETECT = 1
    const val CHASE = 2
    const val PREPARE = 3
    const val ATTACK = 4
    const val RECOVER = 5
    const val DEAD = 6
    const val CIRCLE = 7
    const val RETREAT = 8
}

abstract class Enemy(
    @JvmField val type: EnemyType,
    x: Float, y: Float, radius: Float,
    @JvmField var maxHp: Float,
    @JvmField val damage: Float,
    @JvmField val speed: Float,
    @JvmField val aggro: Float,
    @JvmField val attackRange: Float,
    @JvmField val cooldownMs: Float,
    @JvmField val flying: Boolean = false
) : Entity(x, y, radius) {

    companion object { const val DEATH_MS = 450f }

    @JvmField var hp = maxHp
    @JvmField var state = St.IDLE
    @JvmField var stateT = 0f
    @JvmField var cd = 0f
    @JvmField var facing = 0f
    @JvmField var animT = 0f
    @JvmField var hitFlash = 0f
    @JvmField var slowT = 0f
    @JvmField var slowFactor = 1f
    @JvmField var kvx = 0f
    @JvmField var kvy = 0f
    @JvmField var knockT = 0f
    @JvmField var deathT = 0f
    @JvmField var elite = false
    @JvmField var moving = false
    @JvmField var telegraph = 0f
    @JvmField var lockAngle = 0f
    @JvmField var tx = 0f
    @JvmField var ty = 0f
    @JvmField var orbitDir = 1f
    @JvmField var hitDone = false
    @JvmField var dmgScale = 1f
    @JvmField var shots = 0
    @JvmField var summoned = false

    open val heavy: Boolean get() = false
    open val knockScale: Float get() = 1f

    abstract fun think(e: GameEngine, dt: Float)

    /** Multiplier applied to incoming damage depending on where the attacker stands (shields). */
    open fun damageFactor(fromX: Float, fromY: Float): Float = 1f

    fun makeElite() {
        elite = true
        maxHp *= 2f
        hp = maxHp
        dmgScale = 1.25f
    }

    protected fun setState(s: Int) { state = s; stateT = 0f }

    val speedNow: Float get() = speed * (if (slowT > 0f) slowFactor else 1f)

    fun update(e: GameEngine, dt: Float) {
        val ms = dt * 1000f
        savePrev()
        animT += ms
        if (hitFlash > 0f) hitFlash -= ms
        if (state == St.DEAD) {
            deathT += ms
            if (deathT >= DEATH_MS) alive = false
            return
        }
        if (slowT > 0f) slowT -= ms
        stateT += ms
        if (cd > 0f) cd -= ms
        moving = false
        think(e, dt)
        if (knockT > 0f) {
            knockT -= ms
            moveBy(e, kvx * dt, kvy * dt)
            val k = 0.9f.pow(dt * 60f)
            kvx *= k; kvy *= k
        }
    }

    fun hurt(e: GameEngine, dmg: Float, dx: Float, dy: Float, knock: Float) {
        if (state == St.DEAD) return
        hp -= dmg
        hitFlash = 120f
        val k = knock * knockScale
        kvx = dx * k; kvy = dy * k; knockT = 100f
        if (state == St.IDLE) setState(St.CHASE)
        if (hp <= 0f) {
            hp = 0f
            state = St.DEAD
            stateT = 0f
            deathT = 0f
            telegraph = 0f
            e.onEnemyKilled(this)
        }
    }

    // ---------------------------------------------------------------- helpers for AI code
    protected fun moveBy(e: GameEngine, dx: Float, dy: Float) { e.room.move(this, dx, dy, flying) }
    protected fun playerDist(e: GameEngine): Float = M.dist(x, y, e.player.x, e.player.y)
    protected fun angleToPlayer(e: GameEngine): Float = M.angle(x, y, e.player.x, e.player.y)

    protected fun chase(e: GameEngine, targetX: Float, targetY: Float, spd: Float, dt: Float) {
        val a = M.angle(x, y, targetX, targetY)
        moveBy(e, cos(a) * spd * dt, sin(a) * spd * dt)
        facing = a
        moving = true
    }

    protected fun turnToward(target: Float, maxStep: Float) {
        val d = M.angDiff(facing, target)
        facing += M.clamp(d, -maxStep, maxStep)
    }

    protected fun tryContact(e: GameEngine, extra: Float): Boolean {
        val p = e.player
        if (hitDone || p.dying) return false
        if (Collision.circles(x, y, radius + extra, p.x, p.y, p.radius)) {
            hitDone = true
            DamageSystem.playerHit(e, damage * dmgScale, x, y, if (heavy) 7f else 5f, 150f)
            return true
        }
        return false
    }
}

object EnemyFactory {
    fun create(type: EnemyType, x: Float, y: Float, elite: Boolean = false): Enemy {
        val en: Enemy = when (type) {
            EnemyType.ASH_CRAWLER -> AshCrawler(x, y)
            EnemyType.HOLLOW_GUARD -> HollowGuard(x, y)
            EnemyType.THORN_STALKER -> ThornStalker(x, y)
            EnemyType.SPORE_CASTER -> SporeCaster(x, y)
            EnemyType.IRON_SENTINEL -> IronSentinel(x, y)
            EnemyType.EMBER_DRONE -> EmberDrone(x, y)
        }
        if (elite) en.makeElite()
        return en
    }
}
