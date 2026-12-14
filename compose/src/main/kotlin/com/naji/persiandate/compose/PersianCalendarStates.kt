package com.naji.persiandate.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.naji.persiandate.core.JalaliCalendar
import com.naji.persiandate.core.JalaliDate
import com.naji.persiandate.core.JalaliRange

private const val NONE = Int.MIN_VALUE


@Stable
abstract class PersianCalendarState internal constructor(
    initialDisplayed: JalaliDate,
    val minDate: JalaliDate?,
    val maxDate: JalaliDate?,
    yearRangeOverride: IntRange?,
    val isDateEnabled: (JalaliDate) -> Boolean,
) {
    val today: JalaliDate = JalaliDate.today()

    val yearRange: IntRange = run {
        val lo = (yearRangeOverride?.first ?: minDate?.year ?: (today.year - 100)).coerceAtLeast(JalaliCalendar.MIN_YEAR)
        val hi = (yearRangeOverride?.last ?: maxDate?.year ?: (today.year + 30)).coerceAtMost(JalaliCalendar.MAX_YEAR)
        lo..hi
    }

    private val minMonthKey: Int = maxOf(yearRange.first * 12, minDate?.let { monthKey(it.year, it.month) } ?: Int.MIN_VALUE)
    private val maxMonthKey: Int = minOf(yearRange.last * 12 + 11, maxDate?.let { monthKey(it.year, it.month) } ?: Int.MAX_VALUE)

    init {
        require(minMonthKey <= maxMonthKey) { "minDate/maxDate/yearRange leave no selectable month" }
    }

    var displayedYear: Int by mutableIntStateOf(0)
        private set
    var displayedMonth: Int by mutableIntStateOf(1)
        private set

    var showYearPicker: Boolean by mutableStateOf(false)

    var showMonthPicker: Boolean by mutableStateOf(false)

    init {
        showMonth(initialDisplayed.year, initialDisplayed.month)
    }

    val canGoPrevious: Boolean get() = monthKey(displayedYear, displayedMonth) > minMonthKey
    val canGoNext: Boolean get() = monthKey(displayedYear, displayedMonth) < maxMonthKey


    fun isSelectable(date: JalaliDate): Boolean =
        (minDate == null || date >= minDate) && (maxDate == null || date <= maxDate) && isDateEnabled(date)

    fun showMonth(year: Int, month: Int) {
        val k = monthKey(year, month).coerceIn(minMonthKey, maxMonthKey)
        displayedYear = Math.floorDiv(k, 12)
        displayedMonth = Math.floorMod(k, 12) + 1
    }

    fun nextMonth() {
        if (canGoNext) showMonth(displayedYear, displayedMonth + 1)
    }

    fun previousMonth() {
        if (canGoPrevious) showMonth(displayedYear, displayedMonth - 1)
    }

    fun selectYear(year: Int) {
        showMonth(year, displayedMonth)
        showYearPicker = false
        showMonthPicker = true
    }

    fun isMonthAvailable(year: Int, month: Int): Boolean = monthKey(year, month) in minMonthKey..maxMonthKey

    fun selectMonth(month: Int) {
        showMonth(displayedYear, month)
        showMonthPicker = false
    }

    open fun goToToday() {
        showYearPicker = false
        showMonthPicker = false
        showMonth(today.year, today.month)
    }

    internal abstract fun onDayClick(date: JalaliDate)

    private fun monthKey(year: Int, month: Int): Int = year * 12 + (month - 1)
}

@Stable
class PersianDatePickerState(
    initialSelectedDate: JalaliDate? = null,
    initialDisplayedMonth: JalaliDate = initialSelectedDate ?: JalaliDate.today(),
    minDate: JalaliDate? = null,
    maxDate: JalaliDate? = null,
    yearRange: IntRange? = null,
    isDateEnabled: (JalaliDate) -> Boolean = { true },
) : PersianCalendarState(initialDisplayedMonth, minDate, maxDate, yearRange, isDateEnabled) {

    var selectedDate: JalaliDate? by mutableStateOf(initialSelectedDate)


    override fun onDayClick(date: JalaliDate) {
        if (isSelectable(date)) selectedDate = date
    }

    override fun goToToday() {
        super.goToToday()
        if (isSelectable(today)) selectedDate = today
    }

    companion object {
        fun saver(
            minDate: JalaliDate?,
            maxDate: JalaliDate?,
            yearRange: IntRange?,
            isDateEnabled: (JalaliDate) -> Boolean,
        ): Saver<PersianDatePickerState, Any> = listSaver(
            save = {
                listOf(it.selectedDate?.toEpochDay() ?: NONE, it.displayedYear, it.displayedMonth)
            },
            restore = {
                PersianDatePickerState(
                    initialSelectedDate = it[0].takeIf { v -> v != NONE }?.let { day -> JalaliDate.fromEpochDay(day) },
                    initialDisplayedMonth = JalaliDate(it[1], it[2], 1),
                    minDate = minDate,
                    maxDate = maxDate,
                    yearRange = yearRange,
                    isDateEnabled = isDateEnabled,
                )
            },
        )
    }
}


