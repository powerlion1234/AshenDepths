package com.ashendepths.game

import com.ashendepths.game.engine.GameState
import com.ashendepths.game.entities.Player
import com.ashendepths.game.progression.ProgressionManager
import com.ashendepths.game.progression.UpgradeType
import com.ashendepths.game.save.SaveData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTest {
    @Test fun fragmentsUnlockRegions() {
        val p = ProgressionManager()
        assertTrue(p.regionUnlocked(0))
        assertFalse(p.regionUnlocked(1))
        assertTrue(p.collectFragment(1))
        assertFalse(p.collectFragment(1)) // only once
        assertTrue(p.regionUnlocked(1))
    }

    @Test fun bossDefeatUnlocksAbilities() {
        val p = ProgressionManager()
        p.defeatBoss("ROOT_MOTHER"); p.defeatBoss("FORGE_TITAN")
        assertTrue(p.unlockedAbilities.contains("ROOT_BIND"))
        assertTrue(p.unlockedAbilities.contains("FORGE_IMPACT"))
    }

    @Test fun upgradesAreAppliedOnce() {
        val p = ProgressionManager()
        val pl = Player()
        assertTrue(p.acquireUpgrade(UpgradeType.REINFORCED_CLOAK))
        assertFalse(p.acquireUpgrade(UpgradeType.REINFORCED_CLOAK))
        p.acquireUpgrade(UpgradeType.SWIFT_STEPS); p.acquireUpgrade(UpgradeType.SHARPENED_EDGE)
        p.acquireUpgrade(UpgradeType.DEEP_RESERVE); p.acquireUpgrade(UpgradeType.EMBER_HEART); p.acquireUpgrade(UpgradeType.QUICK_RECOVERY)
        p.applyTo(pl)
        assertEquals(120f, pl.maxHealth, 0f)
        assertEquals(1.10f, pl.speedMult, 0.0001f)
        assertEquals(1.15f, pl.damageMult, 0.0001f)
        assertEquals(120f, pl.maxStamina, 0f)
        assertEquals(1.10f, pl.healMult, 0.0001f)
        assertEquals(0.85f, pl.dodgeCdMult, 0.0001f)
    }

    @Test fun shardsCannotGoNegative() {
        val p = ProgressionManager()
        p.ashShards = 30
        assertFalse(p.spendShards(40))
        assertTrue(p.spendShards(30))
        assertEquals(0, p.ashShards)
    }

    @Test fun saveRoundTripRestoresProgress() {
        val p = ProgressionManager()
        p.ashShards = 77; p.totalKills = 12; p.totalPlayTime = 321.0
        p.collectFragment(1); p.collectFragment(2)
        p.defeatBoss("WARDEN"); p.defeatBoss("ROOT_MOTHER")
        p.acquireUpgrade(UpgradeType.SWIFT_STEPS)
        p.unlockedWeapons.add("ROOT_SPEAR")
        p.openedGates.add("R0_hidden"); p.clearedRooms.add(3); p.keys.add(0); p.currentRegion = 1; p.currentRoom = 11
        val json = p.toSave(64f).toJson()
        val loaded = SaveData.fromJson(json)
        assertNotNull(loaded)
        val q = ProgressionManager()
        q.load(loaded!!)
        assertEquals(77, q.ashShards)
        assertEquals(setOf(1, 2), q.coreFragments)
        assertTrue(q.defeatedBosses.contains("ROOT_MOTHER"))
        assertTrue(q.unlockedAbilities.contains("ROOT_BIND"))
        assertTrue(q.unlockedWeapons.contains("ROOT_SPEAR"))
        assertTrue(q.openedGates.contains("R0_hidden"))
        assertEquals(1, q.currentRegion)
        assertEquals(11, q.currentRoom)
        assertEquals(12, q.totalKills)
    }

    @Test fun defaultSaveMatchesSpec() {
        val d = SaveData()
        assertEquals(1, d.saveVersion); assertEquals(1, d.currentRegion); assertEquals(0, d.currentRoom)
        assertEquals(100, d.health); assertEquals(listOf("ASHEN_BLADE"), d.unlockedWeapons)
        assertEquals(listOf("EMBER_BURST"), d.unlockedAbilities)
    }

    @Test fun corruptedSavesAreRejected() {
        assertNull(SaveData.fromJson(null))
        assertNull(SaveData.fromJson(""))
        assertNull(SaveData.fromJson("{not json"))
        assertNull(SaveData.fromJson("{\"saveVersion\":99}"))
        val bad = SaveData().toJson().replace("\"health\":100", "\"health\":-5")
        assertNull(SaveData.fromJson(bad))
        val unknown = SaveData().toJson().replace("ASHEN_BLADE", "NOPE")
        assertNull(SaveData.fromJson(unknown))
    }

    @Test fun stateMachineRejectsIllegalTransitions() {
        assertTrue(GameState.TITLE.canGoTo(GameState.PLAYING))
        assertTrue(GameState.PLAYING.canGoTo(GameState.PAUSED))
        assertTrue(GameState.PAUSED.canGoTo(GameState.PLAYING))
        assertFalse(GameState.TITLE.canGoTo(GameState.BOSS_FIGHT))
        assertFalse(GameState.BOOT.canGoTo(GameState.PLAYING))
        assertFalse(GameState.GAME_OVER.canGoTo(GameState.BOSS_FIGHT))
    }
}
