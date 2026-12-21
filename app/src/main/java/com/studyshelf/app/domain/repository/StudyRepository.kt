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
    fun observePlan(): Flow<StudyPlan?>
    suspend fun savePlan(plan: StudyPlan)

    fun observeDailyTargetMinutes(date: LocalDate): Flow<Int>
    suspend fun setDailyTargetMinutes(date: LocalDate, targetMinutes: Int)

    fun observeSubjects(): Flow<List<Subject>>
    suspend fun saveSubject(subject: Subject): Long
    suspend fun saveSubjects(subjects: List<Subject>): List<Long>
    suspend fun deleteSubject(subjectId: Long)

    fun observeGoalsForDate(date: LocalDate): Flow<List<StudyGoalWithSubject>>
    fun observePendingGoals(): Flow<List<StudyGoalWithSubject>>
    fun observeAllGoals(): Flow<List<StudyGoalWithSubject>>
    fun observeScheduledDatesInRange(start: LocalDate, end: LocalDate): Flow<Set<LocalDate>>

    suspend fun createGoal(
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

    fun observeSessionsForDate(date: LocalDate): Flow<List<StudySession>>
    fun observeSessionsInRange(start: LocalDate, end: LocalDate): Flow<List<StudySession>>
    fun observeAllSessions(): Flow<List<StudySession>>
    suspend fun recordSession(session: StudySession): Long

    fun observeQuestionLogsForDate(date: LocalDate): Flow<List<QuestionLog>>
    fun observeQuestionLogsInRange(start: LocalDate, end: LocalDate): Flow<List<QuestionLog>>
    fun observeAllQuestionLogs(): Flow<List<QuestionLog>>
    suspend fun recordQuestionLog(log: QuestionLog): Long
}
