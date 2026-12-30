package com.kijlee.chinesecalendar

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
