package com.javiimiralles.openmoney.domain

fun getGreeting(hour: Int): String = when (hour) {
    in 6..11 -> "Buenos días"
    in 12..20 -> "Buenas tardes"
    else -> "Buenas noches"
}
