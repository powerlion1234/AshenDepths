package com.ashendepths.game.engine

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.ashendepths.game.audio.AudioEngine
import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.bosses.Boss
import com.ashendepths.game.bosses.ForgeTitan
import com.ashendepths.game.bosses.HollowKing
import com.ashendepths.game.bosses.LastEmber
import com.ashendepths.game.bosses.RootMother
import com.ashendepths.game.bosses.Warden
import com.ashendepths.game.combat.AbilitySystem
import com.ashendepths.game.combat.AbilityType
import com.ashendepths.game.combat.Area
import com.ashendepths.game.combat.CombatSystem
import com.ashendepths.game.combat.Weapon
import com.ashendepths.game.core.M
import com.ashendepths.game.core.ObjectPool
import com.ashendepths.game.core.Rng
import com.ashendepths.game.core.Vector2
import com.ashendepths.game.effects.DamageText
import com.ashendepths.game.effects.FlashEffect
import com.ashendepths.game.effects.HitStop
import com.ashendepths.game.effects.Particle
import com.ashendepths.game.effects.ParticleSystem
import com.ashendepths.game.effects.Ring
import com.ashendepths.game.effects.ScreenShake
import com.ashendepths.game.entities.Enemy
import com.ashendepths.game.entities.EnemyFactory
import com.ashendepths.game.entities.EnemyType
import com.ashendepths.game.entities.Pickup
import com.ashendepths.game.entities.PickupKind
import com.ashendepths.game.entities.Player
import com.ashendepths.game.entities.Projectile
import com.ashendepths.game.entities.St
import com.ashendepths.game.input.InputManager
import com.ashendepths.game.progression.CheckpointManager
import com.ashendepths.game.progression.ProgressionManager
import com.ashendepths.game.progression.UpgradeType
import com.ashendepths.game.rendering.Palette
import com.ashendepths.game.save.SaveManager
import com.ashendepths.game.ui.GameOverScreen
import com.ashendepths.game.ui.PauseScreen
import com.ashendepths.game.ui.SettingsScreen
import com.ashendepths.game.ui.TitleScreen
import com.ashendepths.game.ui.VictoryScreen
import com.ashendepths.game.world.Door
import com.ashendepths.game.world.IKind
import com.ashendepths.game.world.Interactable
import com.ashendepths.game.world.Room
import com.ashendepths.game.world.RoomGraph
import com.ashendepths.game.world.RoomType
import com.ashendepths.game.world.World
import java.util.concurrent.atomic.AtomicBoolean

/** Central game object: owns all state, runs the fixed-step simulation and the state machine. Game thread only (except flags). */
class GameEngine(val context: Context) {

    // ------------------------------------------------------------------ services
    val saves = SaveManager(context)
    val settings = saves.loadSettings()
    val audio = AudioEngine()
    val prog = ProgressionManager()
    val world = World(prog)
    val input = InputManager()
    val rng = Rng(System.nanoTime())

    // ------------------------------------------------------------------ effects
    val camera = Camera()
    val shake = ScreenShake()
    val hitStop = HitStop()
    val flash = FlashEffect()
    val particles = ParticleSystem(350)
    val projectiles = ObjectPool(80) { Projectile() }
    val texts = ObjectPool(24) { DamageText() }
    val areas = ArrayList<Area>()
    val rings = ArrayList<Ring>()

    // ------------------------------------------------------------------ world state
    val player = Player()
    val enemies = ArrayList<Enemy>()
    val pickups = ArrayList<Pickup>()
    @JvmField var boss: Boss? = null
    var room: Room = world.enter(0)

    // ------------------------------------------------------------------ screens
    val titleScene = TitleScene()
    val titleScreen = TitleScreen()
    val pauseScreen = PauseScreen()
    val settingsScreen = SettingsScreen()
    val victoryScreen = VictoryScreen()
    val gameOverScreen = GameOverScreen()

