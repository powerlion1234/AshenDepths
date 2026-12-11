package com.ashendepths.game.audio

import com.ashendepths.game.core.Rng
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural looping atmosphere: 55 Hz + 82.4 Hz sine drones, sparse triangle tones (220 / 329.6 Hz)
 * and slowly modulated low-passed noise. Generated chunk by chunk on the music thread.
 */
class MusicGenerator(private val rate: Int = AudioSynthesizer.SAMPLE_RATE) {
    private var p1 = 0f
    private var p2 = 0f
    private var lfo = 0f
    private var lp = 0f
    private val rng = Rng(5511L)
    private var sampleCount = 0L
    private var nextNoteAt = rate.toLong() * 2
    private var noteFreq = 220f
    private var notePhase = 0f
    private var noteAge = -1L
    private val noteLen = (rate * 3.2f).toLong()

    fun fill(out: FloatArray, n: Int) {
        val twoPi = 2f * PI.toFloat()
        for (i in 0 until n) {
            p1 += 55f / rate; p2 += 82.4f / rate; lfo += 0.07f / rate
            val drone = sin(twoPi * p1) * 0.50f + sin(twoPi * p2) * 0.30f * (0.7f + 0.3f * sin(twoPi * lfo))
            // sparse triangle notes
            if (sampleCount >= nextNoteAt) {
                noteFreq = if (rng.chance(0.5f)) 220f else 329.6f
                noteAge = 0L; notePhase = 0f
                nextNoteAt = sampleCount + rate * (3L + rng.nextInt(5))
            }
            var tone = 0f
            if (noteAge in 0 until noteLen) {
                notePhase += noteFreq / rate
                val ph = notePhase - kotlin.math.floor(notePhase)
                val tri = 4f * kotlin.math.abs(ph - 0.5f) - 1f
                val t = noteAge.toFloat() / noteLen
                tone = tri * exp(-3.2f * t) * minOf(1f, noteAge / 2000f) * 0.18f
                noteAge++
            }
            // filtered noise bed
            val white = rng.nextFloat() * 2f - 1f
            lp += 0.01f * (white - lp)
            val noise = lp * 1.6f * (0.6f + 0.4f * sin(twoPi * lfo * 3f))
            out[i] = (drone * 0.35f + tone + noise * 0.12f)
            sampleCount++
        }
    }
}
