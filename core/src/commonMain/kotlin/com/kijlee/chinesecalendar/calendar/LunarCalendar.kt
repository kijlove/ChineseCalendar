package com.kijlee.chinesecalendar.calendar

object LunarCalendar {
    fun leapMonth(year: Int): Int {
        requireYear(year)
        return LUNAR_INFO[year - LUNAR_MIN_YEAR] and 0xf
    }

    fun leapDays(year: Int): Int {
        if (leapMonth(year) == 0) return 0
        return if (LUNAR_INFO[year - LUNAR_MIN_YEAR] and 0x10000 != 0) 30 else 29
    }

    fun monthDays(year: Int, month: Int, leap: Boolean = false): Int {
        requireYear(year)
        require(month in 1..12)
        if (leap) {
            require(leapMonth(year) == month) { "$year 年没有闰$month 月" }
            return leapDays(year)
        }
        return if (LUNAR_INFO[year - LUNAR_MIN_YEAR] and (0x10000 shr month) != 0) 30 else 29
    }

    fun yearDays(year: Int): Int {
        requireYear(year)
        var sum = 348
        var bit = 0x8000
        while (bit > 0x8) {
            if (LUNAR_INFO[year - LUNAR_MIN_YEAR] and bit != 0) sum += 1
            bit = bit shr 1
        }
        return sum + leapDays(year)
    }

    fun solarToLunar(solar: CivilDate): LunarDate {
        var offset = solar.toEpochDays() - LUNAR_BASE_DATE.toEpochDays()
        require(offset >= 0) { "仅支持 1900-01-31 及之后的日期" }

        var year = LUNAR_MIN_YEAR
        while (year < LUNAR_MAX_YEAR) {
            val days = yearDays(year)
            if (offset < days) break
            offset -= days
            year++
        }
        if (year == LUNAR_MAX_YEAR && offset >= yearDays(year)) {
            error("日期超出农历支持范围")
        }

        val leap = leapMonth(year)
        var isLeap = false
        var month = 1
        while (month <= 12) {
            val days = monthDays(year, month, leap = false)
            if (offset < days) {
                return LunarDate(year, month, offset + 1, isLeapMonth = false)
            }
            offset -= days

            if (leap == month) {
                val leapDayCount = leapDays(year)
                if (offset < leapDayCount) {
                    return LunarDate(year, month, offset + 1, isLeapMonth = true)
                }
                offset -= leapDayCount
            }
            month++
        }
        error("农历换算失败: $solar")
    }

    fun lunarToSolar(lunar: LunarDate): CivilDate {
        requireYear(lunar.year)
        val leap = leapMonth(lunar.year)
        require(!lunar.isLeapMonth || leap == lunar.month) {
            "${lunar.year} 年没有闰${lunar.month} 月"
        }
        val maxDay = monthDays(lunar.year, lunar.month, lunar.isLeapMonth)
        require(lunar.day in 1..maxDay) {
            "${lunar.displayText()} 不存在，该月共 $maxDay 天"
        }

        var offset = 0
        for (year in LUNAR_MIN_YEAR until lunar.year) {
            offset += yearDays(year)
        }

        for (month in 1 until lunar.month) {
            offset += monthDays(lunar.year, month, leap = false)
            if (leap == month) offset += leapDays(lunar.year)
        }
        if (lunar.isLeapMonth) {
            offset += monthDays(lunar.year, lunar.month, leap = false)
        }
        offset += lunar.day - 1
        return LUNAR_BASE_DATE.plusDays(offset)
    }

    fun nextMonth(id: LunarMonthId): LunarMonthId {
        val leap = leapMonth(id.year)
        return when {
            !id.isLeapMonth && leap == id.month -> id.copy(isLeapMonth = true)
            id.month == 12 -> LunarMonthId(id.year + 1, 1, false)
            else -> LunarMonthId(id.year, id.month + 1, false)
        }
    }

    fun previousMonth(id: LunarMonthId): LunarMonthId {
        val leap = leapMonth(id.year)
        return when {
            id.isLeapMonth -> id.copy(isLeapMonth = false)
            id.month == 1 -> {
                val prevYear = id.year - 1
                val prevLeap = leapMonth(prevYear)
                if (prevLeap == 12) LunarMonthId(prevYear, 12, true)
                else LunarMonthId(prevYear, 12, false)
            }
            leap == id.month - 1 -> LunarMonthId(id.year, id.month - 1, true)
            else -> LunarMonthId(id.year, id.month - 1, false)
        }
    }

