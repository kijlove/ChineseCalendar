package com.kijlee.chinesecalendar.calendar

import kotlin.math.floor

object SolarTerms {
    private val NAMES = listOf(
        "小寒", "大寒", "立春", "雨水", "惊蛰", "春分",
        "清明", "谷雨", "立夏", "小满", "芒种", "夏至",
        "小暑", "大暑", "立秋", "处暑", "白露", "秋分",
        "寒露", "霜降", "立冬", "小雪", "大雪", "冬至",
    )

    private val MONTHS = intArrayOf(
        1, 1, 2, 2, 3, 3,
        4, 4, 5, 5, 6, 6,
        7, 7, 8, 8, 9, 9,
        10, 10, 11, 11, 12, 12,
    )

    private val C20 = doubleArrayOf(
        6.11, 20.84, 4.6295, 19.4599, 6.3826, 21.4155,
        5.59, 20.888, 6.318, 21.86, 6.5, 22.20,
        7.928, 23.65, 8.35, 23.95, 8.44, 23.822,
        9.098, 24.218, 8.218, 23.08, 7.9, 22.60,
    )

    private val C21 = doubleArrayOf(
        5.4055, 20.12, 3.87, 18.73, 5.63, 20.646,
        4.81, 20.1, 5.52, 21.04, 5.678, 21.37,
        7.108, 22.83, 7.5, 23.13, 7.646, 23.042,
        8.318, 23.438, 7.438, 22.36, 7.18, 21.94,
    )

    val names: List<String>
        get() = NAMES

    fun nameOn(date: CivilDate): String? {
        if (date.year !in 1900..2100) return null
        for (index in NAMES.indices) {
            if (MONTHS[index] != date.month) continue
            if (dayOf(date.year, index) == date.day) return NAMES[index]
        }
        return null
    }

    fun dateOf(year: Int, name: String): CivilDate {
        val index = NAMES.indexOf(name)
        require(index >= 0) { "未知节气: $name" }
        return CivilDate(year, MONTHS[index], dayOf(year, index))
    }

    internal fun dayOf(year: Int, index: Int): Int {
        val y = year % 100
        val c = if (year < 2000) C20[index] else C21[index]
        val leap = if (index <= 3) (y - 1) / 4 else y / 4
        var day = floor(y * 0.2422 + c).toInt() - leap
        day += correction(year, index)
        return day
    }

    private fun correction(year: Int, index: Int): Int = when (NAMES[index]) {
        "雨水" -> if (year == 2026) -1 else 0
        "春分" -> if (year == 2084) 1 else 0
        "立夏" -> if (year == 1911) 1 else 0
        "小满" -> if (year == 2008) 1 else 0
        "芒种" -> if (year == 1902) 1 else 0
        "夏至" -> if (year == 1928) 1 else 0
        "小暑" -> if (year == 1925 || year == 2016) 1 else 0
        "大暑" -> if (year == 1922) 1 else 0
        "立秋" -> if (year == 2002) 1 else 0
        "白露" -> if (year == 1927) 1 else 0
        "秋分" -> if (year == 1942) 1 else 0
        "霜降" -> if (year == 2089) 1 else 0
        "立冬" -> if (year == 2089) 1 else 0
        "小雪" -> if (year == 1978) 1 else 0
        "大雪" -> if (year == 1954) 1 else 0
        "冬至" -> if (year == 1918 || year == 2021) -1 else 0
        "小寒" -> when (year) {
            1982 -> 1
            2019 -> -1
            else -> 0
        }
        "大寒" -> if (year == 2000 || year == 2082) 1 else 0
        else -> 0
    }
}
