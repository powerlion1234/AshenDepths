package com.ashendepths.game.combat

enum class Weapon(
    val label: String,
    val damage: Float,
    val cooldownMs: Float,
    val range: Float,
    val arcDeg: Float,
    val animMs: Float,
    val hitFrom: Float,
    val hitTo: Float,
    val knockback: Float,
    /** true: hits everything in a straight line (spear); false: hits everything inside the arc. */
    val line: Boolean
) {
    ASHEN_BLADE("Ashen Blade", 24f, 320f, 34f, 105f, 220f, 70f, 140f, 120f, false),
    ROOT_SPEAR("Root Spear", 34f, 520f, 65f, 65f, 260f, 90f, 170f, 130f, true),
    FORGE_HAMMER("Forge Hammer", 52f, 780f, 42f, 120f, 340f, 150f, 230f, 300f, false);
}
