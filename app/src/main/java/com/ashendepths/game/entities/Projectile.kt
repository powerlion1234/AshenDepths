package com.ashendepths.game.entities

import com.ashendepths.game.combat.Area
import com.ashendepths.game.combat.DamageSystem
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.Poolable
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Palette
import kotlin.math.cos
import kotlin.math.sin

class Projectile : Poolable {
    companion object {
        const val PK_SPORE = 0
        const val PK_DRONE = 1
        const val PK_CRYSTAL = 2
        const val PK_FURNACE = 3
        const val PK_EMBER = 4
        const val FIELD_NONE = 0
        const val FIELD_POISON = 1
        const val FIELD_FIRE = 2
    }

    override var active: Boolean = false
    @JvmField var x = 0f
    @JvmField var y = 0f
    @JvmField var vx = 0f
    @JvmField var vy = 0f
    @JvmField var radius = 6f
    @JvmField var damage = 10f
    @JvmField var life = 0f
    @JvmField var kind = PK_DRONE
    @JvmField var field = FIELD_NONE
    @JvmField var age = 0f

    fun init(px: Float, py: Float, angle: Float, speed: Float, r: Float, dmg: Float, lifeMs: Float, k: Int, f: Int) {
        x = px; y = py; vx = cos(angle) * speed; vy = sin(angle) * speed
        radius = r; damage = dmg; life = lifeMs; kind = k; field = f; age = 0f
    }

    fun update(e: GameEngine, dt: Float) {
        x += vx * dt
        y += vy * dt
        life -= dt * 1000f
        age += dt * 1000f
        if (life <= 0f || e.room.pointBlocked(x, y, radius * 0.6f)) { impact(e); active = false; return }
        val p = e.player
        if (!p.dying && Collision.circles(x, y, radius, p.x, p.y, p.radius)) {
            if (DamageSystem.playerHit(e, damage, x - vx, y - vy)) { impact(e); active = false }
        }
    }

    private fun impact(e: GameEngine) {
        val c = if (field == FIELD_FIRE) Palette.HOT else Palette.ENEMY_PROJ
        e.particles.emit(x, y, 5, 30f, 90f, 220f, c, Palette.WHITE, 2.5f)
        when (field) {
            FIELD_POISON -> e.spawnArea(Area.poison(x, y, 42f, 2500f, 5f, Palette.POISON))
            FIELD_FIRE -> e.spawnArea(Area.poison(x, y, 40f, 2600f, 8f, Palette.HOT))
        }
    }
}
