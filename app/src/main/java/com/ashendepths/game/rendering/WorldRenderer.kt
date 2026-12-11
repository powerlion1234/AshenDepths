package com.ashendepths.game.rendering

import android.graphics.Canvas
import com.ashendepths.game.world.Door
import com.ashendepths.game.world.DoorKind
import com.ashendepths.game.world.HazardKind
import com.ashendepths.game.world.IKind
import com.ashendepths.game.world.Room
import kotlin.math.cos
import kotlin.math.sin

/** Floor, decoration, shadows, walls, obstacles, doors, environmental objects and hazards (draw order 1-7). */
class WorldRenderer {

    fun drawRoom(c: Canvas, room: Room, t: Float, quality: Int) {
        val st = room.style
        // 2. floor
        if (room.circular) {
            Gfx.circle(c, 400f, 400f, 400f, st.floor)
            Gfx.ring(c, 400f, 400f, 360f, st.dark, 110, 60f)
        } else {
            Gfx.rect(c, 0f, 0f, 800f, 800f, st.floor)
            Gfx.rect(c, 40f, 40f, 720f, 30f, st.dark, 90)
            Gfx.rect(c, 40f, 730f, 720f, 30f, st.dark, 90)
            Gfx.rect(c, 40f, 70f, 30f, 660f, st.dark, 90)
            Gfx.rect(c, 730f, 70f, 30f, 660f, st.dark, 90)
        }
        // 3. floor decoration (static arrays, never regenerated)
        val m = room.marks
        var i = 0
        while (i < m.size) {
            if (m[i + 4] == 0f) Gfx.ellipse(c, m[i], m[i + 1], m[i + 2], m[i + 3], st.dark, 130)
            else Gfx.ellipse(c, m[i], m[i + 1], m[i + 2] * 0.8f, m[i + 3] * 0.8f, st.wallHi, 28)
            i += 5
        }
        Gfx.lines(c, room.cracks, Palette.BLACK, 120, 1.4f)
        val d = room.debris
        i = 0
        while (i < d.size) {
            c.save(); c.translate(d[i], d[i + 1]); c.rotate(d[i + 3] * 57.3f)
            Gfx.rect(c, -d[i + 2] / 2f, -d[i + 2] / 3f, d[i + 2], d[i + 2] * 0.66f, st.wall, 200)
            Gfx.rect(c, -d[i + 2] / 2f, -d[i + 2] / 3f, d[i + 2], 1.5f, st.wallHi, 200)
            c.restore()
            i += 4
        }
        drawProps(c, room, t)
        // 4. environmental shadows
        for (o in room.obstacles) Gfx.rect(c, o.rect.x + 5f, o.rect.y + 8f, o.rect.w, o.rect.h, Palette.BLACK, 70)
        for (cr in room.crates) if (cr.alive) Gfx.rect(c, cr.rect.x + 4f, cr.rect.y + 6f, 30f, 30f, Palette.BLACK, 70)
        // 5. walls and obstacles
        drawWalls(c, room)
        for (dr in room.doors) drawDoor(c, room, dr, t)
        for (o in room.obstacles) drawObstacle(c, room, o.rect.x, o.rect.y, o.rect.w, o.rect.h, o.style)
        for (cr in room.crates) if (cr.alive) drawCrate(c, cr.rect.x, cr.rect.y, cr.flash > 0f)
        // 6. environmental objects
        val core = room.core
        if (core != null) drawHeart(c, core.x, core.y, core.r, t)
        for (it in room.interactables) drawInteractable(c, room, it.kind, it.x, it.y, it.used, it.anim)
        for (h in room.hints) Gfx.text(c, h.text, h.x, h.y, 12f, Palette.UI_SECONDARY, alpha = 150)
        // 7. ground hazards
        for (h in room.hazards) drawHazard(c, room, h, t)
        // ambient ash (first thing dropped on low performance)
        if (quality < 3) {
            val a = room.ambient
            val n = if (quality >= 2) 8 else if (quality == 1) 16 else 32
            for (k in 0 until n) {
                val x = ((a[k * 4] + t * a[k * 4 + 2]) % 800f + 800f) % 800f
                val y = ((a[k * 4 + 1] - t * a[k * 4 + 2] * 0.5f + 800f * 10f) % 800f + 800f) % 800f
                Gfx.circle(c, x, y, a[k * 4 + 3], st.accent, 70)
            }
        }
    }

