package com.naji.persiandate.core

object JalaliFormatter {

    fun format(
        date: JalaliDate,
        pattern: String,
        persianDigits: Boolean = false,
        language: JalaliDateLanguage = JalaliDateLanguage.Persian,
    ): String {

        fun num(value: Int, width: Int = 1): String {
            val s = value.toString().padStart(width, '0')
            return if (persianDigits) PersianDigits.toPersian(s) else s
        }

        val monthName = when (language) {
            JalaliDateLanguage.Persian -> PersianMonths.name(date.month)
            JalaliDateLanguage.English -> PersianMonths.englishName(date.month)
        }

        val dayFullName = when (language) {
            JalaliDateLanguage.Persian -> date.dayOfWeek.fullName
            JalaliDateLanguage.English -> date.dayOfWeek.englishFullName
        }

        val dayShortName = when (language) {
            JalaliDateLanguage.Persian -> date.dayOfWeek.shortName
            JalaliDateLanguage.English -> date.dayOfWeek.englishShortName
        }

        val sb = StringBuilder()
        var i = 0

        while (i < pattern.length) {
            val c = pattern[i]

            if (c == '\'') {
                if (i + 1 < pattern.length && pattern[i + 1] == '\'') {
                    sb.append('\'')
                    i += 2
                    continue
                }

                val end = pattern.indexOf('\'', i + 1)
                if (end < 0) {
                    sb.append(pattern.substring(i + 1))
                    break
                }

                sb.append(pattern, i + 1, end)
                i = end + 1
                continue
            }

            if (c !in "yMdE") {
                sb.append(c)
                i++
                continue
            }

            var j = i
            while (j < pattern.length && pattern[j] == c) j++

            val n = j - i

            when (c) {
                'y' -> sb.append(
                    if (n == 2) num(date.year % 100, 2)
                    else num(date.year, n.coerceAtLeast(1))
                )

                'M' -> sb.append(
                    if (n >= 3) monthName else num(date.month, n)
                )

                'd' -> sb.append(num(date.day, n))

                'E' -> sb.append(
                    if (n >= 3) dayFullName else dayShortName
                )
            }

            i = j
        }

        return sb.toString()
    }
}
