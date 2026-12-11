package com.ashendepths.game.audio

/** Sound ids with mixing priority (higher wins when more than 12 voices are active). */
enum class SoundId(val priority: Int) {
    PLAYER_DAMAGE(10), BOSS_WARNING(9), VICTORY(8), DEFEAT(8), PLAYER_ATTACK(7), ABILITY(7),
    ENEMY_HIT(6), DODGE(5), PICKUP(4), UI(4), DOOR(4), FOOTSTEP(1)
}

enum class Wave { SINE, SQUARE, TRIANGLE, SAW, NOISE, FILTERED_NOISE }

/** One oscillator layer. f0 -> f1 is a linear frequency sweep (cut-off for filtered noise). */
class Layer(val wave: Wave, val f0: Float, val f1: Float, val gain: Float)

/**
 * Synthesised sound definition. If [notes] is set the pitched layers step through those frequencies
 * over the duration. Envelope is attack / decay (to sustain) / release, amplitude 0..1.
 */
class SoundEffect(
    val id: SoundId,
    val layers: List<Layer>,
    val durationMs: Float,
    val attackMs: Float,
    val decayMs: Float,
    val releaseMs: Float,
    val volume: Float,
    val sustain: Float = 0.35f,
    val notes: FloatArray? = null
) {
    companion object {
        val ALL: List<SoundEffect> = listOf(
            // spec 16.4
            SoundEffect(SoundId.FOOTSTEP, listOf(Layer(Wave.FILTERED_NOISE, 500f, 500f, 0.6f), Layer(Wave.SINE, 85f, 85f, 0.5f)),
                65f, 3f, 25f, 37f, 0.13f),
            SoundEffect(SoundId.DODGE, listOf(Layer(Wave.FILTERED_NOISE, 900f, 180f, 1f)), 160f, 5f, 65f, 90f, 0.22f),
            SoundEffect(SoundId.PLAYER_ATTACK, listOf(Layer(Wave.SAW, 420f, 130f, 0.6f), Layer(Wave.NOISE, 0f, 0f, 0.3f)),
                180f, 5f, 60f, 115f, 0.24f),
            SoundEffect(SoundId.ENEMY_HIT, listOf(Layer(Wave.SQUARE, 190f, 190f, 0.5f), Layer(Wave.SINE, 190f, 190f, 0.5f)),
                110f, 2f, 35f, 73f, 0.25f),
            SoundEffect(SoundId.PLAYER_DAMAGE, listOf(Layer(Wave.SINE, 120f, 120f, 0.7f), Layer(Wave.FILTERED_NOISE, 800f, 800f, 0.3f)),
                250f, 4f, 80f, 166f, 0.35f),
            SoundEffect(SoundId.PICKUP, listOf(Layer(Wave.SINE, 0f, 0f, 1f)), 320f, 8f, 80f, 232f, 0.18f,
                notes = floatArrayOf(660f, 880f, 1100f)),
            SoundEffect(SoundId.BOSS_WARNING, listOf(Layer(Wave.TRIANGLE, 110f, 220f, 1f)), 500f, 100f, 150f, 250f, 0.25f),
            SoundEffect(SoundId.VICTORY, listOf(Layer(Wave.SINE, 0f, 0f, 1f)), 1200f, 20f, 200f, 700f, 0.24f,
                notes = floatArrayOf(523.25f, 659.25f, 783.99f)),
            SoundEffect(SoundId.DEFEAT, listOf(Layer(Wave.SINE, 0f, 0f, 1f)), 1400f, 30f, 250f, 800f, 0.22f,
                notes = floatArrayOf(392f, 293.66f, 196f)),
            // extras (not in the spec table)
            SoundEffect(SoundId.ABILITY, listOf(Layer(Wave.SINE, 200f, 720f, 0.7f), Layer(Wave.FILTERED_NOISE, 1200f, 300f, 0.3f)),
                320f, 10f, 100f, 210f, 0.25f),
            SoundEffect(SoundId.UI, listOf(Layer(Wave.SINE, 520f, 520f, 1f)), 50f, 3f, 15f, 32f, 0.12f),
            SoundEffect(SoundId.DOOR, listOf(Layer(Wave.FILTERED_NOISE, 300f, 120f, 0.8f), Layer(Wave.SINE, 70f, 55f, 0.4f)),
                500f, 30f, 150f, 320f, 0.2f)
        )
    }
}
