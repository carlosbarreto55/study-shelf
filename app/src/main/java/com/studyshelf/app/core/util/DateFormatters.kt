package com.studyshelf.app.core.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBrLocale = Locale.forLanguageTag("pt-BR")

private val fullDateFormatter = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", ptBrLocale)
private val dayMonthFormatter = DateTimeFormatter.ofPattern("d 'de' MMMM", ptBrLocale)
private val shortDateFormatter = DateTimeFormatter.ofPattern("dd/MM", ptBrLocale)

fun LocalDate.formatFullPtBr(): String = format(fullDateFormatter)

fun LocalDate.formatDayMonthPtBr(): String = format(dayMonthFormatter)

fun LocalDate.formatShortPtBr(): String = format(shortDateFormatter)

fun DayOfWeek.shortPtBr(): String = when (this) {
    DayOfWeek.SUNDAY -> "dom"
    DayOfWeek.MONDAY -> "seg"
    DayOfWeek.TUESDAY -> "ter"
    DayOfWeek.WEDNESDAY -> "qua"
    DayOfWeek.THURSDAY -> "qui"
    DayOfWeek.FRIDAY -> "sex"
    DayOfWeek.SATURDAY -> "sáb"
}

fun DayOfWeek.fullPtBr(): String = when (this) {
    DayOfWeek.SUNDAY -> "Domingo"
    DayOfWeek.MONDAY -> "Segunda"
    DayOfWeek.TUESDAY -> "Terça"
    DayOfWeek.WEDNESDAY -> "Quarta"
    DayOfWeek.THURSDAY -> "Quinta"
    DayOfWeek.FRIDAY -> "Sexta"
    DayOfWeek.SATURDAY -> "Sábado"
}

val WeekDaysSundayFirst: List<DayOfWeek> = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
)
