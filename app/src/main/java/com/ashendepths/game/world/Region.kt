package com.ashendepths.game.world

import com.ashendepths.game.rendering.Palette

class RegionStyle(
    val name: String,
    val floor: Int, val dark: Int, val wall: Int, val wallHi: Int,
    val accent: Int, val accent2: Int
)

object Regions {
    const val COUNT = 5
    val NAMES = arrayOf("ASHEN ENTRY", "ROOTED HOLLOW", "FORGOTTEN FOUNDRY", "HOLLOW CITADEL", "CENTRAL HEART")
    private val styles: Array<RegionStyle> by lazy {
        arrayOf(
            RegionStyle(NAMES[0], Palette.FLOOR, Palette.FLOOR_DARK, Palette.WALL, Palette.WALL_HI, Palette.c(0x85877C), Palette.c(0x484E4A)),
            RegionStyle(NAMES[1], Palette.c(0x26382D), Palette.c(0x1B2921), Palette.c(0x3F4A3A), Palette.c(0x5E6B50), Palette.c(0x647E50), Palette.c(0xA2B875)),
            RegionStyle(NAMES[2], Palette.c(0x353331), Palette.c(0x242625), Palette.c(0x62615B), Palette.c(0x85877E), Palette.c(0xB66B3F), Palette.c(0xE5A45C)),
            RegionStyle(NAMES[3], Palette.c(0x292B38), Palette.c(0x1E202C), Palette.c(0x505268), Palette.c(0x70739A), Palette.c(0x8D91C7), Palette.c(0xB6A8F0)),
            RegionStyle(NAMES[4], Palette.c(0x292638), Palette.c(0x1C1A29), Palette.c(0x4A4560), Palette.c(0x6E6890), Palette.c(0xD49A57), Palette.c(0xF0C77B))
        )
    }
    fun style(region: Int): RegionStyle = styles[M.clampInt(region, 0, 4)]
}

private object M {
    fun clampInt(v: Int, lo: Int, hi: Int): Int = if (v < lo) lo else if (v > hi) hi else v
}
