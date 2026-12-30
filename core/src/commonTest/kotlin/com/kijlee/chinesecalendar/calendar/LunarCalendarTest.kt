package com.kijlee.chinesecalendar.calendar

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LunarCalendarTest {

    @Test
    fun epochBaseIsLunarNewYear1900() {
        val lunar = LunarCalendar.solarToLunar(CivilDate(1900, 1, 31))
        assertEquals(LunarDate(1900, 1, 1), lunar)
        assertEquals(CivilDate(1900, 1, 31), LunarCalendar.lunarToSolar(lunar))
    }

    @Test
    fun knownSpringFestivals() {
        assertEquals(LunarDate(2024, 1, 1), LunarCalendar.solarToLunar(CivilDate(2024, 2, 10)))
        assertEquals(LunarDate(2025, 1, 1), LunarCalendar.solarToLunar(CivilDate(2025, 1, 29)))
        assertEquals(LunarDate(2026, 1, 1), LunarCalendar.solarToLunar(CivilDate(2026, 2, 17)))
        assertEquals(CivilDate(2026, 2, 17), LunarCalendar.lunarToSolar(LunarDate(2026, 1, 1)))
    }

    @Test
    fun leapMonth2023() {
        assertEquals(2, LunarCalendar.leapMonth(2023))
        val leapStart = LunarCalendar.solarToLunar(CivilDate(2023, 3, 22))
        assertEquals(2023, leapStart.year)
        assertEquals(2, leapStart.month)
        assertEquals(1, leapStart.day)
        assertTrue(leapStart.isLeapMonth)
    }

    @Test
    fun leapMonth2025() {
        assertEquals(6, LunarCalendar.leapMonth(2025))
        val leapStart = LunarCalendar.lunarToSolar(LunarDate(2025, 6, 1, isLeapMonth = true))
        val lunar = LunarCalendar.solarToLunar(leapStart)
        assertTrue(lunar.isLeapMonth)
        assertEquals(6, lunar.month)
        assertEquals(1, lunar.day)
    }

    @Test
    fun roundTripSolarDates() {
        val samples = listOf(
            CivilDate(1900, 1, 31),
            CivilDate(1999, 12, 31),
            CivilDate(2000, 1, 1),
            CivilDate(2023, 3, 22),
            CivilDate(2026, 12, 29),
            CivilDate(2099, 12, 31),
        )
        for (solar in samples) {
            val lunar = LunarCalendar.solarToLunar(solar)
            assertEquals(solar, LunarCalendar.lunarToSolar(lunar), "round trip failed for $solar -> $lunar")
        }
    }

    @Test
    fun ganZhiAndZodiac() {
        assertEquals("丙午", ganZhiOfYear(2026))
        assertEquals("马", zodiacOfYear(2026))
        assertEquals("甲辰", ganZhiOfYear(2024))
        assertEquals("乙巳", ganZhiOfYear(2025))
        assertEquals("丙午年", LunarDate(2026, 11, 21).yearTitle)
    }

    @Test
    fun lunarMonthGridAlignsToWeekday() {
        val month = LunarMonthId(2026, 1, false)
        val cells = LunarCalendar.monthCells(month)
        val first = cells.first { it != null }!!
        assertEquals("初一", first.lunar.dayName)
        assertEquals(first.solar.mondayFirstWeekday(), cells.indexOf(first))
        assertEquals(0, cells.size % 7)
        val days = cells.filterNotNull()
        assertEquals(LunarCalendar.monthDays(2026, 1), days.size)
        assertEquals("三十".takeIf { days.size == 30 } ?: "廿九", days.last().lunar.dayName)
    }

    @Test
    fun monthNavigationHandlesLeapMonths() {
        assertEquals(
            LunarMonthId(2023, 2, true),
            LunarCalendar.nextMonth(LunarMonthId(2023, 2, false)),
        )
        assertEquals(
            LunarMonthId(2023, 3, false),
            LunarCalendar.nextMonth(LunarMonthId(2023, 2, true)),
        )
        assertEquals(
            LunarMonthId(2023, 2, true),
            LunarCalendar.previousMonth(LunarMonthId(2023, 3, false)),
        )
        assertEquals(
            LunarMonthId(2022, 12, false),
            LunarCalendar.previousMonth(LunarMonthId(2023, 1, false)),
        )
    }

    @Test
    fun weekdayMondayFirst() {
        // 2026-12-29 is Tuesday
        assertEquals(1, CivilDate(2026, 12, 29).mondayFirstWeekday())
        assertEquals("二", CivilDate(2026, 12, 29).weekdayLabel())
        // 2026-02-17 Chinese New Year is Tuesday
        assertEquals(1, CivilDate(2026, 2, 17).mondayFirstWeekday())
    }

    @Test
    fun festivals() {
        val spring = LunarDate(2026, 1, 1)
        val solar = LunarCalendar.lunarToSolar(spring)
        assertEquals("春节", LunarCalendar.festivalOf(spring, solar, 30))
        assertEquals("元旦", LunarCalendar.festivalOf(LunarCalendar.solarToLunar(CivilDate(2026, 1, 1)), CivilDate(2026, 1, 1), 29))
        assertFalse(LunarCalendar.solarToLunar(CivilDate(2026, 12, 29)).isLeapMonth)
        val today = LunarCalendar.solarToLunar(CivilDate(2026, 12, 30))
        assertEquals(2026, today.year)
        assertEquals(11, today.month)
    }
}
