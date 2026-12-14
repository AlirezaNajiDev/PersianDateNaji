package com.naji.persiandate.core

data class JalaliRange(val start: JalaliDate, val end: JalaliDate) {
    init {
        require(start <= end) { "Range start $start is after end $end" }
    }

    val lengthInDays: Int get() = start.daysUntil(end) + 1

    operator fun contains(date: JalaliDate): Boolean = date >= start && date <= end

    fun overlaps(other: JalaliRange): Boolean = start <= other.end && other.start <= end

    fun days(): Sequence<JalaliDate> = generateSequence(start) { if (it < end) it.plusDays(1) else null }

    fun format(
        pattern: String = "yyyy/MM/dd",
        persianDigits: Boolean = false,
        separator: String = " تا ",
        language: JalaliDateLanguage = JalaliDateLanguage.Persian,
    ): String =
        start.format(pattern, persianDigits, language) +
            separator +
            end.format(pattern, persianDigits, language)

    override fun toString(): String = "$start..$end"

    companion object {
        fun of(a: JalaliDate, b: JalaliDate): JalaliRange = if (a <= b) JalaliRange(a, b) else JalaliRange(b, a)
    }
}