    // ------------------------------------------------------------------ flow
    @Volatile var state = GameState.BOOT
    private var resumeState = GameState.PLAYING
    @JvmField var uiTime = 0f
    @JvmField var bootT = 0f
    @JvmField var introT = 0f
    @JvmField var introTitle = ""
    @JvmField var endingT = 0f
    @JvmField var gameOverT = 0f
    @JvmField var completedRegion = 0
    @JvmField var quality = 0
    @JvmField var toastText = ""
    @JvmField var toastT = 0f
    @JvmField var interactTarget: Interactable? = null
    @Volatile var settingsOpen = false
    @JvmField var hasSave = false
    @JvmField var saveRecovered = false

    private var transT = 0f
    private var transTarget = 0
    private var transDir = -1
    private var transSwapped = false
    private var lastEntryDir = -1
    private var bossPending = false
    private var roomCleared = false
    private var encounterActive = false
    private val pendingPause = AtomicBoolean(false)
    private val pendingBack = AtomicBoolean(false)

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = try { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator } catch (e: Exception) { null }

    init {
        val r = saves.load()
        hasSave = r.data != null
        saveRecovered = r.recovered
        applySettings()
        camera.setRoom(room.width, room.height)
    }

    // ================================================================== lifecycle hooks (any thread)
    fun requestPause() { pendingPause.set(true) }
    fun requestBack() { pendingBack.set(true) }
    fun shutdown() { audio.stop() }

    fun applySettings() {
        audio.master = settings.master
        audio.sfx = settings.sfx
        audio.music = settings.music
        shake.enabled = settings.shake
    }

    // ================================================================== helpers used by entities / systems
    fun spawnProjectile(x: Float, y: Float, angle: Float, speed: Float, radius: Float, dmg: Float, lifeMs: Float, kind: Int, field: Int) {
        val p = projectiles.obtain() ?: return
        p.init(x, y, angle, speed, radius, dmg, lifeMs, kind, field)
    }

    fun spawnArea(a: Area) { if (areas.size < 48) areas.add(a) }

    fun addEnemy(type: EnemyType, x: Float, y: Float, elite: Boolean): Enemy? {
        var alive = 0
        for (en in enemies) if (en.state != St.DEAD) alive++
        if (alive >= 18) return null
        val en = EnemyFactory.create(type, x, y, elite)
        en.facing = M.angle(x, y, player.x, player.y)
        enemies.add(en)
        return en
    }

    fun spawnPickup(kind: PickupKind, x: Float, y: Float, value: Int = 1, scatter: Boolean = true) {
        if (pickups.size > 60) return
        val p = Pickup(kind, x, y, value)
        if (scatter) {
            val a = rng.range(0f, 6.2831853f)
            val s = rng.range(40f, 95f)
            p.vx = kotlin.math.cos(a) * s; p.vy = kotlin.math.sin(a) * s
        }
        pickups.add(p)
    }

    fun damageText(x: Float, y: Float, value: Float, special: Boolean) {
        val d = texts.obtain() ?: return
        d.x = x; d.y = y; d.t = 0f; d.special = special
        d.text = value.toInt().coerceAtLeast(1).toString()
    }

    fun toast(msg: String) { toastText = msg; toastT = 2400f }

