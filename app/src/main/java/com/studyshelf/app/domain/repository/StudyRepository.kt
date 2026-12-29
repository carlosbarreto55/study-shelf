package com.studyshelf.app.domain.repository

import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.QuestionLog
import com.studyshelf.app.domain.model.StudyGoal
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface StudyRepository {
    fun observePlans(): Flow<List<StudyPlan>>
    fun observeActivePlan(): Flow<StudyPlan?>
    suspend fun createPlan(plan: StudyPlan, activate: Boolean = true): Long
    suspend fun updatePlan(plan: StudyPlan)
    suspend fun setActivePlan(planId: Long)
    suspend fun deletePlan(planId: Long)

    fun observeDailyTargetMinutes(planId: Long, date: LocalDate): Flow<Int>
    suspend fun setDailyTargetMinutes(planId: Long, date: LocalDate, targetMinutes: Int)

    fun observeSubjects(planId: Long): Flow<List<Subject>>
    suspend fun saveSubject(subject: Subject): Long
    suspend fun saveSubjects(subjects: List<Subject>): List<Long>
    suspend fun deleteSubject(subjectId: Long)

    fun observeGoalsForDate(planId: Long, date: LocalDate): Flow<List<StudyGoalWithSubject>>
    fun observePendingGoals(planId: Long): Flow<List<StudyGoalWithSubject>>
    fun observeAllGoals(planId: Long): Flow<List<StudyGoalWithSubject>>
    fun observeScheduledDatesInRange(planId: Long, start: LocalDate, end: LocalDate): Flow<Set<LocalDate>>

    suspend fun createGoal(
        planId: Long,
        subjectId: Long,
        title: String,
        scheduledDate: LocalDate,
    ): Long

    suspend fun updateGoal(goal: StudyGoal)

    suspend fun updateGoalStatus(
        goalId: Long,
        status: GoalStatus,
        pendingNote: String? = null,
        completedAtMillis: Long? = null,
    )

    suspend fun deleteGoal(goalId: Long)

    fun observeSessionsForDate(planId: Long, date: LocalDate): Flow<List<StudySession>>
    fun observeSessionsInRange(planId: Long, start: LocalDate, end: LocalDate): Flow<List<StudySession>>
    fun observeAllSessions(planId: Long): Flow<List<StudySession>>
    suspend fun recordSession(session: StudySession): Long

    fun observeQuestionLogsForDate(planId: Long, date: LocalDate): Flow<List<QuestionLog>>
    fun observeQuestionLogsInRange(planId: Long, start: LocalDate, end: LocalDate): Flow<List<QuestionLog>>
    fun observeAllQuestionLogs(planId: Long): Flow<List<QuestionLog>>
    suspend fun recordQuestionLog(log: QuestionLog): Long
}
