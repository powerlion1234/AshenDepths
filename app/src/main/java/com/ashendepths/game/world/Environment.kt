package com.ashendepths.game.world

import com.ashendepths.game.core.Rect

/** Solid obstacle (pillar, container, root, machinery, crystal). style 0..2 selects the visual variant. */
class Obstacle(val rect: Rect, val style: Int)

enum class IKind { SWITCH, CHECKPOINT, SHRINE, PEDESTAL, CHEST }

/** Interactable environmental object. [tag] holds the gate id / upgrade id / weapon name. */
class Interactable(val kind: IKind, val x: Float, val y: Float, val tag: String, val cost: Int = 0) {
    @JvmField var used = false
    @JvmField var anim = 0f
    val range: Float get() = if (kind == IKind.SWITCH) 25f + 14f else 44f
}

class Hint(val x: Float, val y: Float, val text: String)

class Light(val x: Float, val y: Float, val r: Float, val alpha: Int)

enum class RoomType { COMBAT, HAZARD, TREASURE, GUARDIAN, BOSS, FINAL }

class EnemySpec(val type: com.ashendepths.game.entities.EnemyType, val elite: Boolean = false)
