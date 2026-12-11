package com.ashendepths.game.entities

import kotlin.math.pow

enum class PickupKind(val radius: Float) {
    ASH(6f), HEAL(7f), FRAGMENT(15f), KEY(8f), ACCESS(15f)
}

class Pickup(@JvmField val kind: PickupKind, x: Float, y: Float, @JvmField val value: Int = 1) :
    Entity(x, y, kind.radius) {
    @JvmField var age = 0f
    @JvmField var collected = false

    fun update(dt: Float) {
        savePrev()
        age += dt * 1000f
        x += vx * dt
        y += vy * dt
        val d = 0.9f.pow(dt * 60f)
        vx *= d; vy *= d
    }
}
