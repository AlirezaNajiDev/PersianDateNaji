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
import com.naji.persiandate.core.JalaliDateLanguage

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

@Immutable
data class PersianDatePickerConfig(
    val language: JalaliDateLanguage = JalaliDateLanguage.Persian,
    val persianDigits: Boolean? = null,
    val showHolidays: Boolean = true,
    val holidayProvider: HolidayProvider = IranSolarHolidays,
    val highlightFridays: Boolean = true,
    val showTodayButton: Boolean = true,
    val enableSwipe: Boolean = true,
    val showHeader: Boolean = true,
    val showGregorianHint: Boolean = false,
    val rightToLeft: Boolean? = null,
    val showGregorianDays: Boolean = false,
    val markedDates: Set<JalaliDate> = emptySet(),
    val hapticFeedback: Boolean = true,
    val showRangePresets: Boolean = true,
) {
    val usePersianDigits: Boolean
        get() = persianDigits ?: (language == JalaliDateLanguage.Persian)

    val isRightToLeft: Boolean
        get() = rightToLeft ?: (language == JalaliDateLanguage.Persian)
}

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

    fun strings(language: JalaliDateLanguage): PersianDatePickerStrings =
        when (language) {
            JalaliDateLanguage.Persian -> PersianDatePickerStrings()
            JalaliDateLanguage.English -> PersianDatePickerStrings(
                selectDate = "Select date",
                selectRange = "Select date range",
                noSelection = "Choose a date",
                rangeStart = "Start",
                rangeEnd = "End",
                confirm = "Confirm",
                cancel = "Cancel",
                today = "Today",
                previousMonth = "Previous month",
                nextMonth = "Next month",
                selectYear = "Select year",
                daysFormat = "%s days",
                presetToday = "Today",
                presetLast7Days = "Last 7 days",
                presetLast30Days = "Last 30 days",
                presetThisMonth = "This month",
                presetLastMonth = "Last month",
            )
        }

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
