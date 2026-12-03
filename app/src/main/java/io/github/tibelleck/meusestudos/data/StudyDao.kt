package io.github.tibelleck.meusestudos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // ---------- Cursos ----------
    @Query("SELECT * FROM courses ORDER BY stage, position")
    fun courses(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE id = :id")
    fun course(id: String): Flow<Course?>

    @Query("SELECT * FROM courses ORDER BY stage, position")
    suspend fun allCourses(): List<Course>

    @Upsert
    suspend fun upsertCourses(items: List<Course>)

    @Update
    suspend fun updateCourse(course: Course)

    @Query("DELETE FROM courses WHERE id NOT IN (:keep)")
    suspend fun deleteCoursesNotIn(keep: List<String>)

    // ---------- Cronograma ----------
    @Query("SELECT * FROM steps ORDER BY stage, position")
    fun steps(): Flow<List<Step>>

    @Query("SELECT * FROM steps ORDER BY stage, position")
    suspend fun allSteps(): List<Step>

    @Upsert
    suspend fun upsertSteps(items: List<Step>)

    @Update
    suspend fun updateStep(step: Step)

    @Query("UPDATE steps SET done = :done, doneAt = :at WHERE courseId = :courseId AND kind = 'curso'")
    suspend fun setStepsForCourse(courseId: String, done: Boolean, at: Long?)

    @Query("DELETE FROM steps WHERE id NOT IN (:keep)")
    suspend fun deleteStepsNotIn(keep: List<String>)

    // ---------- Projetos ----------
    @Query("SELECT * FROM projects ORDER BY position")
    fun projects(): Flow<List<Project>>

    @Query("SELECT * FROM projects WHERE id = :id")
    fun project(id: String): Flow<Project?>

    @Query("SELECT * FROM projects ORDER BY position")
    suspend fun allProjects(): List<Project>

    @Upsert
    suspend fun upsertProjects(items: List<Project>)

    @Update
    suspend fun updateProject(project: Project)

    @Query("DELETE FROM projects WHERE id NOT IN (:keep)")
    suspend fun deleteProjectsNotIn(keep: List<String>)

    @Query("SELECT * FROM project_items ORDER BY projectId, cycle, position")
    fun items(): Flow<List<ProjectItem>>

    @Query("SELECT * FROM project_items ORDER BY projectId, cycle, position")
    suspend fun allItems(): List<ProjectItem>

    @Upsert
    suspend fun upsertItems(items: List<ProjectItem>)

    @Update
    suspend fun updateItem(item: ProjectItem)

    @Query("DELETE FROM project_items WHERE id NOT IN (:keep)")
    suspend fun deleteItemsNotIn(keep: List<String>)

    // ---------- Sessões ----------
    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun sessions(): Flow<List<StudySession>>

    @Query("SELECT * FROM sessions ORDER BY startedAt ASC")
    suspend fun allSessions(): List<StudySession>

    @Insert
    suspend fun insertSession(session: StudySession)

    @Insert
    suspend fun insertSessions(sessions: List<StudySession>)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("DELETE FROM sessions")
    suspend fun clearSessions()

    // ---------- Revisões do mês ----------
    @Query("SELECT * FROM reviews ORDER BY month DESC")
    fun reviews(): Flow<List<MonthReview>>

    @Query("SELECT * FROM reviews ORDER BY month DESC")
    suspend fun allReviews(): List<MonthReview>

    @Upsert
    suspend fun upsertReview(review: MonthReview)

    @Upsert
    suspend fun upsertReviews(reviews: List<MonthReview>)
}
