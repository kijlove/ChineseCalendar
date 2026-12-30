package com.kijlee.chinesecalendar.calendar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalendarEventsTest {

    @Test
    fun festivals2026MatchMockupDates() {
        val festivals = CalendarEvents.festivals(2026, 2026)
        val byName = festivals.associateBy { it.name }

        assertEquals(CivilDate(2026, 3, 3), byName.getValue("元宵").solar)
        assertEquals("正月十五", byName.getValue("元宵").lunarLabel)
        assertEquals("元宵节", byName.getValue("元宵").displayName)

        assertEquals(CivilDate(2026, 4, 5), byName.getValue("清明").solar)
        assertEquals("二月十八", byName.getValue("清明").lunarLabel)
        assertEquals("清明节", byName.getValue("清明").displayName)
        assertEquals("2026年4月5日 星期${CivilDate(2026, 4, 5).weekdayLabel()}", byName.getValue("清明").solarLabel)

        assertEquals(CivilDate(2026, 6, 19), byName.getValue("端午").solar)
        assertEquals("五月初五", byName.getValue("端午").lunarLabel)
        assertEquals("端午节", byName.getValue("端午").displayName)
        assertEquals("2026年6月19日 星期${CivilDate(2026, 6, 19).weekdayLabel()}", byName.getValue("端午").solarLabel)

        val qixiSolar = LunarCalendar.lunarToSolar(LunarDate(2026, 7, 7))
        assertEquals(qixiSolar, byName.getValue("七夕").solar)
        assertEquals("七月初七", byName.getValue("七夕").lunarLabel)
        assertEquals("七夕节", byName.getValue("七夕").displayName)
    }

    @Test
    fun solarTerms2026MatchMockupDates() {
        val terms = CalendarEvents.solarTerms(2026, 2026).associateBy { it.name }

        assertEquals(CivilDate(2026, 2, 4), terms.getValue("立春").solar)
        assertEquals("腊月十七", terms.getValue("立春").lunarLabel)
        assertEquals("2026年2月4日 星期${CivilDate(2026, 2, 4).weekdayLabel()}", terms.getValue("立春").solarLabel)

        assertEquals(CivilDate(2026, 3, 20), terms.getValue("春分").solar)
        assertEquals(
            LunarCalendar.solarToLunar(CivilDate(2026, 3, 20)).let { "${it.monthName}${it.dayName}" },
            terms.getValue("春分").lunarLabel,
        )

        assertEquals(CivilDate(2026, 4, 5), terms.getValue("清明").solar)
        assertEquals("二月十八", terms.getValue("清明").lunarLabel)
        assertEquals("清明", terms.getValue("清明").displayName)
        assertEquals("2026年4月5日 星期${CivilDate(2026, 4, 5).weekdayLabel()}", terms.getValue("清明").solarLabel)

        assertEquals(CivilDate(2026, 6, 5), terms.getValue("芒种").solar)
        assertEquals(
            LunarCalendar.solarToLunar(CivilDate(2026, 6, 5)).let { "${it.monthName}${it.dayName}" },
            terms.getValue("芒种").lunarLabel,
        )
        assertEquals(24, CalendarEvents.solarTerms(2026, 2026).size)
    }

    @Test
    fun yearDividerUsesLunarAndGregorianYear() {
        assertEquals("丙午年 · 2026年", CalendarEvents.yearSection(2026).dividerText)
    }

    @Test
    fun listsStaySortedAndCrossYears() {
        val festivals = CalendarEvents.festivals(2025, 2027)
        assertTrue(festivals.zipWithNext().all { (a, b) -> a.solar <= b.solar })
        assertTrue(festivals.any { it.solar.year == 2025 })
        assertTrue(festivals.any { it.solar.year == 2027 })

        val terms = CalendarEvents.solarTerms(2025, 2027)
        assertEquals(72, terms.size)
        assertTrue(terms.zipWithNext().all { (a, b) -> a.solar <= b.solar })
    }
}
