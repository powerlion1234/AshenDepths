package com.ashendepths.game.ui

import android.graphics.Canvas
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Gfx
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.rendering.UiButton
import com.ashendepths.game.rendering.UiDraw

class TitleScreen {
    companion object { const val PLAY = 1; const val CONTINUE = 2; const val SETTINGS = 3 }

    private val play = UiButton(PLAY, "PLAY", 480f, 259f, 240f, 56f)
    private val cont = UiButton(CONTINUE, "CONTINUE", 480f, 330f, 240f, 56f)
    private val settingsWithSave = UiButton(SETTINGS, "SETTINGS", 480f, 401f, 240f, 56f)
    private val settingsNoSave = UiButton(SETTINGS, "SETTINGS", 480f, 330f, 240f, 56f)

    fun render(c: Canvas, e: GameEngine) {
        Gfx.text(c, "ASHEN DEPTHS", 480f, 132f, 56f, Palette.UI_TEXT, isBold = true)
        Gfx.text(c, "THE LAST EMBER", 480f, 168f, 22f, Palette.CORE)
        UiDraw.button(c, play)
        if (e.hasSave) UiDraw.button(c, cont)
        UiDraw.button(c, if (e.hasSave) settingsWithSave else settingsNoSave)
        if (e.saveRecovered) Gfx.text(c, "SAVE DATA WAS DAMAGED - STARTING FRESH", 480f, 478f, 13f, Palette.ENEMY_WARN)
        Gfx.text(c, "VERSION 1.0", 480f, 515f, 12f, Palette.UI_SECONDARY)
    }

    fun tap(x: Float, y: Float, e: GameEngine): Int {
        if (play.hit(x, y)) return PLAY
        if (e.hasSave && cont.hit(x, y)) return CONTINUE
        if ((if (e.hasSave) settingsWithSave else settingsNoSave).hit(x, y)) return SETTINGS
        return 0
    }
}