    private fun drawProps(c: Canvas, room: Room, t: Float) {
        val st = room.style
        val p = room.decor
        val r = if (room.region > 3) 3 else room.region
        var i = 0
        while (i < p.size) {
            val x = p[i]; val y = p[i + 1]; val type = p[i + 2].toInt(); val s = p[i + 3]
            when (r) {
                0 -> when (type) {
                    0 -> { Gfx.ellipse(c, x, y, 22f * s, 10f * s, st.accent, 60); Gfx.ellipse(c, x + 4f, y - 2f, 12f * s, 6f * s, st.accent, 70) }
                    1 -> { Gfx.line(c, x, y, x, y - 16f * s, st.accent2, 255, 2.5f); Gfx.circle(c, x, y - 17f * s, 3f * s, Palette.CORE, 90 + (30 * sin(t * 2f + x)).toInt()) }
                    else -> { Gfx.rect(c, x, y, 7f * s, 5f * s, st.wall, 230); Gfx.rect(c, x + 6f, y + 3f, 6f * s, 4f * s, st.wallHi, 200); Gfx.rect(c, x - 5f, y + 5f, 5f * s, 4f, st.wall, 220) }
                }
                1 -> when (type) {
                    0 -> { Gfx.rect(c, x - 1f, y - 5f * s, 2.4f, 6f * s, st.accent, 255); Gfx.circle(c, x, y - 7f * s, 4.5f * s, st.accent2, 200); Gfx.circle(c, x, y - 7f * s, 9f * s, st.accent2, 22 + (10 * sin(t * 2.2f + x)).toInt()) }
                    1 -> { Gfx.line(c, x, y, x + 14f * s, y - 6f, Palette.c(0x51483A), 255, 3f); Gfx.line(c, x + 14f * s, y - 6f, x + 22f * s, y + 2f, Palette.c(0x51483A), 255, 2f) }
                    else -> { Gfx.ellipse(c, x, y, 12f * s, 6f * s, st.accent, 210); Gfx.ellipse(c, x + 6f, y - 3f, 10f * s, 5f * s, st.accent, 170); Gfx.ellipse(c, x - 5f, y - 2f, 9f * s, 5f * s, st.accent2, 120) }
                }
                2 -> when (type) {
                    0 -> { Gfx.rect(c, x, y, 40f * s, 6f, st.wall, 230); Gfx.rect(c, x, y, 40f * s, 2f, st.wallHi, 200) }
                    1 -> { Gfx.ring(c, x, y, 10f * s, st.wallHi, 190, 3f); Gfx.circle(c, x, y, 3f, st.wall, 255); Gfx.line(c, x - 12f * s, y, x + 12f * s, y, st.wallHi, 150, 2f) }
                    else -> Gfx.ellipse(c, x, y, 16f * s, 7f * s, st.accent, 40 + (25 * sin(t * 3f + y)).toInt())
                }
                else -> when (type) {
                    0 -> Gfx.tri(c, x, y - 12f * s, x - 5f * s, y + 3f, x + 5f * s, y + 3f, st.accent, 220)
                    1 -> { Gfx.line(c, x - 18f * s, y, x + 18f * s, y, st.accent, 70, 2f); val u = (t * 0.5f + x * 0.01f) % 1f; Gfx.circle(c, x - 18f * s + 36f * s * u, y, 2.5f, st.accent2, 180) }
                    else -> { Gfx.ring(c, x, y, 13f * s, st.accent2, 50 + (20 * sin(t * 2f + x)).toInt(), 1.6f); Gfx.ring(c, x, y, 7f * s, st.accent2, 40, 1.2f) }
                }
            }
            i += 4
        }
    }

    private fun drawWalls(c: Canvas, room: Room) {
        val st = room.style
        if (room.circular) {
            Gfx.ring(c, 400f, 400f, 424f, st.wall, 255, 48f)
            Gfx.ring(c, 400f, 400f, 401f, st.wallHi, 255, 4f)
            return
        }
        for (w in room.wallRects) {
            Gfx.rect(c, w.x, w.y, w.w, w.h, st.wall)
            if (w.w > w.h) {
                if (w.y < 400f) { Gfx.rect(c, w.x, w.b - 5f, w.w, 5f, st.wallHi); Gfx.rect(c, w.x, w.b, w.w, 7f, Palette.BLACK, 60) }
                else Gfx.rect(c, w.x, w.y, w.w, 5f, st.wallHi)
            } else {
                if (w.x < 400f) { Gfx.rect(c, w.r - 5f, w.y, 5f, w.h, st.wallHi); Gfx.rect(c, w.r, w.y, 7f, w.h, Palette.BLACK, 60) }
                else Gfx.rect(c, w.x, w.y, 5f, w.h, st.wallHi)
            }
            // stone seams
            var k = 0f
            if (w.w > w.h) while (k < w.w) { Gfx.rect(c, w.x + k, w.y + 6f, 1.5f, w.h - 14f, Palette.BLACK, 45); k += 56f }
            else while (k < w.h) { Gfx.rect(c, w.x + 6f, w.y + k, w.w - 14f, 1.5f, Palette.BLACK, 45); k += 56f }
        }
    }