    fun vibrate(ms: Long) {
        if (!settings.vibration) return
        try {
            if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (e: Exception) { /* ignore */ }
    }

    fun saveGame() {
        prog.currentRoom = room.id
        prog.currentRegion = room.region
        saves.save(prog.toSave(player.health))
        hasSave = true
    }

    fun setState(s: GameState): Boolean {
        if (!state.canGoTo(s)) return false
        state = s
        return true
    }

    // ================================================================== main update
    fun update(dt: Float) {
        input.gameplay = (state == GameState.PLAYING || state == GameState.BOSS_FIGHT) && !settingsOpen
        input.leftHanded = settings.leftHanded
        input.interactVisible = interactTarget != null
        input.weaponChip = prog.unlockedWeapons.size > 1
        input.abilityChip = prog.unlockedAbilities.size > 1
        input.poll()
        particles.reduce = quality >= 1

        if (pendingPause.getAndSet(false)) pauseGame()
        if (pendingBack.getAndSet(false)) handleBack()

        uiTime += dt
        flash.update(dt)
        updateTexts(dt)
        if (toastT > 0f) toastT -= dt * 1000f

        when (state) {
            GameState.BOOT -> { bootT += dt; if (bootT > 0.7f) setState(GameState.TITLE) }
            GameState.TITLE -> updateTitle(dt)
            GameState.PLAYING, GameState.BOSS_FIGHT -> {
                if (input.pausePressed) pauseGame() else gameplay(dt)
            }
            GameState.PAUSED -> updatePaused()
            GameState.ROOM_TRANSITION -> updateTransition(dt)
            GameState.BOSS_INTRO -> updateBossIntro(dt)
            GameState.VICTORY -> updateVictory()
            GameState.GAME_OVER -> updateGameOver(dt)
            GameState.ENDING -> updateEnding(dt)
        }
        input.endFrame()
    }

    private fun handleBack() {
        if (settingsOpen) { settingsOpen = false; saves.saveSettings(settings); return }
        when (state) {
            GameState.PLAYING, GameState.BOSS_FIGHT, GameState.BOSS_INTRO -> pauseGame()
            GameState.PAUSED -> resumeFromPause()
            else -> {}
        }
    }

    // ------------------------------------------------------------------ title / menus
    private fun updateTitle(dt: Float) {
        titleScene.update(dt)
        if (settingsOpen) {
            if (settingsScreen.update(this)) { settingsOpen = false; saves.saveSettings(settings) }
            return
        }
        if (input.tapped) {
            when (titleScreen.tap(input.tapX, input.tapY, this)) {
                TitleScreen.PLAY -> { audio.play(SoundId.UI); startNewGame() }
                TitleScreen.CONTINUE -> { audio.play(SoundId.UI); continueGame() }
                TitleScreen.SETTINGS -> { audio.play(SoundId.UI); settingsOpen = true }
            }
        }
    }

    fun pauseGame() {
        if (state == GameState.PLAYING || state == GameState.BOSS_FIGHT || state == GameState.BOSS_INTRO) {
            resumeState = state
            if (setState(GameState.PAUSED)) input.releaseAll()
        } else input.releaseAll()
    }

    private fun resumeFromPause() {
        settingsOpen = false
        input.releaseAll()
        setState(resumeState)
    }

    private fun updatePaused() {
        if (settingsOpen) {
            if (settingsScreen.update(this)) { settingsOpen = false; saves.saveSettings(settings) }
            return
        }
        if (!input.tapped) return
        when (pauseScreen.tap(input.tapX, input.tapY)) {
            PauseScreen.RESUME -> { audio.play(SoundId.UI); resumeFromPause() }
            PauseScreen.RESTART_ROOM -> { audio.play(SoundId.UI); beginTransition(room.id, lastEntryDir) }
            PauseScreen.SETTINGS -> { audio.play(SoundId.UI); settingsOpen = true }
            PauseScreen.MAIN_MENU -> { audio.play(SoundId.UI); toTitle() }
        }
    }

    private fun toTitle() {
        settingsOpen = false
        input.releaseAll()
        val r = saves.load()
        hasSave = r.data != null
        if (state == GameState.PLAYING || state == GameState.BOSS_FIGHT || state == GameState.BOSS_INTRO) setState(GameState.PAUSED)
        setState(GameState.TITLE)
    }

    private fun updateVictory() {
        if (!input.tapped) return
        when (victoryScreen.tap(input.tapX, input.tapY)) {
            VictoryScreen.CONTINUE -> { audio.play(SoundId.UI); input.releaseAll(); setState(GameState.PLAYING) }
            VictoryScreen.MAIN_MENU -> { audio.play(SoundId.UI); toTitle() }
        }
    }

    private fun updateGameOver(dt: Float) {
        gameOverT += dt
        particles.update(dt)
        if (!input.tapped) return
        when (gameOverScreen.tap(input.tapX, input.tapY, this)) {
            GameOverScreen.RETRY -> { audio.play(SoundId.UI); retryRegion() }
            GameOverScreen.MAIN_MENU -> { audio.play(SoundId.UI); toTitle() }
        }
    }

    private fun updateEnding(dt: Float) {
        endingT += dt
        particles.update(dt)
        shake.update(dt)
        if (input.tapped && victoryScreen.tapEnding(input.tapX, input.tapY, this) == VictoryScreen.MAIN_MENU) toTitle()
    }

    // ------------------------------------------------------------------ run control
    private fun startNewGame() {
        prog.reset()
        player.weapon = Weapon.ASHEN_BLADE
        player.ability = AbilityType.EMBER_BURST
        player.reset(400f, 400f)
        prog.applyTo(player)
        player.health = player.maxHealth
        player.stamina = player.maxStamina
        lastEntryDir = -1
        loadRoom(0, -1)
        input.releaseAll()
        setState(GameState.PLAYING)
        toast("BEGIN")
    }

    private fun continueGame() {
        val r = saves.load()
        val d = r.data
        if (d == null) { hasSave = false; saveRecovered = r.recovered; startNewGame(); return }
        prog.load(d)
        player.weapon = Weapon.ASHEN_BLADE
        player.ability = AbilityType.EMBER_BURST
        player.reset(400f, 400f)
        prog.applyTo(player)
        player.health = d.health.toFloat().coerceIn(1f, player.maxHealth)
        player.stamina = player.maxStamina
        loadRoom(prog.currentRoom, -1)
        input.releaseAll()
        setState(GameState.PLAYING)
    }

    /** Retry restarts at the entrance of the current region with full health; permanent progress is kept. */
    private fun retryRegion() {
        val region = room.region.coerceAtMost(3)
        player.reset(400f, 400f)
        prog.applyTo(player)
        player.health = player.maxHealth
        player.stamina = player.maxStamina
        beginTransition(world.regionEntryRoom(region), -1)
        input.releaseAll()
    }

    // ------------------------------------------------------------------ room flow
    private fun beginTransition(target: Int, dir: Int) {
        transTarget = target; transDir = dir; transT = 0f; transSwapped = false
        if (setState(GameState.ROOM_TRANSITION)) audio.play(SoundId.DOOR, 0.5f)
    }

    fun transitionFade(): Float = if (transT < 0.25f) transT / 0.25f else ((0.5f - transT) / 0.25f).coerceIn(0f, 1f)

    private fun updateTransition(dt: Float) {
        transT += dt
        if (!transSwapped && transT >= 0.25f) { transSwapped = true; loadRoom(transTarget, transDir) }
        if (transT >= 0.5f) {
            if (bossPending) { introT = 0f; setState(GameState.BOSS_INTRO); audio.play(SoundId.BOSS_WARNING) }
            else setState(GameState.PLAYING)
        }
    }

    private fun updateBossIntro(dt: Float) {
        if (input.pausePressed) { pauseGame(); return }
        introT += dt
        camera.update(player.x, player.y)
        particles.update(dt)
        room.update(this, dt)
        if (introT >= 2.6f) {
            bossPending = false
            room.bossLock = true
            room.refreshDoors(prog, false)
            audio.play(SoundId.DOOR)
            setState(GameState.BOSS_FIGHT)
        }
    }

    private fun loadRoom(id: Int, entryDir: Int) {
        val prevRegion = prog.currentRegion
        room = world.enter(id)
        enemies.clear(); pickups.clear(); areas.clear(); rings.clear(); projectiles.clear(); boss = null
        prog.currentRoom = id
        prog.currentRegion = room.region
        lastEntryDir = entryDir
        camera.setRoom(room.width, room.height)
        // placement
        var px = 400f
        var py = 400f
        if (entryDir >= 0) { val e = Door.entryPoint(entryDir); px = e[0]; py = e[1] }
        else {
            var cp = false
            for (it in room.interactables) if (it.kind == IKind.CHECKPOINT) { px = it.x; py = it.y + 60f; cp = true }
            if (!cp && (room.type == RoomType.BOSS || room.type == RoomType.FINAL)) { px = 82f; py = 400f }
        }
        player.x = px; player.y = py; player.savePrev()
        player.vx = 0f; player.vy = 0f; player.attackT = -1f; player.hit.clear(); player.dodgeT = 0f
        camera.snapTo(player.x, player.y)
        bossPending = false
        roomCleared = prog.clearedRooms.contains(id)
        encounterActive = false
        val key = world.bossKeyOf(room)
        if (key != null) {
            if (!prog.defeatedBosses.contains(key)) {
                val b = createBoss(key, room.bossSpawnX, room.bossSpawnY)
                boss = b
                introTitle = b.title
                bossPending = true
            } else if (room.type == RoomType.BOSS) {
                if (room.region < 3 && !prog.coreFragments.contains(room.region + 1)) spawnPickup(PickupKind.FRAGMENT, 400f, 400f, room.region + 1, false)
                if (room.region == 3 && !prog.hasAccess) spawnPickup(PickupKind.ACCESS, 400f, 400f, 4, false)
            }
        } else if (!roomCleared && room.enemyPlan.isNotEmpty()) spawnEncounter()
        if (room.region != prevRegion && state != GameState.TITLE) saveGame()
    }

    private fun createBoss(key: String, x: Float, y: Float): Boss = when (key) {
        "WARDEN" -> Warden(x, y)
        "ROOT_MOTHER" -> RootMother(x, y)
        "FORGE_TITAN" -> ForgeTitan(x, y)
        "HOLLOW_KING" -> HollowKing(x, y)
        else -> LastEmber(x, y)
    }

    private fun spawnEncounter() {
        encounterActive = true
        val used = ArrayList<Vector2>()
        for (spec in room.enemyPlan) {
            val pt = pickSpawn(used) ?: continue
            used.add(pt)
            addEnemy(spec.type, pt.x, pt.y, spec.elite)
        }
    }

    /** Designated spawn points only; preferred distance 180-330 from the player, fallback = closest valid point. */
    private fun pickSpawn(used: List<Vector2>): Vector2? {
        val cands = ArrayList<Vector2>()
        var best: Vector2? = null
        var bestScore = Float.MAX_VALUE
        for (sp in room.spawnPoints) {
            var taken = false
            for (u in used) if (M.dist(u.x, u.y, sp.x, sp.y) < 60f) taken = true
            if (taken) continue
            val d = M.dist(sp.x, sp.y, player.x, player.y)
            if (d >= 180f && d <= 330f) cands.add(sp)
            else {
                val score = if (d < 180f) 180f - d else d - 330f
                if (score < bestScore) { bestScore = score; best = sp }
            }
        }
        return if (cands.isNotEmpty()) cands[rng.nextInt(cands.size)] else best
    }

    private fun onRoomCleared() {
        roomCleared = true
        prog.clearedRooms.add(room.id)
        room.refreshDoors(prog, false)
        audio.play(SoundId.DOOR)
        for (k in 0 until 4) spawnPickup(PickupKind.ASH, room.rewardX, room.rewardY, 1)
        spawnPickup(PickupKind.HEAL, room.rewardX, room.rewardY, 1)
        if (room.type == RoomType.GUARDIAN && !prog.keys.contains(room.region)) {
            spawnPickup(PickupKind.KEY, room.rewardX, room.rewardY, room.region, false)
            toast("A KEY DROPPED")
        }
    }

    // ------------------------------------------------------------------ gameplay tick
    private fun gameplay(dt: Float) {
        shake.update(dt)
        if (hitStop.consume(dt)) return
        prog.totalPlayTime += dt
        val p = player

        interactTarget = if (p.dying) null else room.interactableNear(p.x, p.y)
        if (!p.dying) {
            val mx = input.moveX
            val my = input.moveY
            if (input.dodgePressed && p.tryDodge(mx, my)) {
                audio.play(SoundId.DODGE)
                particles.emit(p.x, p.y + 8f, 4, 20f, 60f, 260f, Palette.ASH, Palette.WALL_HI, 2.5f)
                shake.trigger(1.5f, 80f)
            }
            if (input.attackPressed || input.attackHeld) tryPlayerAttack()
            if (input.specialPressed) AbilitySystem.use(this)
            if (input.swapWeapon) cycleWeapon()
            if (input.swapAbility) cycleAbility()
            if (input.interactPressed) interact()
        }
        p.update(dt, if (p.dying) 0f else input.moveX, if (p.dying) 0f else input.moveY, room)
        if (p.moving && !p.dodging && !p.dying) audio.play(SoundId.FOOTSTEP, 1f)

        room.update(this, dt)

        for (i in enemies.indices) enemies[i].update(this, dt)
        separateEnemies()
        val b = boss
        if (b != null) {
            b.update(this, dt)
            if (!b.dying && M.dist(b.x, b.y, p.x, p.y) < b.radius + p.radius) {
                val a = M.angle(b.x, b.y, p.x, p.y)
                val ov = b.radius + p.radius - M.dist(b.x, b.y, p.x, p.y)
                room.move(p, kotlin.math.cos(a) * ov, kotlin.math.sin(a) * ov, false)
            }
            if (!b.alive) finishBossFight(b)
        }
        for (i in enemies.size - 1 downTo 0) if (!enemies[i].alive) enemies.removeAt(i)

        val items = projectiles.items
        for (i in items.indices) { val pr = items[i]; if (pr.active) pr.update(this, dt) }

        CombatSystem.update(this, dt)
        updatePickups(dt)
        particles.update(dt)
        var r = rings.size - 1
        while (r >= 0) { rings[r].t += dt * 1000f; if (rings[r].done) rings.removeAt(r); r-- }

        // room cleared?
        if (encounterActive && !roomCleared) {
            var any = false
            for (en in enemies) if (en.state != St.DEAD) { any = true; break }
            if (!any) onRoomCleared()
        }
        // doors
        if (!p.dying) {
            for (d in room.doors) {
                if (d.isOpen && d.inTrigger(p.x, p.y)) { beginTransition(d.target, Door.opposite(d.dir)); break }
            }
        }
        camera.update(p.x, p.y)
        if (p.dying && p.deathT >= Player.DEATH_MS + 700f) { gameOverT = 0f; setState(GameState.GAME_OVER) }
    }

    private fun tryPlayerAttack() {
        val p = player
        if (p.attackCd > 0f || p.attackT >= 0f || p.dodging || p.dying) return
        // auto-aim: face the nearest enemy within 120 units, otherwise keep the movement facing
        var best = 120f
        var tx = 0f; var ty = 0f; var found = false
        for (en in enemies) {
            if (en.state == St.DEAD) continue
            val d = M.dist(p.x, p.y, en.x, en.y)
            if (d < best) { best = d; tx = en.x; ty = en.y; found = true }
        }
        val b = boss
        if (b != null && !b.dying && !b.untargetable) {
            val d = M.dist(p.x, p.y, b.x, b.y) - b.radius
            if (d < best) { best = d; tx = b.x; ty = b.y; found = true }
        }
        if (found) p.facing = M.angle(p.x, p.y, tx, ty)
        if (p.tryAttack()) audio.play(SoundId.PLAYER_ATTACK)
    }

    private fun cycleWeapon() {
        val list = Weapon.values().filter { prog.unlockedWeapons.contains(it.name) }
        if (list.size < 2) return
        player.weapon = list[(list.indexOf(player.weapon) + 1) % list.size]
        player.attackT = -1f
        audio.play(SoundId.UI)
    }

    private fun cycleAbility() {
        val list = AbilityType.values().filter { prog.unlockedAbilities.contains(it.name) }
        if (list.size < 2) return
        player.ability = list[(list.indexOf(player.ability) + 1) % list.size]
        audio.play(SoundId.UI)
    }

    private fun separateEnemies() {
        val n = enemies.size
        val p = player
        for (i in 0 until n) {
            val a = enemies[i]
            if (a.state == St.DEAD) continue
            for (j in i + 1 until n) {
                val b = enemies[j]
                if (b.state == St.DEAD) continue
                val dx = b.x - a.x; val dy = b.y - a.y
                val d = M.len(dx, dy)
                val min = a.radius + b.radius
                if (d < min && d > 0.01f) {
                    val push = (min - d) / 2f
                    room.move(a, -dx / d * push, -dy / d * push, a.flying)
                    room.move(b, dx / d * push, dy / d * push, b.flying)
                }
            }
            // keep enemies from standing inside the player (the player is never pushed by enemies)
            if (a.state != St.ATTACK && !p.dying) {
                val dx = a.x - p.x; val dy = a.y - p.y
                val d = M.len(dx, dy)
                val min = a.radius + p.radius
                if (d < min && d > 0.01f) room.move(a, dx / d * (min - d), dy / d * (min - d), a.flying)
            }
        }
    }

    private fun updateTexts(dt: Float) {
        val items = texts.items
        for (i in items.indices) {
            val d = items[i]
            if (!d.active) continue
            d.t += dt * 1000f
            if (d.t > 650f) d.active = false
        }
    }

    // ------------------------------------------------------------------ pickups & interaction
    private fun updatePickups(dt: Float) {
        val p = player
        for (i in pickups.size - 1 downTo 0) {
            val pk = pickups[i]
            pk.update(dt)
            room.move(pk, 0f, 0f, false)
            val d = M.dist(pk.x, pk.y, p.x, p.y)
            val canTake = !p.dying && !(pk.kind == PickupKind.HEAL && p.health >= p.maxHealth)
            if (canTake && d < 70f && (pk.kind == PickupKind.ASH || pk.kind == PickupKind.HEAL) && d > 0.5f) {
                pk.x += (p.x - pk.x) / d * 150f * dt
                pk.y += (p.y - pk.y) / d * 150f * dt
            }
            if (canTake && d < p.radius + pk.radius + 10f) {
                collect(pk)
                pickups.removeAt(i)
            }
        }
    }

    private fun collect(pk: Pickup) {
        val p = player
        when (pk.kind) {
            PickupKind.ASH -> {
                prog.ashShards += pk.value; prog.totalShards += pk.value
                audio.play(SoundId.PICKUP, 0.7f)
                particles.emit(pk.x, pk.y, 8, 30f, 90f, 300f, Palette.SHARD, Palette.PARTICLE_B, 2f)
            }
            PickupKind.HEAL -> {
                p.heal(25f)
                audio.play(SoundId.PICKUP)
                particles.emit(pk.x, pk.y, 8, 30f, 90f, 300f, Palette.HEAL, Palette.WHITE, 2.5f)
                damageText(p.x, p.y - 20f, 25f * p.healMult, true)
            }
            PickupKind.KEY -> {
                prog.keys.add(room.region)
                audio.play(SoundId.PICKUP)
                toast("KEY OBTAINED")
                saveGame()
            }
            PickupKind.FRAGMENT, PickupKind.ACCESS -> {
                if (pk.kind == PickupKind.FRAGMENT) prog.collectFragment(pk.value) else prog.hasAccess = true
                completedRegion = room.region
                flash.trigger(Palette.HEAL, 90, 500f)
                audio.play(SoundId.VICTORY)
                particles.emit(pk.x, pk.y, 24, 40f, 200f, 700f, Palette.HEAL, Palette.PARTICLE_B, 3f)
                room.refreshDoors(prog, false)
                saveGame()
                input.releaseAll()
                setState(GameState.VICTORY)
            }
        }
    }

    private fun interact() {
        val t = interactTarget ?: return
        when (t.kind) {
            IKind.SWITCH -> {
                t.used = true
                prog.openedGates.add(t.tag)
                audio.play(SoundId.DOOR)
                toast("A DISTANT GATE OPENS")
                particles.emit(t.x, t.y, 8, 30f, 90f, 400f, Palette.CORE, Palette.PARTICLE_B, 2.5f)
            }
            IKind.CHECKPOINT -> CheckpointManager.activate(this)
            IKind.SHRINE -> {
                val u = UpgradeType.valueOf(t.tag)
                if (prog.hasUpgrade(u)) { t.used = true }
                else if (prog.spendShards(t.cost)) { t.used = true; acquireUpgrade(u); saveGame() }
                else toast("NEED ${t.cost} ASH SHARDS")
            }
            IKind.PEDESTAL -> {
                prog.unlockedWeapons.add(t.tag)
                player.weapon = Weapon.valueOf(t.tag)
                t.used = true
                audio.play(SoundId.PICKUP)
                toast("${player.weapon.label.uppercase()} ACQUIRED")
                flash.trigger(Palette.PLAYER_PROJ, 40, 250f)
                saveGame()
            }
            IKind.CHEST -> {
                if (!prog.keys.contains(room.region)) toast("LOCKED - FIND THE KEY")
                else {
                    t.used = true
                    prog.openedChests.add(room.id)
                    acquireUpgrade(UpgradeType.valueOf(t.tag))
                    for (k in 0 until 5) spawnPickup(PickupKind.ASH, t.x, t.y + 14f, 3)
                    saveGame()
                }
            }
        }
    }

    private fun acquireUpgrade(u: UpgradeType) {
        if (prog.acquireUpgrade(u)) {
            val h = player.health
            prog.applyTo(player)
            player.health = if (u == UpgradeType.REINFORCED_CLOAK) h + 20f else h
        }
        audio.play(SoundId.PICKUP)
        toast("${u.label.uppercase()}: ${u.description}")
        flash.trigger(Palette.HEAL, 50, 300f)
        particles.emit(player.x, player.y, 12, 40f, 120f, 500f, Palette.HEAL, Palette.PARTICLE_B, 2.5f)
    }

    // ------------------------------------------------------------------ combat events
    fun onEnemyKilled(en: Enemy) {
        prog.totalKills++
        particles.emit(en.x, en.y, 12, 35f, 150f, 350f, Palette.PARTICLE_A, Palette.PARTICLE_B, 2.8f)
        if (en.summoned) return
        if (rng.chance(en.type.dropChance) || en.elite) {
            val n = 1 + rng.nextInt(3) + (if (en.elite) 2 else 0)
            for (k in 0 until n) spawnPickup(PickupKind.ASH, en.x, en.y, 1)
        }
        if (en.elite || rng.chance(0.15f)) spawnPickup(PickupKind.HEAL, en.x, en.y, 1)
    }

    fun onPlayerDeath() {
        audio.play(SoundId.DEFEAT)
        vibrate(140L)
        shake.trigger(6f, 250f)
        particles.emit(player.x, player.y, 14, 40f, 150f, 600f, Palette.HEALTH, Palette.WHITE, 3f)
    }

    fun onBossKilled(b: Boss) {
        flash.trigger(Palette.WHITE, 140, 500f)
        shake.trigger(9f, 600f)
        hitStop.trigger(120f)
        particles.emit(b.x, b.y, 40, 60f, 260f, 900f, Palette.PARTICLE_A, Palette.PARTICLE_B, 3.5f)
        areas.clear()
        projectiles.clear()
        for (en in enemies) if (en.summoned && en.state != St.DEAD) { en.state = St.DEAD; en.deathT = 0f }
    }

    private fun finishBossFight(b: Boss) {
        boss = null
        prog.defeatBoss(b.key)
        room.bossLock = false
        room.refreshDoors(prog, false)
        audio.play(SoundId.DOOR)
        spawnPickup(PickupKind.HEAL, 400f, 440f, 1)
        for (k in 0 until 6) spawnPickup(PickupKind.ASH, b.x, b.y, 2)
        if (b.key == "LAST_EMBER") {
            prog.gameCompleted = true
            saveGame()
            endingT = 0f
            flash.trigger(Palette.HEAL, 220, 1200f)
            audio.play(SoundId.VICTORY)
            input.releaseAll()
            setState(GameState.ENDING)
            return
        }
        when (b.key) {
            "ROOT_MOTHER" -> toast("ROOT BIND UNLOCKED")
            "FORGE_TITAN" -> toast("FORGE IMPACT UNLOCKED")
        }
        if (room.region < 3) spawnPickup(PickupKind.FRAGMENT, 400f, 400f, room.region + 1, false)
        else spawnPickup(PickupKind.ACCESS, 400f, 400f, 4, false)
        saveGame()
        setState(GameState.PLAYING)
    }
}
