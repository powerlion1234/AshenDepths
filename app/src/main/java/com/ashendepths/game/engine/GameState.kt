package com.ashendepths.game.engine

enum class GameState {
    BOOT, TITLE, PLAYING, PAUSED, ROOM_TRANSITION, BOSS_INTRO, BOSS_FIGHT, VICTORY, GAME_OVER, ENDING;

    fun canGoTo(next: GameState): Boolean = ALLOWED[this]?.contains(next) == true

    companion object {
        val ALLOWED: Map<GameState, Set<GameState>> = mapOf(
            BOOT to setOf(TITLE),
            TITLE to setOf(PLAYING, ROOM_TRANSITION),
            PLAYING to setOf(PAUSED, ROOM_TRANSITION, BOSS_INTRO, VICTORY, GAME_OVER, TITLE),
            PAUSED to setOf(PLAYING, BOSS_FIGHT, BOSS_INTRO, TITLE, ROOM_TRANSITION),
            ROOM_TRANSITION to setOf(PLAYING, BOSS_INTRO),
            BOSS_INTRO to setOf(BOSS_FIGHT, PAUSED),
            BOSS_FIGHT to setOf(PAUSED, PLAYING, GAME_OVER, ENDING),
            VICTORY to setOf(PLAYING, TITLE),
            GAME_OVER to setOf(PLAYING, ROOM_TRANSITION, TITLE),
            ENDING to setOf(TITLE)
        )
    }
}
