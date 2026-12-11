package com.ashendepths.game.world

import com.ashendepths.game.core.Circle
import com.ashendepths.game.core.Collision
import com.ashendepths.game.core.M
import com.ashendepths.game.core.Rect
import com.ashendepths.game.core.Solid
import com.ashendepths.game.core.Vector2
import com.ashendepths.game.engine.GameEngine
import com.ashendepths.game.entities.Destructible
import com.ashendepths.game.entities.Entity
import com.ashendepths.game.progression.ProgressionManager
import kotlin.math.sqrt

/** One 800x800 room (local coordinates). Holds static layout, doors, hazards, crates and interactables. */
class Room(val id: Int, val region: Int, val type: RoomType, val circular: Boolean) : Solid {
    val width = 800f
    val height = 800f
    val doors = ArrayList<Door>()
    val obstacles = ArrayList<Obstacle>()
    val wallRects = ArrayList<Rect>()
    val crates = ArrayList<Destructible>()
    val hazards = ArrayList<Hazard>()
    val interactables = ArrayList<Interactable>()
    val hints = ArrayList<Hint>()
    val lights = ArrayList<Light>()
    val spawnPoints = ArrayList<Vector2>()
    val enemyPlan = ArrayList<EnemySpec>()
    @JvmField var rewardX = 400f
    @JvmField var rewardY = 400f
    @JvmField var bossSpawnX = 540f
    @JvmField var bossSpawnY = 360f
    @JvmField var bossLock = false
    @JvmField var heatChannels = false
    @JvmField var core: Circle? = null

    // deterministic decoration (generated once per room)
    @JvmField var marks = FloatArray(0)
    @JvmField var cracks = FloatArray(0)
    @JvmField var debris = FloatArray(0)
    @JvmField var decor = FloatArray(0)
    @JvmField var ambient = FloatArray(0)

    val style: RegionStyle get() = Regions.style(region)

    private val staticSolids = ArrayList<Rect>()
    private val solids = ArrayList<Rect>()
    private var solidMask = -1
    private val tmp = Vector2()

    fun buildWalls() {
        if (circular) return
        fun has(d: Int): Boolean { for (x in doors) if (x.dir == d) return true; return false }
        if (has(Door.N)) { wallRects.add(Rect(0f, 0f, 350f, 40f)); wallRects.add(Rect(450f, 0f, 350f, 40f)) }
        else wallRects.add(Rect(0f, 0f, 800f, 40f))
        if (has(Door.S)) { wallRects.add(Rect(0f, 760f, 350f, 40f)); wallRects.add(Rect(450f, 760f, 350f, 40f)) }
        else wallRects.add(Rect(0f, 760f, 800f, 40f))
        if (has(Door.W)) { wallRects.add(Rect(0f, 0f, 40f, 350f)); wallRects.add(Rect(0f, 450f, 40f, 350f)) }
        else wallRects.add(Rect(0f, 0f, 40f, 800f))
        if (has(Door.E)) { wallRects.add(Rect(760f, 0f, 40f, 350f)); wallRects.add(Rect(760f, 450f, 40f, 350f)) }
        else wallRects.add(Rect(760f, 0f, 40f, 800f))
    }

    fun finalizeStatic() {
        staticSolids.clear()
        staticSolids.addAll(wallRects)
        for (o in obstacles) staticSolids.add(o.rect)
        rebuildSolids()
    }

    fun rebuildSolids() {
        solids.clear()
        solids.addAll(staticSolids)
        for (c in crates) if (c.alive) solids.add(c.rect)
        for (d in doors) if (d.solid) solids.add(d.rect)
    }

    // ------------------------------------------------------------ collision
    override fun resolve(p: Vector2, r: Float, flying: Boolean) {
        if (circular) {
            val dx = p.x - 400f
            val dy = p.y - 400f
            val d = sqrt(dx * dx + dy * dy)
            val maxD = 400f - r
            if (d > maxD && d > 0.001f) { p.x = 400f + dx / d * maxD; p.y = 400f + dy / d * maxD }
        } else {
            p.x = M.clamp(p.x, r, width - r)
            p.y = M.clamp(p.y, r, height - r)
        }
        if (flying) return
        Collision.resolve(p, r, solids)
        val c = core
        if (c != null) {
            val dx = p.x - c.x
            val dy = p.y - c.y
            val d = sqrt(dx * dx + dy * dy)
            val minD = c.r + r
            if (d < minD) {
                if (d > 0.001f) { p.x = c.x + dx / d * minD; p.y = c.y + dy / d * minD } else p.x = c.x + minD
            }
        }
    }

