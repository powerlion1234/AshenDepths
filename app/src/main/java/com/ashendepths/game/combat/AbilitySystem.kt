package com.ashendepths.game.combat

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.core.M
import com.ashendepths.game.effects.Ring
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.St
import com.ashendepths.game.rendering.Palette

enum class AbilityType(val label: String, val radius: Float, val damage: Float, val cooldownMs: Float) {
    EMBER_BURST("Ember Burst", 90f, 40f, 8000f),
    ROOT_BIND("Root Bind", 110f, 0f, 10000f),
    FORGE_IMPACT("Forge Impact", 105f, 65f, 12000f)
}

object AbilitySystem {
    fun ready(e: GameEngine): Boolean {
        val p = e.player
        return !p.dying && e.prog.unlockedAbilities.contains(p.ability.name) && p.abilityCd[p.ability.ordinal] <= 0f
    }

    fun use(e: GameEngine): Boolean {
        if (!ready(e)) return false
        val p = e.player
        val a = p.ability
        p.abilityCd[a.ordinal] = a.cooldownMs
        p.coreBoost = 500f
        e.audio.play(SoundId.ABILITY)
        when (a) {
            AbilityType.EMBER_BURST -> {
                e.rings.add(Ring(p.x, p.y, a.radius, 380f, Palette.PARTICLE_B))
                e.particles.emit(p.x, p.y, 8, 90f, 200f, 420f, Palette.PARTICLE_A, Palette.PARTICLE_B, 3f)
                e.shake.trigger(3f, 120f)
                radialHit(e, a.radius, a.damage * p.damageMult, 260f)
            }
            AbilityType.ROOT_BIND -> {
                e.rings.add(Ring(p.x, p.y, a.radius, 450f, Palette.POISON))
                e.particles.emit(p.x, p.y, 10, 40f, 120f, 500f, Palette.POISON, Palette.LEAF, 3f)
                for (en in e.enemies) {
                    if (en.state != St.DEAD && M.dist(p.x, p.y, en.x, en.y) <= a.radius + en.radius) {
                        en.slowT = 2500f; en.slowFactor = 0.4f
                    }
                }
                val b = e.boss
                if (b != null && !b.dying && M.dist(p.x, p.y, b.x, b.y) <= a.radius + b.radius) {
                    b.slowT = 2500f
                }
            }
            AbilityType.FORGE_IMPACT -> {
                e.rings.add(Ring(p.x, p.y, a.radius, 420f, Palette.HOT))
                e.particles.emit(p.x, p.y, 16, 60f, 220f, 500f, Palette.HOT, Palette.HEAT, 3.5f)
                e.shake.trigger(7f, 180f)
                e.hitStop.trigger(45f)
                radialHit(e, a.radius, a.damage * p.damageMult, 320f)
            }
        }
        return true
    }

    private fun radialHit(e: GameEngine, radius: Float, dmg: Float, knock: Float) {
        val p = e.player
        for (en in e.enemies) {
            if (en.state == St.DEAD) continue
            if (M.dist(p.x, p.y, en.x, en.y) <= radius + en.radius && e.room.segmentClear(p.x, p.y, en.x, en.y)) {
                CombatSystem.damageEnemy(e, en, dmg, p.x, p.y, knock, true)
            }
        }
        val b = e.boss
        if (b != null && !b.dying && !b.untargetable && M.dist(p.x, p.y, b.x, b.y) <= radius + b.radius) {
            CombatSystem.damageBoss(e, b, dmg, p.x, p.y, true)
        }
        for (c in e.room.crates) {
            if (c.alive && M.dist(p.x, p.y, c.x, c.y) <= radius + 15f) CombatSystem.damageCrate(e, c, dmg)
        }
    }
}
