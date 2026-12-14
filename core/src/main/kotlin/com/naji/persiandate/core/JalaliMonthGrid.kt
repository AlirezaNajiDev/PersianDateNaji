package com.naji.persiandate.core


class JalaliMonthGrid(val year: Int, val month: Int) {
    val firstDay: JalaliDate = JalaliDate(year, month, 1)
    val length: Int = firstDay.lengthOfMonth

    val leadingBlanks: Int = firstDay.dayOfWeek.index

    val cells: List<JalaliDate?> = buildList {
        repeat(leadingBlanks) { add(null) }
        for (d in 1..length) add(JalaliDate(year, month, d))
        while (size % 7 != 0) add(null)
    }

    val weeks: List<List<JalaliDate?>> = cells.chunked(7)

    fun weeks(padToRows: Int): List<List<JalaliDate?>> {
        val result = weeks.toMutableList()
        while (result.size < padToRows) result.add(List(7) { null })
        return result
    }
}
