package com.ashendepths.game.core

/** Small deterministic xorshift generator so decorative variation is reproducible per room. */
class Rng(seed: Long) {
    private var s: Long = if (seed == 0L) 0x2545F4914F6CDD1DL else seed

    fun nextLong(): Long {
        s = s xor (s shl 13)
        s = s xor (s ushr 7)
        s = s xor (s shl 17)
        return s
    }
    fun nextFloat(): Float = ((nextLong() ushr 40) and 0xFFFFFFL).toFloat() / 16777216f
    fun nextInt(n: Int): Int = if (n <= 0) 0 else ((nextLong() ushr 33) % n).toInt()
    fun range(a: Float, b: Float): Float = a + (b - a) * nextFloat()
    fun chance(p: Float): Boolean = nextFloat() < p
    fun sign(): Float = if (nextLong() and 1L == 0L) 1f else -1f
}
