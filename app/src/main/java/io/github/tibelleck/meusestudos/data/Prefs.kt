package io.github.tibelleck.meusestudos.data

import android.content.Context
import io.github.tibelleck.meusestudos.util.defaultStartDate
import java.time.LocalDate
import java.time.LocalTime

/** Preferências simples guardadas no celular. */
class Prefs(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("meus_estudos", Context.MODE_PRIVATE)

    /** Momento em que o cronômetro foi iniciado (0 = parado). */
    var timerStart: Long
        get() = sp.getLong("timer_start", 0L)
        set(value) = sp.edit().putLong("timer_start", value).apply()

    /** O que está sendo estudado: "c:<id do curso>", "p:<id do projeto>" ou null. */
    var timerTopic: String?
        get() = sp.getString("timer_topic", null)
        set(value) = sp.edit().putString("timer_topic", value).apply()

    var remindersOn: Boolean
        get() = sp.getBoolean("reminders_on", false)
        set(value) = sp.edit().putBoolean("reminders_on", value).apply()

    var weekdayHour: Int
        get() = sp.getInt("weekday_hour", 20)
        set(value) = sp.edit().putInt("weekday_hour", value).apply()

    var weekdayMinute: Int
        get() = sp.getInt("weekday_minute", 0)
        set(value) = sp.edit().putInt("weekday_minute", value).apply()

    var saturdayHour: Int
        get() = sp.getInt("saturday_hour", 9)
        set(value) = sp.edit().putInt("saturday_hour", value).apply()

    var saturdayMinute: Int
        get() = sp.getInt("saturday_minute", 0)
        set(value) = sp.edit().putInt("saturday_minute", value).apply()

    /** Meta de horas de estudo por semana (inclui a Formação em Análise de Dados). */
    var goalHours: Int
        get() = sp.getInt("goal_hours", 8)
        set(value) = sp.edit().putInt("goal_hours", value).apply()

    /** Segunda-feira em que o cronograma começa. Definida na primeira abertura. */
    var startDate: LocalDate
        get() {
            val saved = sp.getString("start_date", null)
            if (saved != null) {
                runCatching { return LocalDate.parse(saved) }
            }
            val d = defaultStartDate(LocalDate.now())
            sp.edit().putString("start_date", d.toString()).apply()
            return d
        }
        set(value) = sp.edit().putString("start_date", value.toString()).apply()

    val weekdayTime: LocalTime get() = LocalTime.of(weekdayHour, weekdayMinute)
    val saturdayTime: LocalTime get() = LocalTime.of(saturdayHour, saturdayMinute)
}
