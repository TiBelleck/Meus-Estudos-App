package io.github.tibelleck.meusestudos.util

import io.github.tibelleck.meusestudos.data.StudySession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

val PtBr: Locale = Locale.forLanguageTag("pt-BR")

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

fun mondayOf(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/** Minutos estudados na semana (segunda a domingo) que começa em [monday]. */
fun minutesInWeek(sessions: List<StudySession>, monday: LocalDate): Int {
    val end = monday.plusDays(7)
    return sessions.filter {
        val d = it.startedAt.toLocalDate()
        !d.isBefore(monday) && d.isBefore(end)
    }.sumOf { it.minutes }
}

fun formatMinutes(total: Int): String {
    val h = total / 60
    val m = total % 60
    return when {
        h == 0 -> "$m min"
        m == 0 -> "$h h"
        else -> "$h h $m min"
    }
}

fun formatClock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return "%02d:%02d:%02d".format(s / 3600, (s % 3600) / 60, s % 60)
}

fun String.capitalizePt(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase(PtBr) else it.toString() }

fun dayName(date: LocalDate): String =
    date.dayOfWeek.getDisplayName(TextStyle.FULL, PtBr).capitalizePt()

fun monthName(date: LocalDate): String =
    date.month.getDisplayName(TextStyle.FULL, PtBr)

/** O que fazer em cada dia da semana, segundo a rotina do plano. */
fun planFor(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY ->
        "1 hora à noite: uma aula e anotações."
    DayOfWeek.TUESDAY, DayOfWeek.THURSDAY ->
        "Livre: dia da Formação em Análise de Dados."
    DayOfWeek.SATURDAY ->
        "3 horas seguidas: exercícios, provas e certificado."
    DayOfWeek.SUNDAY ->
        "Folga. Se a semana atrasou, use para recuperar."
}
