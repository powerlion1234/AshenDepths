package com.ashendepths.game

import com.ashendepths.game.bosses.ForgeTitan
import com.ashendepths.game.bosses.HollowKing
import com.ashendepths.game.bosses.LastEmber
import com.ashendepths.game.bosses.RootMother
import com.ashendepths.game.bosses.Warden
import com.ashendepths.game.combat.Attack
import com.ashendepths.game.combat.DamageSystem
import com.ashendepths.game.combat.Weapon
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.M
import com.ashendepths.game.entities.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatTest {
    @Test fun bladeHitsInFrontButNotBehind() {
        val w = Weapon.ASHEN_BLADE
        assertTrue(Attack.hits(w, 0f, 0f, 0f, 30f, 0f, 12f))
        assertFalse(Attack.hits(w, 0f, 0f, 0f, -30f, 0f, 12f))
        assertFalse(Attack.hits(w, 0f, 0f, 0f, 120f, 0f, 12f)) // out of range
    }

    @Test fun spearHitsMultipleEnemiesInALine() {
        val w = Weapon.ROOT_SPEAR
        assertTrue(Attack.hits(w, 0f, 0f, 0f, 30f, 2f, 12f))
        assertTrue(Attack.hits(w, 0f, 0f, 0f, 70f, -3f, 12f))
        assertFalse(Attack.hits(w, 0f, 0f, 0f, 40f, 60f, 12f))
    }

    @Test fun weaponStatsMatchSpec() {
        assertEquals(24f, Weapon.ASHEN_BLADE.damage, 0f)
        assertEquals(320f, Weapon.ASHEN_BLADE.cooldownMs, 0f)
        assertEquals(34f, Weapon.ROOT_SPEAR.damage, 0f)
        assertEquals(52f, Weapon.FORGE_HAMMER.damage, 0f)
        assertEquals(780f, Weapon.FORGE_HAMMER.cooldownMs, 0f)
    }

    @Test fun shieldBlocksSixtyFivePercent() {
        assertEquals(35f, DamageSystem.shieldedDamage(100f, true), 0.001f)
        assertEquals(100f, DamageSystem.shieldedDamage(100f, false), 0.001f)
    }

    @Test fun invulnerabilityBlocksRepeatedDamage() {
        val p = Player()
        assertTrue(p.takeDamage(10f, 1f, 0f))
        assertFalse(p.takeDamage(10f, 1f, 0f))
        assertEquals(90f, p.health, 0.001f)
        assertEquals(Player.DAMAGE_INVULN_MS, p.invulT, 0.001f)
    }

    @Test fun dodgeInvulnerabilityPreventsDamage() {
        val p = Player()
        p.tryDodge(1f, 0f)
        assertFalse(p.takeDamage(10f, 1f, 0f))
        assertEquals(100f, p.health, 0f)
    }

    @Test fun knockbackIsApplied() {
        val p = Player()
        p.takeDamage(10f, 1f, 0f)
        assertEquals(Player.KNOCKBACK, p.vx, 0.001f)
        assertTrue(p.knockT > 0f)
    }

    @Test fun playerDiesAtZeroHealth() {
        val p = Player()
        p.takeDamage(500f, 0f, 1f)
        assertTrue(p.dying)
        assertEquals(0f, p.health, 0f)
    }

    @Test fun healingNeverExceedsMaximum() {
        val p = Player()
        p.health = 90f
        p.heal(25f)
        assertEquals(100f, p.health, 0f)
    }

    @Test fun projectileCircleCollision() {
        assertTrue(Collision.circles(0f, 0f, 6f, 14f, 0f, 11f))
        assertFalse(Collision.circles(0f, 0f, 6f, 30f, 0f, 11f))
    }

    @Test fun bossPhaseThresholds() {
        assertEquals(1, Warden.phaseOf(1.0f)); assertEquals(2, Warden.phaseOf(0.5f)); assertEquals(3, Warden.phaseOf(0.2f))
        assertEquals(1, RootMother.phaseOf(0.8f)); assertEquals(2, RootMother.phaseOf(0.4f))
        assertEquals(1, ForgeTitan.phaseOf(0.7f)); assertEquals(2, ForgeTitan.phaseOf(0.59f))
        assertEquals(1, HollowKing.phaseOf(0.6f)); assertEquals(2, HollowKing.phaseOf(0.4f)); assertEquals(3, HollowKing.phaseOf(0.1f))
        assertEquals(1, LastEmber.phaseOf(0.9f)); assertEquals(2, LastEmber.phaseOf(0.5f)); assertEquals(3, LastEmber.phaseOf(0.2f))
    }

    @Test fun bossHealthMatchesSpec() {
        assertEquals(900f, Warden(0f, 0f).maxHp, 0f)
        assertEquals(1300f, RootMother(0f, 0f).maxHp, 0f)
        assertEquals(1700f, ForgeTitan(0f, 0f).maxHp, 0f)
        assertEquals(2200f, HollowKing(0f, 0f).maxHp, 0f)
        assertEquals(3000f, LastEmber(0f, 0f).maxHp, 0f)
    }

    @Test fun angleHelpersWrapCorrectly() {
        assertEquals(0.2f, M.angDiff(3.0f, 3.2f), 0.001f)
        assertTrue(kotlin.math.abs(M.angDiff(3.0f, -3.0f)) < 0.3f)
    }
}
