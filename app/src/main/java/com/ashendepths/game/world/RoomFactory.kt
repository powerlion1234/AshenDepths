package com.ashendepths.game.world

import com.ashendepths.game.core.Circle
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.Rect
import com.ashendepths.game.core.Rng
import com.ashendepths.game.core.Vector2
import com.ashendepths.game.entities.Destructible
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.progression.UpgradeType

/** Deterministic room layouts. Only decoration is seeded; mandatory paths and arenas are fixed. */
object RoomFactory {
    private fun f(x: Float, y: Float, w: Float, h: Float) = floatArrayOf(x, y, w, h)

    private val LAYOUTS: Array<Array<FloatArray>> = arrayOf(
        arrayOf(f(200f, 200f, 50f, 50f), f(550f, 200f, 50f, 50f), f(200f, 550f, 50f, 50f), f(550f, 550f, 50f, 50f)),
        arrayOf(f(340f, 340f, 120f, 120f), f(180f, 520f, 40f, 40f), f(580f, 240f, 40f, 40f)),
        arrayOf(f(160f, 260f, 200f, 36f), f(440f, 504f, 200f, 36f)),
        arrayOf(f(260f, 160f, 36f, 200f), f(504f, 440f, 36f, 200f), f(150f, 590f, 80f, 40f)),
        arrayOf(f(250f, 250f, 70f, 30f), f(480f, 250f, 70f, 30f), f(250f, 520f, 70f, 30f), f(480f, 520f, 70f, 30f)),
        arrayOf(f(330f, 200f, 140f, 36f), f(330f, 564f, 140f, 36f), f(180f, 380f, 36f, 40f), f(584f, 380f, 36f, 40f))
    )
    private val CRATE_SPOTS = arrayOf(f(110f, 120f, 0f, 0f), f(690f, 680f, 0f, 0f), f(110f, 690f, 0f, 0f), f(690f, 120f, 0f, 0f))
    private val MIX: Array<Array<EnemyType>> = arrayOf(
        arrayOf(EnemyType.ASH_CRAWLER, EnemyType.HOLLOW_GUARD),
        arrayOf(EnemyType.THORN_STALKER, EnemyType.SPORE_CASTER, EnemyType.ASH_CRAWLER),
        arrayOf(EnemyType.IRON_SENTINEL, EnemyType.EMBER_DRONE, EnemyType.SPORE_CASTER),
        arrayOf(EnemyType.HOLLOW_GUARD, EnemyType.THORN_STALKER, EnemyType.IRON_SENTINEL,
            EnemyType.EMBER_DRONE, EnemyType.SPORE_CASTER, EnemyType.ASH_CRAWLER)
    )
    private val ELITES = arrayOf(EnemyType.HOLLOW_GUARD, EnemyType.THORN_STALKER, EnemyType.IRON_SENTINEL, EnemyType.IRON_SENTINEL)
    private val CHEST_UPGRADES = arrayOf(UpgradeType.REINFORCED_CLOAK, UpgradeType.SWIFT_STEPS, UpgradeType.SHARPENED_EDGE, UpgradeType.DEEP_RESERVE)
    private val LATTICE = floatArrayOf(130f, 260f, 400f, 540f, 670f)

    fun bossKey(region: Int): String = arrayOf("WARDEN", "ROOT_MOTHER", "FORGE_TITAN", "HOLLOW_KING", "LAST_EMBER")[region]

