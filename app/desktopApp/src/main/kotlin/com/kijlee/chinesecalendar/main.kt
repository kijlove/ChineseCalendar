package com.kijlee.chinesecalendar

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "农历万年历",
    ) {
        App()
    }
}
