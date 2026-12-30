package com.kijlee.chinesecalendar.calendar

data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean = false,
) {
    init {
        require(year in LUNAR_MIN_YEAR..LUNAR_MAX_YEAR) { "lunar year out of range: $year" }
        require(month in 1..12) { "lunar month must be 1..12, was $month" }
        require(day in 1..30) { "lunar day must be 1..30, was $day" }
    }

    val monthName: String
        get() = (if (isLeapMonth) "闰" else "") + LUNAR_MONTH_NAMES[month - 1]

    val dayName: String
        get() = LUNAR_DAY_NAMES[day - 1]

    val ganZhiYear: String
        get() = ganZhiOfYear(year)

    val zodiac: String
        get() = zodiacOfYear(year)

    val yearTitle: String
        get() = "${ganZhiYear}年"

    fun displayText(): String = "${yearTitle}${monthName}${dayName}"
}

data class LunarMonthId(
    val year: Int,
    val month: Int,
    val isLeapMonth: Boolean = false,
) {
    val monthName: String
        get() = (if (isLeapMonth) "闰" else "") + LUNAR_MONTH_NAMES[month - 1]

    val yearTitle: String
        get() = "${ganZhiOfYear(year)}年"

    val zodiac: String
        get() = zodiacOfYear(year)
}

data class CalendarDayCell(
    val lunar: LunarDate,
    val solar: CivilDate,
    val festival: String?,
    val solarTerm: String?,
    val solarLabel: String,
) {
    val annotation: String?
        get() = festival ?: solarTerm
}

fun ganZhiOfYear(year: Int): String {
    val stem = HEAVENLY_STEMS[(year - 4).mod(10)]
    val branch = EARTHLY_BRANCHES[(year - 4).mod(12)]
    return stem + branch
}

fun zodiacOfYear(year: Int): String = ZODIAC_ANIMALS[(year - 4).mod(12)]
