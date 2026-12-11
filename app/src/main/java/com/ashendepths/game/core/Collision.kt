package com.ashendepths.game.core

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** Anything circles can be resolved against (rooms). */
interface Solid {
    fun resolve(p: Vector2, r: Float, flying: Boolean)
}

object Collision {
    fun circles(ax: Float, ay: Float, ar: Float, bx: Float, by: Float, br: Float): Boolean {
        val dx = ax - bx
        val dy = ay - by
        val rr = ar + br
        return dx * dx + dy * dy <= rr * rr
    }

    fun circleRect(cx: Float, cy: Float, r: Float, rc: Rect): Boolean {
        val nx = M.clamp(cx, rc.x, rc.r)
        val ny = M.clamp(cy, rc.y, rc.b)
        val dx = cx - nx
        val dy = cy - ny
        return dx * dx + dy * dy < r * r
    }

    /** Pushes the circle at [p] out of every overlapping rectangle (two passes, prevents corner clipping). */
    fun resolve(p: Vector2, r: Float, rects: List<Rect>) {
        for (pass in 0 until 2) {
            for (i in rects.indices) {
                val rc = rects[i]
                val nx = M.clamp(p.x, rc.x, rc.r)
                val ny = M.clamp(p.y, rc.y, rc.b)
                val dx = p.x - nx
                val dy = p.y - ny
                val d2 = dx * dx + dy * dy
                if (d2 >= r * r) continue
                if (d2 > 1e-6f) {
                    val d = sqrt(d2)
                    val push = (r - d) / d
                    p.x += dx * push
                    p.y += dy * push
                } else {
                    val l = p.x - rc.x
                    val rr = rc.r - p.x
                    val t = p.y - rc.y
                    val b = rc.b - p.y
                    val m = min(min(l, rr), min(t, b))
                    if (m == l) p.x = rc.x - r
                    else if (m == rr) p.x = rc.r + r
                    else if (m == t) p.y = rc.y - r
                    else p.y = rc.b + r
                }
            }
        }
    }

    /** Moves along each axis separately and resolves after each, so entities slide along walls. */
    fun moveCircle(p: Vector2, dx: Float, dy: Float, r: Float, rects: List<Rect>) {
        p.x += dx
        resolve(p, r, rects)
        p.y += dy
        resolve(p, r, rects)
    }

    fun segmentHitsRect(x1: Float, y1: Float, x2: Float, y2: Float, rc: Rect): Boolean {
        var t0 = 0f
        var t1 = 1f
        val dx = x2 - x1
        val dy = y2 - y1
        if (abs(dx) < 1e-6f) {
            if (x1 < rc.x || x1 > rc.r) return false
        } else {
            var ta = (rc.x - x1) / dx
            var tb = (rc.r - x1) / dx
            if (ta > tb) { val t = ta; ta = tb; tb = t }
            t0 = max(t0, ta)
            t1 = min(t1, tb)
            if (t0 > t1) return false
        }
        if (abs(dy) < 1e-6f) {
            if (y1 < rc.y || y1 > rc.b) return false
        } else {
            var ta = (rc.y - y1) / dy
            var tb = (rc.b - y1) / dy
            if (ta > tb) { val t = ta; ta = tb; tb = t }
            t0 = max(t0, ta)
            t1 = min(t1, tb)
            if (t0 > t1) return false
        }
        return true
    }

    fun segmentBlocked(x1: Float, y1: Float, x2: Float, y2: Float, rects: List<Rect>): Boolean {
        for (i in rects.indices) if (segmentHitsRect(x1, y1, x2, y2, rects[i])) return true
        return false
    }
}
