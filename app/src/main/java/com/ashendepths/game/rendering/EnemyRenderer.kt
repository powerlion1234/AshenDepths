package com.ashendepths.game.rendering

import android.graphics.Canvas
import com.ashendepths.game.bosses.Boss
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.St
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Enemy and boss drawing: simple readable shapes with colour/pose telegraphs. */
class EnemyRenderer {

    private fun col(en: Enemy, base: Int): Int =
        if (en.hitFlash > 0f) Palette.WHITE else Gfx.mix(base, Palette.ENEMY_WARN, en.telegraph * 0.75f)

    fun drawShadow(c: Canvas, en: Enemy, a: Float) {
        val k = if (en.state == St.DEAD) 1f - en.deathT / Enemy.DEATH_MS else 1f
        val off = if (en.flying) 20f else en.radius * 0.6f
        Gfx.ellipse(c, en.ix(a), en.iy(a) + off, en.radius * 2.4f * k, en.radius * (if (en.flying) 0.7f else 1.0f) * k, Palette.BLACK, if (en.flying) 45 else 70)
    }

    fun draw(c: Canvas, en: Enemy, a: Float, t: Float) {
        val x = en.ix(a)
        val y = en.iy(a)
        var scale = 1f
        var alpha = 255
        if (en.state == St.DEAD) { val k = en.deathT / Enemy.DEATH_MS; scale = 1f - 0.5f * k; alpha = (255 * (1f - k)).toInt() }
        if (en.type == EnemyType.IRON_SENTINEL && en.telegraph > 0f) {
            Gfx.circle(c, x, y, 95f, Palette.ENEMY_WARN, (20 + 50 * en.telegraph).toInt())
            Gfx.ring(c, x, y, 95f, Palette.ENEMY_WARN, 160, 2f)
        }
        c.save()
        c.translate(x, y)
        c.scale(scale, scale)
        when (en.type) {
            EnemyType.ASH_CRAWLER -> crawler(c, en)
            EnemyType.HOLLOW_GUARD -> guard(c, en)
            EnemyType.THORN_STALKER -> stalker(c, en)
            EnemyType.SPORE_CASTER -> caster(c, en)
            EnemyType.IRON_SENTINEL -> sentinel(c, en, t)
            EnemyType.EMBER_DRONE -> drone(c, en)
        }
        c.restore()
        if (alpha < 255) Gfx.circle(c, x, y, en.radius + 4f, Palette.FLOOR, 255 - alpha)
        if (en.state != St.DEAD) {
            if (en.elite) {
                Gfx.ring(c, x, y, en.radius + 6f, Palette.FRAGMENT, 210, 2f)
                Gfx.tri(c, x - 7f, y - en.radius - 6f, x - 4f, y - en.radius - 14f, x - 1f, y - en.radius - 6f, Palette.FRAGMENT)
                Gfx.tri(c, x - 3f, y - en.radius - 6f, x, y - en.radius - 16f, x + 3f, y - en.radius - 6f, Palette.FRAGMENT)
                Gfx.tri(c, x + 1f, y - en.radius - 6f, x + 4f, y - en.radius - 14f, x + 7f, y - en.radius - 6f, Palette.FRAGMENT)
            }
            if (en.hp < en.maxHp) {
                val w = 28f
                Gfx.rect(c, x - w / 2f, y - en.radius - 12f, w, 3f, Palette.BLACK, 150)
                Gfx.rect(c, x - w / 2f, y - en.radius - 12f, w * (en.hp / en.maxHp), 3f, Palette.HEALTH)
            }
            if (en.state == St.DETECT) Gfx.text(c, "!", x, y - en.radius - 12f, 16f, Palette.ENEMY_WARN, isBold = true)
        }
    }

    private fun crawler(c: Canvas, en: Enemy) {
        c.rotate(en.facing * 57.2958f)
        val body = col(en, Palette.c(0x66645A))
        val dark = col(en, Palette.c(0x34332F))
        val tele = en.telegraph
        val stretch = if (en.state == St.ATTACK) 1.25f else 1f - 0.1f * tele
        val bob = if (en.moving) 1f else 0.5f
        for (k in 0 until 4) {
            val sx = if (k < 2) -5f else 6f
            val sw = if (en.moving) sin(en.animT * 0.02f + k * 1.6f) * 3f else 0f
            val side = if (k % 2 == 0) -1f else 1f
            Gfx.line(c, sx, side * 4f, sx + sw, side * (12f + bob), dark, 255, 2.4f)
        }
        Gfx.ellipse(c, 0f, 0f, 27f * stretch, 19f, body)
        Gfx.ellipse(c, -3f, 0f, 14f, 10f, dark, 140)
        Gfx.circle(c, 14f - 6f * tele, 0f, 8f, body)
        Gfx.circle(c, 18f - 6f * tele, -3f, 1.8f, Palette.c(0xE49B54))
        Gfx.circle(c, 18f - 6f * tele, 3f, 1.8f, Palette.c(0xE49B54))
        if (tele > 0f) Gfx.line(c, 22f, 0f, 22f + 60f * tele, 0f, Palette.ENEMY_WARN, (90 * tele).toInt(), 6f)
    }

