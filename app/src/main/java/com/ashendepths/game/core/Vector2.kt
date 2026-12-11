package com.ashendepths.game.core

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/** Small math helpers used across the game (all Float, allocation free). */
object M {
    const val PI_F = 3.14159265f
    const val TWO_PI = 6.2831853f
    const val DEG = 3.14159265f / 180f

    fun len(x: Float, y: Float): Float = sqrt(x * x + y * y)
    fun dist(ax: Float, ay: Float, bx: Float, by: Float): Float {
        val dx = bx - ax
        val dy = by - ay
        return sqrt(dx * dx + dy * dy)
    }
    fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
    fun clamp(v: Float, lo: Float, hi: Float): Float = if (v < lo) lo else if (v > hi) hi else v
    fun angle(ax: Float, ay: Float, bx: Float, by: Float): Float = atan2(by - ay, bx - ax)
    fun angDiff(a: Float, b: Float): Float {
        var d = (b - a) % TWO_PI
        if (d > PI_F) d -= TWO_PI
        if (d < -PI_F) d += TWO_PI
        return d
    }
    fun approach(v: Float, target: Float, step: Float): Float =
        if (abs(target - v) <= step) target else if (target > v) v + step else v - step
}

class Vector2(@JvmField var x: Float = 0f, @JvmField var y: Float = 0f) {
    fun set(nx: Float, ny: Float): Vector2 { x = nx; y = ny; return this }
    fun len(): Float = sqrt(x * x + y * y)
    fun normalize(): Vector2 {
        val l = len()
        if (l > 1e-6f) { x /= l; y /= l }
        return this
    }
    fun dist(o: Vector2): Float = M.dist(x, y, o.x, o.y)
}
