package com.studyshelf.app.data.repository

import com.studyshelf.app.data.local.dao.QuestionLogDao
import com.studyshelf.app.data.local.dao.StudyGoalDao
import com.studyshelf.app.data.local.dao.StudyPlanDao
import com.studyshelf.app.data.local.dao.StudySessionDao
import com.studyshelf.app.data.local.dao.SubjectDao
import com.studyshelf.app.data.local.entity.DailyTargetOverrideEntity
import com.studyshelf.app.data.local.entity.StudyGoalEntity
import com.studyshelf.app.data.mapper.toDomain
import com.studyshelf.app.data.mapper.toEntity
import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.QuestionLog
import com.studyshelf.app.domain.model.StudyGoal
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepositoryImpl @Inject constructor(
    private val studyPlanDao: StudyPlanDao,
    private val subjectDao: SubjectDao,
    private val studyGoalDao: StudyGoalDao,
    private val studySessionDao: StudySessionDao,
    private val questionLogDao: QuestionLogDao,
) : StudyRepository {

    override fun observePlans(): Flow<List<StudyPlan>> =
        studyPlanDao.observeAllPlans().map { list -> list.map { it.toDomain() } }

    override fun observeActivePlan(): Flow<StudyPlan?> =
        studyPlanDao.observeActivePlan().map { it?.toDomain() }

    override suspend fun createPlan(plan: StudyPlan, activate: Boolean): Long {
        val entity = plan.copy(id = 0L, isActive = false).toEntity()
        return if (activate) {
            studyPlanDao.createPlanAndActivate(entity)
        } else {
            studyPlanDao.insertPlan(entity)
        }
    }

    override suspend fun updatePlan(plan: StudyPlan) {
        studyPlanDao.updatePlan(plan.toEntity())
    }

    override suspend fun setActivePlan(planId: Long) {
        studyPlanDao.setActivePlan(planId)
    }

    override suspend fun deletePlan(planId: Long) {
        studyPlanDao.deletePlanAndEnsureActive(planId)
    }

    override fun observeDailyTargetMinutes(planId: Long, date: LocalDate): Flow<Int> =
        combine(
            studyPlanDao.observePlanById(planId),
            studyPlanDao.observeDailyTargetOverride(planId, date.toEpochDay()),
        ) { plan, override ->
            override?.targetMinutes
                ?: plan?.defaultDailyTargetMinutes
                ?: StudyPlan.DEFAULT_DAILY_TARGET_MINUTES
        }

    override suspend fun setDailyTargetMinutes(planId: Long, date: LocalDate, targetMinutes: Int) {
        val clamped = targetMinutes.coerceIn(30, 16 * 60)
        studyPlanDao.upsertDailyTargetOverride(
            DailyTargetOverrideEntity(
                planId = planId,
                dateEpochDay = date.toEpochDay(),
                targetMinutes = clamped,
            )
        )
    }

    override fun observeSubjects(planId: Long): Flow<List<Subject>> =
        subjectDao.observeSubjects(planId).map { list -> list.map { it.toDomain() } }

    override suspend fun saveSubject(subject: Subject): Long =
        subjectDao.upsertSubject(subject.toEntity())

    override suspend fun saveSubjects(subjects: List<Subject>): List<Long> =
        subjectDao.insertSubjects(subjects.map { it.toEntity() })

    override suspend fun deleteSubject(subjectId: Long) {
        subjectDao.deleteSubject(subjectId)
    }

    override fun observeGoalsForDate(planId: Long, date: LocalDate): Flow<List<StudyGoalWithSubject>> =
        studyGoalDao.observeGoalsForDate(planId, date.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observePendingGoals(planId: Long): Flow<List<StudyGoalWithSubject>> =
        studyGoalDao.observeGoalsByStatus(planId, GoalStatus.PARTIAL).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllGoals(planId: Long): Flow<List<StudyGoalWithSubject>> =
        studyGoalDao.observeAllGoals(planId).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeScheduledDatesInRange(
        planId: Long,
        start: LocalDate,
        end: LocalDate,
    ): Flow<Set<LocalDate>> =
        studyGoalDao.observeScheduledDatesInRange(planId, start.toEpochDay(), end.toEpochDay()).map { days ->
            days.map(LocalDate::ofEpochDay).toSet()
        }

    override suspend fun createGoal(
        planId: Long,
        subjectId: Long,
        title: String,
        scheduledDate: LocalDate,
    ): Long {
        val nextNumber = studyGoalDao.getMaxGoalNumber(planId) + 1
        return studyGoalDao.insertGoal(
            StudyGoalEntity(
                planId = planId,
                subjectId = subjectId,
                goalNumber = nextNumber,
                title = title.trim(),
                scheduledDateEpochDay = scheduledDate.toEpochDay(),
                status = GoalStatus.TODO,
            )
        )
    }

    override suspend fun updateGoal(goal: StudyGoal) {
        studyGoalDao.updateGoal(goal.toEntity())
    }

    override suspend fun updateGoalStatus(
        goalId: Long,
        status: GoalStatus,
        pendingNote: String?,
        completedAtMillis: Long?,
    ) {
        studyGoalDao.updateGoalStatus(
            goalId = goalId,
            status = status,
            pendingNote = pendingNote?.takeIf { it.isNotBlank() },
            completedAtMillis = completedAtMillis,
        )
    }

    override suspend fun deleteGoal(goalId: Long) {
        studyGoalDao.deleteGoal(goalId)
    }

    override fun observeSessionsForDate(planId: Long, date: LocalDate): Flow<List<StudySession>> =
        studySessionDao.observeSessionsForDate(planId, date.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeSessionsInRange(
        planId: Long,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<StudySession>> =
        studySessionDao.observeSessionsInRange(planId, start.toEpochDay(), end.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllSessions(planId: Long): Flow<List<StudySession>> =
        studySessionDao.observeAllSessions(planId).map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun recordSession(session: StudySession): Long =
        studySessionDao.insertSession(session.toEntity())

    override fun observeQuestionLogsForDate(planId: Long, date: LocalDate): Flow<List<QuestionLog>> =
        questionLogDao.observeLogsForDate(planId, date.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeQuestionLogsInRange(
        planId: Long,
        start: LocalDate,
        end: LocalDate,
    ): Flow<List<QuestionLog>> =
        questionLogDao.observeLogsInRange(planId, start.toEpochDay(), end.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllQuestionLogs(planId: Long): Flow<List<QuestionLog>> =
        questionLogDao.observeAllLogs(planId).map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun recordQuestionLog(log: QuestionLog): Long =
        questionLogDao.insertLog(log.toEntity())
}
