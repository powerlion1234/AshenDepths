package com.ashendepths.game.ui

import android.graphics.Canvas
import android.graphics.Paint
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Gfx
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.rendering.UiButton
import com.ashendepths.game.rendering.UiDraw
import com.ashendepths.game.save.Settings

/** Sliders (master / SFX / music / control opacity) and toggles (shake, vibration, left-handed). */
class SettingsScreen {
    private val back = UiButton(1, "BACK", 480f, 490f, 200f, 46f)
    private val labels = arrayOf("MASTER VOLUME", "SFX VOLUME", "MUSIC VOLUME", "CONTROL OPACITY")
    private val toggles = arrayOf("SCREEN SHAKE", "VIBRATION", "LEFT-HANDED CONTROLS")
    private var grabbed = -1
    private val x0 = 520f
    private val w = 280f

    private fun rowY(i: Int) = 118f + i * 52f

    private fun get(s: Settings, i: Int): Float = when (i) { 0 -> s.master; 1 -> s.sfx; 2 -> s.music; else -> (s.controlOpacity - 0.2f) / 0.8f }
    private fun set(s: Settings, i: Int, v: Float) {
        when (i) { 0 -> s.master = v; 1 -> s.sfx = v; 2 -> s.music = v; else -> s.controlOpacity = 0.2f + v * 0.8f }
    }
    private fun flag(s: Settings, i: Int): Boolean = when (i) { 0 -> s.shake; 1 -> s.vibration; else -> s.leftHanded }
    private fun toggle(s: Settings, i: Int) { when (i) { 0 -> s.shake = !s.shake; 1 -> s.vibration = !s.vibration; else -> s.leftHanded = !s.leftHanded } }

    fun render(c: Canvas, e: GameEngine) {
        UiDraw.dim(c, 235)
        Gfx.text(c, "SETTINGS", 480f, 66f, 36f, Palette.UI_TEXT, isBold = true)
        val s = e.settings
        for (i in 0 until 4) {
            val y = rowY(i)
            Gfx.text(c, labels[i], 160f, y + 6f, 17f, Palette.UI_TEXT, Paint.Align.LEFT)
            Gfx.rrect(c, x0, y - 4f, w, 8f, 4f, Palette.UI_BG)
            Gfx.rrectStroke(c, x0, y - 4f, w, 8f, 4f, Palette.UI_BORDER, 255, 1.5f)
            val v = get(s, i)
            Gfx.rrect(c, x0, y - 4f, w * v, 8f, 4f, Palette.PROGRESS)
            Gfx.circle(c, x0 + w * v, y, 11f, Palette.KNOB)
            Gfx.text(c, if (i == 3) "${(s.controlOpacity * 100).toInt()}%" else "${(v * 100).toInt()}%", 842f, y + 6f, 15f, Palette.UI_SECONDARY, Paint.Align.LEFT)
        }
        for (i in 0 until 3) {
            val y = rowY(4 + i)
            Gfx.text(c, toggles[i], 160f, y + 6f, 17f, Palette.UI_TEXT, Paint.Align.LEFT)
            val on = flag(s, i)
            Gfx.rrect(c, x0 + w - 110f, y - 18f, 110f, 36f, 8f, if (on) Palette.PROGRESS else Palette.UI_BG)
            Gfx.rrectStroke(c, x0 + w - 110f, y - 18f, 110f, 36f, 8f, Palette.UI_BORDER, 255, 2f)
            Gfx.text(c, if (on) "ON" else "OFF", x0 + w - 55f, y + 6f, 16f, if (on) Palette.BACKGROUND else Palette.UI_TEXT, isBold = true)
        }
        UiDraw.button(c, back)
    }

    /** Called every frame while the screen is open. Returns true when BACK was pressed. */
    fun update(e: GameEngine): Boolean {
        val inp = e.input
        val s = e.settings
        var changed = false
        if (inp.tapped) {
            val x = inp.tapX; val y = inp.tapY
            if (back.hit(x, y)) { grabbed = -1; return true }
            for (i in 0 until 4) if (x >= x0 - 20f && x <= x0 + w + 20f && kotlin.math.abs(y - rowY(i)) < 22f) grabbed = i
            for (i in 0 until 3) {
                val y2 = rowY(4 + i)
                if (x >= x0 + w - 110f && x <= x0 + w && kotlin.math.abs(y - y2) < 22f) { toggle(s, i); changed = true }
            }
        }
        if (grabbed >= 0) {
            if (inp.pointerDown) { set(s, grabbed, ((inp.pointerX - x0) / w).coerceIn(0f, 1f)); changed = true }
            else grabbed = -1
        }
        if (changed) e.applySettings()
        return false
    }
}
