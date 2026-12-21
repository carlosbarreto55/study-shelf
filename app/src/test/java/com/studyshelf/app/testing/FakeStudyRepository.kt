package com.studyshelf.app.testing

import com.studyshelf.app.domain.model.GoalStatus
import com.studyshelf.app.domain.model.QuestionLog
import com.studyshelf.app.domain.model.StudyGoal
import com.studyshelf.app.domain.model.StudyGoalWithSubject
import com.studyshelf.app.domain.model.StudyPlan
import com.studyshelf.app.domain.model.StudySession
import com.studyshelf.app.domain.model.Subject
import com.studyshelf.app.domain.repository.StudyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FakeStudyRepository : StudyRepository {
    private val planFlow = MutableStateFlow<StudyPlan?>(null)
    private val overridesFlow = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())
    private val subjectsFlow = MutableStateFlow<List<Subject>>(emptyList())
    private val goalsFlow = MutableStateFlow<List<StudyGoal>>(emptyList())
    private val sessionsFlow = MutableStateFlow<List<StudySession>>(emptyList())
    private val questionLogsFlow = MutableStateFlow<List<QuestionLog>>(emptyList())

    private var nextSubjectId = 1L
    private var nextGoalId = 1L
    private var nextGoalNumber = 1
    private var nextSessionId = 1L
    private var nextQuestionLogId = 1L

    val savedPlan: StudyPlan? get() = planFlow.value
    val savedSubjects: List<Subject> get() = subjectsFlow.value
    val savedGoals: List<StudyGoal> get() = goalsFlow.value
    val savedSessions: List<StudySession> get() = sessionsFlow.value
    val savedQuestionLogs: List<QuestionLog> get() = questionLogsFlow.value

    override fun observePlan(): Flow<StudyPlan?> = planFlow

    override suspend fun savePlan(plan: StudyPlan) {
        planFlow.value = plan
    }

    override fun observeDailyTargetMinutes(date: LocalDate): Flow<Int> =
        combine(planFlow, overridesFlow) { plan, overrides ->
            overrides[date] ?: plan?.defaultDailyTargetMinutes ?: StudyPlan.DEFAULT_DAILY_TARGET_MINUTES
        }

    override suspend fun setDailyTargetMinutes(date: LocalDate, targetMinutes: Int) {
        overridesFlow.value = overridesFlow.value + (date to targetMinutes.coerceIn(30, 16 * 60))
    }

    override fun observeSubjects(): Flow<List<Subject>> = subjectsFlow

    override suspend fun saveSubject(subject: Subject): Long {
        val id = if (subject.id == 0L) nextSubjectId++ else subject.id
        val saved = subject.copy(id = id)
        subjectsFlow.value = subjectsFlow.value.filterNot { it.id == id } + saved
        return id
    }

    override suspend fun saveSubjects(subjects: List<Subject>): List<Long> =
        subjects.map { saveSubject(it) }

    override suspend fun deleteSubject(subjectId: Long) {
        subjectsFlow.value = subjectsFlow.value.filterNot { it.id == subjectId }
        goalsFlow.value = goalsFlow.value.filterNot { it.subjectId == subjectId }
    }

    private fun goalsWithSubjects(): Flow<List<StudyGoalWithSubject>> =
        combine(goalsFlow, subjectsFlow) { goals, subjects ->
            val byId = subjects.associateBy { it.id }
            goals.mapNotNull { goal ->
                byId[goal.subjectId]?.let { subject -> StudyGoalWithSubject(goal, subject) }
            }
        }

    override fun observeGoalsForDate(date: LocalDate): Flow<List<StudyGoalWithSubject>> =
        goalsWithSubjects().map { list -> list.filter { it.goal.scheduledDate == date } }

    override fun observePendingGoals(): Flow<List<StudyGoalWithSubject>> =
        goalsWithSubjects().map { list -> list.filter { it.goal.status == GoalStatus.PARTIAL } }

    override fun observeAllGoals(): Flow<List<StudyGoalWithSubject>> = goalsWithSubjects()

    override fun observeScheduledDatesInRange(start: LocalDate, end: LocalDate): Flow<Set<LocalDate>> =
        goalsFlow.map { goals ->
            goals.map { it.scheduledDate }
                .filter { !it.isBefore(start) && !it.isAfter(end) }
                .toSet()
        }

    override suspend fun createGoal(subjectId: Long, title: String, scheduledDate: LocalDate): Long {
        val id = nextGoalId++
        val goal = StudyGoal(
            id = id,
            subjectId = subjectId,
            goalNumber = nextGoalNumber++,
            title = title.trim(),
            scheduledDate = scheduledDate,
            status = GoalStatus.TODO,
        )
        goalsFlow.value = goalsFlow.value + goal
        return id
    }

    override suspend fun updateGoal(goal: StudyGoal) {
        goalsFlow.value = goalsFlow.value.map { if (it.id == goal.id) goal else it }
    }

    override suspend fun updateGoalStatus(
        goalId: Long,
        status: GoalStatus,
        pendingNote: String?,
        completedAtMillis: Long?,
    ) {
        goalsFlow.value = goalsFlow.value.map {
            if (it.id == goalId) {
                it.copy(
                    status = status,
                    pendingNote = pendingNote?.takeIf { n -> n.isNotBlank() },
                    completedAtMillis = completedAtMillis,
                )
            } else {
                it
            }
        }
    }

    override suspend fun deleteGoal(goalId: Long) {
        goalsFlow.value = goalsFlow.value.filterNot { it.id == goalId }
    }

    override fun observeSessionsForDate(date: LocalDate): Flow<List<StudySession>> =
        sessionsFlow.map { list -> list.filter { it.date == date } }

    override fun observeSessionsInRange(start: LocalDate, end: LocalDate): Flow<List<StudySession>> =
        sessionsFlow.map { list -> list.filter { !it.date.isBefore(start) && !it.date.isAfter(end) } }

    override fun observeAllSessions(): Flow<List<StudySession>> = sessionsFlow

    override suspend fun recordSession(session: StudySession): Long {
        val id = nextSessionId++
        sessionsFlow.value = sessionsFlow.value + session.copy(id = id)
        return id
    }

    override fun observeQuestionLogsForDate(date: LocalDate): Flow<List<QuestionLog>> =
        questionLogsFlow.map { list -> list.filter { it.date == date } }

    override fun observeQuestionLogsInRange(start: LocalDate, end: LocalDate): Flow<List<QuestionLog>> =
        questionLogsFlow.map { list -> list.filter { !it.date.isBefore(start) && !it.date.isAfter(end) } }

    override fun observeAllQuestionLogs(): Flow<List<QuestionLog>> = questionLogsFlow

    override suspend fun recordQuestionLog(log: QuestionLog): Long {
        val id = nextQuestionLogId++
        questionLogsFlow.value = questionLogsFlow.value + log.copy(id = id)
        return id
    }
}
