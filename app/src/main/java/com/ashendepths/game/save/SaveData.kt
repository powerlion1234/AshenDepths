package com.ashendepths.game.save

import com.ashendepths.game.bosses.Boss
import com.ashendepths.game.combat.AbilityType
import com.ashendepths.game.combat.Weapon
import com.ashendepths.game.progression.UpgradeType
import org.json.JSONArray
import org.json.JSONObject

/** Persistent progress (saveVersion 1). Extra fields beyond the base spec keep room state across restarts. */
class SaveData(
    val saveVersion: Int = VERSION,
    val currentRegion: Int = 1,
    val currentRoom: Int = 0,
    val health: Int = 100,
    val ashShards: Int = 0,
    val coreFragments: List<Int> = emptyList(),
    val unlockedWeapons: List<String> = listOf("ASHEN_BLADE"),
    val unlockedAbilities: List<String> = listOf("EMBER_BURST"),
    val upgrades: List<String> = emptyList(),
    val defeatedBosses: List<String> = emptyList(),
    val totalKills: Int = 0,
    val totalPlayTime: Long = 0L,
    val keys: List<Int> = emptyList(),
    val openedGates: List<String> = emptyList(),
    val clearedRooms: List<Int> = emptyList(),
    val openedChests: List<Int> = emptyList(),
    val hasAccess: Boolean = false,
    val totalShards: Int = 0,
    val gameCompleted: Boolean = false
) {
    companion object {
        const val VERSION = 1
        private val BOSSES = setOf("WARDEN", "ROOT_MOTHER", "FORGE_TITAN", "HOLLOW_KING", "LAST_EMBER")

        private fun ints(a: JSONArray?, lo: Int, hi: Int): List<Int> {
            val out = ArrayList<Int>()
            if (a == null) return out
            for (i in 0 until a.length()) {
                val v = a.getInt(i)
                if (v < lo || v > hi) throw IllegalArgumentException("value out of range")
                if (!out.contains(v)) out.add(v)
            }
            return out
        }
        private fun strs(a: JSONArray?, allowed: Set<String>?): List<String> {
            val out = ArrayList<String>()
            if (a == null) return out
            for (i in 0 until a.length()) {
                val v = a.getString(i)
                if (allowed != null && !allowed.contains(v)) throw IllegalArgumentException("unknown id")
                if (!out.contains(v)) out.add(v)
            }
            return out
        }

        /** Returns null if the data is missing, malformed or fails validation (treated as corrupted). */
        fun fromJson(json: String?): SaveData? {
            if (json.isNullOrBlank()) return null
            return try {
                val o = JSONObject(json)
                if (o.getInt("saveVersion") != VERSION) return null
                val region = o.getInt("currentRegion")
                val room = o.getInt("currentRoom")
                val health = o.getInt("health")
                if (region !in 1..5 || room !in 0..28 || health !in 1..1000) return null
                val weapons = strs(o.optJSONArray("unlockedWeapons"), Weapon.values().map { it.name }.toSet())
                val abilities = strs(o.optJSONArray("unlockedAbilities"), AbilityType.values().map { it.name }.toSet())
                if (!weapons.contains("ASHEN_BLADE") || !abilities.contains("EMBER_BURST")) return null
                val shards = o.getInt("ashShards")
                val kills = o.getInt("totalKills")
                val time = o.getLong("totalPlayTime")
                if (shards < 0 || kills < 0 || time < 0) return null
                SaveData(
                    VERSION, region, room, health, shards,
                    ints(o.optJSONArray("coreFragments"), 1, 3),
                    weapons, abilities,
                    strs(o.optJSONArray("upgrades"), UpgradeType.values().map { it.name }.toSet()),
                    strs(o.optJSONArray("defeatedBosses"), BOSSES),
                    kills, time,
                    ints(o.optJSONArray("keys"), 0, 3),
                    strs(o.optJSONArray("openedGates"), null),
                    ints(o.optJSONArray("clearedRooms"), 0, 28),
                    ints(o.optJSONArray("openedChests"), 0, 28),
                    o.optBoolean("hasAccess", false),
                    o.optInt("totalShards", shards).coerceAtLeast(0),
                    o.optBoolean("gameCompleted", false)
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun arr(l: List<*>): JSONArray { val a = JSONArray(); for (v in l) a.put(v); return a }

    fun toJson(): String {
        val o = JSONObject()
        o.put("saveVersion", saveVersion)
        o.put("currentRegion", currentRegion)
        o.put("currentRoom", currentRoom)
        o.put("health", health)
        o.put("ashShards", ashShards)
        o.put("coreFragments", arr(coreFragments))
        o.put("unlockedWeapons", arr(unlockedWeapons))
        o.put("unlockedAbilities", arr(unlockedAbilities))
        o.put("upgrades", arr(upgrades))
        o.put("defeatedBosses", arr(defeatedBosses))
        o.put("totalKills", totalKills)
        o.put("totalPlayTime", totalPlayTime)
        o.put("keys", arr(keys))
        o.put("openedGates", arr(openedGates))
        o.put("clearedRooms", arr(clearedRooms))
        o.put("openedChests", arr(openedChests))
        o.put("hasAccess", hasAccess)
        o.put("totalShards", totalShards)
        o.put("gameCompleted", gameCompleted)
        return o.toString()
    }
}

/** User settings with spec defaults. */
class Settings {
    @JvmField var master = 1.0f
    @JvmField var sfx = 0.85f
    @JvmField var music = 0.65f
    @JvmField var shake = true
    @JvmField var vibration = true
    @JvmField var controlOpacity = 0.65f
    @JvmField var leftHanded = false
}