    private fun drawDoor(c: Canvas, room: Room, d: Door, t: Float) {
        val r = d.rect
        val st = room.style
        val horiz = d.dir == Door.N || d.dir == Door.S
        val tint = when (d.kind) {
            DoorKind.CLEAR, DoorKind.BOSS_LOCK -> Palette.ENEMY_WARN
            DoorKind.GATE -> st.accent2
            DoorKind.FRAGMENT, DoorKind.ACCESS -> Palette.CORE
            else -> st.wallHi
        }
        if (room.circular) return
        // threshold
        Gfx.rect(c, r.x, r.y, r.w, r.h, st.dark, 200)
        val closed = 1f - d.openAmt
        if (closed > 0.01f && d.kind != DoorKind.OPEN) {
            val a = (255 * closed).toInt()
            if (horiz) {
                var x = r.x + 6f
                while (x < r.r) { Gfx.rect(c, x, r.y, 6f, r.h * closed.coerceAtLeast(0.2f), Palette.WALL, a); Gfx.rect(c, x, r.y, 2f, r.h * closed.coerceAtLeast(0.2f), tint, a); x += 14f }
            } else {
                var y = r.y + 6f
                while (y < r.b) { Gfx.rect(c, r.x, y, r.w * closed.coerceAtLeast(0.2f), 6f, Palette.WALL, a); Gfx.rect(c, r.x, y, r.w * closed.coerceAtLeast(0.2f), 2f, tint, a); y += 14f }
            }
            Gfx.circle(c, r.cx, r.cy, 7f, tint, ((110 + 60 * sin(t * 3f)) * closed).toInt().coerceIn(0, 255))
        } else if (d.kind != DoorKind.OPEN) {
            Gfx.rect(c, r.x, r.y, r.w, r.h, tint, 30)
        }
        if (d.flash > 0f) Gfx.rect(c, r.x, r.y, r.w, r.h, Palette.WHITE, (d.flash / 500f * 90f).toInt())
    }

    private fun drawObstacle(c: Canvas, room: Room, x: Float, y: Float, w: Float, h: Float, style: Int) {
        val st = room.style
        val r = if (room.region > 3) 3 else room.region
        val base = when (r) { 0 -> Gfx.mix(st.wall, Palette.BLACK, 0.12f); 1 -> Palette.c(0x51483A); 2 -> Gfx.mix(st.wall, Palette.BLACK, 0.2f); else -> Gfx.mix(st.wall, Palette.BLACK, 0.15f) }
        Gfx.rrect(c, x, y, w, h, 3f, base)
        Gfx.rrect(c, x, y, w, h * 0.35f, 3f, Gfx.mix(base, st.wallHi, 0.55f))
        Gfx.rect(c, x, y + h - 4f, w, 4f, Palette.BLACK, 70)
        when (r) {
            0 -> if (style == 1) { Gfx.rect(c, x + 3f, y + h * 0.5f, w - 6f, 2f, Palette.BLACK, 80); Gfx.rect(c, x + 3f, y + h * 0.7f, w - 6f, 2f, Palette.BLACK, 80) }
                 else Gfx.rect(c, x + w * 0.5f - 1f, y + 4f, 2f, h * 0.5f, Palette.BLACK, 70)
            1 -> { Gfx.circle(c, x + 4f, y + 4f, 6f, st.accent, 220); Gfx.circle(c, x + w - 5f, y + h * 0.4f, 5f, st.accent2, 200); Gfx.circle(c, x + w * 0.5f, y + h - 5f, 5f, st.accent, 220) }
            2 -> { Gfx.circle(c, x + 5f, y + 5f, 1.8f, st.wallHi, 255); Gfx.circle(c, x + w - 5f, y + 5f, 1.8f, st.wallHi, 255)
                   Gfx.rect(c, x + 3f, y + h - 8f, w - 6f, 2f, st.accent, 150) }
            else -> { Gfx.tri(c, x + w * 0.3f, y + 2f, x + w * 0.2f, y - 10f, x + w * 0.45f, y + 2f, st.accent, 230)
                      Gfx.tri(c, x + w * 0.55f, y + 2f, x + w * 0.7f, y - 14f, x + w * 0.8f, y + 2f, st.accent2, 230) }
        }
    }