    fun create(id: Int): Room {
        if (id == RoomGraph.FINAL_ID) return createFinal()
        val r = RoomGraph.regionOf(id)
        val i = RoomGraph.indexOf(id)
        val type = when (i) {
            2 -> RoomType.HAZARD
            3 -> RoomType.GUARDIAN
            5 -> RoomType.BOSS
            6 -> RoomType.TREASURE
            else -> RoomType.COMBAT
        }
        val room = Room(id, r, type, false)
        for (d in RoomGraph.doorDefs(id)) room.doors.add(Door(d))
        room.buildWalls()
        val rng = Rng(id * 7919L + 31L)

        // ---- interactables
        when (i) {
            1 -> {
                room.interactables.add(Interactable(IKind.SWITCH, 620f, 180f, RoomGraph.gateOf(r)))
                if (r == 1) room.interactables.add(Interactable(IKind.PEDESTAL, 180f, 620f, "ROOT_SPEAR"))
                if (r == 2) room.interactables.add(Interactable(IKind.PEDESTAL, 180f, 620f, "FORGE_HAMMER"))
            }
            4 -> {
                room.interactables.add(Interactable(IKind.CHECKPOINT, 400f, 180f, "CP$r"))
                if (r == 1) room.interactables.add(Interactable(IKind.SHRINE, 620f, 620f, UpgradeType.EMBER_HEART.name, 40))
                if (r == 2) room.interactables.add(Interactable(IKind.SHRINE, 620f, 620f, UpgradeType.QUICK_RECOVERY.name, 60))
            }
            6 -> room.interactables.add(Interactable(IKind.CHEST, 400f, 300f, CHEST_UPGRADES[r].name))
        }

        // ---- obstacles
        val style = i % 3
        when (type) {
            RoomType.COMBAT, RoomType.GUARDIAN -> {
                val layout = LAYOUTS[(id * 5 + 2) % 6]
                for (o in layout) room.obstacles.add(Obstacle(Rect(o[0], o[1], o[2], o[3]), style))
            }
            RoomType.HAZARD -> if (r == 0) {
                room.obstacles.add(Obstacle(Rect(180f, 400f, 44f, 44f), 0))
                room.obstacles.add(Obstacle(Rect(580f, 400f, 44f, 44f), 1))
            } else if (r == 2) room.obstacles.add(Obstacle(Rect(380f, 380f, 40f, 40f), 1))
            RoomType.TREASURE -> {
                room.obstacles.add(Obstacle(Rect(230f, 500f, 60f, 40f), 0))
                room.obstacles.add(Obstacle(Rect(510f, 500f, 60f, 40f), 1))
            }
            RoomType.BOSS -> when (r) {
                0 -> for (p in arrayOf(f(230f, 230f, 40f, 40f), f(530f, 230f, 40f, 40f), f(230f, 530f, 40f, 40f), f(530f, 530f, 40f, 40f)))
                    room.obstacles.add(Obstacle(Rect(p[0], p[1], p[2], p[3]), 0))
                3 -> { room.obstacles.add(Obstacle(Rect(250f, 330f, 44f, 44f), 2)); room.obstacles.add(Obstacle(Rect(506f, 426f, 44f, 44f), 2)) }
                else -> {}
            }
            else -> {}
        }
        if (type == RoomType.BOSS) {
            when (r) { 0 -> { room.bossSpawnX = 560f; room.bossSpawnY = 400f }
                1 -> { room.bossSpawnX = 540f; room.bossSpawnY = 330f }
                2 -> { room.bossSpawnX = 540f; room.bossSpawnY = 340f }
                else -> { room.bossSpawnX = 540f; room.bossSpawnY = 360f } }
        }

        // ---- hazards
        if (type == RoomType.HAZARD) addHazardRoom(room, r)
        else if (type == RoomType.COMBAT || type == RoomType.GUARDIAN) {
            if (r == 1 && i != 3) { plant(room, 250f, 600f); plant(room, 600f, 200f) }
            if (r == 2 && i != 3) { vent(room, 250f, 600f, 0f); vent(room, 560f, 230f, 1800f) }
        }

        // ---- hints (tutorial)
        if (id == 0) {
            room.hints.add(Hint(240f, 330f, "LEFT THUMB: MOVE"))
            room.hints.add(Hint(400f, 560f, "ATTACK: STRIKE ENEMIES  -  DODGE: AVOID DAMAGE (COSTS STAMINA)"))
        }

        // ---- crates (not near interactables / obstacles)
        if (type == RoomType.COMBAT || type == RoomType.GUARDIAN || type == RoomType.HAZARD) {
            val n = 2 + id % 3
            var placed = 0
            for (s in CRATE_SPOTS) {
                if (placed >= n) break
                var ok = true
                for (o in room.obstacles) if (Collision.circleRect(s[0], s[1], 30f, o.rect)) ok = false
                for (it in room.interactables) if (kotlin.math.abs(it.x - s[0]) < 60f && kotlin.math.abs(it.y - s[1]) < 60f) ok = false
                if (ok) { room.crates.add(Destructible(s[0], s[1])); placed++ }
            }
        }
        room.finalizeStatic()

        // ---- designated spawn points (lattice, filtered for free ground)
        if (type == RoomType.COMBAT || type == RoomType.GUARDIAN || type == RoomType.HAZARD) {
            for (x in LATTICE) for (y in LATTICE) if (room.spotFree(x, y, 18f)) room.spawnPoints.add(Vector2(x, y))
        }

        // ---- enemy plan
        val mix = MIX[r]
        when (type) {
            RoomType.COMBAT -> {
                val count = if (id == 0) 3 else if (i == 1) 4 else if (i == 4) (if (r == 2) 4 else 5) else 3
                for (k in 0 until count) {
                    val t = if (id == 0) EnemyType.ASH_CRAWLER else mix[(i * 2 + k) % mix.size]
                    room.enemyPlan.add(EnemySpec(t))
                }
            }
            RoomType.HAZARD -> for (k in 0 until 2) room.enemyPlan.add(EnemySpec(mix[(id + k) % mix.size]))
            RoomType.GUARDIAN -> {
                room.enemyPlan.add(EnemySpec(ELITES[r], true))
                for (k in 0 until 2) room.enemyPlan.add(EnemySpec(mix[(id + k) % mix.size]))
            }
            else -> {}
        }
        room.rewardX = 400f; room.rewardY = if (type == RoomType.GUARDIAN) 360f else 400f

        generateDecor(room, rng)
        return room
    }

