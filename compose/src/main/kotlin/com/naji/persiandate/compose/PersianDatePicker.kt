
package com.naji.persiandate.compose

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.naji.persiandate.core.JalaliDate
import com.naji.persiandate.core.JalaliRange
import com.naji.persiandate.core.toLocalizedDigits
import java.util.Locale


@Composable
private fun RtlScope(
    config: PersianDatePickerConfig,
    content: @Composable () -> Unit,
) {
    val direction = if (config.isRightToLeft) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        content = content,
    )
}

@Composable
private fun GradientHeader(
    label: String,
    colors: PersianDatePickerColors,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(colors.headerContainer, colors.headerAccent)
                )
            )
            .padding(horizontal = 24.dp, vertical = 18.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = colors.headerSecondaryContent,
        )
        content()
    }
}

@Composable
private fun HeadlineText(
    text: String,
    colors: PersianDatePickerColors,
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
                    fadeOut(tween(100))
        },
        label = "headline",
    ) { value ->
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = colors.headerContent,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
private fun HeaderCaption(
    text: String?,
    colors: PersianDatePickerColors,
) {
    if (text.isNullOrEmpty()) return

    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.headerSecondaryContent,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun DialogFooter(
    state: PersianCalendarState,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
    strings: PersianDatePickerStrings,
    confirmEnabled: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (config.showTodayButton) {
            TextButton(onClick = state::goToToday) {
                Text(strings.today)
            }
        }

        Spacer(Modifier.weight(1f))

        TextButton(onClick = onCancel) {
            Text(strings.cancel)
        }

        Button(
            onClick = onConfirm,
            enabled = confirmEnabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.selectedContainer,
                contentColor = colors.selectedContent,
            ),
        ) {
            Text(strings.confirm)
        }
    }
}

@Composable
private fun DialogSurface(
    onDismissRequest: () -> Unit,
    properties: DialogProperties,
    config: PersianDatePickerConfig,
    colors: PersianDatePickerColors,
    modifier: Modifier,
    content: @Composable () -> Unit,
    footer: @Composable () -> Unit,
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        RtlScope(config) {
            Surface(
                modifier = modifier
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 392.dp)
                    .fillMaxWidth()
                    .heightIn(max = screenHeight * 0.9f),
                shape = PersianDatePickerDefaults.DialogShape,
                color = colors.container,
                tonalElevation = 6.dp,
            ) {
                Column(
                    Modifier.clip(PersianDatePickerDefaults.DialogShape)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        content()
                    }

                    footer()
                }
            }
        }
    }
}

private val DefaultDialogProperties =
    DialogProperties(usePlatformDefaultWidth = false)



@Composable
fun PersianDatePicker(
    state: PersianDatePickerState,
    modifier: Modifier = Modifier,
    config: PersianDatePickerConfig = PersianDatePickerConfig(),
    strings: PersianDatePickerStrings = PersianDatePickerDefaults.strings(config.language),
    colors: PersianDatePickerColors = PersianDatePickerDefaults.colors(),
) {
    RtlScope(config) {
        Column(modifier) {
            if (config.showHeader) {
                val selected = state.selectedDate

                GradientHeader(strings.selectDate, colors) {
                    HeadlineText(
                        text = selected?.format(
                            "EEEE d MMMM",
                            config.usePersianDigits,
                            config.language,
                        ) ?: strings.noSelection,
                        colors = colors,
                    )

                    HeaderCaption(
                        text = selected?.let {
                            val parts = mutableListOf(
                                it.year.toLocalizedDigits(config.usePersianDigits)
                            )

                            if (config.showGregorianHint) {
                                parts += it.toGregorian().toString()
                            }

                            if (config.showHolidays) {
                                config.holidayProvider.holidayName(it)?.let { name ->
                                    parts += name
                                }
                            }

                            parts.joinToString("  •  ")
                        },
                        colors = colors,
                    )
                }
            }

            CalendarPanel(
                state = state,
                config = config,
                colors = colors,
                strings = strings,
                modifier = Modifier.padding(top = 4.dp),
                marksOf = { date ->
                    if (date == state.selectedDate) {
                        DayMarks(selected = true)
                    } else {
                        NoMarks
                    }
                },
            )
        }
    }
}


@Composable
fun PersianDatePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (JalaliDate) -> Unit,
    modifier: Modifier = Modifier,
    state: PersianDatePickerState = rememberPersianDatePickerState(),
    config: PersianDatePickerConfig = PersianDatePickerConfig(),
    strings: PersianDatePickerStrings = PersianDatePickerDefaults.strings(config.language),
    colors: PersianDatePickerColors = PersianDatePickerDefaults.colors(),
    properties: DialogProperties = DefaultDialogProperties,
) {
    DialogSurface(
        onDismissRequest = onDismissRequest,
        properties = properties,
        config = config,
        colors = colors,
        modifier = modifier,
        content = {
            PersianDatePicker(
                state = state,
                config = config,
                strings = strings,
                colors = colors,
            )
        },
        footer = {
            DialogFooter(
                state = state,
                config = config,
                colors = colors,
                strings = strings,
                confirmEnabled = state.selectedDate != null,
                onCancel = onDismissRequest,
                onConfirm = {
                    state.selectedDate?.let(onConfirm)
                },
            )
        },
    )
}


