package com.kijlee.chinesecalendar

import com.kijlee.chinesecalendar.calendar.CivilDate
import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
private fun wasmCurrentYear(): Int = js("new Date().getFullYear()")

@OptIn(ExperimentalWasmJsInterop::class)
private fun wasmCurrentMonth(): Int = js("new Date().getMonth() + 1")

@OptIn(ExperimentalWasmJsInterop::class)
private fun wasmCurrentDay(): Int = js("new Date().getDate()")

actual fun todayCivilDate(): CivilDate = CivilDate(
    year = wasmCurrentYear(),
    month = wasmCurrentMonth(),
    day = wasmCurrentDay(),
)
