package com.ashendepths.game

import com.ashendepths.game.audio.AudioSynthesizer
import com.ashendepths.game.audio.SoundEffect
import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.audio.VoiceMixer
import com.ashendepths.game.input.VirtualJoystick
import com.ashendepths.game.world.Door
import com.ashendepths.game.world.RoomFactory
import com.ashendepths.game.world.RoomGraph
import com.ashendepths.game.world.RoomType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldTest {
    @Test fun allRoomsAreReachableFromTheStart() {
        val seen = RoomGraph.reachable(0)
        for (id in RoomGraph.allRooms()) assertTrue("room $id unreachable", seen.contains(id))
        assertEquals(29, seen.size)
    }

    @Test fun roomGraphIsSymmetric() { assertTrue(RoomGraph.isSymmetric()) }

    @Test fun worldHasSpecifiedRoomCounts() {
        var normal = 0; var boss = 0; var treasure = 0; var finalRooms = 0
        for (id in RoomGraph.allRooms()) when (RoomFactory.create(id).type) {
            RoomType.BOSS -> boss++
            RoomType.TREASURE -> treasure++
            RoomType.FINAL -> finalRooms++
            else -> normal++
        }
        assertEquals(20, normal); assertEquals(4, boss); assertEquals(4, treasure); assertEquals(1, finalRooms)
    }

    @Test fun combatRoomsHaveEnoughValidSpawnPoints() {
        for (id in RoomGraph.allRooms()) {
            val r = RoomFactory.create(id)
            if (r.enemyPlan.isEmpty()) continue
            assertTrue("room $id has too few spawn points", r.spawnPoints.size >= r.enemyPlan.size + 2)
            assertTrue(r.enemyPlan.size in 2..5)
            for (sp in r.spawnPoints) assertTrue(r.spotFree(sp.x, sp.y, 18f))
        }
    }

    @Test fun entryPointsAreInsideOpenGround() {
        for (id in RoomGraph.allRooms()) {
            val r = RoomFactory.create(id)
            for (d in r.doors) {
                val e = Door.entryPoint(d.dir)
                assertTrue("room $id door ${d.dir} entry blocked", !r.pointBlocked(e[0], e[1], 11f))
            }
        }
    }

    @Test fun guardianRoomsContainOneElite() {
        for (id in RoomGraph.allRooms()) {
            val r = RoomFactory.create(id)
            if (r.type == RoomType.GUARDIAN) assertEquals(1, r.enemyPlan.count { it.elite })
        }
    }

    @Test fun roomsAreDeterministic() {
        val a = RoomFactory.create(9); val b = RoomFactory.create(9)
        assertEquals(a.obstacles.size, b.obstacles.size)
        assertTrue(a.marks.contentEquals(b.marks))
    }

    @Test fun joystickDeadzoneAndClamp() {
        val j = VirtualJoystick()
        j.begin(0, 100f, 100f)
        j.move(104f, 100f)
        assertEquals(0f, j.outX, 0f)
        j.move(300f, 100f)
        assertEquals(1f, j.outX, 0.001f)
        assertEquals(176f, j.kx, 0.001f) // knob clamped to radius 76
        j.move(138f, 100f)
        assertEquals(0.5f, j.outX, 0.001f)
        j.end(); assertFalse(j.active)
    }

    @Test fun audioEffectsRenderWithSpecDurations() {
        val foot = SoundEffect.ALL.first { it.id == SoundId.FOOTSTEP }
        assertEquals(65f, foot.durationMs, 0f)
        val buf = AudioSynthesizer.render(foot)
        assertEquals((65f * 44100 / 1000f).toInt(), buf.size)
        for (e in SoundEffect.ALL) for (s in AudioSynthesizer.render(e)) assertTrue(s in -1f..1f)
        assertEquals(320f, SoundEffect.ALL.first { it.id == SoundId.PICKUP }.durationMs, 0f)
    }

    @Test fun mixerLimitsVoicesAndKeepsHighPriority() {
        val m = VoiceMixer(12)
        for (i in 0 until 12) assertTrue(m.add(FloatArray(100), 1f, 1))
        assertFalse(m.add(FloatArray(100), 1f, 1))       // not better than the lowest priority
        assertTrue(m.add(FloatArray(100), 1f, 10))       // replaces a low priority voice
        assertEquals(12, m.voices.size)
        val out = FloatArray(200)
        m.mix(out, 200)
        assertEquals(0, m.voices.size)                   // all finished and released
    }
}
