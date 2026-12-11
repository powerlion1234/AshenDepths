package com.ashendepths.game.ui

import android.graphics.Canvas
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Gfx
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.rendering.UiButton
import com.ashendepths.game.rendering.UiDraw
import kotlin.math.min

class GameOverScreen {
    companion object { const val RETRY = 1; const val MAIN_MENU = 2 }
    private val retry = UiButton(RETRY, "RETRY", 370f, 420f, 200f, 52f)
    private val menu = UiButton(MAIN_MENU, "MAIN MENU", 590f, 420f, 200f, 52f)

    fun render(c: Canvas, e: GameEngine) {
        val k = min(1f, e.gameOverT / 0.6f)
        Gfx.rect(c, 0f, 0f, 960f, 540f, Palette.BACKGROUND, (215 * k).toInt())
        val a = (255 * k).toInt()
        Gfx.text(c, "THE EMBER HAS FADED", 480f, 170f, 44f, Palette.ENEMY_WARN, isBold = true, alpha = a)
        Gfx.text(c, e.world.regionName(e.room.region), 480f, 215f, 20f, Palette.UI_SECONDARY, alpha = a)
        Gfx.text(c, "ENEMIES DEFEATED  ${e.prog.totalKills}", 480f, 285f, 19f, Palette.UI_TEXT, alpha = a)
        Gfx.text(c, "TIME  ${UiDraw.time(e.prog.totalPlayTime)}", 480f, 320f, 19f, Palette.UI_TEXT, alpha = a)
        if (k >= 1f) { UiDraw.button(c, retry); UiDraw.button(c, menu) }
    }

    fun tap(x: Float, y: Float, e: GameEngine): Int {
        if (e.gameOverT < 0.6f) return 0
        if (retry.hit(x, y)) return RETRY
        if (menu.hit(x, y)) return MAIN_MENU
        return 0
    }
}
