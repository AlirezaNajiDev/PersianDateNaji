package com.naji.persiandate.compose
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.naji.persiandate.core.JalaliDate
import com.naji.persiandate.core.JalaliMonthGrid
import com.naji.persiandate.core.PersianDayOfWeek
import com.naji.persiandate.core.PersianMonths
import com.naji.persiandate.core.toLocalizedDigits

internal class DayMarks(
    val selected: Boolean = false,
    val inBand: Boolean = false,
    val bandToLater: Boolean = false,
    val bandToEarlier: Boolean = false,
)

internal val NoMarks = DayMarks()

private enum class PanelMode { Days, Months, Years }

private enum class ChevronDirection { Left, Right, Down }

@Composable
private fun Chevron(direction: ChevronDirection, color: Color, modifier: Modifier = Modifier.size(24.dp)) {
    Canvas(modifier) {
        val s = size.minDimension
        val path = Path().apply {
            when (direction) {
                ChevronDirection.Left -> {
                    moveTo(s * 0.6f, s * 0.3f); lineTo(s * 0.4f, s * 0.5f); lineTo(s * 0.6f, s * 0.7f)
                }
                ChevronDirection.Right -> {
                    moveTo(s * 0.4f, s * 0.3f); lineTo(s * 0.6f, s * 0.5f); lineTo(s * 0.4f, s * 0.7f)
                }
                ChevronDirection.Down -> {
                    moveTo(s * 0.3f, s * 0.4f); lineTo(s * 0.5f, s * 0.6f); lineTo(s * 0.7f, s * 0.4f)
                }
            }
        }
        drawPath(
            path, color,
            style = Stroke(width = s * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
internal fun RangeArrow(color: Color) = Chevron(ChevronDirection.Left, color, Modifier.size(28.dp))

@Composable
private fun NavButton(
    direction: ChevronDirection,
    enabled: Boolean,
    description: String,
    colors: PersianDatePickerColors,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Chevron(direction, if (enabled) colors.title else colors.disabledContent)
    }
}

@Composable
private fun MonthNavigator(
    state: PersianCalendarState,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
    strings: PersianDatePickerStrings,
) {
    val chooserOpen = state.showYearPicker || state.showMonthPicker
    val rotation by animateFloatAsState(if (chooserOpen) 180f else 0f, tween(220), label = "yearArrow")

    val previousDirection = if (config.isRightToLeft) ChevronDirection.Right else ChevronDirection.Left
    val nextDirection = if (config.isRightToLeft) ChevronDirection.Left else ChevronDirection.Right

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavButton(
            previousDirection,
            enabled = !chooserOpen && state.canGoPrevious,
            description = strings.previousMonth,
            colors = colors,
            onClick = state::previousMonth,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(role = Role.Button) {
                    if (state.showMonthPicker) state.showMonthPicker = false
                    else state.showYearPicker = !state.showYearPicker
                }
                .semantics { contentDescription = strings.selectYear }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimatedContent(
                    targetState = state.displayedYear * 12 + state.displayedMonth,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "monthTitle",
                ) { key ->
                    val y = Math.floorDiv(key - 1, 12)
                    val m = Math.floorMod(key - 1, 12) + 1
                    Text(
                        text = (if (config.language == com.naji.persiandate.core.JalaliDateLanguage.Persian) PersianMonths.name(m) else PersianMonths.englishName(m)) + " " + y.toLocalizedDigits(config.usePersianDigits),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.title,
                    )
                }
                Chevron(ChevronDirection.Down, colors.title, Modifier.size(24.dp).rotate(rotation))
            }
        }
        NavButton(
            nextDirection,
            enabled = !chooserOpen && state.canGoNext,
            description = strings.nextMonth,
            colors = colors,
            onClick = state::nextMonth,
        )
    }
}
@Composable
private fun WeekdayHeader(config: PersianDatePickerConfig, colors: PersianDatePickerColors) {
    Row(Modifier.fillMaxWidth().aspectRatio(7f)) {
        PersianDayOfWeek.entries.forEach { dow ->
            Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (config.language == com.naji.persiandate.core.JalaliDateLanguage.Persian) dow.shortName else dow.englishShortName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (config.highlightFridays && dow.isWeekend) colors.holiday else colors.weekdayLabel,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun DrawScope.drawRangeBand(marks: DayMarks, col: Int, color: Color, inset: Float) {
    if (!marks.bandToLater && !marks.bandToEarlier) return
    val w = size.width
    val h = size.height
    val laterEdge = if (layoutDirection == LayoutDirection.Rtl) 0f else w
    val earlierEdge = w - laterEdge
    val center = w / 2f
    val capLater = marks.bandToLater && col == 6
    val capEarlier = marks.bandToEarlier && col == 0
    val from = if (marks.bandToEarlier && !capEarlier) earlierEdge else center
    val to = if (marks.bandToLater && !capLater) laterEdge else center
    val bandHeight = h - 2 * inset
    drawRect(
        color = color,
        topLeft = Offset(minOf(from, to), inset),
        size = Size(kotlin.math.abs(to - from), bandHeight),
    )
    if (capLater || capEarlier) {
        drawCircle(color = color, radius = bandHeight / 2f, center = Offset(center, h / 2f))
    }
}

@Composable
private fun DayCell(
    date: JalaliDate,
    column: Int,
    marks: DayMarks,
    isToday: Boolean,
    enabled: Boolean,
    isHolidayOrFriday: Boolean,
    holidayName: String?,
    marked: Boolean,
    gregorianDay: Int?,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
    onClick: () -> Unit,
) {
    val insetPx = with(LocalDensity.current) { 2.dp.toPx() }
    val textColor = when {
        marks.selected -> colors.selectedContent
        !enabled -> colors.disabledContent
        isHolidayOrFriday -> colors.holiday
        marks.inBand -> colors.rangeBandContent
        else -> colors.dayContent
    }
    val description = date.format(
        "EEEE d MMMM yyyy",
        config.usePersianDigits,
        config.language,
    ) + (if (holidayName != null) {
        if (config.language == com.naji.persiandate.core.JalaliDateLanguage.Persian) "، $holidayName"
        else ", $holidayName"
    } else "")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { drawRangeBand(marks, column, colors.rangeBand, insetPx) }
            .padding(2.dp)
            .clip(CircleShape)
            .then(if (marks.selected) Modifier.background(colors.selectedContainer) else Modifier)
            .then(
                if (isToday && !marks.selected) Modifier.border(1.5.dp, colors.todayOutline, CircleShape)
                else Modifier,
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = description
                selected = marks.selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = date.day.toLocalizedDigits(config.usePersianDigits),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (marks.selected || isToday) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
            )
            if (gregorianDay != null) {
                Text(
                    text = gregorianDay.toLocalizedDigits(config.usePersianDigits),
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    color = textColor.copy(alpha = 0.6f),
                )
            }
        }
        if (marked) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (marks.selected) colors.selectedContent else colors.todayOutline),
            )
        }
    }
}

