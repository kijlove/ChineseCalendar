package com.kijlee.chinesecalendar

import com.kijlee.chinesecalendar.calendar.CivilDate
import java.time.LocalDate

actual fun todayCivilDate(): CivilDate {
    val today = LocalDate.now()
    return CivilDate(today.year, today.monthValue, today.dayOfMonth)
}
