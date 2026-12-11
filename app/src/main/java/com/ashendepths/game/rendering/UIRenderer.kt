package com.ashendepths.game.rendering

import android.graphics.Canvas
import android.graphics.Paint
import com.ashendepths.game.combat.AbilityType
import com.ashendepths.game.combat.AbilitySystem
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Player
import com.ashendepths.game.input.Controls
import com.ashendepths.game.world.IKind
import com.ashendepths.game.world.RoomType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class UiButton(val id: Int, val label: String, val cx: Float, val cy: Float, val w: Float, val h: Float) {
    fun hit(x: Float, y: Float): Boolean = abs(x - cx) <= w / 2f && abs(y - cy) <= h / 2f
}

/** Shared menu drawing helpers. */
object UiDraw {
    fun button(c: Canvas, b: UiButton, enabled: Boolean = true) {
        val a = if (enabled) 235 else 120
        Gfx.rrect(c, b.cx - b.w / 2f, b.cy - b.h / 2f, b.w, b.h, 6f, Palette.UI_BG, a)
        Gfx.rrectStroke(c, b.cx - b.w / 2f, b.cy - b.h / 2f, b.w, b.h, 6f, Palette.UI_BORDER, a, 2f)
        Gfx.text(c, b.label, b.cx, b.cy + 7f, 20f, if (enabled) Palette.UI_TEXT else Palette.UI_SECONDARY, isBold = true, alpha = a)
    }
    fun panel(c: Canvas, x: Float, y: Float, w: Float, h: Float) {
        Gfx.rrect(c, x, y, w, h, 10f, Palette.UI_BG, 235)
        Gfx.rrectStroke(c, x, y, w, h, 10f, Palette.UI_BORDER, 255, 2f)
    }
    fun dim(c: Canvas, a: Int) { Gfx.rect(c, 0f, 0f, 960f, 540f, Palette.BACKGROUND, a) }
    fun time(seconds: Double): String {
        val s = seconds.toLong()
        return String.format("%02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60)
    }
}

/** HUD (health, stamina, shards, boss bar, toasts) and touch controls. */
class UIRenderer(private val e: GameEngine) {

    private fun bar(c: Canvas, x: Float, y: Float, w: Float, h: Float, frac: Float, color: Int, pulse: Boolean = false, t: Float = 0f) {
        Gfx.rrect(c, x, y, w, h, 3f, Palette.UI_BG, 220)
        val f = frac.coerceIn(0f, 1f)
        val a = if (pulse) (190 + 65 * sin(t * 10f)).toInt() else 255
        if (f > 0f) Gfx.rrect(c, x + 1f, y + 1f, (w - 2f) * f, h - 2f, 2f, color, a)
        Gfx.rrectStroke(c, x, y, w, h, 3f, Palette.UI_BORDER, 255, 1.5f)
    }

    fun drawHud(c: Canvas, t: Float) {
        val p = e.player
        Gfx.text(c, "HP", 16f, 26f, 12f, Palette.UI_SECONDARY, Paint.Align.LEFT, true)
        bar(c, 42f, 14f, 180f, 14f, p.health / p.maxHealth, Palette.HEALTH, p.health / p.maxHealth < 0.25f, t)
        Gfx.text(c, "ST", 16f, 43f, 10f, Palette.UI_SECONDARY, Paint.Align.LEFT, true)
        bar(c, 42f, 34f, 180f, 8f, p.stamina / p.maxStamina, Palette.STAMINA)
        // ash shards, core fragments, key
        Gfx.quad(c, 50f, 54f, 55f, 60f, 50f, 66f, 45f, 60f, Palette.SHARD)
        Gfx.text(c, e.prog.ashShards.toString(), 62f, 65f, 14f, Palette.UI_TEXT, Paint.Align.LEFT, true)
        for (i in 1..3) {
            if (e.prog.coreFragments.contains(i)) Gfx.circle(c, 28f + i * 16f, 82f, 5f, Palette.FRAGMENT)
            else Gfx.ring(c, 28f + i * 16f, 82f, 5f, Palette.UI_BORDER, 200, 1.5f)
        }
        if (e.prog.keys.contains(e.room.region)) {
            Gfx.ring(c, 108f, 82f, 3.5f, Palette.FRAGMENT, 255, 2f)
            Gfx.line(c, 111f, 82f, 118f, 82f, Palette.FRAGMENT, 255, 2f)
        }
        // top centre: boss bar or region name
        val b = e.boss
        if (b != null && !b.dying && e.state == com.ashendepths.game.engine.GameState.BOSS_FIGHT) {
            Gfx.text(c, b.title, 480f, 24f, 14f, Palette.UI_TEXT, isBold = true)
            bar(c, 300f, 32f, 360f, 14f, b.hp / b.maxHp, Palette.ENEMY_WARN)
        } else {
            Gfx.text(c, e.world.regionName(e.room.region), 480f, 24f, 14f, Palette.UI_TEXT, isBold = true, alpha = 220)
        }
        // room progress + pause
        val room = e.room
        val label = when (room.type) {
            RoomType.BOSS -> "BOSS"
            RoomType.TREASURE -> "HIDDEN"
            RoomType.FINAL -> "FINAL"
            else -> String.format("%02d / 05", (room.id % 7) + 1)
        }
        Gfx.text(c, label, 888f, 33f, 13f, Palette.PROGRESS, Paint.Align.RIGHT, true)
        Gfx.circle(c, Controls.PAUSE_X, Controls.PAUSE_Y, 17f, Palette.UI_BG, 190)
        Gfx.ring(c, Controls.PAUSE_X, Controls.PAUSE_Y, 17f, Palette.UI_BORDER, 255, 1.5f)
        Gfx.rect(c, Controls.PAUSE_X - 6f, Controls.PAUSE_Y - 7f, 4f, 14f, Palette.UI_TEXT)
        Gfx.rect(c, Controls.PAUSE_X + 2f, Controls.PAUSE_Y - 7f, 4f, 14f, Palette.UI_TEXT)
        if (e.toastT > 0f) {
            val a = (255 * min(1f, e.toastT / 400f)).toInt()
            Gfx.text(c, e.toastText, 480f, 104f, 16f, Palette.HEAL, isBold = true, alpha = a)
        }
    }

