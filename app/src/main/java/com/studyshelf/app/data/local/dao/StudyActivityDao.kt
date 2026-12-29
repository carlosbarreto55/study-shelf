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
    @Query("SELECT * FROM study_goals WHERE planId = :planId AND scheduledDateEpochDay = :dateEpochDay ORDER BY goalNumber ASC")
    fun observeGoalsForDate(planId: Long, dateEpochDay: Long): Flow<List<StudyGoalWithSubjectRelation>>

    @Transaction
    @Query("SELECT * FROM study_goals WHERE planId = :planId AND status = :status ORDER BY scheduledDateEpochDay ASC, goalNumber ASC")
    fun observeGoalsByStatus(planId: Long, status: GoalStatus): Flow<List<StudyGoalWithSubjectRelation>>

    @Transaction
    @Query("SELECT * FROM study_goals WHERE planId = :planId ORDER BY scheduledDateEpochDay ASC, goalNumber ASC")
    fun observeAllGoals(planId: Long): Flow<List<StudyGoalWithSubjectRelation>>

    @Query("SELECT DISTINCT scheduledDateEpochDay FROM study_goals WHERE planId = :planId AND scheduledDateEpochDay BETWEEN :startEpochDay AND :endEpochDay")
    fun observeScheduledDatesInRange(planId: Long, startEpochDay: Long, endEpochDay: Long): Flow<List<Long>>

    @Query("SELECT COALESCE(MAX(goalNumber), 0) FROM study_goals WHERE planId = :planId")
    suspend fun getMaxGoalNumber(planId: Long): Int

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
    @Query("SELECT * FROM study_sessions WHERE planId = :planId AND dateEpochDay = :dateEpochDay ORDER BY startedAtMillis DESC")
    fun observeSessionsForDate(planId: Long, dateEpochDay: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE planId = :planId AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY startedAtMillis DESC")
    fun observeSessionsInRange(planId: Long, startEpochDay: Long, endEpochDay: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE planId = :planId ORDER BY startedAtMillis DESC")
    fun observeAllSessions(planId: Long): Flow<List<StudySessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long
}

@Dao
interface QuestionLogDao {
    @Query("SELECT * FROM question_logs WHERE planId = :planId AND dateEpochDay = :dateEpochDay ORDER BY createdAtMillis DESC")
    fun observeLogsForDate(planId: Long, dateEpochDay: Long): Flow<List<QuestionLogEntity>>

    @Query("SELECT * FROM question_logs WHERE planId = :planId AND dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY createdAtMillis DESC")
    fun observeLogsInRange(planId: Long, startEpochDay: Long, endEpochDay: Long): Flow<List<QuestionLogEntity>>

    @Query("SELECT * FROM question_logs WHERE planId = :planId ORDER BY createdAtMillis DESC")
    fun observeAllLogs(planId: Long): Flow<List<QuestionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: QuestionLogEntity): Long
}
