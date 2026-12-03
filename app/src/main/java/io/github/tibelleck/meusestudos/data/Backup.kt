package io.github.tibelleck.meusestudos.data

import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * Cópia de segurança em JSON com tudo o que é do usuário.
 * Restaurar junta pelo id: o plano continua vindo do código, o progresso vem do arquivo.
 */
object Backup {

    private const val FORMAT = 1

    suspend fun export(db: AppDatabase, prefs: Prefs): String {
        val dao = db.dao()
        val root = JSONObject()
        root.put("app", "meus-estudos")
        root.put("format", FORMAT)
        root.put("createdAt", System.currentTimeMillis())
        root.put("prefs", JSONObject().apply {
            put("startDate", prefs.startDate.toString())
            put("goalHours", prefs.goalHours)
            put("weekdayHour", prefs.weekdayHour)
            put("weekdayMinute", prefs.weekdayMinute)
            put("saturdayHour", prefs.saturdayHour)
            put("saturdayMinute", prefs.saturdayMinute)
        })
        root.put("courses", JSONArray().apply {
            dao.allCourses().filter { it.done || it.notes.isNotEmpty() || it.certVerifyUrl.isNotEmpty() }
                .forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("done", c.done)
                        put("doneAt", c.doneAt ?: JSONObject.NULL)
                        put("notes", c.notes)
                        put("certVerifyUrl", c.certVerifyUrl)
                    })
                }
        })
        root.put("steps", JSONArray().apply {
            dao.allSteps().filter { it.done }.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("doneAt", s.doneAt ?: JSONObject.NULL)
                })
            }
        })
        root.put("projects", JSONArray().apply {
            dao.allProjects().forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("repoUrl", p.repoUrl)
                    put("deployUrl", p.deployUrl)
                    put("notes", p.notes)
                })
            }
        })
        root.put("items", JSONArray().apply {
            dao.allItems().filter { it.done }.forEach { put(it.id) }
        })
        root.put("sessions", JSONArray().apply {
            dao.allSessions().forEach { s ->
                put(JSONObject().apply {
                    put("courseId", s.courseId ?: JSONObject.NULL)
                    put("projectId", s.projectId ?: JSONObject.NULL)
                    put("startedAt", s.startedAt)
                    put("minutes", s.minutes)
                })
            }
        })
        root.put("reviews", JSONArray().apply {
            dao.allReviews().forEach { r ->
                put(JSONObject().apply {
                    put("month", r.month)
                    put("milestones", r.milestones)
                    put("published", r.published)
                    put("stuck", r.stuck)
                    put("adjust", r.adjust)
                    put("updatedAt", r.updatedAt)
                })
            }
        })
        return root.toString(2)
    }

    /** Devolve null se deu certo, ou o motivo do erro. */
    suspend fun import(db: AppDatabase, prefs: Prefs, text: String): String? {
        val root = try {
            JSONObject(text)
        } catch (e: Exception) {
            return "Este arquivo não é uma cópia do Meus Estudos."
        }
        if (root.optString("app") != "meus-estudos") return "Este arquivo não é uma cópia do Meus Estudos."
        if (root.optInt("format", 0) > FORMAT) return "Cópia feita numa versão mais nova do app. Atualize o app primeiro."

        val dao = db.dao()
        db.withTransaction {
            SeedSync.run(db)

            val courses = dao.allCourses().associateBy { it.id }.toMutableMap()
            root.optJSONArray("courses")?.forEachObject { o ->
                val c = courses[o.optString("id")] ?: return@forEachObject
                dao.updateCourse(
                    c.copy(
                        done = o.optBoolean("done"),
                        doneAt = o.optLongOrNull("doneAt"),
                        notes = o.optString("notes"),
                        certVerifyUrl = o.optString("certVerifyUrl"),
                    ),
                )
            }

            val doneSteps = mutableMapOf<String, Long?>()
            root.optJSONArray("steps")?.forEachObject { o -> doneSteps[o.optString("id")] = o.optLongOrNull("doneAt") }
            dao.upsertSteps(dao.allSteps().map { s ->
                if (doneSteps.containsKey(s.id)) s.copy(done = true, doneAt = doneSteps[s.id]) else s.copy(done = false, doneAt = null)
            })

            val projects = dao.allProjects().associateBy { it.id }
            root.optJSONArray("projects")?.forEachObject { o ->
                val p = projects[o.optString("id")] ?: return@forEachObject
                dao.updateProject(
                    p.copy(
                        repoUrl = o.optString("repoUrl"),
                        deployUrl = o.optString("deployUrl"),
                        notes = o.optString("notes"),
                    ),
                )
            }

            val doneItems = mutableSetOf<String>()
            root.optJSONArray("items")?.let { arr -> for (i in 0 until arr.length()) doneItems += arr.optString(i) }
            dao.upsertItems(dao.allItems().map { it.copy(done = it.id in doneItems) })

            val sessions = mutableListOf<StudySession>()
            root.optJSONArray("sessions")?.forEachObject { o ->
                val minutes = o.optInt("minutes")
                val at = o.optLong("startedAt")
                if (minutes > 0 && at > 0) {
                    sessions += StudySession(
                        courseId = o.optStringOrNull("courseId"),
                        projectId = o.optStringOrNull("projectId"),
                        startedAt = at,
                        minutes = minutes,
                    )
                }
            }
            dao.clearSessions()
            dao.insertSessions(sessions)

            val reviews = mutableListOf<MonthReview>()
            root.optJSONArray("reviews")?.forEachObject { o ->
                val month = o.optString("month")
                if (Regex("""\d{4}-\d{2}""").matches(month)) {
                    reviews += MonthReview(
                        month = month,
                        milestones = o.optString("milestones"),
                        published = o.optString("published"),
                        stuck = o.optString("stuck"),
                        adjust = o.optString("adjust"),
                        updatedAt = o.optLong("updatedAt"),
                    )
                }
            }
            dao.upsertReviews(reviews)
        }

        root.optJSONObject("prefs")?.let { p ->
            runCatching { prefs.startDate = LocalDate.parse(p.optString("startDate")) }
            if (p.has("goalHours")) prefs.goalHours = p.optInt("goalHours", prefs.goalHours).coerceIn(1, 40)
            if (p.has("weekdayHour")) prefs.weekdayHour = p.optInt("weekdayHour").coerceIn(0, 23)
            if (p.has("weekdayMinute")) prefs.weekdayMinute = p.optInt("weekdayMinute").coerceIn(0, 59)
            if (p.has("saturdayHour")) prefs.saturdayHour = p.optInt("saturdayHour").coerceIn(0, 23)
            if (p.has("saturdayMinute")) prefs.saturdayMinute = p.optInt("saturdayMinute").coerceIn(0, 59)
        }
        return null
    }

    private inline fun JSONArray.forEachObject(block: (JSONObject) -> Unit) {
        for (i in 0 until length()) optJSONObject(i)?.let(block)
    }

    private fun JSONObject.optLongOrNull(key: String): Long? =
        if (isNull(key) || !has(key)) null else optLong(key)

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key) || !has(key)) null else optString(key).ifEmpty { null }
}