    private fun guard(c: Canvas, en: Enemy) {
        c.rotate(en.facing * 57.2958f)
        val armor = col(en, Palette.c(0x666D70))
        val dark = col(en, Palette.c(0x41494D))
        val tele = en.telegraph
        val sx = 16f + 5f * tele
        Gfx.rrect(c, -12f, -15f, 24f, 30f, 6f, armor)
        Gfx.rect(c, -12f, -15f, 24f, 3f, Palette.WHITE, 40)
        if (en.state == St.ATTACK) {
            Gfx.line(c, 8f, 9f, 36f, 0f, dark, 255, 5f)
            Gfx.circle(c, 36f, 0f, 5.5f, dark)
        } else Gfx.line(c, 6f, 10f, 14f, 8f, dark, 255, 4f)
        Gfx.circle(c, 3f, 0f, 8.5f, col(en, Palette.c(0x7C8486)))
        Gfx.rect(c, 8f, -1.5f, 5f, 3f, Palette.c(0xC68A55))
        Gfx.rrect(c, sx - 7.5f, -11f, 15f, 22f, 3f, dark)
        Gfx.rect(c, sx - 7.5f, -11f, 15f, 3f, Palette.WHITE, 45)
        Gfx.line(c, sx, -8f, sx, 8f, Palette.BLACK, 70, 1.5f)
    }

    private fun stalker(c: Canvas, en: Enemy) {
        c.rotate(en.facing * 57.2958f)
        val body = col(en, Palette.c(0x4F5A3D))
        val dark = col(en, Palette.c(0x2E3624))
        val crouch = 1f - 0.2f * en.telegraph
        for (k in 0 until 4) {
            val ang = if (k < 2) 0.9f else 2.2f
            val s = if (k % 2 == 0) 1f else -1f
            val sw = if (en.moving) sin(en.animT * 0.02f + k * 1.5f) * 0.3f else 0f
            Gfx.line(c, 0f, 0f, cos(ang + sw) * 12f, s * sin(ang + sw) * 12f, dark, 255, 2.4f)
        }
        Gfx.ellipse(c, 0f, 0f, 23f, 18f * crouch, body)
        for (k in -2..2) Gfx.circle(c, -7f - kotlin.math.abs(k).toFloat(), k * 3.5f, 4f, col(en, Palette.c(0x87945D)))
        Gfx.circle(c, 10f, 0f, 5.5f, body)
        Gfx.circle(c, 12f, -2.5f, 1.6f, Palette.c(0xD7B86C))
        Gfx.circle(c, 12f, 2.5f, 1.6f, Palette.c(0xD7B86C))
    }

    private fun caster(c: Canvas, en: Enemy) {
        val bob = sin(en.animT * 0.004f) * 3f
        c.translate(0f, bob)
        val tele = en.telegraph
        Gfx.circle(c, 0f, 0f, 14f, col(en, Palette.c(0x65764F)))
        Gfx.ellipse(c, 0f, -10f, 30f, 19f, col(en, Palette.c(0xA2A96D)))
        Gfx.circle(c, -4f, -10f, 2f, Palette.BLACK, 150)
        Gfx.circle(c, 4f, -10f, 2f, Palette.BLACK, 150)
        for (k in 0 until 3) {
            val a = en.animT * 0.003f + k * 2.0944f
            val rr = 22f * (1f - 0.55f * tele)
            Gfx.circle(c, cos(a) * rr, sin(a) * rr * 0.7f, 4f, Palette.c(0xD0CF91))
        }
        if (tele > 0f) {
            Gfx.circle(c, cos(en.facing) * 20f, sin(en.facing) * 20f, 4f + 9f * tele, Palette.ENEMY_PROJ, (80 + 120 * tele).toInt())
        }
    }

