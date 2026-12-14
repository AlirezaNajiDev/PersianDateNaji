# PersianDateNaji

کتابخانه‌ی تقویم و تاریخ شمسی (جلالی) برای Jetpack Compose

A Persian (Jalali / Solar Hijri) calendar toolkit for Android, featuring a pure Kotlin date core and beautiful Jetpack Compose date pickers.

[![JitPack](https://jitpack.io/v/AlirezaNajiDev/PersianDateNaji.svg)](https://jitpack.io/#AlirezaNajiDev/PersianDateNaji)
![License](https://img.shields.io/badge/License-MIT-blue.svg)

## Features

### Core
- Pure Kotlin with no Android dependency and no `java.time`.
- `JalaliDate` and `JalaliRange`.
- Gregorian ↔ Jalali date conversion.
- Leap year and day-of-week calculations.
- Date arithmetic: `plusDays`, `plusMonths`, `plusYears`.
- Pattern-based formatting and parsing (Persian digits supported).
- Month grid generation and fixed Solar Hijri holidays.
- Extensive validation against other calendar implementations.

### Compose
- Material 3 single-date and date-range pickers.
- Inline and dialog presentation.
- Animated month transitions and swipe navigation.
- Month and year selectors.
- Quick-select options for today, last 7/30 days, and this/last month.
- Dual calendar with Gregorian day hints.
- Event indicators using `markedDates`.
- Holiday names and Friday/holiday coloring.
- Persian digits and complete RTL support.
- Haptic feedback and accessibility labels.
- `minDate`, `maxDate`, and custom disabled-date support.
- Customizable colors, strings, and configuration.
- State preservation across rotation.

## Installation

Add JitPack to your repositories.

**settings.gradle.kts**
```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Add the Compose library to your app dependencies.

**app/build.gradle.kts**
```kotlin
dependencies {
    implementation("com.github.AlirezaNajiDev.PersianDateNaji:persiandate-compose:1.0.0")
}
```

For pure Kotlin date logic without Compose UI:

```kotlin
dependencies {
    implementation("com.github.AlirezaNajiDev.PersianDateNaji:persiandate-core:1.0.0")
}
```

## Usage

### Single Date Picker

```kotlin
var show by remember { mutableStateOf(false) }

if (show) {
    PersianDatePickerDialog(
        onDismissRequest = { show = false },
        onConfirm = { date: JalaliDate ->
            println(date.format("EEEE d MMMM yyyy", persianDigits = true))
            show = false
        },
    )
}
```

### Date Range Picker

```kotlin
PersianDateRangePickerDialog(
    onDismissRequest = { show = false },
    onConfirm = { range: JalaliRange ->
        println("${range.start} → ${range.end} (${range.lengthInDays} days)")
        show = false
    },
    state = rememberPersianDateRangePickerState(maxRangeDays = 30),
)
```

### Limits and Disabled Dates

```kotlin
val today = JalaliDate.today()

val state = rememberPersianDatePickerState(
    minDate = today,
    maxDate = today.plusMonths(3),
    isDateEnabled = { !it.dayOfWeek.isWeekend },
)
```

### Inline Picker

```kotlin
PersianDatePicker(
    state = rememberPersianDatePickerState()
)
```

### Configuration, Strings, and Colors

```kotlin
PersianDatePickerDialog(
    /* ... */
    config = PersianDatePickerConfig(
        persianDigits = false,
        showGregorianHint = true
    ),
    strings = PersianDatePickerStrings(
        confirm = "OK",
        cancel = "Cancel"
    ),
    colors = PersianDatePickerDefaults.colors(
        selectedContainer = Color(0xFF00796B)
    ),
)
```

### Holidays

`IranSolarHolidays` provides fixed Solar Hijri holidays, including Nowruz, 12 and 13 Farvardin, 14 and 15 Khordad, 22 Bahman, and 29 Esfand.

Religious holidays depend on the lunar calendar and moon sighting, so they are intentionally not guessed. You can add them using `CustomHolidays`:

```kotlin
val thisYear = CustomHolidays(
    JalaliDate(1405, 3, 6) to "نام تعطیلی",
)

PersianDatePickerConfig(
    holidayProvider = IranSolarHolidays + thisYear
)
```

### Core Only

```kotlin
val date = JalaliDate(1403, 5, 9)

date.toGregorian() // 2024-07-30

date.format(
    "EEEE d MMMM yyyy",
    persianDigits = true
)

JalaliDate.parse("۱۴۰۳/۰۵/۰۹")

JalaliDate.fromGregorian(2026, 12, 13)

JalaliRange.of(a, b).days().forEach {
    // ...
}
```

## Project Structure

| Module | Description |
|---|---|
| `core` | Pure Kotlin date logic and unit tests |
| `compose` | Jetpack Compose UI components |
| `sample` | Demo Android application |

## Build

Run the following commands from the project root:

```bash
./gradlew :core:test
./gradlew :compose:assembleRelease
./gradlew :sample:assembleDebug
```

On Windows:

```bat
gradlew.bat :core:test
gradlew.bat :compose:assembleRelease
gradlew.bat :sample:assembleDebug
```

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

## Author

**Alireza NajiDev**

GitHub: https://github.com/AlirezaNajiDev