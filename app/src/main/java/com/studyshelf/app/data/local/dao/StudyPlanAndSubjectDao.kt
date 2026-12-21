package com.studyshelf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.studyshelf.app.data.local.entity.DailyTargetOverrideEntity
import com.studyshelf.app.data.local.entity.StudyPlanEntity
import com.studyshelf.app.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM study_plans WHERE id = 1 LIMIT 1")
    fun observePlan(): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plans WHERE id = 1 LIMIT 1")
    suspend fun getPlan(): StudyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlan(plan: StudyPlanEntity)

    @Query("SELECT * FROM daily_target_overrides WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun observeDailyTargetOverride(dateEpochDay: Long): Flow<DailyTargetOverrideEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyTargetOverride(override: DailyTargetOverrideEntity)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubject(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>): List<Long>

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubject(subjectId: Long)
}
