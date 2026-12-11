package com.ashendepths.game.rendering

import android.graphics.Canvas
import com.ashendepths.game.combat.AreaKind
import com.ashendepths.game.engine.GameEngine
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Telegraph areas, rings, pooled particles and floating damage numbers. */
class EffectRenderer(private val e: GameEngine) {

    fun drawAreas(c: Canvas, t: Float) {
        for (a in e.areas) {
            when (a.kind) {
                AreaKind.POISON -> {
                    val k = 1f - a.t / a.dur
                    Gfx.circle(c, a.x, a.y, a.r, a.color, (55 * k + 25).toInt())
                    Gfx.ring(c, a.x, a.y, a.r, a.color, (120 * k).toInt() + 30, 2f)
                    for (i in 0 until 4) Gfx.circle(c, a.x + cos(t * 1.5f + i * 1.7f) * a.r * 0.5f, a.y + sin(t * 1.2f + i * 2.3f) * a.r * 0.5f, 2.5f, a.color, 140)
                }
                AreaKind.WAVE -> {
                    if (a.t < a.warn) {
                        Gfx.ring(c, a.x, a.y, a.r, Palette.ENEMY_WARN, (40 + 40 * sin(t * 12f)).toInt(), 2f)
                    } else {
                        val cur = a.speed * (a.t - a.warn) / 1000f
                        Gfx.ring(c, a.x, a.y, cur, Palette.ENEMY_WARN, 230, a.thick)
                        Gfx.ring(c, a.x, a.y, cur, Palette.CORE_INNER, 180, 3f)
                    }
                }
                AreaKind.BLAST -> {
                    if (!a.fired) {
                        val k = min(1f, a.t / a.warn)
                        Gfx.circle(c, a.x, a.y, a.r, Palette.ENEMY_WARN, (25 + 70 * k).toInt())
                        Gfx.ring(c, a.x, a.y, a.r, Palette.ENEMY_WARN, 190, 2f)
                        Gfx.circle(c, a.x, a.y, a.r * k, Palette.ENEMY_WARN, 60)
                    }
                }
                AreaKind.SWEEP -> {
                    if (!a.fired) {
                        val k = min(1f, a.t / a.warn)
                        Gfx.arc(c, a.x, a.y, a.r, a.angle - a.arc, a.arc * 2f, Palette.ENEMY_WARN, (25 + 80 * k).toInt(), 0f, true)
                        Gfx.arc(c, a.x, a.y, a.r * k, a.angle - a.arc, a.arc * 2f, Palette.ENEMY_WARN, 70, 0f, true)
                    } else {
                        Gfx.arc(c, a.x, a.y, a.r, a.angle - a.arc, a.arc * 2f, Palette.WHITE, 90, 0f, true)
                    }
                }
                AreaKind.BEAM -> {
                    val ex = a.x + cos(a.angle) * a.r
                    val ey = a.y + sin(a.angle) * a.r
                    if (a.t < a.warn) {
                        Gfx.line(c, a.x, a.y, ex, ey, Palette.ENEMY_WARN, (60 + 60 * sin(t * 14f)).toInt(), 4f)
                    } else {
                        Gfx.line(c, a.x, a.y, ex, ey, Palette.HOT, 200, a.thick)
                        Gfx.line(c, a.x, a.y, ex, ey, Palette.HEAT, 230, a.thick * 0.55f)
                        Gfx.line(c, a.x, a.y, ex, ey, Palette.CORE_INNER, 255, a.thick * 0.2f)
                    }
                }
            }
        }
    }

    fun drawRings(c: Canvas) {
        for (r in e.rings) {
            val k = r.t / r.durMs
            val ease = 1f - (1f - k) * (1f - k)
            Gfx.ring(c, r.x, r.y, r.maxR * ease, r.color, ((1f - k) * 220f).toInt().coerceIn(0, 255), 5f * (1f - k) + 1f)
            Gfx.circle(c, r.x, r.y, r.maxR * ease, r.color, ((1f - k) * 30f).toInt().coerceIn(0, 255))
        }
    }

    fun drawParticles(c: Canvas) {
        val items = e.particles.pool.items
        for (i in items.indices) {
            val p = items[i]
            if (!p.active) continue
            val k = p.life / p.maxLife
            Gfx.circle(c, p.x, p.y, p.size * (0.4f + 0.6f * k), p.color, (255 * k).toInt())
        }
    }

    fun drawDamageTexts(c: Canvas) {
        val items = e.texts.items
        for (i in items.indices) {
            val d = items[i]
            if (!d.active) continue
            val k = d.t / 650f
            val y = d.y - 26f * k
            val a = ((1f - k) * 255f).toInt().coerceIn(0, 255)
            if (d.special) Gfx.text(c, d.text, d.x, y, 18f, Palette.HEAL, isBold = true, alpha = a)
            else Gfx.text(c, d.text, d.x, y, 14f, Palette.UI_TEXT, isBold = true, alpha = a)
        }
    }
}
