package com.naji.persiandate.core

/** A tiny, dependency-free Gregorian date (no java.time needed, so it works on any Android API level). */
data class GregorianDate(val year: Int, val month: Int, val day: Int) : Comparable<GregorianDate> {
    override fun compareTo(other: GregorianDate): Int =
        compareValuesBy(this, other, GregorianDate::year, GregorianDate::month, GregorianDate::day)

    /** ISO-8601 representation, e.g. `2024-07-30`. */
    override fun toString(): String = "%04d-%02d-%02d".format(year, month, day)

    /** Converts to the Jalali calendar. */
    fun toJalali(): JalaliDate = JalaliDate.fromGregorian(this)
}
