package com.ashendepths.game.world

/**
 * Predefined room graph. Region r has rooms r*7 .. r*7+6:
 * 0 entry, 1 combat (switch / weapon), 2 hazard, 3 guardian, 4 combat + checkpoint, 5 boss, 6 hidden treasure. 28 = final chamber.
 */
object RoomGraph {
    const val PER_REGION = 7
    const val FINAL_ID = 28
    const val REGIONS = 4

    fun regionOf(id: Int): Int = if (id == FINAL_ID) 4 else id / PER_REGION
    fun indexOf(id: Int): Int = if (id == FINAL_ID) 0 else id % PER_REGION
    fun gateOf(region: Int): String = "R${region}_hidden"

    fun doorDefs(id: Int): List<DoorDef> {
        val out = ArrayList<DoorDef>()
        if (id == FINAL_ID) {
            out.add(DoorDef(Door.W, (REGIONS - 1) * PER_REGION + 5, DoorKind.BOSS_LOCK))
            return out
        }
        val r = regionOf(id)
        val b = r * PER_REGION
        when (indexOf(id)) {
            0 -> {
                out.add(DoorDef(Door.E, b + 1, DoorKind.OPEN))
                if (r > 0) out.add(DoorDef(Door.W, (r - 1) * PER_REGION + 5, DoorKind.OPEN))
            }
            1 -> { out.add(DoorDef(Door.W, b, DoorKind.OPEN)); out.add(DoorDef(Door.E, b + 2, DoorKind.OPEN)) }
            2 -> {
                out.add(DoorDef(Door.W, b + 1, DoorKind.OPEN))
                out.add(DoorDef(Door.E, b + 3, DoorKind.OPEN))
                out.add(DoorDef(Door.N, b + 6, DoorKind.GATE, gateOf(r)))
            }
            3 -> { out.add(DoorDef(Door.W, b + 2, DoorKind.OPEN)); out.add(DoorDef(Door.E, b + 4, DoorKind.CLEAR)) }
            4 -> { out.add(DoorDef(Door.W, b + 3, DoorKind.OPEN)); out.add(DoorDef(Door.E, b + 5, DoorKind.CLEAR)) }
            5 -> {
                out.add(DoorDef(Door.W, b + 4, DoorKind.BOSS_LOCK))
                if (r < REGIONS - 1) out.add(DoorDef(Door.E, (r + 1) * PER_REGION, DoorKind.FRAGMENT))
                else out.add(DoorDef(Door.E, FINAL_ID, DoorKind.ACCESS))
            }
            6 -> out.add(DoorDef(Door.S, b + 2, DoorKind.OPEN))
        }
        return out
    }

    fun allRooms(): List<Int> {
        val l = ArrayList<Int>()
        for (i in 0 until REGIONS * PER_REGION) l.add(i)
        l.add(FINAL_ID)
        return l
    }

    /** All rooms reachable from [start] when every lock is eventually satisfied. */
    fun reachable(start: Int): Set<Int> {
        val seen = LinkedHashSet<Int>()
        val queue = ArrayDeque<Int>()
        queue.add(start); seen.add(start)
        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (d in doorDefs(cur)) if (seen.add(d.target)) queue.add(d.target)
        }
        return seen
    }

    /** Doors must be symmetrical: if A has a door to B, B must have a door back to A on the opposite side. */
    fun isSymmetric(): Boolean {
        for (id in allRooms()) for (d in doorDefs(id)) {
            val back = doorDefs(d.target).firstOrNull { it.target == id } ?: return false
            if (back.dir != Door.opposite(d.dir)) return false
        }
        return true
    }
}
