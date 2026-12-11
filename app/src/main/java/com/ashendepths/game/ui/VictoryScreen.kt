package com.ashendepths.game.ui

import android.graphics.Canvas
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Gfx
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.rendering.UiButton
import com.ashendepths.game.rendering.UiDraw
import kotlin.math.min

class VictoryScreen {
    companion object { const val CONTINUE = 1; const val MAIN_MENU = 2 }
    private val cont = UiButton(CONTINUE, "CONTINUE", 370f, 462f, 200f, 50f)
    private val menu = UiButton(MAIN_MENU, "MAIN MENU", 590f, 462f, 200f, 50f)
    private val menuOnly = UiButton(MAIN_MENU, "MAIN MENU", 480f, 470f, 220f, 50f)

    private fun stats(c: Canvas, e: GameEngine, y0: Float) {
        Gfx.text(c, "TIME  ${UiDraw.time(e.prog.totalPlayTime)}", 480f, y0, 19f, Palette.UI_TEXT)
        Gfx.text(c, "ENEMIES DEFEATED  ${e.prog.totalKills}", 480f, y0 + 34f, 19f, Palette.UI_TEXT)
        Gfx.text(c, "ASH SHARDS COLLECTED  ${e.prog.totalShards}", 480f, y0 + 68f, 19f, Palette.UI_TEXT)
    }

    fun render(c: Canvas, e: GameEngine) {
        UiDraw.dim(c, 215)
        UiDraw.panel(c, 180f, 60f, 600f, 460f)
        Gfx.text(c, "BOSS DEFEATED", 480f, 125f, 44f, Palette.UI_TEXT, isBold = true)
        Gfx.text(c, "CORE ACTIVATED", 480f, 168f, 24f, Palette.HEAL, isBold = true)
        Gfx.text(c, "REGION COMPLETED: ${e.world.regionName(e.completedRegion)}", 480f, 214f, 18f, Palette.UI_SECONDARY)
        stats(c, e, 290f)
        UiDraw.button(c, cont)
        UiDraw.button(c, menu)
    }

    fun renderEnding(c: Canvas, e: GameEngine) {
        val t = e.endingT
        Gfx.rect(c, 0f, 0f, 960f, 540f, Palette.BACKGROUND, (min(1f, t / 2f) * 235f).toInt())
        if (t < 1.2f) Gfx.rect(c, 0f, 0f, 960f, 540f, Palette.HEAL, ((1f - t / 1.2f) * 200f).toInt())
        fun line(at: Float, s: String, y: Float, size: Float, color: Int) {
            val a = (255 * ((t - at) / 1f).coerceIn(0f, 1f)).toInt()
            if (a > 0) Gfx.text(c, s, 480f, y, size, color, isBold = true, alpha = a)
        }
        line(1.5f, "THE EMBER IS REKINDLED", 150f, 40f, Palette.HEAL)
        line(3.0f, "THE ASHEN DEPTHS FALL SILENT", 195f, 20f, Palette.UI_TEXT)
        if (t > 4.5f) {
            val a = (255 * min(1f, (t - 4.5f))).toInt()
            Gfx.text(c, "TIME  ${UiDraw.time(e.prog.totalPlayTime)}", 480f, 285f, 19f, Palette.UI_TEXT, alpha = a)
            Gfx.text(c, "ENEMIES DEFEATED  ${e.prog.totalKills}", 480f, 319f, 19f, Palette.UI_TEXT, alpha = a)
            Gfx.text(c, "ASH SHARDS COLLECTED  ${e.prog.totalShards}", 480f, 353f, 19f, Palette.UI_TEXT, alpha = a)
        }
        if (t > 6f) UiDraw.button(c, menuOnly)
    }

    fun tap(x: Float, y: Float): Int {
        if (cont.hit(x, y)) return CONTINUE
        if (menu.hit(x, y)) return MAIN_MENU
        return 0
    }
    fun tapEnding(x: Float, y: Float, e: GameEngine): Int = if (e.endingT > 6f && menuOnly.hit(x, y)) MAIN_MENU else 0
}
