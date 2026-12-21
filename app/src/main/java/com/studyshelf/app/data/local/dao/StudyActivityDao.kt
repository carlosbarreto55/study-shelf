package com.studyshelf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.studyshelf.app.data.local.entity.QuestionLogEntity
import com.studyshelf.app.data.local.entity.StudyGoalEntity
import com.studyshelf.app.data.local.entity.StudyGoalWithSubjectRelation
import com.studyshelf.app.data.local.entity.StudySessionEntity
import com.studyshelf.app.domain.model.GoalStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyGoalDao {
    @Transaction
    @Query("SELECT * FROM study_goals WHERE scheduledDateEpochDay = :dateEpochDay ORDER BY goalNumber ASC")
    fun observeGoalsForDate(dateEpochDay: Long): Flow<List<StudyGoalWithSubjectRelation>>

    @Transaction
    @Query("SELECT * FROM study_goals WHERE status = :status ORDER BY scheduledDateEpochDay ASC, goalNumber ASC")
    fun observeGoalsByStatus(status: GoalStatus): Flow<List<StudyGoalWithSubjectRelation>>

    @Transaction
    @Query("SELECT * FROM study_goals ORDER BY scheduledDateEpochDay ASC, goalNumber ASC")
    fun observeAllGoals(): Flow<List<StudyGoalWithSubjectRelation>>

    @Query("SELECT DISTINCT scheduledDateEpochDay FROM study_goals WHERE scheduledDateEpochDay BETWEEN :startEpochDay AND :endEpochDay")
    fun observeScheduledDatesInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<Long>>

    @Query("SELECT COALESCE(MAX(goalNumber), 0) FROM study_goals")
    suspend fun getMaxGoalNumber(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: StudyGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<StudyGoalEntity>): List<Long>

    @Update
    suspend fun updateGoal(goal: StudyGoalEntity)

    @Query(
        """
        UPDATE study_goals
        SET status = :status,
            pendingNote = :pendingNote,
            completedAtMillis = :completedAtMillis
        WHERE id = :goalId
        """
    )
    suspend fun updateGoalStatus(
        goalId: Long,
        status: GoalStatus,
        pendingNote: String?,
        completedAtMillis: Long?,
    )

    @Query("DELETE FROM study_goals WHERE id = :goalId")
    suspend fun deleteGoal(goalId: Long)
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions WHERE dateEpochDay = :dateEpochDay ORDER BY startedAtMillis DESC")
    fun observeSessionsForDate(dateEpochDay: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY startedAtMillis DESC")
    fun observeSessionsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY startedAtMillis DESC")
    fun observeAllSessions(): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long
}

@Dao
interface QuestionLogDao {
    @Query("SELECT * FROM question_logs WHERE dateEpochDay = :dateEpochDay ORDER BY createdAtMillis DESC")
    fun observeLogsForDate(dateEpochDay: Long): Flow<List<QuestionLogEntity>>

    @Query("SELECT * FROM question_logs WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY createdAtMillis DESC")
    fun observeLogsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<QuestionLogEntity>>

    @Query("SELECT * FROM question_logs ORDER BY createdAtMillis DESC")
    fun observeAllLogs(): Flow<List<QuestionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: QuestionLogEntity): Long
}
