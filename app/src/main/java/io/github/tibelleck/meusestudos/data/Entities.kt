package io.github.tibelleck.meusestudos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * Regra de ouro para atualizações futuras:
 * - Os campos "do plano" (nome, link, semana...) vêm do Seed e são reescritos a cada abertura.
 * - Os campos "do usuário" (feito, anotações, links do projeto...) nunca são apagados pela sincronização.
 * - Nunca troque o id de um item do Seed: é por ele que o progresso fica guardado.
 * - Mudou uma tabela (campo novo, tabela nova)? Suba a versão em AppDatabase e escreva a migração
 *   em Migrations.kt. Veja docs/ATUALIZACOES.md.
 */

/** Um curso do plano. [stage] é a etapa do cronograma em que ele entra. */
@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val id: String,
    val stage: Int,
    val position: Int,
    val name: String,
    val org: String,
    val url: String,
    val duration: String,
    val language: String,
    val certificate: String,
    val optional: Boolean = false,
    // ----- do usuário -----
    val done: Boolean = false,
    val doneAt: Long? = null,
    val notes: String = "",
    /** Foto ou PDF do certificado, escolhido no celular. */
    val certUri: String? = null,
    /** Link público de verificação do certificado. */
    val certVerifyUrl: String = "",
)

/** Tipos de tarefa do cronograma. */
object Kind {
    const val TAREFA = "tarefa"
    const val CURSO = "curso"
    const val PROJETO = "projeto"
    const val MARCO = "marco"
    const val REVISAO = "revisao"
}

/** Uma tarefa do cronograma, numa semana certa. week = 0 quer dizer "quando quiser". */
@Entity(tableName = "steps")
data class Step(
    @PrimaryKey val id: String,
    val stage: Int,
    val position: Int,
    val week: Int,
    val kind: String,
    val title: String,
    val detail: String = "",
    val url: String = "",
    val courseId: String? = null,
    val projectId: String? = null,
    // ----- do usuário -----
    val done: Boolean = false,
    val doneAt: Long? = null,
)

/** Projeto de portfólio, com checklist em 3 ciclos. */
@Entity(tableName = "projects")
data class Project(
    @PrimaryKey val id: String,
    val position: Int,
    val stage: Int,
    val title: String,
    val level: String,
    val hours: String,
    val stack: String,
    val description: String,
    val learns: String,
    val portfolioTip: String,
    // ----- do usuário -----
    val repoUrl: String = "",
    val deployUrl: String = "",
    val notes: String = "",
)

/** Item do checklist de um projeto. cycle: 1 = funciona, 2 = polido, 3 = apresentável. */
@Entity(tableName = "project_items")
data class ProjectItem(
    @PrimaryKey val id: String,
    val projectId: String,
    val cycle: Int,
    val position: Int,
    val text: String,
    // ----- do usuário -----
    val done: Boolean = false,
)

/** Uma sessão de estudo registrada pelo cronômetro ou à mão. */
@Entity(tableName = "sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: String? = null,
    val projectId: String? = null,
    val startedAt: Long,
    val minutes: Int,
)

/** Revisão do fim do mês. [month] no formato AAAA-MM. */
@Entity(tableName = "reviews")
data class MonthReview(
    @PrimaryKey val month: String,
    val milestones: String = "",
    val published: String = "",
    val stuck: String = "",
    val adjust: String = "",
    val updatedAt: Long = 0,
)

/** Etapa do cronograma (fica só no código, não no banco). */
data class Stage(
    val number: Int,
    val title: String,
    val goal: String,
    val firstWeek: Int,
    val lastWeek: Int,
)
