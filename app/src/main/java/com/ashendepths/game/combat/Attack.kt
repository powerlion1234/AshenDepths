package com.ashendepths.game.combat

import com.ashendepths.game.core.M
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Pure hit-detection geometry (unit-testable). */
object Attack {
    fun inArc(ox: Float, oy: Float, facing: Float, range: Float, arcDeg: Float,
              tx: Float, ty: Float, tr: Float): Boolean {
        val d = M.dist(ox, oy, tx, ty)
        if (d > range + tr) return false
        if (d <= tr) return true
        val a = M.angle(ox, oy, tx, ty)
        val half = arcDeg * M.DEG / 2f + atan2(tr, d)
        return abs(M.angDiff(facing, a)) <= half
    }

    fun inLine(ox: Float, oy: Float, facing: Float, range: Float, halfWidth: Float,
               tx: Float, ty: Float, tr: Float): Boolean {
        val dx = tx - ox
        val dy = ty - oy
        val fx = cos(facing)
        val fy = sin(facing)
        val along = dx * fx + dy * fy
        val perp = abs(-dx * fy + dy * fx)
        return along >= -tr && along <= range + tr && perp <= halfWidth + tr
    }

    fun hits(w: Weapon, ox: Float, oy: Float, facing: Float, tx: Float, ty: Float, tr: Float): Boolean =
        if (w.line) inLine(ox, oy, facing, w.range, 12f, tx, ty, tr)
        else inArc(ox, oy, facing, w.range, w.arcDeg, tx, ty, tr)
}

enum class AreaKind { POISON, WAVE, BLAST, BEAM, SWEEP }

/** Enemy/boss attack area: telegraphed blasts, expanding shockwaves, beams, arcs and poison fields. */
class Area(@JvmField val kind: AreaKind, @JvmField val x: Float, @JvmField val y: Float) {
    @JvmField var r = 0f
    @JvmField var warn = 0f
    @JvmField var dur = 0f
    @JvmField var t = 0f
    @JvmField var dmg = 0f
    @JvmField var dps = 0f
    @JvmField var thick = 16f
    @JvmField var speed = 0f
    @JvmField var angle = 0f
    @JvmField var spin = 0f
    @JvmField var arc = 0f
    @JvmField var color = 0
    @JvmField var fired = false
    @JvmField var boss = false
    @JvmField var done = false

    companion object {
        fun poison(x: Float, y: Float, r: Float, durMs: Float, dps: Float, color: Int): Area {
            val a = Area(AreaKind.POISON, x, y); a.r = r; a.dur = durMs; a.dps = dps; a.color = color; return a
        }
        fun wave(x: Float, y: Float, maxR: Float, speed: Float, dmg: Float, thick: Float = 16f,
                 warnMs: Float = 0f, boss: Boolean = false): Area {
            val a = Area(AreaKind.WAVE, x, y); a.r = maxR; a.speed = speed; a.dmg = dmg; a.thick = thick
            a.warn = warnMs; a.boss = boss; return a
        }
        fun blast(x: Float, y: Float, r: Float, warnMs: Float, dmg: Float, boss: Boolean = false): Area {
            val a = Area(AreaKind.BLAST, x, y); a.r = r; a.warn = warnMs; a.dmg = dmg; a.boss = boss; return a
        }
        fun beam(x: Float, y: Float, len: Float, thick: Float, warnMs: Float, durMs: Float, startAngle: Float,
                 spinRad: Float, dmg: Float): Area {
            val a = Area(AreaKind.BEAM, x, y); a.r = len; a.thick = thick; a.warn = warnMs; a.dur = durMs
            a.angle = startAngle; a.spin = spinRad; a.dmg = dmg; a.boss = true; return a
        }
        fun sweep(x: Float, y: Float, r: Float, halfArcRad: Float, angle: Float, warnMs: Float, dmg: Float,
                  boss: Boolean = true): Area {
            val a = Area(AreaKind.SWEEP, x, y); a.r = r; a.arc = halfArcRad; a.angle = angle; a.warn = warnMs
            a.dmg = dmg; a.boss = boss; return a
        }
    }
}
