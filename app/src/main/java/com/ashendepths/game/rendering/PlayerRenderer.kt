package com.ashendepths.game.rendering

import android.graphics.Canvas
import com.ashendepths.game.entities.Player
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** The Wanderer: ash-grey cloak, glowing energy core, readable from above. */
class PlayerRenderer {

    fun drawShadow(c: Canvas, p: Player, a: Float) {
        val s = p.deathScale
        Gfx.ellipse(c, p.ix(a), p.iy(a) + 7f, 30f * s, 12f * s, Palette.BLACK, 65)
    }

    fun draw(c: Canvas, p: Player, a: Float, t: Float) {
        val x = p.ix(a)
        val bob = if (p.moving && !p.dodging) sin(p.walkT * 0.0209f) * 1f else sin(p.animT * 0.00524f) * 1f // idle 1200 ms, walk 300 ms
        val y = p.iy(a) + bob
        var scale = p.deathScale
        var alpha = 255
        if (p.dodging) { scale *= 0.9f; alpha = 190 }
        if (p.invulT > 0f && !p.dodging && ((p.invulT / 80f).toInt() % 2 == 0)) alpha = 150
        val flash = p.flashT > 0f
        c.save()
        c.translate(x, y)
        c.scale(scale, scale)
        // cloak stretches backward while dodging
        if (p.dodging) {
            val back = p.facing + 3.1416f
            Gfx.line(c, 0f, 0f, cos(back) * 20f, sin(back) * 20f, Palette.CLOAK_SHADOW, 140, 22f)
        }
        // feet (two alternating positions)
        if (p.moving) {
            val ph = sin(p.walkT * 0.02094f)
            Gfx.ellipse(c, -5f, 12f + ph * 3f, 7f, 5f, Palette.CLOAK_SHADOW, alpha)
            Gfx.ellipse(c, 5f, 12f - ph * 3f, 7f, 5f, Palette.CLOAK_SHADOW, alpha)
        } else {
            Gfx.ellipse(c, -5f, 12f, 7f, 5f, Palette.CLOAK_SHADOW, alpha)
            Gfx.ellipse(c, 5f, 12f, 7f, 5f, Palette.CLOAK_SHADOW, alpha)
        }
        val sway = if (p.moving) sin(p.walkT * 0.02094f) * 3f * 0.0175f else 0f
        c.rotate(sway * 57.3f)
        val shadowC = if (flash) Palette.WHITE else Palette.CLOAK_SHADOW
        val mainC = if (flash) Palette.WHITE else Palette.CLOAK
        val hiC = if (flash) Palette.WHITE else Palette.CLOAK_HI
        Gfx.circle(c, 0f, 1f, 16f, shadowC, alpha)                // cloak radius 16
        Gfx.circle(c, 0f, 0f, 14f, mainC, alpha)                  // body radius 14
        Gfx.arc(c, 0f, 0f, 11f, 3.6f, 1.6f, hiC, alpha, 2.5f, false) // cloak highlight
        // hood pointing in facing direction
        val hx = cos(p.facing) * 7f
        val hy = sin(p.facing) * 7f
        Gfx.circle(c, hx, hy - 2f, 6f, Gfx.mix(mainC, Palette.BLACK, 0.25f), alpha)
        // core at (0, -8), brightness varies 8%
        val core = 1f + 0.08f * sin(p.animT * 0.00524f) + (if (p.coreBoost > 0f) 0.5f * (p.coreBoost / 500f) else 0f)
        val ca = (alpha * core).toInt().coerceAtMost(255)
        Gfx.circle(c, 0f, -8f, 5f * (1f + (if (p.coreBoost > 0f) 0.5f else 0f)), Palette.CORE, ca)
        Gfx.circle(c, 0f, -8f, 2.6f, Palette.CORE_INNER, ca)
        c.restore()
    }

    /** Blade arc / spear thrust / hammer smash, drawn in world space during the 220 ms attack animation. */
    fun drawAttack(c: Canvas, p: Player) {
        if (p.attackT < 0f || p.dying) return
        val w = p.weapon
        val prog = (p.attackT / w.animMs).coerceIn(0f, 1f)
        val fade = ((1f - prog) * 230f + 25f).toInt().coerceIn(0, 255)
        val arc = w.arcDeg * 0.0174533f
        if (w.line) {
            val len = w.range * (0.35f + 0.65f * kotlin.math.min(1f, prog * 2.2f))
            val ex = p.x + cos(p.facing) * (len + 10f)
            val ey = p.y + sin(p.facing) * (len + 10f)
            Gfx.line(c, p.x + cos(p.facing) * 8f, p.y + sin(p.facing) * 8f, ex, ey, Palette.PLAYER_PROJ, fade, 5f)
            Gfx.line(c, p.x + cos(p.facing) * 8f, p.y + sin(p.facing) * 8f, ex, ey, Palette.WHITE, fade / 2, 2f)
        } else {
            val start = p.facing - arc / 2f
            val sweep = arc * kotlin.math.min(1f, prog * 2.2f)
            val r = w.range * 0.8f + 6f
            Gfx.arc(c, p.x, p.y, r, start, sweep, Palette.PLAYER_PROJ, fade, if (w.knockback > 200f) 11f else 7f, false)
            Gfx.arc(c, p.x, p.y, r, start, sweep, Palette.WHITE, fade / 2, 2.5f, false)
            val ang = start + sweep
            Gfx.circle(c, p.x + cos(ang) * r, p.y + sin(ang) * r, 3f, Palette.WHITE, fade)
        }
    }
}
