package com.naji.persiandate.core

/**
 * A month laid out as weeks (Saturday first) – exactly what a calendar UI needs.
 * Empty slots before the 1st and after the last day are `null`.
 */
class JalaliMonthGrid(val year: Int, val month: Int) {
    val firstDay: JalaliDate = JalaliDate(year, month, 1)
    val length: Int = firstDay.lengthOfMonth

    /** Number of empty cells before day 1 (0 when the month starts on Saturday). */
    val leadingBlanks: Int = firstDay.dayOfWeek.index

    /** Always a multiple of 7 long. */
    val cells: List<JalaliDate?> = buildList {
        repeat(leadingBlanks) { add(null) }
        for (d in 1..length) add(JalaliDate(year, month, d))
        while (size % 7 != 0) add(null)
    }

    val weeks: List<List<JalaliDate?>> = cells.chunked(7)

    /** [weeks] padded with blank rows so the grid is always [rows] tall (stable dialog height). */
    fun weeks(padToRows: Int): List<List<JalaliDate?>> {
        val result = weeks.toMutableList()
        while (result.size < padToRows) result.add(List(7) { null })
        return result
    }
}
