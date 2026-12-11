package com.ashendepths.game.rendering

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.engine.GameState
import kotlin.math.min

/** Shared allocation-free drawing helpers (one Paint, one RectF; used only on the render thread). */
object Gfx {
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    val rf = RectF()
    private val normal: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    private val bold: Typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

    fun mix(a: Int, b: Int, t: Float): Int {
        val k = if (t < 0f) 0f else if (t > 1f) 1f else t
        val ar = (a shr 16) and 255; val ag = (a shr 8) and 255; val ab = a and 255
        val br = (b shr 16) and 255; val bg = (b shr 8) and 255; val bb = b and 255
        return (0xFF shl 24) or (((ar + (br - ar) * k).toInt()) shl 16) or (((ag + (bg - ag) * k).toInt()) shl 8) or ((ab + (bb - ab) * k).toInt())
    }

    private fun fill(color: Int, alpha: Int) { p.style = Paint.Style.FILL; p.color = color; p.alpha = alpha.coerceIn(0, 255) }
    private fun stroke(color: Int, alpha: Int, w: Float) { p.style = Paint.Style.STROKE; p.color = color; p.alpha = alpha.coerceIn(0, 255); p.strokeWidth = w }

    fun circle(c: Canvas, x: Float, y: Float, r: Float, color: Int, alpha: Int = 255) { fill(color, alpha); c.drawCircle(x, y, r, p) }
    fun ring(c: Canvas, x: Float, y: Float, r: Float, color: Int, alpha: Int, w: Float) { stroke(color, alpha, w); c.drawCircle(x, y, r, p) }
    fun ellipse(c: Canvas, cx: Float, cy: Float, w: Float, h: Float, color: Int, alpha: Int = 255) {
        fill(color, alpha); rf.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f); c.drawOval(rf, p)
    }
    fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int, alpha: Int = 255) {
        fill(color, alpha); c.drawRect(x, y, x + w, y + h, p)
    }
    fun rrect(c: Canvas, x: Float, y: Float, w: Float, h: Float, rad: Float, color: Int, alpha: Int = 255) {
        fill(color, alpha); rf.set(x, y, x + w, y + h); c.drawRoundRect(rf, rad, rad, p)
    }
    fun rrectStroke(c: Canvas, x: Float, y: Float, w: Float, h: Float, rad: Float, color: Int, alpha: Int, sw: Float) {
        stroke(color, alpha, sw); rf.set(x, y, x + w, y + h); c.drawRoundRect(rf, rad, rad, p)
    }
    fun line(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int, alpha: Int, w: Float) {
        stroke(color, alpha, w); p.strokeCap = Paint.Cap.ROUND; c.drawLine(x1, y1, x2, y2, p); p.strokeCap = Paint.Cap.BUTT
    }
    fun lines(c: Canvas, pts: FloatArray, color: Int, alpha: Int, w: Float) {
        stroke(color, alpha, w); c.drawLines(pts, p)
    }
    fun arc(c: Canvas, cx: Float, cy: Float, r: Float, startRad: Float, sweepRad: Float, color: Int, alpha: Int, w: Float, pie: Boolean) {
        rf.set(cx - r, cy - r, cx + r, cy + r)
        val s = startRad * 57.29578f
        val sw = sweepRad * 57.29578f
        if (pie) { fill(color, alpha); c.drawArc(rf, s, sw, true, p) }
        else { stroke(color, alpha, w); p.strokeCap = Paint.Cap.ROUND; c.drawArc(rf, s, sw, false, p); p.strokeCap = Paint.Cap.BUTT }
    }
    fun tri(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, color: Int, alpha: Int = 255) {
        fill(color, alpha)
        val pa = path
        pa.reset(); pa.moveTo(x1, y1); pa.lineTo(x2, y2); pa.lineTo(x3, y3); pa.close()
        c.drawPath(pa, p)
    }
    fun quad(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, x4: Float, y4: Float, color: Int, alpha: Int = 255) {
        fill(color, alpha)
        val pa = path
        pa.reset(); pa.moveTo(x1, y1); pa.lineTo(x2, y2); pa.lineTo(x3, y3); pa.lineTo(x4, y4); pa.close()
        c.drawPath(pa, p)
    }
    private val path = android.graphics.Path()

    fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int, align: Paint.Align = Paint.Align.CENTER,
             isBold: Boolean = false, alpha: Int = 255) {
        fill(color, alpha)
        p.textSize = size; p.textAlign = align; p.typeface = if (isBold) bold else normal
        c.drawText(s, x, y, p)
    }

    /** Cheap soft light: two translucent circles (outer radius r, inner r/2). No blur. */
    fun glow(c: Canvas, x: Float, y: Float, r: Float, color: Int, alpha: Int) {
        circle(c, x, y, r, color, alpha)
        circle(c, x, y, r * 0.5f, color, alpha)
    }
}