    private fun sentinel(c: Canvas, en: Enemy, t: Float) {
        val tele = en.telegraph
        val armor = col(en, Palette.c(0x555A5B))
        val hi = col(en, Palette.c(0x85877E))
        val lift = 12f * tele
        Gfx.rrect(c, -29f, -10f - lift, 13f, 22f, 3f, armor)
        Gfx.rrect(c, 16f, -10f - lift, 13f, 22f, 3f, armor)
        Gfx.rect(c, -29f, -10f - lift, 13f, 3f, hi); Gfx.rect(c, 16f, -10f - lift, 13f, 3f, hi)
        Gfx.rrect(c, -16f, -19f, 32f, 38f, 5f, armor)
        Gfx.rect(c, -16f, -19f, 32f, 4f, hi)
        Gfx.rrect(c, -8f, -26f, 16f, 10f, 3f, col(en, Palette.c(0x6A6F6E)))
        Gfx.circle(c, 0f, 2f, 8f + 3f * tele, if (en.hitFlash > 0f) Palette.WHITE else Palette.HOT, (170 + 60 * sin(t * 4f)).toInt())
        Gfx.circle(c, 0f, 2f, 4f, Palette.CORE_INNER)
    }

    private fun drone(c: Canvas, en: Enemy) {
        val bob = sin(en.animT * 0.006f) * 4f
        c.translate(0f, bob - 8f)
        val tele = en.telegraph
        val body = col(en, Palette.c(0x77746A))
        for (k in 0 until 4) {
            val a = en.animT * 0.02f + k * 1.5708f
            Gfx.line(c, cos(a) * 4f, sin(a) * 4f, cos(a) * 15f, sin(a) * 15f, Palette.c(0x5A584F), 255, 3f)
        }
        Gfx.circle(c, 0f, 0f, 11f, body)
        Gfx.ring(c, 0f, 0f, 11f, Palette.c(0x4B493F), 255, 2f)
        Gfx.circle(c, 0f, 0f, 4f + 3f * tele, if (en.hitFlash > 0f) Palette.WHITE else Palette.HEAT)
        if (tele > 0f) Gfx.line(c, 0f, 0f, cos(en.facing) * 40f * tele, sin(en.facing) * 40f * tele, Palette.ENEMY_WARN, 120, 2f)
    }

    // ------------------------------------------------------------------ bosses
    fun drawBossShadow(c: Canvas, b: Boss, a: Float) {
        val k = if (b.dying) 1f - b.deathT / Boss.DEATH_MS else 1f
        Gfx.ellipse(c, b.ix(a), b.iy(a) + b.radius * 0.7f, b.radius * 2.4f * k, b.radius * 0.9f * k, Palette.BLACK, 75)
    }