    private fun initials(label: String): String {
        val sb = StringBuilder()
        for (w in label.split(' ')) if (w.isNotEmpty()) sb.append(w[0])
        return sb.toString()
    }

    fun drawControls(c: Canvas, t: Float) {
        val s = e.settings
        val l = s.leftHanded
        val k = s.controlOpacity / 0.65f
        fun al(v: Int): Int = (v * k).toInt().coerceIn(0, 255)
        val inp = e.input
        val p = e.player
        // joystick
        val st = inp.stick
        val gx = if (st.active) st.cx else Controls.mx(Controls.STICK_X, l)
        val gy = if (st.active) st.cy else Controls.STICK_Y
        Gfx.circle(c, gx, gy, 76f, Palette.WHITE, al(if (st.active) 30 else 16))
        Gfx.ring(c, gx, gy, 76f, Palette.WHITE, al(if (st.active) 80 else 44), 2f)
        Gfx.circle(c, if (st.active) st.kx else gx, if (st.active) st.ky else gy, 29f, Palette.KNOB, al(if (st.active) 190 else 90))
        // attack
        val ax = Controls.mx(Controls.ATTACK_X, l)
        val sc = inp.attackScale
        Gfx.circle(c, ax, Controls.ATTACK_Y, Controls.ATTACK_R * sc, Palette.ATTACK_BTN, al(215))
        Gfx.ring(c, ax, Controls.ATTACK_Y, Controls.ATTACK_R * sc, Palette.KNOB, al(150), 2f)
        c.save(); c.translate(ax, Controls.ATTACK_Y); c.rotate(-45f); c.scale(sc, sc)
        Gfx.tri(c, 0f, -26f, -6f, 6f, 6f, 6f, Palette.KNOB, al(240))
        Gfx.rect(c, -12f, 6f, 24f, 4f, Palette.KNOB, al(240))
        Gfx.rect(c, -2.5f, 10f, 5f, 12f, Palette.KNOB, al(240))
        c.restore()
        // dodge
        val dx = Controls.mx(Controls.DODGE_X, l)
        val canDodge = p.stamina >= Player.DODGE_COST && p.dodgeCd <= 0f
        Gfx.circle(c, dx, Controls.DODGE_Y, Controls.DODGE_R, Palette.DODGE_BTN, al(if (canDodge) 215 else 110))
        Gfx.ring(c, dx, Controls.DODGE_Y, Controls.DODGE_R, Palette.KNOB, al(150), 2f)
        for (i in 0 until 3) {
            val x0 = dx - 12f + i * 10f
            Gfx.line(c, x0 - 4f, Controls.DODGE_Y - 10f, x0 + 4f, Controls.DODGE_Y, Palette.KNOB, al(if (canDodge) 240 else 120), 3f)
            Gfx.line(c, x0 + 4f, Controls.DODGE_Y, x0 - 4f, Controls.DODGE_Y + 10f, Palette.KNOB, al(if (canDodge) 240 else 120), 3f)
        }
        if (p.dodgeCd > 0f) {
            val frac = (p.dodgeCd / (Player.DODGE_COOLDOWN * p.dodgeCdMult)).coerceIn(0f, 1f)
            Gfx.arc(c, dx, Controls.DODGE_Y, Controls.DODGE_R + 4f, -1.5708f, 6.2832f * (1f - frac), Palette.KNOB, al(120), 3f, false)
        }
        // special
        val sx = Controls.mx(Controls.SPECIAL_X, l)
        val ready = AbilitySystem.ready(e)
        Gfx.circle(c, sx, Controls.SPECIAL_Y, Controls.SPECIAL_R, Palette.UI_BG, al(if (ready) 225 else 150))
        Gfx.ring(c, sx, Controls.SPECIAL_Y, Controls.SPECIAL_R, if (ready) Palette.CORE else Palette.UI_BORDER, al(if (ready) 255 else 140), 3f)
        for (i in 0 until 8) {
            val a = i * 0.7854f + t * (if (ready) 0.6f else 0f)
            Gfx.line(c, sx + cos(a) * 9f, Controls.SPECIAL_Y + sin(a) * 9f, sx + cos(a) * 19f, Controls.SPECIAL_Y + sin(a) * 19f,
                if (ready) Palette.CORE else Palette.UI_SECONDARY, al(if (ready) 240 else 110), 3f)
        }
        Gfx.circle(c, sx, Controls.SPECIAL_Y, 6f, if (ready) Palette.CORE_INNER else Palette.UI_SECONDARY, al(if (ready) 255 else 110))
        val cdMax = p.ability.cooldownMs
        val cd = p.abilityCd[p.ability.ordinal]
        if (cd > 0f) Gfx.arc(c, sx, Controls.SPECIAL_Y, Controls.SPECIAL_R + 4f, -1.5708f, 6.2832f * (1f - cd / cdMax), Palette.CORE, al(190), 3f, false)
        // context buttons
        val target = e.interactTarget
        if (target != null) {
            val ix = Controls.mx(Controls.INTERACT_X, l)
            Gfx.circle(c, ix, Controls.INTERACT_Y, Controls.INTERACT_R, Palette.UI_BG, al(230))
            Gfx.ring(c, ix, Controls.INTERACT_Y, Controls.INTERACT_R, Palette.HEAL, al(255), 2.5f)
            Gfx.text(c, "USE", ix, Controls.INTERACT_Y + 5f, 14f, Palette.HEAL, isBold = true, alpha = al(255))
            Gfx.text(c, hintFor(target.kind, target.tag, target.cost), ix, Controls.INTERACT_Y - 46f, 12f, Palette.UI_TEXT, alpha = 220)
        }
        if (e.prog.unlockedWeapons.size > 1) {
            val wx = Controls.mx(Controls.WEAPON_X, l)
            Gfx.circle(c, wx, Controls.WEAPON_Y, Controls.WEAPON_R, Palette.UI_BG, al(220))
            Gfx.ring(c, wx, Controls.WEAPON_Y, Controls.WEAPON_R, Palette.PLAYER_PROJ, al(220), 2f)
            Gfx.text(c, initials(p.weapon.label), wx, Controls.WEAPON_Y + 5f, 13f, Palette.UI_TEXT, isBold = true, alpha = al(255))
        }
        if (e.prog.unlockedAbilities.size > 1) {
            val bx = Controls.mx(Controls.ABILITY_X, l)
            Gfx.circle(c, bx, Controls.ABILITY_Y, Controls.ABILITY_R, Palette.UI_BG, al(220))
            Gfx.ring(c, bx, Controls.ABILITY_Y, Controls.ABILITY_R, Palette.CORE, al(220), 2f)
            Gfx.text(c, initials(p.ability.label), bx, Controls.ABILITY_Y + 4f, 11f, Palette.UI_TEXT, isBold = true, alpha = al(255))
        }
    }

