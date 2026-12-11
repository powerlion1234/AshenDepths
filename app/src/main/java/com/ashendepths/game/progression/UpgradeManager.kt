package com.ashendepths.game.progression

import com.ashendepths.game.entities.Player
import kotlin.math.min

enum class UpgradeType(val label: String, val description: String) {
    REINFORCED_CLOAK("Reinforced Cloak", "+20 maximum health"),
    SWIFT_STEPS("Swift Steps", "+10% movement speed"),
    SHARPENED_EDGE("Sharpened Edge", "+15% damage"),
    DEEP_RESERVE("Deep Reserve", "+20 maximum stamina"),
    EMBER_HEART("Ember Heart", "+10% healing effectiveness"),
    QUICK_RECOVERY("Quick Recovery", "-15% dodge cooldown")
}

object UpgradeManager {
    /** Recomputes all upgrade-derived player stats from the set of owned upgrade ids. */
    fun apply(owned: Set<String>, p: Player) {
        p.maxHealth = 100f + if (owned.contains(UpgradeType.REINFORCED_CLOAK.name)) 20f else 0f
        p.speedMult = if (owned.contains(UpgradeType.SWIFT_STEPS.name)) 1.10f else 1f
        p.damageMult = if (owned.contains(UpgradeType.SHARPENED_EDGE.name)) 1.15f else 1f
        p.maxStamina = 100f + if (owned.contains(UpgradeType.DEEP_RESERVE.name)) 20f else 0f
        p.healMult = if (owned.contains(UpgradeType.EMBER_HEART.name)) 1.10f else 1f
        p.dodgeCdMult = if (owned.contains(UpgradeType.QUICK_RECOVERY.name)) 0.85f else 1f
        p.health = min(p.health, p.maxHealth)
        p.stamina = min(p.stamina, p.maxStamina)
    }
}
