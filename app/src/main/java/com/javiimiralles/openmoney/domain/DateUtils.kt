package com.javiimiralles.openmoney.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val ISO_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

fun todayIso(): String = LocalDate.now().format(ISO_FORMATTER)

fun formatDateEs(iso: String): String {
    val parts = iso.split('-')
    if (parts.size != 3) return iso
    val year = parts[0]
    val month = parts[1].padStart(2, '0')
    val day = parts[2].padStart(2, '0')
    return "$day/$month/$year"
}

fun isoToUtcMillis(iso: String): Long {
    val date = LocalDate.parse(iso, ISO_FORMATTER)
    return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
}

fun utcMillisToIso(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().format(ISO_FORMATTER)

fun dayOfIso(iso: String): Int = iso.substring(8, 10).toInt()
