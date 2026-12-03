package io.github.tibelleck.meusestudos.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.tibelleck.meusestudos.data.AppDatabase
import io.github.tibelleck.meusestudos.data.Backup
import io.github.tibelleck.meusestudos.data.Course
import io.github.tibelleck.meusestudos.data.Kind
import io.github.tibelleck.meusestudos.data.MonthReview
import io.github.tibelleck.meusestudos.data.Prefs
import io.github.tibelleck.meusestudos.data.Project
import io.github.tibelleck.meusestudos.data.ProjectItem
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.data.SeedSync
import io.github.tibelleck.meusestudos.data.Step
import io.github.tibelleck.meusestudos.data.StudySession
import io.github.tibelleck.meusestudos.notify.Reminders
import io.github.tibelleck.meusestudos.util.PtBr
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
import java.time.LocalDate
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
    val startDate: LocalDate,
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val dao = db.dao()
    private val prefs = Prefs(app)

    private fun <T> Flow<List<T>>.state(): StateFlow<List<T>> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val courses: StateFlow<List<Course>> = dao.courses().state()
    val steps: StateFlow<List<Step>> = dao.steps().state()
    val projects: StateFlow<List<Project>> = dao.projects().state()
    val items: StateFlow<List<ProjectItem>> = dao.items().state()
    val sessions: StateFlow<List<StudySession>> = dao.sessions().state()
    val reviews: StateFlow<List<MonthReview>> = dao.reviews().state()

    private val _timerStart = MutableStateFlow(prefs.timerStart)
    val timerStart: StateFlow<Long> = _timerStart.asStateFlow()

    private val _timerTopic = MutableStateFlow(prefs.timerTopic)
    val timerTopic: StateFlow<String?> = _timerTopic.asStateFlow()

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<SettingsState> = _settings.asStateFlow()

    /** Fica true quando o plano já foi sincronizado nesta abertura. */
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { SeedSync.run(db) }
            _ready.value = true
        }
        Reminders.schedule(app)
    }

    fun course(id: String): Flow<Course?> = dao.course(id)
    fun project(id: String): Flow<Project?> = dao.project(id)

    // ---------- Cronograma ----------

    fun toggleStep(step: Step) = viewModelScope.launch {
        val nowDone = !step.done
        val at = if (nowDone) System.currentTimeMillis() else null
        dao.updateStep(step.copy(done = nowDone, doneAt = at))
        // Tarefa do tipo "curso" marca o curso junto.
        if (step.kind == Kind.CURSO && step.courseId != null) {
            dao.allCourses().firstOrNull { it.id == step.courseId }?.let { c ->
                dao.updateCourse(c.copy(done = nowDone, doneAt = at))
            }
        }
    }

    // ---------- Cursos ----------

    fun toggleCourse(course: Course) = viewModelScope.launch {
        val nowDone = !course.done
        val at = if (nowDone) System.currentTimeMillis() else null
        dao.updateCourse(course.copy(done = nowDone, doneAt = at))
        dao.setStepsForCourse(course.id, nowDone, at)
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

    // ---------- Projetos ----------

    fun toggleItem(item: ProjectItem) = viewModelScope.launch {
        dao.updateItem(item.copy(done = !item.done))
    }

    fun saveProject(project: Project, repoUrl: String, deployUrl: String, notes: String) = viewModelScope.launch {
        dao.updateProject(project.copy(repoUrl = repoUrl.trim(), deployUrl = deployUrl.trim(), notes = notes))
    }

    // ---------- Cronômetro ----------

    fun selectTopic(topic: String?) {
        prefs.timerTopic = topic
        _timerTopic.value = topic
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
        insertSession(start, minutes)
        return minutes
    }

    fun addManualSession(minutes: Int) {
        if (minutes <= 0) return
        insertSession(System.currentTimeMillis() - minutes * 60_000L, minutes)
    }

    private fun insertSession(start: Long, minutes: Int) {
        val topic = _timerTopic.value
        val courseId = topic?.takeIf { it.startsWith("c:") }?.removePrefix("c:")
        val projectId = topic?.takeIf { it.startsWith("p:") }?.removePrefix("p:")
        viewModelScope.launch {
            dao.insertSession(StudySession(courseId = courseId, projectId = projectId, startedAt = start, minutes = minutes))
        }
    }

    fun deleteSession(id: Long) = viewModelScope.launch { dao.deleteSession(id) }

    // ---------- Revisão do mês ----------

    fun saveReview(review: MonthReview) = viewModelScope.launch {
        dao.upsertReview(review.copy(updatedAt = System.currentTimeMillis()))
    }

    // ---------- Ajustes e lembretes ----------

    private fun readSettings() = SettingsState(
        remindersOn = prefs.remindersOn,
        weekdayHour = prefs.weekdayHour,
        weekdayMinute = prefs.weekdayMinute,
        saturdayHour = prefs.saturdayHour,
        saturdayMinute = prefs.saturdayMinute,
        goalHours = prefs.goalHours,
        startDate = prefs.startDate,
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

    fun setStartDate(date: LocalDate) {
        prefs.startDate = io.github.tibelleck.meusestudos.util.mondayOf(date)
        settingsChanged()
    }

    // ---------- Planilha para o Power BI ----------

    /** Grava as sessões de estudo num CSV separado por ponto e vírgula. */
    suspend fun exportCsv(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val courseById = dao.allCourses().associateBy { it.id }
            val projectById = dao.allProjects().associateBy { it.id }
            val zone = ZoneId.systemDefault()
            val dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
            val sb = StringBuilder("﻿")
            sb.append("data;dia_semana;hora_inicio;tipo;assunto;organizacao;etapa;minutos\n")
            for (s in dao.allSessions()) {
                val dt = Instant.ofEpochMilli(s.startedAt).atZone(zone)
                val c = s.courseId?.let { courseById[it] }
                val p = s.projectId?.let { projectById[it] }
                val tipo = when {
                    c != null -> "curso"
                    p != null -> "projeto"
                    else -> "geral"
                }
                val assunto = c?.name ?: p?.title ?: "Sem assunto"
                val etapa = c?.stage ?: p?.stage
                sb.append(dt.format(dateFmt)).append(';')
                    .append(dt.dayOfWeek.getDisplayName(TextStyle.FULL, PtBr)).append(';')
                    .append(dt.format(timeFmt)).append(';')
                    .append(tipo).append(';')
                    .append(clean(assunto)).append(';')
                    .append(clean(c?.org ?: "")).append(';')
                    .append(etapa?.toString() ?: "").append(';')
                    .append(s.minutes).append('\n')
            }
            writeText(uri, sb.toString())
        } catch (e: Exception) {
            false
        }
    }

    // ---------- Cópia de segurança ----------

    suspend fun exportBackup(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            writeText(uri, Backup.export(db, prefs))
        } catch (e: Exception) {
            false
        }
    }

    /** Devolve null se deu certo, ou a mensagem de erro. */
    suspend fun importBackup(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val text = getApplication<Application>().contentResolver.openInputStream(uri)
                ?.use { it.readBytes().toString(Charsets.UTF_8) }
                ?: return@withContext "Não consegui abrir o arquivo."
            val error = Backup.import(db, prefs, text)
            if (error == null) withContext(Dispatchers.Main) { settingsChanged() }
            error
        } catch (e: Exception) {
            "Não consegui ler a cópia: ${e.message ?: "erro desconhecido"}"
        }
    }

    private fun writeText(uri: Uri, text: String): Boolean {
        val out = getApplication<Application>().contentResolver.openOutputStream(uri) ?: return false
        out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
        return true
    }

    private fun clean(text: String) = text.replace(';', ',').replace('\n', ' ')

    companion object {
        val stages = Seed.stages
    }
}
