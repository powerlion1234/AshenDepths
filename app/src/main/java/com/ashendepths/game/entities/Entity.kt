package com.ashendepths.game.entities

open class Entity(@JvmField var x: Float, @JvmField var y: Float, @JvmField var radius: Float) {
    @JvmField var px = x
    @JvmField var py = y
    @JvmField var vx = 0f
    @JvmField var vy = 0f
    @JvmField var alive = true

    fun savePrev() { px = x; py = y }
    fun ix(a: Float): Float = px + (x - px) * a
    fun iy(a: Float): Float = py + (y - py) * a
}
