package com.ashendepths.game.combat

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.core.M
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Destructible
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.PickupKind
import com.ashendepths.game.entities.St
import com.ashendepths.game.bosses.Boss
import com.ashendepths.game.rendering.Palette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object CombatSystem {

    fun update(e: GameEngine, dt: Float) {
        updatePlayerAttack(e)
        updateAreas(e, dt)
    }

    private fun updatePlayerAttack(e: GameEngine) {
        val p = e.player
        val w = p.weapon
        if (p.attackT < w.hitFrom || p.attackT > w.hitTo || p.dying) return
        val dmg = w.damage * p.damageMult
        for (en in e.enemies) {
            if (en.state == St.DEAD || p.hit.contains(en)) continue
            if (Attack.hits(w, p.x, p.y, p.facing, en.x, en.y, en.radius) &&
                e.room.segmentClear(p.x, p.y, en.x, en.y)) {
                p.hit.add(en)
                damageEnemy(e, en, dmg, p.x, p.y, w.knockback, false)
            }
        }
        val b = e.boss
        if (b != null && !b.dying && !b.untargetable && !p.hit.contains(b) &&
            Attack.hits(w, p.x, p.y, p.facing, b.x, b.y, b.radius) && e.room.segmentClear(p.x, p.y, b.x, b.y)) {
            p.hit.add(b)
            damageBoss(e, b, dmg, p.x, p.y, false)
        }
        for (c in e.room.crates) {
            if (!c.alive || p.hit.contains(c)) continue
            if (Attack.hits(w, p.x, p.y, p.facing, c.x, c.y, 15f)) {
                p.hit.add(c)
                damageCrate(e, c, dmg)
            }
        }
    }

    fun damageEnemy(e: GameEngine, en: Enemy, base: Float, fromX: Float, fromY: Float, knock: Float, special: Boolean) {
        val dmg = base * en.damageFactor(fromX, fromY)
        var dx = en.x - fromX
        var dy = en.y - fromY
        val l = M.len(dx, dy)
        if (l > 0.001f) { dx /= l; dy /= l } else { dx = 1f; dy = 0f }
        en.hurt(e, dmg, dx, dy, knock)
        e.damageText(en.x, en.y - en.radius - 8f, dmg, special)
        e.audio.play(SoundId.ENEMY_HIT)
        e.hitStop.trigger(if (en.heavy) 45f else 25f)
        e.particles.emit(en.x, en.y, 6, 45f, 110f, 180f, Palette.PARTICLE_A, Palette.PARTICLE_B)
        e.shake.trigger(2f, 80f)
    }

    fun damageBoss(e: GameEngine, b: Boss, base: Float, fromX: Float, fromY: Float, special: Boolean) {
        var dx = b.x - fromX
        var dy = b.y - fromY
        val l = M.len(dx, dy)
        if (l > 0.001f) { dx /= l; dy /= l }
        b.hurt(e, base, dx, dy)
        e.damageText(b.x, b.y - b.radius - 10f, base, special)
        e.audio.play(SoundId.ENEMY_HIT)
        e.hitStop.trigger(55f)
        e.particles.emit(b.x + dx * -b.radius * 0.4f, b.y, 6, 45f, 110f, 180f, Palette.PARTICLE_A, Palette.PARTICLE_B)
        e.shake.trigger(2f, 80f)
    }

    fun damageCrate(e: GameEngine, c: Destructible, dmg: Float) {
        c.hp -= dmg
        c.flash = 100f
        e.audio.play(SoundId.ENEMY_HIT)
        e.particles.emit(c.x, c.y, 4, 30f, 90f, 200f, Palette.WALL_HI, Palette.WALL, 2.5f)
        if (c.hp <= 0f) {
            c.alive = false
            e.room.rebuildSolids()
            e.particles.emit(c.x, c.y, 10, 40f, 130f, 320f, Palette.WALL_HI, Palette.WALL, 3f)
            e.shake.trigger(2f, 80f)
            if (e.rng.chance(0.5f)) e.spawnPickup(PickupKind.ASH, c.x, c.y, 1)
        }
    }

    // ---------------------------------------------------------------- areas
    private fun updateAreas(e: GameEngine, dt: Float) {
        val ms = dt * 1000f
        val p = e.player
        var i = e.areas.size - 1
        while (i >= 0) {
            val a = e.areas[i]
            val prevT = a.t
            a.t += ms
            when (a.kind) {
                AreaKind.POISON -> {
                    if (!p.dying && M.dist(a.x, a.y, p.x, p.y) <= a.r + p.radius * 0.5f) {
                        DamageSystem.playerDot(e, a.dps * dt)
                    }
                    if (a.t >= a.dur) a.done = true
                }
                AreaKind.WAVE -> {
                    if (a.t >= a.warn) {
                        val cur = a.speed * (a.t - a.warn) / 1000f
                        if (cur >= a.r) a.done = true
                        else if (!a.fired && abs(M.dist(a.x, a.y, p.x, p.y) - cur) <= a.thick / 2f + p.radius * 0.6f) {
                            if (DamageSystem.playerHit(e, a.dmg, a.x, a.y, if (a.boss) 9f else 7f, if (a.boss) 220f else 180f)) a.fired = true
                        }
                    }
                }
                AreaKind.BLAST -> {
                    if (!a.fired && a.t >= a.warn) {
                        a.fired = true
                        e.particles.emit(a.x, a.y, 10, 50f, 170f, 360f, Palette.PARTICLE_A, Palette.ENEMY_WARN, 3f)
                        e.shake.trigger(if (a.boss) 7f else 4f, 160f)
                        e.rings.add(com.ashendepths.game.effects.Ring(a.x, a.y, a.r, 260f, Palette.ENEMY_WARN))
                        if (a.dmg > 0f && !p.dying && M.dist(a.x, a.y, p.x, p.y) <= a.r + p.radius * 0.5f) {
                            DamageSystem.playerHit(e, a.dmg, a.x, a.y, if (a.boss) 9f else 6f, 200f)
                        }
                    }
                    if (a.t >= a.warn + 260f) a.done = true
                }
                AreaKind.SWEEP -> {
                    if (!a.fired && a.t >= a.warn) {
                        a.fired = true
                        e.shake.trigger(7f, 170f)
                        val d = M.dist(a.x, a.y, p.x, p.y)
                        if (!p.dying && d <= a.r + p.radius * 0.5f) {
                            val ang = M.angle(a.x, a.y, p.x, p.y)
                            if (abs(M.angDiff(a.angle, ang)) <= a.arc || d < p.radius + 12f) {
                                DamageSystem.playerHit(e, a.dmg, a.x, a.y, 9f, 200f)
                            }
                        }
                    }
                    if (a.t >= a.warn + 260f) a.done = true
                }
                AreaKind.BEAM -> {
                    if (a.t >= a.warn) {
                        a.angle += a.spin * dt
                        val dx = p.x - a.x
                        val dy = p.y - a.y
                        val fx = cos(a.angle)
                        val fy = sin(a.angle)
                        val along = dx * fx + dy * fy
                        val perp = abs(-dx * fy + dy * fx)
                        if (!p.dying && along >= 0f && along <= a.r && perp <= a.thick / 2f + p.radius * 0.6f) {
                            DamageSystem.playerHit(e, a.dmg, a.x, a.y, 5f, 150f)
                        }
                        if (a.t >= a.warn + a.dur) a.done = true
                    }
                }
            }
            if (prevT < a.warn && a.t >= a.warn && a.kind == AreaKind.BEAM) e.shake.trigger(4f, 150f)
            if (a.done) e.areas.removeAt(i)
            i--
        }
    }
}
