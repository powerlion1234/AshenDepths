package com.ashendepths.game.combat

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.rendering.Palette

object DamageSystem {
    /** Frontal shield blocks 65% of the damage. */
    fun shieldedDamage(dmg: Float, frontal: Boolean): Float = if (frontal) dmg * 0.35f else dmg

    /** Applies damage to the player (respecting invulnerability) and triggers all feedback. */
    fun playerHit(e: GameEngine, dmg: Float, fromX: Float, fromY: Float,
                  shakeStr: Float = 5f, shakeMs: Float = 150f): Boolean {
        val p = e.player
        var dx = p.x - fromX
        var dy = p.y - fromY
        val l = M.len(dx, dy)
        if (l > 0.001f) { dx /= l; dy /= l } else { dx = 0f; dy = 1f }
        if (!p.takeDamage(dmg, dx, dy)) return false
        e.shake.trigger(shakeStr, shakeMs)
        e.hitStop.trigger(50f)
        e.flash.trigger(Palette.WHITE, 35, 70f)
        e.audio.play(SoundId.PLAYER_DAMAGE)
        e.vibrate(40L)
        e.particles.emit(p.x, p.y, 6, 40f, 110f, 220f, Palette.HEALTH, Palette.WHITE, 2.5f)
        if (p.dying) e.onPlayerDeath()
        return true
    }

    /** Continuous damage (poison, plants) that ignores invulnerability frames. */
    fun playerDot(e: GameEngine, amount: Float) {
        val p = e.player
        if (p.dying) return
        p.takeDot(amount)
        if (p.dying) e.onPlayerDeath()
    }
}
