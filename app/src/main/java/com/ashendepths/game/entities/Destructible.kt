package com.ashendepths.game.entities

import com.ashendepths.game.core.Rect

/** Destructible crate: 30 health, solid while alive. */
class Destructible(@JvmField val x: Float, @JvmField val y: Float) {
    @JvmField var hp = 30f
    @JvmField var alive = true
    @JvmField var flash = 0f
    @JvmField val rect = Rect(x - 15f, y - 15f, 30f, 30f)
}
