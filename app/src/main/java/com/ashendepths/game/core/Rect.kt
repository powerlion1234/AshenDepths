package com.ashendepths.game.core

class Rect(@JvmField val x: Float, @JvmField val y: Float, @JvmField val w: Float, @JvmField val h: Float) {
    val r: Float get() = x + w
    val b: Float get() = y + h
    val cx: Float get() = x + w / 2f
    val cy: Float get() = y + h / 2f
    fun contains(px: Float, py: Float): Boolean = px >= x && px <= x + w && py >= y && py <= y + h
    fun overlapsCircle(cx: Float, cy: Float, rad: Float): Boolean = Collision.circleRect(cx, cy, rad, this)
}
