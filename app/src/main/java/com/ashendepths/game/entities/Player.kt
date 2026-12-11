package com.ashendepths.game.entities

import com.ashendepths.game.combat.AbilityType
import com.ashendepths.game.combat.Weapon
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.M
import com.ashendepths.game.core.Solid
import com.ashendepths.game.core.Vector2
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** THE WANDERER. Pure game logic (no Android dependencies) so it can be unit tested. */
class Player : Entity(480f, 400f, 11f) {
    companion object {
        const val MAX_SPEED = 175f
        const val ACCEL = 1100f
        const val DECEL = 1350f
        const val DODGE_SPEED = 410f
        const val DODGE_MS = 180f
        const val DODGE_COOLDOWN = 650f
        const val DODGE_COST = 25f
        const val DODGE_INVULN_MS = 140f
        const val DAMAGE_INVULN_MS = 850f
        const val KNOCKBACK = 160f
        const val KNOCKBACK_MS = 100f
        const val VISIBLE_RADIUS = 14f
        const val DEATH_MS = 450f
    }

    @JvmField var health = 100f
    @JvmField var maxHealth = 100f
    @JvmField var stamina = 100f
    @JvmField var maxStamina = 100f
    @JvmField var speedMult = 1f
    @JvmField var damageMult = 1f
    @JvmField var healMult = 1f
    @JvmField var dodgeCdMult = 1f

    @JvmField var facing = 0f
    @JvmField var lastDirX = 0f
    @JvmField var lastDirY = 0f
    @JvmField var moving = false

    @JvmField var dodgeT = 0f
    @JvmField var dodgeElapsed = 0f
    @JvmField var dodgeCd = 0f
    @JvmField var attackT = -1f
    @JvmField var attackCd = 0f
    @JvmField var weapon = Weapon.ASHEN_BLADE
    @JvmField val hit = HashSet<Any>()

    @JvmField var invulT = 0f
    @JvmField var knockT = 0f
    @JvmField var flashT = 0f
    @JvmField var slowT = 0f
    @JvmField var slowFactor = 0.8f
    @JvmField var staminaDelay = 0f
    @JvmField var dying = false
    @JvmField var deathT = 0f
    @JvmField var walkT = 0f
    @JvmField var animT = 0f
    @JvmField var coreBoost = 0f
    @JvmField val abilityCd = FloatArray(AbilityType.values().size)
    @JvmField var ability = AbilityType.EMBER_BURST

    private val tmp = Vector2()

    val dodging: Boolean get() = dodgeT > 0f
    val dodgeInvulnerable: Boolean get() = dodgeT > 0f && dodgeElapsed < DODGE_INVULN_MS
    val attacking: Boolean get() = attackT >= 0f

    fun reset(px0: Float, py0: Float) {
        x = px0; y = py0; savePrev(); vx = 0f; vy = 0f
        dying = false; deathT = 0f; health = maxHealth; stamina = maxStamina
        dodgeT = 0f; dodgeCd = 0f; attackT = -1f; attackCd = 0f; invulT = 0f; knockT = 0f; flashT = 0f
        slowT = 0f; coreBoost = 0f
        for (i in abilityCd.indices) abilityCd[i] = 0f
    }

