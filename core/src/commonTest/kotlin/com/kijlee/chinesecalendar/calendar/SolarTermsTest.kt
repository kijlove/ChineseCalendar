package com.kijlee.chinesecalendar.calendar

import kotlin.test.Test
import kotlin.test.assertEquals

class SolarTermsTest {

    @Test
    fun solarTerms2026MatchPublishedDates() {
        val expected = mapOf(
            "小寒" to CivilDate(2026, 1, 5),
            "大寒" to CivilDate(2026, 1, 20),
            "立春" to CivilDate(2026, 2, 4),
            "雨水" to CivilDate(2026, 2, 18),
            "惊蛰" to CivilDate(2026, 3, 5),
            "春分" to CivilDate(2026, 3, 20),
            "清明" to CivilDate(2026, 4, 5),
            "谷雨" to CivilDate(2026, 4, 20),
            "立夏" to CivilDate(2026, 5, 5),
            "小满" to CivilDate(2026, 5, 21),
            "芒种" to CivilDate(2026, 6, 5),
            "夏至" to CivilDate(2026, 6, 21),
            "小暑" to CivilDate(2026, 7, 7),
            "大暑" to CivilDate(2026, 7, 23),
            "立秋" to CivilDate(2026, 8, 7),
            "处暑" to CivilDate(2026, 8, 23),
            "白露" to CivilDate(2026, 9, 7),
            "秋分" to CivilDate(2026, 9, 23),
            "寒露" to CivilDate(2026, 10, 8),
            "霜降" to CivilDate(2026, 10, 23),
            "立冬" to CivilDate(2026, 11, 7),
            "小雪" to CivilDate(2026, 11, 22),
            "大雪" to CivilDate(2026, 12, 7),
            "冬至" to CivilDate(2026, 12, 22),
        )
        for ((name, date) in expected) {
            assertEquals(date, SolarTerms.dateOf(2026, name), name)
            assertEquals(name, SolarTerms.nameOn(date), name)
        }
    }

    @Test
    fun referenceMonthMay2026() {
        val month = LunarMonthId(2026, 5, false)
        assertEquals("小月", LunarCalendar.monthSizeLabel(month))
        assertEquals("公历 2026年6月15日 - 7月13日", LunarCalendar.gregorianRangeText(month))
        val cells = LunarCalendar.monthCells(month).filterNotNull()
        assertEquals("初一", cells.first().lunar.dayName)
        assertEquals("6/15", cells.first().solarLabel)
        assertEquals("端午", cells.first { it.lunar.day == 5 }.festival)
        assertEquals("夏至", cells.first { it.solar == CivilDate(2026, 6, 21) }.solarTerm)
        assertEquals("小暑", cells.first { it.solar == CivilDate(2026, 7, 7) }.solarTerm)
        assertEquals("廿九", cells.last().lunar.dayName)
        assertEquals("7/13", cells.last().solarLabel)
    }

    @Test
    fun referenceMonthJune2026() {
        val month = LunarMonthId(2026, 6, false)
        assertEquals("大月", LunarCalendar.monthSizeLabel(month))
        assertEquals("公历 2026年7月14日 - 8月12日", LunarCalendar.gregorianRangeText(month))
        val first = LunarCalendar.monthCells(month).first { it != null }!!
        assertEquals("初一", first.lunar.dayName)
        assertEquals("7/14", first.solarLabel)
        assertEquals(CivilDate(2026, 7, 14), first.solar)
        assertEquals(1, first.solar.mondayFirstWeekday())
    }
}