    fun drawBoss(c: Canvas, b: Boss, a: Float, t: Float) {
        val x = b.ix(a)
        val y = b.iy(a)
        val tele = b.telegraph
        if (b.key == "WARDEN" && b.state == 3 && b.stateT < 700f) {
            Gfx.line(c, x, y, x + cos(b.lockAngle) * 240f, y + sin(b.lockAngle) * 240f, Palette.ENEMY_WARN, (40 + 60 * tele).toInt(), 40f)
        }
        var scale = 1f
        var fade = if (b.untargetable) 0.25f else 1f
        if (b.dying) { val k = b.deathT / Boss.DEATH_MS; scale = 1f - 0.3f * k; fade = 1f - k }
        c.save()
        c.translate(x, y)
        c.scale(scale, scale)
        val f = (255 * fade).toInt()
        when (b.key) {
            "WARDEN" -> {
                val up = if (b.state == 1) 30f * tele else 0f
                Gfx.rrect(c, -58f, -30f - up, 18f, 52f, 6f, Palette.c(0x555D5A), f); Gfx.rrect(c, 40f, -30f - up, 18f, 52f, 6f, Palette.c(0x555D5A), f)
                Gfx.rrect(c, -38f, -46f, 76f, 92f, 10f, Palette.c(0x555D5A), f)
                Gfx.rect(c, -38f, -46f, 76f, 5f, Palette.WHITE, (40 * fade).toInt())
                Gfx.circle(c, -34f, -34f, 18f, Palette.c(0x666E6A), f); Gfx.circle(c, 34f, -34f, 18f, Palette.c(0x666E6A), f)
                Gfx.circle(c, 0f, -40f, 16f, Palette.c(0x7C8486), f)
                Gfx.rect(c, -7f, -42f, 14f, 4f, Palette.ENEMY_WARN, f)
                Gfx.circle(c, 0f, -4f, 11f, Palette.CORE, f); Gfx.circle(c, 0f, -4f, 5f, Palette.CORE_INNER, f)
                if (b.state == 2) Gfx.line(c, 38f, -10f, 38f + cos(b.facing) * 50f, -10f + sin(b.facing) * 50f, Palette.c(0x41494D), f, 10f)
            }
            "ROOT_MOTHER" -> {
                for (k in 0 until 4) {
                    val ang = k * 1.5708f + 0.785f
                    val sway = sin(t * 1.2f + k) * 8f
                    Gfx.line(c, 0f, 0f, cos(ang) * 78f + sway, sin(ang) * 78f, Palette.c(0x51483A), f, 12f)
                    Gfx.line(c, cos(ang) * 78f + sway, sin(ang) * 78f, cos(ang) * 96f + sway * 1.5f, sin(ang) * 100f, Palette.c(0x3F382C), f, 7f)
                }
                Gfx.circle(c, 0f, 0f, 46f, Palette.c(0x3E4A36), f)
                for (k in 0 until 8) {
                    val ang = k * 0.785f + t * 0.3f
                    val rr = 34f * (1f + 0.3f * tele)
                    Gfx.circle(c, cos(ang) * rr, sin(ang) * rr, 13f, Palette.c(0x647E50), f)
                    Gfx.circle(c, cos(ang) * rr, sin(ang) * rr, 6f, Palette.c(0xA2B875), f)
                }
                Gfx.circle(c, 0f, 0f, 20f, Palette.CORE, f); Gfx.circle(c, 0f, 0f, 9f, Palette.CORE_INNER, f)
            }
            "FORGE_TITAN" -> {
                val lift = if (b.state == 1) 26f * tele else 0f
                Gfx.rrect(c, -78f, -36f - lift, 26f, 68f, 6f, Palette.c(0x555A5B), f); Gfx.rrect(c, 52f, -36f - lift, 26f, 68f, 6f, Palette.c(0x555A5B), f)
                Gfx.rrect(c, -52f, -56f, 104f, 112f, 12f, Palette.c(0x62615B), f)
                Gfx.rect(c, -52f, -56f, 104f, 6f, Palette.c(0x85877E), f)
                for (k in -2..2) Gfx.rect(c, k * 18f - 4f, -66f, 8f, 12f, Palette.c(0x484848), f)
                val pulse = 0.5f + 0.5f * sin(t * 3f)
                Gfx.circle(c, 0f, 0f, 20f + 4f * tele, Palette.HOT, (f * (0.7f + 0.3f * pulse)).toInt())
                Gfx.circle(c, 0f, 0f, 9f, Palette.CORE_INNER, f)
            }
            "HOLLOW_KING" -> {
                Gfx.tri(c, -34f, 36f, 34f, 36f, 0f, -14f, Palette.c(0x2F3044), f)
                Gfx.ellipse(c, 0f, 4f, 46f, 72f, Palette.c(0x4E5064), f)
                Gfx.circle(c, 0f, -26f, 13f, Palette.c(0x23242F), f)
                Gfx.circle(c, -4f, -27f, 2f, Palette.CRYSTAL, f); Gfx.circle(c, 4f, -27f, 2f, Palette.CRYSTAL, f)
                for (k in 0 until 5) {
                    val ang = b.animT * 0.002f + k * 1.2566f
                    Gfx.tri(c, cos(ang) * 28f - 4f, -46f + sin(ang) * 6f + 8f, cos(ang) * 28f, -46f + sin(ang) * 6f - 8f, cos(ang) * 28f + 4f, -46f + sin(ang) * 6f + 8f, Palette.CRYSTAL, f)
                }
                Gfx.quad(c, 0f, -4f, 6f, 6f, 0f, 16f, -6f, 6f, Palette.CRYSTAL, f)
            }
            else -> { // LAST_EMBER
                val pulse = 1f + 0.1f * sin(t * 4f) + 0.2f * tele
                for (k in 0 until 6) {
                    val ang = t * 0.8f + k * 1.0472f
                    Gfx.tri(c, cos(ang) * 30f * pulse, sin(ang) * 30f * pulse, cos(ang + 0.25f) * 46f, sin(ang + 0.25f) * 46f, cos(ang - 0.25f) * 46f, sin(ang - 0.25f) * 46f, Palette.CORE, (140 * fade).toInt())
                }
                Gfx.circle(c, 0f, 0f, 34f * pulse, Palette.PARTICLE_A, (210 * fade).toInt())
                Gfx.circle(c, 0f, 0f, 22f * pulse, Palette.HEAT, f)
                Gfx.circle(c, 0f, 0f, 11f * pulse, Palette.CORE_INNER, f)
                if (tele > 0f) Gfx.ring(c, 0f, 0f, 42f + 18f * tele, Palette.WHITE, (180 * tele).toInt(), 2f)
            }
        }
        if (b.flashT > 0f) Gfx.circle(c, 0f, 0f, b.radius + 6f, Palette.WHITE, 110)
        c.restore()
    }
}
