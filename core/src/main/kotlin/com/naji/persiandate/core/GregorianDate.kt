package com.naji.persiandate.core

data class GregorianDate(val year: Int, val month: Int, val day: Int) : Comparable<GregorianDate> {
    override fun compareTo(other: GregorianDate): Int =
        compareValuesBy(this, other, GregorianDate::year, GregorianDate::month, GregorianDate::day)

    override fun toString(): String = "%04d-%02d-%02d".format(year, month, day)

    fun toJalali(): JalaliDate = JalaliDate.fromGregorian(this)
}