@Composable
private fun MonthGridView(
    year: Int,
    month: Int,
    state: PersianCalendarState,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
    marksOf: (JalaliDate) -> DayMarks,
) {
    val grid = remember(year, month) { JalaliMonthGrid(year, month) }
    val haptic = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth()) {
        grid.weeks(6).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEachIndexed { column, date ->
                    Box(Modifier.weight(1f).aspectRatio(1f)) {
                        if (date != null) {
                            val holiday = if (config.showHolidays) config.holidayProvider.holidayName(date) else null
                            val friday = config.highlightFridays && date.dayOfWeek.isWeekend
                            DayCell(
                                date = date,
                                column = column,
                                marks = marksOf(date),
                                isToday = date == state.today,
                                enabled = state.isSelectable(date),
                                isHolidayOrFriday = holiday != null || friday,
                                holidayName = holiday,
                                marked = date in config.markedDates,
                                gregorianDay = if (config.showGregorianDays) date.toGregorian().day else null,
                                config = config,
                                colors = colors,
                                onClick = {
                                    if (config.hapticFeedback) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    state.onDayClick(date)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearGrid(
    state: PersianCalendarState,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
) {
    val years = remember(state.yearRange) { state.yearRange.toList() }
    val selectedIndex = years.indexOf(state.displayedYear).coerceAtLeast(0)
    val gridState = rememberLazyGridState(
        initialFirstVisibleItemIndex = ((selectedIndex / 3) * 3 - 3).coerceAtLeast(0),
    )
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(years, key = { it }) { year ->
            val isSelected = year == state.displayedYear
            val isCurrent = year == state.today.year
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .then(if (isSelected) Modifier.background(colors.selectedContainer) else Modifier)
                    .then(
                        if (isCurrent && !isSelected) Modifier.border(1.5.dp, colors.todayOutline, RoundedCornerShape(22.dp))
                        else Modifier,
                    )
                    .clickable(role = Role.Button) { state.selectYear(year) }
                    .semantics { selected = isSelected },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = year.toLocalizedDigits(config.usePersianDigits),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected || isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) colors.selectedContent else colors.dayContent,
                )
            }
        }
    }
}

@Composable
private fun MonthChooser(state: PersianCalendarState, config: PersianDatePickerConfig, colors: PersianDatePickerColors) {
    val year = state.displayedYear
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false,
    ) {
        items((1..12).toList(), key = { it }) { month ->
            val available = state.isMonthAvailable(year, month)
            val isSelected = month == state.displayedMonth
            val isCurrent = year == state.today.year && month == state.today.month
            Box(
                modifier = Modifier
                    .height(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .then(if (isSelected) Modifier.background(colors.selectedContainer) else Modifier)
                    .then(
                        if (isCurrent && !isSelected) Modifier.border(1.5.dp, colors.todayOutline, RoundedCornerShape(18.dp))
                        else Modifier,
                    )
                    .clickable(enabled = available, role = Role.Button) { state.selectMonth(month) }
                    .semantics { selected = isSelected },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (config.language == com.naji.persiandate.core.JalaliDateLanguage.Persian) PersianMonths.name(month) else PersianMonths.englishName(month),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected || isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                        isSelected -> colors.selectedContent
                        !available -> colors.disabledContent
                        else -> colors.dayContent
                    },
                )
            }
        }
    }
}


