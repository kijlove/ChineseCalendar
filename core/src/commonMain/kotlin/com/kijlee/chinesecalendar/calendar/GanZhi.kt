package com.kijlee.chinesecalendar.calendar

data class GanZhiPillars(
    val year: String,
    val month: String,
    val day: String,
)

object GanZhi {
    private val JIE_TERMS = listOf(
        "立春" to 0,  // 寅
        "惊蛰" to 1,  // 卯
        "清明" to 2,  // 辰
        "立夏" to 3,  // 巳
        "芒种" to 4,  // 午
        "小暑" to 5,  // 未
        "立秋" to 6,  // 申
        "白露" to 7,  // 酉
        "寒露" to 8,  // 戌
        "立冬" to 9,  // 亥
        "大雪" to 10, // 子
        "小寒" to 11, // 丑
    )

    fun pillars(solar: CivilDate): GanZhiPillars = GanZhiPillars(
        year = yearPillar(solar),
        month = monthPillar(solar),
        day = dayPillar(solar),
    )

    fun yearPillar(solar: CivilDate): String {
        val year = ganzhiYearNumber(solar)
        return ganZhiOfYear(year) + "年"
    }

    fun monthPillar(solar: CivilDate): String {
        val year = ganzhiYearNumber(solar)
        val yearStem = (year - 4).mod(10)
        val monthIndex = solarMonthIndex(solar)
        val yinStem = when (yearStem) {
            0, 5 -> 2 // 甲己 -> 丙
            1, 6 -> 4 // 乙庚 -> 戊
            2, 7 -> 6 // 丙辛 -> 庚
            3, 8 -> 8 // 丁壬 -> 壬
            else -> 0 // 戊癸 -> 甲
        }
        val stem = HEAVENLY_STEMS[(yinStem + monthIndex).mod(10)]
        val branch = EARTHLY_BRANCHES[(monthIndex + 2).mod(12)]
        return stem + branch + "月"
    }

    fun dayPillar(solar: CivilDate): String {
        val index = (julianDay(solar) + 49).mod(60)
        return HEAVENLY_STEMS[index % 10] + EARTHLY_BRANCHES[index % 12] + "日"
    }

    private fun ganzhiYearNumber(solar: CivilDate): Int {
        val lichun = SolarTerms.dateOf(solar.year, "立春")
        return if (solar < lichun) solar.year - 1 else solar.year
    }

    /** 0 = 寅月 ... 11 = 丑月 */
    private fun solarMonthIndex(solar: CivilDate): Int {
        val points = buildList {
            add(SolarTerms.dateOf(solar.year - 1, "大雪") to 10)
            add(SolarTerms.dateOf(solar.year, "小寒") to 11)
            for ((name, index) in JIE_TERMS) {
                if (name == "小寒") continue
                add(SolarTerms.dateOf(solar.year, name) to index)
            }
            add(SolarTerms.dateOf(solar.year + 1, "小寒") to 11)
        }.sortedBy { it.first }

        var current = 10
        for ((date, index) in points) {
            if (solar >= date) current = index else break
        }
        return current
    }

    private fun julianDay(solar: CivilDate): Int {
        val a = (14 - solar.month) / 12
        val y = solar.year + 4800 - a
        val m = solar.month + 12 * a - 3
        return solar.day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }
}
