# 10. Time And Logical Date Practices

### 10.1 Adding TimeProvider

The starter ships no time code: an app with no timestamps, dates or schedules carries none. The first feature that needs the current time or date formatting adds `TimeProvider` to `shared/core-domain` (domain modules may depend only on core-domain, so it lives there, not in the feature). After that, every later feature reuses it.

**1. Dependency** (`shared/core-domain/build.gradle.kts`; the version is already in the catalog): `implementation(libs.kotlinx.datetime)`. Use `api(...)` instead if feature domains use `LocalDate` in their own signatures.

**2. Code** (`shared/core-domain/src/commonMain/kotlin/com/dream/template/shared/core/domain/TimeProvider.kt`): deterministic English formatting, no platform formatters.

```kotlin
package com.dream.template.shared.core.domain

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

interface TimeProvider {
    fun nowMillis(): Long

    fun timeZone(): TimeZone = TimeZone.currentSystemDefault()

    fun today(): LocalDate = localDateTime(nowMillis()).date

    fun currentYearMonth(): YearMonth = today().toYearMonth()

    fun formatDate(millis: Long, style: DateFormatStyle = DateFormatStyle.Medium): String =
        localDateTime(millis).date.toEnglishString(style)

    fun formatDateTime(millis: Long, style: DateTimeFormatStyle = DateTimeFormatStyle.Medium): String {
        val dateTime = localDateTime(millis)
        val time = "${dateTime.hour.twoDigits()}:${dateTime.minute.twoDigits()}"
        return when (style) {
            DateTimeFormatStyle.Short -> "${dateTime.date.toEnglishString(DateFormatStyle.Short)} $time"
            DateTimeFormatStyle.Medium -> "${dateTime.date.toEnglishString(DateFormatStyle.Medium)} $time"
        }
    }

    private fun localDateTime(millis: Long) = Instant
        .fromEpochMilliseconds(millis)
        .toLocalDateTime(timeZone())
}

object SystemTimeProvider : TimeProvider {
    override fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
}

data class YearMonth(val year: Int, val month: Int)

enum class DateFormatStyle {
    Short,
    Medium,
    Long,
}

enum class DateTimeFormatStyle {
    Short,
    Medium,
}

fun LocalDate.toYearMonth(): YearMonth = YearMonth(
    year = year,
    month = monthIndex,
)

private fun LocalDate.toEnglishString(style: DateFormatStyle): String = when (style) {
    DateFormatStyle.Short -> "$year-${monthIndex.twoDigits()}-${day.twoDigits()}"
    DateFormatStyle.Medium -> "${shortMonthNames[monthIndex - 1]} $day, $year"
    DateFormatStyle.Long -> "${longMonthNames[monthIndex - 1]} $day, $year"
}

private val LocalDate.monthIndex: Int
    get() = month.ordinal + 1

private fun Int.twoDigits(): String = toString().padStart(2, '0')

private val shortMonthNames = listOf(
    "Jan",
    "Feb",
    "Mar",
    "Apr",
    "May",
    "Jun",
    "Jul",
    "Aug",
    "Sep",
    "Oct",
    "Nov",
    "Dec",
)

private val longMonthNames = listOf(
    "January",
    "February",
    "March",
    "April",
    "May",
    "June",
    "July",
    "August",
    "September",
    "October",
    "November",
    "December",
)
```

**3. Wiring**: Android, add `single<TimeProvider> { SystemTimeProvider }` to a Koin module in `appModules` (the feature's data module, or a `coreModule` in `shared/umbrella-core` once two features share it); iOS, pass `SystemTimeProvider` into `ios<Name>Repository()` (Swift sees it as `SystemTimeProvider.shared`). List it in the `shared/core-domain` README.

**4. Tests**: a fake in the feature's `commonTest`; move it to a `shared/core-testing` module (with `implementation(libs.kotlinx.datetime)`) when a second feature needs it. Add a `TimeProviderTest` in `shared/core-domain` covering `formatDate` and `formatDateTime` styles.

```kotlin
package <your feature test package>

import com.dream.template.shared.core.domain.TimeProvider
import kotlinx.datetime.TimeZone

class FakeTimeProvider(private var current: Long = 0L, private val zone: TimeZone = TimeZone.UTC) : TimeProvider {
    override fun nowMillis(): Long = current

    override fun timeZone(): TimeZone = zone

    fun setNowMillis(millis: Long) {
        current = millis
    }

    fun advanceBy(deltaMillis: Long) {
        current += deltaMillis
    }
}
```

### 10.2 Rules once it exists

- `SystemTimeProvider` is the only caller of `Clock.System.now()`; any other call (feature code, repositories, ViewModels, utils, companion objects, default parameter values, top-level initializers) is a defect
- inject `TimeProvider` through constructors for record timestamps, logical month/year filters, date comparisons and displayed dates
- name time fields by meaning and unit: `createdAtMillis`, `dueAtMillis`; never `date` or `dateMillis`
- no feature-local date formatting in common code; use `formatDate(...)` / `formatDateTime(...)` (English-only); no `java.time.format`, `java.text.*`, `java.util.*` or platform formatters in common `src`
- tests use the fake, never the real clock

### 10.3 Logical date is different from calendar date

The app supports the idea that the user's logical day may not reset at midnight.

Reusable principle:

- business time should be modeled explicitly when product rules depend on a special day boundary

### 10.4 Verification rule

Before signing off a feature that involves time-sensitive behavior:
1. Grep the feature module for `Clock.System.now()`.
2. If any occurrence exists outside the `TimeProvider` implementation, flag it as a defect.
3. Verify the feature's DI module provides `TimeProvider` to the relevant constructor.
4. Verify shared UI date text uses `formatDate(...)` or `formatDateTime(...)` instead of ad hoc formatting.
