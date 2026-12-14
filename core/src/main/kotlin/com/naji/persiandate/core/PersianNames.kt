package com.naji.persiandate.core

/** Days of the Persian week. The week starts on Saturday. */
enum class PersianDayOfWeek(val fullName: String, val shortName: String) {
    SATURDAY("شنبه", "ش"),
    SUNDAY("یکشنبه", "ی"),
    MONDAY("دوشنبه", "د"),
    TUESDAY("سه‌شنبه", "س"),
    WEDNESDAY("چهارشنبه", "چ"),
    THURSDAY("پنجشنبه", "پ"),
    FRIDAY("جمعه", "ج");

    /** 0 for Saturday ... 6 for Friday. */
    val index: Int get() = ordinal

    /** Friday is the official weekend day in Iran. */
    val isWeekend: Boolean get() = this == FRIDAY

    companion object {
        fun fromIndex(index: Int): PersianDayOfWeek = entries[((index % 7) + 7) % 7]
    }
}

/** Names of the twelve Jalali months. */
object PersianMonths {
    val names: List<String> = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    /** Name of [month] (1..12). */
    fun name(month: Int): String = names[month - 1]
}

/** Persian / Arabic-Indic digit helpers. */
object PersianDigits {
    private const val PERSIAN = "۰۱۲۳۴۵۶۷۸۹"
    private const val ARABIC = "٠١٢٣٤٥٦٧٨٩"

    /** Replaces ASCII digits with Persian digits. */
    fun toPersian(text: String): String {
        val sb = StringBuilder(text.length)
        for (c in text) sb.append(if (c in '0'..'9') PERSIAN[c - '0'] else c)
        return sb.toString()
    }

    /** Replaces Persian and Arabic-Indic digits with ASCII digits. */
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

/** Formats this number, optionally with Persian digits. */
fun Int.toLocalizedDigits(persian: Boolean = true): String =
    if (persian) PersianDigits.toPersian(toString()) else toString()
