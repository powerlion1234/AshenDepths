package com.ashendepths.game.core

class Circle(@JvmField var x: Float, @JvmField var y: Float, @JvmField var r: Float) {
    fun overlaps(o: Circle): Boolean = Collision.circles(x, y, r, o.x, o.y, o.r)
    fun contains(px: Float, py: Float): Boolean = M.dist(x, y, px, py) <= r
}
