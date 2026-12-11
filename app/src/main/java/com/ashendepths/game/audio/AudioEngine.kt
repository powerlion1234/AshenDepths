package com.ashendepths.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.tanh

/** Up to 12 simultaneous voices; when full, a new sound replaces the lowest priority voice only if it outranks it. */
class VoiceMixer(val maxVoices: Int = 12) {
    class Voice(val buf: FloatArray, var pos: Int, val vol: Float, val priority: Int)

    val voices = ArrayList<Voice>()

    fun add(buf: FloatArray, vol: Float, priority: Int): Boolean {
        if (voices.size >= maxVoices) {
            var low = 0
            for (i in 1 until voices.size) if (voices[i].priority < voices[low].priority) low = i
            if (voices[low].priority >= priority) return false
            voices.removeAt(low)
        }
        voices.add(Voice(buf, 0, vol, priority))
        return true
    }

    fun mix(out: FloatArray, n: Int) {
        for (i in 0 until n) out[i] = 0f
        var k = voices.size - 1
        while (k >= 0) {
            val v = voices[k]
            val c = minOf(n, v.buf.size - v.pos)
            for (i in 0 until c) out[i] += v.buf[v.pos + i] * v.vol
            v.pos += c
            if (v.pos >= v.buf.size) voices.removeAt(k)
            k--
        }
    }
}

/**
 * PCM 16-bit mono 44.1 kHz AudioTrack streaming. The SFX thread and the (low-priority) music thread are
 * dedicated; the game thread only enqueues [AudioEvent]s. No audio files are used.
 */
class AudioEngine {
    private val queue = ConcurrentLinkedQueue<AudioEvent>()
    @Volatile var master = 1.0f
    @Volatile var sfx = 0.85f
    @Volatile var music = 0.65f
    @Volatile private var running = false
    @Volatile private var paused = false
    private var sfxThread: Thread? = null
    private var musicThread: Thread? = null
    private var sfxTrack: AudioTrack? = null
    private var musicTrack: AudioTrack? = null
    private var lastFootstep = 0L

    fun start() {
        if (running) return
        running = true
        sfxThread = Thread({ runSfx() }, "AshenDepths-SFX").also { it.start() }
        musicThread = Thread({ runMusic() }, "AshenDepths-Music").also { it.start() }
    }

    /** Enqueue a sound (cheap, thread-safe). Footsteps are rate limited to one per 320 ms. */
    fun play(id: SoundId, volume: Float = 1f) {
        if (!running) return
        if (id == SoundId.FOOTSTEP) {
            val now = System.nanoTime() / 1_000_000L
            if (now - lastFootstep < 320L) return
            lastFootstep = now
        }
        if (queue.size > 64) return
        queue.add(AudioEvent(id, volume))
    }

    fun pause() { paused = true; try { sfxTrack?.pause(); musicTrack?.pause() } catch (e: Exception) { } }
    fun resume() { paused = false; try { sfxTrack?.play(); musicTrack?.play() } catch (e: Exception) { } }

    /** Stops both threads and releases AudioTrack resources. */
    fun stop() {
        running = false
        queue.clear()
        try { sfxThread?.join(800) } catch (e: InterruptedException) { }
        try { musicThread?.join(800) } catch (e: InterruptedException) { }
        sfxThread = null; musicThread = null
        release(sfxTrack); release(musicTrack)
        sfxTrack = null; musicTrack = null
    }

    private fun release(t: AudioTrack?) {
        try { t?.stop() } catch (e: Exception) { }
        try { t?.release() } catch (e: Exception) { }
    }

    private fun newTrack(chunkSamples: Int): AudioTrack {
        val min = AudioTrack.getMinBufferSize(AudioSynthesizer.SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val size = maxOf(min, chunkSamples * 2 * 4)
        return AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(AudioSynthesizer.SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(size)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    private fun runSfx() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val cache = HashMap<SoundId, FloatArray>()
            for (e in SoundEffect.ALL) cache[e.id] = AudioSynthesizer.render(e)
            val chunk = 512
            val track = newTrack(chunk)
            sfxTrack = track
            track.play()
            val mixer = VoiceMixer(12)
            val f = FloatArray(chunk)
            val s = ShortArray(chunk)
            while (running) {
                if (paused) { Thread.sleep(25); continue }
                while (true) {
                    val ev = queue.poll() ?: break
                    val buf = cache[ev.id] ?: continue
                    mixer.add(buf, ev.volume * sfx * master, ev.id.priority)
                }
                mixer.mix(f, chunk)
                for (i in 0 until chunk) {
                    val v = tanh(f[i]) // limiter, prevents clipping
                    s[i] = (v * 32000f).toInt().toShort()
                }
                track.write(s, 0, chunk) // blocking write paces the loop
            }
        } catch (e: Exception) {
            // audio unavailable: the game continues silently
        }
    }

    private fun runMusic() {
        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND + Process.THREAD_PRIORITY_LESS_FAVORABLE)
            val gen = MusicGenerator()
            val chunk = 2048
            val track = newTrack(chunk)
            musicTrack = track
            track.play()
            val f = FloatArray(chunk)
            val s = ShortArray(chunk)
            while (running) {
                if (paused) { Thread.sleep(40); continue }
                gen.fill(f, chunk)
                val vol = music * master * 0.6f
                for (i in 0 until chunk) s[i] = (tanh(f[i] * vol * 2f) * 32000f).toInt().toShort()
                track.write(s, 0, chunk)
            }
        } catch (e: Exception) {
            // music unavailable
        }
    }
}
