package com.ashendepths.game.effects

import com.ashendepths.game.core.Poolable

class Particle : Poolable {
    override var active: Boolean = false
    @JvmField var x = 0f
    @JvmField var y = 0f
    @JvmField var vx = 0f
    @JvmField var vy = 0f
    @JvmField var life = 0f
    @JvmField var maxLife = 1f
    @JvmField var size = 2f
    @JvmField var color = 0
}

class DamageText : Poolable {
    override var active: Boolean = false
    @JvmField var x = 0f
    @JvmField var y = 0f
    @JvmField var t = 0f
    @JvmField var text = ""
    @JvmField var special = false
}