    fun monthCells(id: LunarMonthId): List<CalendarDayCell?> {
        val dayCount = monthDays(id.year, id.month, id.isLeapMonth)
        val firstSolar = lunarToSolar(LunarDate(id.year, id.month, 1, id.isLeapMonth))
        val leading = firstSolar.mondayFirstWeekday()
        val cells = MutableList<CalendarDayCell?>(leading) { null }
        for (day in 1..dayCount) {
            val lunar = LunarDate(id.year, id.month, day, id.isLeapMonth)
            val solar = firstSolar.plusDays(day - 1)
            cells += CalendarDayCell(
                lunar = lunar,
                solar = solar,
                festival = festivalOf(lunar, solar, dayCount),
                solarTerm = SolarTerms.nameOn(solar),
                solarLabel = solarSecondaryLabel(solar),
            )
        }
        while (cells.size % 7 != 0) {
            cells += null
        }
        return cells
    }

    fun festivalOf(lunar: LunarDate, solar: CivilDate, monthDayCount: Int): String? {
        solarFestival(solar)?.let { return it }
        if (lunar.isLeapMonth) return null
        return when {
            lunar.month == 1 && lunar.day == 1 -> "春节"
            lunar.month == 1 && lunar.day == 15 -> "元宵"
            lunar.month == 2 && lunar.day == 2 -> "龙抬头"
            lunar.month == 5 && lunar.day == 5 -> "端午"
            lunar.month == 7 && lunar.day == 7 -> "七夕"
            lunar.month == 7 && lunar.day == 15 -> "中元"
            lunar.month == 8 && lunar.day == 15 -> "中秋"
            lunar.month == 9 && lunar.day == 9 -> "重阳"
            lunar.month == 12 && lunar.day == 8 -> "腊八"
            lunar.month == 12 && lunar.day == 23 -> "小年"
            lunar.month == 12 && lunar.day == monthDayCount -> "除夕"
            else -> null
        }
    }

    fun solarSecondaryLabel(solar: CivilDate): String = "${solar.month}/${solar.day}"

    fun monthSizeLabel(id: LunarMonthId): String =
        if (monthDays(id.year, id.month, id.isLeapMonth) == 30) "大月" else "小月"

    fun gregorianRangeText(id: LunarMonthId): String {
        val start = lunarToSolar(LunarDate(id.year, id.month, 1, id.isLeapMonth))
        val end = lunarToSolar(
            LunarDate(id.year, id.month, monthDays(id.year, id.month, id.isLeapMonth), id.isLeapMonth),
        )
        val endText = if (start.year == end.year) {
            "${end.month}月${end.day}日"
        } else {
            "${end.year}年${end.month}月${end.day}日"
        }
        return "公历 ${start.year}年${start.month}月${start.day}日 - $endText"
    }

    fun monthsOfYear(year: Int): List<LunarMonthId> {
        requireYear(year)
        val months = mutableListOf<LunarMonthId>()
        val leap = leapMonth(year)
        for (month in 1..12) {
            months += LunarMonthId(year, month, false)
            if (leap == month) months += LunarMonthId(year, month, true)
        }
        return months
    }

    fun allMonths(
        startYear: Int = LUNAR_MIN_YEAR,
        endYear: Int = LUNAR_MAX_YEAR,
    ): List<LunarMonthId> {
        val months = mutableListOf<LunarMonthId>()
        for (year in startYear..endYear) {
            months += monthsOfYear(year)
        }
        return months
    }

    private fun solarFestival(solar: CivilDate): String? = when (solar.month to solar.day) {
        1 to 1 -> "元旦"
        5 to 1 -> "劳动节"
        10 to 1 -> "国庆"
        else -> null
    }

    private fun requireYear(year: Int) {
        require(year in LUNAR_MIN_YEAR..LUNAR_MAX_YEAR) {
            "农历年份需在 $LUNAR_MIN_YEAR..$LUNAR_MAX_YEAR，当前为 $year"
        }
    }
}
