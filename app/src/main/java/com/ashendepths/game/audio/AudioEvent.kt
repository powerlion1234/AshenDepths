package com.ashendepths.game.audio

/** Lightweight message sent from the game thread to the audio thread. */
class AudioEvent(@JvmField val id: SoundId, @JvmField val volume: Float)
