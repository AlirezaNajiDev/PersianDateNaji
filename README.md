# PersianDateNaji

**A Persian (Jalali / Solar Hijri) calendar library for Android and Jetpack Compose.**

کتابخانه‌ای برای کار با تاریخ شمسی و نمایش تقویم فارسی در اندروید؛ شامل یک هسته مستقل Kotlin و Date Pickerهای آماده با Jetpack Compose و Material 3.

[English](#english) · [فارسی](#فارسی) · [GitHub](https://github.com/AlirezaNajiDev/PersianDateNaji)

---

# فارسی

## معرفی

`PersianDateNaji` یک کتابخانه برای کار با تقویم شمسی (جلالی) در پروژه‌های اندروید است.

این کتابخانه دو بخش اصلی دارد:

- **Core:** کار با تاریخ شمسی، تبدیل تاریخ میلادی و شمسی، محاسبات تقویمی، قالب‌بندی و تعطیلات؛ بدون وابستگی به Android یا `java.time`.
- **Compose:** نمایش تقویم شمسی با Jetpack Compose و Material 3؛ شامل انتخاب یک تاریخ یا یک بازه از تاریخ‌ها.

اگر فقط یک تقویم ساده برای انتخاب تاریخ می‌خواهید، می‌توانید مستقیماً از Dialog آماده استفاده کنید. اگر به کنترل بیشتری نیاز دارید، امکان استفاده از تقویم داخل صفحه، تنظیم محدودیت‌ها، شخصی‌سازی ظاهر و مدیریت State هم وجود دارد.

## تصاویر محیط کتابخانه

### حالت روشن
![PersianDateNaji Light Mode](screenshots/persian-light.png)

### انتخاب تاریخ
![Persian Date Picker](screenshots/persian-picker.png)

### انتخاب بازه تاریخ
![Persian Date Range Picker](screenshots/persian-range.png)

### حالت تاریک
![PersianDateNaji Dark Mode](screenshots/persian-dark.png)

## نصب

ابتدا JitPack را به مخزن‌های پروژه اضافه کنید.

در فایل `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

سپس در فایل `app/build.gradle.kts` وابستگی مورد نیاز را اضافه کنید.

**برای استفاده از تقویم و رابط کاربری Compose:**

```kotlin
dependencies {
    implementation(
        "com.github.AlirezaNajiDev.PersianDateNaji:persiandate-compose:VERSION"
    )
}
```

**برای استفاده فقط از امکانات تاریخ و تقویم، بدون رابط کاربری:**

```kotlin
dependencies {
    implementation(
        "com.github.AlirezaNajiDev.PersianDateNaji:persiandate-core:VERSION"
    )
}
```

به‌جای `VERSION` شماره نسخه منتشرشده در GitHub را قرار دهید؛ برای مثال، پس از انتشار نسخه موردنظر، از تگ همان نسخه استفاده کنید.

## شروع سریع: انتخاب یک تاریخ

اگر فقط می‌خواهید کاربر یک تاریخ شمسی انتخاب کند، نیازی به ساخت State یا مدیریت دستی تقویم ندارید.

```kotlin
@Composable
fun DateSelectionExample() {
    var showPicker by remember {
        mutableStateOf(false)
    }

    var selectedDate by remember {
        mutableStateOf<JalaliDate?>(null)
    }

    Column {
        Button(
            onClick = { showPicker = true }
        ) {
            Text("انتخاب تاریخ")
        }

        Text(
            text = selectedDate?.format(
                "yyyy/MM/dd",
                persianDigits = true
            ) ?: "تاریخی انتخاب نشده است"
        )
    }

    if (showPicker) {
        PersianDatePickerDialog(
            onDismissRequest = {
                showPicker = false
            },
            onConfirm = { date ->
                selectedDate = date
                showPicker = false
            }
        )
    }
}
```

در این روش:

- با کلیک روی دکمه، تقویم باز می‌شود.
- کاربر تاریخ موردنظر را انتخاب می‌کند.
- با تأیید، تاریخ از طریق `onConfirm` دریافت می‌شود.
- با انصراف یا بستن Dialog، انتخابی ثبت نمی‌شود.

برای استفاده از Dialog ساده، نیازی به ساخت `PersianDatePickerState` ندارید؛ State به‌صورت پیش‌فرض ساخته می‌شود.

## انتخاب بازه تاریخ

برای انتخاب یک بازه، از `PersianDateRangePickerDialog` استفاده کنید.

```kotlin
@Composable
fun DateRangeExample() {
    var showPicker by remember {
        mutableStateOf(false)
    }

    var selectedRange by remember {
        mutableStateOf<JalaliRange?>(null)
    }

    Column {
        Button(
            onClick = { showPicker = true }
        ) {
            Text("انتخاب بازه")
        }

        Text(
            text = selectedRange?.format(
                persianDigits = true
            ) ?: "بازه‌ای انتخاب نشده است"
        )
    }

    if (showPicker) {
        PersianDateRangePickerDialog(
            onDismissRequest = {
                showPicker = false
            },
            onConfirm = { range ->
                selectedRange = range
                showPicker = false
            },
            state = rememberPersianDateRangePickerState(
                maxRangeDays = 30
            )
        )
    }
}
```

`JalaliRange` شامل تاریخ شروع و پایان است و تعداد روزها را با احتساب هر دو روز ابتدا و انتها محاسبه می‌کند.

برای مثال، بازه‌ای که تاریخ شروع و پایان آن یکسان باشد، یک روز محسوب می‌شود.

## استفاده از تقویم داخل صفحه (Inline)

اگر نمی‌خواهید تقویم داخل Dialog نمایش داده شود، می‌توانید آن را مستقیماً در صفحه قرار دهید.

```kotlin
@Composable
fun InlineCalendarExample() {
    val state = rememberPersianDatePickerState()

    Column {
        PersianDatePicker(
            state = state
        )

        Text(
            text = state.selectedDate?.format(
                "yyyy/MM/dd",
                persianDigits = true
            ) ?: "تاریخی انتخاب نشده است"
        )
    }
}
```

در حالت Inline، مدیریت State در اختیار شماست و می‌توانید تاریخ انتخاب‌شده را در بخش‌های دیگر صفحه استفاده کنید.

---

## امکانات پیشرفته

### محدود کردن تاریخ‌های قابل انتخاب

با `minDate` و `maxDate` می‌توانید بازه مجاز انتخاب تاریخ را مشخص کنید.

```kotlin
val today = JalaliDate.today()

val state = rememberPersianDatePickerState(
    minDate = today,
    maxDate = today.plusMonths(3)
)
```

در این مثال، کاربر فقط می‌تواند از امروز تا سه ماه آینده تاریخ انتخاب کند.

هر دو محدودیت شامل خود تاریخ مرزی نیز هستند.

### غیرفعال کردن روزهای خاص

با `isDateEnabled` می‌توانید مشخص کنید کدام تاریخ‌ها قابل انتخاب باشند.

برای مثال، غیرفعال کردن جمعه‌ها:

```kotlin
val state = rememberPersianDatePickerState(
    isDateEnabled = { date ->
        date.dayOfWeek != PersianDayOfWeek.FRIDAY
    }
)
```

می‌توانید از این قابلیت برای غیرفعال کردن روزهای تعطیل، روزهای رزروشده یا تاریخ‌هایی که شرایط خاصی دارند استفاده کنید.

### محدود کردن انتخاب بازه

برای جلوگیری از انتخاب بازه‌های طولانی:

```kotlin
val state = rememberPersianDateRangePickerState(
    maxRangeDays = 30
)
```

`maxRangeDays` تعداد روزهای بازه را با احتساب روز شروع و پایان محدود می‌کند.

### پاک کردن یا تنظیم دستی بازه

در State مربوط به انتخاب بازه، امکانات زیر در دسترس است:

```kotlin
state.clear()

val success = state.setRange(
    JalaliRange.of(startDate, endDate)
)
```

متد `setRange` در صورت معتبر بودن بازه آن را تنظیم می‌کند و نتیجه موفقیت عملیات را برمی‌گرداند.

### شخصی‌سازی ظاهر و رفتار

با `PersianDatePickerConfig` می‌توانید رفتار و امکانات تقویم را تنظیم کنید.

```kotlin
val config = PersianDatePickerConfig(
    persianDigits = true,
    showHolidays = true,
    highlightFridays = true,
    showTodayButton = true,
    enableSwipe = true,
    showHeader = true,
    showGregorianHint = false,
    rightToLeft = true,
    showGregorianDays = false,
    markedDates = setOf(
        JalaliDate(1405, 1, 15),
        JalaliDate(1405, 1, 20)
    ),
    hapticFeedback = true,
    showRangePresets = true
)
```

این تنظیمات امکانات زیر را کنترل می‌کنند:

| گزینه | توضیح |
|---|---|
| `persianDigits` | نمایش ارقام فارسی به‌جای انگلیسی |
| `showHolidays` | رنگ‌آمیزی تعطیلات |
| `holidayProvider` | منبع تشخیص تعطیلات |
| `highlightFridays` | مشخص کردن جمعه‌ها |
| `showTodayButton` | نمایش دکمه رفتن به امروز |
| `enableSwipe` | تغییر ماه با حرکت انگشت |
| `showHeader` | نمایش سربرگ تقویم |
| `showGregorianHint` | نمایش معادل میلادی تاریخ انتخاب‌شده |
| `rightToLeft` | چیدمان راست‌به‌چپ |
| `showGregorianDays` | نمایش شماره روز میلادی زیر روز شمسی |
| `markedDates` | نمایش نشانگر روی تاریخ‌های مشخص |
| `hapticFeedback` | بازخورد لرزشی هنگام انتخاب روز |
| `showRangePresets` | نمایش انتخاب‌های سریع در تقویم بازه |

برای نمایش تقویم با این تنظیمات:

```kotlin
PersianDatePicker(
    state = state,
    config = config
)
```

### شخصی‌سازی متن‌ها

تمام متن‌های قابل مشاهده در تقویم از طریق `PersianDatePickerStrings` قابل تغییر هستند.

```kotlin
val strings = PersianDatePickerStrings(
    selectDate = "Select date",
    selectRange = "Select range",
    noSelection = "Choose a date",
    confirm = "Confirm",
    cancel = "Cancel",
    today = "Today",
    previousMonth = "Previous month",
    nextMonth = "Next month"
)
```

برای استفاده:

```kotlin
PersianDatePicker(
    state = state,
    strings = strings
)
```

فیلد `daysFormat` نیز قالب نمایش تعداد روزها را مشخص می‌کند. عبارت `%s` با تعداد روزها جایگزین می‌شود.

### شخصی‌سازی رنگ‌ها

رنگ‌ها از طریق `PersianDatePickerDefaults.colors` قابل تنظیم هستند.

```kotlin
val colors = PersianDatePickerDefaults.colors(
    selectedContainer = Color(0xFF00796B),
    selectedContent = Color.White,
    holiday = Color(0xFFD32F2F),
    todayOutline = Color(0xFF00796B)
)
```

سایر رنگ‌ها در صورت مشخص نشدن، از `MaterialTheme.colorScheme` گرفته می‌شوند؛ بنابراین با تم روشن، تاریک و رنگ‌های پویا سازگار هستند.

برای استفاده:

```kotlin
PersianDatePicker(
    state = state,
    colors = colors
)
```

### تعطیلات شمسی

کتابخانه دارای `IranSolarHolidays` است که تعطیلات ثابت تقویم شمسی را پوشش می‌دهد، از جمله:

- ۱ تا ۴ فروردین
- ۱۲ و ۱۳ فروردین
- ۱۴ و ۱۵ خرداد
- ۲۲ بهمن
- ۲۹ اسفند

تعطیلات مذهبی و قمری به دلیل تغییر سالانه و وابستگی به تقویم قمری، به‌صورت حدسی در کتابخانه قرار نگرفته‌اند.

برای اضافه کردن تعطیلات دلخواه می‌توانید از `CustomHolidays` استفاده کنید:

```kotlin
val customHolidays = CustomHolidays(
    JalaliDate(1405, 3, 6) to "تعطیلی دلخواه",
    JalaliDate(1405, 5, 10) to "مناسبت دیگر"
)
```

برای ترکیب تعطیلات پیش‌فرض و تعطیلات دلخواه:

```kotlin
val holidayProvider =
    IranSolarHolidays + customHolidays

val config = PersianDatePickerConfig(
    holidayProvider = holidayProvider
)
```

در صورت وجود چند منبع، اولین منبعی که برای یک تاریخ نام تعطیلی برگرداند، استفاده می‌شود.

### انتخاب‌های سریع بازه

در تقویم بازه، در صورت فعال بودن `showRangePresets` انتخاب‌های سریعی مانند موارد زیر نمایش داده می‌شوند:

- امروز
- ۷ روز اخیر
- ۳۰ روز اخیر
- این ماه
- ماه قبل

انتخاب‌هایی که با محدودیت تاریخ یا حداکثر طول بازه سازگار نباشند، نمایش داده نمی‌شوند.

---

## استفاده از Core بدون Compose

اگر فقط به محاسبات تاریخ شمسی نیاز دارید، می‌توانید ماژول `persiandate-core` را به‌تنهایی نصب کنید.

### ساخت تاریخ

```kotlin
val date = JalaliDate(1403, 5, 9)
```

### تبدیل تاریخ شمسی به میلادی

```kotlin
val gregorian = date.toGregorian()
```

### تبدیل تاریخ میلادی به شمسی

```kotlin
val jalali = JalaliDate.fromGregorian(
    2026, 12, 13
)
```

### قالب‌بندی تاریخ

```kotlin
val formatted = date.format(
    "EEEE d MMMM yyyy",
    persianDigits = true
)
```

### تبدیل ارقام فارسی و انگلیسی

```kotlin
val persian = PersianDigits.toPersian("1403/05/09")

val english = PersianDigits.toEnglish("۱۴۰۳/۰۵/۰۹")
```

### تبدیل رشته به تاریخ

```kotlin
val date = JalaliDate.parse("۱۴۰۳/۰۵/۰۹")

val nullableDate = JalaliDate.parseOrNull("1403/05/09")
```

`parseOrNull` در صورت نامعتبر بودن ورودی، مقدار `null` برمی‌گرداند.

### عملیات روی تاریخ

```kotlin
val tomorrow = date.plusDays(1)

val nextMonth = date.plusMonths(1)

val nextYear = date.plusYears(1)

val firstDay = date.startOfMonth()

val lastDay = date.endOfMonth()
```

در عملیات تغییر ماه و سال، اگر روز موردنظر در ماه یا سال مقصد وجود نداشته باشد، روز به آخرین روز معتبر آن ماه محدود می‌شود.

### کار با بازه تاریخ

```kotlin
val range = JalaliRange.of(
    JalaliDate(1403, 5, 1),
    JalaliDate(1403, 5, 10)
)

println(range.lengthInDays)

range.days().forEach { day ->
    println(day)
}
```

### تقویم ماهانه

برای ساخت ساختار روزهای یک ماه:

```kotlin
val grid = JalaliMonthGrid(
    year = 1405,
    month = 1
)

val weeks = grid.weeks()
```

این ساختار از شنبه شروع می‌شود و خانه‌های خالی ابتدای ماه را با `null` مشخص می‌کند.

---

## ساختار پروژه

| ماژول | توضیح |
|---|---|
| `core` | منطق تاریخ شمسی، تبدیل‌ها، محاسبات، تعطیلات و تست‌ها |
| `compose` | رابط کاربری تقویم و Date Picker مبتنی بر Compose و Material 3 |
| `sample` | اپلیکیشن نمونه برای بررسی امکانات کتابخانه |

## نکات فنی

- هسته تاریخ به Android وابستگی ندارد.
- در محاسبات Core از `java.time` استفاده نشده است.
- رابط کاربری Compose به Material 3 وابسته است.
- حداقل نسخه Android در ماژول Compose برابر API 21 است.
- Stateهای Date Picker با `rememberSaveable` و Saver پشتیبانی می‌شوند.
- سال‌های پشتیبانی‌شده برای `JalaliDate` از ۱ تا ۳۰۰۰ هستند.

## ساخت و اجرای پروژه

برای اجرای تست‌های Core:

```bash
./gradlew :core:test
```

برای ساخت نسخه Release کتابخانه Compose:

```bash
./gradlew :compose:assembleRelease
```

برای ساخت اپلیکیشن نمونه:

```bash
./gradlew :sample:assembleDebug
```

## مجوز استفاده

این پروژه تحت مجوز MIT منتشر می‌شود. برای جزئیات بیشتر فایل `LICENSE` را ببینید.

---

# English

## Overview

`PersianDateNaji` is a Persian (Jalali / Solar Hijri) date and calendar library for Android.

It consists of two main modules:

- **Core:** A pure Kotlin date engine for Jalali date calculations, Gregorian conversion, formatting, parsing, month grids, and holidays.
- **Compose:** Ready-to-use single-date and date-range pickers built with Jetpack Compose and Material 3.

You can use a simple dialog without manually managing picker state, or use the inline picker when you need more control over selection, appearance, and behavior.


## Screenshots

### Light Mode
![PersianDateNaji Light Mode](screenshots/english-light.png)

### Single Date Picker
![Persian Date Picker](screenshots/english-picker.png)

### Date Range Picker
![Persian Date Range Picker](screenshots/english-range.png)

### Dark Mode
![PersianDateNaji Dark Mode](screenshots/english-dark.png)


## Installation

Add JitPack to your repositories in `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Add the required dependency to your app's `build.gradle.kts`.

**For the Compose calendar and date pickers:**

```kotlin
dependencies {
    implementation(
        "com.github.AlirezaNajiDev.PersianDateNaji:persiandate-compose:VERSION"
    )
}
```

**For the date engine only:**

```kotlin
dependencies {
    implementation(
        "com.github.AlirezaNajiDev.PersianDateNaji:persiandate-core:VERSION"
    )
}
```

Replace `VERSION` with a published GitHub release tag.

## Quick start: Single date picker

For a basic date selection flow, use `PersianDatePickerDialog`. You do not need to create a picker state manually.

```kotlin
@Composable
fun DateSelectionExample() {
    var showPicker by remember {
        mutableStateOf(false)
    }

    var selectedDate by remember {
        mutableStateOf<JalaliDate?>(null)
    }

    Column {
        Button(
            onClick = { showPicker = true }
        ) {
            Text("Select date")
        }

        Text(
            text = selectedDate?.format(
                "yyyy/MM/dd",
                persianDigits = false
            ) ?: "No date selected"
        )
    }

    if (showPicker) {
        PersianDatePickerDialog(
            onDismissRequest = {
                showPicker = false
            },
            onConfirm = { date ->
                selectedDate = date
                showPicker = false
            }
        )
    }
}
```

The selected `JalaliDate` is returned through `onConfirm`. Dismissing the dialog does not confirm a selection.

## Date range picker

Use `PersianDateRangePickerDialog` to select a start and end date.

```kotlin
@Composable
fun DateRangeExample() {
    var showPicker by remember {
        mutableStateOf(false)
    }

    var selectedRange by remember {
        mutableStateOf<JalaliRange?>(null)
    }

    Column {
        Button(
            onClick = { showPicker = true }
        ) {
            Text("Select date range")
        }

        Text(
            text = selectedRange?.format(
                persianDigits = false
            ) ?: "No range selected"
        )
    }

    if (showPicker) {
        PersianDateRangePickerDialog(
            onDismissRequest = {
                showPicker = false
            },
            onConfirm = { range ->
                selectedRange = range
                showPicker = false
            },
            state = rememberPersianDateRangePickerState(
                maxRangeDays = 30
            )
        )
    }
}
```

`JalaliRange` represents an inclusive date range. Its `lengthInDays` property counts both the start and end dates.

## Inline picker

Use `PersianDatePicker` directly inside your screen when a dialog is not suitable.

```kotlin
@Composable
fun InlineCalendarExample() {
    val state = rememberPersianDatePickerState()

    Column {
        PersianDatePicker(
            state = state
        )

        Text(
            text = state.selectedDate?.format(
                "yyyy/MM/dd",
                persianDigits = false
            ) ?: "No date selected"
        )
    }
}
```

Unlike the dialog, the inline picker requires you to provide and manage its state.

---

## Advanced usage

### Date constraints

Set inclusive minimum and maximum selectable dates:

```kotlin
val today = JalaliDate.today()

val state = rememberPersianDatePickerState(
    minDate = today,
    maxDate = today.plusMonths(3)
)
```

### Disable specific dates

Use `isDateEnabled` to control which dates can be selected.

For example, to disable Fridays:

```kotlin
val state = rememberPersianDatePickerState(
    isDateEnabled = { date ->
        date.dayOfWeek != PersianDayOfWeek.FRIDAY
    }
)
```

### Limit range length

```kotlin
val state = rememberPersianDateRangePickerState(
    maxRangeDays = 30
)
```

The maximum length includes both endpoints.

### Clear or set a range programmatically

```kotlin
state.clear()

val success = state.setRange(
    JalaliRange.of(startDate, endDate)
)
```

`setRange` returns `true` when the requested range is valid and accepted.

### Picker configuration

Use `PersianDatePickerConfig` to customize shared picker behavior.

```kotlin
val config = PersianDatePickerConfig(
    persianDigits = false,
    showHolidays = true,
    highlightFridays = true,
    showTodayButton = true,
    enableSwipe = true,
    showHeader = true,
    showGregorianHint = true,
    rightToLeft = false,
    showGregorianDays = false,
    markedDates = setOf(
        JalaliDate(1405, 1, 15)
    ),
    hapticFeedback = true,
    showRangePresets = true
)
```

Available options include:

| Option | Description |
|---|---|
| `persianDigits` | Use Persian digits instead of Latin digits |
| `showHolidays` | Highlight holidays |
| `holidayProvider` | Provide holiday information |
| `highlightFridays` | Highlight Fridays |
| `showTodayButton` | Show the Today shortcut |
| `enableSwipe` | Allow swiping between months |
| `showHeader` | Show the calendar header |
| `showGregorianHint` | Show the Gregorian equivalent in the header |
| `rightToLeft` | Use right-to-left layout |
| `showGregorianDays` | Display Gregorian day numbers under Jalali days |
| `markedDates` | Display markers on specified dates |
| `hapticFeedback` | Enable haptic feedback on day selection |
| `showRangePresets` | Show quick range selection options |

Pass the configuration to the picker:

```kotlin
PersianDatePicker(
    state = state,
    config = config
)
```

### Custom strings

All user-visible picker text can be customized through `PersianDatePickerStrings`.

```kotlin
val strings = PersianDatePickerStrings(
    selectDate = "Select date",
    selectRange = "Select range",
    noSelection = "Choose a date",
    rangeStart = "Start",
    rangeEnd = "End",
    confirm = "Confirm",
    cancel = "Cancel",
    today = "Today",
    previousMonth = "Previous month",
    nextMonth = "Next month",
    selectYear = "Select year"
)
```

The `daysFormat` option uses `%s` as the placeholder for the number of days.

### Custom colors

Picker colors are provided by `PersianDatePickerDefaults.colors`.

```kotlin
val colors = PersianDatePickerDefaults.colors(
    selectedContainer = Color(0xFF00796B),
    selectedContent = Color.White,
    holiday = Color(0xFFD32F2F),
    todayOutline = Color(0xFF00796B)
)
```

Unspecified colors are derived from the current `MaterialTheme.colorScheme`, supporting light and dark themes as well as dynamic colors.

### Holidays

`IranSolarHolidays` includes fixed Solar Hijri holidays such as:

- 1–4 Farvardin
- 12 and 13 Farvardin
- 14 and 15 Khordad
- 22 Bahman
- 29 Esfand

Lunar and religious holidays are intentionally not guessed because their dates vary with the lunar calendar and local calendar announcements.

Add custom holidays with `CustomHolidays`:

```kotlin
val customHolidays = CustomHolidays(
    JalaliDate(1405, 3, 6) to "Custom holiday",
    JalaliDate(1405, 5, 10) to "Another event"
)
```

Combine custom dates with the built-in provider:

```kotlin
val holidayProvider =
    IranSolarHolidays + customHolidays

val config = PersianDatePickerConfig(
    holidayProvider = holidayProvider
)
```

When providers are combined, the first non-null holiday name is used.

### Range presets

The range picker can show quick selection options when `showRangePresets` is enabled:

- Today
- Last 7 days
- Last 30 days
- This month
- Last month

Presets that do not satisfy the configured date constraints or maximum range length are hidden.

---

## Core module without Compose

If you only need Jalali date calculations, use `persiandate-core` without the Compose UI module.

### Create a date

```kotlin
val date = JalaliDate(1403, 5, 9)
```

### Convert Jalali to Gregorian

```kotlin
val gregorian = date.toGregorian()
```

### Convert Gregorian to Jalali

```kotlin
val jalali = JalaliDate.fromGregorian(
    2026, 12, 13
)
```

### Format a date

```kotlin
val formatted = date.format(
    "EEEE d MMMM yyyy",
    persianDigits = false
)
```

### Parse a date

```kotlin
val date = JalaliDate.parse("1403/05/09")

val nullableDate = JalaliDate.parseOrNull("1403/05/09")
```

Parsing accepts Persian and Arabic-Indic digits as well as supported date separators.

### Date arithmetic

```kotlin
val tomorrow = date.plusDays(1)

val nextMonth = date.plusMonths(1)

val nextYear = date.plusYears(1)

val firstDay = date.startOfMonth()

val lastDay = date.endOfMonth()
```

Month and year arithmetic clamps the day to the last valid day when necessary.

### Date ranges

```kotlin
val range = JalaliRange.of(
    JalaliDate(1403, 5, 1),
    JalaliDate(1403, 5, 10)
)

println(range.lengthInDays)

range.days().forEach { day ->
    println(day)
}
```

### Month grid

```kotlin
val grid = JalaliMonthGrid(
    year = 1405,
    month = 1
)

val weeks = grid.weeks()
```

The month grid starts on Saturday and uses `null` for leading blank cells.

---

## Project modules

| Module | Description |
|---|---|
| `core` | Pure Kotlin date logic, conversions, calculations, holidays, and tests |
| `compose` | Jetpack Compose and Material 3 calendar UI |
| `sample` | Sample Android application |

## Technical notes

- The Core module has no Android dependency.
- Core date calculations do not use `java.time`.
- The Compose module uses Material 3.
- The minimum Android version for the Compose module is API 21.
- Picker states use `rememberSaveable` and custom Savers.
- Supported `JalaliDate` years range from 1 to 3000.

## Build

Run Core unit tests:

```bash
./gradlew :core:test
```

Build the Compose release library:

```bash
./gradlew :compose:assembleRelease
```

Build the sample application:

```bash
./gradlew :sample:assembleDebug
```

## License

This project is distributed under the MIT License. See the `LICENSE` file for details.
