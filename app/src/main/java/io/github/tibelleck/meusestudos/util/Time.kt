package io.github.tibelleck.meusestudos.util

import io.github.tibelleck.meusestudos.data.StudySession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

val PtBr: Locale = Locale.forLanguageTag("pt-BR")

private val ShortDate: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

fun mondayOf(date: LocalDate): LocalDate =
    date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

/**
 * Segunda-feira em que o cronograma começa, contada da primeira abertura:
 * até quarta, vale a semana atual; de quinta em diante, a próxima segunda.
 */
fun defaultStartDate(today: LocalDate): LocalDate =
    if (today.dayOfWeek.value <= DayOfWeek.WEDNESDAY.value) mondayOf(today)
    else today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))

/** Semana do cronograma em que [date] cai (1 = primeira). 0 ou menos = antes do início. */
fun planWeek(start: LocalDate, date: LocalDate): Int {
    val days = ChronoUnit.DAYS.between(mondayOf(start), date)
    return if (days < 0) 0 else (days / 7).toInt() + 1
}

/** Segunda-feira da semana [week] do cronograma. */
fun mondayOfWeek(start: LocalDate, week: Int): LocalDate =
    mondayOf(start).plusWeeks((week - 1).toLong())

fun weekRange(start: LocalDate, week: Int): String {
    val m = mondayOfWeek(start, week)
    return m.format(ShortDate) + " a " + m.plusDays(6).format(ShortDate)
}

fun weeksRange(start: LocalDate, first: Int, last: Int): String {
    val a = mondayOfWeek(start, first)
    val b = mondayOfWeek(start, last).plusDays(6)
    return a.format(ShortDate) + " a " + b.format(DateTimeFormatter.ofPattern("dd/MM/yy"))
}

fun shortDate(date: LocalDate): String = date.format(ShortDate)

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

fun monthKey(date: LocalDate): String = "%04d-%02d".format(date.year, date.monthValue)

fun monthLabel(key: String): String = runCatching {
    val d = LocalDate.parse("$key-01")
    monthName(d).capitalizePt() + " de " + d.year
}.getOrDefault(key)

/** A rotina da semana: o que fazer em cada dia. */
fun planFor(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "1 hora à noite: conceito novo da trilha (aula ou leitura) e anotações."
    DayOfWeek.TUESDAY -> "1 hora: Formação em Análise de Dados (Alex Lage)."
    DayOfWeek.WEDNESDAY -> "1 hora à noite: exercícios da trilha. Tente 20 minutos sozinho antes de pedir ajuda à IA."
    DayOfWeek.THURSDAY -> "1 hora: Formação em Análise de Dados (Alex Lage)."
    DayOfWeek.FRIDAY -> "1 hora à noite: refazer sem olhar o que estudou na semana e atualizar o GitHub."
    DayOfWeek.SATURDAY -> "3 horas seguidas: projeto. É aqui que o conteúdo vira habilidade."
    DayOfWeek.SUNDAY -> "Folga. Se a semana atrasou, use 1 hora para recuperar e planeje a próxima."
}
