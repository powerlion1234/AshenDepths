package com.ashendepths.game.rendering

import android.graphics.Canvas
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.PickupKind
import com.ashendepths.game.entities.Projectile
import kotlin.math.cos
import kotlin.math.sin

/** Pickups and projectiles. */
class EntityRenderer {

    fun drawPickups(c: Canvas, e: GameEngine, t: Float) {
        for (p in e.pickups) {
            if (p.collected) continue
            val bob = sin(p.age * 0.004f) * 2f
            val x = p.x
            val y = p.y + bob
            Gfx.ellipse(c, x, p.y + 7f, p.radius * 2f, p.radius * 0.8f, Palette.BLACK, 60)
            when (p.kind) {
                PickupKind.ASH -> {
                    Gfx.circle(c, x, y, 12f, Palette.SHARD, 34)
                    Gfx.quad(c, x, y - 7f, x + 5f, y, x, y + 7f, x - 5f, y, Palette.SHARD)
                    Gfx.quad(c, x, y - 7f, x + 2.5f, y, x, y + 2f, x - 2.5f, y, Palette.PARTICLE_B)
                }
                PickupKind.HEAL -> {
                    Gfx.circle(c, x, y, 16f, Palette.HEAL, 36)
                    Gfx.circle(c, x, y, 7f, Palette.HEAL)
                    Gfx.circle(c, x - 2f, y - 2f, 3f, Palette.WHITE, 220)
                }
                PickupKind.FRAGMENT -> {
                    Gfx.glow(c, x, y, 44f, Palette.FRAGMENT, 40)
                    Gfx.circle(c, x, y, 10f, Palette.FRAGMENT)
                    Gfx.circle(c, x, y, 5f, Palette.CORE_INNER)
                    val a = p.age * 0.003f
                    Gfx.arc(c, x, y, 16f, a, 4.2f, Palette.HEAL, 230, 2.5f, false)
                    for (k in 0 until 3) Gfx.circle(c, x + cos(a * 1.5f + k * 2.09f) * 22f, y + sin(a * 1.5f + k * 2.09f) * 22f, 2f, Palette.WHITE, 200)
                }
                PickupKind.ACCESS -> {
                    Gfx.glow(c, x, y, 44f, Palette.CRYSTAL, 40)
                    Gfx.quad(c, x, y - 14f, x + 8f, y, x, y + 14f, x - 8f, y, Palette.CRYSTAL)
                    Gfx.quad(c, x, y - 14f, x + 3f, y, x, y + 5f, x - 3f, y, Palette.WHITE, 220)
                }
                PickupKind.KEY -> {
                    Gfx.circle(c, x, y, 14f, Palette.FRAGMENT, 30)
                    Gfx.ring(c, x - 4f, y, 4f, Palette.FRAGMENT, 255, 2.4f)
                    Gfx.line(c, x, y, x + 9f, y, Palette.FRAGMENT, 255, 2.4f)
                    Gfx.line(c, x + 6f, y, x + 6f, y + 4f, Palette.FRAGMENT, 255, 2f)
                }
            }
        }
    }

    fun drawProjectiles(c: Canvas, e: GameEngine, t: Float) {
        val items = e.projectiles.items
        for (i in items.indices) {
            val p = items[i]
            if (!p.active) continue
            when (p.kind) {
                Projectile.PK_SPORE -> {
                    Gfx.circle(c, p.x, p.y, p.radius + 5f, Palette.POISON, 40)
                    Gfx.circle(c, p.x, p.y, p.radius, Palette.POISON)
                    Gfx.circle(c, p.x - 2f, p.y - 2f, p.radius * 0.4f, Palette.WHITE, 160)
                }
                Projectile.PK_CRYSTAL -> {
                    val a = kotlin.math.atan2(p.vy, p.vx)
                    val r = p.radius + 3f
                    Gfx.quad(c, p.x + cos(a) * r * 1.4f, p.y + sin(a) * r * 1.4f, p.x - sin(a) * r * 0.6f, p.y + cos(a) * r * 0.6f,
                        p.x - cos(a) * r, p.y - sin(a) * r, p.x + sin(a) * r * 0.6f, p.y - cos(a) * r * 0.6f, Palette.CRYSTAL)
                    Gfx.circle(c, p.x, p.y, p.radius + 6f, Palette.CRYSTAL, 28)
                }
                Projectile.PK_FURNACE -> {
                    Gfx.circle(c, p.x, p.y, p.radius + 8f, Palette.HOT, 40)
                    Gfx.circle(c, p.x, p.y, p.radius, Palette.HOT)
                    Gfx.circle(c, p.x, p.y, p.radius * 0.55f, Palette.CORE_INNER)
                }
                Projectile.PK_EMBER -> {
                    Gfx.circle(c, p.x, p.y, p.radius + 7f, Palette.CORE, 45)
                    Gfx.circle(c, p.x, p.y, p.radius, Palette.PARTICLE_B)
                    Gfx.circle(c, p.x, p.y, p.radius * 0.5f, Palette.WHITE)
                }
                else -> {
                    Gfx.circle(c, p.x, p.y, p.radius + 4f, Palette.ENEMY_PROJ, 40)
                    Gfx.circle(c, p.x, p.y, p.radius, Palette.ENEMY_PROJ)
                    Gfx.circle(c, p.x, p.y, p.radius * 0.45f, Palette.WHITE, 220)
                }
            }
        }
    }
}
