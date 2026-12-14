package com.naji.persiandate.core

/** An inclusive range of Jalali dates. [start] is never after [end]. */
data class JalaliRange(val start: JalaliDate, val end: JalaliDate) {
    init {
        require(start <= end) { "Range start $start is after end $end" }
    }

    /** Number of days, counting both ends (a single-day range has length 1). */
    val lengthInDays: Int get() = start.daysUntil(end) + 1

    operator fun contains(date: JalaliDate): Boolean = date >= start && date <= end

    fun overlaps(other: JalaliRange): Boolean = start <= other.end && other.start <= end

    /** Every day of the range, lazily. */
    fun days(): Sequence<JalaliDate> = generateSequence(start) { if (it < end) it.plusDays(1) else null }

    fun format(pattern: String = "yyyy/MM/dd", persianDigits: Boolean = false, separator: String = " تا "): String =
        start.format(pattern, persianDigits) + separator + end.format(pattern, persianDigits)

    override fun toString(): String = "$start..$end"

    companion object {
        /** Builds a range from two dates in any order. */
        fun of(a: JalaliDate, b: JalaliDate): JalaliRange = if (a <= b) JalaliRange(a, b) else JalaliRange(b, a)
    }
}