    private fun drawCrate(c: Canvas, x: Float, y: Float, flash: Boolean) {
        val col = if (flash) Palette.WHITE else Palette.CRATE
        Gfx.rrect(c, x, y, 30f, 30f, 2f, col)
        Gfx.rect(c, x, y, 30f, 4f, Gfx.mix(col, Palette.WHITE, 0.25f))
        Gfx.line(c, x + 3f, y + 3f, x + 27f, y + 27f, Palette.BLACK, 70, 2f)
        Gfx.line(c, x + 27f, y + 3f, x + 3f, y + 27f, Palette.BLACK, 70, 2f)
        Gfx.rrectStroke(c, x + 1f, y + 1f, 28f, 28f, 2f, Palette.BLACK, 90, 1.5f)
    }

    private fun drawHeart(c: Canvas, x: Float, y: Float, r: Float, t: Float) {
        Gfx.circle(c, x, y + 6f, r + 4f, Palette.BLACK, 70)
        Gfx.circle(c, x, y, r, Palette.c(0x3A3550))
        Gfx.ring(c, x, y, r, Palette.c(0x6E6890), 255, 4f)
        val pulse = 0.5f + 0.5f * sin(t * 2f)
        Gfx.circle(c, x, y, r * 0.55f, Palette.CORE, (170 + 60 * pulse).toInt())
        Gfx.circle(c, x, y, r * 0.3f, Palette.CORE_INNER, 255)
    }

    private fun drawInteractable(c: Canvas, room: Room, kind: IKind, x: Float, y: Float, used: Boolean, anim: Float) {
        val st = room.style
        when (kind) {
            IKind.SWITCH -> {
                Gfx.ellipse(c, x, y + 6f, 30f, 12f, Palette.BLACK, 70)
                Gfx.circle(c, x, y, 13f, st.wall); Gfx.ring(c, x, y, 13f, st.wallHi, 255, 2.5f)
                Gfx.circle(c, x, y, 6f, if (used) Palette.CORE else Palette.c(0x3B3F3A), 255)
                if (used) Gfx.circle(c, x, y, 14f, Palette.CORE, 40)
            }
            IKind.CHECKPOINT -> {
                Gfx.ellipse(c, x, y + 10f, 34f, 12f, Palette.BLACK, 70)
                Gfx.rrect(c, x - 12f, y - 4f, 24f, 14f, 3f, st.wall)
                Gfx.rect(c, x - 12f, y - 4f, 24f, 3f, st.wallHi)
                val a = (150 + 60 * sin(anim * 0.004f)).toInt()
                Gfx.tri(c, x, y - 24f, x - 7f, y - 6f, x + 7f, y - 6f, Palette.CORE, a)
                Gfx.tri(c, x, y - 18f, x - 3.5f, y - 7f, x + 3.5f, y - 7f, Palette.CORE_INNER, 255)
                Gfx.circle(c, x, y - 12f, 26f, Palette.CORE, 18)
            }
            IKind.SHRINE -> {
                Gfx.ellipse(c, x, y + 10f, 34f, 12f, Palette.BLACK, 70)
                Gfx.rrect(c, x - 11f, y - 6f, 22f, 16f, 3f, st.wall)
                Gfx.circle(c, x, y - 12f + 2f * sin(anim * 0.004f), 8f, if (used) st.wallHi else Palette.HEAL, if (used) 140 else 255)
                if (!used) Gfx.circle(c, x, y - 12f, 22f, Palette.HEAL, 22)
            }
            IKind.PEDESTAL -> {
                Gfx.ellipse(c, x, y + 10f, 34f, 12f, Palette.BLACK, 70)
                Gfx.rrect(c, x - 13f, y - 2f, 26f, 12f, 3f, st.wall)
                if (!used) { Gfx.line(c, x, y - 4f, x, y - 26f + 2f * sin(anim * 0.004f), Palette.PLAYER_PROJ, 255, 3f); Gfx.circle(c, x, y - 14f, 20f, Palette.PLAYER_PROJ, 22) }
            }
            IKind.CHEST -> {
                Gfx.ellipse(c, x, y + 12f, 40f, 12f, Palette.BLACK, 70)
                Gfx.rrect(c, x - 18f, y - 10f, 36f, 22f, 3f, Palette.c(0x5C4A36))
                Gfx.rect(c, x - 18f, y - 10f, 36f, 6f, Palette.c(0x7A6246))
                Gfx.rect(c, x - 3f, y - 4f, 6f, 8f, if (used) st.wallHi else Palette.CORE)
                if (used) Gfx.rect(c, x - 18f, y - 14f, 36f, 5f, Palette.c(0x3E3224))
            }
        }
    }

