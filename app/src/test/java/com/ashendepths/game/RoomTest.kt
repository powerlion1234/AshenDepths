package com.ashendepths.game

import com.ashendepths.game.core.Vector2
import com.ashendepths.game.entities.Player
import com.ashendepths.game.progression.ProgressionManager
import com.ashendepths.game.world.Door
import com.ashendepths.game.world.Hazard
import com.ashendepths.game.world.HazardKind
import com.ashendepths.game.world.RoomFactory
import com.ashendepths.game.world.RoomGraph
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomTest {
    private val dt = 1f / 60f

    @Test fun clearDoorOpensOnlyAfterRoomIsCleared() {
        val prog = ProgressionManager()
        val room = RoomFactory.create(3)
        val d = room.doorAt(Door.E)!!
        assertFalse(d.shouldOpen(prog, room))
        prog.clearedRooms.add(3)
        assertTrue(d.shouldOpen(prog, room))
    }

    @Test fun fragmentDoorUnlocksWithCoreFragment() {
        val prog = ProgressionManager()
        val boss = RoomFactory.create(5)
        val exit = boss.doorAt(Door.E)!!
        assertFalse(exit.shouldOpen(prog, boss))
        prog.collectFragment(1)
        assertTrue(exit.shouldOpen(prog, boss))
        // the final chamber needs the access key and all three fragments
        val king = RoomFactory.create(26)
        val access = king.doorAt(Door.E)!!
        prog.collectFragment(2); prog.collectFragment(3)
        assertFalse(access.shouldOpen(prog, king))
        prog.hasAccess = true
        assertTrue(access.shouldOpen(prog, king))
    }

    @Test fun hiddenGateOpensWithSwitchAndBossRoomLocksDuringFight() {
        val prog = ProgressionManager()
        val hazard = RoomFactory.create(2)
        val gate = hazard.doorAt(Door.N)!!
        assertFalse(gate.shouldOpen(prog, hazard))
        prog.openedGates.add(RoomGraph.gateOf(0))
        assertTrue(gate.shouldOpen(prog, hazard))
        val boss = RoomFactory.create(5)
        val entrance = boss.doorAt(Door.W)!!
        assertTrue(entrance.shouldOpen(prog, boss))
        boss.bossLock = true
        assertFalse(entrance.shouldOpen(prog, boss))
    }

    @Test fun doorsOpenAnimationTakesHalfASecond() {
        val prog = ProgressionManager()
        val room = RoomFactory.create(3)
        room.refreshDoors(prog, true)
        val d = room.doorAt(Door.E)!!
        assertTrue(d.solid)
        prog.clearedRooms.add(3)
        room.refreshDoors(prog, false)
        for (i in 0 until 20) d.update(dt)
        assertTrue(d.solid)
        for (i in 0 until 15) d.update(dt)
        assertTrue(d.isOpen)
    }

    @Test fun wallsBlockCirclesAndClosedDoorsStayClosed() {
        val room = RoomFactory.create(1)
        val p = Vector2(30f, 200f)
        room.resolve(p, 11f, false)
        assertTrue(p.x >= 51f - 0.01f)
        val prog = ProgressionManager()
        val closed = RoomFactory.create(3)
        closed.refreshDoors(prog, true)
        val q = Vector2(775f, 400f)
        closed.resolve(q, 11f, false)
        assertTrue(q.x <= 760f - 11f + 0.01f)
    }

    @Test fun bossArenasInitialiseWithFreeSpawnAndNoStandardEnemies() {
        for (id in intArrayOf(5, 12, 19, 26, 28)) {
            val r = RoomFactory.create(id)
            assertTrue("room $id boss spawn blocked", r.spotFree(r.bossSpawnX, r.bossSpawnY, 30f))
            assertTrue(r.enemyPlan.isEmpty())
            assertFalse(r.bossLock)
        }
        assertTrue(RoomFactory.create(RoomGraph.FINAL_ID).circular)
    }

    @Test fun ventCycleFollowsWarningActiveCooldown() {
        val v = Hazard(HazardKind.VENT, 100f, 100f, 34f)
        v.t = 0f; assertEquals(0, v.ventPhase)
        v.t = 1800f; assertEquals(1, v.ventPhase)
        v.t = 2500f; assertEquals(2, v.ventPhase)
        v.t = 3700f; assertEquals(0, v.ventPhase)
        assertTrue(v.overlapsCircle(110f, 100f, 11f))
        assertFalse(v.overlapsCircle(200f, 100f, 11f))
    }

    @Test fun poisonPlantAndMoverGeometry() {
        val m = Hazard.mover(0f, 0f, 100f, 0f, 50f, 20f, 0.5f)
        assertEquals(50f, m.x, 0.001f)
        val plant = Hazard(HazardKind.PLANT, 50f, 50f, 36f)
        assertTrue(plant.overlapsCircle(70f, 50f, 11f))
    }

    @Test fun attackCooldownBlocksRapidAttacks() {
        val p = Player()
        assertTrue(p.tryAttack())
        assertFalse(p.tryAttack())
        val dt = 1f / 60f
        class Open : com.ashendepths.game.core.Solid { override fun resolve(p: Vector2, r: Float, flying: Boolean) {} }
        for (i in 0 until 10) p.update(dt, 0f, 0f, Open()) // 167 ms: still cooling down
        assertFalse(p.tryAttack())
        for (i in 0 until 12) p.update(dt, 0f, 0f, Open()) // > 320 ms
        assertTrue(p.tryAttack())
    }
}
