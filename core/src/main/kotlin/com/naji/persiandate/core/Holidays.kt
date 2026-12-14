package com.naji.persiandate.core

/** Supplies holiday names for dates. Return `null` when the date is not a holiday. */
fun interface HolidayProvider {
    fun holidayName(date: JalaliDate): String?
}

fun HolidayProvider.isHoliday(date: JalaliDate): Boolean = holidayName(date) != null

/** Combines providers; the first non-null name wins. */
operator fun HolidayProvider.plus(other: HolidayProvider): HolidayProvider =
    HolidayProvider { holidayName(it) ?: other.holidayName(it) }

/** A provider that never reports a holiday. */
object NoHolidays : HolidayProvider {
    override fun holidayName(date: JalaliDate): String? = null
}

/**
 * Official Iranian holidays that fall on a fixed Solar Hijri date.
 *
 * Religious holidays follow the lunar calendar and moon sighting, so they move every year and are
 * deliberately NOT guessed here. Supply them yourself with [CustomHolidays] and combine with `+`.
 */
object IranSolarHolidays : HolidayProvider {
    private val fixed: Map<Int, String> = mapOf(
        key(1, 1) to "نوروز",
        key(1, 2) to "نوروز",
        key(1, 3) to "نوروز",
        key(1, 4) to "نوروز",
        key(1, 12) to "روز جمهوری اسلامی",
        key(1, 13) to "سیزده‌بدر",
        key(3, 14) to "رحلت امام خمینی",
        key(3, 15) to "قیام ۱۵ خرداد",
        key(11, 22) to "پیروزی انقلاب اسلامی",
        key(12, 29) to "ملی شدن صنعت نفت",
    )

    private fun key(month: Int, day: Int) = month * 100 + day

    override fun holidayName(date: JalaliDate): String? = fixed[key(date.month, date.day)]
}

/** Holidays you provide for specific dates (e.g. this year's religious holidays). */
class CustomHolidays(private val holidays: Map<JalaliDate, String>) : HolidayProvider {
    constructor(vararg entries: Pair<JalaliDate, String>) : this(entries.toMap())

    override fun holidayName(date: JalaliDate): String? = holidays[date]
}
