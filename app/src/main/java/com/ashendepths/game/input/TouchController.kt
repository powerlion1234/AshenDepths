package com.ashendepths.game.input

import android.view.MotionEvent
import java.util.concurrent.ConcurrentLinkedQueue

class TouchEvt(@JvmField val type: Int, @JvmField val id: Int, @JvmField val x: Float, @JvmField val y: Float)

/**
 * Runs on the UI thread: converts raw MotionEvents to logical 960x540 coordinates and queues
 * them for the game thread (thread-safe hand-off, no gameplay state touched here).
 */
class TouchController(private val queue: ConcurrentLinkedQueue<TouchEvt>) {
    companion object { const val DOWN = 0; const val MOVE = 1; const val UP = 2 }

    @Volatile var scale = 1f
    @Volatile var offX = 0f
    @Volatile var offY = 0f

    fun setViewport(viewW: Int, viewH: Int) {
        val s = minOf(viewW / 960f, viewH / 540f)
        scale = if (s > 0f) s else 1f
        offX = (viewW - 960f * scale) / 2f
        offY = (viewH - 540f * scale) / 2f
    }

    private fun lx(px: Float) = (px - offX) / scale
    private fun ly(py: Float) = (py - offY) / scale

    fun onTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val i = ev.actionIndex
                queue.add(TouchEvt(DOWN, ev.getPointerId(i), lx(ev.getX(i)), ly(ev.getY(i))))
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until ev.pointerCount) queue.add(TouchEvt(MOVE, ev.getPointerId(i), lx(ev.getX(i)), ly(ev.getY(i))))
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val i = ev.actionIndex
                queue.add(TouchEvt(UP, ev.getPointerId(i), lx(ev.getX(i)), ly(ev.getY(i))))
            }
            MotionEvent.ACTION_CANCEL -> {
                for (i in 0 until ev.pointerCount) queue.add(TouchEvt(UP, ev.getPointerId(i), lx(ev.getX(i)), ly(ev.getY(i))))
            }
        }
        return true
    }
}
