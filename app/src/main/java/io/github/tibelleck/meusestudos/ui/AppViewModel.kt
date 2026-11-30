package io.github.tibelleck.meusestudos.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.tibelleck.meusestudos.data.AppDatabase
import io.github.tibelleck.meusestudos.data.Course
import io.github.tibelleck.meusestudos.data.Prefs
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.data.StudySession
import io.github.tibelleck.meusestudos.notify.Reminders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

data class SettingsState(
    val remindersOn: Boolean,
    val weekdayHour: Int,
    val weekdayMinute: Int,
    val saturdayHour: Int,
    val saturdayMinute: Int,
    val goalHours: Int,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).dao()
    private val prefs = Prefs(app)

    val courses: StateFlow<List<Course>> = dao.courses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sessions: StateFlow<List<StudySession>> = dao.sessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _timerStart = MutableStateFlow(prefs.timerStart)
    val timerStart: StateFlow<Long> = _timerStart.asStateFlow()

    private val _timerCourse = MutableStateFlow(prefs.timerCourse)
    val timerCourse: StateFlow<String?> = _timerCourse.asStateFlow()

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            if (dao.countCourses() == 0) dao.insertCourses(Seed.courses)
        }
        Reminders.schedule(app)
    }

    fun course(id: String): Flow<Course?> = dao.course(id)

    // ---------- Cursos ----------

    fun toggleDone(course: Course) = viewModelScope.launch {
        val nowDone = !course.done
        dao.updateCourse(
            course.copy(done = nowDone, doneAt = if (nowDone) System.currentTimeMillis() else null),
        )
    }

    fun saveNotes(course: Course, notes: String) = viewModelScope.launch {
        dao.updateCourse(course.copy(notes = notes))
    }

    fun setCertificate(course: Course, uri: String?) = viewModelScope.launch {
        dao.updateCourse(course.copy(certUri = uri))
    }

    fun setVerifyUrl(course: Course, url: String) = viewModelScope.launch {
        dao.updateCourse(course.copy(certVerifyUrl = url.trim()))
    }

    // ---------- Cronômetro ----------

    fun selectTimerCourse(id: String?) {
        prefs.timerCourse = id
        _timerCourse.value = id
    }

    fun startTimer() {
        val now = System.currentTimeMillis()
        prefs.timerStart = now
        _timerStart.value = now
    }

    /** Para o cronômetro. Devolve os minutos salvos (0 se não salvou). */
    fun stopTimer(save: Boolean): Int {
        val start = _timerStart.value
        prefs.timerStart = 0L
        _timerStart.value = 0L
        if (!save || start <= 0L) return 0
        val minutes = ((System.currentTimeMillis() - start) / 60_000L).toInt()
        if (minutes < 1) return 0
        val courseId = _timerCourse.value
        viewModelScope.launch {
            dao.insertSession(StudySession(courseId = courseId, startedAt = start, minutes = minutes))
        }
        return minutes
    }

    fun addManualSession(courseId: String?, minutes: Int) {
        if (minutes <= 0) return
        viewModelScope.launch {
            dao.insertSession(
                StudySession(
                    courseId = courseId,
                    startedAt = System.currentTimeMillis() - minutes * 60_000L,
                    minutes = minutes,
                ),
            )
        }
    }

    fun deleteSession(id: Long) = viewModelScope.launch { dao.deleteSession(id) }

    // ---------- Ajustes e lembretes ----------

    private fun readSettings() = SettingsState(
        remindersOn = prefs.remindersOn,
        weekdayHour = prefs.weekdayHour,
        weekdayMinute = prefs.weekdayMinute,
        saturdayHour = prefs.saturdayHour,
        saturdayMinute = prefs.saturdayMinute,
        goalHours = prefs.goalHours,
    )

    private fun settingsChanged() {
        _settings.value = readSettings()
        Reminders.schedule(getApplication<Application>())
    }

    fun setRemindersOn(on: Boolean) {
        prefs.remindersOn = on
        settingsChanged()
    }

    fun setWeekdayTime(hour: Int, minute: Int) {
        prefs.weekdayHour = hour
        prefs.weekdayMinute = minute
        settingsChanged()
    }

    fun setSaturdayTime(hour: Int, minute: Int) {
        prefs.saturdayHour = hour
        prefs.saturdayMinute = minute
        settingsChanged()
    }

    fun setGoalHours(hours: Int) {
        prefs.goalHours = hours.coerceIn(1, 40)
        settingsChanged()
    }

    // ---------- Exportar para planilha / Power BI ----------

    /** Grava as sessões de estudo num CSV (separado por ponto e vírgula). */
    suspend fun exportCsv(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val byId = dao.allCourses().associateBy { it.id }
            val zone = ZoneId.systemDefault()
            val dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
            val sb = StringBuilder("﻿")
            sb.append("data;dia_semana;hora_inicio;curso;organizacao;fase;minutos\n")
            for (s in dao.allSessions()) {
                val dt = Instant.ofEpochMilli(s.startedAt).atZone(zone)
                val c = byId[s.courseId]
                sb.append(dt.format(dateFmt)).append(';')
                    .append(dt.dayOfWeek.getDisplayName(TextStyle.FULL, io.github.tibelleck.meusestudos.util.PtBr)).append(';')
                    .append(dt.format(timeFmt)).append(';')
                    .append(clean(c?.name ?: "Sem curso")).append(';')
                    .append(clean(c?.org ?: "")).append(';')
                    .append(c?.phase?.toString() ?: "").append(';')
                    .append(s.minutes).append('\n')
            }
            val out = getApplication<Application>().contentResolver.openOutputStream(uri)
                ?: return@withContext false
            out.use { it.write(sb.toString().toByteArray(Charsets.UTF_8)) }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun clean(text: String) = text.replace(';', ',').replace('\n', ' ')
}
