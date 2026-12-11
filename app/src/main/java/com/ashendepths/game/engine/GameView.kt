package com.ashendepths.game.engine

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.ashendepths.game.input.TouchController
import com.ashendepths.game.rendering.Renderer

/** SurfaceView host: owns the game loop thread and forwards touches to the thread-safe input queue. */
@SuppressLint("ViewConstructor")
class GameView(context: Context, private val engine: GameEngine) : SurfaceView(context), SurfaceHolder.Callback {
    private val renderer = Renderer(engine)
    private val touch = TouchController(engine.input.queue)
    private var loop: GameLoop? = null

    init {
        holder.addCallback(this)
        isFocusable = true
        keepScreenOn = true
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        engine.audio.start()
        startLoop()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        touch.setViewport(width, height)
        loop?.surfaceW = width
        loop?.surfaceH = height
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        stopLoop()
    }

    private fun startLoop() {
        if (loop != null) return
        val l = GameLoop(holder, engine, renderer)
        l.surfaceW = if (width > 0) width else 960
        l.surfaceH = if (height > 0) height else 540
        l.running = true
        loop = l
        l.start()
    }

    private fun stopLoop() {
        loop?.shutdown()
        loop = null
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean = touch.onTouchEvent(event)

    /** Activity paused: request an in-game pause (applied on the game thread) and silence audio. */
    fun onHostPause() {
        engine.requestPause()
        engine.audio.pause()
    }

    fun onHostResume() {
        engine.audio.resume()
    }
}
