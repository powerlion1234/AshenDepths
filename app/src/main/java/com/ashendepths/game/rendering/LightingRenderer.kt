package com.ashendepths.game.rendering

import android.graphics.Canvas
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.engine.TitleScene
import com.ashendepths.game.world.HazardKind
import kotlin.math.sin

/** Procedural lighting with translucent circles only (no blur). Static room lights are cheap and skipped on slow devices. */
class LightingRenderer {
    fun draw(c: Canvas, e: GameEngine, t: Float) {
        if (e.quality >= 3) return
        val p = e.player
        val flick = 1f + 0.04f * sin(t * 7f)
        Gfx.glow(c, p.x, p.y - 4f, 75f * flick, Palette.CORE, 20)           // player core light r75 alpha 20
        val b = e.boss
        if (b != null && !b.dying) Gfx.glow(c, b.x, b.y, 120f, Palette.CORE, 28)   // boss core light r120 alpha 28
        if (e.quality >= 2) return
        for (l in e.room.lights) Gfx.glow(c, l.x, l.y, l.r, Palette.HOT, l.alpha)        // furnace lights r95 alpha 25
        for (h in e.room.hazards) if (h.kind == HazardKind.VENT && h.ventPhase == 2) Gfx.glow(c, h.x, h.y, 95f, Palette.HOT, 25)
    }

    fun drawTitle(c: Canvas, ts: TitleScene, t: Float) {
        Gfx.glow(c, ts.player.x, ts.player.y - 4f, 75f, Palette.CORE, 20)
        Gfx.glow(c, 400f, 400f, 120f + 6f * sin(t * 1.5f), Palette.CORE, 22)
    }
}