/** Top-level renderer: letterboxes the 960x540 logical screen and composes all layers. */
class Renderer(private val engine: GameEngine) {
    private val world = WorldRenderer()
    private val ui = UIRenderer(engine)
    private val fx = EffectRenderer(engine)
    private val entities = EntityRenderer()
    private val enemies = EnemyRenderer()
    private val player = PlayerRenderer()
    private val lighting = LightingRenderer()

    fun render(canvas: Canvas, w: Int, h: Int, alpha: Float) {
        canvas.drawColor(Palette.BACKGROUND)
        val s = min(w / 960f, h / 540f)
        val ox = (w - 960f * s) / 2f
        val oy = (h - 540f * s) / 2f
        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(s, s)
        canvas.clipRect(0f, 0f, 960f, 540f)
        val e = engine
        val t = e.uiTime
        when (e.state) {
            GameState.BOOT -> {
                val a = (255 * min(1f, e.bootT / 0.4f)).toInt()
                Gfx.text(canvas, "ASHEN DEPTHS", 480f, 280f, 40f, Palette.UI_TEXT, isBold = true, alpha = a)
            }
            GameState.TITLE -> {
                drawTitleScene(canvas, alpha)
                e.titleScreen.render(canvas, e)
                if (e.settingsOpen) e.settingsScreen.render(canvas, e)
            }
            else -> {
                drawGame(canvas, alpha, t)
                drawOverlays(canvas, t)
            }
        }
        canvas.restore()
    }

    private fun drawTitleScene(canvas: Canvas, alpha: Float) {
        val ts = engine.titleScene
        val room = ts.room
        canvas.save()
        canvas.translate(80f, -140f)
        world.drawRoom(canvas, room, engine.uiTime, engine.quality)
        enemies.drawShadow(canvas, ts.crawlers[0], alpha)
        enemies.drawShadow(canvas, ts.crawlers[1], alpha)
        player.drawShadow(canvas, ts.player, alpha)
        enemies.draw(canvas, ts.crawlers[0], alpha, engine.uiTime)
        enemies.draw(canvas, ts.crawlers[1], alpha, engine.uiTime)
        player.draw(canvas, ts.player, alpha, engine.uiTime)
        ts.drawParticles(canvas)
        lighting.drawTitle(canvas, ts, engine.uiTime)
        canvas.restore()
        // darken the world slightly so the menu stays readable
        Gfx.rect(canvas, 0f, 0f, 960f, 540f, Palette.BACKGROUND, 90)
    }

    private fun drawGame(canvas: Canvas, alpha: Float, t: Float) {
        val e = engine
        val room = e.room
        val camX = e.camera.x + e.shake.ox
        val camY = e.camera.y + e.shake.oy
        canvas.save()
        canvas.translate(-camX, -camY)
        world.drawRoom(canvas, room, t, e.quality)                 // 1-7 background, floor, decoration, walls, objects, hazards
        entities.drawPickups(canvas, e, t)                          // 8
        for (en in e.enemies) enemies.drawShadow(canvas, en, alpha) // 9
        e.boss?.let { enemies.drawBossShadow(canvas, it, alpha) }
        player.drawShadow(canvas, e.player, alpha)                  // 10
        for (en in e.enemies) enemies.draw(canvas, en, alpha, t)    // 11
        e.boss?.let { enemies.drawBoss(canvas, it, alpha, t) }
        player.draw(canvas, e.player, alpha, t)                     // 12
        entities.drawProjectiles(canvas, e, t)                      // 13
        fx.drawAreas(canvas, t)                                     // 14
        player.drawAttack(canvas, e.player)
        fx.drawRings(canvas)
        fx.drawParticles(canvas)                                    // 15
        lighting.draw(canvas, e, t)
        fx.drawDamageTexts(canvas)
        canvas.restore()
        // 16 damage flash
        val fa = e.flash.alpha()
        if (fa > 0) Gfx.rect(canvas, 0f, 0f, 960f, 540f, e.flash.color, fa)
        if (e.player.invulT > 0f && e.player.flashT > 0f) Gfx.rect(canvas, 0f, 0f, 960f, 540f, Palette.WHITE, 12)
        ui.drawHud(canvas, t)                                       // 17
        ui.drawControls(canvas, t)                                  // 18
    }

    private fun drawOverlays(canvas: Canvas, t: Float) {
        val e = engine
        when (e.state) {
            GameState.PAUSED -> e.pauseScreen.render(canvas, e)
            GameState.ROOM_TRANSITION -> Gfx.rect(canvas, 0f, 0f, 960f, 540f, Palette.BLACK, (255 * e.transitionFade()).toInt())
            GameState.BOSS_INTRO -> ui.drawBossIntro(canvas, e.introT)
            GameState.VICTORY -> e.victoryScreen.render(canvas, e)
            GameState.GAME_OVER -> e.gameOverScreen.render(canvas, e)
            GameState.ENDING -> e.victoryScreen.renderEnding(canvas, e)
            else -> {}
        }
        if (e.settingsOpen) e.settingsScreen.render(canvas, e)
    }
}
