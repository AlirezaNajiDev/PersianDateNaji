package com.naji.persiandate.compose

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.naji.persiandate.core.HolidayProvider
import com.naji.persiandate.core.IranSolarHolidays
import com.naji.persiandate.core.JalaliDate

/** All user-visible texts. Override to translate or rephrase. */
@Immutable
data class PersianDatePickerStrings(
    val selectDate: String = "انتخاب تاریخ",
    val selectRange: String = "انتخاب بازه",
    val noSelection: String = "تاریخ را انتخاب کنید",
    val rangeStart: String = "شروع",
    val rangeEnd: String = "پایان",
    val confirm: String = "تأیید",
    val cancel: String = "انصراف",
    val today: String = "امروز",
    val previousMonth: String = "ماه قبل",
    val nextMonth: String = "ماه بعد",
    val selectYear: String = "انتخاب سال",
    /** `%s` is replaced with the number of days. */
    val daysFormat: String = "%s روز",
    val presetToday: String = "امروز",
    val presetLast7Days: String = "۷ روز اخیر",
    val presetLast30Days: String = "۳۰ روز اخیر",
    val presetThisMonth: String = "این ماه",
    val presetLastMonth: String = "ماه قبل",
)

/** Behaviour switches shared by all pickers. */
@Immutable
data class PersianDatePickerConfig(
    /** Show ۱۲۳ instead of 123. */
    val persianDigits: Boolean = true,
    /** Colour official holidays from [holidayProvider]. */
    val showHolidays: Boolean = true,
    val holidayProvider: HolidayProvider = IranSolarHolidays,
    /** Colour Fridays like holidays. */
    val highlightFridays: Boolean = true,
    val showTodayButton: Boolean = true,
    /** Swipe left/right on the calendar to change month. */
    val enableSwipe: Boolean = true,
    /** Show the gradient header with the selected date. */
    val showHeader: Boolean = true,
    /** Also show the Gregorian equivalent under the headline. */
    val showGregorianHint: Boolean = false,
    /** Lay the picker out right-to-left (recommended for Persian). */
    val rightToLeft: Boolean = true,
    /** Small Gregorian day number under every Jalali day (dual calendar). */
    val showGregorianDays: Boolean = false,
    /** Dates that get a small dot (events, deadlines, bookings...). */
    val markedDates: Set<JalaliDate> = emptySet(),
    /** Light haptic tick when a day is tapped. */
    val hapticFeedback: Boolean = true,
    /** Quick-select chips (today, last 7 days, this month...) above the range calendar. */
    val showRangePresets: Boolean = true,
)

/** Every colour used by the pickers. Build with [PersianDatePickerDefaults.colors]. */
@Immutable
class PersianDatePickerColors(
    val container: Color,
    val headerContainer: Color,
    val headerAccent: Color,
    val headerContent: Color,
    val headerSecondaryContent: Color,
    val title: Color,
    val dayContent: Color,
    val weekdayLabel: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val rangeBand: Color,
    val rangeBandContent: Color,
    val todayOutline: Color,
    val holiday: Color,
    val disabledContent: Color,
)

object PersianDatePickerDefaults {
    val DialogShape = RoundedCornerShape(28.dp)

    /** Colours derived from the current [MaterialTheme], so light/dark and dynamic colour just work. */
    @Composable
    fun colors(
        container: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        headerContainer: Color = MaterialTheme.colorScheme.primary,
        headerAccent: Color = MaterialTheme.colorScheme.tertiary,
        headerContent: Color = MaterialTheme.colorScheme.onPrimary,
        headerSecondaryContent: Color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f),
        title: Color = MaterialTheme.colorScheme.onSurface,
        dayContent: Color = MaterialTheme.colorScheme.onSurface,
        weekdayLabel: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainer: Color = MaterialTheme.colorScheme.primary,
        selectedContent: Color = MaterialTheme.colorScheme.onPrimary,
        rangeBand: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
        rangeBandContent: Color = MaterialTheme.colorScheme.onSurface,
        todayOutline: Color = MaterialTheme.colorScheme.primary,
        holiday: Color = MaterialTheme.colorScheme.error,
        disabledContent: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f),
    ): PersianDatePickerColors = PersianDatePickerColors(
        container, headerContainer, headerAccent, headerContent, headerSecondaryContent,
        title, dayContent, weekdayLabel, selectedContainer, selectedContent,
        rangeBand, rangeBandContent, todayOutline, holiday, disabledContent,
    )
}