    private fun hintFor(kind: IKind, tag: String, cost: Int): String = when (kind) {
        IKind.SWITCH -> "ANCIENT SWITCH"
        IKind.CHECKPOINT -> "CHECKPOINT"
        IKind.SHRINE -> "SHRINE  $cost SHARDS"
        IKind.PEDESTAL -> "TAKE WEAPON"
        IKind.CHEST -> "TREASURE CHEST"
    }

    fun drawBossIntro(c: Canvas, introT: Float) {
        val k = min(1f, introT / 0.5f)
        val out = if (introT > 2.1f) ((2.6f - introT) / 0.5f).coerceIn(0f, 1f) else 1f
        val bar = 70f * k * out
        Gfx.rect(c, 0f, 0f, 960f, bar, Palette.BLACK, 235)
        Gfx.rect(c, 0f, 540f - bar, 960f, bar, Palette.BLACK, 235)
        val a = (255 * min(1f, (introT - 0.4f) / 0.5f).coerceAtLeast(0f) * out).toInt()
        val title = e.introTitle
        Gfx.text(c, title, 480f, 285f, 46f, Palette.ENEMY_WARN, isBold = true, alpha = a)
        Gfx.text(c, e.world.regionName(e.room.region), 480f, 318f, 16f, Palette.UI_SECONDARY, alpha = a)
    }
}
