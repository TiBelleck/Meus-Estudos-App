package io.github.tibelleck.meusestudos.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Um curso do plano de certificações. */
@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val id: String,
    val phase: Int,
    val position: Int,
    val name: String,
    val org: String,
    val url: String,
    val duration: String,
    val language: String,
    val certificate: String,
    val done: Boolean = false,
    val doneAt: Long? = null,
    val notes: String = "",
    /** Foto ou PDF do certificado, escolhido no celular. */
    val certUri: String? = null,
    /** Link público de verificação do certificado (ex.: verify.skilljar.com). */
    val certVerifyUrl: String = "",
)

/** Uma sessão de estudo registrada pelo cronômetro ou à mão. */
@Entity(tableName = "sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: String?,
    val startedAt: Long,
    val minutes: Int,
)

data class PhaseInfo(
    val number: Int,
    val title: String,
    val period: String,
    val note: String,
)
