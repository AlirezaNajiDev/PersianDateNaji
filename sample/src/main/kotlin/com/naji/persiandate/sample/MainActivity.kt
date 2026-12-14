package com.naji.persiandate.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import com.naji.persiandate.compose.PersianDatePicker
import com.naji.persiandate.compose.PersianDatePickerConfig
import com.naji.persiandate.compose.PersianDatePickerDialog
import com.naji.persiandate.compose.PersianDateRangePickerDialog
import com.naji.persiandate.compose.rememberPersianDatePickerState
import com.naji.persiandate.compose.rememberPersianDateRangePickerState
import com.naji.persiandate.core.JalaliDate
import com.naji.persiandate.core.JalaliDateLanguage
import com.naji.persiandate.core.JalaliRange
import com.naji.persiandate.core.toLocalizedDigits

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SampleApp() }
    }
}

@Composable
private fun SampleApp() {
    var dark by remember { mutableStateOf(false) }
    val systemDark = isSystemInDarkTheme()
    val useDark = dark || systemDark
    val scheme = if (useDark) {
        darkColorScheme()
    } else {
        lightColorScheme()
    }
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(Modifier.fillMaxSize()) {
                Demo(dark = dark, onDarkChange = { dark = it })
            }
        }
    }
}

@Composable
private fun Demo(dark: Boolean, onDarkChange: (Boolean) -> Unit) {
    var showSingle by remember { mutableStateOf(false) }
    var showRange by rememberSaveable { mutableStateOf(false) }
    var showBounded by remember { mutableStateOf(false) }
    var persianDigits by remember { mutableStateOf(true) }
    var english by remember { mutableStateOf(false) }
    var dualCalendar by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf<JalaliDate?>(null) }
    var range by remember { mutableStateOf<JalaliRange?>(null) }
    val rangeState = rememberPersianDateRangePickerState(
        initialStartDate = range?.start,
        initialEndDate = range?.end,
    )

    val today = remember { JalaliDate.today() }
    val config = PersianDatePickerConfig(
        language = if (english) JalaliDateLanguage.English else JalaliDateLanguage.Persian,
        persianDigits = persianDigits,
        showGregorianHint = true,
        showGregorianDays = dualCalendar,
        markedDates = setOf(today, today.plusDays(3), today.plusDays(8)),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("PersianDateNaji", style = MaterialTheme.typography.headlineMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("حالت تاریک", Modifier.weight(1f))
            Switch(checked = dark, onCheckedChange = onDarkChange)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("زبان انگلیسی", Modifier.weight(1f))
            Switch(checked = english, onCheckedChange = { english = it })
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("ارقام فارسی", Modifier.weight(1f))
            Switch(checked = persianDigits, onCheckedChange = { persianDigits = it })
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("تقویم میلادی کنار روزها", Modifier.weight(1f))
            Switch(checked = dualCalendar, onCheckedChange = { dualCalendar = it })
        }

        Button(onClick = { showSingle = true }, Modifier.fillMaxWidth()) { Text("انتخاب تاریخ") }
        Button(onClick = { showRange = true }, Modifier.fillMaxWidth()) { Text("انتخاب بازه") }
        OutlinedButton(onClick = { showBounded = true }, Modifier.fillMaxWidth()) {
            Text("فقط ۳۰ روز آینده، بدون جمعه‌ها")
        }
        OutlinedButton(
            onClick = {
                rangeState.clear()
                range = null
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = range != null || rangeState.startDate != null,
        ) {
            Text("پاک کردن بازه")
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("تاریخ انتخاب‌شده: " + (picked?.format("EEEE d MMMM yyyy", persianDigits, config.language) ?: "—"))
                Text("میلادی: " + (picked?.toGregorian()?.toString() ?: "—"))
                Text("بازه: " + (rangeState.selectedRange?.format("d MMMM yyyy", persianDigits, language = config.language) ?: "—"))
                Text("تعداد روز: " + (rangeState.selectedRange?.lengthInDays?.toLocalizedDigits(persianDigits) ?: "—"))
            }
        }

        Text("نسخه‌ی inline (بدون دیالوگ)", style = MaterialTheme.typography.titleMedium)
        Card(Modifier.fillMaxWidth()) {
            PersianDatePicker(
                state = rememberPersianDatePickerState(initialSelectedDate = today),
                config = config,
            )
        }
    }

    if (showSingle) {
        PersianDatePickerDialog(
            onDismissRequest = { showSingle = false },
            onConfirm = {
                picked = it
                range = null
                showSingle = false
            },
            state = rememberPersianDatePickerState(initialSelectedDate = picked),
            config = config,
        )
    }
    if (showRange) {
        PersianDateRangePickerDialog(
            onDismissRequest = { showRange = false },
            onConfirm = {
                range = it
                picked = null
                showRange = false
            },
            state = rangeState,
            config = config,
        )
    }
    if (showBounded) {
        PersianDatePickerDialog(
            onDismissRequest = { showBounded = false },
            onConfirm = { picked = it; showBounded = false },
            state = rememberPersianDatePickerState(
                minDate = today,
                maxDate = today.plusDays(30),
                isDateEnabled = { !it.dayOfWeek.isWeekend },
            ),
            config = config,
        )
    }
}