@Composable
internal fun CalendarPanel(
    state: PersianCalendarState,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
    strings: PersianDatePickerStrings,
    modifier: Modifier = Modifier,
    marksOf: (JalaliDate) -> DayMarks,
) {
    val thresholdPx = with(LocalDensity.current) { 56.dp.toPx() }
    val mode = when {
        state.showYearPicker -> PanelMode.Years
        state.showMonthPicker -> PanelMode.Months
        else -> PanelMode.Days
    }
    Column(modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        MonthNavigator(state, config, colors, strings)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cell = this.maxWidth / 7
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(cell * 7)
                    .clipToBounds()
                    .pointerInput(state, config.enableSwipe) {
                        if (!config.enableSwipe) return@pointerInput
                        var total = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { total = 0f },
                            onDragEnd = {
                                if (mode == PanelMode.Days) {
                                    if (config.isRightToLeft) {
                                        if (total > thresholdPx) state.nextMonth()
                                        else if (total < -thresholdPx) state.previousMonth()
                                    } else {
                                        if (total < -thresholdPx) state.nextMonth()
                                        else if (total > thresholdPx) state.previousMonth()
                                    }
                                }
                            },
                            onHorizontalDrag = { _, dx -> total += dx },
                        )
                    },
            ) {
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) },
                    label = "calendarMode",
                ) { currentMode ->
                    if (currentMode == PanelMode.Years) {
                        YearGrid(state, config, colors)
                    } else if (currentMode == PanelMode.Months) {
                        MonthChooser(state, config, colors)
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            WeekdayHeader(config, colors)
                            AnimatedContent(
                                targetState = state.displayedYear * 12 + (state.displayedMonth - 1),
                                transitionSpec = {
                                    // RTL: later months live on the left, so "forward" slides in from the left.
                                    val sign = if (targetState > initialState) { if (config.isRightToLeft) -1 else 1 } else { if (config.isRightToLeft) 1 else -1 }
                                    (slideInHorizontally(tween(280)) { it * sign } + fadeIn(tween(220))) togetherWith
                                            (slideOutHorizontally(tween(280)) { -it * sign } + fadeOut(tween(140))) using
                                            SizeTransform(clip = false)
                                },
                                label = "month",
                            ) { key ->
                                MonthGridView(
                                    year = Math.floorDiv(key, 12),
                                    month = Math.floorMod(key, 12) + 1,
                                    state = state,
                                    config = config,
                                    colors = colors,
                                    marksOf = marksOf,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
