package com.ashendepths.game.engine

import android.view.SurfaceHolder
import com.ashendepths.game.rendering.Renderer

/** Single dedicated game thread: fixed-step simulation + interpolated rendering. */
class GameLoop(
    private val holder: SurfaceHolder,
    private val engine: GameEngine,
    private val renderer: Renderer
) : Thread("AshenDepths-GameLoop") {

    @Volatile var running = false
    @Volatile var surfaceW = 960
    @Volatile var surfaceH = 540

    override fun run() {
        val clock = GameClock()
        var last = System.nanoTime()
        var slowFrames = 0
        var fastFrames = 0
        while (running) {
            val now = System.nanoTime()
            val frame = (now - last) / 1_000_000_000f
            last = now
            val steps = clock.advance(frame)
            for (i in 0 until steps) engine.update(GameClock.STEP)

            // Performance fallback: decorative particles, lighting, background animation (in that order).
            if (frame > 0.026f) { slowFrames++; fastFrames = 0 } else { fastFrames++; if (fastFrames > 120) slowFrames = 0 }
            engine.quality = if (slowFrames > 90) 3 else if (slowFrames > 60) 2 else if (slowFrames > 30) 1 else 0

            val canvas = try { holder.lockCanvas() } catch (e: Exception) { null }
            if (canvas != null) {
                try {
                    renderer.render(canvas, surfaceW, surfaceH, clock.alpha)
                } finally {
                    try { holder.unlockCanvasAndPost(canvas) } catch (e: Exception) { /* surface gone */ }
                }
            } else {
                try { sleep(8) } catch (e: InterruptedException) { return }
            }
            val spent = (System.nanoTime() - now) / 1_000_000L
            if (spent < 15L) {
                try { sleep(15L - spent) } catch (e: InterruptedException) { return }
            }
        }
    }

    fun shutdown() {
        running = false
        try { join(1000) } catch (e: InterruptedException) { /* ignore */ }
    }
}
