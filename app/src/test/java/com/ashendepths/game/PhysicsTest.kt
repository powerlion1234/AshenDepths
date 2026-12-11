package com.ashendepths.game

import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.Rect
import com.ashendepths.game.core.Solid
import com.ashendepths.game.core.Vector2
import com.ashendepths.game.engine.GameClock
import com.ashendepths.game.entities.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsTest {
    private class Open : Solid { override fun resolve(p: Vector2, r: Float, flying: Boolean) {} }
    private class Walls(val rects: List<Rect>) : Solid {
        override fun resolve(p: Vector2, r: Float, flying: Boolean) { Collision.resolve(p, r, rects) }
    }
    private val dt = 1f / 60f

    @Test fun playerAcceleratesAndNeverExceedsMaxSpeed() {
        val p = Player()
        for (i in 0 until 120) p.update(dt, 1f, 0f, Open())
        val speed = kotlin.math.hypot(p.vx, p.vy)
        assertEquals(Player.MAX_SPEED, speed, 0.5f)
        assertTrue(speed <= Player.MAX_SPEED + 0.01f)
    }

    @Test fun diagonalInputIsNormalised() {
        val p = Player()
        for (i in 0 until 120) p.update(dt, 1f, 1f, Open())
        assertTrue(kotlin.math.hypot(p.vx, p.vy) <= Player.MAX_SPEED + 0.01f)
    }

    @Test fun playerDeceleratesToStop() {
        val p = Player()
        for (i in 0 until 60) p.update(dt, 1f, 0f, Open())
        for (i in 0 until 30) p.update(dt, 0f, 0f, Open())
        assertEquals(0f, p.vx, 0.001f)
    }

    @Test fun dodgeConsumesStaminaAndStartsCooldown() {
        val p = Player()
        assertTrue(p.tryDodge(1f, 0f))
        assertEquals(75f, p.stamina, 0.001f)
        assertTrue(p.dodging)
        assertEquals(Player.DODGE_COOLDOWN, p.dodgeCd, 0.001f)
        assertFalse(p.tryDodge(1f, 0f)) // cooldown / already dodging
    }

    @Test fun dodgeLastsOneEightyMillisecondsWithShortInvulnerability() {
        val p = Player()
        p.tryDodge(1f, 0f)
        assertTrue(p.dodgeInvulnerable)
        for (i in 0 until 9) p.update(dt, 1f, 0f, Open()) // 150 ms
        assertFalse(p.dodgeInvulnerable)
        assertTrue(p.dodging)
        for (i in 0 until 3) p.update(dt, 1f, 0f, Open()) // 200 ms total
        assertFalse(p.dodging)
    }

    @Test fun dodgeNeedsStamina() {
        val p = Player()
        p.stamina = 10f
        assertFalse(p.tryDodge(1f, 0f))
    }

    @Test fun staminaRegeneratesAfterDelay() {
        val p = Player()
        p.tryDodge(1f, 0f)
        for (i in 0 until 120) p.update(dt, 0f, 0f, Open())
        assertTrue(p.stamina > 75f)
    }

    @Test fun wallStopsPlayerAndAllowsSliding() {
        val wall = Walls(listOf(Rect(100f, 0f, 20f, 400f)))
        val p = Player()
        p.x = 60f; p.y = 200f
        for (i in 0 until 120) p.update(dt, 1f, 0.5f, wall)
        assertTrue(p.x <= 100f - p.radius + 0.01f)
        assertTrue(p.y > 200f) // slid along the wall
    }

    @Test fun circleRectResolvePushesOut() {
        val v = Vector2(98f, 50f)
        Collision.resolve(v, 11f, listOf(Rect(100f, 0f, 50f, 100f)))
        assertTrue(v.x <= 100f - 11f + 0.01f)
    }

    @Test fun circleOverlapAndSegmentBlocking() {
        assertTrue(Collision.circles(0f, 0f, 5f, 8f, 0f, 5f))
        assertFalse(Collision.circles(0f, 0f, 5f, 20f, 0f, 5f))
        val r = listOf(Rect(40f, 0f, 20f, 100f))
        assertTrue(Collision.segmentBlocked(0f, 50f, 100f, 50f, r))
        assertFalse(Collision.segmentBlocked(0f, 150f, 100f, 150f, r))
    }

    @Test fun fixedTimestepClockCapsCatchUp() {
        val c = GameClock()
        assertEquals(1, c.advance(1f / 60f + 0.0001f))
        assertEquals(GameClock.MAX_UPDATES, c.advance(10f))
        assertTrue(c.alpha in 0f..1f)
    }
}
