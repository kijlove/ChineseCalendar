package com.kijlee.chinesecalendar

import com.kijlee.chinesecalendar.calendar.CivilDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate

actual fun todayCivilDate(): CivilDate {
    val calendar = NSCalendar.currentCalendar
    val now = NSDate()
    return CivilDate(
        year = calendar.component(NSCalendarUnitYear, fromDate = now).toInt(),
        month = calendar.component(NSCalendarUnitMonth, fromDate = now).toInt(),
        day = calendar.component(NSCalendarUnitDay, fromDate = now).toInt(),
    )
}
