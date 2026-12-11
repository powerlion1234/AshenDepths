package com.ashendepths.game.input

import com.ashendepths.game.core.M
import java.util.concurrent.ConcurrentLinkedQueue

/** Button geometry in logical units (960x540). x is mirrored for the left-handed layout. */
object Controls {
    const val ATTACK_X = 835f; const val ATTACK_Y = 310f; const val ATTACK_R = 55f
    const val DODGE_X = 825f; const val DODGE_Y = 425f; const val DODGE_R = 48f
    const val SPECIAL_X = 720f; const val SPECIAL_Y = 425f; const val SPECIAL_R = 42f
    const val INTERACT_X = 690f; const val INTERACT_Y = 255f; const val INTERACT_R = 36f
    const val WEAPON_X = 625f; const val WEAPON_Y = 425f; const val WEAPON_R = 24f
    const val ABILITY_X = 720f; const val ABILITY_Y = 360f; const val ABILITY_R = 20f
    const val PAUSE_X = 925f; const val PAUSE_Y = 28f; const val PAUSE_R = 22f
    const val STICK_X = 115f; const val STICK_Y = 415f
    fun mx(x: Float, left: Boolean): Float = if (left) 960f - x else x
}

/** Game-thread input state. Drains the touch queue once per tick and exposes edge-triggered actions. */
class InputManager {
    val queue = ConcurrentLinkedQueue<TouchEvt>()
    val stick = VirtualJoystick()

    @JvmField var moveX = 0f
    @JvmField var moveY = 0f
    @JvmField var attackHeld = false
    @JvmField var attackPressed = false
    @JvmField var dodgePressed = false
    @JvmField var specialPressed = false
    @JvmField var interactPressed = false
    @JvmField var swapWeapon = false
    @JvmField var swapAbility = false
    @JvmField var pausePressed = false
    @JvmField var attackAnimMs = 0f

    // menu interaction
    @JvmField var tapped = false
    @JvmField var tapX = 0f
    @JvmField var tapY = 0f
    @JvmField var pointerDown = false
    @JvmField var pointerX = 0f
    @JvmField var pointerY = 0f

    // context set by the engine each frame
    @JvmField var gameplay = false
    @JvmField var leftHanded = false
    @JvmField var interactVisible = false
    @JvmField var weaponChip = false
    @JvmField var abilityChip = false

    // roles: 0 none, 1 stick, 2 attack, 3 dodge, 4 special, 5 other button
    private val roles = IntArray(32)

    private fun inCircle(x: Float, y: Float, cx: Float, cy: Float, r: Float) = M.dist(x, y, cx, cy) <= r + 10f

    fun poll() {
        while (true) {
            val ev = queue.poll() ?: break
            val id = ev.id and 31
            if (!gameplay) {
                when (ev.type) {
                    TouchController.DOWN -> { tapped = true; tapX = ev.x; tapY = ev.y; pointerDown = true; pointerX = ev.x; pointerY = ev.y }
                    TouchController.MOVE -> { pointerX = ev.x; pointerY = ev.y }
                    TouchController.UP -> { pointerDown = false; pointerX = ev.x; pointerY = ev.y }
                }
                continue
            }
            when (ev.type) {
                TouchController.DOWN -> onDown(id, ev.x, ev.y)
                TouchController.MOVE -> if (roles[id] == 1 && stick.active) stick.move(ev.x, ev.y)
                TouchController.UP -> onUp(id)
            }
        }
        moveX = stick.outX
        moveY = stick.outY
    }

    private fun onDown(id: Int, x: Float, y: Float) {
        val l = leftHanded
        when {
            inCircle(x, y, Controls.PAUSE_X, Controls.PAUSE_Y, Controls.PAUSE_R) -> { pausePressed = true; roles[id] = 5 }
            inCircle(x, y, Controls.mx(Controls.ATTACK_X, l), Controls.ATTACK_Y, Controls.ATTACK_R) -> {
                attackPressed = true; attackHeld = true; roles[id] = 2; attackAnimMs = 100f
            }
            inCircle(x, y, Controls.mx(Controls.DODGE_X, l), Controls.DODGE_Y, Controls.DODGE_R) -> { dodgePressed = true; roles[id] = 3 }
            inCircle(x, y, Controls.mx(Controls.SPECIAL_X, l), Controls.SPECIAL_Y, Controls.SPECIAL_R) -> { specialPressed = true; roles[id] = 4 }
            interactVisible && inCircle(x, y, Controls.mx(Controls.INTERACT_X, l), Controls.INTERACT_Y, Controls.INTERACT_R) -> { interactPressed = true; roles[id] = 5 }
            weaponChip && inCircle(x, y, Controls.mx(Controls.WEAPON_X, l), Controls.WEAPON_Y, Controls.WEAPON_R) -> { swapWeapon = true; roles[id] = 5 }
            abilityChip && inCircle(x, y, Controls.mx(Controls.ABILITY_X, l), Controls.ABILITY_Y, Controls.ABILITY_R) -> { swapAbility = true; roles[id] = 5 }
            (if (l) x > 528f else x < 432f) && !stick.active -> { stick.begin(id, x, y); roles[id] = 1 }
        }
    }

    private fun onUp(id: Int) {
        when (roles[id]) {
            1 -> stick.end()
            2 -> attackHeld = false
        }
        roles[id] = 0
    }

    /** Clears one-shot flags after the simulation has consumed them. */
    fun endFrame() {
        attackPressed = false; dodgePressed = false; specialPressed = false; interactPressed = false
        swapWeapon = false; swapAbility = false; pausePressed = false; tapped = false
        if (attackAnimMs > 0f) attackAnimMs -= 16.7f
    }

    /** Releases everything (used when the game pauses or loses focus). */
    fun releaseAll() {
        stick.end(); attackHeld = false
        for (i in roles.indices) roles[i] = 0
        moveX = 0f; moveY = 0f; pointerDown = false
    }

    val attackScale: Float get() = if (attackHeld) 0.9f else if (attackAnimMs > 0f) 0.9f + 0.1f * (1f - attackAnimMs / 100f) else 1f
}
