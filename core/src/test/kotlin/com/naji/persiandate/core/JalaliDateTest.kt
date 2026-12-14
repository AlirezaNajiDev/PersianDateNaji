package com.naji.persiandate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JalaliDateTest {

    @Test
    fun convertsToGregorianAndBack() {
        assertEquals(GregorianDate(2024, 7, 30), JalaliDate(1403, 5, 9).toGregorian())
        assertEquals(GregorianDate(2024, 3, 20), JalaliDate(1403, 1, 1).toGregorian())
        assertEquals(GregorianDate(2026, 12, 13), JalaliDate(1405, 9, 22).toGregorian())
        assertEquals(JalaliDate(1403, 5, 9), JalaliDate.fromGregorian(2024, 7, 30))
        assertEquals(JalaliDate(1, 1, 1).toEpochDay(), JalaliDate.fromEpochDay(JalaliDate(1, 1, 1).toEpochDay()).toEpochDay())
    }

    @Test
    fun leapYears() {
        listOf(1399, 1403, 1408, 1412).forEach { assertTrue(JalaliCalendar.isLeapYear(it), "$it should be leap") }
        listOf(1400, 1401, 1402, 1404).forEach { assertFalse(JalaliCalendar.isLeapYear(it), "$it should not be leap") }
        assertEquals(30, JalaliCalendar.monthLength(1403, 12))
        assertEquals(29, JalaliCalendar.monthLength(1404, 12))
        assertEquals(31, JalaliCalendar.monthLength(1404, 6))
        assertEquals(30, JalaliCalendar.monthLength(1404, 7))
    }

    @Test
    fun dayOfWeek() {
        assertEquals(PersianDayOfWeek.TUESDAY, JalaliDate(1403, 5, 9).dayOfWeek) // 2024-07-30 is a Tuesday
        assertEquals(PersianDayOfWeek.SUNDAY, JalaliDate(1405, 9, 22).dayOfWeek) // 2026-12-13
        assertEquals(PersianDayOfWeek.FRIDAY, JalaliDate(1405, 9, 27).dayOfWeek) // 2026-12-18
    }

    @Test
    fun arithmeticClampsDays() {
        assertEquals(JalaliDate(1404, 12, 29), JalaliDate(1403, 12, 30).plusYears(1))
        assertEquals(JalaliDate(1403, 7, 30), JalaliDate(1403, 6, 31).plusMonths(1))
        assertEquals(JalaliDate(1404, 1, 1), JalaliDate(1403, 12, 30).plusDays(1))
        assertEquals(JalaliDate(1403, 12, 30), JalaliDate(1404, 1, 1).minusDays(1))
        assertEquals(366, JalaliDate(1403, 1, 1).daysUntil(JalaliDate(1404, 1, 1)))
    }

    @Test
    fun validation() {
        assertFailsWith<IllegalArgumentException> { JalaliDate(1404, 12, 30) }
        assertFailsWith<IllegalArgumentException> { JalaliDate(1404, 13, 1) }
        assertFailsWith<IllegalArgumentException> { JalaliDate(1404, 7, 31) }
    }

    @Test
    fun formatAndParse() {
        val d = JalaliDate(1403, 5, 9)
        assertEquals("1403/05/09", d.toString())
        assertEquals("۱۴۰۳/۰۵/۰۹", d.format(persianDigits = true))
        assertEquals("سه‌شنبه ۹ مرداد ۱۴۰۳", d.format("EEEE d MMMM yyyy", persianDigits = true))
        assertEquals("03-5-9 'x", d.format("yy-M-d '''x"))
        assertEquals(d, JalaliDate.parse("۱۴۰۳/۰۵/۰۹"))
        assertEquals(d, JalaliDate.parse("1403-5-9"))
        assertNull(JalaliDate.parseOrNull("1404/12/30"))
        assertNull(JalaliDate.parseOrNull("hello"))
    }

    @Test
    fun rangeBasics() {
        val r = JalaliRange.of(JalaliDate(1403, 5, 20), JalaliDate(1403, 5, 10))
        assertEquals(11, r.lengthInDays)
        assertTrue(JalaliDate(1403, 5, 15) in r)
        assertFalse(JalaliDate(1403, 5, 21) in r)
        assertEquals(11, r.days().count())
        assertTrue(r.overlaps(JalaliRange(JalaliDate(1403, 5, 20), JalaliDate(1403, 6, 1))))
    }

    @Test
    fun monthGrid() {
        val g = JalaliMonthGrid(1403, 5)
        assertEquals(0, g.cells.size % 7)
        assertEquals(31, g.cells.count { it != null })
        assertEquals(g.firstDay.dayOfWeek.index, g.leadingBlanks)
        assertEquals(6, g.weeks(6).size)
    }

    @Test
    fun holidays() {
        assertEquals("نوروز", IranSolarHolidays.holidayName(JalaliDate(1403, 1, 1)))
        assertNull(IranSolarHolidays.holidayName(JalaliDate(1403, 5, 9)))
        val custom = CustomHolidays(JalaliDate(1403, 5, 9) to "تست")
        assertEquals("تست", (IranSolarHolidays + custom).holidayName(JalaliDate(1403, 5, 9)))
    }
}
