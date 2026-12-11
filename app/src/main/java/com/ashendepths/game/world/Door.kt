package com.ashendepths.game.world

import com.ashendepths.game.core.M
import com.ashendepths.game.core.Rect
import com.ashendepths.game.progression.ProgressionManager

enum class DoorKind { OPEN, CLEAR, GATE, FRAGMENT, BOSS_LOCK, ACCESS }

/** Door description. dir: 0 = north, 1 = east, 2 = south, 3 = west. */
class DoorDef(val dir: Int, val target: Int, val kind: DoorKind, val gateId: String = "")

class Door(val def: DoorDef) {
    companion object {
        const val N = 0
        const val E = 1
        const val S = 2
        const val W = 3
        fun opposite(d: Int): Int = (d + 2) % 4
        fun gapRect(dir: Int): Rect = when (dir) {
            N -> Rect(350f, 0f, 100f, 40f)
            E -> Rect(760f, 350f, 40f, 100f)
            S -> Rect(350f, 760f, 100f, 40f)
            else -> Rect(0f, 350f, 40f, 100f)
        }
        /** Where the player appears when entering through the door at [dir]. */
        fun entryPoint(dir: Int): FloatArray = when (dir) {
            N -> floatArrayOf(400f, 82f)
            E -> floatArrayOf(718f, 400f)
            S -> floatArrayOf(400f, 718f)
            else -> floatArrayOf(82f, 400f)
        }
    }

    val dir: Int get() = def.dir
    val target: Int get() = def.target
    val kind: DoorKind get() = def.kind
    val rect: Rect = gapRect(def.dir)
    @JvmField var openAmt = 0f
    @JvmField var wantOpen = false
    @JvmField var flash = 0f

    /** Solid until the 500 ms opening animation has completed. */
    val solid: Boolean get() = openAmt < 1f
    val isOpen: Boolean get() = openAmt >= 1f

    fun update(dt: Float) {
        openAmt = M.approach(openAmt, if (wantOpen) 1f else 0f, dt / 0.5f)
        if (flash > 0f) flash -= dt * 1000f
    }

    fun shouldOpen(prog: ProgressionManager, room: Room): Boolean = when (def.kind) {
        DoorKind.OPEN -> true
        DoorKind.CLEAR -> prog.clearedRooms.contains(room.id)
        DoorKind.GATE -> prog.openedGates.contains(def.gateId)
        DoorKind.BOSS_LOCK -> !room.bossLock
        DoorKind.FRAGMENT -> prog.coreFragments.contains(room.region + 1)
        DoorKind.ACCESS -> prog.hasAccess && prog.coreFragments.size >= 3
    }

    fun inTrigger(px: Float, py: Float): Boolean = when (def.dir) {
        N -> py < 46f && px in 350f..450f
        E -> px > 754f && py in 350f..450f
        S -> py > 754f && px in 350f..450f
        else -> px < 46f && py in 350f..450f
    }
}
