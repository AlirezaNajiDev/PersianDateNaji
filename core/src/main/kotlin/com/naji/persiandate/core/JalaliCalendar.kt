package com.naji.persiandate.core

/**
 * Low-level Jalali (Solar Hijri) <-> Gregorian arithmetic.
 *
 * Uses the well-known break-table algorithm (the same family as `jalaali-js`),
 * which is exact for years -61..3177 and agrees with the official Iranian calendar
 * for all practical years. Everything is pure integer math: no java.time, no allocation hot-paths.
 */
object JalaliCalendar {
    /** Smallest year accepted by [JalaliDate]. */
    const val MIN_YEAR: Int = 1

    /** Largest year accepted by [JalaliDate]. */
    const val MAX_YEAR: Int = 3000

    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
    )

    private class Cal(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int): Cal {
        val bl = BREAKS.size
        val gy = jy + 621
        var leapJ = -14
        var jp = BREAKS[0]
        require(jy >= jp && jy < BREAKS[bl - 1]) { "Jalali year $jy is out of the supported range" }
        var jump = 0
        for (i in 1 until bl) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) leapJ += 1
        val leapG = (gy / 4) - (((gy / 100) + 1) * 3 / 4) - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return Cal(leap, gy, march)
    }

    /** True when [year] has 366 days (Esfand has 30 days). */
    fun isLeapYear(year: Int): Boolean = jalCal(year).leap == 0

    /** Number of days in [month] (1..12) of [year]. */
    fun monthLength(year: Int, month: Int): Int {
        require(month in 1..12) { "Month must be in 1..12 but was $month" }
        return when {
            month <= 6 -> 31
            month <= 11 -> 30
            else -> if (isLeapYear(year)) 30 else 29
        }
    }

    /** Julian Day Number of a Jalali date (no validation of [day]). */
    fun jalaliToJdn(year: Int, month: Int, day: Int): Int {
        val r = jalCal(year)
        return gregorianToJdn(r.gy, 3, r.march) + (month - 1) * 31 - (month / 7) * (month - 7) + day - 1
    }

    /** Converts a Julian Day Number to `[year, month, day]` in the Jalali calendar. */
    fun jdnToJalali(jdn: Int): IntArray {
        val gy = jdnToGregorian(jdn).year
        var jy = gy - 621
        val r = jalCal(jy)
        val jdn1f = gregorianToJdn(gy, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) {
                return intArrayOf(jy, 1 + k / 31, k % 31 + 1)
            }
            k -= 186
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        return intArrayOf(jy, 7 + k / 30, k % 30 + 1)
    }

    /** Julian Day Number of a Gregorian date. */
    fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        var d = ((year + (month - 8) / 6 + 100100) * 1461) / 4 +
            (153 * ((month + 9) % 12) + 2) / 5 + day - 34840408
        d = d - (((year + 100100 + (month - 8) / 6) / 100) * 3) / 4 + 752
        return d
    }

    /** Converts a Julian Day Number to a Gregorian date. */
    fun jdnToGregorian(jdn: Int): GregorianDate {
        var j = 4 * jdn + 139361631
        j += (((4 * jdn + 183187720) / 146097) * 3 / 4) * 4 - 3908
        val i = ((j % 1461) / 4) * 5 + 308
        val gd = (i % 153) / 5 + 1
        val gm = (i / 153) % 12 + 1
        val gy = j / 1461 - 100100 + (8 - gm) / 6
        return GregorianDate(gy, gm, gd)
    }

    /** Julian Day Number of 1970-01-01. */
    internal const val EPOCH_JDN: Int = 2440588
}
