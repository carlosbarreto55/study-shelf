package com.studyshelf.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.studyshelf.app.data.local.entity.DailyTargetOverrideEntity
import com.studyshelf.app.data.local.entity.StudyPlanEntity
import com.studyshelf.app.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM study_plans ORDER BY id ASC")
    fun observeAllPlans(): Flow<List<StudyPlanEntity>>

    @Query("SELECT * FROM study_plans ORDER BY isActive DESC, id ASC LIMIT 1")
    fun observeActivePlan(): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plans WHERE id = :planId LIMIT 1")
    fun observePlanById(planId: Long): Flow<StudyPlanEntity?>

    @Query("SELECT * FROM study_plans ORDER BY isActive DESC, id ASC LIMIT 1")
    suspend fun getActivePlan(): StudyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: StudyPlanEntity): Long

    @Update
    suspend fun updatePlan(plan: StudyPlanEntity)

    @Query("UPDATE study_plans SET isActive = CASE WHEN id = :planId THEN 1 ELSE 0 END")
    suspend fun setActivePlan(planId: Long)

    @Query("DELETE FROM study_plans WHERE id = :planId")
    suspend fun deletePlanById(planId: Long)

    @Query("SELECT id FROM study_plans ORDER BY id ASC LIMIT 1")
    suspend fun getFirstPlanId(): Long?

    @Transaction
    suspend fun createPlanAndActivate(plan: StudyPlanEntity): Long {
        val insertedId = insertPlan(plan.copy(isActive = false))
        setActivePlan(insertedId)
        return insertedId
    }

    @Transaction
    suspend fun deletePlanAndEnsureActive(planId: Long) {
        deletePlanById(planId)
        val remainingActive = getActivePlan()
        if (remainingActive != null && !remainingActive.isActive) {
            setActivePlan(remainingActive.id)
        }
    }

    @Query("SELECT * FROM daily_target_overrides WHERE planId = :planId AND dateEpochDay = :dateEpochDay LIMIT 1")
    fun observeDailyTargetOverride(planId: Long, dateEpochDay: Long): Flow<DailyTargetOverrideEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyTargetOverride(override: DailyTargetOverrideEntity)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE planId = :planId ORDER BY name COLLATE NOCASE ASC")
    fun observeSubjects(planId: Long): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubject(subject: SubjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>): List<Long>

    @Query("DELETE FROM subjects WHERE id = :subjectId")
    suspend fun deleteSubject(subjectId: Long)
}
