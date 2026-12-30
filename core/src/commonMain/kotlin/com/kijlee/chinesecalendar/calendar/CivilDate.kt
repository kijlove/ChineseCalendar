package com.kijlee.chinesecalendar.calendar

data class CivilDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<CivilDate> {
    init {
        require(month in 1..12) { "month must be 1..12, was $month" }
        require(day in 1..31) { "day must be 1..31, was $day" }
    }

    override fun compareTo(other: CivilDate): Int =
        compareValuesBy(this, other, CivilDate::year, CivilDate::month, CivilDate::day)

    fun plusDays(days: Int): CivilDate = fromEpochDays(toEpochDays() + days)

    fun toEpochDays(): Int = daysFromCivil(year, month, day)

    /** Monday = 0 ... Sunday = 6 */
    fun mondayFirstWeekday(): Int {
        val value = (toEpochDays() + 3) % 7
        return if (value < 0) value + 7 else value
    }

    fun weekdayLabel(): String = WEEKDAY_LABELS[mondayFirstWeekday()]

    companion object {
        val WEEKDAY_LABELS = listOf("一", "二", "三", "四", "五", "六", "日")

        fun fromEpochDays(epochDays: Int): CivilDate = civilFromDays(epochDays)
    }
}

/** Howard Hinnant civil calendar, epoch 1970-01-01. */
internal fun daysFromCivil(year: Int, month: Int, day: Int): Int {
    var y = year
    y -= if (month <= 2) 1 else 0
    val era = (if (y >= 0) y else y - 399) / 400
    val yoe = y - era * 400
    val doy = (153 * (month + if (month > 2) -3 else 9) + 2) / 5 + day - 1
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146097 + doe - 719468
}

internal fun civilFromDays(epochDays: Int): CivilDate {
    val z = epochDays + 719468
    val era = (if (z >= 0) z else z - 146096) / 146097
    val doe = z - era * 146097
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    var y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + if (mp < 10) 3 else -9
    y += if (m <= 2) 1 else 0
    return CivilDate(y, m, d)
}
