package com.naji.persiandate.core

/**
 * Pattern based formatting.
 *
 * | Token  | Meaning                    | Example     |
 * |--------|----------------------------|-------------|
 * | `yyyy` | year                       | 1403        |
 * | `yy`   | two-digit year             | 03          |
 * | `MMMM` | month name                 | مرداد       |
 * | `MM`   | month, zero padded         | 05          |
 * | `M`    | month                      | 5           |
 * | `dd`   | day, zero padded           | 09          |
 * | `d`    | day                        | 9           |
 * | `EEEE` | weekday name               | پنجشنبه     |
 * | `E`    | weekday initial            | پ           |
 *
 * Text inside single quotes is copied as-is; `''` produces a literal apostrophe.
 */
object JalaliFormatter {
    fun format(date: JalaliDate, pattern: String, persianDigits: Boolean = false): String {
        fun num(value: Int, width: Int = 1): String {
            val s = value.toString().padStart(width, '0')
            return if (persianDigits) PersianDigits.toPersian(s) else s
        }

        val sb = StringBuilder()
        var i = 0
        while (i < pattern.length) {
            val c = pattern[i]
            if (c == '\'') {
                if (i + 1 < pattern.length && pattern[i + 1] == '\'') { // '' -> literal apostrophe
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
                'y' -> sb.append(if (n == 2) num(date.year % 100, 2) else num(date.year, n.coerceAtLeast(1)))
                'M' -> sb.append(if (n >= 3) date.monthName else num(date.month, n))
                'd' -> sb.append(num(date.day, n))
                'E' -> sb.append(if (n >= 3) date.dayOfWeek.fullName else date.dayOfWeek.shortName)
            }
            i = j
        }
        return sb.toString()
    }
}
