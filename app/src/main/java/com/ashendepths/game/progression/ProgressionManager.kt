package com.ashendepths.game.progression

import com.ashendepths.game.entities.Player
import com.ashendepths.game.save.SaveData

/** All permanent progression. Pure Kotlin (unit-testable). */
class ProgressionManager {
    var ashShards = 0
    var totalShards = 0
    val coreFragments = LinkedHashSet<Int>()
    val upgrades = LinkedHashSet<String>()
    val unlockedWeapons = LinkedHashSet<String>()
    val unlockedAbilities = LinkedHashSet<String>()
    val defeatedBosses = LinkedHashSet<String>()
    val keys = LinkedHashSet<Int>()
    val openedGates = LinkedHashSet<String>()
    val clearedRooms = LinkedHashSet<Int>()
    val openedChests = LinkedHashSet<Int>()
    var totalKills = 0
    var totalPlayTime = 0.0
    var currentRegion = 0
    var currentRoom = 0
    var hasAccess = false
    var gameCompleted = false

    init { reset() }

    fun reset() {
        ashShards = 0; totalShards = 0
        coreFragments.clear(); upgrades.clear(); defeatedBosses.clear(); keys.clear()
        openedGates.clear(); clearedRooms.clear(); openedChests.clear()
        unlockedWeapons.clear(); unlockedWeapons.add("ASHEN_BLADE")
        unlockedAbilities.clear(); unlockedAbilities.add("EMBER_BURST")
        totalKills = 0; totalPlayTime = 0.0
        currentRegion = 0; currentRoom = 0
        hasAccess = false; gameCompleted = false
    }

    fun collectFragment(n: Int): Boolean = coreFragments.add(n)

    fun defeatBoss(key: String) {
        defeatedBosses.add(key)
        if (key == "ROOT_MOTHER") unlockedAbilities.add("ROOT_BIND")
        if (key == "FORGE_TITAN") unlockedAbilities.add("FORGE_IMPACT")
    }

    fun acquireUpgrade(u: UpgradeType): Boolean = upgrades.add(u.name)
    fun hasUpgrade(u: UpgradeType): Boolean = upgrades.contains(u.name)

    fun spendShards(cost: Int): Boolean {
        if (ashShards < cost) return false
        ashShards -= cost
        return true
    }

    fun regionUnlocked(region: Int): Boolean = region <= 0 || coreFragments.contains(region)

    fun applyTo(p: Player) = UpgradeManager.apply(upgrades, p)

    fun toSave(health: Float): SaveData = SaveData(
        SaveData.VERSION, currentRegion + 1, currentRoom, health.toInt().coerceIn(1, 1000), ashShards,
        coreFragments.toList(), unlockedWeapons.toList(), unlockedAbilities.toList(), upgrades.toList(),
        defeatedBosses.toList(), totalKills, totalPlayTime.toLong(), keys.toList(), openedGates.toList(),
        clearedRooms.toList(), openedChests.toList(), hasAccess, totalShards, gameCompleted
    )

    fun load(s: SaveData) {
        reset()
        ashShards = s.ashShards; totalShards = s.totalShards
        coreFragments.addAll(s.coreFragments); upgrades.addAll(s.upgrades)
        unlockedWeapons.addAll(s.unlockedWeapons); unlockedAbilities.addAll(s.unlockedAbilities)
        defeatedBosses.addAll(s.defeatedBosses); keys.addAll(s.keys)
        openedGates.addAll(s.openedGates); clearedRooms.addAll(s.clearedRooms); openedChests.addAll(s.openedChests)
        totalKills = s.totalKills; totalPlayTime = s.totalPlayTime.toDouble()
        currentRegion = s.currentRegion - 1; currentRoom = s.currentRoom
        hasAccess = s.hasAccess; gameCompleted = s.gameCompleted
    }
}
