package com.ashendepths.game.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/** Offline waveform generator (runs on the audio thread, never on the render thread). */
object AudioSynthesizer {
    const val SAMPLE_RATE = 44100

    fun envelope(tMs: Float, e: SoundEffect): Float {
        val dur = e.durationMs
        if (tMs < 0f || tMs >= dur) return 0f
        val relStart = (dur - e.releaseMs).coerceAtLeast(e.attackMs + e.decayMs)
        if (tMs >= relStart) {
            val lvl = e.sustain
            return lvl * (1f - (tMs - relStart) / (dur - relStart).coerceAtLeast(1f))
        }
        if (tMs < e.attackMs) return tMs / e.attackMs.coerceAtLeast(0.001f)
        if (tMs < e.attackMs + e.decayMs) return 1f + (e.sustain - 1f) * ((tMs - e.attackMs) / e.decayMs.coerceAtLeast(0.001f))
        return e.sustain
    }

    private fun osc(w: Wave, phase: Float): Float {
        val p = phase - kotlin.math.floor(phase)
        return when (w) {
            Wave.SINE -> sin(2f * PI.toFloat() * p)
            Wave.SQUARE -> if (p < 0.5f) 0.6f else -0.6f
            Wave.TRIANGLE -> 4f * abs(p - 0.5f) - 1f
            Wave.SAW -> 2f * p - 1f
            else -> 0f
        }
    }

    /** Renders the effect to mono float samples in [-1, 1] (soft-limited). */
    fun render(e: SoundEffect, rate: Int = SAMPLE_RATE): FloatArray {
        val n = (e.durationMs * rate / 1000f).toInt().coerceAtLeast(1)
        val out = FloatArray(n)
        val phases = FloatArray(e.layers.size)
        val lp = FloatArray(e.layers.size)
        var seed = 0x9E3779B9.toInt() xor e.id.ordinal
        val notes = e.notes
        for (i in 0 until n) {
            val tMs = i * 1000f / rate
            val u = i.toFloat() / n
            var s = 0f
            for (k in e.layers.indices) {
                val l = e.layers[k]
                val f = if (notes != null && l.wave != Wave.NOISE && l.wave != Wave.FILTERED_NOISE) {
                    notes[(u * notes.size).toInt().coerceAtMost(notes.size - 1)]
                } else l.f0 + (l.f1 - l.f0) * u
                when (l.wave) {
                    Wave.NOISE, Wave.FILTERED_NOISE -> {
                        seed = seed xor (seed shl 13); seed = seed xor (seed ushr 17); seed = seed xor (seed shl 5)
                        val white = (seed and 0xFFFF) / 32768f - 1f
                        if (l.wave == Wave.NOISE) s += white * l.gain
                        else {
                            val a = 1f - exp(-2f * PI.toFloat() * f.coerceAtLeast(20f) / rate)
                            lp[k] += a * (white - lp[k])
                            s += lp[k] * 2.2f * l.gain
                        }
                    }
                    else -> {
                        phases[k] += f / rate
                        s += osc(l.wave, phases[k]) * l.gain
                    }
                }
            }
            out[i] = tanh(s * envelope(tMs, e) * e.volume * 2f)
        }
        return out
    }
}
