package com.naji.persiandate.core

import java.util.TimeZone

/**
 * An immutable date in the Jalali (Persian / Solar Hijri) calendar.
 *
 * ```
 * val d = JalaliDate(1403, 5, 9)
 * d.format("EEEE d MMMM yyyy", persianDigits = true)   // پنجشنبه ۹ مرداد ۱۴۰۳
 * d.toGregorian()                                       // 2024-07-30
 * ```
 */
data class JalaliDate(val year: Int, val month: Int, val day: Int) : Comparable<JalaliDate> {

    init {
        require(year in JalaliCalendar.MIN_YEAR..JalaliCalendar.MAX_YEAR) {
            "Year must be in ${JalaliCalendar.MIN_YEAR}..${JalaliCalendar.MAX_YEAR} but was $year"
        }
        require(month in 1..12) { "Month must be in 1..12 but was $month" }
        require(day in 1..JalaliCalendar.monthLength(year, month)) {
            "Day $day is invalid for $year/$month (max ${JalaliCalendar.monthLength(year, month)})"
        }
    }

    val isLeapYear: Boolean get() = JalaliCalendar.isLeapYear(year)

    /** Number of days in this date's month. */
    val lengthOfMonth: Int get() = JalaliCalendar.monthLength(year, month)

    /** 1-based day of the year. */
    val dayOfYear: Int
        get() = if (month <= 6) (month - 1) * 31 + day else 186 + (month - 7) * 30 + day

    val monthName: String get() = PersianMonths.name(month)

    val dayOfWeek: PersianDayOfWeek get() = PersianDayOfWeek.fromIndex((toJdn() + 2) % 7)

    fun toJdn(): Int = JalaliCalendar.jalaliToJdn(year, month, day)

    /** Days since 1970-01-01 (negative before). */
    fun toEpochDay(): Int = toJdn() - JalaliCalendar.EPOCH_JDN

    fun toGregorian(): GregorianDate = JalaliCalendar.jdnToGregorian(toJdn())

    fun plusDays(days: Int): JalaliDate = ofJdn(toJdn() + days)
    fun minusDays(days: Int): JalaliDate = plusDays(-days)

    /** Adds months, clamping the day to the target month's length. */
    fun plusMonths(months: Int): JalaliDate {
        val total = year * 12 + (month - 1) + months
        val ny = Math.floorDiv(total, 12)
        val nm = Math.floorMod(total, 12) + 1
        return JalaliDate(ny, nm, minOf(day, JalaliCalendar.monthLength(ny, nm)))
    }

    fun minusMonths(months: Int): JalaliDate = plusMonths(-months)

    /** Adds years, clamping 30 Esfand of a leap year to 29 Esfand. */
    fun plusYears(years: Int): JalaliDate {
        val ny = year + years
        return JalaliDate(ny, month, minOf(day, JalaliCalendar.monthLength(ny, month)))
    }

    fun minusYears(years: Int): JalaliDate = plusYears(-years)

    fun withDay(day: Int): JalaliDate = copy(day = day)

    fun startOfMonth(): JalaliDate = copy(day = 1)
    fun endOfMonth(): JalaliDate = copy(day = lengthOfMonth)

    /** Signed number of days from this date to [other]. */
    fun daysUntil(other: JalaliDate): Int = other.toJdn() - toJdn()

    override fun compareTo(other: JalaliDate): Int =
        compareValuesBy(this, other, JalaliDate::year, JalaliDate::month, JalaliDate::day)

    /** Formats using [JalaliFormatter]. Default pattern is `yyyy/MM/dd`. */
    fun format(pattern: String = "yyyy/MM/dd", persianDigits: Boolean = false): String =
        JalaliFormatter.format(this, pattern, persianDigits)

    /** ASCII `yyyy/MM/dd`, stable and parseable by [parse]. */
    override fun toString(): String = format()

    companion object {
        fun ofJdn(jdn: Int): JalaliDate {
            val a = JalaliCalendar.jdnToJalali(jdn)
            return JalaliDate(a[0], a[1], a[2])
        }

        fun fromEpochDay(epochDay: Int): JalaliDate = ofJdn(epochDay + JalaliCalendar.EPOCH_JDN)

        fun fromGregorian(year: Int, month: Int, day: Int): JalaliDate =
            ofJdn(JalaliCalendar.gregorianToJdn(year, month, day))

        fun fromGregorian(date: GregorianDate): JalaliDate = fromGregorian(date.year, date.month, date.day)

        /** Today's date in [timeZone] (system default by default). */
        fun today(timeZone: TimeZone = TimeZone.getDefault()): JalaliDate {
            val now = System.currentTimeMillis()
            val local = now + timeZone.getOffset(now)
            return fromEpochDay(Math.floorDiv(local, 86_400_000L).toInt())
        }

        /** Parses `yyyy/MM/dd` (also `-`, `.` separators and Persian digits). Throws on bad input. */
        fun parse(text: String): JalaliDate =
            parseOrNull(text) ?: throw IllegalArgumentException("Cannot parse Jalali date: \"$text\"")

        fun parseOrNull(text: String): JalaliDate? {
            val parts = PersianDigits.toEnglish(text.trim()).split('/', '-', '.', '_')
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (y !in JalaliCalendar.MIN_YEAR..JalaliCalendar.MAX_YEAR || m !in 1..12) return null
            if (d !in 1..JalaliCalendar.monthLength(y, m)) return null
            return JalaliDate(y, m, d)
        }
    }
}
