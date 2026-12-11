package com.ashendepths.game.engine

import android.graphics.Canvas
import com.ashendepths.game.effects.ParticleSystem
import com.ashendepths.game.enemies.AshCrawler
import com.ashendepths.game.entities.Player
import com.ashendepths.game.rendering.Gfx
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.world.Room
import com.ashendepths.game.world.RoomFactory
import kotlin.math.cos
import kotlin.math.sin

/** Animated background for the title screen: slow-walking Wanderer, distant Ash Crawlers, drifting ash and a glowing core. */
class TitleScene {
    val room: Room = RoomFactory.create(0)
    val player = Player()
    val crawlers = arrayOf(AshCrawler(250f, 500f), AshCrawler(620f, 330f))
    private val particles = ParticleSystem(80)
    private var t = 0f
    private var spawnT = 0f

    init {
        player.x = 400f; player.y = 410f; player.savePrev()
        player.facing = 0f
    }

    fun update(dt: Float) {
        t += dt
        val dir = if (((t / 5f).toInt() % 2) == 0) 0.3f else -0.3f
        player.update(dt, dir, 0f, room)
        for (i in crawlers.indices) {
            val cr = crawlers[i]
            cr.savePrev()
            val base = if (i == 0) 250f else 620f
            cr.x = base + sin(t * 0.5f + i * 2f) * 70f
            cr.facing = if (cos(t * 0.5f + i * 2f) > 0f) 0f else 3.1416f
            cr.moving = true
            cr.animT += dt * 1000f
        }
        spawnT += dt
        if (spawnT > 0.15f) {
            spawnT = 0f
            particles.emit((t * 53f) % 760f + 20f, 760f, 1, 10f, 30f, 3500f, Palette.ASH, Palette.PARTICLE_B, 2f)
        }
        particles.update(dt)
        for (p in particles.pool.items) if (p.active) p.vy -= 12f * dt
    }

    fun drawParticles(c: Canvas) {
        for (p in particles.pool.items) {
            if (!p.active) continue
            Gfx.circle(c, p.x, p.y, p.size, p.color, (160 * (p.life / p.maxLife)).toInt())
        }
    }
}