    private fun plant(room: Room, x: Float, y: Float) { room.hazards.add(Hazard(HazardKind.PLANT, x, y, 36f)) }
    private fun vent(room: Room, x: Float, y: Float, offset: Float) {
        val h = Hazard(HazardKind.VENT, x, y, 34f); h.t = offset; room.hazards.add(h)
        room.lights.add(Light(x, y, 95f, 25))
    }

    private fun addHazardRoom(room: Room, r: Int) {
        when (r) {
            0 -> { room.hazards.add(Hazard.mover(150f, 300f, 650f, 300f, 90f, 20f, 0f))
                   room.hazards.add(Hazard.mover(650f, 500f, 150f, 500f, 110f, 20f, 0.2f)) }
            1 -> { room.hazards.add(Hazard.mover(250f, 150f, 250f, 650f, 80f, 22f, 0f))
                   room.hazards.add(Hazard.mover(550f, 650f, 550f, 150f, 95f, 22f, 0.3f))
                   room.hazards.add(Hazard.mover(400f, 170f, 400f, 630f, 70f, 22f, 0.6f))
                   plant(room, 150f, 250f); plant(room, 650f, 560f) }
            2 -> { room.hazards.add(Hazard.mover(200f, 150f, 200f, 650f, 120f, 20f, 0f))
                   room.hazards.add(Hazard.mover(600f, 650f, 600f, 150f, 120f, 20f, 0.4f))
                   vent(room, 400f, 250f, 0f); vent(room, 400f, 550f, 1850f) }
            else -> { room.hazards.add(Hazard.mover(150f, 200f, 650f, 200f, 100f, 20f, 0f))
                   room.hazards.add(Hazard.mover(650f, 400f, 150f, 400f, 100f, 20f, 0.5f))
                   room.hazards.add(Hazard.mover(150f, 600f, 650f, 600f, 100f, 20f, 0.25f)) }
        }
    }

