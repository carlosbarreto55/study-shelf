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

    override fun observePlan(): Flow<StudyPlan?> =
        studyPlanDao.observePlan().map { it?.toDomain() }

    override suspend fun savePlan(plan: StudyPlan) {
        studyPlanDao.upsertPlan(plan.toEntity())
    }

    override fun observeDailyTargetMinutes(date: LocalDate): Flow<Int> =
        combine(
            studyPlanDao.observePlan(),
            studyPlanDao.observeDailyTargetOverride(date.toEpochDay()),
        ) { plan, override ->
            override?.targetMinutes
                ?: plan?.defaultDailyTargetMinutes
                ?: StudyPlan.DEFAULT_DAILY_TARGET_MINUTES
        }

    override suspend fun setDailyTargetMinutes(date: LocalDate, targetMinutes: Int) {
        val clamped = targetMinutes.coerceIn(30, 16 * 60)
        studyPlanDao.upsertDailyTargetOverride(
            DailyTargetOverrideEntity(
                dateEpochDay = date.toEpochDay(),
                targetMinutes = clamped,
            )
        )
    }

    override fun observeSubjects(): Flow<List<Subject>> =
        subjectDao.observeSubjects().map { list -> list.map { it.toDomain() } }

    override suspend fun saveSubject(subject: Subject): Long =
        subjectDao.upsertSubject(subject.toEntity())

    override suspend fun saveSubjects(subjects: List<Subject>): List<Long> =
        subjectDao.insertSubjects(subjects.map { it.toEntity() })

    override suspend fun deleteSubject(subjectId: Long) {
        subjectDao.deleteSubject(subjectId)
    }

    override fun observeGoalsForDate(date: LocalDate): Flow<List<StudyGoalWithSubject>> =
        studyGoalDao.observeGoalsForDate(date.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observePendingGoals(): Flow<List<StudyGoalWithSubject>> =
        studyGoalDao.observeGoalsByStatus(GoalStatus.PARTIAL).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllGoals(): Flow<List<StudyGoalWithSubject>> =
        studyGoalDao.observeAllGoals().map { list ->
            list.map { it.toDomain() }
        }

    override fun observeScheduledDatesInRange(start: LocalDate, end: LocalDate): Flow<Set<LocalDate>> =
        studyGoalDao.observeScheduledDatesInRange(start.toEpochDay(), end.toEpochDay()).map { days ->
            days.map(LocalDate::ofEpochDay).toSet()
        }

    override suspend fun createGoal(
        subjectId: Long,
        title: String,
        scheduledDate: LocalDate,
    ): Long {
        val nextNumber = studyGoalDao.getMaxGoalNumber() + 1
        return studyGoalDao.insertGoal(
            StudyGoalEntity(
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

    override fun observeSessionsForDate(date: LocalDate): Flow<List<StudySession>> =
        studySessionDao.observeSessionsForDate(date.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeSessionsInRange(start: LocalDate, end: LocalDate): Flow<List<StudySession>> =
        studySessionDao.observeSessionsInRange(start.toEpochDay(), end.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllSessions(): Flow<List<StudySession>> =
        studySessionDao.observeAllSessions().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun recordSession(session: StudySession): Long =
        studySessionDao.insertSession(session.toEntity())

    override fun observeQuestionLogsForDate(date: LocalDate): Flow<List<QuestionLog>> =
        questionLogDao.observeLogsForDate(date.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeQuestionLogsInRange(start: LocalDate, end: LocalDate): Flow<List<QuestionLog>> =
        questionLogDao.observeLogsInRange(start.toEpochDay(), end.toEpochDay()).map { list ->
            list.map { it.toDomain() }
        }

    override fun observeAllQuestionLogs(): Flow<List<QuestionLog>> =
        questionLogDao.observeAllLogs().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun recordQuestionLog(log: QuestionLog): Long =
        questionLogDao.insertLog(log.toEntity())
}
