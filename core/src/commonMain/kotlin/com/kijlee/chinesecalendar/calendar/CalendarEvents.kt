package com.kijlee.chinesecalendar.calendar

data class CalendarEvent(
    val name: String,
    val displayName: String,
    val solar: CivilDate,
    val lunar: LunarDate,
) {
    val lunarLabel: String
        get() = "${lunar.monthName}${lunar.dayName}"

    val solarLabel: String
        get() = "${solar.year}年${solar.month}月${solar.day}日 星期${solar.weekdayLabel()}"

    val gregorianYear: Int
        get() = solar.year
}

data class YearSection(
    val gregorianYear: Int,
    val lunarYearTitle: String,
) {
    val dividerText: String
        get() = "$lunarYearTitle · ${gregorianYear}年"
}

object CalendarEvents {
    private val solarStart = CivilDate(1900, 1, 31)
    private val solarEnd = CivilDate(2100, 12, 31)

    fun festivals(
        startYear: Int = 1900,
        endYear: Int = 2100,
    ): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        for (year in startYear..endYear) {
            addSolarFestival(events, CivilDate(year, 1, 1), "元旦")
            addSolarFestival(events, CivilDate(year, 5, 1), "劳动节")
            addSolarFestival(events, CivilDate(year, 10, 1), "国庆")
            addSolarFestival(events, SolarTerms.dateOf(year, "清明"), "清明")
        }
        val lunarStart = startYear.coerceAtLeast(LUNAR_MIN_YEAR)
        val lunarEnd = endYear.coerceAtMost(LUNAR_MAX_YEAR)
        for (year in lunarStart..lunarEnd) {
            addLunarFestival(events, LunarDate(year, 1, 1), "春节")
            addLunarFestival(events, LunarDate(year, 1, 15), "元宵")
            addLunarFestival(events, LunarDate(year, 2, 2), "龙抬头")
            addLunarFestival(events, LunarDate(year, 5, 5), "端午")
            addLunarFestival(events, LunarDate(year, 7, 7), "七夕")
            addLunarFestival(events, LunarDate(year, 7, 15), "中元")
            addLunarFestival(events, LunarDate(year, 8, 15), "中秋")
            addLunarFestival(events, LunarDate(year, 9, 9), "重阳")
            addLunarFestival(events, LunarDate(year, 12, 8), "腊八")
            addLunarFestival(events, LunarDate(year, 12, 23), "小年")
            val lastDay = LunarCalendar.monthDays(year, 12)
            addLunarFestival(events, LunarDate(year, 12, lastDay), "除夕")
        }
        return events
            .filter { it.solar in startBound(startYear)..endBound(endYear) }
            .distinctBy { it.solar to it.name }
            .sortedBy { it.solar }
    }

    fun solarTerms(
        startYear: Int = 1900,
        endYear: Int = 2100,
    ): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()
        for (year in startYear..endYear) {
            for (name in SolarTerms.names) {
                val solar = SolarTerms.dateOf(year, name)
                if (solar < solarStart || solar > solarEnd) continue
                events += eventOf(name, solar, festivalStyle = false)
            }
        }
        return events.sortedBy { it.solar }
    }

    fun yearSection(gregorianYear: Int): YearSection =
        YearSection(
            gregorianYear = gregorianYear,
            lunarYearTitle = "${ganZhiOfYear(gregorianYear)}年",
        )

    fun displayName(name: String): String = when (name) {
        "元宵", "清明", "端午", "七夕", "中元", "中秋", "重阳" -> "${name}节"
        else -> name
    }

    private fun addSolarFestival(
        events: MutableList<CalendarEvent>,
        solar: CivilDate,
        name: String,
    ) {
        if (solar < solarStart || solar > solarEnd) return
        events += eventOf(name, solar, festivalStyle = true)
    }

    private fun addLunarFestival(
        events: MutableList<CalendarEvent>,
        lunar: LunarDate,
        name: String,
    ) {
        val maxDay = LunarCalendar.monthDays(lunar.year, lunar.month, lunar.isLeapMonth)
        if (lunar.day > maxDay) return
        val solar = LunarCalendar.lunarToSolar(lunar)
        if (solar < solarStart || solar > solarEnd) return
        events += CalendarEvent(
            name = name,
            displayName = displayName(name),
            solar = solar,
            lunar = lunar,
        )
    }

    private fun eventOf(name: String, solar: CivilDate, festivalStyle: Boolean): CalendarEvent =
        CalendarEvent(
            name = name,
            displayName = if (festivalStyle) displayName(name) else name,
            solar = solar,
            lunar = LunarCalendar.solarToLunar(solar),
        )

    private fun startBound(year: Int): CivilDate =
        if (year <= 1900) solarStart else CivilDate(year, 1, 1)

    private fun endBound(year: Int): CivilDate =
        if (year >= 2100) solarEnd else CivilDate(year, 12, 31)
}
