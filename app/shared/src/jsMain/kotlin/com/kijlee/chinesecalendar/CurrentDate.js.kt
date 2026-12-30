package com.kijlee.chinesecalendar

import com.kijlee.chinesecalendar.calendar.CivilDate
import kotlin.js.Date

actual fun todayCivilDate(): CivilDate {
    val now = Date()
    return CivilDate(
        year = now.getFullYear(),
        month = now.getMonth() + 1,
        day = now.getDate(),
    )
}