@Stable
class PersianDateRangePickerState(
    initialStartDate: JalaliDate? = null,
    initialEndDate: JalaliDate? = null,
    initialDisplayedMonth: JalaliDate = initialStartDate ?: JalaliDate.today(),
    minDate: JalaliDate? = null,
    maxDate: JalaliDate? = null,
    yearRange: IntRange? = null,
    val maxRangeDays: Int? = null,
    isDateEnabled: (JalaliDate) -> Boolean = { true },
) : PersianCalendarState(initialDisplayedMonth, minDate, maxDate, yearRange, isDateEnabled) {

    var startDate: JalaliDate? by mutableStateOf(initialStartDate)
        private set
    var endDate: JalaliDate? by mutableStateOf(initialEndDate)
        private set

    val selectedRange: JalaliRange?
        get() {
            val s = startDate
            val e = endDate
            return if (s != null && e != null) JalaliRange(s, e) else null
        }

    fun clear() {
        startDate = null
        endDate = null
    }

    fun isRangeAllowed(range: JalaliRange): Boolean =
        (minDate == null || range.end >= minDate) &&
            (maxDate == null || range.start <= maxDate) &&
            (maxRangeDays == null || range.lengthInDays <= maxRangeDays)

    fun setRange(range: JalaliRange): Boolean {
        if (!isRangeAllowed(range)) return false
        val s = maxOf(range.start, minDate ?: range.start)
        val e = minOf(range.end, maxDate ?: range.end)
        if (s > e) return false
        startDate = s
        endDate = e
        showYearPicker = false
        showMonthPicker = false
        showMonth(s.year, s.month)
        return true
    }

    override fun goToToday() {
        super.goToToday()
        if (isSelectable(today)) {
            setRange(JalaliRange(today, today))
        }
    }

    override fun onDayClick(date: JalaliDate) {
        if (!isSelectable(date)) return
        val s = startDate
        val e = endDate
        when {
            s == null || e != null -> {
                startDate = date
                endDate = null
            }
            date < s -> startDate = date
            maxRangeDays != null && s.daysUntil(date) + 1 > maxRangeDays -> startDate = date
            else -> endDate = date
        }
    }

    companion object {
        fun saver(
            minDate: JalaliDate?,
            maxDate: JalaliDate?,
            yearRange: IntRange?,
            maxRangeDays: Int?,
            isDateEnabled: (JalaliDate) -> Boolean,
        ): Saver<PersianDateRangePickerState, Any> = listSaver(
            save = {
                listOf(
                    it.startDate?.toEpochDay() ?: NONE,
                    it.endDate?.toEpochDay() ?: NONE,
                    it.displayedYear,
                    it.displayedMonth,
                )
            },
            restore = {
                PersianDateRangePickerState(
                    initialStartDate = it[0].takeIf { v -> v != NONE }?.let { day -> JalaliDate.fromEpochDay(day) },
                    initialEndDate = it[1].takeIf { v -> v != NONE }?.let { day -> JalaliDate.fromEpochDay(day) },
                    initialDisplayedMonth = JalaliDate(it[2], it[3], 1),
                    minDate = minDate,
                    maxDate = maxDate,
                    yearRange = yearRange,
                    maxRangeDays = maxRangeDays,
                    isDateEnabled = isDateEnabled,
                )
            },
        )
    }
}

@Composable
fun rememberPersianDatePickerState(
    initialSelectedDate: JalaliDate? = null,
    initialDisplayedMonth: JalaliDate = initialSelectedDate ?: JalaliDate.today(),
    minDate: JalaliDate? = null,
    maxDate: JalaliDate? = null,
    yearRange: IntRange? = null,
    isDateEnabled: (JalaliDate) -> Boolean = { true },
): PersianDatePickerState = rememberSaveable(
    minDate, maxDate, yearRange,
    saver = PersianDatePickerState.saver(minDate, maxDate, yearRange, isDateEnabled),
) {
    PersianDatePickerState(initialSelectedDate, initialDisplayedMonth, minDate, maxDate, yearRange, isDateEnabled)
}

@Composable
fun rememberPersianDateRangePickerState(
    initialStartDate: JalaliDate? = null,
    initialEndDate: JalaliDate? = null,
    initialDisplayedMonth: JalaliDate = initialStartDate ?: JalaliDate.today(),
    minDate: JalaliDate? = null,
    maxDate: JalaliDate? = null,
    yearRange: IntRange? = null,
    maxRangeDays: Int? = null,
    isDateEnabled: (JalaliDate) -> Boolean = { true },
): PersianDateRangePickerState = rememberSaveable(
    minDate, maxDate, yearRange, maxRangeDays,
    saver = PersianDateRangePickerState.saver(minDate, maxDate, yearRange, maxRangeDays, isDateEnabled),
) {
    PersianDateRangePickerState(
        initialStartDate, initialEndDate, initialDisplayedMonth,
        minDate, maxDate, yearRange, maxRangeDays, isDateEnabled,
    )
}