    private fun createFinal(): Room {
        val room = Room(RoomGraph.FINAL_ID, 4, RoomType.FINAL, true)
        for (d in RoomGraph.doorDefs(RoomGraph.FINAL_ID)) room.doors.add(Door(d))
        room.core = Circle(400f, 400f, 46f)
        room.lights.add(Light(400f, 400f, 160f, 28))
        room.bossSpawnX = 400f; room.bossSpawnY = 225f
        room.finalizeStatic()
        generateDecor(room, Rng(28L * 7919L + 31L))
        return room
    }

    /** Seeded, static decoration: floor marks, cracks, debris, region props and drifting ash. */
    private fun generateDecor(room: Room, rng: Rng) {
        fun pos(out: FloatArray, k: Int) {
            var x: Float; var y: Float
            do { x = rng.range(50f, 750f); y = rng.range(50f, 750f) }
            while (room.circular && kotlin.math.hypot(x - 400f, y - 400f) > 380f)
            out[k] = x; out[k + 1] = y
        }
        val nMarks = 40 + rng.nextInt(31)
        room.marks = FloatArray(nMarks * 5)
        val tmp = FloatArray(2)
        for (k in 0 until nMarks) {
            pos(tmp, 0)
            room.marks[k * 5] = tmp[0]; room.marks[k * 5 + 1] = tmp[1]
            room.marks[k * 5 + 2] = rng.range(5f, 17f); room.marks[k * 5 + 3] = rng.range(3f, 9f)
            room.marks[k * 5 + 4] = if (rng.chance(0.55f)) 0f else 1f
        }
        val nCracks = 8 + rng.nextInt(8)
        room.cracks = FloatArray(nCracks * 8)
        for (k in 0 until nCracks) {
            pos(tmp, 0)
            val a = rng.range(0f, 6.28f)
            val l1 = rng.range(14f, 36f); val l2 = rng.range(10f, 30f)
            val mx = tmp[0] + kotlin.math.cos(a) * l1; val my = tmp[1] + kotlin.math.sin(a) * l1
            val a2 = a + rng.range(-0.9f, 0.9f)
            room.cracks[k * 8] = tmp[0]; room.cracks[k * 8 + 1] = tmp[1]; room.cracks[k * 8 + 2] = mx; room.cracks[k * 8 + 3] = my
            room.cracks[k * 8 + 4] = mx; room.cracks[k * 8 + 5] = my
            room.cracks[k * 8 + 6] = mx + kotlin.math.cos(a2) * l2; room.cracks[k * 8 + 7] = my + kotlin.math.sin(a2) * l2
        }
        val nDebris = 3 + rng.nextInt(4)
        room.debris = FloatArray(nDebris * 4)
        for (k in 0 until nDebris) {
            pos(tmp, 0)
            room.debris[k * 4] = tmp[0]; room.debris[k * 4 + 1] = tmp[1]
            room.debris[k * 4 + 2] = rng.range(4f, 9f); room.debris[k * 4 + 3] = rng.range(0f, 3.14f)
        }
        val nDecor = 12 + rng.nextInt(7)
        room.decor = FloatArray(nDecor * 4)
        for (k in 0 until nDecor) {
            pos(tmp, 0)
            room.decor[k * 4] = tmp[0]; room.decor[k * 4 + 1] = tmp[1]
            room.decor[k * 4 + 2] = rng.nextInt(3).toFloat(); room.decor[k * 4 + 3] = rng.range(0.7f, 1.3f)
        }
        room.ambient = FloatArray(32 * 4)
        for (k in 0 until 32) {
            room.ambient[k * 4] = rng.range(0f, 800f); room.ambient[k * 4 + 1] = rng.range(0f, 800f)
            room.ambient[k * 4 + 2] = rng.range(6f, 18f); room.ambient[k * 4 + 3] = rng.range(0.8f, 2f)
        }
    }
}
