package com.ashendepths.game.ui

import android.graphics.Canvas
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Gfx
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.rendering.UiButton
import com.ashendepths.game.rendering.UiDraw

class PauseScreen {
    companion object { const val RESUME = 1; const val RESTART_ROOM = 2; const val SETTINGS = 3; const val MAIN_MENU = 4 }

    private val buttons = listOf(
        UiButton(RESUME, "RESUME", 480f, 205f, 260f, 50f),
        UiButton(RESTART_ROOM, "RESTART ROOM", 480f, 267f, 260f, 50f),
        UiButton(SETTINGS, "SETTINGS", 480f, 329f, 260f, 50f),
        UiButton(MAIN_MENU, "MAIN MENU", 480f, 391f, 260f, 50f)
    )

    fun render(c: Canvas, e: GameEngine) {
        UiDraw.dim(c, 190)
        Gfx.text(c, "PAUSED", 480f, 140f, 42f, Palette.UI_TEXT, isBold = true)
        for (b in buttons) UiDraw.button(c, b)
    }

    fun tap(x: Float, y: Float): Int {
        for (b in buttons) if (b.hit(x, y)) return b.id
        return 0
    }
}
