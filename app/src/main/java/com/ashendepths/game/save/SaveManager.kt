package com.ashendepths.game.save

import android.content.Context

class LoadResult(val data: SaveData?, val recovered: Boolean)

/** SharedPreferences persistence. Written only on checkpoints, boss defeats, upgrades, region changes and completion. */
class SaveManager(context: Context) {
    private val prefs = context.getSharedPreferences("ashen_depths_save", Context.MODE_PRIVATE)

    fun hasSave(): Boolean = prefs.getString(KEY_SAVE, null) != null

    /** A corrupted save is moved aside (never crashes) and the caller falls back to safe defaults. */
    fun load(): LoadResult {
        val raw = prefs.getString(KEY_SAVE, null) ?: return LoadResult(null, false)
        val data = SaveData.fromJson(raw)
        if (data != null) return LoadResult(data, false)
        prefs.edit().putString(KEY_CORRUPT, raw).remove(KEY_SAVE).apply()
        return LoadResult(null, true)
    }

    fun save(data: SaveData) {
        try { prefs.edit().putString(KEY_SAVE, data.toJson()).apply() } catch (e: Exception) { /* keep playing */ }
    }

    fun clear() { prefs.edit().remove(KEY_SAVE).apply() }

    fun loadSettings(): Settings {
        val s = Settings()
        try {
            s.master = prefs.getFloat("s_master", s.master).coerceIn(0f, 1f)
            s.sfx = prefs.getFloat("s_sfx", s.sfx).coerceIn(0f, 1f)
            s.music = prefs.getFloat("s_music", s.music).coerceIn(0f, 1f)
            s.shake = prefs.getBoolean("s_shake", s.shake)
            s.vibration = prefs.getBoolean("s_vibration", s.vibration)
            s.controlOpacity = prefs.getFloat("s_opacity", s.controlOpacity).coerceIn(0.2f, 1f)
            s.leftHanded = prefs.getBoolean("s_left", s.leftHanded)
        } catch (e: Exception) { return Settings() }
        return s
    }

    fun saveSettings(s: Settings) {
        prefs.edit()
            .putFloat("s_master", s.master).putFloat("s_sfx", s.sfx).putFloat("s_music", s.music)
            .putBoolean("s_shake", s.shake).putBoolean("s_vibration", s.vibration)
            .putFloat("s_opacity", s.controlOpacity).putBoolean("s_left", s.leftHanded)
            .apply()
    }

    private companion object {
        const val KEY_SAVE = "save"
        const val KEY_CORRUPT = "save_corrupt_backup"
    }
}
