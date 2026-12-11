package com.ashendepths.game.world

import com.ashendepths.game.progression.ProgressionManager

/** Creates rooms and applies persistent progression state (gates, chests, weapons, upgrades). */
class World(private val prog: ProgressionManager) {

    fun enter(id: Int): Room {
        val room = RoomFactory.create(id)
        for (it in room.interactables) {
            when (it.kind) {
                IKind.SWITCH -> it.used = prog.openedGates.contains(it.tag)
                IKind.CHEST -> it.used = prog.openedChests.contains(room.id)
                IKind.PEDESTAL -> it.used = prog.unlockedWeapons.contains(it.tag)
                IKind.SHRINE -> it.used = prog.upgrades.contains(it.tag)
                IKind.CHECKPOINT -> {}
            }
        }
        room.refreshDoors(prog, true)
        return room
    }

    fun regionName(region: Int): String = Regions.NAMES[region.coerceIn(0, 4)]
    fun regionEntryRoom(region: Int): Int = if (region >= 4) RoomGraph.FINAL_ID else region * RoomGraph.PER_REGION
    fun bossKeyOf(room: Room): String? = if (room.type == RoomType.BOSS) RoomFactory.bossKey(room.region)
        else if (room.type == RoomType.FINAL) "LAST_EMBER" else null
}
