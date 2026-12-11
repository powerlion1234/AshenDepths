package com.ashendepths.game.progression

import com.ashendepths.game.audio.SoundId
import com.ashendepths.game.engine.GameEngine

/** One checkpoint per region: saves region, room, health, abilities, upgrades, fragments, shards and bosses. */
object CheckpointManager {
    fun activate(e: GameEngine) {
        e.prog.currentRoom = e.room.id
        e.prog.currentRegion = e.room.region
        e.saveGame()
        e.player.heal(0f)
        e.audio.play(SoundId.PICKUP)
        e.particles.emit(e.player.x, e.player.y - 10f, 8, 30f, 80f, 400f,
            com.ashendepths.game.rendering.Palette.HEAL, com.ashendepths.game.rendering.Palette.PARTICLE_B, 2.5f)
        e.toast("CHECKPOINT SAVED")
    }
}