    private fun drawHazard(c: Canvas, room: Room, h: com.ashendepths.game.world.Hazard, t: Float) {
        val st = room.style
        when (h.kind) {
            HazardKind.VENT -> {
                val ph = h.ventPhase
                val rc = h.rect
                val col = if (ph == 0) Palette.BLACK else if (ph == 1) Palette.ENEMY_WARN else Palette.HOT
                val a = if (ph == 0) 90 else if (ph == 1) (70 + 60 * sin(t * 20f)).toInt() else 170
                if (rc != null) {
                    Gfx.rect(c, rc.x, rc.y, rc.w, rc.h, col, a)
                    Gfx.rect(c, rc.x, rc.y, rc.w, 3f, st.wall); Gfx.rect(c, rc.x, rc.b - 3f, rc.w, 3f, st.wall)
                    if (ph == 2) Gfx.rect(c, rc.x, rc.y + 12f, rc.w, rc.h - 24f, Palette.HEAT, 200)
                } else {
                    Gfx.circle(c, h.x, h.y, h.r, Gfx.mix(st.floor, Palette.BLACK, 0.5f))
                    Gfx.circle(c, h.x, h.y, h.r - 4f, col, a)
                    Gfx.ring(c, h.x, h.y, h.r, st.wall, 255, 4f)
                    for (k in -1..1) Gfx.line(c, h.x - h.r * 0.7f, h.y + k * 8f, h.x + h.r * 0.7f, h.y + k * 8f, Palette.BLACK, 140, 2f)
                    if (ph == 2) { Gfx.circle(c, h.x, h.y - 6f, h.r * 0.7f + 3f * sin(t * 30f), Palette.HEAT, 210); Gfx.circle(c, h.x, h.y - 8f, h.r * 0.35f, Palette.CORE_INNER, 255) }
                }
            }
            HazardKind.PLANT -> {
                Gfx.circle(c, h.x, h.y, h.r, Palette.POISON, 26)
                Gfx.ring(c, h.x, h.y, h.r, Palette.POISON, 60, 1.5f)
                for (k in 0 until 5) {
                    val a = k * 1.2566f + sin(t + k) * 0.1f
                    val px = h.x + cos(a) * 14f; val py = h.y + sin(a) * 14f
                    Gfx.line(c, h.x, h.y, px, py, st.accent, 255, 3f)
                    Gfx.circle(c, px, py, 4.5f, Palette.POISON, 255)
                }
                Gfx.circle(c, h.x, h.y, 7f, st.accent2, 255)
            }
            HazardKind.MOVER -> {
                Gfx.line(c, h.ax, h.ay, h.bx, h.by, Palette.BLACK, 50, 3f)
                Gfx.ellipse(c, h.x + 3f, h.y + 7f, h.r * 2f, h.r * 0.9f, Palette.BLACK, 70)
                val rot = t * 4f * h.dirU
                when (room.region) {
                    1 -> { Gfx.circle(c, h.x, h.y, h.r, Palette.c(0x51483A)); for (k in 0 until 6) Gfx.line(c, h.x, h.y, h.x + cos(rot + k * 1.047f) * (h.r + 6f), h.y + sin(rot + k * 1.047f) * (h.r + 6f), st.accent, 255, 3f) }
                    2 -> { Gfx.rrect(c, h.x - h.r, h.y - h.r, h.r * 2f, h.r * 2f, 3f, st.wall); Gfx.rect(c, h.x - h.r, h.y - h.r, h.r * 2f, 4f, st.wallHi); Gfx.circle(c, h.x, h.y, 5f, st.accent, 255) }
                    3 -> { Gfx.tri(c, h.x, h.y - h.r - 4f, h.x - h.r, h.y + h.r * 0.7f, h.x + h.r, h.y + h.r * 0.7f, st.accent, 240); Gfx.circle(c, h.x, h.y + 2f, h.r * 0.8f, st.accent2, 60) }
                    else -> { Gfx.circle(c, h.x, h.y, h.r, Gfx.mix(st.wall, Palette.BLACK, 0.2f)); Gfx.ring(c, h.x, h.y, h.r, st.wallHi, 255, 3f); for (k in 0 until 4) Gfx.line(c, h.x, h.y, h.x + cos(rot + k * 1.5708f) * h.r, h.y + sin(rot + k * 1.5708f) * h.r, st.wallHi, 255, 2.5f) }
                }
            }
        }
    }
}