    fun move(ent: Entity, dx: Float, dy: Float, flying: Boolean) {
        tmp.set(ent.x + dx, ent.y)
        resolve(tmp, ent.radius, flying)
        tmp.y += dy
        resolve(tmp, ent.radius, flying)
        ent.x = tmp.x
        ent.y = tmp.y
    }

    fun pointBlocked(x: Float, y: Float, r: Float): Boolean {
        if (circular) { if (M.dist(x, y, 400f, 400f) > 400f) return true }
        else if (x < 0f || y < 0f || x > width || y > height) return true
        for (i in solids.indices) if (Collision.circleRect(x, y, r, solids[i])) return true
        val c = core
        if (c != null && M.dist(x, y, c.x, c.y) < c.r + r) return true
        return false
    }

    /** Line of sight against walls and obstacles (crates do not block). */
    fun segmentClear(x1: Float, y1: Float, x2: Float, y2: Float): Boolean =
        !Collision.segmentBlocked(x1, y1, x2, y2, staticSolids)

    /** True if a circle at (x, y) with radius r is inside the room and not touching solids or hazards. */
    fun spotFree(x: Float, y: Float, r: Float): Boolean {
        if (circular) { if (M.dist(x, y, 400f, 400f) > 360f - r) return false }
        else if (x < 50f + r || y < 50f + r || x > width - 50f - r || y > height - 50f - r) return false
        for (i in staticSolids.indices) if (Collision.circleRect(x, y, r + 8f, staticSolids[i])) return false
        for (c in crates) if (c.alive && Collision.circleRect(x, y, r + 8f, c.rect)) return false
        for (h in hazards) if (h.kind != HazardKind.MOVER && h.overlapsCircle(x, y, r + 12f)) return false
        for (h in hazards) if (h.kind == HazardKind.MOVER && pathNear(h, x, y, r + 40f)) return false
        val c = core
        if (c != null && M.dist(x, y, c.x, c.y) < c.r + r + 14f) return false
        return true
    }

    private fun pathNear(h: Hazard, x: Float, y: Float, d: Float): Boolean {
        val dx = h.bx - h.ax
        val dy = h.by - h.ay
        val l2 = dx * dx + dy * dy
        var t = if (l2 > 0f) ((x - h.ax) * dx + (y - h.ay) * dy) / l2 else 0f
        t = M.clamp(t, 0f, 1f)
        return M.dist(x, y, h.ax + dx * t, h.ay + dy * t) < d + h.r
    }

    // ------------------------------------------------------------ doors / state
    fun refreshDoors(prog: ProgressionManager, instant: Boolean) {
        for (d in doors) {
            val want = d.shouldOpen(prog, this)
            if (want != d.wantOpen) d.flash = 500f
            d.wantOpen = want
            if (instant) d.openAmt = if (want) 1f else 0f
        }
        rebuildSolids()
    }

    fun update(e: GameEngine, dt: Float) {
        var mask = 0
        for (i in doors.indices) { doors[i].update(dt); if (doors[i].solid) mask = mask or (1 shl i) }
        if (mask != solidMask) { solidMask = mask; rebuildSolids() }
        for (h in hazards) h.update(e, dt)
        for (c in crates) if (c.flash > 0f) c.flash -= dt * 1000f
        for (it in interactables) it.anim += dt * 1000f
    }

    fun interactableNear(px: Float, py: Float): Interactable? {
        var best: Interactable? = null
        var bd = 1e9f
        for (it in interactables) {
            if (it.used && it.kind != IKind.CHECKPOINT) continue
            val d = M.dist(px, py, it.x, it.y)
            if (d <= it.range && d < bd) { bd = d; best = it }
        }
        return best
    }

    /** Boss phase 2 of the Forge Titan: two extra heat channels across the arena. */
    fun addHeatChannels() {
        if (heatChannels) return
        heatChannels = true
        hazards.add(Hazard.channel(60f, 238f, 680f, 44f, 0f))
        hazards.add(Hazard.channel(60f, 558f, 680f, 44f, 1850f))
    }

    fun doorAt(dir: Int): Door? { for (d in doors) if (d.dir == dir) return d; return null }
}
