package io.github.tibelleck.meusestudos.data

import androidx.room.withTransaction

/**
 * Coloca o plano do código (Seed) no banco sem perder o progresso.
 * Roda a cada abertura do app: item novo entra, item mudado é atualizado,
 * item que saiu do plano é removido, e o que o usuário marcou fica como estava.
 */
object SeedSync {

    suspend fun run(db: AppDatabase) {
        val dao = db.dao()
        db.withTransaction {
            val oldCourses = dao.allCourses().associateBy { it.id }
            dao.upsertCourses(Seed.courses.map { s ->
                val o = oldCourses[s.id] ?: return@map s
                s.copy(
                    done = o.done, doneAt = o.doneAt, notes = o.notes,
                    certUri = o.certUri, certVerifyUrl = o.certVerifyUrl,
                )
            })
            dao.deleteCoursesNotIn(Seed.courses.map { it.id })

            val oldProjects = dao.allProjects().associateBy { it.id }
            dao.upsertProjects(Seed.projects.map { s ->
                val o = oldProjects[s.id] ?: return@map s
                s.copy(repoUrl = o.repoUrl, deployUrl = o.deployUrl, notes = o.notes)
            })
            dao.deleteProjectsNotIn(Seed.projects.map { it.id })

            val oldItems = dao.allItems().associateBy { it.id }
            dao.upsertItems(Seed.items.map { s ->
                val o = oldItems[s.id] ?: return@map s
                s.copy(done = o.done)
            })
            dao.deleteItemsNotIn(Seed.items.map { it.id })

            val doneCourses = dao.allCourses().filter { it.done }.associateBy { it.id }
            val oldSteps = dao.allSteps().associateBy { it.id }
            dao.upsertSteps(Seed.steps.map { s ->
                val o = oldSteps[s.id]
                when {
                    o != null -> s.copy(done = o.done, doneAt = o.doneAt)
                    // Tarefa nova ligada a um curso já concluído já nasce feita.
                    s.courseId != null && doneCourses.containsKey(s.courseId) ->
                        s.copy(done = true, doneAt = doneCourses[s.courseId]?.doneAt)
                    else -> s
                }
            })
            dao.deleteStepsNotIn(Seed.steps.map { it.id })
        }
    }
}