private fun rangeMarks(
    state: PersianDateRangePickerState,
    date: JalaliDate,
): DayMarks {
    val start = state.startDate ?: return NoMarks
    val end = state.endDate

    if (end == null) {
        return if (date == start) {
            DayMarks(selected = true)
        } else {
            NoMarks
        }
    }

    val isStart = date == start
    val isEnd = date == end
    val between = date > start && date < end

    return DayMarks(
        selected = isStart || isEnd,
        inBand = between,
        bandToLater = between || (isStart && end != start),
        bandToEarlier = between || (isEnd && end != start),
    )
}

@Composable
private fun RangePresets(
    state: PersianDateRangePickerState,
    colors: PersianDatePickerColors,
    strings: PersianDatePickerStrings,
) {
    val today = state.today

    val presets = remember(
        today,
        strings,
        state.minDate,
        state.maxDate,
        state.maxRangeDays,
    ) {
        val thisMonth = today.startOfMonth()
        val lastMonth = thisMonth.minusMonths(1)

        listOf(
            strings.presetToday to JalaliRange(today, today),
            strings.presetLast7Days to JalaliRange(
                today.minusDays(6),
                today,
            ),
            strings.presetLast30Days to JalaliRange(
                today.minusDays(29),
                today,
            ),
            strings.presetThisMonth to JalaliRange(
                thisMonth,
                today.endOfMonth(),
            ),
            strings.presetLastMonth to JalaliRange(
                lastMonth,
                lastMonth.endOfMonth(),
            ),
        ).filter {
            state.isRangeAllowed(it.second)
        }
    }

    if (presets.isEmpty()) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.forEach { (label, range) ->
            val active = state.selectedRange == range
            val shape = RoundedCornerShape(50)

            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) {
                    colors.selectedContent
                } else {
                    colors.title
                },
                modifier = Modifier
                    .clip(shape)
                    .then(
                        if (active) {
                            Modifier.background(colors.selectedContainer)
                        } else {
                            Modifier.border(
                                1.dp,
                                colors.weekdayLabel.copy(alpha = 0.4f),
                                shape,
                            )
                        }
                    )
                    .clickable(role = Role.Button) {
                        state.setRange(range)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}


@Composable
fun PersianDateRangePicker(
    state: PersianDateRangePickerState,
    modifier: Modifier = Modifier,
    config: PersianDatePickerConfig = PersianDatePickerConfig(),
    strings: PersianDatePickerStrings = PersianDatePickerDefaults.strings(config.language),
    colors: PersianDatePickerColors = PersianDatePickerDefaults.colors(),
) {
    RtlScope(config) {
        Column(modifier) {
            if (config.showHeader) {
                val start = state.startDate
                val end = state.endDate

                val startText = start?.format(
                    "d MMMM",
                    config.usePersianDigits,
                    config.language,
                ) ?: strings.rangeStart

                val endText = end?.format(
                    "d MMMM",
                    config.usePersianDigits,
                    config.language,
                ) ?: strings.rangeEnd

                GradientHeader(strings.selectRange, colors) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AnimatedContent(
                            targetState = startText,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(100))
                            },
                            label = "rangeStart",
                        ) {
                            Text(
                                it,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = colors.headerContent,
                            )
                        }

                        RangeArrow(colors.headerSecondaryContent)

                        AnimatedContent(
                            targetState = endText,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(100))
                            },
                            label = "rangeEnd",
                        ) {
                            Text(
                                it,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = colors.headerContent,
                            )
                        }
                    }

                    val range = state.selectedRange

                    HeaderCaption(
                        text = range?.let {
                            String.format(
                                Locale.ROOT,
                                strings.daysFormat,
                                it.lengthInDays.toLocalizedDigits(
                                    config.usePersianDigits
                                ),
                            )
                        },
                        colors = colors,
                    )
                }
            }

            if (config.showRangePresets) {
                RangePresets(state, colors, strings)
            }

            CalendarPanel(
                state = state,
                config = config,
                colors = colors,
                strings = strings,
                modifier = Modifier.padding(top = 4.dp),
                marksOf = { date ->
                    rangeMarks(state, date)
                },
            )
        }
    }
}


@Composable
fun PersianDateRangePickerDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (JalaliRange) -> Unit,
    modifier: Modifier = Modifier,
    state: PersianDateRangePickerState = rememberPersianDateRangePickerState(),
    config: PersianDatePickerConfig = PersianDatePickerConfig(),
    strings: PersianDatePickerStrings = PersianDatePickerDefaults.strings(config.language),
    colors: PersianDatePickerColors = PersianDatePickerDefaults.colors(),
    properties: DialogProperties = DefaultDialogProperties,
) {
    DialogSurface(
        onDismissRequest = onDismissRequest,
        properties = properties,
        config = config,
        colors = colors,
        modifier = modifier,
        content = {
            PersianDateRangePicker(
                state = state,
                config = config,
                strings = strings,
                colors = colors,
            )
        },
        footer = {
            DialogFooter(
                state = state,
                config = config,
                colors = colors,
                strings = strings,
                confirmEnabled = state.selectedRange != null,
                onCancel = onDismissRequest,
                onConfirm = {
                    state.selectedRange?.let(onConfirm)
                },
            )
        },
    )
}
