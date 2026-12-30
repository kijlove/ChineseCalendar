package com.kijlee.chinesecalendar.calendar

import kotlin.test.Test
import kotlin.test.assertEquals

class GanZhiTest {

    @Test
    fun dragonBoatFestival2026Pillars() {
        val solar = CivilDate(2026, 6, 19)
        val pillars = GanZhi.pillars(solar)
        assertEquals("丙午年", pillars.year)
        assertEquals("甲午月", pillars.month)
        assertEquals("甲子日", pillars.day)
        assertEquals(4, solar.mondayFirstWeekday())
        assertEquals("五", solar.weekdayLabel())
    }

    @Test
    fun monthPillarChangesAtJieQi() {
        val beforeMangzhong = GanZhi.monthPillar(CivilDate(2026, 6, 4))
        val afterMangzhong = GanZhi.monthPillar(CivilDate(2026, 6, 5))
        assertEquals("癸巳月", beforeMangzhong)
        assertEquals("甲午月", afterMangzhong)
    }
}
