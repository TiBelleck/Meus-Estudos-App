package io.github.tibelleck.meusestudos.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    @Query("SELECT * FROM courses ORDER BY phase, position")
    fun courses(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE id = :id")
    fun course(id: String): Flow<Course?>

    @Query("SELECT * FROM courses ORDER BY phase, position")
    suspend fun allCourses(): List<Course>

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun countCourses(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCourses(courses: List<Course>)

    @Update
    suspend fun updateCourse(course: Course)

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun sessions(): Flow<List<StudySession>>

    @Query("SELECT * FROM sessions ORDER BY startedAt ASC")
    suspend fun allSessions(): List<StudySession>

    @Insert
    suspend fun insertSession(session: StudySession)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)
}
