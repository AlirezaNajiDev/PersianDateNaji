package com.naji.persiandate.core

enum class PersianDayOfWeek(val fullName: String, val shortName: String) {
    SATURDAY("شنبه", "ش"),
    SUNDAY("یکشنبه", "ی"),
    MONDAY("دوشنبه", "د"),
    TUESDAY("سه‌شنبه", "س"),
    WEDNESDAY("چهارشنبه", "چ"),
    THURSDAY("پنجشنبه", "پ"),
    FRIDAY("جمعه", "ج");

    val index: Int get() = ordinal

    val isWeekend: Boolean get() = this == FRIDAY

    val englishFullName: String
        get() = when (this) {
            SATURDAY -> "Saturday"
            SUNDAY -> "Sunday"
            MONDAY -> "Monday"
            TUESDAY -> "Tuesday"
            WEDNESDAY -> "Wednesday"
            THURSDAY -> "Thursday"
            FRIDAY -> "Friday"
        }

    val englishShortName: String
        get() = when (this) {
            SATURDAY -> "Sat"
            SUNDAY -> "Sun"
            MONDAY -> "Mon"
            TUESDAY -> "Tue"
            WEDNESDAY -> "Wed"
            THURSDAY -> "Thu"
            FRIDAY -> "Fri"
        }

    companion object {
        fun fromIndex(index: Int): PersianDayOfWeek = entries[((index % 7) + 7) % 7]
    }
}

object PersianMonths {
    val names: List<String> = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    val englishNames: List<String> = listOf(
        "Farvardin", "Ordibehesht", "Khordad", "Tir",
        "Mordad", "Shahrivar", "Mehr", "Aban",
        "Azar", "Dey", "Bahman", "Esfand",
    )

    fun name(month: Int): String = names[month - 1]

    fun englishName(month: Int): String = englishNames[month - 1]
}

object PersianDigits {
    private const val PERSIAN = "۰۱۲۳۴۵۶۷۸۹"
    private const val ARABIC = "٠١٢٣٤٥٦٧٨٩"

    fun toPersian(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(if (c in '0'..'9') PERSIAN[c - '0'] else c)
        return sb.toString()
    }

    fun toEnglish(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) {
            val p = PERSIAN.indexOf(c)
            val a = ARABIC.indexOf(c)
            sb.append(
                when {
                    p >= 0 -> '0' + p
                    a >= 0 -> '0' + a
                    else -> c
                },
            )
        }
        return sb.toString()
    }
}

fun Int.toLocalizedDigits(persian: Boolean = true): String =
    if (persian) PersianDigits.toPersian(toString()) else toString()