    /** dt in seconds; input vector is analog (magnitude clamped to 1). */
    fun update(dt: Float, inx: Float, iny: Float, solid: Solid) {
        val ms = dt * 1000f
        savePrev()
        animT += ms
        if (dying) { deathT += ms; vx = 0f; vy = 0f; return }

        if (invulT > 0f) invulT -= ms
        if (flashT > 0f) flashT -= ms
        if (attackCd > 0f) attackCd -= ms
        if (dodgeCd > 0f) dodgeCd -= ms
        if (slowT > 0f) slowT -= ms
        if (coreBoost > 0f) coreBoost -= ms
        for (i in abilityCd.indices) if (abilityCd[i] > 0f) abilityCd[i] -= ms
        if (staminaDelay > 0f) staminaDelay -= ms else stamina = min(maxStamina, stamina + 30f * dt)

        var ix = inx
        var iy = iny
        val mag = M.len(ix, iy)
        if (mag > 1f) { ix /= mag; iy /= mag }
        val nx = if (mag > 0.0001f) inx / mag else 0f
        val ny = if (mag > 0.0001f) iny / mag else 0f

        if (dodgeT > 0f) {
            dodgeElapsed += ms
            dodgeT -= ms
            val k = 0.88f.pow(dt * 60f)
            vx *= k; vy *= k
            if (dodgeT <= 0f) { dodgeT = 0f; dodgeElapsed = 0f }
        } else if (knockT > 0f) {
            knockT -= ms
        } else {
            val slow = if (slowT > 0f) slowFactor else 1f
            val maxV = MAX_SPEED * speedMult * slow
            if (mag > 0.0001f) {
                val tx = ix * maxV
                val ty = iy * maxV
                val dvx = tx - vx
                val dvy = ty - vy
                val dl = M.len(dvx, dvy)
                val step = ACCEL * dt
                if (dl <= step) { vx = tx; vy = ty } else { vx += dvx / dl * step; vy += dvy / dl * step }
                lastDirX = nx; lastDirY = ny
                if (attackT < 0f) facing = kotlin.math.atan2(ny, nx)
            } else {
                val sp = M.len(vx, vy)
                if (sp > 0f) {
                    val ns = max(0f, sp - DECEL * dt)
                    vx *= ns / sp; vy *= ns / sp
                }
            }
            val sp2 = M.len(vx, vy)
            if (sp2 > maxV && maxV > 0f) { vx *= maxV / sp2; vy *= maxV / sp2 }
        }

        // integrate with per-axis collision resolution (no corner clipping)
        tmp.set(x, y)
        val tx0 = tmp.x + vx * dt
        tmp.x = tx0
        solid.resolve(tmp, radius, false)
        if (abs(tmp.x - tx0) > 0.001f) vx = 0f
        val ty0 = tmp.y + vy * dt
        tmp.y = ty0
        solid.resolve(tmp, radius, false)
        if (abs(tmp.y - ty0) > 0.001f) vy = 0f
        x = tmp.x; y = tmp.y

        moving = M.len(vx, vy) > 12f
        if (moving && !dodging) walkT += ms

        if (attackT >= 0f) {
            attackT += ms
            if (attackT >= weapon.animMs) { attackT = -1f; hit.clear() }
        }
    }

    fun tryDodge(inx: Float, iny: Float): Boolean {
        if (dying || dodgeT > 0f || dodgeCd > 0f || stamina < DODGE_COST) return false
        var dx = inx
        var dy = iny
        var l = M.len(dx, dy)
        if (l < 0.2f) { dx = lastDirX; dy = lastDirY; l = M.len(dx, dy) }
        if (l < 0.0001f) { dx = kotlin.math.cos(facing); dy = kotlin.math.sin(facing); l = 1f }
        dx /= l; dy /= l
        vx = dx * DODGE_SPEED; vy = dy * DODGE_SPEED
        dodgeT = DODGE_MS; dodgeElapsed = 0f
        dodgeCd = DODGE_COOLDOWN * dodgeCdMult
        stamina -= DODGE_COST
        staminaDelay = 600f
        attackT = -1f; hit.clear()
        return true
    }

    fun tryAttack(): Boolean {
        if (dying || dodgeT > 0f || attackCd > 0f || attackT >= 0f) return false
        attackT = 0f
        attackCd = weapon.cooldownMs
        hit.clear()
        return true
    }

    /** Returns true if damage was applied (not blocked by invulnerability). */
    fun takeDamage(dmg: Float, kx: Float, ky: Float): Boolean {
        if (dying || invulT > 0f || dodgeInvulnerable) return false
        health -= dmg
        invulT = DAMAGE_INVULN_MS
        flashT = 120f
        vx = kx * KNOCKBACK; vy = ky * KNOCKBACK
        knockT = KNOCKBACK_MS
        attackT = -1f; hit.clear()
        if (health <= 0f) { health = 0f; dying = true; deathT = 0f }
        return true
    }

    fun takeDot(amount: Float) {
        if (dying) return
        health -= amount
        if (health <= 0f) { health = 0f; dying = true; deathT = 0f }
    }

    fun heal(amount: Float) {
        health = min(maxHealth, health + amount * healMult)
    }

    val deathScale: Float get() = if (!dying) 1f else max(0f, 1f - deathT / DEATH_MS)
}
